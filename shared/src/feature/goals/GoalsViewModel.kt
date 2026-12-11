package com.app.swnl.feature.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.swnl.data.training.SportGoalRepository
import com.app.swnl.domain.model.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.datetime.*
import kotlin.time.Clock
import kotlin.uuid.Uuid

internal fun goalToday() = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
internal data class GoalForm(
    val id: String, val metric: GoalMetric = GoalMetric.SESSIONS, val amount: String = "",
    val start: LocalDate = goalToday(), val end: LocalDate = start.plus(DatePeriod(days = 6)),
) {
    fun toGoal(sport: SportType) = SportGoal(id, sport, metric,
        requireNotNull(amount.trim().replace(',', '.').toDoubleOrNull()) { "Introduce una cantidad válida." }, start, end)
}
internal data class GoalsState(
    val goals: List<SportGoal> = emptyList(), val loading: Boolean = true, val loadError: String? = null,
    val busy: Boolean = false, val error: String? = null, val form: GoalForm? = null,
)
internal class GoalsViewModel(private val repository: SportGoalRepository, private val sport: SportType) : ViewModel() {
    private val mutable = MutableStateFlow(GoalsState())
    val state = mutable.asStateFlow()
    private var observation: Job? = null
    init { load() }
    fun load() {
        observation?.cancel()
        mutable.value = state.value.copy(loading = true, loadError = null)
        observation = viewModelScope.launch {
            try {
                repository.observe(sport).collect { mutable.value = state.value.copy(goals = it, loading = false, loadError = null) }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { mutable.value = state.value.copy(loading = false, loadError = "No se han podido cargar tus metas.") }
        }
    }
    fun create() { if (!state.value.busy) mutable.value = state.value.copy(form = GoalForm(Uuid.random().toString()), error = null) }
    fun open(goal: SportGoal) { if (!state.value.busy) mutable.value = state.value.copy(form = GoalForm(goal.id, goal.metric, goal.target.toString(), goal.start, goal.end), error = null) }
    fun edit(form: GoalForm) { if (!state.value.busy) mutable.value = state.value.copy(form = form, error = null) }
    fun cancel() { if (!state.value.busy) mutable.value = state.value.copy(form = null, error = null) }
    fun save() {
        if (state.value.busy) return
        val form = state.value.form ?: return
        val goal = try { form.toGoal(sport) } catch (e: IllegalArgumentException) {
            mutable.value = state.value.copy(error = e.message); return
        }
        perform { repository.save(goal) }
    }
    fun delete(id: String) { if (!state.value.busy) perform { repository.delete(id) } }
    private fun perform(action: suspend () -> Unit) {
        mutable.value = state.value.copy(busy = true, error = null)
        viewModelScope.launch {
            try { action(); mutable.value = state.value.copy(busy = false, form = null) }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { mutable.value = state.value.copy(busy = false, error = "No se ha guardado el cambio. Puedes reintentarlo.") }
        }
    }
}
