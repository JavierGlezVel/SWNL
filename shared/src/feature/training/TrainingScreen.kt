@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.app.swnl.feature.training

import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics

import com.app.swnl.core.design.spacedItem

import com.app.swnl.core.design.SwnlButton as Button
import com.app.swnl.core.design.SwnlOutlinedButton as OutlinedButton
import com.app.swnl.core.design.SwnlTextButton as TextButton

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.TrainingStatus
import com.app.swnl.domain.model.TrainingSession
import com.app.swnl.core.design.SwnlSurfaceElevated
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.swnl.feature.routines.GymRoutineViewModel
import com.app.swnl.feature.routines.GymRoutineLibrary
import com.app.swnl.feature.routines.SavedRoutinePicker
import com.app.swnl.feature.routines.exerciseForms
import kotlinx.datetime.*
import kotlin.time.Instant
import kotlin.time.Clock

private val TrainingStatus.label: String get() = when (this) {
    TrainingStatus.ACTIVE -> "Activas"
    TrainingStatus.SCHEDULED -> "Programadas"
    TrainingStatus.COMPLETED -> "Historial"
}

@Composable
fun TrainingScreen(sport: SportType, model: TrainingViewModel, state: TrainingState, routineModel: GymRoutineViewModel? = null) {
    var showRoutines by rememberSaveable { mutableStateOf(false) }
    val routineState = if (routineModel != null) routineModel.state.collectAsStateWithLifecycle().value else null
    var confirmDelete by rememberSaveable(state.selected?.id) { mutableStateOf(false) }
    var confirmDiscard by rememberSaveable { mutableStateOf(false) }
    var confirmFinish by rememberSaveable(state.selected?.id) { mutableStateOf(false) }
    var category by rememberSaveable { mutableStateOf(TrainingStatus.ACTIVE) }
    var step by rememberSaveable(state.creating) { mutableStateOf(0) }
    var pickDate by rememberSaveable { mutableStateOf(false) }
    var pickTime by rememberSaveable { mutableStateOf(false) }
    val scheduledAt = state.scheduledAt ?: Clock.System.now().toEpochMilliseconds()
    val local = Instant.fromEpochMilliseconds(scheduledAt).toLocalDateTime(TimeZone.currentSystemDefault())

    if (showRoutines && routineModel != null && routineState != null) {
        GymRoutineLibrary(routineState, routineModel, onBack = { showRoutines = false }, onUse = { routine ->
            if (!state.busy) {
                model.create(CreationMode.RECORD)
                model.edit(title = routine.name)
                model.editDetails(TrainingForm(exercises = routine.exerciseForms()))
                showRoutines = false
            }
        }, onStart = { routine ->
            model.startRoutine(routine)
            showRoutines = false
        })
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().imePadding(),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 26.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        spacedItem {
            Text(if (state.creating) "Prepara tu sesión" else if (state.selected != null) "Tu sesión" else "Entrenar", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() })
            Text(sport.title, color = MaterialTheme.colorScheme.primary)
        }
        when {
            state.creating -> {
                spacedItem {
                    Text("Paso ${step + 1} de 3", color = MaterialTheme.colorScheme.primary)
                    LinearProgressIndicator(progress = { (step + 1) / 3f }, modifier = Modifier.fillMaxWidth())
                }
                when (step) {
                    0 -> spacedItem {
                        if (sport == SportType.FOOTBALL) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Física", "Técnica", "Táctica", "Partido").forEach { type ->
                                FilterChip(selected = state.title == type, onClick = { model.edit(title = type) }, label = { Text(type) })
                            }
                        }
                        Text("¿Qué vas a entrenar?", style = MaterialTheme.typography.titleLarge)
                        Text("Pon un nombre que te ayude a reconocer esta sesión.")
                        OutlinedTextField(state.title, { model.edit(title = it) }, label = { Text("Nombre de la sesión") }, enabled = !state.busy, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                    1 -> {
                        if (state.mode == CreationMode.SCHEDULE) spacedItem {
                            Text("Reserva tu momento", style = MaterialTheme.typography.titleLarge)
                            Text("Hora local · ${TimeZone.currentSystemDefault().id}")
                            OutlinedButton(onClick = { pickDate = true }, modifier = Modifier.fillMaxWidth()) { Text("Fecha · ${local.date}") }
                            OutlinedButton(onClick = { pickTime = true }, modifier = Modifier.fillMaxWidth()) { Text("Hora · ${local.hour.toString().padStart(2, '0')}:${local.minute.toString().padStart(2, '0')}") }
                        }
                        spacedItem {
                            Text(if (state.mode == CreationMode.RECORD) "¿Cuánto duró?" else "¿Cuánto tiempo tienes?", style = MaterialTheme.typography.titleLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(15, 30, 45, 60, 90).forEach { minutes ->
                                    FilterChip(colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary), selected = state.minutes == minutes.toString(), onClick = { model.edit(minutes = minutes.toString()) }, label = { Text("$minutes min") })
                                }
                            }
                            OutlinedTextField(state.minutes, { model.edit(minutes = it) }, label = { Text("Minutos") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                        }
                    }
                    else -> spacedItem {
                        SessionPanel {
                            Text(state.title, style = MaterialTheme.typography.titleLarge)
                            Text("${state.minutes} minutos")
                            Text(when (state.mode) {
                                CreationMode.SCHEDULE -> sessionDateTime(scheduledAt)
                                CreationMode.START -> "Empieza ahora. Al finalizar guardaremos el tiempo real."
                                CreationMode.RECORD -> "Sesión ya terminada. El inicio se calcula desde ahora menos su duración."
                            })
                        }
                        OutlinedTextField(state.notes, { model.edit(notes = it) }, label = { Text("Añade una nota (opcional)") }, enabled = !state.busy, minLines = 2, modifier = Modifier.fillMaxWidth())
                        Text("Podrás valorar tu rendimiento cuando la sesión esté finalizada.")
                        if (state.mode == CreationMode.RECORD) {
                            if (routineState != null) SavedRoutinePicker(routineState, !state.busy) { routine ->
                                model.editDetails(state.details.copy(exercises = routine.exerciseForms()))
                            }
                            SportDetails(sport, state.details, !state.busy, model::editDetails)
                        }
                    }
                }
                spacedItem {
                    if (step < 2) Button(onClick = { step++ }, enabled = if (step == 0) state.title.trim().length in 1..120 else state.minutes.toLongOrNull() in 1L..1440L, modifier = Modifier.fillMaxWidth()) { Text("Continuar") }
                    else Button(onClick = { category = when (state.mode) { CreationMode.SCHEDULE -> TrainingStatus.SCHEDULED; CreationMode.START -> TrainingStatus.ACTIVE; CreationMode.RECORD -> TrainingStatus.COMPLETED }; model.save() }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) {
                        Text(if (state.busy) "Guardando…" else when (state.mode) { CreationMode.SCHEDULE -> "Programar sesión"; CreationMode.START -> "Empezar sesión"; CreationMode.RECORD -> "Guardar en historial" })
                    }
                    if (step > 0) TextButton(onClick = { step-- }, enabled = !state.busy) { Text("Atrás") }
                    TextButton(onClick = { confirmDiscard = true }, enabled = !state.busy) { Text("Cancelar") }
                }
            }
            state.selected != null -> {
                val session = state.selected
                spacedItem {
                    SessionPanel {
                        Text(session.status.label, color = MaterialTheme.colorScheme.primary)
                        Text(session.title, style = MaterialTheme.typography.titleLarge)
                        Text(sessionDateTime(session.startedAtEpochMillis))
                        if (session.status == TrainingStatus.ACTIVE && session.execution != null) {
                            ActiveRoutineTime(session.startedAtEpochMillis)
                        } else Text(if (session.status == TrainingStatus.COMPLETED) "Duración: ${durationLabel(session.durationSeconds)}" else "Duración prevista: ${durationLabel(session.durationSeconds)}")
                        Text(session.notes.ifBlank { "Sin notas" })
                        if (session.execution == null || session.status == TrainingStatus.COMPLETED) SessionResults(session)
                    }
                }
                spacedItem {
                    OutlinedButton(onClick = model::openSessionEdit, enabled = !state.busy && !state.editingDetails, modifier = Modifier.fillMaxWidth()) {
                        Text(if (session.status == TrainingStatus.SCHEDULED) "Reprogramar o editar" else "Editar datos de la sesión")
                    }
                }
                when (session.status) {
                    TrainingStatus.SCHEDULED -> spacedItem {
                        Text("Empieza cuando estés listo. La sesión permanecerá programada hasta que la inicies.")
                        Button(onClick = model::start, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Empezar ahora") }
                    }
                    TrainingStatus.ACTIVE -> spacedItem {
                        session.execution?.let { execution ->
                            RoutineExecutionPanel(session.id, execution, !state.busy, model::saveSet)
                        }
                        Text("Sesión en curso. Finalízala para guardar su duración real y valorar tu rendimiento.")
                        Button(onClick = { confirmFinish = true }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Finalizar sesión") }
                    }
                    TrainingStatus.COMPLETED -> spacedItem {
                        if (state.editingDetails) {
                            if (routineState != null && session.execution == null) SavedRoutinePicker(routineState, !state.busy) { routine ->
                                model.editDetails(state.details.copy(exercises = routine.exerciseForms()))
                            }
                            SportDetails(sport, state.details, !state.busy, model::editDetails, allowExercises = session.execution == null)
                            Button(onClick = model::saveDetails, enabled = !state.busy) { Text("Guardar resultados") }
                            TextButton(onClick = model::cancelDetails, enabled = !state.busy) { Text("Cancelar cambios") }
                        } else {
                            OutlinedButton(onClick = model::openDetails, enabled = !state.busy) { Text("Registrar o editar resultados") }
                        }
                        Text("La valoración se guarda al seleccionarla.")
                        PerformanceSelector(session.perceivedPerformance, !state.busy, model::saveRating)
                    }
                }
                spacedItem {
                    TextButton(onClick = { category = session.status; model.close() }, enabled = !state.busy) { Text("Volver a mis sesiones") }
                    TextButton(onClick = { confirmDelete = true }, enabled = !state.busy) { Text("Eliminar sesión") }
                }
            }
            else -> {
                spacedItem {
                    SessionPanel {
                        Text("Tu próximo entrenamiento", style = MaterialTheme.typography.titleLarge)
                        Text("Organiza tu agenda o empieza una sesión ahora.")
                        Button(onClick = { model.create(CreationMode.START) }, modifier = Modifier.fillMaxWidth()) { Text("Entrenar ahora") }
                        OutlinedButton(onClick = { model.create(CreationMode.SCHEDULE) }, modifier = Modifier.fillMaxWidth()) { Text("Programar fecha y hora") }
                        TextButton(onClick = { model.create(CreationMode.RECORD) }) { Text("Añadir una sesión ya terminada") }
                        if (routineModel != null) OutlinedButton(onClick = { showRoutines = true }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Mis rutinas") }
                    }
                }
                spacedItem {
                    Text("Mis sesiones", style = MaterialTheme.typography.titleLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(TrainingStatus.ACTIVE, TrainingStatus.SCHEDULED, TrainingStatus.COMPLETED).forEach { status ->
                            FilterChip(colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary), selected = category == status, onClick = { category = status }, label = { Text("${status.label} (${state.sessions.count { it.status == status }})") })
                        }
                    }
                }
                if (state.loading) spacedItem { CircularProgressIndicator() }
                if (state.loadError != null) spacedItem {
                    Text(state.loadError, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = model::load) { Text("Reintentar") }
                }
                val sessions = state.sessions.filter { it.status == category }.let { if (category == TrainingStatus.SCHEDULED) it.sortedBy { session -> session.startedAtEpochMillis } else it.sortedByDescending { session -> session.startedAtEpochMillis } }
                if (!state.loading && state.loadError == null && sessions.isEmpty()) spacedItem {
                    Text(when (category) { TrainingStatus.ACTIVE -> "No tienes sesiones en curso."; TrainingStatus.SCHEDULED -> "Tu agenda está libre. Programa tu próxima sesión."; TrainingStatus.COMPLETED -> "Tus sesiones finalizadas aparecerán aquí." })
                }
                items(sessions, key = { it.id }) { session ->
                    OutlinedCard(onClick = { model.select(session) }, modifier = Modifier.fillMaxWidth(), colors = CardDefaults.outlinedCardColors(contentColor = MaterialTheme.colorScheme.onSurface)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(session.title, style = MaterialTheme.typography.titleMedium)
                            Text(sessionDateTime(session.startedAtEpochMillis))
                            Text(durationLabel(session.durationSeconds))
                            Text(if (session.status == TrainingStatus.SCHEDULED && session.startedAtEpochMillis < Clock.System.now().toEpochMilliseconds()) "Pendiente de iniciar · hora prevista pasada" else "Ver sesión", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
        if (state.actionError != null) spacedItem { Text(state.actionError, color = MaterialTheme.colorScheme.error) }
    }
    SessionEditDialog(state, model)
    if (pickDate) {
        val picker = rememberDatePickerState(initialSelectedDateMillis = pickerDate(scheduledAt))
        DatePickerDialog(onDismissRequest = { pickDate = false }, confirmButton = {
            TextButton(onClick = { picker.selectedDateMillis?.let { model.schedule(it, local.hour, local.minute) }; pickDate = false }) { Text("Elegir fecha") }
        }, dismissButton = { TextButton(onClick = { pickDate = false }) { Text("Cancelar") } }) { DatePicker(state = picker) }
    }
    if (pickTime) {
        val picker = rememberTimePickerState(initialHour = local.hour, initialMinute = local.minute, is24Hour = true)
        AlertDialog(onDismissRequest = { pickTime = false }, title = { Text("Hora de inicio") }, text = { TimeInput(state = picker) }, confirmButton = {
            TextButton(onClick = { model.schedule(pickerDate(scheduledAt), picker.hour, picker.minute); pickTime = false }) { Text("Elegir hora") }
        }, dismissButton = { TextButton(onClick = { pickTime = false }) { Text("Cancelar") } })
    }
    if (confirmFinish) AlertDialog(onDismissRequest = { confirmFinish = false }, title = { Text("¿Has terminado?") }, text = { Text("Guardaremos el tiempo transcurrido y solo las series marcadas como realizadas. Las pendientes no contarán. Después podrás valorar la sesión.") }, confirmButton = { TextButton(onClick = { confirmFinish = false; model.finish() }) { Text("Finalizar") } }, dismissButton = { TextButton(onClick = { confirmFinish = false }) { Text("Seguir entrenando") } })
    if (confirmDelete) AlertDialog(onDismissRequest = { confirmDelete = false }, title = { Text("¿Eliminar esta sesión?") }, text = { Text("Esta acción no se puede deshacer.") }, confirmButton = { TextButton(onClick = { confirmDelete = false; model.delete() }) { Text("Eliminar") } }, dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") } })
    if (confirmDiscard) AlertDialog(onDismissRequest = { confirmDiscard = false }, title = { Text("¿Descartar el borrador?") }, text = { Text("Los datos aún no se han guardado.") }, confirmButton = { TextButton(onClick = { confirmDiscard = false; model.close() }) { Text("Descartar") } }, dismissButton = { TextButton(onClick = { confirmDiscard = false }) { Text("Seguir editando") } })
}

internal fun durationLabel(seconds: Long): String = if (seconds < 60) "$seconds s" else "${seconds / 60} min"

@Composable
private fun SessionPanel(content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = SwnlSurfaceElevated, contentColor = MaterialTheme.colorScheme.onSurface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
private fun PerformanceSelector(value: Int?, enabled: Boolean, onSelect: (Int?) -> Unit) {
    Column(modifier = Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Rendimiento percibido (opcional)", style = MaterialTheme.typography.titleMedium)
        Text("¿Cómo valoras tu rendimiento? No es la intensidad del esfuerzo.")
        listOf("Sin valorar", "1 · Muy mal", "2 · Mal", "3 · Normal", "4 · Bien", "5 · Muy bien").forEachIndexed { index, label ->
            val rating = index.takeIf { it > 0 }
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(
                    selected = value == rating,
                    enabled = enabled,
                    role = androidx.compose.ui.semantics.Role.RadioButton,
                    onClick = { onSelect(rating) },
                ).padding(vertical = 4.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                RadioButton(selected = value == rating, onClick = null, enabled = enabled)
                Text(label, modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}
