package com.app.swnl.feature.training

import com.app.swnl.core.design.SwnlButton as Button
import com.app.swnl.core.design.SwnlTextButton as TextButton

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.app.swnl.domain.model.RoutineExecution

@Composable
internal fun RoutineExecutionPanel(
    sessionId: String, execution: RoutineExecution, enabled: Boolean,
    onSave: (Int, Int, String, String, Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("${execution.completedSets} de ${execution.totalSets} series realizadas", style = MaterialTheme.typography.titleLarge)
        Text("Ajusta repeticiones y peso y pulsa Completar serie. Cada serie confirmada se guarda; puedes salir y retomarla desde Activas.")
        execution.exercises.forEachIndexed { exerciseIndex, exercise ->
            Text(exercise.name, style = MaterialTheme.typography.titleMedium)
            exercise.series.forEachIndexed { setIndex, series ->
                var reps by rememberSaveable(sessionId, exerciseIndex, setIndex, series) { mutableStateOf(series.reps.toString()) }
                var weight by rememberSaveable(sessionId, exerciseIndex, setIndex, series) { mutableStateOf(series.weightKg.toString()) }
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Serie ${setIndex + 1} · ${if (series.completed) "Realizada" else "Pendiente"}")
                        if (series.completed) {
                            Text("${series.reps} repeticiones · ${series.weightKg} kg")
                            TextButton(onClick = { onSave(exerciseIndex, setIndex, series.reps.toString(), series.weightKg.toString(), false) }, enabled = enabled) { Text("Desmarcar para corregir") }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(reps, { reps = it }, label = { Text("Repeticiones") }, enabled = enabled, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(weight, { weight = it }, label = { Text("Peso (kg)") }, enabled = enabled, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                            }
                            Button(onClick = { onSave(exerciseIndex, setIndex, reps, weight, true) }, enabled = enabled) { Text("Completar serie") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ActiveRoutineTime(startedAt: Long) {
    var seconds by remember(startedAt) { mutableStateOf(0L) }
    LaunchedEffect(startedAt) {
        while (true) {
            seconds = ((kotlin.time.Clock.System.now().toEpochMilliseconds() - startedAt) / 1000).coerceAtLeast(0)
            kotlinx.coroutines.delay(1000)
        }
    }
    Text("Tiempo transcurrido: ${durationLabel(seconds)}")
}
