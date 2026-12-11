package com.app.swnl.training

import com.app.swnl.domain.model.*
import kotlin.test.*

class TrainingSummaryTest {
    private val day = 86_400_000L
    private val now = 20 * day

    private fun run(id: Long, time: Long, minutes: Int, meters: Int) = trainingSessionFromDraft(id,
        TrainingDraft(SportType.RUNNING, "Carrera", minutes, time, distanceMeters = meters))

    private fun gym(id: Long, time: Long, exercises: List<GymExercise>) = trainingSessionFromDraft(id,
        TrainingDraft(SportType.GYM, "Fuerza", 60, time, gymExercises = exercises))

    @Test fun emptyHistoryDoesNotInventMetrics() {
        val summary = summarizeTraining(emptyList(), SportType.RUNNING, now)
        assertEquals(0, summary.total.sessions)
        assertEquals(0L, summary.recent.minutes)
        assertNull(summary.recent.averagePaceSeconds)
        assertNull(summary.fastestPaceSeconds)
        assertNull(summary.longestDistanceMeters)
        assertNull(summary.recent.averageEffort)
        assertNull(summary.recent.volumeKg)
    }

    @Test fun recentPeriodIsInclusiveAndDoesNotIncludeFutureDates() {
        val sessions = listOf(run(1, now - 7 * day, 30, 5000), run(2, now - 7 * day - 1, 25, 5000),
            run(3, now, 20, 4000), run(4, now + 1, 20, 4000))
        val summary = summarizeTraining(sessions, SportType.RUNNING, now)
        assertEquals(2, summary.recent.sessions)
        assertEquals(50L, summary.recent.minutes)
        assertEquals(4, summary.total.sessions)
    }

    @Test fun runningPaceUsesTotalTimeDividedByTotalDistance() {
        val summary = summarizeTraining(listOf(run(1, now, 25, 5000), run(2, now - day, 60, 10000)), SportType.RUNNING, now)
        assertEquals(15000L, summary.recent.distanceMeters)
        assertEquals(85L, summary.recent.minutes)
        assertEquals(340.0, summary.recent.averagePaceSeconds)
        assertEquals(300.0, summary.fastestPaceSeconds)
        assertEquals(10000, summary.longestDistanceMeters)
    }

    @Test fun gymVolumeAndHighestLoadAreCalculatedFromExercises() {
        val first = gym(1, now - day, listOf(GymExercise("Press banca", 3, 10, 40.0), GymExercise("Remo", 3, 8, 20.0)))
        val second = gym(2, now, listOf(GymExercise("press banca", 2, 8, 50.0)))
        val summary = summarizeTraining(listOf(first, second), SportType.GYM, now)
        assertEquals(2480.0, summary.recent.volumeKg)
        assertEquals(2, summary.exerciseRecords.size)
        assertEquals(50.0, summary.exerciseRecords.first { it.name.lowercase() == "press banca" }.weightKg)
    }

    @Test fun oldGymSessionsWithoutDetailsAreNotTreatedAsZeroVolume() {
        val summary = summarizeTraining(listOf(gym(1, now, emptyList())), SportType.GYM, now)
        assertEquals(1, summary.total.sessions)
        assertNull(summary.total.volumeKg)
        assertTrue(summary.exerciseRecords.isEmpty())
    }

    @Test fun footballEffortIgnoresMissingValuesAndHistoryFiltersSport() {
        val first = trainingSessionFromDraft(1, TrainingDraft(SportType.FOOTBALL, "Técnica", 90, now, effort = 8))
        val second = trainingSessionFromDraft(2, TrainingDraft(SportType.FOOTBALL, "Física", 60, now - day, effort = 6))
        val third = trainingSessionFromDraft(3, TrainingDraft(SportType.FOOTBALL, "Partido", 90, now))
        val summary = summarizeTraining(listOf(second, first, third, run(4, now, 25, 5000)), SportType.FOOTBALL, now)
        assertEquals(listOf(3L, 1L, 2L).map(::legacyTrainingId), summary.history.map { it.id })
        assertEquals(240L, summary.total.minutes)
        assertEquals(7.0, summary.total.averageEffort)
    }
}

class CombinedTrainingSummaryTest {
    @Test fun pendingSessionsAndMissingDistancesDoNotInventResults() {
        val completed = TrainingSession("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa", SportType.RUNNING, "Carrera antigua", 1000, 1800)
        val active = completed.copy(id = "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb", status = TrainingStatus.ACTIVE)
        val planned = completed.copy(id = "cccccccc-cccc-cccc-cccc-cccccccccccc", status = TrainingStatus.SCHEDULED)
        val summary = summarizeTraining(listOf(completed, active, planned), SportType.RUNNING, 10000)
        assertEquals(1, summary.total.sessions)
        assertEquals(0, summary.total.measuredRuns)
        assertNull(summary.total.averagePaceSeconds)
        assertNull(summary.total.averageEffort)
    }
}
