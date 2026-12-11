package com.app.swnl.data.training

import androidx.compose.runtime.*
import androidx.room3.*
import com.app.swnl.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.*
import kotlin.time.Clock

@Entity(tableName = "body_weights", primaryKeys = ["userId", "day"])
internal data class BodyWeightEntity(val userId: String, val day: String, val kilograms: Double)

@Dao
internal interface BodyWeightDao {
    @Query("SELECT * FROM body_weights WHERE userId = :owner ORDER BY day DESC")
    fun observe(owner: String): Flow<List<BodyWeightEntity>>
    @Query("INSERT INTO body_weights (userId, day, kilograms) VALUES (:owner, :day, :kilograms) ON CONFLICT(userId, day) DO UPDATE SET kilograms = excluded.kilograms")
    suspend fun save(owner: String, day: String, kilograms: Double)
    @Query("DELETE FROM body_weights WHERE userId = :owner AND day = :day")
    suspend fun delete(owner: String, day: String)
}

internal fun bodyWeightToday() = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
internal interface BodyWeightRepository {
    fun observe(): Flow<List<BodyWeight>>
    suspend fun save(entry: BodyWeight)
    suspend fun delete(day: LocalDate)
}
internal class RoomBodyWeightRepository(private val dao: BodyWeightDao, userId: String) : BodyWeightRepository {
    private val owner = canonicalUuid(userId)
    override fun observe() = dao.observe(owner).map { rows -> rows.map { BodyWeight(LocalDate.parse(it.day), it.kilograms) } }
    override suspend fun save(entry: BodyWeight) {
        require(entry.day <= bodyWeightToday()) { "No puedes registrar un peso futuro." }
        dao.save(owner, entry.day.toString(), entry.kilograms)
    }
    override suspend fun delete(day: LocalDate) = dao.delete(owner, day.toString())
}
@Composable
internal fun rememberBodyWeightRepository(userId: String): BodyWeightRepository {
    val database = rememberTrainingDatabase()
    return remember(database, userId) { RoomBodyWeightRepository(database.bodyWeights(), userId) }
}
