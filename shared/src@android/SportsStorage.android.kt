package com.app.swnl

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import org.json.JSONArray

@Composable
actual fun rememberSportsStorage(): SportsStorage {
    val context = LocalContext.current.applicationContext
    return remember(context) { AndroidSportsStorage(context) }
}

private class AndroidSportsStorage(context: Context) : SportsStorage {
    private val preferences = context.getSharedPreferences("sports_diary", Context.MODE_PRIVATE)

    override fun load(): List<String> {
        val json = JSONArray(preferences.getString("sports", "[]"))
        return List(json.length()) { json.getString(it) }
    }

    override fun save(sports: List<String>) {
        val previous = preferences.getString("sports", "[]")
        if (!preferences.edit().putString("sports", JSONArray(sports).toString()).commit()) {
            // commit can update the in-memory preferences even when writing to disk fails.
            // Restore the previous value so retrying does not report a false duplicate.
            preferences.edit().putString("sports", previous).commit()
            error("No se pudieron guardar los deportes.")
        }
    }
}
