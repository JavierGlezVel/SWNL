@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
package com.app.swnl.training

import androidx.lifecycle.ViewModelStore
import com.app.swnl.domain.model.*
import com.app.swnl.domain.repository.TrainingRepository
import com.app.swnl.feature.training.TrainingViewModel
import com.app.swnl.data.training.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import kotlin.test.*

class RoutineExecutionTest {
    private val id = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"
    private val routine = GymRoutine(id, "Fuerza", listOf(GymExercise("Press", 3, 10, 20.0)))

    @Test fun snapshotRoundTripsAndOnlyCompletedSetsContribute() {
        val snapshot = routine.executionSnapshot()
        assertEquals(0, snapshot.completedSets)
        assertEquals(snapshot, decodeExecution(encodeExecution(snapshot)))
        val performed = snapshot.copy(exercises = listOf(snapshot.exercises.single().copy(series = listOf(
            ExecutionSet(8, 25.0, true), ExecutionSet(10, 20.0, true), ExecutionSet(10, 100.0)
        ))))
        val session = TrainingSession(id, SportType.GYM, "Fuerza", 1000, 60, execution = performed)
        assertEquals(400.0, session.volumeKg)
        val summary = summarizeTraining(listOf(session), SportType.GYM, 100_000)
        assertEquals(25.0, summary.exerciseRecords.single().weightKg)
        assertEquals(400.0, summary.total.volumeKg)
        assertEquals(0, summarizeTraining(listOf(session.copy(status = TrainingStatus.ACTIVE)), SportType.GYM, 100_000).total.sessions)
        assertFailsWith<IllegalArgumentException> { session.copy(sport = SportType.RUNNING) }
        assertFailsWith<IllegalArgumentException> { ExecutionSet(0, 20.0) }
        assertFailsWith<IllegalArgumentException> { ExecutionSet(10, Double.NaN) }
        assertEquals(0, snapshot.completedSets)
    }

    @Test fun activeWorkoutCanResumeAndFailedSetWriteDoesNotAdvance() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        val rows = MutableStateFlow<List<TrainingSession>>(emptyList())
        var fail = false
        var time = 10_000L
        val repository = object : TrainingRepository {
            override fun observe(sport: SportType) = rows.map { list -> list.filter { it.sport == sport } }
            override suspend fun find(id: String) = rows.value.find { it.id == id }
            override suspend fun save(session: TrainingSession) { check(!fail); rows.value = listOf(session) }
            override suspend fun delete(id: String): Boolean { rows.value = emptyList(); return true }
        }
        try {
            val model = TrainingViewModel(repository, SportType.GYM, { time }, { id })
            store.put("first", model)
            advanceUntilIdle()
            model.startRoutine(routine)
            advanceUntilIdle()
            assertEquals(TrainingStatus.ACTIVE, model.state.value.selected?.status)
            model.saveSet(0, 0, "8", "25,5", true)
            advanceUntilIdle()
            assertEquals(1, model.state.value.selected?.execution?.completedSets)
            fail = true
            model.saveSet(0, 1, "10", "20", true)
            advanceUntilIdle()
            assertNotNull(model.state.value.actionError)
            assertEquals(1, model.state.value.selected?.execution?.completedSets)
            fail = false
            val resumed = TrainingViewModel(repository, SportType.GYM, { time })
            store.put("resumed", resumed)
            advanceUntilIdle()
            resumed.select(resumed.state.value.sessions.single())
            assertEquals(1, resumed.state.value.selected?.execution?.completedSets)
            resumed.saveRating(5)
            advanceUntilIdle()
            assertNull(resumed.state.value.selected?.perceivedPerformance)
            time += 60_000
            resumed.finish()
            advanceUntilIdle()
            val finished = assertNotNull(resumed.state.value.selected)
            assertEquals(60L, finished.durationSeconds)
            assertEquals(204.0, finished.volumeKg)
            resumed.saveSet(0, 1, "10", "20", true)
            advanceUntilIdle()
            assertEquals(finished, resumed.state.value.selected)
            resumed.saveRating(4)
            advanceUntilIdle()
            assertEquals(4, resumed.state.value.selected?.perceivedPerformance)
        } finally { store.clear(); Dispatchers.resetMain() }
    }
}
