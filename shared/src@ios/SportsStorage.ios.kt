package com.app.swnl

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSUserDefaults

@Composable
actual fun rememberSportsStorage(): SportsStorage = remember { IosSportsStorage() }

private class IosSportsStorage : SportsStorage {
    private val preferences = NSUserDefaults.standardUserDefaults
    private val key = "swnl.sports"

    override fun load(): List<String> {
        if (preferences.objectForKey(key) == null) return emptyList()
        val values = checkNotNull(preferences.arrayForKey(key)) {
            "Los deportes guardados no se pueden leer."
        }
        return values.map { value ->
            check(value is String) { "Los deportes guardados no se pueden leer." }
            value
        }
    }

    override fun save(sports: List<String>) {
        preferences.setObject(sports, forKey = key)
    }
}
