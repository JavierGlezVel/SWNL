package com.app.swnl.feature.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.app.swnl.core.components.SwnlInfoCard
import com.app.swnl.core.design.SwnlBlue
import com.app.swnl.core.design.SwnlBorder
import com.app.swnl.core.design.SwnlGreen
import com.app.swnl.core.design.SwnlOrange
import com.app.swnl.core.design.SwnlSurfaceElevated
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.UserProfile

@Composable
fun DashboardScreen(
    profile: UserProfile,
    onOpenTraining: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    val content = dashboardContent(profile)
    val accent = when (profile.sport) {
        SportType.GYM -> SwnlGreen
        SportType.RUNNING -> SwnlBlue
        SportType.FOOTBALL -> SwnlOrange
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()
                .verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 26.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("SWNL", color = SwnlGreen, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                Text("Inicio", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() })
                Text("Hola, ${profile.name}", style = MaterialTheme.typography.titleLarge)
                Text("${profile.sport.title} · ${content.focus}", color = accent, style = MaterialTheme.typography.bodyLarge)
            }

            SwnlInfoCard(
                title = "Tu objetivo",
                value = profile.goal.title,
                subtitle = profile.goal.description,
                accentColor = accent,
            )

            DashboardActivityCard(content, accent, onOpenTraining)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Tu actividad en cifras", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                Text(
                    "Las métricas aparecerán cuando puedas registrar tu actividad.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                // Vertical cards keep long metric names readable at large text sizes.
                content.metrics.forEach { metric ->
                    Card(
                        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
                        colors = CardDefaults.cardColors(containerColor = SwnlSurfaceElevated),
                        border = BorderStroke(1.dp, SwnlBorder),
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(metric.title, style = MaterialTheme.typography.titleMedium, color = accent)
                            Text("Sin datos disponibles", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            TextButton(onClick = onOpenProfile, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text("Ver mi perfil deportivo")
            }
        }
    }
}

@Composable
private fun DashboardActivityCard(content: DashboardContent, accent: Color, onOpenTraining: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SwnlSurfaceElevated),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(content.activityTitle, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
            Text(content.activityDescription, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(onClick = onOpenTraining, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text("Ver sección Entrenar")
            }
        }
    }
}
