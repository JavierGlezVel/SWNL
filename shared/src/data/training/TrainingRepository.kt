package com.app.swnl.data.training

import androidx.compose.runtime.Composable
import com.app.swnl.domain.model.GymExercise
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.TrainingDraft
import com.app.swnl.domain.model.TrainingSession
import kotlinx.serialization.json.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Only a refresh signal is shared; no profile or training data is stored here.
private val mutableTrainingChanges = MutableStateFlow(0L)
internal val trainingChanges = mutableTrainingChanges.asStateFlow()

interface TrainingRepository {
    suspend fun save(training: TrainingDraft): Long
    suspend fun getSessions(sport: SportType): List<TrainingSession>
}

class RoomTrainingRepository(private val dao: TrainingDao, userId: String) : TrainingRepository {
    private val accountId = userId.lowercase()

    init {
        require(Regex("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}").matches(accountId))
    }

    override suspend fun save(training: TrainingDraft): Long {
        val id = dao.insert(TrainingEntity(
            userId = accountId,
            sport = training.sport.name,
            title = training.title.trim(),
            durationMinutes = training.durationMinutes,
            recordedAtEpochMillis = training.recordedAtEpochMillis,
            distanceMeters = training.distanceMeters,
            effort = training.effort,
            notes = training.notes.trim(),
            gymExercisesJson = encodeGymExercises(training.gymExercises)
        ))
        mutableTrainingChanges.update { it + 1 }
        return id
    }

    override suspend fun getSessions(sport: SportType): List<TrainingSession> {
        return dao.getSessions(accountId, sport.name).map { entity ->
            TrainingSession(entity.id, TrainingDraft(
                sport = SportType.valueOf(entity.sport),
                title = entity.title,
                durationMinutes = entity.durationMinutes,
                recordedAtEpochMillis = entity.recordedAtEpochMillis,
                distanceMeters = entity.distanceMeters,
                effort = entity.effort,
                notes = entity.notes,
                gymExercises = decodeGymExercises(entity.gymExercisesJson)
            ))
        }
    }
}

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

@Composable
expect fun rememberTrainingRepository(userId: String): TrainingRepository
