package com.app.swnl.feature.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import com.app.swnl.core.design.*
import com.app.swnl.domain.model.*
import com.app.swnl.feature.training.paceText
import kotlinx.datetime.TimeZone
import kotlin.time.Clock

private enum class ProgressMetric(val label: String) {
    WEIGHT("Peso por ejercicio"), VOLUME("Volumen de entrenamiento"),
    PACE("Ritmo medio"), DISTANCE("Distancia semanal"),
    SESSIONS("Sesiones realizadas"), MINUTES("Minutos entrenados"),
    EFFORT("Esfuerzo"), PHYSICAL("Valoración física"), TECHNICAL("Valoración técnica"),
    PERFORMANCE("Rendimiento percibido")
}

@Composable
internal fun ProgressCharts(history: List<TrainingSession>, sport: SportType, userId: String) {
    var days by rememberSaveable(userId, sport) { mutableStateOf(30) }
    var exercise by rememberSaveable(userId, sport) { mutableStateOf<String?>(null) }
    val trends = progressTrends(history, sport, days, Clock.System.now().toEpochMilliseconds(), TimeZone.currentSystemDefault(), exercise)
    val selectedExercise = exercise?.takeIf { selected -> trends.exercises.any { it.equals(selected, true) } } ?: trends.exercises.firstOrNull()
    val data = if (selectedExercise == exercise) trends else progressTrends(history, sport, days, Clock.System.now().toEpochMilliseconds(), TimeZone.currentSystemDefault(), selectedExercise)
    val accent = sportAccent(sport)
    val options = when (sport) {
        SportType.GYM -> listOf(ProgressMetric.WEIGHT, ProgressMetric.VOLUME, ProgressMetric.PERFORMANCE)
        SportType.RUNNING -> listOf(ProgressMetric.PACE, ProgressMetric.DISTANCE, ProgressMetric.PERFORMANCE)
        SportType.FOOTBALL -> listOf(ProgressMetric.PERFORMANCE, ProgressMetric.SESSIONS, ProgressMetric.MINUTES,
            ProgressMetric.EFFORT, ProgressMetric.PHYSICAL, ProgressMetric.TECHNICAL)
    }
    var metricName by rememberSaveable(userId, sport) { mutableStateOf(options.first().name) }
    val metric = options.firstOrNull { it.name == metricName } ?: options.first()
    var choosingMetric by remember(userId, sport) { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Evolución", style = MaterialTheme.typography.titleLarge)
        Text("Elige qué evolución quieres consultar.", style = MaterialTheme.typography.bodyMedium)
        Box {
            SwnlOutlinedButton(onClick = { choosingMetric = true }, modifier = Modifier.fillMaxWidth().semantics {
                contentDescription = "Elegir gráfica. Actual: ${metric.label}"
            }) { Text("${metric.label} ▾") }
            DropdownMenu(expanded = choosingMetric, onDismissRequest = { choosingMetric = false }) {
                options.forEach { option ->
                    DropdownMenuItem(text = { Text(option.label) }, onClick = {
                        metricName = option.name
                        choosingMetric = false
                    }, modifier = Modifier.semantics { this.selected = option == metric })
                }
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(7, 30, 90).forEach { period ->
                FilterChip(selected = days == period, onClick = { days = period }, label = { Text("$period días") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accent, selectedLabelColor = SwnlBackground))
            }
        }
        Text("Periodo incluido hoy · solo sesiones finalizadas. El periodo afecta a la gráfica seleccionada.", style = MaterialTheme.typography.bodySmall)
        key(metric) {
            when (metric) {
                ProgressMetric.WEIGHT -> {
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        SwnlOutlinedButton(onClick = { expanded = true }, enabled = data.exercises.isNotEmpty(), modifier = Modifier.fillMaxWidth()) {
                            Text("${selectedExercise ?: "Sin ejercicios registrados"} ▾")
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            data.exercises.forEach { name -> DropdownMenuItem(text = { Text(name) }, onClick = { exercise = name; expanded = false }) }
                        }
                    }
                    TrendCard("Mayor peso por serie · ${selectedExercise ?: "ejercicio"}", data.weight, "kg", accent)
                }
                ProgressMetric.VOLUME -> TrendCard("Volumen diario", data.volume, "kg", accent)
                ProgressMetric.PACE -> {
                    TrendCard("Ritmo medio diario", data.pace, "min/km", accent, pace = true)
                    Text("El ritmo pondera tiempo y distancia; un valor menor indica un ritmo más rápido.", style = MaterialTheme.typography.bodySmall)
                }
                ProgressMetric.DISTANCE -> {
                    TrendCard("Distancia semanal", data.weeklyDistance, "km", accent)
                    Text("Fecha del lunes de cada semana. Solo suma la parte incluida en el periodo; sin distancia registrada no se dibuja un cero.", style = MaterialTheme.typography.bodySmall)
                }
                ProgressMetric.SESSIONS -> TrendCard("Sesiones por día", data.sessions, "sesiones", accent)
                ProgressMetric.MINUTES -> TrendCard("Minutos por día entrenado", data.minutes, "min", accent)
                ProgressMetric.EFFORT -> TrendCard("Esfuerzo medio diario", data.effort, "/10", accent, maximum = 10.0)
                ProgressMetric.PHYSICAL -> TrendCard("Valoración física media diaria", data.physical, "/5", accent, maximum = 5.0)
                ProgressMetric.TECHNICAL -> TrendCard("Valoración técnica media diaria", data.technical, "/5", accent, maximum = 5.0)
                ProgressMetric.PERFORMANCE -> TrendCard("Rendimiento percibido medio diario", data.performance, "/5", accent, maximum = 5.0)
            }
        }
        Text("Las valoraciones son subjetivas. Los datos no registrados se omiten, no se consideran cero.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
internal fun TrendCard(title: String, points: List<TrendPoint>, unit: String, accent: Color, pace: Boolean = false, maximum: Double? = null, emptyMessage: String = "Sin datos en este periodo. Registra resultados de una sesión finalizada.") {
    var details by rememberSaveable(title) { mutableStateOf(false) }
    fun value(number: Double) = if (pace) paceText(number) else "${numberText(number)} $unit"
    Card(colors = CardDefaults.cardColors(containerColor = SwnlSurfaceElevated, contentColor = SwnlTextPrimary), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (points.isEmpty()) {
                Text(emptyMessage)
            } else {
                val top = maximum ?: (points.maxOf { it.value }.takeIf { it > 0 } ?: 1.0)
                val grid = MaterialTheme.colorScheme.outline
                Text("Escala: ${value(0.0)} – ${value(top)}", style = MaterialTheme.typography.bodySmall)
                Canvas(Modifier.fillMaxWidth().height(150.dp).semantics {
                    contentDescription = "$title. ${points.size} días con datos. Valores disponibles en Ver datos."
                }) {
                    val inset = 6.dp.toPx()
                    val width = (size.width - 2 * inset).coerceAtLeast(1f)
                    val height = (size.height - 2 * inset).coerceAtLeast(1f)
                    val first = points.first().date.toEpochDays()
                    val span = (points.last().date.toEpochDays() - first).coerceAtLeast(1)
                    (0..4).forEach { i ->
                        val y = inset + height * i / 4
                        drawLine(grid, Offset(inset, y), Offset(inset + width, y), 1.dp.toPx())
                    }
                    val coords = points.map { point -> Offset(
                        if (points.size == 1) size.width / 2 else inset + width * (point.date.toEpochDays() - first).toFloat() / span,
                        inset + height * (1 - point.value / top).toFloat()) }
                    coords.zipWithNext().forEach { (a, b) -> drawLine(accent, a, b, 2.dp.toPx()) }
                    coords.forEach { drawCircle(accent, 3.dp.toPx(), it) }
                }
                Text("${points.first().date} → ${points.last().date}", style = MaterialTheme.typography.bodySmall)
                Text("Último dato: ${value(points.last().value)}", color = accent)
                SwnlTextButton(onClick = { details = !details }) { Text(if (details) "Ocultar datos" else "Ver datos") }
                if (details) points.forEach { Text("${it.date}: ${value(it.value)}", style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
}
