package com.app.swnl.feature.routines

import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics

import com.app.swnl.core.design.spacedItem

import com.app.swnl.core.design.SwnlButton as Button
import com.app.swnl.core.design.SwnlOutlinedButton as OutlinedButton
import com.app.swnl.core.design.SwnlTextButton as TextButton

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.app.swnl.core.design.SwnlSurfaceElevated
import com.app.swnl.domain.model.GymRoutine
import com.app.swnl.feature.training.ExerciseForm
import com.app.swnl.feature.training.gymTemplates

@Composable
internal fun GymRoutineLibrary(
    state: GymRoutineState,
    model: GymRoutineViewModel,
    onBack: () -> Unit,
    onUse: (GymRoutine) -> Unit,
    onStart: (GymRoutine) -> Unit,
) {
    var deleting by remember { mutableStateOf<GymRoutine?>(null) }
    var confirmDiscard by remember { mutableStateOf(false) }
    val form = state.form
    LazyColumn(
        modifier = Modifier.fillMaxSize().imePadding(),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 26.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        spacedItem {
            TextButton(onClick = { if (form == null) onBack() else confirmDiscard = true }, enabled = !state.busy) {
                Text(if (form == null) "Volver a Entrenar" else "Cancelar edición")
            }
            Text(if (form == null) "Mis rutinas" else "Configurar rutina", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() })
            Text("Guarda tus ejercicios habituales y reutilízalos al registrar una sesión.")
        }
        if (form == null) {
            spacedItem {
                Button(onClick = model::create, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Crear rutina") }
                if (state.loading) CircularProgressIndicator()
                if (state.loadError != null) {
                    Text(state.loadError, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = model::load) { Text("Reintentar") }
                } else if (!state.loading && state.routines.isEmpty()) Text("Todavía no tienes rutinas guardadas.")
            }
            if (!state.loading && state.loadError == null) items(state.routines, key = { it.id }) { routine ->
                Card(colors = CardDefaults.cardColors(containerColor = SwnlSurfaceElevated), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(routine.name, style = MaterialTheme.typography.titleLarge)
                        routine.exercises.forEach { exercise -> Text("${exercise.name}: ${exercise.sets} × ${exercise.reps} · ${exercise.weightKg} kg") }
                        Button(onClick = { onStart(routine) }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Empezar rutina") }
                        OutlinedButton(onClick = { onUse(routine) }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Registrar con esta rutina") }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { model.open(routine) }, enabled = !state.busy) { Text("Editar") }
                            TextButton(onClick = { deleting = routine }, enabled = !state.busy) { Text("Eliminar") }
                        }
                    }
                }
            }
        } else {
            spacedItem {
                RoutineField(form.name, { model.edit(form.copy(name = it)) }, "Nombre de la rutina", !state.busy)
                if (form.exercises.size == 1 && form.exercises.single() == ExerciseForm()) {
                    Text("Partir de una plantilla (opcional)")
                    gymTemplates.forEach { template ->
                        OutlinedButton(onClick = { model.edit(form.copy(exercises = template.exercises.map { ExerciseForm(name = it) })) }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text(template.title) }
                    }
                }
            }
            items(form.exercises.size) { index ->
                val exercise = form.exercises[index]
                fun update(value: ExerciseForm) = model.edit(form.copy(exercises = form.exercises.mapIndexed { i, old -> if (i == index) value else old }))
                Card(colors = CardDefaults.cardColors(containerColor = SwnlSurfaceElevated), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Ejercicio ${index + 1}", style = MaterialTheme.typography.titleMedium)
                        RoutineField(exercise.name, { update(exercise.copy(name = it)) }, "Ejercicio", !state.busy)
                        RoutineField(exercise.sets, { update(exercise.copy(sets = it)) }, "Series", !state.busy, KeyboardType.Number)
                        RoutineField(exercise.reps, { update(exercise.copy(reps = it)) }, "Repeticiones por serie", !state.busy, KeyboardType.Number)
                        RoutineField(exercise.weight, { update(exercise.copy(weight = it)) }, "Peso (kg; 0 sin carga)", !state.busy, KeyboardType.Decimal)
                        TextButton(onClick = { model.edit(form.copy(exercises = form.exercises.filterIndexed { i, _ -> i != index })) }, enabled = !state.busy && form.exercises.size > 1) { Text("Quitar ejercicio") }
                    }
                }
            }
            spacedItem {
                OutlinedButton(onClick = { model.edit(form.copy(exercises = form.exercises + ExerciseForm())) }, enabled = !state.busy && form.exercises.size < 50, modifier = Modifier.fillMaxWidth()) { Text("Añadir ejercicio") }
            }
        }
        if (state.actionError != null) spacedItem { Text(state.actionError, color = MaterialTheme.colorScheme.error) }
        if (form != null) spacedItem {
            Button(onClick = model::save, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text(if (state.busy) "Guardando…" else "Guardar rutina") }
            TextButton(onClick = { confirmDiscard = true }, enabled = !state.busy) { Text("Cancelar") }
        }
    }
    deleting?.let { routine ->
        AlertDialog(onDismissRequest = { deleting = null }, title = { Text("¿Eliminar ${routine.name}?") },
            text = { Text("Solo se elimina la rutina. Tus entrenamientos ya registrados no cambiarán.") },
            confirmButton = { TextButton(onClick = { deleting = null; model.delete(routine.id) }) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancelar") } })
    }
    if (confirmDiscard) AlertDialog(onDismissRequest = { confirmDiscard = false }, title = { Text("¿Descartar cambios?") },
        text = { Text("Los cambios que no hayas guardado se perderán.") },
        confirmButton = { TextButton(onClick = { confirmDiscard = false; model.cancel() }) { Text("Descartar") } },
        dismissButton = { TextButton(onClick = { confirmDiscard = false }) { Text("Seguir editando") } })
}

@Composable
private fun RoutineField(value: String, onChange: (String) -> Unit, label: String, enabled: Boolean, keyboard: KeyboardType = KeyboardType.Text) {
    OutlinedTextField(value, onChange, label = { Text(label) }, enabled = enabled, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard), modifier = Modifier.fillMaxWidth())
}

@Composable
internal fun SavedRoutinePicker(state: GymRoutineState, enabled: Boolean, onChoose: (GymRoutine) -> Unit) {
    var picking by remember { mutableStateOf(false) }
    OutlinedButton(onClick = { picking = true }, enabled = enabled && !state.loading && state.loadError == null && state.routines.isNotEmpty(), modifier = Modifier.fillMaxWidth()) {
        Text("Cargar rutina guardada")
    }
    if (picking) AlertDialog(onDismissRequest = { picking = false }, title = { Text("Elegir rutina") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Al elegir una rutina se sustituirán los ejercicios de este borrador. Puedes ajustar las cargas antes de guardar.")
            LazyColumn(Modifier.heightIn(max = 280.dp)) {
                items(state.routines, key = { it.id }) { routine ->
                    TextButton(onClick = { picking = false; onChoose(routine) }, enabled = enabled, modifier = Modifier.fillMaxWidth()) { Text(routine.name) }
                }
            }
        }
    }, confirmButton = { TextButton(onClick = { picking = false }) { Text("Cancelar") } })
}
