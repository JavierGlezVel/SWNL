package com.app.swnl.feature.profile

import com.app.swnl.core.design.SwnlButton as Button
import com.app.swnl.core.design.SwnlOutlinedButton as OutlinedButton

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.swnl.core.components.SwnlInfoCard
import com.app.swnl.core.design.*
import com.app.swnl.domain.model.UserProfile

@Composable
fun ProfileScreen(
    email: String,
    profile: UserProfile,
    isBusy: Boolean,
    message: String?,
    onSignOut: () -> Unit,
    unitsState: UnitsState,
    onSelectUnits: (com.app.swnl.domain.model.UnitSystem) -> Unit,
    onRetryUnits: () -> Unit,
    editBusy: Boolean = false,
    editError: String? = null,
    onClearEditError: () -> Unit = {},
    onEditProfile: ((UserProfile) -> Unit)? = null,
) {
    var editing by remember(profile) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SwnlBackground)
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = 22.dp,
                vertical = 26.dp
            )
    ) {

        Text(
            text = "SWNL",
            color = SwnlGreen,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Black
        )

        Spacer(Modifier.height(28.dp))

        Text(
            text = "TU CUENTA",
            color = SwnlGreen,
            style = MaterialTheme.typography.labelLarge
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Perfil",
            style = MaterialTheme.typography.headlineLarge,
            color = SwnlTextPrimary,
            modifier = Modifier.semantics { heading() }
        )

        Spacer(Modifier.height(24.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(70.dp)
                    .background(
                        color = SwnlGreen,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = profile.name
                        .take(2)
                        .uppercase(),
                    color = SwnlBackground,
                    fontWeight = FontWeight.Black,
                    fontSize = 24.sp
                )
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = profile.name,
                    color = SwnlTextPrimary,
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    text = profile.sport.title,
                    color = SwnlGreen,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        if (onEditProfile != null) {
            Button(
                onClick = { onClearEditError(); editing = true },
                enabled = !isBusy && !editBusy,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            ) { Text(if (editBusy) "Guardando perfil…" else "Editar perfil deportivo", fontWeight = FontWeight.Bold) }
            Spacer(Modifier.height(20.dp))
        }

        Text(
            text = "TUS DATOS",
            color = SwnlTextSecondary,
            style = MaterialTheme.typography.labelLarge
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            ProfileMetric(
                title = "Edad",
                value = profile.age.toString(),
                unit = "años",
                modifier = Modifier.weight(1f)
            )

            ProfileMetric(
                title = "Altura",
                value = unitsState.units?.height(profile.heightCm) ?: "—",
                unit = unitsState.units?.heightUnit ?: "",
                modifier = Modifier.weight(1f)
            )

            ProfileMetric(
                title = "Peso",
                value = unitsState.units?.weight(profile.weightKg) ?: "—",
                unit = unitsState.units?.weightUnit ?: "",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(18.dp))

        SwnlInfoCard(
            title = "Objetivo",
            value = profile.goal.title,
            subtitle = profile.goal.description
        )

        Spacer(Modifier.height(14.dp))

        SwnlInfoCard(
            title = "Deporte principal",
            value = profile.sport.title,
            subtitle = profile.sport.description
        )

        Spacer(Modifier.height(14.dp))

        SwnlInfoCard(
            title = "Cuenta",
            value = email,
            subtitle = "Sesión iniciada correctamente"
        )

        Spacer(Modifier.height(28.dp))

        UnitsPreference(unitsState, onSelectUnits, onRetryUnits)

        Spacer(Modifier.height(28.dp))

        OutlinedButton(
            onClick = onSignOut,
            enabled = !isBusy && !editBusy,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp),
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(
                width = 1.dp,
                color = SwnlBorder
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.primary
            )
        ) {

            Text(
                text = if (isBusy) {
                    "CERRANDO SESIÓN..."
                } else {
                    "CERRAR SESIÓN"
                },
                fontWeight = FontWeight.ExtraBold
            )
        }

        message?.let {

            Spacer(Modifier.height(16.dp))

            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = SwnlTextSecondary
            )
        }
    }
    if (editing && onEditProfile != null) {
        ProfileEditDialog(profile, editBusy, editError, onEditProfile) {
            editing = false
            onClearEditError()
        }
    }
}

@Composable
private fun ProfileMetric(
    title: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = SwnlSurfaceElevated
        ),
        border = BorderStroke(
            width = 1.dp,
            color = SwnlBorder
        )
    ) {

        Column(
            modifier = Modifier.padding(14.dp)
        ) {

            Text(
                text = title,
                color = SwnlTextSecondary,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = value,
                color = SwnlGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )

            Text(
                text = unit,
                color = SwnlTextSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
