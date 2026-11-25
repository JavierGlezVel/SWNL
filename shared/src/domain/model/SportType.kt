package com.app.swnl.domain.model

enum class SportType(
    val title: String,
    val shortName: String,
    val description: String
) {
    GYM(
        title = "Gimnasio",
        shortName = "GYM",
        description = "Rutinas, ejercicios, series y progreso de fuerza."
    ),

    RUNNING(
        title = "Running",
        shortName = "RUN",
        description = "Distancias, tiempos, ritmos y resistencia."
    ),

    FOOTBALL(
        title = "Fútbol",
        shortName = "FÚTBOL",
        description = "Entrenamientos físicos, técnicos y rendimiento."
    )
}