package com.app.swnl.domain.model

data class GymExercise(
    val name: String,
    val sets: Int,
    val reps: Int,
    val weightKg: Double
) {
    init {
        require(name.isNotBlank() && name.length <= 100)
        require(sets in 1..30)
        require(reps in 1..200)
        require(weightKg.isFinite() && weightKg in 0.0..1000.0)
    }

    val volumeKg: Double get() = sets * reps * weightKg
}

data class TrainingDraft(
    val sport: SportType,
    val title: String,
    val durationMinutes: Int,
    val recordedAtEpochMillis: Long,
    val distanceMeters: Int? = null,
    val effort: Int? = null,
    val notes: String = "",
    val gymExercises: List<GymExercise> = emptyList()
) {
    init {
        require(title.isNotBlank() && title.length <= 100)
        require(durationMinutes in 1..1440)
        require(recordedAtEpochMillis > 0)
        require(notes.length <= 500)
        if (sport == SportType.RUNNING) {
            require(distanceMeters != null && distanceMeters > 0)
        } else {
            require(distanceMeters == null)
        }
        require(effort == null || effort in 1..10)
        require(gymExercises.size <= 50)
        require(sport == SportType.GYM || gymExercises.isEmpty())
    }

    fun averagePaceSeconds(): Double? {
        val distance = distanceMeters ?: return null
        return durationMinutes * 60.0 / (distance / 1000.0)
    }

    val volumeKg: Double get() = gymExercises.sumOf { it.volumeKg }
}


/** Stable UUID namespace for records imported from Alberto's numeric-id database. */
fun legacyTrainingId(id: Long): String {
    require(id > 0)
    val hex = id.toString(16).padStart(16, '0')
    return "a1be4700-0000-${hex.take(4)}-${hex.substring(4, 8)}-${hex.substring(8).padStart(12, '0')}"
}

fun trainingSessionFromDraft(id: Long, draft: TrainingDraft): TrainingSession = TrainingSession(
    id = legacyTrainingId(id), sport = draft.sport, title = draft.title,
    startedAtEpochMillis = draft.recordedAtEpochMillis, durationSeconds = draft.durationMinutes * 60L,
    notes = draft.notes, distanceMeters = draft.distanceMeters, effort = draft.effort, gymExercises = draft.gymExercises,
)
