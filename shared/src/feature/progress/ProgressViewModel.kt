package com.app.swnl.feature.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.swnl.data.training.TrainingRepository
import com.app.swnl.data.training.trainingChanges
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.TrainingSummary
import com.app.swnl.domain.model.summarizeTraining
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

data class ProgressUiState(
    val loading: Boolean = true,
    val summary: TrainingSummary? = null,
    val error: String? = null
)

@OptIn(ExperimentalTime::class)
class ProgressViewModel(
    private val repository: TrainingRepository,
    private val sport: SportType,
    changes: StateFlow<Long> = trainingChanges,
    private val now: () -> Long = { Clock.System.now().toEpochMilliseconds() }
) : ViewModel() {
    private val mutableState = MutableStateFlow(ProgressUiState())
    val state = mutableState.asStateFlow()
    private val requests = MutableStateFlow(0L)

    init {
        viewModelScope.launch {
            combine(changes, requests) { change, request -> change to request }
                .collectLatest {
                    mutableState.value = ProgressUiState()
                    try {
                        val summary = summarizeTraining(repository.getSessions(sport), sport, now())
                        mutableState.value = ProgressUiState(loading = false, summary = summary)
                    } catch (error: CancellationException) {
                        throw error
                    } catch (error: Exception) {
                        mutableState.value = ProgressUiState(
                            loading = false,
                            error = "No se ha podido cargar tu actividad. Reintenta."
                        )
                    }
                }
        }
    }

    fun refresh() { requests.update { it + 1 } }
}
