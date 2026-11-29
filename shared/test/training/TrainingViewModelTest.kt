@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.app.swnl.training

import androidx.lifecycle.ViewModelStore
import com.app.swnl.data.training.TrainingRepository
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.TrainingDraft
import com.app.swnl.domain.model.TrainingSession
import com.app.swnl.feature.training.TrainingForm
import com.app.swnl.feature.training.TrainingViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.*
import kotlin.test.*

class TrainingViewModelTest {
    @Test fun successfulSaveClearsFormAndRefreshesHistory() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val repo = FakeTrainingRepository()
            val model = TrainingViewModel(repo, SportType.RUNNING)
            store.put("training", model)
            advanceUntilIdle()
            model.edit(TrainingForm(title = "Carrera", duration = "25", distance = "5"))
            model.save(1000L)
            model.save(1000L)
            advanceUntilIdle()
            assertEquals(1, repo.sessions.size)
            assertEquals(1, model.state.value.sessions?.size)
            assertEquals(TrainingForm(), model.state.value.form)
            assertNotNull(model.state.value.notice)
        } finally { store.clear(); Dispatchers.resetMain() }
    }

    @Test fun failureKeepsFormAndReadFailureAfterSaveDoesNotDuplicate() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val repo = FakeTrainingRepository()
            val model = TrainingViewModel(repo, SportType.RUNNING)
            store.put("training", model)
            advanceUntilIdle()
            val form = TrainingForm(title = "Carrera", duration = "25", distance = "5")
            model.edit(form)
            repo.failSave = true
            model.save(1000L)
            advanceUntilIdle()
            assertEquals(form, model.state.value.form)
            assertNotNull(model.state.value.error)
            repo.failSave = false
            repo.failRead = true
            model.save(1000L)
            advanceUntilIdle()
            assertEquals(1, repo.sessions.size)
            assertEquals(TrainingForm(), model.state.value.form)
            assertNull(model.state.value.sessions)
            model.save(1000L)
            repo.failRead = false
            model.load()
            advanceUntilIdle()
            assertEquals(1, model.state.value.sessions?.size)
        } finally { store.clear(); Dispatchers.resetMain() }
    }
}

private class FakeTrainingRepository : TrainingRepository {
    val sessions = mutableListOf<TrainingSession>()
    var failRead = false
    var failSave = false
    override suspend fun save(training: TrainingDraft): Long {
        check(!failSave)
        val id = sessions.size.toLong() + 1
        sessions.add(TrainingSession(id, training))
        return id
    }
    override suspend fun getSessions(sport: SportType): List<TrainingSession> {
        check(!failRead)
        return sessions.filter { it.training.sport == sport }.reversed()
    }
}
