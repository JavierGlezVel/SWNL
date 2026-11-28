package com.app.swnl.domain.model

import kotlin.math.roundToInt

enum class UnitSystem(val title: String, val heightUnit: String, val weightUnit: String) {
    METRIC("Métricas (cm, kg)", "cm", "kg"),
    IMPERIAL("Imperiales (in, lb)", "in", "lb");

    fun height(cm: Double): String = formatMeasurement(if (this == METRIC) cm else cm / 2.54)
    fun weight(kg: Double): String = formatMeasurement(if (this == METRIC) kg else kg / 0.45359237)
}

private fun formatMeasurement(value: Double): String {
    val tenths = (value * 10).roundToInt()
    return if (tenths % 10 == 0) (tenths / 10).toString()
    else "${tenths / 10},${tenths % 10}"
}
