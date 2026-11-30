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
) {
    init {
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
