package com.app.swnl.training

import com.app.swnl.data.training.RoomTrainingRepository
import com.app.swnl.data.training.TrainingDatabase
import com.app.swnl.domain.model.TrainingStatus
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.TrainingSession
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.*

internal expect fun testTrainingDatabase(): TrainingDatabase

class TrainingRepositoryTest {
    private val ownerA = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"
    private val ownerB = "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb"
    private val session = TrainingSession(
        id = "cccccccc-cccc-cccc-cccc-cccccccccccc",
        sport = SportType.GYM,
        title = "Fuerza",
        startedAtEpochMillis = 1_700_000_000_000,
        durationSeconds = 3600,
        notes = "Sesión de prueba",
    )

    @Test fun invalidSessionsAreRejectedBeforeWriting() {
        assertFailsWith<IllegalArgumentException> { session.copy(status = TrainingStatus.ACTIVE, perceivedPerformance = 4) }
        assertFailsWith<IllegalArgumentException> { session.copy(status = TrainingStatus.SCHEDULED, perceivedPerformance = 4) }
        assertFailsWith<IllegalArgumentException> { session.copy(perceivedPerformance = 0) }
        assertFailsWith<IllegalArgumentException> { session.copy(perceivedPerformance = 6) }
        assertFailsWith<IllegalArgumentException> { session.copy(id = "invalid") }
        assertFailsWith<IllegalArgumentException> { session.copy(title = "   ") }
        assertFailsWith<IllegalArgumentException> { session.copy(title = "a".repeat(121)) }
        assertFailsWith<IllegalArgumentException> { session.copy(durationSeconds = 0) }
        assertFailsWith<IllegalArgumentException> { session.copy(startedAtEpochMillis = -1) }
        assertFailsWith<IllegalArgumentException> { session.copy(notes = "a".repeat(2001)) }
    }

    @Test fun accountsCannotReadChangeOrDeleteEachOthersSessions() = runTest {
        val database = testTrainingDatabase()
        try {
            val first = RoomTrainingRepository(database.sessions(), ownerA)
            val second = RoomTrainingRepository(database.sessions(), ownerB)
            first.save(session)
            assertNull(second.find(session.id))
            assertFalse(second.delete(session.id))
            // Same session UUID in another account must not overwrite the first account.
            second.save(session.copy(title = "Otra cuenta"))
            assertEquals("Fuerza", first.find(session.id)?.title)
            assertEquals("Otra cuenta", second.find(session.id)?.title)
            assertTrue(second.delete(session.id))
            assertNotNull(first.find(session.id))
            assertTrue(second.observe(SportType.GYM).first().isEmpty())
        } finally { database.close() }
    }

    @Test fun observationFiltersSportAndSortsMostRecentFirst() = runTest {
        val database = testTrainingDatabase()
        try {
            val repository = RoomTrainingRepository(database.sessions(), ownerA)
            repository.save(session)
            val newest = session.copy(id = "dddddddd-dddd-dddd-dddd-dddddddddddd", startedAtEpochMillis = session.startedAtEpochMillis + 1000)
            repository.save(newest)
            repository.save(session.copy(id = "eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee", sport = SportType.RUNNING))
            assertEquals(listOf(newest, session), repository.observe(SportType.GYM).first())
            assertEquals(1, repository.observe(SportType.RUNNING).first().size)
            assertTrue(repository.observe(SportType.FOOTBALL).first().isEmpty())
            val changed = async { repository.observe(SportType.GYM).first { it.size == 1 } }
            repository.delete(newest.id)
            assertEquals(listOf(session), changed.await())
        } finally { database.close() }
    }

    @Test fun savingAgainUpdatesOneSessionAndNormalizesIdentifiers() = runTest {
        val database = testTrainingDatabase()
        try {
            val repository = RoomTrainingRepository(database.sessions(), ownerA.uppercase())
            repository.save(session.copy(id = session.id.uppercase(), title = "  Fuerza  "))
            repository.save(session.copy(durationSeconds = 1800))
            assertEquals(session.copy(durationSeconds = 1800), repository.find(session.id.uppercase()))
            assertEquals(1, repository.observe(SportType.GYM).first().size)
            assertTrue(repository.delete(session.id))
            assertFalse(repository.delete(session.id))
            assertFailsWith<IllegalArgumentException> { repository.find("invalid") }
            assertFailsWith<IllegalArgumentException> { RoomTrainingRepository(database.sessions(), "") }
        } finally { database.close() }
    }
}
