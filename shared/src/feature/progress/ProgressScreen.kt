package com.app.swnl.feature.progress

import com.app.swnl.core.design.spacedItem

import com.app.swnl.feature.goals.GoalsPanel

import com.app.swnl.core.design.SwnlOutlinedButton as OutlinedButton
import com.app.swnl.core.design.SwnlTextButton as TextButton

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.app.swnl.core.design.*
import com.app.swnl.data.training.rememberTrainingRepository
import com.app.swnl.domain.model.*
import com.app.swnl.feature.training.paceText
import kotlin.math.round
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@Composable
internal fun rememberProgressModel(userId: String, sport: SportType): ProgressViewModel {
    val repository = rememberTrainingRepository(userId)
    val model = viewModel<ProgressViewModel>(key = "progress-$userId-${sport.name}") {
        ProgressViewModel(repository, sport)
    }
    LaunchedEffect(model) { model.refresh() }
    return model
}

internal fun sportAccent(sport: SportType): Color = when (sport) {
    SportType.GYM -> SwnlGreen
    SportType.RUNNING -> SwnlBlue
    SportType.FOOTBALL -> SwnlOrange
}

internal fun numberText(value: Double): String {
    val rounded = round(value * 100.0) / 100.0
    return rounded.toString().removeSuffix(".0").replace('.', ',')
}

internal fun activityMetrics(totals: ActivityTotals, sport: SportType): List<Pair<String, String>> = when (sport) {
    SportType.GYM -> listOf(
        "Sesiones" to totals.sessions.toString(),
        "Tiempo total" to "${totals.minutes} min",
        "Volumen de carga" to (totals.volumeKg?.let { "${numberText(it)} kg" } ?: "Sin datos de carga")
    )
    SportType.RUNNING -> listOf(
        "Sesiones" to totals.sessions.toString(),
        "Distancia registrada" to (if (totals.sessions > 0 && totals.measuredRuns == 0) "Sin datos de distancia" else "${numberText(totals.distanceMeters / 1000.0)} km"),
        "Tiempo total" to "${totals.minutes} min",
        "Ritmo medio" to (totals.averagePaceSeconds?.let(::paceText) ?: "Sin datos")
    )
    SportType.FOOTBALL -> listOf(
        "Sesiones" to totals.sessions.toString(),
        "Minutos entrenados" to "${totals.minutes} min",
        "Esfuerzo medio" to (totals.averageEffort?.let { "${numberText(it)}/10" } ?: "Sin valoraciones")
    )
}

@Composable
internal fun ActivityMetrics(totals: ActivityTotals, sport: SportType, accent: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        activityMetrics(totals, sport).forEach { (label, value) ->
            Card(modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
                colors = CardDefaults.cardColors(containerColor = SwnlSurfaceElevated, contentColor = SwnlTextPrimary)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(label, color = accent, style = MaterialTheme.typography.titleMedium)
                    Text(value, style = MaterialTheme.typography.headlineSmall)
                }
            }
        }
    }
}

@Composable
internal fun ActivityStatus(state: ProgressUiState, retry: () -> Unit) {
    if (state.loading) {
        CircularProgressIndicator(color = SwnlGreen)
        Text("Cargando actividad…")
    } else if (state.error != null) {
        Text(state.error, color = MaterialTheme.colorScheme.error)
        OutlinedButton(onClick = retry, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text("Reintentar")
        }
    }
}

@Composable
fun ProgressScreen(profile: UserProfile, userId: String) {
    val model = rememberProgressModel(userId, profile.sport)
    val state by model.state.collectAsStateWithLifecycle()
    val sport = profile.sport
    val accent = sportAccent(sport)
    var showAllHistory by rememberSaveable(userId, sport) { mutableStateOf(false) }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth().fillMaxHeight(),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            spacedItem {
                Text("SWNL", color = SwnlGreen, fontWeight = FontWeight.Black)
                Text("Progreso", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() })
                Text(sport.title, color = accent)
                Text("Métricas calculadas con los resultados registrados; los datos ausentes se excluyen.", style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = model::refresh, enabled = !state.loading, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Actualizar")
                }
            }
            val summary = state.summary
            if (summary == null) {
                spacedItem { ActivityStatus(state, model::refresh) }
            } else {
                spacedItem { GoalsPanel(userId, sport, summary.history) }
                spacedItem { ProgressCharts(summary.history, sport, userId) }
                spacedItem { com.app.swnl.feature.bodyweight.BodyWeightPanel(userId) }
                spacedItem {
                    Text("Últimos 7 días", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                    ActivityMetrics(summary.recent, sport, accent)
                }
                spacedItem {
                    Text("Desde el primer entrenamiento", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                    ActivityMetrics(summary.total, sport, accent)
                }
                if (sport != SportType.FOOTBALL) {
                    spacedItem {
                        Text("Marcas registradas", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                        if (sport == SportType.GYM) {
                            Text("Mayor peso por serie registrado, no estimación de 1RM.", color = SwnlTextSecondary)
                        } else {
                            Text("Mejor ritmo medio: ${summary.fastestPaceSeconds?.let(::paceText) ?: "Sin datos"}")
                            Text("Mayor distancia: ${summary.longestDistanceMeters?.let { "${numberText(it / 1000.0)} km" } ?: "Sin datos"}")
                        }
                    }
                    if (sport == SportType.GYM) {
                        if (summary.exerciseRecords.isEmpty()) spacedItem { Text("Todavía no hay marcas registradas.") }
                        items(summary.exerciseRecords) { record ->
                            Text("${record.name}: ${numberText(record.weightKg)} kg")
                        }
                    }
                }
                spacedItem {
                    Text(if (showAllHistory) "Historial completo" else "Últimas sesiones", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                    Text("Mostrando ${if (showAllHistory) summary.history.size else minOf(5, summary.history.size)} de ${summary.history.size} sesiones finalizadas · de más reciente a más antigua", color = SwnlTextSecondary)
                    if (summary.history.size > 5) {
                        TextButton(onClick = { showAllHistory = !showAllHistory }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (showAllHistory) "Ver solo las últimas cinco" else "Ver todo el historial")
                        }
                    }
                    if (summary.history.isEmpty()) Text("Registra tu primer entrenamiento desde Entrenar.")
                }
                items(if (showAllHistory) summary.history else summary.history.take(5), key = { it.id }) { session ->
                    HistoryCard(session, accent)
                }
            }
        }
    }
}

@OptIn(ExperimentalTime::class)
@Composable
private fun HistoryCard(session: TrainingSession, accent: Color) {
    val training = session
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = SwnlSurfaceElevated, contentColor = SwnlTextPrimary)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(training.title, style = MaterialTheme.typography.titleMedium, color = accent)
            Text(com.app.swnl.feature.training.sessionDateTime(training.startedAtEpochMillis), color = SwnlTextSecondary, style = MaterialTheme.typography.bodySmall)
            Text("Duración: ${com.app.swnl.feature.training.durationLabel(training.durationSeconds)}")
            training.distanceMeters?.let { Text("Distancia: ${numberText(it / 1000.0)} km") }
            training.averagePaceSeconds()?.let { Text("Ritmo: ${paceText(it)}") }
            training.perceivedPerformance?.let { Text("Rendimiento percibido: $it/5") }
            training.physicalRating?.let { Text("Valoración física: $it/5") }
            training.technicalRating?.let { Text("Valoración técnica: $it/5") }
            training.effort?.let { Text("Esfuerzo: $it/10") }
            training.recordedExercises.forEach { exercise ->
                Text("${exercise.name}: ${exercise.sets} × ${exercise.reps} · ${numberText(exercise.weightKg)} kg")
            }
            if (training.recordedExercises.isNotEmpty()) Text("Volumen: ${numberText(training.volumeKg)} kg")
            if (training.notes.isNotBlank()) Text(training.notes, color = SwnlTextSecondary)
        }
    }
}
