package com.app.swnl.feature.profile

import com.app.swnl.core.design.SwnlTextButton as TextButton

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.app.swnl.domain.model.UnitSystem

@Composable
fun UnitsPreference(state: UnitsState, onSelect: (UnitSystem) -> Unit, onRetry: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Unidades", style = MaterialTheme.typography.titleLarge)
        Text("Se aplican a la altura y al peso de tu perfil en este dispositivo.", style = MaterialTheme.typography.bodyMedium)
        if (state.units != null) {
            Column(Modifier.selectableGroup()) {
                UnitSystem.entries.forEach { units ->
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(
                            selected = state.units == units,
                            enabled = !state.busy,
                            role = Role.RadioButton,
                            onClick = { onSelect(units) },
                        ).padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = state.units == units, onClick = null, enabled = !state.busy)
                        Spacer(Modifier.width(12.dp))
                        Text(units.title)
                    }
                }
            }
        }
        if (state.busy) Text(if (state.units == null) "Cargando unidades…" else "Guardando…")
        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            if (state.units == null) TextButton(onClick = onRetry) { Text("Reintentar") }
        }
    }
}
