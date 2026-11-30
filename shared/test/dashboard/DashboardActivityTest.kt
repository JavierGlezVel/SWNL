@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
package com.app.swnl.feature.dashboard

import androidx.lifecycle.ViewModelStore
import com.app.swnl.domain.model.*
import com.app.swnl.domain.repository.TrainingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import kotlin.test.*

class DashboardActivityTest {
    private fun session(id: Int, seconds: Long = 600, sport: SportType = SportType.GYM) = TrainingSession(
        "00000000-0000-0000-0000-${id.toString().padStart(12, '0')}", sport, "Sesión $id", id * 1000L, seconds,
    )

    @Test fun performanceAverageExcludesUnratedSessions() {
        val state = DashboardActivityState(loading = false, sessions = listOf(
            session(1).copy(perceivedPerformance = 4),
            session(2).copy(perceivedPerformance = 5), session(3),
        ))
        assertEquals("4,5 / 5 · 2 valoradas", state.metricValue(DashboardMetric.PERCEIVED_PERFORMANCE))
        assertEquals("Sin valoraciones", DashboardActivityState(loading = false).performanceSummary)
    }

    @Test fun plannedAndActiveSessionsAreExcludedFromTotalsAndChart() {
        val completed = session(1).copy(perceivedPerformance = 4)
        val state = DashboardActivityState(loading = false, sessions = listOf(
            completed, session(2).copy(status = TrainingStatus.ACTIVE), session(3).copy(status = TrainingStatus.SCHEDULED),
        ))
        assertEquals("1", state.metricValue(DashboardMetric.SESSIONS))
        assertEquals(600L, state.totalSeconds)
        assertEquals(completed, state.latest)
        assertEquals(listOf(completed), state.chartSessions)
        assertEquals("4,0 / 5 · 1 valorada", state.performanceSummary)
        val many = DashboardActivityState(loading = false, sessions = (1..12).reversed().map { session(it).copy(perceivedPerformance = 3) })
        assertEquals((3..12).map { session(it).id }, many.chartSessions.map { it.id })
    }

    @Test fun totalsAndLatestReflectInsertionsAndDeletionsForSelectedSport() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val repo = DashboardRepository()
            val model = DashboardViewModel(repo, SportType.GYM)
            store.put("dashboard", model)
            assertTrue(model.state.value.loading)
            advanceUntilIdle()
            assertEquals("0", model.state.value.metricValue(DashboardMetric.SESSIONS))
            assertEquals("Sin datos disponibles", model.state.value.metricValue(DashboardMetric.VOLUME))
            repo.rows.value = listOf(session(2, 1200), session(1), session(3, sport = SportType.RUNNING))
            advanceUntilIdle()
            assertEquals("2", model.state.value.metricValue(DashboardMetric.SESSIONS))
            assertEquals("30 min", model.state.value.metricValue(DashboardMetric.DURATION))
            assertEquals(session(2, 1200), model.state.value.latest)
            repo.rows.value = listOf(session(1))
            advanceUntilIdle()
            assertEquals("10 min", model.state.value.metricValue(DashboardMetric.MINUTES))
            assertEquals(session(1), model.state.value.latest)
            repo.rows.value = emptyList()
            advanceUntilIdle()
            assertNull(model.state.value.latest)
            assertEquals("0 min", model.state.value.metricValue(DashboardMetric.DURATION))
        } finally { store.clear(); Dispatchers.resetMain() }
    }

    @Test fun failureIsNotPresentedAsZeroAndRetryRecovers() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val repo = DashboardRepository().apply { fail = true }
            val model = DashboardViewModel(repo, SportType.GYM)
            store.put("dashboard", model)
            advanceUntilIdle()
            assertNotNull(model.state.value.error)
            assertEquals("No disponible", model.state.value.metricValue(DashboardMetric.SESSIONS))
            repo.fail = false
            repo.rows.value = listOf(session(1))
            model.load()
            assertEquals("Cargando…", model.state.value.metricValue(DashboardMetric.SESSIONS))
            advanceUntilIdle()
            assertNull(model.state.value.error)
            assertEquals("1", model.state.value.metricValue(DashboardMetric.SESSIONS))
        } finally { store.clear(); Dispatchers.resetMain() }
    }
}

private class DashboardRepository : TrainingRepository {
    val rows = MutableStateFlow<List<TrainingSession>>(emptyList())
    var fail = false
    override fun observe(sport: SportType): Flow<List<TrainingSession>> = flow {
        check(!fail)
        emitAll(rows)
    }
    override suspend fun find(id: String): TrainingSession? = error("Not used")
    override suspend fun save(session: TrainingSession): Unit = error("Not used")
    override suspend fun delete(id: String): Boolean = error("Not used")
}
