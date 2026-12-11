package com.app.swnl.feature.dashboard

import com.app.swnl.core.design.SwnlTextButton as TextButton

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Text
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
    onOpenProfile: () -> Unit,
    activity: DashboardActivityState = DashboardActivityState(),
    onRetryActivity: () -> Unit = {},
    onOpenProgress: () -> Unit = {},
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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    com.app.swnl.core.components.SwnlLogo(Modifier.size(48.dp))
                    Text("SWNL", color = SwnlGreen, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                }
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

            if (activity.loading) Text("Cargando tu actividad…")
            activity.error?.let { error ->
                Text(error, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = onRetryActivity) { Text("Reintentar") }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Tu actividad en cifras", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                Text(
                    "Sesiones finalizadas de ${profile.sport.title} en este dispositivo.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                // Vertical cards keep long metric names readable at large text sizes.
                content.metrics.filter { it != DashboardMetric.PERCEIVED_PERFORMANCE }.forEach { metric ->
                    Card(
                        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
                        colors = CardDefaults.cardColors(containerColor = SwnlSurfaceElevated),
                        border = BorderStroke(1.dp, SwnlBorder),
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(metric.title, style = MaterialTheme.typography.titleMedium, color = accent)
                            Text(activity.metricValue(metric), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            if (!activity.loading && activity.error == null) {
                val summary = com.app.swnl.domain.model.summarizeTraining(activity.sessions, profile.sport, kotlin.time.Clock.System.now().toEpochMilliseconds())
                Text("Últimos 7 días", style = MaterialTheme.typography.titleLarge)
                Text("Ventana móvil de 168 horas · sesiones finalizadas")
                com.app.swnl.feature.progress.ActivityMetrics(summary.recent, profile.sport, accent)
            }
            TextButton(onClick = onOpenProgress, modifier = Modifier.fillMaxWidth()) { Text("Ver historial y marcas en Progreso") }
            PerformanceChart(activity, accent)

            TextButton(onClick = onOpenProfile, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text("Ver mi perfil deportivo")
            }
        }
    }
}
