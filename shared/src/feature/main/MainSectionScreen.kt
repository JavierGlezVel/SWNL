package com.app.swnl.feature.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import com.app.swnl.core.design.*
import com.app.swnl.domain.model.UserProfile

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
        description = "Tu espacio deportivo empieza aquí."
    ),

    TRAINING(
        title = "Entrenar",
        symbol = "▶",
        eyebrow = "ENTRENAMIENTO",
        description = "Crea y realiza entrenamientos adaptados a tu deporte."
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
        description = "Tus datos y objetivos deportivos."
    )
}

@Composable
fun MainSectionScreen(
    section: MainSection,
    profile: UserProfile
) {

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
            text = section.eyebrow,
            style = MaterialTheme.typography.labelLarge,
            color = sectionAccent(section)
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = section.title,
            style = MaterialTheme.typography.headlineLarge,
            color = SwnlTextPrimary
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = if (section == MainSection.HOME) {

                "Hola, ${profile.name}. ¿Preparado para seguir progresando?"

            } else {

                section.description
            },
            style = MaterialTheme.typography.bodyLarge,
            color = SwnlTextSecondary
        )

        Spacer(Modifier.height(26.dp))

        if (section == MainSection.HOME) {

            SwnlInfoCard(
                title = "Tu deporte",
                value = profile.sport.title,
                subtitle = profile.sport.description
            )

            Spacer(Modifier.height(14.dp))

            SwnlInfoCard(
                title = "Tu objetivo",
                value = profile.goal.title,
                subtitle = profile.goal.description
            )

            Spacer(Modifier.height(14.dp))

            SwnlInfoCard(
                title = "Esta semana",
                value = "0 sesiones",
                subtitle = "Todavía no tienes entrenamientos registrados."
            )

        } else {

            SectionPreview(section)

            Spacer(Modifier.height(20.dp))

            SwnlInfoCard(
                title = "Deporte seleccionado",
                value = profile.sport.title,
                subtitle = "Tu experiencia se adaptará a esta disciplina.",
                accentColor = sectionAccent(section)
            )
        }
    }
}

@Composable
private fun SectionPreview(
    section: MainSection
) {

    when (section) {

        MainSection.HOME -> Unit

        MainSection.TRAINING -> {

            SwnlInfoCard(
                title = "Entrenamiento",
                value = "Sin sesiones todavía",
                subtitle = "Tus rutinas y entrenamientos aparecerán aquí."
            )
        }

        MainSection.PROGRESS -> {

            SwnlInfoCard(
                title = "Progreso",
                value = "Empieza a registrar",
                subtitle = "Registra entrenamientos para consultar tu evolución.",
                accentColor = SwnlBlue
            )
        }

        MainSection.NUTRITION -> {

            SwnlInfoCard(
                title = "Nutrición",
                value = "Sin registros",
                subtitle = "Aquí podrás registrar calorías, macronutrientes y agua.",
                accentColor = SwnlOrange
            )
        }

        MainSection.PROFILE -> {

            SwnlInfoCard(
                title = "Perfil deportivo",
                value = "Configurado",
                subtitle = "Consulta tus datos desde tu perfil."
            )
        }
    }
}

private fun sectionAccent(
    section: MainSection
): Color {

    return when (section) {

        MainSection.PROGRESS -> SwnlBlue

        MainSection.NUTRITION -> SwnlOrange

        else -> SwnlGreen
    }
}