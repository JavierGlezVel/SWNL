package com.app.swnl.feature.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.app.swnl.core.components.SwnlInfoCard
import com.app.swnl.core.design.SwnlBackground
import com.app.swnl.core.design.SwnlBlue
import com.app.swnl.core.design.SwnlGreen
import com.app.swnl.core.design.SwnlOrange

enum class MainSection(
    val title: String,
    val symbol: String,
    val eyebrow: String,
    val description: String
) {

    HOME(
        title = "Inicio",
        symbol = "⌂",
        eyebrow = "TU DÍA",
        description = "Tu resumen deportivo aparecerá aquí cuando completes el onboarding."
    ),

    TRAINING(
        title = "Entrenar",
        symbol = "▶",
        eyebrow = "ENTRENAMIENTO",
        description = "Aquí podrás crear y realizar entrenamientos adaptados a tu deporte."
    ),

    PROGRESS(
        title = "Progreso",
        symbol = "↗",
        eyebrow = "EVOLUCIÓN",
        description = "Tus estadísticas, marcas y evolución se reunirán en esta sección."
    ),

    NUTRITION(
        title = "Nutrición",
        symbol = "●",
        eyebrow = "ALIMENTACIÓN",
        description = "Aquí podrás registrar tu seguimiento nutricional diario."
    ),

    PROFILE(
        title = "Perfil",
        symbol = "☺",
        eyebrow = "TU CUENTA",
        description = "Tus datos, objetivos, deporte principal y configuración estarán aquí."
    )
}

@Composable
fun MainSectionScreen(
    section: MainSection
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
            text =
                "SWNL",

            color =
                SwnlGreen,

            style =
                MaterialTheme
                    .typography
                    .labelLarge,

            fontWeight =
                FontWeight.Black
        )

        Spacer(
            modifier =
                Modifier.height(
                    28.dp
                )
        )

        Text(
            text =
                section.eyebrow,

            style =
                MaterialTheme
                    .typography
                    .labelLarge,

            color =
                sectionAccent(
                    section
                )
        )

        Spacer(
            modifier =
                Modifier.height(
                    6.dp
                )
        )

        Text(
            text =
                section.title,

            style =
                MaterialTheme
                    .typography
                    .headlineLarge,

            color =
                MaterialTheme
                    .colorScheme
                    .onBackground
        )

        Spacer(
            modifier =
                Modifier.height(
                    10.dp
                )
        )

        Text(
            text =
                section.description,

            style =
                MaterialTheme
                    .typography
                    .bodyLarge,

            color =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant
        )

        Spacer(
            modifier =
                Modifier.height(
                    30.dp
                )
        )

        SectionPreview(
            section =
                section
        )

        Spacer(
            modifier =
                Modifier.height(
                    20.dp
                )
        )

        Text(
            text =
                "VISTA PREVIA",

            style =
                MaterialTheme
                    .typography
                    .labelLarge,

            color =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant
        )

        Spacer(
            modifier =
                Modifier.height(
                    12.dp
                )
        )

        Row(
            modifier =
                Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.spacedBy(
                    12.dp
                )
        ) {

            SwnlInfoCard(
                title =
                    "Semana",

                value =
                    "0",

                subtitle =
                    "Sesiones registradas",

                modifier =
                    Modifier.weight(
                        1f
                    ),

                accentColor =
                    sectionAccent(
                        section
                    )
            )

            SwnlInfoCard(
                title =
                    "Objetivo",

                value =
                    "—",

                subtitle =
                    "Pendiente de configurar",

                modifier =
                    Modifier.weight(
                        1f
                    ),

                accentColor =
                    sectionAccent(
                        section
                    )
            )
        }
    }
}

@Composable
private fun SectionPreview(
    section: MainSection
) {

    when (section) {

        MainSection.HOME -> {

            SwnlInfoCard(
                title =
                    "Tu próximo paso",

                value =
                    "Configura tu perfil",

                subtitle =
                    "Después del onboarding, esta pantalla se adaptará a tu deporte."
            )
        }

        MainSection.TRAINING -> {

            SwnlInfoCard(
                title =
                    "Entrenamiento",

                value =
                    "Sin sesiones todavía",

                subtitle =
                    "Tus rutinas y entrenamientos aparecerán aquí cuando empecemos el módulo deportivo."
            )
        }

        MainSection.PROGRESS -> {

            SwnlInfoCard(
                title =
                    "Progreso",

                value =
                    "Empieza a registrar",

                subtitle =
                    "Necesitamos entrenamientos guardados antes de poder mostrar estadísticas.",

                accentColor =
                    SwnlBlue
            )
        }

        MainSection.NUTRITION -> {

            SwnlInfoCard(
                title =
                    "Nutrición",

                value =
                    "Objetivo pendiente",

                subtitle =
                    "Calorías, macronutrientes y agua aparecerán aquí.",

                accentColor =
                    SwnlOrange
            )
        }

        MainSection.PROFILE -> {

            SwnlInfoCard(
                title =
                    "Perfil deportivo",

                value =
                    "Sin configurar",

                subtitle =
                    "En el onboarding elegirás tus datos, objetivo y deporte principal."
            )
        }
    }
}

private fun sectionAccent(
    section: MainSection
): Color {

    return when (section) {

        MainSection.PROGRESS ->
            SwnlBlue

        MainSection.NUTRITION ->
            SwnlOrange

        else ->
            SwnlGreen
    }
}