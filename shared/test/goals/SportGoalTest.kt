@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
package com.app.swnl.goals

import androidx.lifecycle.ViewModelStore
import com.app.swnl.domain.model.*
import com.app.swnl.feature.goals.*
import com.app.swnl.data.training.SportGoalRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import kotlinx.datetime.*
import kotlin.test.*
import kotlin.time.Instant

class SportGoalTest {
    private val id = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"
    private val day = LocalDate(2026, 12, 10)
    private fun session(time: String, status: TrainingStatus = TrainingStatus.COMPLETED, sport: SportType = SportType.RUNNING) = TrainingSession(
        id, sport, "Sesión", Instant.parse(time).toEpochMilliseconds(), 30, status = status,
        distanceMeters = if (status == TrainingStatus.COMPLETED && sport == SportType.RUNNING) 5000 else null,
    )
    @Test fun progressUsesInclusiveLocalDatesAndCompletedMatchingSport() {
        val goal = SportGoal(id, SportType.RUNNING, GoalMetric.SESSIONS, 2.0, day, day)
        val rows = listOf(session("2026-12-10T00:00:00Z"), session("2026-12-10T23:59:59Z"),
            session("2026-12-09T23:59:59Z"), session("2026-12-11T00:00:00Z"),
            session("2026-12-10T12:00:00Z", TrainingStatus.ACTIVE), session("2026-12-10T12:00:00Z", sport = SportType.FOOTBALL))
        assertEquals(2.0, goal.progress(rows, TimeZone.UTC).value)
        assertTrue(goal.progress(rows, TimeZone.UTC).achieved)
        assertEquals(1.0, goal.copy(metric = GoalMetric.MINUTES).progress(rows, TimeZone.UTC).value)
        assertEquals(10.0, goal.copy(metric = GoalMetric.DISTANCE).progress(rows, TimeZone.UTC).value)
        assertEquals(0.0, goal.progress(emptyList()).value)
        assertEquals(0.0, goal.progress(listOf(session("2026-12-10T00:30:00Z")), TimeZone.of("America/New_York")).value)
    }
    @Test fun invalidGoalsAreRejectedAndProgressIsNotInvented() {
        val goal = SportGoal(id, SportType.RUNNING, GoalMetric.SESSIONS, 1.0, day, day)
        assertFailsWith<IllegalArgumentException> { goal.copy(target = 0.0) }
        assertFailsWith<IllegalArgumentException> { goal.copy(target = Double.NaN) }
        assertFailsWith<IllegalArgumentException> { goal.copy(target = 1.5) }
        assertFailsWith<IllegalArgumentException> { goal.copy(end = LocalDate(2026, 12, 9)) }
        assertFailsWith<IllegalArgumentException> { goal.copy(sport = SportType.GYM, metric = GoalMetric.DISTANCE) }
        val rows = listOf(session("2026-12-10T12:00:00Z").copy(distanceMeters = null))
        assertEquals(0.0, goal.copy(metric = GoalMetric.DISTANCE).progress(rows, TimeZone.UTC).value)
        assertEquals(1f, GoalProgress(10.0, 2.0).fraction)
        assertEquals(2.5, GoalForm(id, GoalMetric.DISTANCE, "2,5", day, day).toGoal(SportType.RUNNING).target)
    }
    @Test fun failedSaveKeepsDraftAndRetryUsesSameIdentifier() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        var fail = true
        val rows = MutableStateFlow<List<SportGoal>>(emptyList())
        val repository = object : SportGoalRepository {
            override fun observe(sport: SportType) = rows
            override suspend fun save(goal: SportGoal) { check(!fail); rows.value = rows.value.filterNot { it.id == goal.id } + goal }
            override suspend fun delete(id: String) { rows.value = rows.value.filterNot { it.id == id } }
        }
        try {
            val model = GoalsViewModel(repository, SportType.RUNNING)
            store.put("goals", model)
            advanceUntilIdle()
            model.create()
            val form = assertNotNull(model.state.value.form).copy(amount = "3")
            model.edit(form); model.save(); advanceUntilIdle()
            assertEquals(form, model.state.value.form)
            assertNotNull(model.state.value.error)
            fail = false
            model.save(); advanceUntilIdle()
            assertNull(model.state.value.form)
            assertEquals(form.id, model.state.value.goals.single().id)
            model.delete(form.id); advanceUntilIdle()
            assertTrue(model.state.value.goals.isEmpty())
        } finally { store.clear(); Dispatchers.resetMain() }
    }
}
