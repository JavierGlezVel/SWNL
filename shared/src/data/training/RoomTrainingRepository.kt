package com.app.swnl.data.training

import com.app.swnl.domain.model.TrainingStatus
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.TrainingSession
import com.app.swnl.domain.model.canonicalUuid
import com.app.swnl.domain.repository.TrainingRepository
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll

internal class RoomTrainingRepository(private val dao: TrainingDao, userId: String, private val legacyPath: String? = null) : TrainingRepository {
    private val owner = canonicalUuid(userId)

    private suspend fun ensureImported() { importLegacyTraining(dao, owner, legacyPath) }

    override fun observe(sport: SportType) = flow {
        ensureImported()
        emitAll(dao.observe(owner, sport.name).map { rows -> rows.map { it.toDomain() } })
    }

    override suspend fun find(id: String): TrainingSession? {
        ensureImported()
        return dao.find(owner, canonicalUuid(id))?.toDomain()
    }

    override suspend fun save(session: TrainingSession) {
        ensureImported()
        dao.save(
            userId = owner,
            id = canonicalUuid(session.id),
            sport = session.sport.name,
            title = session.title.trim(),
            startedAtEpochMillis = session.startedAtEpochMillis,
            durationSeconds = session.durationSeconds,
            notes = session.notes,
            perceivedPerformance = session.perceivedPerformance,
            status = session.status.name,
            distanceMeters = session.distanceMeters, effort = session.effort, gymExercisesJson = encodeGymExercises(session.gymExercises),
            executionJson = encodeExecution(session.execution),
            physicalRating = session.physicalRating, technicalRating = session.technicalRating,
        )
    }

    override suspend fun delete(id: String): Boolean {
        ensureImported()
        return dao.delete(owner, canonicalUuid(id)) > 0
    }
}

private fun TrainingEntity.toDomain() = TrainingSession(
    id = id,
    sport = SportType.valueOf(sport),
    title = title,
    startedAtEpochMillis = startedAtEpochMillis,
    durationSeconds = durationSeconds,
    notes = notes,
    perceivedPerformance = perceivedPerformance,
    status = TrainingStatus.valueOf(status),
    distanceMeters = distanceMeters, effort = effort, gymExercises = decodeGymExercises(gymExercisesJson),
    execution = decodeExecution(executionJson),
    physicalRating = physicalRating, technicalRating = technicalRating,
)
