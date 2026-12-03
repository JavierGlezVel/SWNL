package com.app.swnl.feature.routines

import com.app.swnl.domain.model.GymRoutine
import com.app.swnl.domain.model.SportType
import com.app.swnl.feature.training.ExerciseForm
import com.app.swnl.feature.training.TrainingForm
import com.app.swnl.feature.training.sportResults

data class GymRoutineForm(
    val id: String? = null,
    val name: String = "",
    val exercises: List<ExerciseForm> = listOf(ExerciseForm()),
) {
    fun toRoutine(newId: () -> String): GymRoutine {
        require(name.trim().length in 1..100) { "Introduce un nombre de hasta 100 caracteres." }
        require(exercises.size in 1..50) { "Añade entre 1 y 50 ejercicios." }
        val results = TrainingForm(exercises = exercises).sportResults(SportType.GYM)
        return GymRoutine(id ?: newId(), name.trim(), results.exercises)
    }
}

internal fun GymRoutine.exerciseForms() = exercises.map {
    ExerciseForm(it.name, it.sets.toString(), it.reps.toString(), it.weightKg.toString())
}

internal fun GymRoutine.editForm() = GymRoutineForm(id, name, exerciseForms())
