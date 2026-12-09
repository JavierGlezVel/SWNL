package com.app.swnl.data.training

import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "nutrition_entries", primaryKeys = ["userId", "id"])
internal data class NutritionEntity(
    val userId: String, val id: String, val day: String, val kind: String,
    val name: String, val calories: Int, val protein: Double, val carbs: Double,
    val fat: Double, val waterMl: Int,
)

@Entity(tableName = "nutrition_targets", primaryKeys = ["userId"])
internal data class NutritionTargetsEntity(
    val userId: String, val calories: Int, val protein: Int, val carbs: Int,
    val fat: Int, val waterMl: Int,
)

@Dao
internal interface NutritionDao {
    @Query("SELECT * FROM nutrition_entries WHERE userId = :owner ORDER BY day DESC, kind, id")
    fun entries(owner: String): Flow<List<NutritionEntity>>

    @Query("SELECT * FROM nutrition_targets WHERE userId = :owner")
    fun targets(owner: String): Flow<List<NutritionTargetsEntity>>

    @Query("""
        INSERT INTO nutrition_entries (userId, id, day, kind, name, calories, protein, carbs, fat, waterMl)
        VALUES (:owner, :id, :day, :kind, :name, :calories, :protein, :carbs, :fat, :waterMl)
        ON CONFLICT(userId, id) DO UPDATE SET day = excluded.day, kind = excluded.kind,
        name = excluded.name, calories = excluded.calories, protein = excluded.protein,
        carbs = excluded.carbs, fat = excluded.fat, waterMl = excluded.waterMl
    """)
    suspend fun save(owner: String, id: String, day: String, kind: String, name: String,
        calories: Int, protein: Double, carbs: Double, fat: Double, waterMl: Int)

    @Query("""
        INSERT INTO nutrition_targets (userId, calories, protein, carbs, fat, waterMl)
        VALUES (:owner, :calories, :protein, :carbs, :fat, :waterMl)
        ON CONFLICT(userId) DO UPDATE SET calories = excluded.calories, protein = excluded.protein,
        carbs = excluded.carbs, fat = excluded.fat, waterMl = excluded.waterMl
    """)
    suspend fun saveTargets(owner: String, calories: Int, protein: Int, carbs: Int, fat: Int, waterMl: Int)

    @Query("DELETE FROM nutrition_entries WHERE userId = :owner AND id = :id")
    suspend fun delete(owner: String, id: String): Int
}
