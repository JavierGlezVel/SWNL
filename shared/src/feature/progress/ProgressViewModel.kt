package com.app.swnl.feature.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.swnl.domain.repository.TrainingRepository
import com.app.swnl.domain.model.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Clock

data class ProgressUiState(val loading: Boolean = true, val summary: TrainingSummary? = null, val error: String? = null)

class ProgressViewModel(
    private val repository: TrainingRepository,
    private val sport: SportType,
    private val now: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) : ViewModel() {
    private val mutableState = MutableStateFlow(ProgressUiState())
    val state = mutableState.asStateFlow()
    private var observation: Job? = null
    init { refresh() }

    fun refresh() {
        observation?.cancel()
        mutableState.value = ProgressUiState()
        observation = viewModelScope.launch {
            try {
                repository.observe(sport).collect {
                    mutableState.value = ProgressUiState(loading = false, summary = summarizeTraining(it, sport, now()))
                }
            } catch (error: CancellationException) { throw error
            } catch (error: Exception) {
                mutableState.value = ProgressUiState(loading = false, error = "No se ha podido cargar tu actividad. Reintenta.")
            }
        }
    }
}
