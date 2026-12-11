package com.app.swnl.data.training

import androidx.room3.Dao
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
internal interface TrainingDao {
    @Query("SELECT * FROM training_sessions WHERE userId = :userId AND sport = :sport ORDER BY startedAtEpochMillis DESC, id ASC")
    fun observe(userId: String, sport: String): Flow<List<TrainingEntity>>

    @Query("SELECT * FROM training_sessions WHERE userId = :userId AND id = :id")
    suspend fun find(userId: String, id: String): TrainingEntity?

    @Query("""
        INSERT INTO training_sessions (userId, id, sport, title, startedAtEpochMillis, durationSeconds, notes, perceivedPerformance, status, distanceMeters, effort, gymExercisesJson, executionJson, physicalRating, technicalRating)
        VALUES (:userId, :id, :sport, :title, :startedAtEpochMillis, :durationSeconds, :notes, :perceivedPerformance, :status, :distanceMeters, :effort, :gymExercisesJson, :executionJson, :physicalRating, :technicalRating)
        ON CONFLICT(userId, id) DO UPDATE SET
            sport = excluded.sport, title = excluded.title,
            startedAtEpochMillis = excluded.startedAtEpochMillis,
            durationSeconds = excluded.durationSeconds, notes = excluded.notes, perceivedPerformance = excluded.perceivedPerformance, status = excluded.status, distanceMeters = excluded.distanceMeters, effort = excluded.effort, gymExercisesJson = excluded.gymExercisesJson, executionJson = excluded.executionJson, physicalRating = excluded.physicalRating, technicalRating = excluded.technicalRating
    """)
    suspend fun save(userId: String, id: String, sport: String, title: String,
                     startedAtEpochMillis: Long, durationSeconds: Long, notes: String, perceivedPerformance: Int?, status: String, distanceMeters: Int?, effort: Int?, gymExercisesJson: String?, executionJson: String?, physicalRating: Int? = null, technicalRating: Int? = null)

    @Query("SELECT COUNT(*) FROM legacy_training_imports WHERE userId = :userId")
    suspend fun wasImported(userId: String): Int

    @androidx.room3.Insert(onConflict = androidx.room3.OnConflictStrategy.IGNORE)
    suspend fun insertImported(rows: List<TrainingEntity>)

    @androidx.room3.Insert(onConflict = androidx.room3.OnConflictStrategy.IGNORE)
    suspend fun markImported(marker: LegacyTrainingImport)

    @androidx.room3.Transaction
    suspend fun importLegacy(rows: List<TrainingEntity>, owner: String) {
        if (wasImported(owner) != 0) return
        insertImported(rows)
        markImported(LegacyTrainingImport(owner))
    }

    @Query("DELETE FROM training_sessions WHERE userId = :userId AND id = :id")
    suspend fun delete(userId: String, id: String): Int
}
