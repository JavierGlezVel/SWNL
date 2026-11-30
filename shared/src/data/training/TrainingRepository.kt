package com.app.swnl.data.training

import com.app.swnl.domain.model.GymExercise
import kotlinx.serialization.json.*

internal fun encodeGymExercises(exercises: List<GymExercise>): String? {
    if (exercises.isEmpty()) return null
    return JsonArray(exercises.map { exercise ->
        JsonObject(mapOf(
            "name" to JsonPrimitive(exercise.name),
            "sets" to JsonPrimitive(exercise.sets),
            "reps" to JsonPrimitive(exercise.reps),
            "weightKg" to JsonPrimitive(exercise.weightKg)
        ))
    }).toString()
}

internal fun decodeGymExercises(value: String?): List<GymExercise> {
    if (value == null) return emptyList()
    return Json.parseToJsonElement(value).jsonArray.map { item ->
        val fields = item.jsonObject
        GymExercise(
            name = fields.getValue("name").jsonPrimitive.content,
            sets = fields.getValue("sets").jsonPrimitive.int,
            reps = fields.getValue("reps").jsonPrimitive.int,
            weightKg = fields.getValue("weightKg").jsonPrimitive.double
        )
    }
}
