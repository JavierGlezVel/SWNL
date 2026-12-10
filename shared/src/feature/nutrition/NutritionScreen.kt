package com.app.swnl.feature.nutrition

import com.app.swnl.core.design.SwnlButton as Button
import com.app.swnl.core.design.SwnlOutlinedButton as OutlinedButton
import com.app.swnl.core.design.SwnlTextButton as TextButton

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.app.swnl.core.design.*
import com.app.swnl.data.training.rememberNutritionRepository
import com.app.swnl.domain.model.*
import com.app.swnl.feature.progress.numberText
import kotlinx.datetime.*

@Composable
fun NutritionScreen(userId: String) {
    val repository = rememberNutritionRepository(userId)
    val model = viewModel<NutritionViewModel>(key = "nutrition-$userId") { NutritionViewModel(repository) }
    val state by model.state.collectAsStateWithLifecycle()
    var calendarOpen by androidx.compose.runtime.saveable.rememberSaveable(userId) { mutableStateOf(false) }
    var deleting by remember(userId) { mutableStateOf<NutritionEntry?>(null) }
    val enabled = !state.busy && !state.loading && state.loadError == null
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth().fillMaxHeight(),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("SWNL · BIENESTAR", color = SwnlGreen, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                    Text("Nutrición", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() })
                    Text("Tu diario de comidas y agua", color = SwnlTextSecondary)
                }
            }
            item {
                NutritionCard {
                    Text("FECHA DEL DIARIO", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                    OutlinedButton(onClick = { calendarOpen = true }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) {
                        Text("${dayLabel(state.day)} · Elegir fecha")
                    }
                    if (state.day == todayNutrition()) Text("Hoy", color = SwnlGreen)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { model.moveDay(-1) }, enabled = !state.busy, modifier = Modifier.weight(1f).heightIn(min = 48.dp), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)) { Text("Anterior") }
                        OutlinedButton(onClick = model::today, enabled = !state.busy, modifier = Modifier.weight(1f).heightIn(min = 48.dp), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)) { Text("Hoy") }
                        OutlinedButton(onClick = { model.moveDay(1) }, enabled = !state.busy && state.day < todayNutrition(), modifier = Modifier.weight(1f).heightIn(min = 48.dp), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)) { Text("Siguiente") }
                    }
                }
            }
            if (state.loading) {
                item { Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { CircularProgressIndicator(color = SwnlGreen); Text("Cargando diario…") } }
            } else if (state.loadError != null) {
                item {
                    NutritionCard {
                        Text(state.loadError.orEmpty(), color = SwnlError)
                        Button(onClick = model::load) { Text("Reintentar") }
                    }
                }
            } else {
                item {
                    val totals = state.totals
                    val goals = state.data.targets
                    NutritionCard {
                        Text("RESUMEN DEL DÍA", color = SwnlGreen, style = MaterialTheme.typography.labelLarge)
                        Text("${totals.calories} kcal", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black)
                        NutrientMeter("Calorías", totals.calories.toDouble(), goals.calories, "kcal", SwnlGreen)
                        HorizontalDivider(color = SwnlBorder)
                        NutrientMeter("Proteínas", totals.protein, goals.protein, "g", SwnlGreen)
                        NutrientMeter("Carbohidratos", totals.carbs, goals.carbs, "g", SwnlBlue)
                        NutrientMeter("Grasas", totals.fat, goals.fat, "g", SwnlOrange)
                        OutlinedButton(onClick = model::openTargets, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Configurar mis objetivos") }
                        Text("Objetivos opcionales introducidos por ti. SWNL no prescribe dietas.", style = MaterialTheme.typography.bodyMedium, color = SwnlTextSecondary)
                    }
                }
                item {
                    NutritionCard {
                        Text("Hidratación", style = MaterialTheme.typography.titleLarge, color = SwnlBlue, modifier = Modifier.semantics { heading() })
                        NutrientMeter("Agua registrada", state.totals.waterMl.toDouble(), state.data.targets.waterMl, "ml", SwnlBlue)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { model.addWater(250) }, enabled = enabled, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("+250 ml") }
                            OutlinedButton(onClick = { model.addWater(500) }, enabled = enabled, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("+500 ml") }
                        }
                        state.entries.filter { it.kind == NutritionKind.WATER }.forEach { entry ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text("${entry.waterMl} ml", Modifier.weight(1f))
                                TextButton(onClick = { deleting = entry }, enabled = enabled) { Text("Quitar ${entry.waterMl} ml") }
                            }
                        }
                    }
                }
                item { Text("Mis comidas", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() }) }
                NutritionKind.entries.filter { it != NutritionKind.WATER }.forEach { kind ->
                    item(key = kind.name) {
                        val meals = state.entries.filter { it.kind == kind }
                        NutritionCard {
                            Text(kind.title, style = MaterialTheme.typography.titleLarge)
                            Text("${meals.sumOf { it.calories.toLong() }} kcal registradas", color = SwnlGreen)
                            if (meals.isEmpty()) Text("Todavía no hay comidas.", color = SwnlTextSecondary)
                            meals.forEach { entry ->
                                HorizontalDivider(color = SwnlBorder)
                                Text(entry.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${entry.calories} kcal · P ${numberText(entry.protein)} g · C ${numberText(entry.carbs)} g · G ${numberText(entry.fat)} g", style = MaterialTheme.typography.bodyMedium)
                                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(onClick = { model.openMeal(entry) }, enabled = enabled) { Text("Editar") }
                                    TextButton(onClick = { deleting = entry }, enabled = enabled) { Text("Eliminar", color = SwnlError) }
                                }
                            }
                            OutlinedButton(onClick = { model.addMeal(kind) }, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Añadir ${kind.title.lowercase()}") }
                        }
                    }
                }
                item {
                    NutritionCard {
                        Text("Historial de días", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                        val days = state.data.entries.map { it.day }.distinct().sortedDescending()
                        if (days.isEmpty()) Text("Tus días registrados aparecerán aquí.", color = SwnlTextSecondary)
                        days.take(14).forEach { day ->
                            val date = LocalDate.parse(day)
                            val total = nutritionTotals(state.data.entries, day)
                            OutlinedButton(onClick = { model.selectDay(date) }, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                                Text("${dayLabel(date)} · ${total.calories} kcal · ${total.waterMl} ml")
                            }
                        }
                        if (days.size > 14) Text("Abre el calendario para consultar cualquier fecha anterior.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            if (state.busy) item { Text("Guardando…", color = SwnlTextSecondary) }
            if (state.error != null && state.meal == null && state.targets == null) item { Text(state.error.orEmpty(), color = SwnlError) }
        }
    }
    if (calendarOpen) NutritionCalendar(state.day, onSelect = { day ->
        model.selectDay(day)
        calendarOpen = false
    }, onDismiss = { calendarOpen = false })
    state.meal?.let { MealDialog(it, state.busy, state.error, model::editMeal, model::saveMeal, model::cancel) }
    state.targets?.let { TargetsDialog(it, state.busy, state.error, model::editTargets, model::saveTargets, model::cancel) }
    deleting?.let { entry ->
        AlertDialog(onDismissRequest = { deleting = null }, title = { Text("Eliminar registro") },
            text = { Text(if (entry.kind == NutritionKind.WATER) "¿Quitar ${entry.waterMl} ml de agua de este día?" else "¿Eliminar ${entry.name} del diario?") },
            confirmButton = { TextButton(onClick = { model.delete(entry.id); deleting = null }, enabled = enabled) { Text("Eliminar", color = SwnlError) } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancelar") } })
    }
}

private fun dayLabel(date: LocalDate): String = "${date.day.toString().padStart(2, '0')}/${date.month.number.toString().padStart(2, '0')}/${date.year}"

@Composable
private fun NutritionCard(content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = SwnlSurfaceElevated), border = BorderStroke(1.dp, SwnlBorder)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
private fun NutrientMeter(label: String, actual: Double, goal: Int, unit: String, color: Color) {
    Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, style = MaterialTheme.typography.titleMedium)
        Text(if (goal > 0) "${numberText(actual)} / $goal $unit" else "${numberText(actual)} $unit · Sin objetivo", color = SwnlTextSecondary)
        if (goal > 0) {
            val progress = (actual / goal).coerceIn(0.0, 1.0).toFloat()
            Box(Modifier.fillMaxWidth().height(9.dp).clip(CircleShape).background(SwnlBorder)) {
                Box(Modifier.fillMaxWidth(progress).fillMaxHeight().background(color))
            }
        }
    }
}

@Composable
private fun MealDialog(form: MealForm, busy: Boolean, error: String?, onEdit: (MealForm) -> Unit, onSave: () -> Unit, onCancel: () -> Unit) {
    AlertDialog(onDismissRequest = { if (!busy) onCancel() }, title = { Text(form.kind.title) },
        text = {
            Column(Modifier.heightIn(max = 430.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Introduce los valores de la etiqueta o de tu registro. Usa 0 cuando corresponda.")
                OutlinedTextField(value = form.name, onValueChange = { onEdit(form.copy(name = it)) }, label = { Text("Nombre de la comida") }, enabled = !busy, singleLine = true, modifier = Modifier.fillMaxWidth())
                NutritionField("Calorías (kcal)", form.calories, !busy, false) { onEdit(form.copy(calories = it)) }
                NutritionField("Proteínas (g)", form.protein, !busy, true) { onEdit(form.copy(protein = it)) }
                NutritionField("Carbohidratos (g)", form.carbs, !busy, true) { onEdit(form.copy(carbs = it)) }
                NutritionField("Grasas (g)", form.fat, !busy, true) { onEdit(form.copy(fat = it)) }
                error?.let { Text(it, color = SwnlError) }
            }
        },
        confirmButton = { TextButton(onClick = onSave, enabled = !busy) { Text(if (busy) "Guardando…" else "Guardar") } },
        dismissButton = { TextButton(onClick = onCancel, enabled = !busy) { Text("Cancelar") } })
}

@Composable
private fun TargetsDialog(form: TargetsForm, busy: Boolean, error: String?, onEdit: (TargetsForm) -> Unit, onSave: () -> Unit, onCancel: () -> Unit) {
    AlertDialog(onDismissRequest = { if (!busy) onCancel() }, title = { Text("Mis objetivos diarios") },
        text = {
            Column(Modifier.heightIn(max = 430.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Introduce tus propios objetivos. Un campo vacío o 0 significa sin objetivo.")
                NutritionField("Calorías (kcal)", form.calories, !busy, false) { onEdit(form.copy(calories = it)) }
                NutritionField("Proteínas (g)", form.protein, !busy, false) { onEdit(form.copy(protein = it)) }
                NutritionField("Carbohidratos (g)", form.carbs, !busy, false) { onEdit(form.copy(carbs = it)) }
                NutritionField("Grasas (g)", form.fat, !busy, false) { onEdit(form.copy(fat = it)) }
                NutritionField("Agua (ml)", form.water, !busy, false) { onEdit(form.copy(water = it)) }
                error?.let { Text(it, color = SwnlError) }
            }
        },
        confirmButton = { TextButton(onClick = onSave, enabled = !busy) { Text(if (busy) "Guardando…" else "Guardar") } },
        dismissButton = { TextButton(onClick = onCancel, enabled = !busy) { Text("Cancelar") } })
}

@Composable
private fun NutritionField(label: String, value: String, enabled: Boolean, decimal: Boolean, onChange: (String) -> Unit) {
    OutlinedTextField(value = value, onValueChange = onChange, enabled = enabled, label = { Text(label) },
        singleLine = true, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number))
}
