package com.app.swnl.training

import com.app.swnl.domain.model.*
import com.app.swnl.feature.progress.progressTrends
import kotlinx.datetime.*
import kotlin.time.Instant
import kotlin.test.*

class ProgressTrendsTest {
    private val now = Instant.parse("2026-03-30T12:00:00Z").toEpochMilliseconds()
    private val zone = TimeZone.of("Europe/Madrid")
    private fun session(id: Long, date: String, sport: SportType = SportType.RUNNING, meters: Int? = null, minutes: Int = 30) =
        TrainingSession("00000000-0000-0000-0000-${id.toString().padStart(12, '0')}", sport, "Prueba",
            Instant.parse(date).toEpochMilliseconds(), minutes * 60L, distanceMeters = meters)

    @Test fun calendarWindowHandlesDaylightSavingAndFiltersStatusSportAndFuture() {
        val first = session(1, "2026-03-23T23:00:00Z", meters = 1000)
        val old = session(2, "2026-03-23T22:59:59Z", meters = 1000)
        val active = session(3, "2026-03-29T12:00:00Z").copy(status = TrainingStatus.ACTIVE)
        val future = session(4, "2026-03-30T13:00:00Z")
        val other = session(5, "2026-03-29T12:00:00Z", SportType.FOOTBALL)
        val result = progressTrends(listOf(first, old, active, future, other), SportType.RUNNING, 7, now, zone, null)
        assertEquals(7, result.sessions.size)
        assertEquals(LocalDate(2026, 3, 24), result.sessions.first().date)
        assertEquals(1.0, result.sessions.sumOf { it.value })
        assertEquals(1, result.pace.size)
    }

    @Test fun runningPaceIsWeightedAndWeeksStartOnMonday() {
        val result = progressTrends(listOf(
            session(1, "2026-03-29T10:00:00Z", meters = 1000, minutes = 10),
            session(2, "2026-03-29T11:00:00Z", meters = 3000, minutes = 20),
            session(3, "2026-03-30T10:00:00Z", meters = 2000),
            session(4, "2026-03-30T11:00:00Z"),
        ), SportType.RUNNING, 7, now, zone, null)
        assertEquals(450.0, result.pace.first().value)
        assertEquals(listOf(LocalDate(2026, 3, 23), LocalDate(2026, 3, 30)), result.weeklyDistance.map { it.date })
        assertEquals(listOf(4.0, 2.0), result.weeklyDistance.map { it.value })
        assertEquals(900.0, result.pace.last().value)
    }

    @Test fun gymNormalizesExerciseNamesAndOmitsUnrecordedVolume() {
        val first = session(1, "2026-03-29T10:00:00Z", SportType.GYM).copy(gymExercises = listOf(
            GymExercise("Press", 2, 10, 20.0), GymExercise(" press ", 1, 5, 30.0)))
        val blank = session(2, "2026-03-30T10:00:00Z", SportType.GYM)
        val result = progressTrends(listOf(first, blank), SportType.GYM, 30, now, zone, "PRESS")
        assertEquals(1, result.exercises.size)
        assertEquals(30.0, result.weight.single().value)
        assertEquals(550.0, result.volume.single().value)
    }

    @Test fun ratingsAreDailyAveragesAndMissingValuesAreNotZeros() {
        val first = session(1, "2026-03-29T10:00:00Z", SportType.FOOTBALL).copy(perceivedPerformance = 3, effort = 6)
        val second = session(2, "2026-03-29T11:00:00Z", SportType.FOOTBALL).copy(perceivedPerformance = 5, effort = 10)
        val blank = session(3, "2026-03-30T10:00:00Z", SportType.FOOTBALL)
        val result = progressTrends(listOf(blank, second, first), SportType.FOOTBALL, 7, now, zone, null)
        assertEquals(4.0, result.performance.single().value)
        assertEquals(8.0, result.effort.single().value)
        assertEquals(listOf(60.0, 30.0), result.minutes.map { it.value })
        assertEquals(0.0, result.sessions.first().value)
    }

    @Test fun emptyHistoryHasNoInventedMeasurements() {
        val result = progressTrends(emptyList(), SportType.GYM, 90, now, zone, null)
        assertTrue(result.weight.isEmpty())
        assertTrue(result.volume.isEmpty())
        assertTrue(result.pace.isEmpty())
        assertTrue(result.performance.isEmpty())
        assertEquals(0.0, result.sessions.sumOf { it.value })
    }
}
