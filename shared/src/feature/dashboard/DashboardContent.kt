package com.app.swnl.feature.dashboard

import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.UserProfile

/** Metric identities are separate from values: no activity source exists yet. */
enum class DashboardMetric(val title: String) {
    SESSIONS("Sesiones"),
    VOLUME("Volumen de carga"),
    PERSONAL_BESTS("Marcas personales"),
    DISTANCE("Distancia"),
    DURATION("Tiempo total"),
    PACE("Ritmo medio"),
    MINUTES("Minutos entrenados"),
    PERCEIVED_PERFORMANCE("Rendimiento percibido"),
}

data class DashboardContent(
    val profile: UserProfile,
    val focus: String,
    val metrics: List<DashboardMetric>,
    val activityTitle: String,
    val activityDescription: String,
)

/** Derived from the current profile; never cached across users or filled with demo results. */
fun dashboardContent(profile: UserProfile): DashboardContent = when (profile.sport) {
    SportType.GYM -> DashboardContent(
        profile = profile,
        focus = "Tu fuerza, sesión a sesión",
        metrics = listOf(DashboardMetric.SESSIONS, DashboardMetric.VOLUME, DashboardMetric.PERSONAL_BESTS),
        activityTitle = "Tu próxima rutina empieza aquí",
        activityDescription = "Aquí podrás consultar tu rutina y tu último entrenamiento. La creación de rutinas y el registro de series estarán disponibles próximamente.",
    )
    SportType.RUNNING -> DashboardContent(
        profile = profile,
        focus = "Cada carrera cuenta",
        metrics = listOf(DashboardMetric.DISTANCE, DashboardMetric.DURATION, DashboardMetric.PACE),
        activityTitle = "Un espacio para tus carreras",
        activityDescription = "Aquí podrás consultar tu última carrera y seguir tus distancias, tiempos y ritmos. El registro de carreras estará disponible próximamente.",
    )
    SportType.FOOTBALL -> DashboardContent(
        profile = profile,
        focus = "Tu evolución dentro del campo",
        metrics = listOf(DashboardMetric.SESSIONS, DashboardMetric.MINUTES, DashboardMetric.PERCEIVED_PERFORMANCE),
        activityTitle = "Prepara tu próxima sesión",
        activityDescription = "Aquí podrás consultar tu trabajo físico y técnico y valorar tus sesiones. El registro de entrenamientos de fútbol estará disponible próximamente.",
    )
}
