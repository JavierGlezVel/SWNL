@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
package com.app.swnl.training

import androidx.lifecycle.ViewModelStore
import com.app.swnl.domain.model.TrainingStatus
import com.app.swnl.feature.training.CreationMode
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.TrainingSession
import com.app.swnl.domain.repository.TrainingRepository
import com.app.swnl.feature.training.TrainingViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import kotlin.test.*

class TrainingViewModelTest {
    @Test fun invalidDraftDoesNotWriteAndFailedSavePreservesDraft() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val repo = FakeTrainingRepository()
            val model = TrainingViewModel(repo, SportType.RUNNING, { 10_000_000L })
            store.put("training", model)
            advanceUntilIdle()
            model.create()
            model.edit(title = "Carrera", minutes = "0")
            model.save()
            advanceUntilIdle()
            assertEquals(0, repo.writes)
            assertNotNull(model.state.value.actionError)
            model.edit(minutes = "30", notes = "Suave")
            model.rate(4)
            repo.failSave = true
            model.save()
            advanceUntilIdle()
            assertTrue(model.state.value.creating)
            assertEquals("Suave", model.state.value.notes)
            assertEquals(4, model.state.value.perceivedPerformance)
            assertNotNull(model.state.value.actionError)
            repo.failSave = false
            model.save()
            advanceUntilIdle()
            assertFalse(model.state.value.creating)
            val saved = model.state.value.sessions.single()
            assertEquals(4, saved.perceivedPerformance)
            model.select(saved)
            repo.failSave = true
            model.saveRating(2)
            advanceUntilIdle()
            assertEquals(4, model.state.value.selected?.perceivedPerformance)
            assertNotNull(model.state.value.actionError)
            repo.failSave = false
            model.saveRating(null)
            advanceUntilIdle()
            assertNull(model.state.value.selected?.perceivedPerformance)
            assertNull(model.state.value.sessions.single().perceivedPerformance)
            assertEquals(SportType.RUNNING, saved.sport)
            assertEquals(1800L, saved.durationSeconds)
            assertEquals(8_200_000L, saved.startedAtEpochMillis)
        } finally { store.clear(); Dispatchers.resetMain() }
    }

    @Test fun pendingSaveIgnoresDuplicateTapsAndDeleteFailureKeepsDetail() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val repo = FakeTrainingRepository()
            val model = TrainingViewModel(repo, SportType.GYM)
            store.put("training", model)
            advanceUntilIdle()
            model.create()
            model.edit(title = "Fuerza", minutes = "45")
            repo.gate = CompletableDeferred()
            model.save()
            model.save()
            model.close()
            runCurrent()
            assertEquals(1, repo.writes)
            assertTrue(model.state.value.creating)
            repo.gate!!.complete(Unit)
            advanceUntilIdle()
            model.select(model.state.value.sessions.single())
            repo.failDelete = true
            model.delete()
            advanceUntilIdle()
            assertNotNull(model.state.value.selected)
            assertNotNull(model.state.value.actionError)
            repo.failDelete = false
            model.delete()
            advanceUntilIdle()
            assertNull(model.state.value.selected)
            assertTrue(model.state.value.sessions.isEmpty())
        } finally { store.clear(); Dispatchers.resetMain() }
    }

    @Test fun scheduledSessionMustStartAndFinishBeforeItCanBeRated() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            var clock = 1_800_000_000_000L
            val repo = FakeTrainingRepository()
            val model = TrainingViewModel(repo, SportType.FOOTBALL, { clock })
            store.put("training", model)
            advanceUntilIdle()
            model.create(CreationMode.SCHEDULE)
            model.edit(title = "Entrenamiento", minutes = "60")
            model.rate(5)
            assertNull(model.state.value.perceivedPerformance)
            val planned = model.state.value.scheduledAt
            model.save()
            advanceUntilIdle()
            val session = model.state.value.sessions.single()
            assertEquals(TrainingStatus.SCHEDULED, session.status)
            assertEquals(planned, session.startedAtEpochMillis)
            model.select(session)
            model.saveRating(5)
            model.finish()
            advanceUntilIdle()
            assertEquals(TrainingStatus.SCHEDULED, model.state.value.selected?.status)
            assertEquals(1, repo.writes)
            model.start()
            advanceUntilIdle()
            assertEquals(TrainingStatus.ACTIVE, model.state.value.selected?.status)
            model.saveRating(5)
            advanceUntilIdle()
            assertNull(model.state.value.selected?.perceivedPerformance)
            clock += 600_000
            repo.failSave = true
            model.finish()
            advanceUntilIdle()
            assertEquals(TrainingStatus.ACTIVE, model.state.value.selected?.status)
            repo.failSave = false
            model.finish()
            advanceUntilIdle()
            assertEquals(TrainingStatus.COMPLETED, model.state.value.selected?.status)
            assertEquals(600L, model.state.value.selected?.durationSeconds)
            model.saveRating(4)
            advanceUntilIdle()
            assertEquals(4, model.state.value.sessions.single().perceivedPerformance)
        } finally { store.clear(); Dispatchers.resetMain() }
    }

    @Test fun scheduledDateThatHasPassedCannotBeSaved() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            var clock = 1_800_000_000_000L
            val repo = FakeTrainingRepository()
            val model = TrainingViewModel(repo, SportType.GYM, { clock })
            store.put("training", model)
            advanceUntilIdle()
            model.create(CreationMode.SCHEDULE)
            model.edit(title = "Fuerza", minutes = "30")
            clock += 7_200_000
            model.save()
            advanceUntilIdle()
            assertEquals(0, repo.writes)
            assertNotNull(model.state.value.actionError)
            assertTrue(model.state.value.creating)
        } finally { store.clear(); Dispatchers.resetMain() }
    }

    @Test fun failedObservationCanBeRetried() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val repo = FakeTrainingRepository().apply { failLoad = true }
            val model = TrainingViewModel(repo, SportType.FOOTBALL)
            store.put("training", model)
            advanceUntilIdle()
            assertNotNull(model.state.value.loadError)
            assertFalse(model.state.value.loading)
            repo.failLoad = false
            model.load()
            advanceUntilIdle()
            assertNull(model.state.value.loadError)
        } finally { store.clear(); Dispatchers.resetMain() }
    }
}

private class FakeTrainingRepository : TrainingRepository {
    val rows = MutableStateFlow<List<TrainingSession>>(emptyList())
    var failLoad = false
    var failSave = false
    var failDelete = false
    var writes = 0
    var gate: CompletableDeferred<Unit>? = null
    override fun observe(sport: SportType): Flow<List<TrainingSession>> = flow {
        check(!failLoad)
        emitAll(rows.map { list -> list.filter { it.sport == sport } })
    }
    override suspend fun find(id: String) = rows.value.find { it.id == id }
    override suspend fun save(session: TrainingSession) {
        writes++
        gate?.await()
        check(!failSave)
        rows.value = rows.value.filterNot { it.id == session.id } + session
    }
    override suspend fun delete(id: String): Boolean {
        check(!failDelete)
        val found = rows.value.any { it.id == id }
        rows.value = rows.value.filterNot { it.id == id }
        return found
    }
}
