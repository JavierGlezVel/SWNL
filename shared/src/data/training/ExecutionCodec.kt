package com.app.swnl.data.training

import com.app.swnl.domain.model.*
import kotlinx.serialization.json.*

internal fun encodeExecution(value: RoutineExecution?): String? = value?.let { execution ->
    buildJsonObject {
        put("name", execution.name)
        put("exercises", JsonArray(execution.exercises.map { exercise ->
            buildJsonObject {
                put("name", exercise.name)
                put("series", JsonArray(exercise.series.map { series ->
                    buildJsonObject {
                        put("reps", series.reps)
                        put("weightKg", series.weightKg)
                        put("completed", series.completed)
                    }
                }))
            }
        }))
    }.toString()
}

internal fun decodeExecution(value: String?): RoutineExecution? = value?.let {
    val fields = Json.parseToJsonElement(it).jsonObject
    RoutineExecution(fields.getValue("name").jsonPrimitive.content, fields.getValue("exercises").jsonArray.map { item ->
        val exercise = item.jsonObject
        ExecutionExercise(exercise.getValue("name").jsonPrimitive.content, exercise.getValue("series").jsonArray.map { entry ->
            val series = entry.jsonObject
            ExecutionSet(series.getValue("reps").jsonPrimitive.int, series.getValue("weightKg").jsonPrimitive.double, series.getValue("completed").jsonPrimitive.boolean)
        })
    })
}
