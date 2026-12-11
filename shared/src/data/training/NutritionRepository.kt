package com.app.swnl.data.training

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.app.swnl.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.datetime.LocalDate

internal data class NutritionData(val entries: List<NutritionEntry>, val targets: NutritionTargets)

internal interface NutritionRepository {
    fun observe(): Flow<NutritionData>
    suspend fun save(entry: NutritionEntry)
    suspend fun saveTargets(targets: NutritionTargets)
    suspend fun delete(id: String)
}

internal class RoomNutritionRepository(private val dao: NutritionDao, userId: String) : NutritionRepository {
    private val owner = canonicalUuid(userId)
    override fun observe(): Flow<NutritionData> = combine(dao.entries(owner), dao.targets(owner)) { rows, goals ->
        NutritionData(rows.map {
            NutritionEntry(it.id, it.day, NutritionKind.valueOf(it.kind), it.name, it.calories, it.protein, it.carbs, it.fat, it.waterMl)
        }, goals.firstOrNull()?.let { NutritionTargets(it.calories, it.protein, it.carbs, it.fat, it.waterMl) } ?: NutritionTargets())
    }
    override suspend fun save(entry: NutritionEntry) {
        LocalDate.parse(entry.day)
        dao.save(owner, canonicalUuid(entry.id), entry.day, entry.kind.name, entry.name.trim(),
            entry.calories, entry.protein, entry.carbs, entry.fat, entry.waterMl)
    }
    override suspend fun saveTargets(targets: NutritionTargets) {
        dao.saveTargets(owner, targets.calories, targets.protein, targets.carbs, targets.fat, targets.waterMl)
    }
    override suspend fun delete(id: String) { dao.delete(owner, canonicalUuid(id)) }
}

@Composable
internal fun rememberNutritionRepository(userId: String): NutritionRepository {
    val database = rememberTrainingDatabase()
    return remember(database, userId) { RoomNutritionRepository(database.nutrition(), userId) }
}
