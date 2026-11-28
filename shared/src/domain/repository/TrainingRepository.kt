package com.app.swnl.domain.repository

import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.TrainingSession
import kotlinx.coroutines.flow.Flow

/** An instance belongs to one authenticated account; callers cannot provide another owner. */
interface TrainingRepository {
    fun observe(sport: SportType): Flow<List<TrainingSession>>
    suspend fun find(id: String): TrainingSession?
    suspend fun save(session: TrainingSession)
    suspend fun delete(id: String): Boolean
}
