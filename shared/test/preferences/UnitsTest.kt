@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.app.swnl.preferences

import androidx.lifecycle.ViewModelStore
import com.app.swnl.data.preferences.UnitsRepository
import com.app.swnl.domain.model.UnitSystem
import com.app.swnl.feature.profile.UnitsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.*
import kotlin.test.*

class UnitsTest {
    @Test fun conversionsUseDefinedUnitsAndRoundToOneDecimal() {
        assertEquals("175", UnitSystem.METRIC.height(175.0))
        assertEquals("70,5", UnitSystem.METRIC.weight(70.5))
        assertEquals("68,9", UnitSystem.IMPERIAL.height(175.0))
        assertEquals("154,3", UnitSystem.IMPERIAL.weight(70.0))
        assertEquals("1", UnitSystem.IMPERIAL.height(2.54))
        assertEquals("1", UnitSystem.IMPERIAL.weight(0.45359237))
        assertEquals("176", UnitSystem.METRIC.height(175.96))
    }

    @Test fun failedLoadIsRetryableAndDoesNotPretendToHaveDefaults() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val repository = FakeUnitsRepository().apply { failLoad = true }
        val models = ViewModelStore()
        try {
            val model = UnitsViewModel(repository, "account-a")
            models.put("units", model)
            advanceUntilIdle()
            assertNull(model.state.value.units)
            assertNotNull(model.state.value.error)
            model.select(UnitSystem.IMPERIAL)
            advanceUntilIdle()
            assertEquals(0, repository.writes)
            repository.failLoad = false
            model.load()
            advanceUntilIdle()
            assertEquals(UnitSystem.METRIC, model.state.value.units)
            assertNull(model.state.value.error)
        } finally { models.clear(); Dispatchers.resetMain() }
    }

    @Test fun selectionIsConfirmedOnlyAfterSaveAndRepeatedTapsAreIgnored() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val repository = FakeUnitsRepository()
        val models = ViewModelStore()
        try {
            val model = UnitsViewModel(repository, "account-a")
            models.put("units", model)
            advanceUntilIdle()
            repository.gate = CompletableDeferred()
            model.select(UnitSystem.IMPERIAL)
            model.select(UnitSystem.IMPERIAL)
            runCurrent()
            assertTrue(model.state.value.busy)
            assertEquals(UnitSystem.METRIC, model.state.value.units)
            assertEquals(1, repository.writes)
            repository.gate!!.complete(Unit)
            advanceUntilIdle()
            assertEquals(UnitSystem.IMPERIAL, model.state.value.units)
            assertFalse(model.state.value.busy)
            repository.failSave = true
            model.select(UnitSystem.METRIC)
            advanceUntilIdle()
            assertEquals(UnitSystem.IMPERIAL, model.state.value.units)
            assertNotNull(model.state.value.error)
            repository.failSave = false
            model.select(UnitSystem.METRIC)
            advanceUntilIdle()
            assertEquals(UnitSystem.METRIC, model.state.value.units)
        } finally { models.clear(); Dispatchers.resetMain() }
    }

    @Test fun separateAccountsLoadTheirOwnPreference() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val repository = FakeUnitsRepository()
        val models = ViewModelStore()
        try {
            val first = UnitsViewModel(repository, "account-a")
            models.put("first", first)
            advanceUntilIdle()
            first.select(UnitSystem.IMPERIAL)
            advanceUntilIdle()
            val second = UnitsViewModel(repository, "account-b")
            models.put("second", second)
            advanceUntilIdle()
            assertEquals(UnitSystem.METRIC, second.state.value.units)
            assertEquals(UnitSystem.IMPERIAL, first.state.value.units)
        } finally { models.clear(); Dispatchers.resetMain() }
    }
}

private class FakeUnitsRepository : UnitsRepository {
    val values = mutableMapOf<String, UnitSystem>()
    var failLoad = false
    var failSave = false
    var writes = 0
    var gate: CompletableDeferred<Unit>? = null
    override suspend fun load(userId: String): UnitSystem {
        check(!failLoad)
        return values[userId] ?: UnitSystem.METRIC
    }
    override suspend fun save(userId: String, units: UnitSystem) {
        writes++
        gate?.await()
        check(!failSave)
        values[userId] = units
    }
}
