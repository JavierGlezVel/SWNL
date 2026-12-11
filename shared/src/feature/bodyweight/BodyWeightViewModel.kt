package com.app.swnl.feature.bodyweight

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.swnl.data.training.*
import com.app.swnl.domain.model.BodyWeight
import com.app.swnl.domain.validation.ProfileValidation
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.datetime.LocalDate

internal data class WeightForm(val day: LocalDate, val amount: String = "", val editing: Boolean = false) {
    fun entry(today: LocalDate): BodyWeight {
        require(day <= today) { "No puedes registrar un peso futuro." }
        return BodyWeight(day, requireNotNull(ProfileValidation.parseDecimal(amount)) { "Introduce un peso válido en kg." })
    }
}
internal data class WeightState(
    val entries: List<BodyWeight> = emptyList(), val loading: Boolean = true,
    val loadError: String? = null, val error: String? = null, val busy: Boolean = false,
    val form: WeightForm? = null,
)
internal class BodyWeightViewModel(private val repository: BodyWeightRepository, private val today: () -> LocalDate = ::bodyWeightToday) : ViewModel() {
    private val mutable = MutableStateFlow(WeightState())
    val state = mutable.asStateFlow()
    private var observation: Job? = null
    init { load() }
    fun load() {
        observation?.cancel()
        mutable.value = state.value.copy(loading = true, loadError = null)
        observation = viewModelScope.launch {
            try { repository.observe().collect { mutable.value = state.value.copy(entries = it, loading = false, loadError = null) } }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { mutable.value = state.value.copy(loading = false, loadError = "No se ha podido cargar el historial de peso.") }
        }
    }
    fun open(entry: BodyWeight? = null) {
        if (!state.value.busy) mutable.value = state.value.copy(form = WeightForm(entry?.day ?: today(), entry?.kilograms?.toString() ?: "", entry != null), error = null)
    }
    fun edit(form: WeightForm) { if (!state.value.busy) mutable.value = state.value.copy(form = form, error = null) }
    fun cancel() { if (!state.value.busy) mutable.value = state.value.copy(form = null, error = null) }
    fun save() {
        if (state.value.busy) return
        val form = state.value.form ?: return
        val entry = try { form.entry(today()) } catch (e: IllegalArgumentException) { mutable.value = state.value.copy(error = e.message); return }
        perform { repository.save(entry) }
    }
    fun delete(day: LocalDate) { if (!state.value.busy) perform { repository.delete(day) } }
    private fun perform(action: suspend () -> Unit) {
        mutable.value = state.value.copy(busy = true, error = null)
        viewModelScope.launch {
            try { action(); mutable.value = state.value.copy(busy = false, form = null) }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { mutable.value = state.value.copy(busy = false, error = "No se ha guardado el cambio. Puedes reintentarlo.") }
        }
    }
}
