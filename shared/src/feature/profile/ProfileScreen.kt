package com.app.swnl.feature.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.app.swnl.core.components.SwnlInfoCard
import com.app.swnl.core.design.SwnlBackground
import com.app.swnl.core.design.SwnlBorder
import com.app.swnl.core.design.SwnlGreen

@Composable
fun ProfileScreen(
    email: String,
    isBusy: Boolean,
    message: String?,
    onSignOut: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                SwnlBackground
            )
            .verticalScroll(
                rememberScrollState()
            )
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

        Spacer(
            modifier = Modifier.height(
                28.dp
            )
        )

        Text(
            text = "TU CUENTA",
            color = SwnlGreen,
            style = MaterialTheme.typography.labelLarge
        )

        Spacer(
            modifier = Modifier.height(
                6.dp
            )
        )

        Text(
            text = "Perfil",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(
            modifier = Modifier.height(
                10.dp
            )
        )

        Text(
            text = "Gestiona tu cuenta y, más adelante, tu información deportiva.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(
            modifier = Modifier.height(
                30.dp
            )
        )

        SwnlInfoCard(
            title = "Cuenta",
            value = email,
            subtitle = "Sesión iniciada correctamente"
        )

        Spacer(
            modifier = Modifier.height(
                14.dp
            )
        )

        SwnlInfoCard(
            title = "Perfil deportivo",
            value = "Pendiente",
            subtitle = "Tus datos, objetivo y deporte principal se configurarán durante el onboarding."
        )

        Spacer(
            modifier = Modifier.height(
                28.dp
            )
        )

        OutlinedButton(
            onClick = onSignOut,
            enabled = !isBusy,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(
                width = 1.dp,
                color = SwnlBorder
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = SwnlGreen
            )
        ) {

            Text(
                text =
                    if (isBusy) {
                        "CERRANDO SESIÓN..."
                    } else {
                        "CERRAR SESIÓN"
                    },
                fontWeight = FontWeight.ExtraBold
            )
        }

        message?.let {

            Spacer(
                modifier = Modifier.height(
                    16.dp
                )
            )

            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}