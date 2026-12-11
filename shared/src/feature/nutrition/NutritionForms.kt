package com.app.swnl.feature.nutrition

import com.app.swnl.domain.model.*
import com.app.swnl.domain.validation.ProfileValidation

internal data class MealForm(
    val id: String, val day: String, val kind: NutritionKind,
    val name: String = "", val calories: String = "", val protein: String = "",
    val carbs: String = "", val fat: String = "",
) {
    fun toEntry(): NutritionEntry {
        require(name.trim().length in 1..120) { "Introduce un nombre de hasta 120 caracteres." }
        require(kind != NutritionKind.WATER)
        val energy = calories.trim().toIntOrNull()
        require(energy != null && energy in 0..100_000) { "Introduce las kcal como un número entero válido." }
        fun grams(value: String, label: String): Double {
            val parsed = ProfileValidation.parseDecimal(value)
            require(parsed != null && parsed in 0.0..10_000.0 && value.trim().replace(',', '.').substringAfter('.', "").length <= 2) { "Revisa los gramos de $label (hasta dos decimales). Introduce 0 si corresponde." }
            return parsed
        }
        return NutritionEntry(id, day, kind, name.trim(), energy, grams(protein, "proteínas"), grams(carbs, "carbohidratos"), grams(fat, "grasas"))
    }
}

internal fun NutritionEntry.mealForm() = MealForm(id, day, kind, name, calories.toString(), protein.toString(), carbs.toString(), fat.toString())

internal data class TargetsForm(val calories: String, val protein: String, val carbs: String, val fat: String, val water: String) {
    fun toTargets(): NutritionTargets {
        fun parse(value: String, label: String, max: Int): Int {
            if (value.isBlank()) return 0
            val number = value.trim().toIntOrNull()
            require(number != null && number in 0..max) { "Revisa el objetivo de $label." }
            return number
        }
        return NutritionTargets(parse(calories, "calorías", 100_000), parse(protein, "proteínas", 10_000),
            parse(carbs, "carbohidratos", 10_000), parse(fat, "grasas", 10_000), parse(water, "agua", 100_000))
    }
}

internal fun NutritionTargets.editForm() = TargetsForm(calories.toString(), protein.toString(), carbs.toString(), fat.toString(), waterMl.toString())
