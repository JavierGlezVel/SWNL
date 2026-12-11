package com.app.swnl.data.preferences

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private object UnitsStore {
    private var repository: UnitsRepository? = null

    @Synchronized
    fun get(context: Context): UnitsRepository = repository ?: createUnitsRepository(
        context.applicationContext.filesDir.resolve(preferencesFileName).absolutePath
    ).also { repository = it }
}

@Composable
actual fun rememberUnitsRepository(): UnitsRepository = UnitsStore.get(LocalContext.current)
