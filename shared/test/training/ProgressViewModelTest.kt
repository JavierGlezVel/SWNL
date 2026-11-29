@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.app.swnl.training

import androidx.lifecycle.ViewModelStore
import com.app.swnl.data.training.TrainingRepository
import com.app.swnl.domain.model.*
import com.app.swnl.feature.progress.ProgressViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.*
import kotlin.test.*

class ProgressViewModelTest {
    @Test fun newTrainingSignalReloadsMetrics() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val changes = MutableStateFlow(0L)
            val repo = ProgressFakeRepository()
            val model = ProgressViewModel(repo, SportType.RUNNING, changes) { 10000L }
            store.put("progress", model)
            advanceUntilIdle()
            assertEquals(0, model.state.value.summary?.total?.sessions)
            repo.save(TrainingDraft(SportType.RUNNING, "Carrera", 25, 1000L, distanceMeters = 5000))
            changes.value++
            advanceUntilIdle()
            assertEquals(1, model.state.value.summary?.total?.sessions)
            assertEquals(300.0, model.state.value.summary?.total?.averagePaceSeconds)
        } finally { store.clear(); Dispatchers.resetMain() }
    }

    @Test fun failedReadIsNotDisplayedAsEmptyAndCanBeRetried() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val repo = ProgressFakeRepository().apply { fail = true }
            val model = ProgressViewModel(repo, SportType.GYM, MutableStateFlow(0L)) { 10000L }
            store.put("progress", model)
            advanceUntilIdle()
            assertNull(model.state.value.summary)
            assertNotNull(model.state.value.error)
            repo.fail = false
            model.refresh()
            advanceUntilIdle()
            assertNull(model.state.value.error)
            assertEquals(0, model.state.value.summary?.total?.sessions)
        } finally { store.clear(); Dispatchers.resetMain() }
    }
}

private class ProgressFakeRepository : TrainingRepository {
    var fail = false
    private val entries = mutableListOf<TrainingSession>()
    override suspend fun save(training: TrainingDraft): Long {
        val id = entries.size.toLong() + 1
        entries.add(TrainingSession(id, training))
        return id
    }
    override suspend fun getSessions(sport: SportType): List<TrainingSession> {
        check(!fail)
        return entries.filter { it.training.sport == sport }
    }
}
