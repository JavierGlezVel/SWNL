package com.app.swnl.data.training

import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "gym_routines", primaryKeys = ["userId", "id"])
internal data class GymRoutineEntity(
    val userId: String,
    val id: String,
    val name: String,
    val exercisesJson: String,
)

@Dao
internal interface GymRoutineDao {
    @Query("SELECT * FROM gym_routines WHERE userId = :userId ORDER BY name COLLATE NOCASE, id")
    fun observe(userId: String): Flow<List<GymRoutineEntity>>

    @Query("""
        INSERT INTO gym_routines (userId, id, name, exercisesJson)
        VALUES (:userId, :id, :name, :exercisesJson)
        ON CONFLICT(userId, id) DO UPDATE SET
            name = excluded.name, exercisesJson = excluded.exercisesJson
    """)
    suspend fun save(userId: String, id: String, name: String, exercisesJson: String)

    @Query("DELETE FROM gym_routines WHERE userId = :userId AND id = :id")
    suspend fun delete(userId: String, id: String): Int
}
