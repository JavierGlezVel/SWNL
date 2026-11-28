package com.app.swnl.data.preferences

import androidx.compose.runtime.Composable
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.app.swnl.domain.model.UnitSystem
import kotlinx.coroutines.flow.first
import okio.Path.Companion.toPath

interface UnitsRepository {
    suspend fun load(userId: String): UnitSystem
    suspend fun save(userId: String, units: UnitSystem)
}

class DataStoreUnitsRepository(private val store: DataStore<Preferences>) : UnitsRepository {
    override suspend fun load(userId: String): UnitSystem {
        val saved = store.data.first()[key(userId)] ?: return UnitSystem.METRIC
        return UnitSystem.entries.firstOrNull { it.name == saved }
            ?: error("Preferencia de unidades no compatible.")
    }

    override suspend fun save(userId: String, units: UnitSystem) {
        val key = key(userId)
        store.edit { it[key] = units.name }
    }

    private fun key(userId: String): Preferences.Key<String> {
        require(Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}").matches(userId))
        return stringPreferencesKey("units_${userId.lowercase()}")
    }
}

internal const val preferencesFileName = "swnl.preferences_pb"

// Call once per process; platform holders keep the same instance across screens.
internal fun createUnitsRepository(path: String): UnitsRepository = DataStoreUnitsRepository(
    PreferenceDataStoreFactory.createWithPath(produceFile = { path.toPath() })
)

@Composable
expect fun rememberUnitsRepository(): UnitsRepository
