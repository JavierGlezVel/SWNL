package com.app.swnl.feature.goals

import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.app.swnl.core.design.*
import com.app.swnl.core.design.SwnlButton as Button
import com.app.swnl.core.design.SwnlOutlinedButton as OutlinedButton
import com.app.swnl.core.design.SwnlTextButton as TextButton
import com.app.swnl.data.training.rememberSportGoalRepository
import com.app.swnl.domain.model.*
import com.app.swnl.feature.progress.numberText
import kotlinx.datetime.*
import kotlin.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun GoalsPanel(userId: String, sport: SportType, sessions: List<TrainingSession>) {
    val repository = rememberSportGoalRepository(userId)
    val model = viewModel<GoalsViewModel>(key = "goals-$userId-${sport.name}") { GoalsViewModel(repository, sport) }
    val state by model.state.collectAsStateWithLifecycle()
    var deleting by remember { mutableStateOf<SportGoal?>(null) }
    val today = goalToday()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Mis metas", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
        Text("Define cuánto quieres entrenar y en qué fechas. Solo cuentan sesiones finalizadas de ${sport.title}.", color = SwnlTextSecondary)
        if (state.loading) CircularProgressIndicator()
        else if (state.loadError != null) {
            Text(state.loadError.orEmpty(), color = MaterialTheme.colorScheme.error)
            OutlinedButton(onClick = model::load) { Text("Reintentar metas") }
        } else {
            Button(onClick = model::create, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Crear meta") }
            if (state.goals.isEmpty()) Text("Todavía no has creado metas para este deporte.")
            state.goals.forEach { goal ->
                val progress = goal.progress(sessions)
                Card(colors = CardDefaults.cardColors(containerColor = SwnlSurfaceElevated, contentColor = SwnlTextPrimary)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${numberText(goal.target)} ${goal.metric.unit}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        Text("${goalDateLabel(goal.start)} — ${goalDateLabel(goal.end)}")
                        Text(when {
                            progress.achieved -> "Conseguida"
                            today < goal.start -> "Programada"
                            today > goal.end -> "Periodo finalizado"
                            else -> "En curso"
                        })
                        LinearProgressIndicator(progress = { progress.fraction }, modifier = Modifier.fillMaxWidth())
                        Text("${numberText(progress.value)} / ${numberText(goal.target)} ${goal.metric.unit}")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { model.open(goal) }, enabled = !state.busy, modifier = Modifier.semantics { contentDescription = "Editar meta de ${numberText(goal.target)} ${goal.metric.unit}, del ${goalDateLabel(goal.start)} al ${goalDateLabel(goal.end)}" }) { Text("Editar meta") }
                            TextButton(onClick = { deleting = goal }, enabled = !state.busy, modifier = Modifier.semantics { contentDescription = "Eliminar meta de ${numberText(goal.target)} ${goal.metric.unit}, del ${goalDateLabel(goal.start)} al ${goalDateLabel(goal.end)}" }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
                        }
                    }
                }
            }
        }
        if (state.error != null && state.form == null) Text(state.error.orEmpty(), color = MaterialTheme.colorScheme.error)
    }
    state.form?.let { form ->
        var selectingStart by remember(form.id) { mutableStateOf<Boolean?>(null) }
        AlertDialog(onDismissRequest = model::cancel, title = { Text("Meta de ${sport.title}") }, text = {
            Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GoalMetric.entries.filter { it != GoalMetric.DISTANCE || sport == SportType.RUNNING }.forEach { metric ->
                    FilterChip(selected = form.metric == metric, onClick = { model.edit(form.copy(metric = metric)) }, enabled = !state.busy, label = { Text(metric.title) })
                }
                OutlinedTextField(form.amount, { model.edit(form.copy(amount = it)) }, label = { Text("Objetivo (${form.metric.unit})") }, enabled = !state.busy,
                    singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = if (form.metric == GoalMetric.SESSIONS) KeyboardType.Number else KeyboardType.Decimal))
                OutlinedButton(onClick = { selectingStart = true }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Desde ${goalDateLabel(form.start)}") }
                OutlinedButton(onClick = { selectingStart = false }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Hasta ${goalDateLabel(form.end)}") }
                Text("Ambos días están incluidos. Se usa la fecha local de inicio de cada entrenamiento.", style = MaterialTheme.typography.bodySmall)
                state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        }, confirmButton = { TextButton(onClick = model::save, enabled = !state.busy) { Text(if (state.busy) "Guardando…" else "Guardar meta") } },
            dismissButton = { TextButton(onClick = model::cancel, enabled = !state.busy) { Text("Cancelar") } })
        selectingStart?.let { start ->
            val day = if (start) form.start else form.end
            val picker = rememberDatePickerState(initialSelectedDateMillis = day.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds(), yearRange = minOf(1900, day.year)..maxOf(today.year + 10, day.year))
            DatePickerDialog(onDismissRequest = { selectingStart = null }, confirmButton = {
                TextButton(onClick = {
                    picker.selectedDateMillis?.let { millis ->
                        val date = Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC).date
                        model.edit(if (start) form.copy(start = date) else form.copy(end = date))
                        selectingStart = null
                    }
                }, enabled = picker.selectedDateMillis != null) { Text("Elegir fecha") }
            }, dismissButton = { TextButton(onClick = { selectingStart = null }) { Text("Cancelar") } }) { DatePicker(picker) }
        }
    }
    deleting?.let { goal ->
        AlertDialog(onDismissRequest = { deleting = null }, title = { Text("¿Eliminar esta meta?") }, text = { Text("Tus entrenamientos y sus resultados se conservan.") },
            confirmButton = { TextButton(onClick = { model.delete(goal.id); deleting = null }, enabled = !state.busy) { Text("Eliminar", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancelar") } })
    }
}

private fun goalDateLabel(day: LocalDate) = "${day.day.toString().padStart(2, '0')}/${day.month.number.toString().padStart(2, '0')}/${day.year}"
