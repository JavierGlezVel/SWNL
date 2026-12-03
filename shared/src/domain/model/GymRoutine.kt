package com.app.swnl.domain.model

/** A reusable plan, not a completed training session. */
data class GymRoutine(
    val id: String,
    val name: String,
    val exercises: List<GymExercise>,
) {
    init {
        canonicalUuid(id)
        require(name.isNotBlank() && name.length <= 100) { "Introduce un nombre de hasta 100 caracteres." }
        require(exercises.size in 1..50) { "Añade entre 1 y 50 ejercicios." }
    }
}
