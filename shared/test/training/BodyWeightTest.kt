@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
package com.app.swnl.training

import androidx.lifecycle.ViewModelStore
import com.app.swnl.data.training.BodyWeightRepository
import com.app.swnl.domain.model.BodyWeight
import com.app.swnl.feature.bodyweight.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import kotlinx.datetime.LocalDate
import kotlin.test.*

class BodyWeightTest {
    private val day = LocalDate(2026, 12, 10)
    @Test fun decimalCommaLimitsAndFutureDateAreValidated() {
        assertEquals(72.5, WeightForm(day, "72,5").entry(day).kilograms)
        listOf("NaN", "Infinity", "-1", "0", "9.9", "500.1", "").forEach { amount ->
            assertFailsWith<IllegalArgumentException> { WeightForm(day, amount).entry(day) }
        }
        assertFailsWith<IllegalArgumentException> { WeightForm(LocalDate(2026, 12, 11), "72").entry(day) }
        assertFailsWith<IllegalArgumentException> { BodyWeight(LocalDate(1899, 1, 1), 72.0) }
        assertFailsWith<IllegalArgumentException> { BodyWeight(day, Double.NaN) }
    }
    @Test fun failedSaveKeepsDraftAndRetryUpdatesSameDay() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        var fail = true
        var saves = 0
        val rows = MutableStateFlow<List<BodyWeight>>(emptyList())
        val repository = object : BodyWeightRepository {
            override fun observe() = rows
            override suspend fun save(entry: BodyWeight) { saves++; check(!fail); rows.value = rows.value.filterNot { it.day == entry.day } + entry }
            override suspend fun delete(day: LocalDate) { rows.value = rows.value.filterNot { it.day == day } }
        }
        try {
            val model = BodyWeightViewModel(repository) { day }
            store.put("weight", model)
            advanceUntilIdle()
            model.open(); model.edit(WeightForm(day, "72,5")); model.save(); model.save()
            advanceUntilIdle()
            assertEquals(1, saves)
            assertEquals("72,5", model.state.value.form?.amount)
            assertNotNull(model.state.value.error)
            fail = false; model.save(); advanceUntilIdle()
            assertNull(model.state.value.form)
            assertEquals(72.5, rows.value.single().kilograms)
            model.open(rows.value.single()); model.edit(model.state.value.form!!.copy(amount = "73")); model.save(); advanceUntilIdle()
            assertEquals(73.0, rows.value.single().kilograms)
            model.open(); model.cancel(); assertNull(model.state.value.form)
            model.delete(day); advanceUntilIdle(); assertTrue(rows.value.isEmpty())
        } finally { store.clear(); Dispatchers.resetMain() }
    }
}
