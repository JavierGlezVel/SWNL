package com.app.swnl.domain.model

/** Values entered by the user, not nutritional recommendations. */
enum class NutritionKind(val title: String) {
    BREAKFAST("Desayuno"), LUNCH("Almuerzo"), SNACK("Merienda"), DINNER("Cena"), WATER("Agua")
}

data class NutritionEntry(
    val id: String,
    val day: String,
    val kind: NutritionKind,
    val name: String = "",
    val calories: Int = 0,
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0,
    val waterMl: Int = 0,
) {
    init {
        require(id.isNotBlank())
        require(Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}").matches(day))
        require(calories in 0..100_000 && listOf(protein, carbs, fat).all { it.isFinite() && it in 0.0..10_000.0 })
        if (kind == NutritionKind.WATER) {
            require(waterMl in 1..10_000 && name.isEmpty() && calories == 0 && protein == 0.0 && carbs == 0.0 && fat == 0.0)
        } else {
            require(name.isNotBlank() && name.length <= 120 && waterMl == 0)
        }
    }
}

/** Zero means that the user has not configured that target. */
data class NutritionTargets(
    val calories: Int = 0,
    val protein: Int = 0,
    val carbs: Int = 0,
    val fat: Int = 0,
    val waterMl: Int = 0,
) {
    init {
        require(calories in 0..100_000 && waterMl in 0..100_000)
        require(listOf(protein, carbs, fat).all { it in 0..10_000 })
    }
}

data class NutritionTotals(
    val calories: Long,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val waterMl: Long,
)

fun nutritionTotals(entries: List<NutritionEntry>, day: String): NutritionTotals {
    val selected = entries.filter { it.day == day }
    return NutritionTotals(selected.sumOf { it.calories.toLong() }, selected.sumOf { it.protein },
        selected.sumOf { it.carbs }, selected.sumOf { it.fat }, selected.sumOf { it.waterMl.toLong() })
}
