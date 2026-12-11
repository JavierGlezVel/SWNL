package com.app.swnl.data.training

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.app.swnl.domain.model.GymRoutine
import com.app.swnl.domain.model.canonicalUuid
import com.app.swnl.domain.repository.GymRoutineRepository
import kotlinx.coroutines.flow.map

internal class RoomGymRoutineRepository(
    private val dao: GymRoutineDao,
    userId: String,
) : GymRoutineRepository {
    private val owner = canonicalUuid(userId)

    override fun observe() = dao.observe(owner).map { rows ->
        rows.map { GymRoutine(it.id, it.name, decodeGymExercises(it.exercisesJson)) }
    }

    override suspend fun save(routine: GymRoutine) {
        dao.save(owner, canonicalUuid(routine.id), routine.name.trim(),
            requireNotNull(encodeGymExercises(routine.exercises)))
    }

    override suspend fun delete(id: String): Boolean = dao.delete(owner, canonicalUuid(id)) > 0
}

@Composable
internal fun rememberGymRoutineRepository(userId: String): GymRoutineRepository {
    val database = rememberTrainingDatabase()
    return remember(database, userId) { RoomGymRoutineRepository(database.routines(), userId) }
}
