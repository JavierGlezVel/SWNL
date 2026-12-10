@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
package com.app.swnl.training

import androidx.lifecycle.ViewModelStore
import com.app.swnl.domain.model.*
import com.app.swnl.domain.repository.TrainingRepository
import com.app.swnl.feature.training.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import kotlin.test.*

class SessionEditTest {
    private val now = 100_000_000L
    private val session = TrainingSession("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa", SportType.RUNNING, "Carrera", 1_000_000, 61,
        perceivedPerformance = 4, distanceMeters = 5000, effort = 6)

    @Test fun correctionsPreserveResultsAndSubMinutePrecision() {
        val form = session.editForm()
        assertEquals("1", form.minutes)
        assertEquals("1", form.seconds)
        assertEquals(session, form.applyTo(session, now))
        val corrected = form.copy(title = "Carrera suave", startedAt = 2_000_000, minutes = "30", seconds = "5", notes = "Corregida").applyTo(session, now)
        assertEquals(session.id, corrected.id)
        assertEquals(1805L, corrected.durationSeconds)
        assertEquals(4, corrected.perceivedPerformance)
        assertEquals(5000, corrected.distanceMeters)
        assertEquals(6, corrected.effort)
        assertEquals(361.0, corrected.averagePaceSeconds())
        val goal = SportGoal(session.id, SportType.RUNNING, GoalMetric.MINUTES, 30.0,
            kotlinx.datetime.LocalDate(1970, 1, 1), kotlinx.datetime.LocalDate(1970, 1, 1))
        assertTrue(goal.progress(listOf(corrected), kotlinx.datetime.TimeZone.UTC).achieved)
    }

    @Test fun invalidDatesDurationsAndNamesAreRejected() {
        val form = session.editForm()
        for (invalid in listOf(form.copy(title = " "), form.copy(notes = "x".repeat(2001)),
            form.copy(minutes = "0", seconds = "0"), form.copy(seconds = "60"),
            form.copy(minutes = Long.MAX_VALUE.toString()), form.copy(startedAt = now), form.copy(startedAt = -1))) {
            assertFailsWith<IllegalArgumentException> { invalid.applyTo(session, now) }
        }
        val scheduled = session.copy(status = TrainingStatus.SCHEDULED, distanceMeters = null, effort = null, perceivedPerformance = null)
        assertFailsWith<IllegalArgumentException> { form.applyTo(scheduled, now) }
        assertEquals(now + 60_000, form.copy(startedAt = now + 60_000).applyTo(scheduled, now).startedAtEpochMillis)
        val active = scheduled.copy(status = TrainingStatus.ACTIVE)
        val edited = form.copy(title = "En curso", startedAt = now, minutes = "0").applyTo(active, now)
        assertEquals(active.startedAtEpochMillis, edited.startedAtEpochMillis)
        assertEquals(active.durationSeconds, edited.durationSeconds)
        assertEquals(TrainingStatus.ACTIVE, edited.status)
    }

    @Test fun routineSnapshotSurvivesMetadataChanges() {
        val execution = RoutineExecution("Rutina", listOf(ExecutionExercise("Sentadilla", listOf(ExecutionSet(8, 30.0, true)))))
        val gym = session.copy(sport = SportType.GYM, distanceMeters = null, execution = execution)
        assertEquals(execution, gym.editForm().copy(notes = "Nueva nota").applyTo(gym, now).execution)
    }

    @Test fun failedUpdateKeepsDraftAndRetryDoesNotCreateAnotherSession() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        var fail = true
        var writes = 0
        val gate = CompletableDeferred<Unit>()
        val rows = MutableStateFlow(listOf(session))
        val repo = object : TrainingRepository {
            override fun observe(sport: SportType) = rows.map { list -> list.filter { it.sport == sport } }
            override suspend fun find(id: String) = rows.value.find { it.id == id }
            override suspend fun save(session: TrainingSession) { writes++; gate.await(); check(!fail); rows.value = listOf(session) }
            override suspend fun delete(id: String) = false
        }
        try {
            val model = TrainingViewModel(repo, SportType.RUNNING, { now })
            store.put("edit", model); advanceUntilIdle()
            model.select(session); model.openSessionEdit()
            val draft = assertNotNull(model.state.value.sessionEdit).copy(title = "Corregida", notes = "Nota")
            model.editSession(draft); model.saveSessionEdit(); model.saveSessionEdit(); model.cancelSessionEdit()
            runCurrent(); assertEquals(1, writes); assertNotNull(model.state.value.sessionEdit)
            gate.complete(Unit); advanceUntilIdle()
            assertEquals(session, model.state.value.selected)
            assertEquals(draft, model.state.value.sessionEdit)
            assertNotNull(model.state.value.actionError)
            fail = false; model.saveSessionEdit(); advanceUntilIdle()
            assertNull(model.state.value.sessionEdit)
            assertEquals("Corregida", rows.value.single().title)
            assertEquals(session.id, rows.value.single().id)
            model.openSessionEdit(); model.editSession(draft.copy(title = "Descartar")); model.cancelSessionEdit()
            assertEquals("Corregida", rows.value.single().title)
        } finally { store.clear(); Dispatchers.resetMain() }
    }
}
