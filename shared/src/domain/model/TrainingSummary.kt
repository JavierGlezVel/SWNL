package com.app.swnl.domain.model

private const val SEVEN_DAYS = 7L * 24 * 60 * 60 * 1000

data class ExerciseRecord(val name: String, val weightKg: Double)

data class ActivityTotals(
    val sessions: Int,
    val minutes: Long,
    val distanceMeters: Long,
    val volumeKg: Double?,
    val averagePaceSeconds: Double?,
    val measuredRuns: Int,
    val averageEffort: Double?
)

data class TrainingSummary(
    val history: List<TrainingSession>,
    val recent: ActivityTotals,
    val total: ActivityTotals,
    val exerciseRecords: List<ExerciseRecord>,
    val fastestPaceSeconds: Double?,
    val longestDistanceMeters: Int?
)

fun summarizeTraining(
    sessions: List<TrainingSession>,
    sport: SportType,
    nowMillis: Long
): TrainingSummary {
    val history = sessions.filter {
        it.sport == sport && it.status == TrainingStatus.COMPLETED
    }.sortedWith(compareByDescending<TrainingSession> { it.startedAtEpochMillis }
        .thenByDescending { it.id })
    val recent = history.filter {
        it.startedAtEpochMillis in (nowMillis - SEVEN_DAYS)..nowMillis
    }
    val records = history.flatMap { it.recordedExercises }
        .groupBy { it.name.trim().lowercase() }
        .values.map { exercises ->
            val best = exercises.maxBy { it.weightKg }
            ExerciseRecord(best.name.trim(), best.weightKg)
        }.sortedBy { it.name.lowercase() }
    return TrainingSummary(
        history = history,
        recent = totals(recent),
        total = totals(history),
        exerciseRecords = records,
        fastestPaceSeconds = history.mapNotNull { it.averagePaceSeconds() }.minOrNull(),
        longestDistanceMeters = history.mapNotNull { it.distanceMeters }.maxOrNull()
    )
}

private fun totals(sessions: List<TrainingSession>): ActivityTotals {
    val entries = sessions
    val minutes = entries.sumOf { it.durationSeconds } / 60
    val runs = entries.filter { it.distanceMeters != null }
    val distance = runs.sumOf { (it.distanceMeters ?: 0).toLong() }
    val runningSeconds = runs.sumOf { it.durationSeconds }
    val gym = entries.filter { it.recordedExercises.isNotEmpty() }
    val efforts = entries.mapNotNull { it.effort }
    return ActivityTotals(
        sessions = entries.size,
        minutes = minutes,
        distanceMeters = distance,
        volumeKg = if (gym.isEmpty()) null else gym.sumOf { it.volumeKg },
        averagePaceSeconds = if (distance == 0L) null else runningSeconds.toDouble() / (distance / 1000.0),
        measuredRuns = runs.size,
        averageEffort = if (efforts.isEmpty()) null else efforts.average()
    )
}
