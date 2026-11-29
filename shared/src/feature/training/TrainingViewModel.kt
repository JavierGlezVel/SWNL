package com.app.swnl.feature.training

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.TrainingSession
import com.app.swnl.domain.repository.TrainingRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.uuid.Uuid

data class TrainingState(
    val sessions: List<TrainingSession> = emptyList(),
    val loading: Boolean = true,
    val loadError: String? = null,
    val actionError: String? = null,
    val busy: Boolean = false,
    val creating: Boolean = false,
    val selected: TrainingSession? = null,
    val title: String = "",
    val minutes: String = "",
    val notes: String = "",
    val perceivedPerformance: Int? = null,
)

class TrainingViewModel(
    private val repository: TrainingRepository,
    private val sport: SportType,
    private val now: () -> Long = { Clock.System.now().toEpochMilliseconds() },
    private val newId: () -> String = { Uuid.random().toString() },
) : ViewModel() {
    private val mutableState = MutableStateFlow(TrainingState())
    val state = mutableState.asStateFlow()
    private var observation: Job? = null

    init { load() }

    fun load() {
        observation?.cancel()
        mutableState.value = state.value.copy(loading = true, loadError = null)
        observation = viewModelScope.launch {
            try {
                repository.observe(sport).collect { sessions ->
                    mutableState.value = state.value.copy(sessions = sessions, loading = false, loadError = null)
                }
            } catch (error: CancellationException) { throw error
            } catch (error: Exception) {
                mutableState.value = state.value.copy(loading = false, loadError = "No se han podido cargar tus sesiones.")
            }
        }
    }

    fun create() {
        if (!state.value.busy) mutableState.value = state.value.copy(creating = true, selected = null, title = "", minutes = "", notes = "", perceivedPerformance = null, actionError = null)
    }
    fun select(session: TrainingSession) {
        if (!state.value.busy) mutableState.value = state.value.copy(selected = session, actionError = null)
    }
    fun close() {
        if (!state.value.busy) mutableState.value = state.value.copy(creating = false, selected = null, actionError = null)
    }
    fun edit(title: String = state.value.title, minutes: String = state.value.minutes, notes: String = state.value.notes) {
        if (!state.value.busy) mutableState.value = state.value.copy(title = title, minutes = minutes, notes = notes, actionError = null)
    }
    fun rate(value: Int?) {
        if (state.value.busy || (value != null && value !in 1..5)) return
        mutableState.value = state.value.copy(perceivedPerformance = value, actionError = null)
    }

    fun saveRating(value: Int?) {
        val session = state.value.selected ?: return
        if (state.value.busy || (value != null && value !in 1..5)) return
        mutableState.value = state.value.copy(busy = true, actionError = null)
        viewModelScope.launch {
            try {
                val updated = session.copy(perceivedPerformance = value)
                repository.save(updated)
                mutableState.value = state.value.copy(busy = false, selected = updated)
            } catch (error: CancellationException) { throw error
            } catch (error: Exception) {
                mutableState.value = state.value.copy(busy = false, actionError = "No se ha guardado la valoración. Vuelve a intentarlo.")
            }
        }
    }

    fun save() {
        val draft = state.value
        if (draft.busy || !draft.creating) return
        val minutes = draft.minutes.toLongOrNull()
        if (draft.title.trim().isEmpty() || draft.title.trim().length > 120 || minutes == null || minutes !in 1..1440 || draft.notes.length > 2000) {
            mutableState.value = draft.copy(actionError = "Introduce un título de hasta 120 caracteres, entre 1 y 1440 minutos y notas de hasta 2000 caracteres.")
            return
        }
        mutableState.value = draft.copy(busy = true, actionError = null)
        viewModelScope.launch {
            try {
                repository.save(TrainingSession(newId(), sport, draft.title.trim(), (now() - minutes * 60_000).coerceAtLeast(0), minutes * 60, draft.notes, draft.perceivedPerformance))
                mutableState.value = state.value.copy(busy = false, creating = false, title = "", minutes = "", notes = "", perceivedPerformance = null)
            } catch (error: CancellationException) { throw error
            } catch (error: Exception) {
                mutableState.value = state.value.copy(busy = false, actionError = "No se ha guardado la sesión. Tus datos siguen aquí; vuelve a intentarlo.")
            }
        }
    }
    fun delete() {
        val selected = state.value.selected ?: return
        if (state.value.busy) return
        mutableState.value = state.value.copy(busy = true, actionError = null)
        viewModelScope.launch {
            try {
                repository.delete(selected.id)
                mutableState.value = state.value.copy(busy = false, selected = null)
            } catch (error: CancellationException) { throw error
            } catch (error: Exception) {
                mutableState.value = state.value.copy(busy = false, actionError = "No se ha podido eliminar la sesión. Vuelve a intentarlo.")
            }
        }
    }
}
