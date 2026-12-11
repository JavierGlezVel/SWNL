package com.app.swnl.feature.training

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.swnl.domain.model.*
import com.app.swnl.domain.model.TrainingStatus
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

enum class CreationMode { SCHEDULE, START, RECORD }

data class TrainingState(
    val sessions: List<TrainingSession> = emptyList(),
    val loading: Boolean = true,
    val loadError: String? = null,
    val actionError: String? = null,
    val busy: Boolean = false,
    val creating: Boolean = false,
    val mode: CreationMode = CreationMode.RECORD,
    val scheduledAt: Long? = null,
    val details: TrainingForm = TrainingForm(exercises = emptyList()),
    val editingDetails: Boolean = false,
    val selected: TrainingSession? = null,
    internal val sessionEdit: SessionEditForm? = null,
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

    fun create(mode: CreationMode = CreationMode.RECORD) {
        if (!state.value.busy) mutableState.value = state.value.copy(sessionEdit = null, creating = true, details = TrainingForm(exercises = emptyList()), editingDetails = false, mode = mode, scheduledAt = now() + 3_600_000, selected = null, title = "", minutes = "", notes = "", perceivedPerformance = null, actionError = null)
    }
    fun select(session: TrainingSession) {
        if (!state.value.busy) mutableState.value = state.value.copy(sessionEdit = null, selected = session, editingDetails = false, actionError = null)
    }
    fun close() {
        if (!state.value.busy) mutableState.value = state.value.copy(sessionEdit = null, creating = false, selected = null, editingDetails = false, actionError = null)
    }
    fun edit(title: String = state.value.title, minutes: String = state.value.minutes, notes: String = state.value.notes) {
        if (!state.value.busy) mutableState.value = state.value.copy(title = title, minutes = minutes, notes = notes, actionError = null)
    }
    fun editDetails(form: TrainingForm) {
        if (!state.value.busy) mutableState.value = state.value.copy(details = form, actionError = null)
    }

    fun openDetails() {
        val session = state.value.selected ?: return
        if (!state.value.busy && session.status == TrainingStatus.COMPLETED) {
            mutableState.value = state.value.copy(details = session.detailsForm(), editingDetails = true, actionError = null)
        }
    }

    fun cancelDetails() {
        if (!state.value.busy) mutableState.value = state.value.copy(editingDetails = false, actionError = null)
    }

    fun saveDetails() {
        val session = state.value.selected ?: return
        if (state.value.busy || !state.value.editingDetails || session.status != TrainingStatus.COMPLETED) return
        try {
            val results = (if (session.execution == null) state.value.details else state.value.details.copy(exercises = emptyList())).sportResults(sport)
            updateSession(session.copy(distanceMeters = results.distanceMeters, effort = results.effort, gymExercises = results.exercises,
                    physicalRating = results.physicalRating, technicalRating = results.technicalRating))
        } catch (error: IllegalArgumentException) {
            mutableState.value = state.value.copy(actionError = error.message)
        }
    }

    fun openSessionEdit() {
        val selected = state.value.selected ?: return
        if (!state.value.busy && !state.value.editingDetails) {
            mutableState.value = state.value.copy(sessionEdit = selected.editForm(), actionError = null)
        }
    }

    internal fun editSession(form: SessionEditForm) {
        if (!state.value.busy && state.value.sessionEdit != null) mutableState.value = state.value.copy(sessionEdit = form, actionError = null)
    }

    fun cancelSessionEdit() {
        if (!state.value.busy) mutableState.value = state.value.copy(sessionEdit = null, actionError = null)
    }

    internal fun editSessionDate(date: Long, hour: Int, minute: Int) {
        val form = state.value.sessionEdit ?: return
        if (state.value.busy) return
        try { editSession(form.copy(startedAt = scheduledInstant(date, hour, minute))) }
        catch (error: IllegalArgumentException) { mutableState.value = state.value.copy(actionError = error.message) }
    }

    fun saveSessionEdit() {
        val selected = state.value.selected ?: return
        val form = state.value.sessionEdit ?: return
        if (state.value.busy) return
        try { updateSession(form.applyTo(selected, now())) }
        catch (error: IllegalArgumentException) { mutableState.value = state.value.copy(actionError = error.message) }
    }

    fun schedule(date: Long, hour: Int, minute: Int) {
        if (state.value.busy) return
        try {
            mutableState.value = state.value.copy(scheduledAt = scheduledInstant(date, hour, minute), actionError = null)
        } catch (error: IllegalArgumentException) {
            mutableState.value = state.value.copy(actionError = error.message ?: "Fecha no válida.")
        }
    }

    fun startRoutine(routine: GymRoutine) {
        if (state.value.busy || sport != SportType.GYM) return
        updateSession(TrainingSession(newId(), sport, routine.name, now(), 1,
            status = TrainingStatus.ACTIVE, execution = routine.executionSnapshot()))
    }

    fun saveSet(exerciseIndex: Int, setIndex: Int, reps: String, weight: String, completed: Boolean) {
        val session = state.value.selected ?: return
        val execution = session.execution ?: return
        if (state.value.busy || session.status != TrainingStatus.ACTIVE) return
        if (exerciseIndex !in execution.exercises.indices || setIndex !in execution.exercises[exerciseIndex].series.indices) return
        try {
            val series = ExecutionSet(
                requireNotNull(reps.trim().toIntOrNull()) { "Introduce repeticiones enteras." },
                requireNotNull(weight.trim().replace(',', '.').toDoubleOrNull()) { "Introduce un peso válido." }, completed)
            val exercises = execution.exercises.mapIndexed { i, exercise ->
                if (i != exerciseIndex) exercise else exercise.copy(series = exercise.series.mapIndexed { j, old -> if (j == setIndex) series else old })
            }
            updateSession(session.copy(execution = execution.copy(exercises = exercises)))
        } catch (error: IllegalArgumentException) {
            mutableState.value = state.value.copy(actionError = error.message)
        }
    }

    fun start() {
        val session = state.value.selected ?: return
        if (session.status != TrainingStatus.SCHEDULED) return
        updateSession(session.copy(status = TrainingStatus.ACTIVE, startedAtEpochMillis = now()))
    }

    fun finish() {
        val session = state.value.selected ?: return
        if (session.status != TrainingStatus.ACTIVE) return
        updateSession(session.copy(status = TrainingStatus.COMPLETED, durationSeconds = ((now() - session.startedAtEpochMillis) / 1000).coerceAtLeast(1)))
    }

    private fun updateSession(session: TrainingSession) {
        if (state.value.busy) return
        mutableState.value = state.value.copy(busy = true, actionError = null)
        viewModelScope.launch {
            try {
                repository.save(session)
                mutableState.value = state.value.copy(busy = false, selected = session, editingDetails = false, sessionEdit = null)
            } catch (error: CancellationException) { throw error
            } catch (error: Exception) {
                mutableState.value = state.value.copy(busy = false, actionError = "No se ha guardado el cambio. Vuelve a intentarlo.")
            }
        }
    }

    fun rate(value: Int?) {
        if (state.value.mode != CreationMode.RECORD || state.value.busy || (value != null && value !in 1..5)) return
        mutableState.value = state.value.copy(perceivedPerformance = value, actionError = null)
    }

    fun saveRating(value: Int?) {
        val session = state.value.selected ?: return
        if (session.status != TrainingStatus.COMPLETED) return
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
        if (draft.mode == CreationMode.SCHEDULE && (draft.scheduledAt == null || draft.scheduledAt <= now())) {
            mutableState.value = draft.copy(actionError = "Elige una fecha y hora futuras.")
            return
        }
        val results = try {
            if (draft.mode == CreationMode.RECORD) draft.details.sportResults(sport) else SportResults(null, null, emptyList())
        } catch (error: IllegalArgumentException) {
            mutableState.value = draft.copy(actionError = error.message)
            return
        }
        mutableState.value = draft.copy(busy = true, actionError = null)
        viewModelScope.launch {
            try {
                val status = when (draft.mode) {
                    CreationMode.SCHEDULE -> TrainingStatus.SCHEDULED
                    CreationMode.START -> TrainingStatus.ACTIVE
                    CreationMode.RECORD -> TrainingStatus.COMPLETED
                }
                val start = when (draft.mode) {
                    CreationMode.SCHEDULE -> requireNotNull(draft.scheduledAt)
                    CreationMode.START -> now()
                    CreationMode.RECORD -> (now() - minutes * 60_000).coerceAtLeast(0)
                }
                repository.save(TrainingSession(newId(), sport, draft.title.trim(), start, minutes * 60, draft.notes,
                    if (status == TrainingStatus.COMPLETED) draft.perceivedPerformance else null, status,
                    distanceMeters = results.distanceMeters, effort = results.effort, gymExercises = results.exercises,
                    physicalRating = results.physicalRating, technicalRating = results.technicalRating))
                mutableState.value = state.value.copy(busy = false, creating = false, details = TrainingForm(exercises = emptyList()), title = "", minutes = "", notes = "", perceivedPerformance = null)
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
