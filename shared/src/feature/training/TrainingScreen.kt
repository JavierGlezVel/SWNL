package com.app.swnl.feature.training

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.app.swnl.core.design.*
import com.app.swnl.data.training.rememberTrainingRepository
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.UserProfile
import com.app.swnl.domain.model.TrainingSession
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.time.ExperimentalTime

@Composable
fun TrainingScreen(profile: UserProfile, userId: String) {
    val repository = rememberTrainingRepository(userId)
    val model = viewModel<TrainingViewModel>(key = "training-$userId-${profile.sport.name}") {
        TrainingViewModel(repository, profile.sport)
    }
    val state by model.state.collectAsStateWithLifecycle()
    TrainingContent(profile.sport, state, model)
}

@OptIn(ExperimentalTime::class)
@Composable
private fun TrainingContent(sport: SportType, state: TrainingUiState, model: TrainingViewModel) {
    val accent = when (sport) {
        SportType.GYM -> SwnlGreen
        SportType.RUNNING -> SwnlBlue
        SportType.FOOTBALL -> SwnlOrange
    }
    val form = state.form
    val enabled = !state.busy
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()
                .verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("SWNL", color = SwnlGreen, fontWeight = FontWeight.Black)
            Text(sport.title.uppercase(), color = accent, style = MaterialTheme.typography.labelLarge)
            Text(when (sport) {
                SportType.GYM -> "Registra tu entrenamiento"
                SportType.RUNNING -> "Registra tu carrera"
                SportType.FOOTBALL -> "Registra tu sesión"
            }, style = MaterialTheme.typography.headlineLarge)
            Text("Anota lo que has realizado hoy. Los registros se guardan en este dispositivo.", color = SwnlTextSecondary)

            if (sport == SportType.GYM) {
                Text("Plantillas de ejercicios", style = MaterialTheme.typography.titleMedium)
                Text("Si eliges una plantilla, sustituirá los ejercicios del formulario. También puedes escribir los tuyos.", style = MaterialTheme.typography.bodySmall, color = SwnlTextSecondary)
                gymTemplates.forEach { template ->
                    OutlinedButton(onClick = {
                        model.edit(form.copy(title = template.title, exercises = template.exercises.map { ExerciseForm(name = it) }))
                    }, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Text(template.title)
                    }
                }
            }
            if (sport == SportType.FOOTBALL) {
                Text("Tipo de sesión", style = MaterialTheme.typography.titleMedium)
                listOf("Física", "Técnica", "Táctica", "Partido").forEach { type ->
                    OutlinedButton(onClick = { model.edit(form.copy(title = type)) }, enabled = enabled,
                        modifier = Modifier.fillMaxWidth()) {
                        Text(if (form.title == type) "$type ✓" else type)
                    }
                }
            }
            TrainingField(form.title, { model.edit(form.copy(title = it)) }, if (sport == SportType.FOOTBALL) "Tipo de sesión o nombre" else "Nombre del entrenamiento", enabled)
            TrainingField(form.duration, { model.edit(form.copy(duration = it)) }, "Duración (minutos)", enabled, KeyboardType.Number)
            if (sport == SportType.RUNNING) {
                TrainingField(form.distance, { model.edit(form.copy(distance = it)) }, "Distancia (km)", enabled, KeyboardType.Decimal)
                val km = form.distance.trim().replace(',', '.').toDoubleOrNull()
                val minutes = form.duration.trim().toIntOrNull()
                if (km != null && km.isFinite() && km in 0.001..1000.0 && minutes != null && minutes in 1..1440) {
                    Text("Ritmo aproximado: ${paceText(minutes * 60.0 / km)}", color = accent)
                }
            }
            if (sport == SportType.GYM) {
                Text("Ejercicios realizados", style = MaterialTheme.typography.titleLarge)
                Text("Si cambias el peso o las repeticiones entre series, añade otra fila del mismo ejercicio.", color = SwnlTextSecondary, style = MaterialTheme.typography.bodySmall)
                form.exercises.forEachIndexed { index, exercise ->
                    Card(colors = CardDefaults.cardColors(containerColor = SwnlSurfaceElevated), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Ejercicio ${index + 1}", color = accent, style = MaterialTheme.typography.titleMedium)
                            fun update(value: ExerciseForm) {
                                model.edit(form.copy(exercises = form.exercises.mapIndexed { i, entry -> if (i == index) value else entry }))
                            }
                            TrainingField(exercise.name, { update(exercise.copy(name = it)) }, "Nombre del ejercicio", enabled)
                            TrainingField(exercise.sets, { update(exercise.copy(sets = it)) }, "Series", enabled, KeyboardType.Number)
                            TrainingField(exercise.reps, { update(exercise.copy(reps = it)) }, "Repeticiones por serie", enabled, KeyboardType.Number)
                            TrainingField(exercise.weight, { update(exercise.copy(weight = it)) }, "Peso por serie (kg; 0 sin carga)", enabled, KeyboardType.Decimal)
                            TextButton(onClick = { model.edit(form.copy(exercises = form.exercises.filterIndexed { i, _ -> i != index })) }, enabled = enabled && form.exercises.size > 1) {
                                Text("Quitar ejercicio")
                            }
                        }
                    }
                }
                OutlinedButton(onClick = { model.edit(form.copy(exercises = form.exercises + ExerciseForm())) }, enabled = enabled && form.exercises.size < 50, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text("+ Añadir ejercicio")
                }
            }
            TrainingField(form.effort, { model.edit(form.copy(effort = it)) }, "Esfuerzo (1–10, opcional)", enabled, KeyboardType.Number)
            OutlinedTextField(value = form.notes, onValueChange = { model.edit(form.copy(notes = it)) }, label = { Text("Sensaciones u observaciones (opcional)") }, enabled = enabled, modifier = Modifier.fillMaxWidth(), minLines = 2)
            Button(onClick = { model.save(Clock.System.now().toEpochMilliseconds()) }, enabled = enabled && state.sessions != null,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(if (state.busy) "PROCESANDO..." else "GUARDAR ENTRENAMIENTO")
            }
            state.notice?.let { Text(it, color = SwnlGreen) }
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (state.busy) CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally), color = accent)
            if (state.sessions == null && !state.busy) {
                OutlinedButton(onClick = model::load, modifier = Modifier.fillMaxWidth()) { Text("Reintentar carga") }
            }
            HorizontalDivider()
            Text("Historial de ${sport.title}", style = MaterialTheme.typography.titleLarge)
            val sessions = state.sessions
            if (sessions != null) {
                Text("${sessions.size} sesiones registradas", color = SwnlTextSecondary)
                if (sessions.isEmpty()) Text("Todavía no has guardado entrenamientos.")
                sessions.take(10).forEach { SessionCard(it) }
                if (sessions.size > 10) Text("Se muestran las 10 sesiones más recientes. El resto se conserva en la base de datos.", color = SwnlTextSecondary)
            }
        }
    }
}

@Composable
private fun TrainingField(value: String, onChange: (String) -> Unit, label: String, enabled: Boolean, keyboard: KeyboardType = KeyboardType.Text) {
    OutlinedTextField(value = value, onValueChange = onChange, label = { Text(label) }, singleLine = true,
        enabled = enabled, keyboardOptions = KeyboardOptions(keyboardType = keyboard), modifier = Modifier.fillMaxWidth())
}

@OptIn(ExperimentalTime::class)
@Composable
private fun SessionCard(session: TrainingSession) {
    val training = session.training
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = SwnlSurfaceElevated)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(training.title, style = MaterialTheme.typography.titleMedium)
            Text(Instant.fromEpochMilliseconds(training.recordedAtEpochMillis).toString().take(16).replace('T', ' ') + " UTC", style = MaterialTheme.typography.bodySmall, color = SwnlTextSecondary)
            Text("${training.durationMinutes} min")
            training.distanceMeters?.let { Text("${it / 1000.0} km") }
            training.averagePaceSeconds()?.let { Text("Ritmo: ${paceText(it)}") }
            training.effort?.let { Text("Esfuerzo: $it/10") }
            training.gymExercises.forEach { exercise ->
                Text("${exercise.name}: ${exercise.sets} × ${exercise.reps} · ${exercise.weightKg} kg")
            }
            if (training.gymExercises.isNotEmpty()) Text("Volumen: ${training.volumeKg} kg")
            if (training.notes.isNotBlank()) Text(training.notes, color = SwnlTextSecondary)
        }
    }
}
