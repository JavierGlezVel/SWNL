package com.app.swnl.domain.model

enum class Goal(
    val title: String,
    val description: String
) {
    GAIN_MUSCLE(
        title = "Ganar masa muscular",
        description = "Mejorar la fuerza y aumentar la masa muscular."
    ),

    LOSE_FAT(
        title = "Perder grasa",
        description = "Trabajar hacia una mejora de la composición corporal."
    ),

    IMPROVE_ENDURANCE(
        title = "Mejorar resistencia",
        description = "Aumentar la capacidad para mantener el esfuerzo."
    ),

    IMPROVE_PERFORMANCE(
        title = "Mejorar rendimiento",
        description = "Progresar en las capacidades de tu deporte."
    ),

    STAY_FIT(
        title = "Mantenerme en forma",
        description = "Mantener una rutina deportiva activa y constante."
    )
}