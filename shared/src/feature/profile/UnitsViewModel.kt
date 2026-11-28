package com.app.swnl.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.swnl.data.preferences.UnitsRepository
import com.app.swnl.domain.model.UnitSystem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UnitsState(
    val units: UnitSystem? = null,
    val busy: Boolean = false,
    val error: String? = null,
)

class UnitsViewModel(private val repository: UnitsRepository, private val userId: String) : ViewModel() {
    private val mutableState = MutableStateFlow(UnitsState())
    val state = mutableState.asStateFlow()

    init { load() }

    fun load() {
        if (state.value.busy) return
        mutableState.value = UnitsState(busy = true)
        viewModelScope.launch {
            try {
                mutableState.value = UnitsState(units = repository.load(userId))
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableState.value = UnitsState(error = "No se han podido cargar tus unidades.")
            }
        }
    }

    fun select(units: UnitSystem) {
        val previous = state.value
        if (previous.busy || previous.units == null || previous.units == units) return
        mutableState.value = previous.copy(busy = true, error = null)
        viewModelScope.launch {
            try {
                repository.save(userId, units)
                mutableState.value = UnitsState(units = units)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableState.value = previous.copy(error = "No se ha podido guardar el cambio. Vuelve a intentarlo.")
            }
        }
    }
}
