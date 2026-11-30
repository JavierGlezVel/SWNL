package com.app.swnl.data.training

import com.app.swnl.domain.model.TrainingStatus
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.TrainingSession
import com.app.swnl.domain.model.canonicalUuid
import com.app.swnl.domain.repository.TrainingRepository
import kotlinx.coroutines.flow.map

internal class RoomTrainingRepository(private val dao: TrainingDao, userId: String) : TrainingRepository {
    private val owner = canonicalUuid(userId)

    override fun observe(sport: SportType) = dao.observe(owner, sport.name).map { rows -> rows.map { it.toDomain() } }

    override suspend fun find(id: String): TrainingSession? = dao.find(owner, canonicalUuid(id))?.toDomain()

    override suspend fun save(session: TrainingSession) {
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
        )
    }

    override suspend fun delete(id: String): Boolean = dao.delete(owner, canonicalUuid(id)) > 0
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
)
