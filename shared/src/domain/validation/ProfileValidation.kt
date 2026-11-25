package com.app.swnl.domain.validation

object ProfileValidation {

    fun name(value: String): String? {
        val name = value.trim()

        return when {
            name.isBlank() ->
                "Introduce tu nombre."

            name.length > 60 ->
                "El nombre no puede superar los 60 caracteres."

            else -> null
        }
    }

    fun age(value: String): String? {
        val age = value.trim().toIntOrNull()

        return when {
            age == null ->
                "Introduce una edad válida."

            age !in 1..120 ->
                "Introduce una edad entre 1 y 120 años."

            else -> null
        }
    }

    fun height(value: String): String? {
        val height = parseDecimal(value)

        return when {
            height == null ->
                "Introduce una altura válida."

            height !in 50.0..250.0 ->
                "Introduce la altura en centímetros."

            else -> null
        }
    }

    fun weight(value: String): String? {
        val weight = parseDecimal(value)

        return when {
            weight == null ->
                "Introduce un peso válido."

            weight !in 10.0..500.0 ->
                "Introduce el peso en kilogramos."

            else -> null
        }
    }

    fun parseDecimal(value: String): Double? {
        val normalized = value.trim().replace(',', '.')

        if (!Regex("[0-9]+(\\.[0-9]+)?").matches(normalized)) {
            return null
        }

        return normalized.toDoubleOrNull()
            ?.takeIf { it.isFinite() }
    }
}