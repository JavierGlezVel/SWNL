package com.app.swnl.feature.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class MainSection(
    val title: String,
    val symbol: String,
    val description: String
) {

    HOME(
        title = "Inicio",
        symbol = "⌂",
        description = "Aquí aparecerá tu resumen deportivo y el entrenamiento de hoy."
    ),

    TRAINING(
        title = "Entrenar",
        symbol = "▶",
        description = "Aquí estarán tus rutinas y sesiones deportivas."
    ),

    PROGRESS(
        title = "Progreso",
        symbol = "↗",
        description = "Aquí podrás consultar estadísticas, evolución y marcas personales."
    ),

    NUTRITION(
        title = "Nutrición",
        symbol = "●",
        description = "Aquí podrás registrar y consultar tu seguimiento nutricional."
    ),

    PROFILE(
        title = "Perfil",
        symbol = "☺",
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
            .padding(28.dp),

        verticalArrangement = Arrangement.Center,

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = section.symbol,
            fontSize = 46.sp,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(
            modifier = Modifier.height(14.dp)
        )

        Text(
            text = section.title,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        Text(
            text = section.description,
            textAlign = TextAlign.Center,
            fontSize = 16.sp,
            lineHeight = 23.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}