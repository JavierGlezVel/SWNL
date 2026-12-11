package com.app.swnl.feature.bodyweight

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.app.swnl.core.design.SwnlButton as Button
import com.app.swnl.core.design.SwnlOutlinedButton as OutlinedButton
import com.app.swnl.core.design.SwnlTextButton as TextButton
import com.app.swnl.data.training.*
import com.app.swnl.domain.model.BodyWeight
import com.app.swnl.feature.progress.*
import kotlinx.datetime.*
import kotlin.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BodyWeightPanel(userId: String) {
    val repository = rememberBodyWeightRepository(userId)
    val model = viewModel<BodyWeightViewModel>(key = "body-weight-$userId") { BodyWeightViewModel(repository) }
    val state by model.state.collectAsStateWithLifecycle()
    var deleting by remember(userId) { mutableStateOf<BodyWeight?>(null) }
    var showChart by rememberSaveable(userId) { mutableStateOf(false) }
    var all by rememberSaveable(userId) { mutableStateOf(false) }
    val today = bodyWeightToday()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Peso corporal", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
        Text("Historial por cuenta, común a todos tus deportes. No modifica automáticamente el peso de tu perfil.", style = MaterialTheme.typography.bodySmall)
        when {
            state.loading -> CircularProgressIndicator()
            state.loadError != null -> {
                Text(state.loadError.orEmpty(), color = MaterialTheme.colorScheme.error)
                OutlinedButton(onClick = model::load) { Text("Reintentar historial de peso") }
            }
            else -> {
                Button(onClick = { model.open() }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Registrar peso") }
                val first = today.minus(89, DateTimeUnit.DAY)
                TextButton(onClick = { showChart = !showChart }) {
                    Text(if (showChart) "Ocultar evolución del peso" else "Ver evolución del peso")
                }
                if (showChart) TrendCard("Peso · últimos 90 días", state.entries.filter { it.day in first..today }.sortedBy { it.day }.map { TrendPoint(it.day, it.kilograms) }, "kg", MaterialTheme.colorScheme.primary, emptyMessage = "No hay mediciones en estos 90 días. Usa Registrar peso para añadir una.")
                Text("Registros de más reciente a más antiguo", style = MaterialTheme.typography.bodySmall)
                (if (all) state.entries else state.entries.take(5)).forEach { entry ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${entry.day} · ${numberText(entry.kilograms)} kg")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { model.open(entry) }, enabled = !state.busy, modifier = Modifier.semantics { contentDescription = "Editar peso del ${entry.day}" }) { Text("Editar") }
                            TextButton(onClick = { deleting = entry }, enabled = !state.busy, modifier = Modifier.semantics { contentDescription = "Eliminar peso del ${entry.day}" }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
                        }
                    }
                }
                if (state.entries.size > 5) TextButton(onClick = { all = !all }) { Text(if (all) "Ver últimos cinco" else "Ver todo el historial") }
            }
        }
        if (state.form == null) state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
    state.form?.let { form ->
        var calendar by remember { mutableStateOf(false) }
        AlertDialog(onDismissRequest = model::cancel, title = { Text(if (form.editing) "Editar peso" else "Registrar peso") }, text = {
            Column(Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { calendar = true }, enabled = !state.busy && !form.editing) { Text("Fecha: ${form.day}") }
                OutlinedTextField(value = form.amount, onValueChange = { model.edit(form.copy(amount = it)) }, label = { Text("Peso (kg)") },
                    enabled = !state.busy, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                if (state.entries.any { it.day == form.day }) Text("Ya hay un registro en esta fecha. Guardar sustituirá su peso.")
                else Text("Una medición por día. Puedes utilizar coma o punto decimal.")
                state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        }, confirmButton = { TextButton(onClick = model::save, enabled = !state.busy) { Text(if (state.busy) "Guardando…" else "Guardar peso") } },
            dismissButton = { TextButton(onClick = model::cancel, enabled = !state.busy) { Text("Cancelar") } })
        if (calendar) {
            val picker = rememberDatePickerState(initialSelectedDateMillis = form.day.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds(), yearRange = 1900..today.year,
                selectableDates = object : SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long) = Instant.fromEpochMilliseconds(utcTimeMillis).toLocalDateTime(TimeZone.UTC).date <= today
                    override fun isSelectableYear(year: Int) = year <= today.year
                })
            DatePickerDialog(onDismissRequest = { calendar = false }, confirmButton = {
                TextButton(onClick = {
                    picker.selectedDateMillis?.let { model.edit(form.copy(day = Instant.fromEpochMilliseconds(it).toLocalDateTime(TimeZone.UTC).date)); calendar = false }
                }, enabled = picker.selectedDateMillis != null) { Text("Elegir fecha") }
            }, dismissButton = { TextButton(onClick = { calendar = false }) { Text("Cancelar") } }) { DatePicker(picker) }
        }
    }
    deleting?.let { entry ->
        AlertDialog(onDismissRequest = { if (!state.busy) deleting = null }, title = { Text("Eliminar registro") },
            text = { Text("Se eliminará el peso de ${numberText(entry.kilograms)} kg del ${entry.day}.") },
            confirmButton = { TextButton(onClick = { model.delete(entry.day); deleting = null }, enabled = !state.busy) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = { deleting = null }, enabled = !state.busy) { Text("Cancelar") } })
    }
}
