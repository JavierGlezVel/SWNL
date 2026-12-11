package com.app.swnl.feature.training

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.app.swnl.core.design.SwnlOutlinedButton as OutlinedButton
import com.app.swnl.core.design.SwnlTextButton as TextButton
import com.app.swnl.domain.model.TrainingStatus
import kotlinx.datetime.*
import kotlin.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SessionEditDialog(state: TrainingState, model: TrainingViewModel) {
    val form = state.sessionEdit ?: return
    val session = state.selected ?: return
    var pickDate by remember(session.id) { mutableStateOf(false) }
    var pickTime by remember(session.id) { mutableStateOf(false) }
    val local = Instant.fromEpochMilliseconds(form.startedAt).toLocalDateTime(TimeZone.currentSystemDefault())
    AlertDialog(
        onDismissRequest = model::cancelSessionEdit,
        title = { Text(if (session.status == TrainingStatus.SCHEDULED) "Reprogramar sesión" else "Editar sesión") },
        text = {
            Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(form.title, { model.editSession(form.copy(title = it)) }, label = { Text("Nombre") }, enabled = !state.busy, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (session.status != TrainingStatus.ACTIVE) {
                    Text("Inicio · hora local (${TimeZone.currentSystemDefault().id})")
                    OutlinedButton(onClick = { pickDate = true }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Fecha · ${local.date}") }
                    OutlinedButton(onClick = { pickTime = true }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Hora · ${local.hour.toString().padStart(2, '0')}:${local.minute.toString().padStart(2, '0')}") }
                    Text(if (session.status == TrainingStatus.SCHEDULED) "Duración prevista" else "Duración realizada")
                    OutlinedTextField(form.minutes, { model.editSession(form.copy(minutes = it)) }, label = { Text("Minutos") }, enabled = !state.busy, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(form.seconds, { model.editSession(form.copy(seconds = it)) }, label = { Text("Segundos (0–59)") }, enabled = !state.busy, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                } else Text("La sesión sigue en curso. El inicio y el cronómetro se conservan.")
                OutlinedTextField(form.notes, { model.editSession(form.copy(notes = it)) }, label = { Text("Notas") }, enabled = !state.busy, minLines = 2, modifier = Modifier.fillMaxWidth())
                Text("Los resultados, series y valoraciones se conservan.", style = MaterialTheme.typography.bodySmall)
                state.actionError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = { TextButton(onClick = model::saveSessionEdit, enabled = !state.busy) { Text(if (state.busy) "Guardando…" else "Guardar cambios") } },
        dismissButton = { TextButton(onClick = model::cancelSessionEdit, enabled = !state.busy) { Text("Cancelar") } },
    )
    if (pickDate) {
        val picker = rememberDatePickerState(initialSelectedDateMillis = pickerDate(form.startedAt))
        DatePickerDialog(onDismissRequest = { pickDate = false }, confirmButton = {
            TextButton(onClick = {
                picker.selectedDateMillis?.let { model.editSessionDate(it, local.hour, local.minute) }
                pickDate = false
            }, enabled = picker.selectedDateMillis != null) { Text("Elegir fecha") }
        }, dismissButton = { TextButton(onClick = { pickDate = false }) { Text("Cancelar") } }) { DatePicker(picker) }
    }
    if (pickTime) {
        val picker = rememberTimePickerState(initialHour = local.hour, initialMinute = local.minute, is24Hour = true)
        AlertDialog(onDismissRequest = { pickTime = false }, title = { Text("Hora de inicio") }, text = { TimeInput(picker) },
            confirmButton = { TextButton(onClick = { model.editSessionDate(pickerDate(form.startedAt), picker.hour, picker.minute); pickTime = false }) { Text("Elegir hora") } },
            dismissButton = { TextButton(onClick = { pickTime = false }) { Text("Cancelar") } })
    }
}
