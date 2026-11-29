package com.app.swnl.feature.training

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.swnl.data.training.TrainingRepository
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.TrainingSession
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TrainingUiState(
    val form: TrainingForm = TrainingForm(),
    val sessions: List<TrainingSession>? = null,
    val busy: Boolean = false,
    val error: String? = null,
    val notice: String? = null
)

class TrainingViewModel(private val repository: TrainingRepository, private val sport: SportType) : ViewModel() {
    private val mutableState = MutableStateFlow(TrainingUiState())
    val state = mutableState.asStateFlow()

    init { load() }

    fun edit(form: TrainingForm) {
        if (!state.value.busy) mutableState.value = state.value.copy(form = form, error = null, notice = null)
    }

    fun load() {
        if (state.value.busy) return
        mutableState.value = state.value.copy(busy = true, error = null)
        viewModelScope.launch {
            try {
                mutableState.value = state.value.copy(sessions = repository.getSessions(sport), busy = false)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableState.value = state.value.copy(sessions = null, busy = false, error = "No se ha podido cargar el historial. Reintenta.")
            }
        }
    }

    fun save(now: Long) {
        if (state.value.busy || state.value.sessions == null) return
        val draft = try {
            state.value.form.toDraft(sport, now)
        } catch (error: IllegalArgumentException) {
            mutableState.value = state.value.copy(error = error.message ?: "Revisa los datos.", notice = null)
            return
        }
        mutableState.value = state.value.copy(busy = true, error = null, notice = null)
        viewModelScope.launch {
            try {
                repository.save(draft)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableState.value = state.value.copy(busy = false, error = "No se ha podido guardar. Tus datos siguen en el formulario.")
                return@launch
            }
            // Saving succeeded. Clear the form before reading history, so a read failure cannot cause a duplicate save.
            mutableState.value = TrainingUiState(busy = true, notice = "Entrenamiento guardado.")
            try {
                mutableState.value = state.value.copy(sessions = repository.getSessions(sport), busy = false)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableState.value = state.value.copy(busy = false, error = "Se ha guardado, pero no se ha podido actualizar el historial. Reintenta.")
            }
        }
    }
}
