package com.app.swnl.feature.progress

import com.app.swnl.domain.model.*
import kotlinx.datetime.*
import kotlin.time.Instant

internal data class TrendPoint(val date: LocalDate, val value: Double)
internal data class ProgressTrends(
    val sessions: List<TrendPoint>, val minutes: List<TrendPoint>,
    val volume: List<TrendPoint>, val weight: List<TrendPoint>,
    val pace: List<TrendPoint>, val weeklyDistance: List<TrendPoint>,
    val performance: List<TrendPoint>, val effort: List<TrendPoint>,
    val exercises: List<String>,
    val physical: List<TrendPoint>, val technical: List<TrendPoint>,
)

/** Calendar-day window including today; missing measurements never become zero. */
internal fun progressTrends(
    history: List<TrainingSession>, sport: SportType, days: Int, now: Long,
    zone: TimeZone, exercise: String?,
): ProgressTrends {
    require(days in 1..366)
    val today = Instant.fromEpochMilliseconds(now).toLocalDateTime(zone).date
    val first = today.minus(days - 1, DateTimeUnit.DAY)
    val entries = history.filter {
        it.sport == sport && it.status == TrainingStatus.COMPLETED && it.startedAtEpochMillis <= now &&
            Instant.fromEpochMilliseconds(it.startedAtEpochMillis).toLocalDateTime(zone).date >= first
    }
    val daily = entries.groupBy { Instant.fromEpochMilliseconds(it.startedAtEpochMillis).toLocalDateTime(zone).date }
    fun measured(value: (List<TrainingSession>) -> Double?): List<TrendPoint> = daily.entries.sortedBy { it.key }.mapNotNull { (date, sessions) ->
        value(sessions)?.let { TrendPoint(date, it) }
    }
    fun average(values: List<Int>): Double? = values.takeIf { it.isNotEmpty() }?.average()
    val weeks = entries.filter { it.distanceMeters != null }.groupBy {
        val date = Instant.fromEpochMilliseconds(it.startedAtEpochMillis).toLocalDateTime(zone).date
        date.minus(date.dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)
    }
    return ProgressTrends(
        sessions = (0 until days).map { offset ->
            val date = first.plus(offset, DateTimeUnit.DAY)
            TrendPoint(date, daily[date].orEmpty().size.toDouble())
        },
        minutes = measured { sessions -> sessions.sumOf { it.durationSeconds } / 60.0 },
        volume = measured { sessions -> sessions.filter { it.recordedExercises.isNotEmpty() }.takeIf { it.isNotEmpty() }?.sumOf { it.volumeKg } },
        weight = measured { sessions -> sessions.flatMap { it.recordedExercises }
            .filter { it.name.trim().equals(exercise, ignoreCase = true) }.maxOfOrNull { it.weightKg } },
        pace = measured { sessions ->
            val runs = sessions.filter { it.distanceMeters != null }
            val meters = runs.sumOf { it.distanceMeters!!.toLong() }
            if (meters == 0L) null else runs.sumOf { it.durationSeconds } / (meters / 1000.0)
        },
        weeklyDistance = weeks.entries.sortedBy { it.key }.map { (date, runs) -> TrendPoint(date, runs.sumOf { it.distanceMeters!!.toLong() } / 1000.0) },
        performance = measured { average(it.mapNotNull { session -> session.perceivedPerformance }) },
        physical = measured { average(it.mapNotNull { session -> session.physicalRating }) },
        technical = measured { average(it.mapNotNull { session -> session.technicalRating }) },
        effort = measured { average(it.mapNotNull { session -> session.effort }) },
        exercises = entries.flatMap { it.recordedExercises }.map { it.name.trim() }.sorted().distinctBy { it.lowercase() },
    )
}
