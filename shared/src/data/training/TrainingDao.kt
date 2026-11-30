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
        INSERT INTO training_sessions (userId, id, sport, title, startedAtEpochMillis, durationSeconds, notes, perceivedPerformance, status)
        VALUES (:userId, :id, :sport, :title, :startedAtEpochMillis, :durationSeconds, :notes, :perceivedPerformance, :status)
        ON CONFLICT(userId, id) DO UPDATE SET
            sport = excluded.sport, title = excluded.title,
            startedAtEpochMillis = excluded.startedAtEpochMillis,
            durationSeconds = excluded.durationSeconds, notes = excluded.notes, perceivedPerformance = excluded.perceivedPerformance, status = excluded.status
    """)
    suspend fun save(userId: String, id: String, sport: String, title: String,
                     startedAtEpochMillis: Long, durationSeconds: Long, notes: String, perceivedPerformance: Int?, status: String)

    @Query("DELETE FROM training_sessions WHERE userId = :userId AND id = :id")
    suspend fun delete(userId: String, id: String): Int
}
