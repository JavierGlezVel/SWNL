package com.app.swnl.feature.dashboard

import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.UserProfile

/** Metric identities are separate from values: only recorded values are shown. */
enum class DashboardMetric(val title: String) {
    SESSIONS("Sesiones"),
    VOLUME("Volumen de carga"),
    PERSONAL_BESTS("Marcas personales"),
    DISTANCE("Distancia"),
    DURATION("Tiempo total"),
    PACE("Ritmo medio"),
    MINUTES("Minutos entrenados"),
    EFFORT("Esfuerzo medio"),
    PERCEIVED_PERFORMANCE("Rendimiento percibido"),
}

data class DashboardContent(
    val profile: UserProfile,
    val focus: String,
    val metrics: List<DashboardMetric>,
)

/** Derived from the current profile; never cached across users or filled with demo results. */
fun dashboardContent(profile: UserProfile): DashboardContent = when (profile.sport) {
    SportType.GYM -> DashboardContent(
        profile = profile,
        focus = "Tu fuerza, sesión a sesión",
        metrics = listOf(DashboardMetric.SESSIONS, DashboardMetric.DURATION, DashboardMetric.VOLUME, DashboardMetric.PERSONAL_BESTS, DashboardMetric.PERCEIVED_PERFORMANCE),
    )
    SportType.RUNNING -> DashboardContent(
        profile = profile,
        focus = "Cada carrera cuenta",
        metrics = listOf(DashboardMetric.SESSIONS, DashboardMetric.DISTANCE, DashboardMetric.DURATION, DashboardMetric.PACE, DashboardMetric.PERCEIVED_PERFORMANCE),
    )
    SportType.FOOTBALL -> DashboardContent(
        profile = profile,
        focus = "Tu evolución dentro del campo",
        metrics = listOf(DashboardMetric.SESSIONS, DashboardMetric.MINUTES, DashboardMetric.EFFORT, DashboardMetric.PERCEIVED_PERFORMANCE),
    )
}
