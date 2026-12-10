package com.app.swnl.domain.model

import kotlinx.datetime.*
import kotlin.time.Instant

enum class GoalMetric(val title: String, val unit: String) {
    SESSIONS("Sesiones", "sesiones"), MINUTES("Tiempo entrenado", "min"), DISTANCE("Distancia", "km")
}

data class SportGoal(
    val id: String, val sport: SportType, val metric: GoalMetric,
    val target: Double, val start: LocalDate, val end: LocalDate,
) {
    init {
        canonicalUuid(id)
        require(target.isFinite() && target > 0 && target <= 1_000_000) { "Introduce un objetivo mayor que 0 y hasta 1.000.000." }
        require(metric != GoalMetric.SESSIONS || target % 1.0 == 0.0) { "El número de sesiones debe ser entero." }
        require(metric != GoalMetric.DISTANCE || sport == SportType.RUNNING) { "Las metas de distancia son de running." }
        require(start <= end) { "La fecha final debe ser igual o posterior al inicio." }
    }
}

data class GoalProgress(val value: Double, val target: Double) {
    val achieved get() = value >= target
    val fraction get() = (value / target).coerceIn(0.0, 1.0).toFloat()
}

/** A session belongs to the local date on which it started. Pending activity never counts. */
fun SportGoal.progress(sessions: List<TrainingSession>, zone: TimeZone = TimeZone.currentSystemDefault()): GoalProgress {
    val matching = sessions.filter {
        it.sport == sport && it.status == TrainingStatus.COMPLETED &&
            Instant.fromEpochMilliseconds(it.startedAtEpochMillis).toLocalDateTime(zone).date in start..end
    }
    val value = when (metric) {
        GoalMetric.SESSIONS -> matching.size.toDouble()
        GoalMetric.MINUTES -> matching.sumOf { it.durationSeconds }.toDouble() / 60.0
        GoalMetric.DISTANCE -> matching.sumOf { (it.distanceMeters ?: 0).toLong() } / 1000.0
    }
    return GoalProgress(value, target)
}
