package com.app.swnl.domain.model

/** A planned, active or completed session. Times use UTC epoch milliseconds and durations use seconds. */
data class TrainingSession(
    val id: String,
    val sport: SportType,
    val title: String,
    val startedAtEpochMillis: Long,
    val durationSeconds: Long,
    val notes: String = "",
    val perceivedPerformance: Int? = null,
    val status: TrainingStatus = TrainingStatus.COMPLETED,
    val distanceMeters: Int? = null,
    val effort: Int? = null,
    val gymExercises: List<GymExercise> = emptyList(),
    val execution: RoutineExecution? = null,
    val physicalRating: Int? = null,
    val technicalRating: Int? = null,
) {
    val recordedExercises: List<GymExercise> get() = execution?.results() ?: gymExercises
    val volumeKg: Double get() = recordedExercises.sumOf { it.volumeKg }
    fun averagePaceSeconds(): Double? = distanceMeters?.let { durationSeconds / (it / 1000.0) }
    init {
        listOf(physicalRating, technicalRating).forEach { rating ->
            require(rating == null || (rating in 1..5 && sport == SportType.FOOTBALL && status == TrainingStatus.COMPLETED)) {
                "Las valoraciones física y técnica son de 1 a 5 y solo corresponden a sesiones finalizadas de fútbol."
            }
        }
        require(execution == null || (sport == SportType.GYM && status != TrainingStatus.SCHEDULED && gymExercises.isEmpty()))
        require(distanceMeters == null || (sport == SportType.RUNNING && distanceMeters in 1..1_000_000))
        require(effort == null || effort in 1..10)
        require(gymExercises.size <= 50 && (sport == SportType.GYM || gymExercises.isEmpty()))
        require(status == TrainingStatus.COMPLETED || (distanceMeters == null && effort == null && gymExercises.isEmpty())) {
            "Registra los resultados después de finalizar la sesión."
        }

        require(status == TrainingStatus.COMPLETED || perceivedPerformance == null) { "Finaliza la sesión antes de valorarla." }
        require(perceivedPerformance == null || perceivedPerformance in 1..5) { "La valoración debe estar entre 1 y 5." }
        require(UUID_PATTERN.matches(id)) { "Identificador de sesión no válido." }
        require(title.isNotBlank() && title.length <= 120) { "El título debe tener entre 1 y 120 caracteres." }
        require(startedAtEpochMillis >= 0) { "Fecha no válida." }
        require(durationSeconds > 0) { "La duración debe ser positiva." }
        require(notes.length <= 2000) { "Las notas no pueden superar 2000 caracteres." }
    }
}

internal val UUID_PATTERN = Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}")

internal fun canonicalUuid(value: String): String {
    require(UUID_PATTERN.matches(value)) { "Identificador no válido." }
    return value.lowercase()
}

enum class TrainingStatus { SCHEDULED, ACTIVE, COMPLETED }
