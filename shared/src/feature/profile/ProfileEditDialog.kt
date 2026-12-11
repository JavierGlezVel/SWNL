package com.app.swnl.feature.profile

import com.app.swnl.core.design.SwnlTextButton as TextButton

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.app.swnl.core.design.*
import com.app.swnl.domain.model.*

@Composable
internal fun ProfileEditDialog(profile: UserProfile, busy: Boolean, saveError: String?, onSave: (UserProfile) -> Unit, onCancel: () -> Unit) {
    var form by remember(profile) { mutableStateOf(profile.editForm()) }
    var validationError by remember(profile) { mutableStateOf<String?>(null) }
    AlertDialog(onDismissRequest = { if (!busy) onCancel() }, title = { Text("Editar perfil deportivo") },
        text = {
            Column(Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Tus cambios se guardan únicamente en esta cuenta.")
                ProfileField("Nombre", form.name, !busy, KeyboardType.Text) { form = form.copy(name = it); validationError = null }
                ProfileField("Edad (años)", form.age, !busy, KeyboardType.Number) { form = form.copy(age = it); validationError = null }
                ProfileField("Altura (cm)", form.height, !busy, KeyboardType.Decimal) { form = form.copy(height = it); validationError = null }
                ProfileField("Peso (kg)", form.weight, !busy, KeyboardType.Decimal) { form = form.copy(weight = it); validationError = null }
                Text("La edición usa cm y kg; tu preferencia de visualización se mantiene.", color = SwnlTextSecondary, style = MaterialTheme.typography.bodyMedium)
                Text("Objetivo", style = MaterialTheme.typography.titleMedium)
                Column(Modifier.selectableGroup()) {
                    Goal.entries.forEach { goal ->
                        ProfileChoice(goal.title, form.goal == goal, !busy) { form = form.copy(goal = goal) }
                    }
                }
                Text("Deporte principal", style = MaterialTheme.typography.titleMedium)
                Column(Modifier.selectableGroup()) {
                    SportType.entries.forEach { sport ->
                        ProfileChoice(sport.title, form.sport == sport, !busy) { form = form.copy(sport = sport) }
                    }
                }
                if (form.sport != profile.sport) Text("Cambiar de deporte adapta Inicio, Entrenar y Progreso. Los entrenamientos anteriores se conservan; vuelve al deporte anterior para consultarlos.", color = SwnlOrange)
                (validationError ?: saveError)?.let { Text(it, color = SwnlError) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                try {
                    val updated = form.toProfile()
                    if (updated == profile) onCancel() else onSave(updated)
                } catch (e: IllegalArgumentException) { validationError = e.message ?: "Revisa los datos." }
            }, enabled = !busy) { Text(if (busy) "Guardando…" else "Guardar cambios") }
        },
        dismissButton = { TextButton(onClick = onCancel, enabled = !busy) { Text("Cancelar") } })
}

@Composable
private fun ProfileField(label: String, value: String, enabled: Boolean, type: KeyboardType, onChange: (String) -> Unit) {
    OutlinedTextField(value = value, onValueChange = onChange, enabled = enabled, label = { Text(label) },
        singleLine = true, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = type))
}

@Composable
private fun ProfileChoice(title: String, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = selected, onClick = null, enabled = enabled)
        Spacer(Modifier.width(10.dp))
        Text(title, style = MaterialTheme.typography.bodyMedium)
    }
}
