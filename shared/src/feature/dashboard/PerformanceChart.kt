package com.app.swnl.feature.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.app.swnl.core.design.SwnlSurfaceElevated
import com.app.swnl.feature.training.sessionDateTime

@Composable
internal fun PerformanceChart(activity: DashboardActivityState, accent: Color) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = SwnlSurfaceElevated, contentColor = MaterialTheme.colorScheme.onSurface)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Rendimiento percibido", style = MaterialTheme.typography.titleLarge)
            Text(activity.metricValue(DashboardMetric.PERCEIVED_PERFORMANCE), color = accent)
            val points = activity.chartSessions
            if (!activity.loading && activity.error == null && points.isNotEmpty()) {
                Text(if (points.size == 1) "Una sesión valorada" else "Últimas ${points.size} sesiones valoradas · de más antigua a más reciente")
                Row(Modifier.fillMaxWidth().height(160.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
                        (5 downTo 1).forEach { Text(it.toString(), style = MaterialTheme.typography.labelSmall) }
                    }
                    val grid = MaterialTheme.colorScheme.outline
                    Canvas(Modifier.weight(1f).fillMaxHeight().semantics {
                        contentDescription = points.joinToString(". ") { "${it.title}, ${sessionDateTime(it.startedAtEpochMillis)}: ${it.perceivedPerformance} de 5" }
                    }) {
                        val top = 8.dp.toPx()
                        val height = size.height - 2 * top
                        (0..4).forEach { i ->
                            val y = top + height * i / 4
                            drawLine(grid, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                        }
                        val coords = points.mapIndexed { index, session ->
                            Offset(size.width * (index + 0.5f) / points.size, top + height * (5 - requireNotNull(session.perceivedPerformance)) / 4)
                        }
                        coords.zipWithNext().forEach { (from, to) -> drawLine(accent, from, to, strokeWidth = 3.dp.toPx()) }
                        coords.forEach { drawCircle(accent, 5.dp.toPx(), it) }
                    }
                }
                Text("Cada punto es una sesión; la separación no representa días transcurridos.", style = MaterialTheme.typography.bodySmall)
                points.forEach { session ->
                    Text("${sessionDateTime(session.startedAtEpochMillis)} · ${session.title}: ${session.perceivedPerformance}/5", style = MaterialTheme.typography.bodySmall)
                }
            } else if (!activity.loading && activity.error == null) {
                Text("Finaliza y valora una sesión para empezar tu gráfica.")
            }
        }
    }
}
