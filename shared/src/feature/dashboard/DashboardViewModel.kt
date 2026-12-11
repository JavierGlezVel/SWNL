package com.app.swnl.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.swnl.domain.model.TrainingStatus
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.TrainingSession
import com.app.swnl.domain.repository.TrainingRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DashboardActivityState(
    val loading: Boolean = true,
    val error: String? = null,
    val sessions: List<TrainingSession> = emptyList(),
) {
    val completed: List<TrainingSession> get() = sessions.filter { it.status == TrainingStatus.COMPLETED }
    val chartSessions: List<TrainingSession> get() = completed.filter { it.perceivedPerformance != null }.sortedWith(compareBy<TrainingSession> { it.startedAtEpochMillis }.thenBy { it.id }).takeLast(10)
    val ratedCount: Int get() = completed.count { it.perceivedPerformance != null }
    val performanceSummary: String get() {
        val ratings = completed.mapNotNull { it.perceivedPerformance }
        if (ratings.isEmpty()) return "Sin valoraciones"
        val tenths = kotlin.math.round(ratings.average() * 10).toInt()
        return "${tenths / 10},${tenths % 10} / 5 · ${ratings.size} ${if (ratings.size == 1) "valorada" else "valoradas"}"
    }
    val totalSeconds: Long get() = completed.sumOf { it.durationSeconds }
    val latest: TrainingSession? get() = completed.maxWithOrNull(compareBy<TrainingSession> { it.startedAtEpochMillis }.thenBy { it.id })
}

class DashboardViewModel(private val repository: TrainingRepository, private val sport: SportType) : ViewModel() {
    private val mutableState = MutableStateFlow(DashboardActivityState())
    val state = mutableState.asStateFlow()
    private var observation: Job? = null
    init { load() }

    fun load() {
        observation?.cancel()
        mutableState.value = DashboardActivityState()
        observation = viewModelScope.launch {
            try {
                repository.observe(sport).collect { sessions ->
                    mutableState.value = DashboardActivityState(loading = false, sessions = sessions.filter { it.sport == sport })
                }
            } catch (error: CancellationException) { throw error
            } catch (error: Exception) {
                mutableState.value = DashboardActivityState(loading = false, error = "No se ha podido cargar tu actividad.")
            }
        }
    }
}

internal fun DashboardActivityState.metricValue(metric: DashboardMetric): String = when {
    loading -> "Cargando…"
    error != null -> "No disponible"
    metric == DashboardMetric.VOLUME -> completed.filter { it.recordedExercises.isNotEmpty() }.takeIf { it.isNotEmpty() }
        ?.sumOf { it.volumeKg }?.let { "${com.app.swnl.feature.progress.numberText(it)} kg" } ?: "Sin datos disponibles"
    metric == DashboardMetric.DISTANCE -> completed.mapNotNull { it.distanceMeters }.takeIf { it.isNotEmpty() }
        ?.sumOf { it.toLong() }?.let { "${com.app.swnl.feature.progress.numberText(it / 1000.0)} km" } ?: "Sin datos disponibles"
    metric == DashboardMetric.PACE -> completed.filter { it.distanceMeters != null }.takeIf { it.isNotEmpty() }?.let { runs ->
        com.app.swnl.feature.training.paceText(runs.sumOf { it.durationSeconds }.toDouble() / (runs.sumOf { requireNotNull(it.distanceMeters).toLong() } / 1000.0))
    } ?: "Sin datos disponibles"
    metric == DashboardMetric.PERSONAL_BESTS -> completed.flatMap { it.recordedExercises }.map { it.name.trim().lowercase() }.distinct().takeIf { it.isNotEmpty() }
        ?.let { "${it.size} ejercicios con cargas registradas · ver Progreso" } ?: "Sin datos disponibles"
    metric == DashboardMetric.EFFORT -> completed.mapNotNull { it.effort }.takeIf { it.isNotEmpty() }
        ?.average()?.let { "${com.app.swnl.feature.progress.numberText(it)}/10" } ?: "Sin valoraciones"
    metric == DashboardMetric.PERCEIVED_PERFORMANCE -> performanceSummary
    metric == DashboardMetric.SESSIONS -> completed.size.toString()
    metric == DashboardMetric.DURATION || metric == DashboardMetric.MINUTES -> "${totalSeconds / 60} min"
    else -> "Sin datos disponibles"
}
