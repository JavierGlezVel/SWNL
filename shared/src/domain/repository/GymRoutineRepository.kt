package com.app.swnl.domain.repository

import com.app.swnl.domain.model.GymRoutine
import kotlinx.coroutines.flow.Flow

interface GymRoutineRepository {
    fun observe(): Flow<List<GymRoutine>>
    suspend fun save(routine: GymRoutine)
    suspend fun delete(id: String): Boolean
}
