package com.app.swnl.feature.nutrition

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.swnl.data.training.NutritionData
import com.app.swnl.data.training.NutritionRepository
import com.app.swnl.domain.model.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.*
import kotlin.time.Clock
import kotlin.uuid.Uuid

internal fun todayNutrition(): LocalDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

internal data class NutritionState(
    val day: LocalDate = todayNutrition(),
    val data: NutritionData = NutritionData(emptyList(), NutritionTargets()),
    val loading: Boolean = true, val loadError: String? = null,
    val busy: Boolean = false, val error: String? = null,
    val meal: MealForm? = null, val targets: TargetsForm? = null,
) {
    val entries get() = data.entries.filter { it.day == day.toString() }
    val totals get() = nutritionTotals(data.entries, day.toString())
}

internal class NutritionViewModel(private val repository: NutritionRepository) : ViewModel() {
    private val mutable = MutableStateFlow(NutritionState())
    val state = mutable.asStateFlow()
    private var observation: Job? = null
    init { load() }

    fun load() {
        observation?.cancel()
        mutable.value = state.value.copy(loading = true, loadError = null)
        observation = viewModelScope.launch {
            try {
                repository.observe().collect { data -> mutable.value = state.value.copy(data = data, loading = false, loadError = null) }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { mutable.value = state.value.copy(loading = false, loadError = "No se ha podido cargar tu diario.") }
        }
    }
    fun selectDay(day: LocalDate) {
        if (!state.value.busy && day <= todayNutrition()) mutable.value = state.value.copy(day = day, error = null)
    }
    fun moveDay(offset: Int) = selectDay(state.value.day.plus(DatePeriod(days = offset)))
    fun today() = selectDay(todayNutrition())
    private fun available() = !state.value.busy && !state.value.loading && state.value.loadError == null
    fun addMeal(kind: NutritionKind) {
        if (available()) mutable.value = state.value.copy(meal = MealForm(Uuid.random().toString(), state.value.day.toString(), kind), error = null)
    }
    fun openMeal(entry: NutritionEntry) {
        if (available()) mutable.value = state.value.copy(meal = entry.mealForm(), error = null)
    }
    fun editMeal(form: MealForm) { if (!state.value.busy) mutable.value = state.value.copy(meal = form, error = null) }
    fun openTargets() { if (available()) mutable.value = state.value.copy(targets = state.value.data.targets.editForm(), error = null) }
    fun editTargets(form: TargetsForm) { if (!state.value.busy) mutable.value = state.value.copy(targets = form, error = null) }
    fun cancel() { if (!state.value.busy) mutable.value = state.value.copy(meal = null, targets = null, error = null) }
    fun saveMeal() {
        if (!available()) return
        val form = state.value.meal ?: return
        val entry = try { form.toEntry() } catch (e: IllegalArgumentException) {
            mutable.value = state.value.copy(error = e.message ?: "Revisa los datos."); return
        }
        perform { repository.save(entry) }
    }
    fun saveTargets() {
        if (!available()) return
        val form = state.value.targets ?: return
        val targets = try { form.toTargets() } catch (e: IllegalArgumentException) {
            mutable.value = state.value.copy(error = e.message ?: "Revisa los objetivos."); return
        }
        perform { repository.saveTargets(targets) }
    }
    fun addWater(ml: Int) {
        if (!available()) return
        val entry = NutritionEntry(Uuid.random().toString(), state.value.day.toString(), NutritionKind.WATER, waterMl = ml)
        perform { repository.save(entry) }
    }
    fun delete(id: String) { if (available()) perform { repository.delete(id) } }
    private fun perform(action: suspend () -> Unit) {
        mutable.value = state.value.copy(busy = true, error = null)
        viewModelScope.launch {
            try {
                action()
                mutable.value = state.value.copy(busy = false, meal = null, targets = null)
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { mutable.value = state.value.copy(busy = false, error = "No se ha guardado el cambio. Inténtalo de nuevo.") }
        }
    }
}
