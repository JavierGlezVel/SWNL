@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
package com.app.swnl.training

import androidx.lifecycle.ViewModelStore
import com.app.swnl.domain.model.*
import com.app.swnl.domain.repository.TrainingRepository
import com.app.swnl.feature.training.*
import com.app.swnl.feature.progress.progressTrends
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import kotlinx.datetime.TimeZone
import kotlin.test.*

class FootballRatingsTest {
    private val id = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"
    private val now = 1_800_000_000_000L
    private fun session() = TrainingSession(id, SportType.FOOTBALL, "Técnica", now - 60_000, 60)

    @Test fun onlyCompletedFootballSessionsAcceptIndependentRatings() {
        val rated = session().copy(physicalRating = 2, technicalRating = 5, effort = 8, perceivedPerformance = 4)
        assertEquals(2, rated.detailsForm().physicalRating)
        assertEquals(5, rated.detailsForm().technicalRating)
        assertEquals(8, rated.detailsForm().sportResults(SportType.FOOTBALL).effort)
        listOf(0, 6).forEach { score ->
            assertFailsWith<IllegalArgumentException> { rated.copy(physicalRating = score) }
            assertFailsWith<IllegalArgumentException> { rated.copy(technicalRating = score) }
        }
        listOf(TrainingStatus.ACTIVE, TrainingStatus.SCHEDULED).forEach { status ->
            assertFailsWith<IllegalArgumentException> { session().copy(status = status, physicalRating = 3) }
            assertFailsWith<IllegalArgumentException> { session().copy(status = status, technicalRating = 3) }
        }
        assertFailsWith<IllegalArgumentException> { rated.copy(sport = SportType.RUNNING) }
        assertFailsWith<IllegalArgumentException> { TrainingForm(physicalRating = 4).sportResults(SportType.GYM) }
        assertFailsWith<IllegalArgumentException> { TrainingForm(technicalRating = 6).sportResults(SportType.FOOTBALL) }
        assertNull(session().physicalRating)
        assertNull(session().technicalRating)
    }

    @Test fun dailyAveragesExcludeMissingRatingsIndependently() {
        val rows = listOf(session().copy(physicalRating = 2, technicalRating = 5),
            session().copy(id = "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb", physicalRating = 4),
            session().copy(id = "cccccccc-cccc-cccc-cccc-cccccccccccc"))
        val trends = progressTrends(rows, SportType.FOOTBALL, 7, now, TimeZone.UTC, null)
        assertEquals(3.0, trends.physical.single().value)
        assertEquals(5.0, trends.technical.single().value)
        assertTrue(trends.effort.isEmpty())
        assertTrue(trends.performance.isEmpty())
        val erased = progressTrends(listOf(session()), SportType.FOOTBALL, 7, now, TimeZone.UTC, null)
        assertTrue(erased.physical.isEmpty()); assertTrue(erased.technical.isEmpty())
    }

    @Test fun failedEditPreservesDraftAndRetryCanRemoveOneRating() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        val repo = FootballRepository(session().copy(effort = 8, perceivedPerformance = 4))
        try {
            val model = TrainingViewModel(repo, SportType.FOOTBALL, { now })
            store.put("football", model); advanceUntilIdle()
            model.select(repo.rows.value.single()); model.openDetails()
            model.editDetails(model.state.value.details.copy(physicalRating = 3, technicalRating = 5))
            repo.fail = true; model.saveDetails(); model.saveDetails(); advanceUntilIdle()
            assertEquals(1, repo.writes)
            assertTrue(model.state.value.editingDetails)
            assertEquals(5, model.state.value.details.technicalRating)
            assertNull(repo.rows.value.single().physicalRating)
            repo.fail = false; model.saveDetails(); advanceUntilIdle()
            assertEquals(3, repo.rows.value.single().physicalRating)
            assertEquals(5, repo.rows.value.single().technicalRating)
            assertEquals(8, repo.rows.value.single().effort)
            assertEquals(4, repo.rows.value.single().perceivedPerformance)
            model.openDetails(); model.editDetails(model.state.value.details.copy(physicalRating = null)); model.saveDetails(); advanceUntilIdle()
            assertNull(repo.rows.value.single().physicalRating)
            assertEquals(5, repo.rows.value.single().technicalRating)
            model.openDetails(); model.editDetails(model.state.value.details.copy(technicalRating = 1)); model.cancelDetails()
            assertEquals(5, repo.rows.value.single().technicalRating)
            model.select(session().copy(status = TrainingStatus.ACTIVE)); model.openDetails(); model.saveDetails(); advanceUntilIdle()
            assertFalse(model.state.value.editingDetails)
            assertEquals(3, repo.writes)
        } finally { store.clear(); Dispatchers.resetMain() }
    }

    @Test fun recordingCompletedSessionSavesBothRatings() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        val repo = FootballRepository()
        try {
            val model = TrainingViewModel(repo, SportType.FOOTBALL, { now })
            store.put("football", model); advanceUntilIdle()
            model.create(CreationMode.RECORD); model.edit(title = "Partido", minutes = "90")
            model.editDetails(TrainingForm(physicalRating = 4, technicalRating = 2, effort = "9"))
            model.save(); advanceUntilIdle()
            assertEquals(TrainingStatus.COMPLETED, repo.rows.value.single().status)
            assertEquals(4, repo.rows.value.single().physicalRating)
            assertEquals(2, repo.rows.value.single().technicalRating)
        } finally { store.clear(); Dispatchers.resetMain() }
    }
}

private class FootballRepository(initial: TrainingSession? = null) : TrainingRepository {
    val rows = MutableStateFlow(listOfNotNull(initial))
    var fail = false
    var writes = 0
    override fun observe(sport: SportType) = rows.map { list -> list.filter { it.sport == sport } }
    override suspend fun find(id: String) = rows.value.find { it.id == id }
    override suspend fun save(session: TrainingSession) { writes++; check(!fail); rows.value = rows.value.filterNot { it.id == session.id } + session }
    override suspend fun delete(id: String): Boolean { val found = rows.value.any { it.id == id }; rows.value = rows.value.filterNot { it.id == id }; return found }
}
