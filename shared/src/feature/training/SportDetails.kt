package com.app.swnl.feature.training

import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

import com.app.swnl.core.design.SwnlOutlinedButton as OutlinedButton
import com.app.swnl.core.design.SwnlTextButton as TextButton

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.app.swnl.domain.model.*

@Composable
internal fun SportDetails(sport: SportType, form: TrainingForm, enabled: Boolean, onChange: (TrainingForm) -> Unit, allowExercises: Boolean = true) {
    var replaceTemplate by remember { mutableStateOf<GymTemplate?>(null) }
    fun applyTemplate(template: GymTemplate) { onChange(form.copy(exercises = template.exercises.map { ExerciseForm(name = it) })) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Resultados de la sesión", style = MaterialTheme.typography.titleLarge)
        Text("Opcionales: registra solo lo que hayas realizado. Los datos ausentes no se inventan.")
        when (sport) {
            SportType.GYM -> if (allowExercises) {
                Text("Plantillas: punto de partida para registrar ejercicios, no rutinas guardadas.", style = MaterialTheme.typography.bodySmall)
                gymTemplates.forEach { template ->
                    OutlinedButton(onClick = { if (form.exercises.isEmpty()) applyTemplate(template) else replaceTemplate = template }, enabled = enabled, modifier = Modifier.fillMaxWidth()) { Text(template.title) }
                }
                Text("Una fila agrupa series con el mismo peso y repeticiones. Para variaciones, añade otra fila.")
                form.exercises.forEachIndexed { index, exercise ->
                    OutlinedCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Ejercicio ${index + 1}")
                            fun update(value: ExerciseForm) = onChange(form.copy(exercises = form.exercises.mapIndexed { i, old -> if (i == index) value else old }))
                            SportField(exercise.name, { update(exercise.copy(name = it)) }, "Ejercicio", enabled)
                            SportField(exercise.sets, { update(exercise.copy(sets = it)) }, "Series", enabled, KeyboardType.Number)
                            SportField(exercise.reps, { update(exercise.copy(reps = it)) }, "Repeticiones por serie", enabled, KeyboardType.Number)
                            SportField(exercise.weight, { update(exercise.copy(weight = it)) }, "Peso (kg; 0 sin carga)", enabled, KeyboardType.Decimal)
                            TextButton(onClick = { onChange(form.copy(exercises = form.exercises.filterIndexed { i, _ -> i != index })) }, enabled = enabled) { Text("Quitar ejercicio") }
                        }
                    }
                }
                OutlinedButton(onClick = { onChange(form.copy(exercises = form.exercises + ExerciseForm())) }, enabled = enabled && form.exercises.size < 50) { Text("Añadir ejercicio") }
            }
            SportType.RUNNING -> SportField(form.distance, { onChange(form.copy(distance = it)) }, "Distancia realizada (km)", enabled, KeyboardType.Decimal)
            SportType.FOOTBALL -> {
                Text("Valora cómo te encontraste y cómo ejecutaste las acciones con balón. Son percepciones personales, no medidas objetivas.")
                FootballRating("Valoración física", "Energía, resistencia y respuesta física durante la sesión.", form.physicalRating, enabled) { onChange(form.copy(physicalRating = it)) }
                FootballRating("Valoración técnica", "Control, pase, conducción o golpeo según lo trabajado.", form.technicalRating, enabled) { onChange(form.copy(technicalRating = it)) }
            }
        }
        SportField(form.effort, { onChange(form.copy(effort = it)) }, "Esfuerzo (1–10, opcional)", enabled, KeyboardType.Number)
        Text("El esfuerzo mide la intensidad que sentiste. Tu valoración de rendimiento (1–5) se guarda por separado.", style = MaterialTheme.typography.bodySmall)
    }
    replaceTemplate?.let { template ->
        AlertDialog(onDismissRequest = { replaceTemplate = null }, title = { Text("¿Sustituir los ejercicios?") }, text = { Text("Se reemplazarán los ejercicios de este borrador por la plantilla ${template.title}.") },
            confirmButton = { TextButton(onClick = { applyTemplate(template); replaceTemplate = null }) { Text("Sustituir") } },
            dismissButton = { TextButton(onClick = { replaceTemplate = null }) { Text("Cancelar") } })
    }
}

@Composable
private fun SportField(value: String, onChange: (String) -> Unit, label: String, enabled: Boolean, keyboard: KeyboardType = KeyboardType.Text) {
    OutlinedTextField(value, onChange, label = { Text(label) }, singleLine = true, enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard), modifier = Modifier.fillMaxWidth())
}

@Composable
internal fun SessionResults(session: TrainingSession) {
    session.distanceMeters?.let { Text("Distancia: ${it / 1000.0} km") }
    session.averagePaceSeconds()?.let { Text("Ritmo: ${paceText(it)}") }
    session.physicalRating?.let { Text("Valoración física: $it/5") }
    session.technicalRating?.let { Text("Valoración técnica: $it/5") }
    session.effort?.let { Text("Esfuerzo: $it/10") }
    session.execution?.let { Text("Series realizadas: ${it.completedSets}/${it.totalSets}") }
    session.recordedExercises.forEach { Text("${it.name}: ${it.sets} × ${it.reps} · ${it.weightKg} kg") }
    if (session.recordedExercises.isNotEmpty()) Text("Volumen total: ${session.volumeKg} kg")
}

@Composable
private fun FootballRating(title: String, description: String, value: Int?, enabled: Boolean, onChange: (Int?) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(description, style = MaterialTheme.typography.bodySmall)
        Text("1 Muy baja · 2 Baja · 3 Media · 4 Buena · 5 Muy buena", style = MaterialTheme.typography.bodySmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            (1..5).forEach { score ->
                FilterChip(selected = value == score, onClick = { onChange(score) }, enabled = enabled,
                    label = { Text(score.toString()) },
                    modifier = Modifier.semantics { contentDescription = "$title: $score de 5" })
            }
        }
        TextButton(onClick = { onChange(null) }, enabled = enabled && value != null) { Text(if (value == null) "Sin valorar" else "Quitar valoración") }
    }
}
