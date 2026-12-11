package com.app.swnl.domain.model

import kotlinx.datetime.LocalDate

/** One manually recorded measurement per local calendar day, shared across sports. */
data class BodyWeight(val day: LocalDate, val kilograms: Double) {
    init {
        require(day.year >= 1900) { "Elige una fecha desde 1900." }
        require(kilograms.isFinite() && kilograms in 10.0..500.0) { "Introduce un peso entre 10 y 500 kg." }
    }
}
