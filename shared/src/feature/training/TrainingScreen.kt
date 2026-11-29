package com.app.swnl.feature.training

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
import kotlin.time.Instant

@Composable
fun TrainingScreen(sport: SportType, model: TrainingViewModel, state: TrainingState) {
    var confirmDelete by rememberSaveable(state.selected?.id) { mutableStateOf(false) }
    var confirmDiscard by rememberSaveable { mutableStateOf(false) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().imePadding(),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 26.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(if (state.creating) "Registrar sesión" else if (state.selected != null) "Detalle de sesión" else "Entrenar", style = MaterialTheme.typography.headlineLarge)
            Text(sport.title, color = MaterialTheme.colorScheme.primary)
        }
        if (state.creating) {
            item { Text("Registra una sesión que acabas de terminar. Calcularemos el inicio a partir de su duración.") }
            item {
                OutlinedTextField(state.title, { model.edit(title = it) }, label = { Text("Título") }, enabled = !state.busy, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
            item {
                OutlinedTextField(state.minutes, { model.edit(minutes = it) }, label = { Text("Duración en minutos") }, enabled = !state.busy, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
            }
            item {
                OutlinedTextField(state.notes, { model.edit(notes = it) }, label = { Text("Notas (opcional)") }, enabled = !state.busy, minLines = 3, modifier = Modifier.fillMaxWidth())
            }
            item { PerformanceSelector(state.perceivedPerformance, !state.busy, model::rate) }
            item {
                Button(onClick = model::save, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text(if (state.busy) "Guardando…" else "Guardar sesión") }
                TextButton(onClick = { if (state.title.isNotEmpty() || state.minutes.isNotEmpty() || state.notes.isNotEmpty() || state.perceivedPerformance != null) confirmDiscard = true else model.close() }, enabled = !state.busy) { Text("Cancelar") }
            }
        } else if (state.selected != null) {
            val session = state.selected
            item {
                Text(session.title, style = MaterialTheme.typography.titleLarge)
                Text("Duración: ${session.durationSeconds / 60} min")
                Text("Inicio (UTC): ${Instant.fromEpochMilliseconds(session.startedAtEpochMillis).toString().take(16).replace('T', ' ')}")
                Text(session.notes.ifBlank { "Sin notas" })
            }
            item {
                Column {
                    Text("La valoración se guarda al seleccionarla.")
                    PerformanceSelector(session.perceivedPerformance, !state.busy, model::saveRating)
                }
            }
            item {
                TextButton(onClick = model::close, enabled = !state.busy) { Text("Volver a las sesiones") }
                OutlinedButton(onClick = { confirmDelete = true }, enabled = !state.busy) { Text("Eliminar sesión") }
            }
        } else {
            item {
                Text("Tu diario de sesiones terminadas. Los registros se guardan en este dispositivo para tu cuenta.")
                Button(onClick = model::create, modifier = Modifier.fillMaxWidth()) { Text("Registrar sesión") }
            }
            if (state.loading) item { CircularProgressIndicator() }
            if (state.loadError != null) item {
                Text(state.loadError, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = model::load) { Text("Reintentar") }
            }
            if (!state.loading && state.loadError == null && state.sessions.isEmpty()) item {
                Text("Todavía no tienes sesiones de ${sport.title}. Registra la primera cuando termines de entrenar.")
            }
            items(state.sessions, key = { it.id }) { session ->
                OutlinedCard(onClick = { model.select(session) }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(session.title, style = MaterialTheme.typography.titleMedium)
                        Text("${session.durationSeconds / 60} min · ${Instant.fromEpochMilliseconds(session.startedAtEpochMillis).toString().take(10)} (UTC)")
                        Text("Ver detalle", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
        if (state.actionError != null) item { Text(state.actionError, color = MaterialTheme.colorScheme.error) }
    }
    if (confirmDelete) AlertDialog(
        onDismissRequest = { confirmDelete = false },
        title = { Text("¿Eliminar esta sesión?") },
        text = { Text("Se eliminará del diario de este dispositivo. Esta acción no se puede deshacer.") },
        confirmButton = { TextButton(onClick = { confirmDelete = false; model.delete() }) { Text("Eliminar") } },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") } },
    )
    if (confirmDiscard) AlertDialog(
        onDismissRequest = { confirmDiscard = false },
        title = { Text("¿Descartar el borrador?") },
        text = { Text("Los datos de esta sesión aún no se han guardado.") },
        confirmButton = { TextButton(onClick = { confirmDiscard = false; model.close() }) { Text("Descartar") } },
        dismissButton = { TextButton(onClick = { confirmDiscard = false }) { Text("Seguir editando") } },
    )
}

@Composable
private fun PerformanceSelector(value: Int?, enabled: Boolean, onSelect: (Int?) -> Unit) {
    Column(modifier = Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Rendimiento percibido (opcional)", style = MaterialTheme.typography.titleMedium)
        Text("¿Cómo valoras tu rendimiento? No es la intensidad del esfuerzo.")
        listOf("Sin valorar", "1 · Muy mal", "2 · Mal", "3 · Normal", "4 · Bien", "5 · Muy bien").forEachIndexed { index, label ->
            val rating = index.takeIf { it > 0 }
            Row(
                modifier = Modifier.fillMaxWidth().selectable(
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
