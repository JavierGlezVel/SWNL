package com.app.swnl.feature.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.swnl.core.components.SwnlInfoCard
import com.app.swnl.core.design.*
import com.app.swnl.domain.model.UserProfile
import com.app.swnl.feature.progress.*

@Composable
fun DashboardScreen(
    profile: UserProfile,
    userId: String,
    onOpenTraining: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenProgress: () -> Unit
) {
    val model = rememberProgressModel(
        userId,
        profile.sport
    )

    val state by model.state
        .collectAsStateWithLifecycle()

    DashboardContentView(
        profile = profile,
        state = state,
        onOpenTraining = onOpenTraining,
        onOpenProfile = onOpenProfile,
        onOpenProgress = onOpenProgress,
        onRefresh = model::refresh
    )
}

@Composable
internal fun DashboardContentView(
    profile: UserProfile,
    state: ProgressUiState,
    onOpenTraining: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenProgress: () -> Unit,
    onRefresh: () -> Unit
) {
    val content = dashboardContent(profile)
    val accent = sportAccent(profile.sport)
    val summary = state.summary

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 22.dp,
                    vertical = 26.dp
                ),
            verticalArrangement =
                Arrangement.spacedBy(20.dp)
        ) {
            Column(
                verticalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "SWNL",
                    color = SwnlGreen,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black
                )

                Text(
                    "Inicio",
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.semantics {
                        heading()
                    }
                )

                Text(
                    "Hola, ${profile.name}",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    "${profile.sport.title} · ${content.focus}",
                    color = accent,
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            SwnlInfoCard(
                title = "Tu objetivo",
                value = profile.goal.title,
                subtitle = profile.goal.description,
                accentColor = accent
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = SwnlSurfaceElevated
                ),
                border = BorderStroke(
                    1.dp,
                    accent.copy(alpha = 0.5f)
                ),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Último entrenamiento",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics {
                            heading()
                        }
                    )

                    val latest = summary
                        ?.history
                        ?.firstOrNull()
                        ?.training

                    when {
                        latest != null -> {
                            Text(
                                latest.title,
                                color = accent,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                "${latest.durationMinutes} minutos"
                            )
                        }

                        summary != null -> {
                            Text(
                                "Todavía no has registrado entrenamientos."
                            )
                        }

                        else -> {
                            Text(
                                "Actividad aún no disponible.",
                                color = SwnlTextSecondary
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenTraining,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Ver sección Entrenar")
                    }
                }
            }

            Text(
                "Tu actividad · últimos 7 días",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics {
                    heading()
                }
            )

            if (summary == null) {
                ActivityStatus(
                    state,
                    onRefresh
                )
            } else {
                ActivityMetrics(
                    summary.recent,
                    profile.sport,
                    accent
                )

                Text(
                    "${summary.total.sessions} sesiones en total",
                    color = SwnlTextSecondary
                )

                OutlinedButton(
                    onClick = onOpenProgress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text("Ver historial y progreso")
                }

                TextButton(
                    onClick = onRefresh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text("Actualizar actividad")
                }
            }

            TextButton(
                onClick = onOpenProfile,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text("Ver mi perfil deportivo")
            }
        }
    }
}