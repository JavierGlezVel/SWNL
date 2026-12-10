package com.app.swnl.data.training

import androidx.compose.runtime.*
import androidx.room3.*
import com.app.swnl.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate

@Entity(tableName = "sport_goals", primaryKeys = ["userId", "id"])
internal data class SportGoalEntity(
    val userId: String, val id: String, val sport: String, val metric: String,
    val target: Double, val startDay: String, val endDay: String,
)

@Dao
internal interface SportGoalDao {
    @Query("SELECT * FROM sport_goals WHERE userId = :owner AND sport = :sport ORDER BY startDay DESC, id ASC")
    fun observe(owner: String, sport: String): Flow<List<SportGoalEntity>>
    @Query("""
        INSERT INTO sport_goals (userId, id, sport, metric, target, startDay, endDay)
        VALUES (:owner, :id, :sport, :metric, :target, :startDay, :endDay)
        ON CONFLICT(userId, id) DO UPDATE SET sport = excluded.sport,
        metric = excluded.metric, target = excluded.target,
        startDay = excluded.startDay, endDay = excluded.endDay
    """)
    suspend fun save(owner: String, id: String, sport: String, metric: String,
        target: Double, startDay: String, endDay: String)
    @Query("DELETE FROM sport_goals WHERE userId = :owner AND id = :id")
    suspend fun delete(owner: String, id: String)
}

internal interface SportGoalRepository {
    fun observe(sport: SportType): Flow<List<SportGoal>>
    suspend fun save(goal: SportGoal)
    suspend fun delete(id: String)
}

internal class RoomSportGoalRepository(private val dao: SportGoalDao, userId: String) : SportGoalRepository {
    private val owner = canonicalUuid(userId)
    override fun observe(sport: SportType) = dao.observe(owner, sport.name).map { rows -> rows.map {
        SportGoal(it.id, SportType.valueOf(it.sport), GoalMetric.valueOf(it.metric), it.target, LocalDate.parse(it.startDay), LocalDate.parse(it.endDay))
    } }
    override suspend fun save(goal: SportGoal) = dao.save(owner, canonicalUuid(goal.id), goal.sport.name, goal.metric.name, goal.target, goal.start.toString(), goal.end.toString())
    override suspend fun delete(id: String) = dao.delete(owner, canonicalUuid(id))
}

@Composable
internal fun rememberSportGoalRepository(userId: String): SportGoalRepository {
    val database = rememberTrainingDatabase()
    return remember(database, userId) { RoomSportGoalRepository(database.goals(), userId) }
}
