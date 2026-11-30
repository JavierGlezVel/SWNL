package com.app.swnl.training

import com.app.swnl.data.training.RoomTrainingRepository
import com.app.swnl.domain.model.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.*

/** Alberto's repository scenarios, exercised against the unified real SQLite repository. */
class SportsRepositoryTest {
    private val userA = "11111111-1111-1111-1111-111111111111"
    private val userB = "22222222-2222-2222-2222-222222222222"
    private val gym = TrainingDraft(SportType.GYM, "Fuerza", 60, 1000L)
    private val run = TrainingDraft(SportType.RUNNING, "Carrera", 25, 2000L, distanceMeters = 5000)
    @Test fun runningPaceIsCalculatedCorrectly() { assertEquals(300.0, run.averagePaceSeconds()) }
    @Test fun invalidDurationIsRejected() { assertFailsWith<IllegalArgumentException> { gym.copy(durationMinutes = 0) } }
    @Test fun invalidDistanceIsRejected() {
        assertFailsWith<IllegalArgumentException> { run.copy(distanceMeters = 0) }
        assertFailsWith<IllegalArgumentException> { run.copy(distanceMeters = null) }
        assertFailsWith<IllegalArgumentException> { gym.copy(distanceMeters = 5000) }
    }
    @Test fun trainingCanBeSavedAndRecovered() = runTest {
        val db = testTrainingDatabase()
        try {
            val repo = RoomTrainingRepository(db.sessions(), userA)
            val session = trainingSessionFromDraft(1, gym.copy(gymExercises = listOf(GymExercise("Press", 3, 10, 40.0)), effort = 7)).copy(perceivedPerformance = 4)
            repo.save(session)
            assertEquals(session, repo.observe(SportType.GYM).first().single())
            assertEquals(7, repo.find(session.id)?.effort)
            assertEquals(4, repo.find(session.id)?.perceivedPerformance)
        } finally { db.close() }
    }
    @Test fun accountsAndSportsRemainSeparate() = runTest {
        val db = testTrainingDatabase()
        try {
            val first = RoomTrainingRepository(db.sessions(), userA)
            val second = RoomTrainingRepository(db.sessions(), userB)
            first.save(trainingSessionFromDraft(1, gym))
            assertTrue(second.observe(SportType.GYM).first().isEmpty())
            first.save(trainingSessionFromDraft(2, run))
            second.save(trainingSessionFromDraft(1, gym))
            assertEquals(1, first.observe(SportType.GYM).first().size)
            assertEquals(1, first.observe(SportType.RUNNING).first().size)
            assertTrue(second.observe(SportType.RUNNING).first().isEmpty())
            assertEquals(1, second.observe(SportType.GYM).first().size)
        } finally { db.close() }
    }
}
