package com.app.swnl.feature.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.vector.ImageVector
import com.app.swnl.core.designsystem.SwnlIcons
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

enum class MainSection(
    val title: String,
    val icon: ImageVector,
    val description: String
) {

    HOME(
        title = "Inicio",
        icon = SwnlIcons.Home,
        description = "Aquí aparecerá tu resumen deportivo y el entrenamiento de hoy."
    ),

    TRAINING(
        title = "Entrenar",
        icon = SwnlIcons.Training,
        description = "Aquí estarán tus rutinas y sesiones deportivas."
    ),

    PROGRESS(
        title = "Progreso",
        icon = SwnlIcons.Progress,
        description = "Aquí podrás consultar estadísticas, evolución y marcas personales."
    ),

    NUTRITION(
        title = "Nutrición",
        icon = SwnlIcons.Nutrition,
        description = "Aquí podrás registrar y consultar tu seguimiento nutricional."
    ),

    PROFILE(
        title = "Perfil",
        icon = SwnlIcons.Profile,
        description = "Aquí estarán tus datos, objetivos, deporte y configuración."
    )
}

@Composable
fun MainSectionScreen(
    section: MainSection
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),

        verticalArrangement = Arrangement.Center,

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Icon(
            imageVector = section.icon,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(
            modifier = Modifier.height(14.dp)
        )

        Text(
            text = section.title,
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        Text(
            text = section.description,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}