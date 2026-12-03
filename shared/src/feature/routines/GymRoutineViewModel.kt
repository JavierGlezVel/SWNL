package com.app.swnl.feature.routines

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.app.swnl.data.training.rememberGymRoutineRepository
import com.app.swnl.domain.model.GymRoutine
import com.app.swnl.domain.repository.GymRoutineRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.uuid.Uuid

data class GymRoutineState(
    val routines: List<GymRoutine> = emptyList(),
    val loading: Boolean = true,
    val loadError: String? = null,
    val actionError: String? = null,
    val form: GymRoutineForm? = null,
    val busy: Boolean = false,
)

class GymRoutineViewModel(
    private val repository: GymRoutineRepository,
    private val newId: () -> String = { Uuid.random().toString() },
) : ViewModel() {
    private val mutableState = MutableStateFlow(GymRoutineState())
    val state = mutableState.asStateFlow()
    private var observation: Job? = null

    init { load() }

    fun load() {
        observation?.cancel()
        mutableState.value = state.value.copy(loading = true, loadError = null)
        observation = viewModelScope.launch {
            try {
                repository.observe().collect { routines ->
                    mutableState.value = state.value.copy(routines = routines, loading = false, loadError = null)
                }
            } catch (error: CancellationException) { throw error
            } catch (error: Exception) {
                mutableState.value = state.value.copy(loading = false, loadError = "No se han podido cargar tus rutinas.")
            }
        }
    }

    fun create() { if (!state.value.busy) mutableState.value = state.value.copy(form = GymRoutineForm(), actionError = null) }
    fun open(routine: GymRoutine) { if (!state.value.busy) mutableState.value = state.value.copy(form = routine.editForm(), actionError = null) }
    fun edit(form: GymRoutineForm) { if (!state.value.busy && state.value.form != null) mutableState.value = state.value.copy(form = form, actionError = null) }
    fun cancel() { if (!state.value.busy) mutableState.value = state.value.copy(form = null, actionError = null) }

    fun save() {
        val form = state.value.form ?: return
        if (state.value.busy) return
        val routine = try { form.toRoutine(newId) } catch (error: IllegalArgumentException) {
            mutableState.value = state.value.copy(actionError = error.message ?: "Revisa los datos de la rutina.")
            return
        }
        // Retain this identifier on failure, so retrying does not create duplicates.
        mutableState.value = state.value.copy(form = form.copy(id = routine.id), busy = true, actionError = null)
        viewModelScope.launch {
            try {
                repository.save(routine)
                mutableState.value = state.value.copy(form = null, busy = false)
            } catch (error: CancellationException) { throw error
            } catch (error: Exception) {
                mutableState.value = state.value.copy(busy = false, actionError = "No se ha guardado la rutina. Vuelve a intentarlo.")
            }
        }
    }

    fun delete(id: String) {
        if (state.value.busy) return
        mutableState.value = state.value.copy(busy = true, actionError = null)
        viewModelScope.launch {
            try {
                repository.delete(id)
                mutableState.value = state.value.copy(busy = false)
            } catch (error: CancellationException) { throw error
            } catch (error: Exception) {
                mutableState.value = state.value.copy(busy = false, actionError = "No se ha podido eliminar la rutina.")
            }
        }
    }
}

@Composable
fun rememberGymRoutineModel(userId: String): GymRoutineViewModel {
    val repository = rememberGymRoutineRepository(userId)
    return viewModel<GymRoutineViewModel>(key = "routines-$userId") { GymRoutineViewModel(repository) }
}
