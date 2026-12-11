package com.app.swnl.feature.training

import com.app.swnl.domain.model.GymExercise
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.TrainingDraft
import kotlin.math.roundToInt
import kotlin.math.roundToLong

data class ExerciseForm(
    val name: String = "",
    val sets: String = "",
    val reps: String = "",
    val weight: String = ""
)

data class TrainingForm(
    val title: String = "",
    val duration: String = "",
    val distance: String = "",
    val effort: String = "",
    val notes: String = "",
    val exercises: List<ExerciseForm> = listOf(ExerciseForm()),
    val physicalRating: Int? = null,
    val technicalRating: Int? = null,
) {
    fun toDraft(sport: SportType, now: Long): TrainingDraft {
        require(title.trim().isNotEmpty() && title.trim().length <= 100) { "Introduce un nombre de hasta 100 caracteres." }
        val minutes = duration.trim().toIntOrNull()
        require(minutes != null && minutes in 1..1440) { "Introduce una duración válida (1–1440 minutos)." }
        require(notes.trim().length <= 500) { "Las observaciones no pueden superar 500 caracteres." }
        val distanceMeters = if (sport == SportType.RUNNING) {
            val km = distance.trim().replace(',', '.').toDoubleOrNull()
            require(km != null && km.isFinite() && km in 0.001..1000.0) { "Introduce una distancia válida (0,001–1000 km)." }
            (km * 1000).roundToInt()
        } else null
        val effortValue = if (effort.isBlank()) null else effort.trim().toIntOrNull().also {
            require(it != null && it in 1..10) { "El esfuerzo debe estar entre 1 y 10." }
        }
        val gymExercises = if (sport == SportType.GYM) {
            require(exercises.isNotEmpty() && exercises.size <= 50) { "Añade entre 1 y 50 ejercicios." }
            exercises.mapIndexed { index, entry ->
                val prefix = "Ejercicio ${index + 1}: "
                val name = entry.name.trim()
                val sets = entry.sets.trim().toIntOrNull()
                val reps = entry.reps.trim().toIntOrNull()
                val weight = entry.weight.trim().replace(',', '.').toDoubleOrNull()
                require(name.isNotEmpty() && name.length <= 100) { prefix + "introduce un nombre." }
                require(sets != null && sets in 1..30) { prefix + "series entre 1 y 30." }
                require(reps != null && reps in 1..200) { prefix + "repeticiones entre 1 y 200." }
                require(weight != null && weight.isFinite() && weight in 0.0..1000.0) { prefix + "peso válido (0–1000 kg)." }
                GymExercise(name, sets, reps, weight)
            }
        } else emptyList()
        return TrainingDraft(sport, title.trim(), minutes, now, distanceMeters, effortValue, notes.trim(), gymExercises)
    }
}

data class GymTemplate(val title: String, val exercises: List<String>)

val gymTemplates = listOf(
    GymTemplate("Empuje", listOf("Press banca", "Press militar", "Extensión de tríceps")),
    GymTemplate("Tirón", listOf("Jalón al pecho", "Remo", "Curl de bíceps")),
    GymTemplate("Pierna", listOf("Sentadilla", "Prensa", "Curl femoral"))
)

fun paceText(seconds: Double): String {
    val rounded = seconds.roundToLong()
    return "${rounded / 60}:${(rounded % 60).toString().padStart(2, '0')} min/km"
}

// Existing sessions and incomplete historical records may legitimately have no sport details.
data class SportResults(val distanceMeters: Int?, val effort: Int?, val exercises: List<com.app.swnl.domain.model.GymExercise>, val physicalRating: Int? = null, val technicalRating: Int? = null)

fun TrainingForm.sportResults(sport: SportType): SportResults {
    listOf(physicalRating, technicalRating).forEach { rating ->
        require(rating == null || (sport == SportType.FOOTBALL && rating in 1..5)) { "Las valoraciones de fútbol deben estar entre 1 y 5." }
    }
    val declaredEffort = effort.trim().takeIf { it.isNotEmpty() }?.let {
        requireNotNull(it.toIntOrNull()?.takeIf { value -> value in 1..10 }) { "El esfuerzo debe estar entre 1 y 10." }
    }
    val normalized = copy(title = "Detalles", duration = "1", notes = "", effort = "")
    val draft = when {
        sport == SportType.RUNNING && distance.isNotBlank() -> normalized.toDraft(sport, 1)
        sport == SportType.GYM && exercises.isNotEmpty() -> normalized.toDraft(sport, 1)
        else -> null
    }
    return SportResults(draft?.distanceMeters, declaredEffort, draft?.gymExercises ?: emptyList(), physicalRating, technicalRating)
}

fun com.app.swnl.domain.model.TrainingSession.detailsForm() = TrainingForm(
    distance = distanceMeters?.let { (it / 1000.0).toString() } ?: "",
    effort = effort?.toString() ?: "",
    physicalRating = physicalRating, technicalRating = technicalRating,
    exercises = gymExercises.map { ExerciseForm(it.name, it.sets.toString(), it.reps.toString(), it.weightKg.toString()) },
)
