package com.app.swnl.training

import com.app.swnl.data.training.RoomTrainingRepository
import com.app.swnl.data.training.TrainingDao
import com.app.swnl.data.training.TrainingEntity
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.TrainingDraft
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class TrainingRepositoryTest {

    private val userA =
        "11111111-1111-1111-1111-111111111111"

    private val userB =
        "22222222-2222-2222-2222-222222222222"

    private val gymTraining = TrainingDraft(
        sport = SportType.GYM,
        title = "Entrenamiento de fuerza",
        durationMinutes = 60,
        recordedAtEpochMillis = 1000L
    )

    private val runningTraining = TrainingDraft(
        sport = SportType.RUNNING,
        title = "Carrera de 5 km",
        durationMinutes = 25,
        recordedAtEpochMillis = 2000L,
        distanceMeters = 5000
    )

    @Test
    fun runningPaceIsCalculatedCorrectly() {

        assertEquals(
            300.0,
            runningTraining.averagePaceSeconds()
        )
    }

    @Test
    fun invalidDurationIsRejected() {

        assertFailsWith<IllegalArgumentException> {
            gymTraining.copy(
                durationMinutes = 0
            )
        }
    }

    @Test
    fun invalidDistanceIsRejected() {

        assertFailsWith<IllegalArgumentException> {
            runningTraining.copy(
                distanceMeters = 0
            )
        }

        assertFailsWith<IllegalArgumentException> {
            runningTraining.copy(
                distanceMeters = null
            )
        }

        assertFailsWith<IllegalArgumentException> {
            gymTraining.copy(
                distanceMeters = 5000
            )
        }
    }

    @Test
    fun trainingCanBeSavedAndRecovered() = runTest {

        val dao = FakeTrainingDao()

        val repository = RoomTrainingRepository(
            dao,
            userA
        )

        val id = repository.save(gymTraining)

        val sessions = repository.getSessions(
            SportType.GYM
        )

        assertEquals(1, sessions.size)

        assertEquals(
            id,
            sessions.first().id
        )

        assertEquals(
            gymTraining,
            sessions.first().training
        )
    }

    @Test
    fun accountsAndSportsRemainSeparate() = runTest {

        val dao = FakeTrainingDao()

        val first = RoomTrainingRepository(
            dao,
            userA
        )

        val second = RoomTrainingRepository(
            dao,
            userB
        )

        first.save(gymTraining)

        assertTrue(
            second.getSessions(
                SportType.GYM
            ).isEmpty()
        )

        first.save(runningTraining)
        second.save(gymTraining)

        assertEquals(
            1,
            first.getSessions(
                SportType.GYM
            ).size
        )

        assertEquals(
            1,
            first.getSessions(
                SportType.RUNNING
            ).size
        )

        assertTrue(
            second.getSessions(
                SportType.RUNNING
            ).isEmpty()
        )

        assertEquals(
            1,
            second.getSessions(
                SportType.GYM
            ).size
        )
    }
}

private class FakeTrainingDao : TrainingDao {

    private val sessions =
        mutableListOf<TrainingEntity>()

    private var nextId = 1L

    override suspend fun insert(
        training: TrainingEntity
    ): Long {

        val id = nextId++

        sessions.add(
            training.copy(id = id)
        )

        return id
    }

    override suspend fun getSessions(
        userId: String,
        sport: String
    ): List<TrainingEntity> {

        return sessions
            .filter {
                it.userId == userId &&
                        it.sport == sport
            }
            .sortedWith(
                compareByDescending<TrainingEntity> {
                    it.recordedAtEpochMillis
                }.thenByDescending {
                    it.id
                }
            )
    }
}