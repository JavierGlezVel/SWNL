package com.app.swnl.data.training

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.room3.Room

internal actual fun openTrainingDatabase(path: String): TrainingDatabase = buildTrainingDatabase(
    Room.databaseBuilder<TrainingDatabase>(name = path, factory = { TrainingDatabaseConstructor.initialize() })
)

private object TrainingStore {
    private var database: TrainingDatabase? = null

    @Synchronized
    fun get(context: Context): TrainingDatabase = database ?: openTrainingDatabase(
        context.applicationContext.filesDir.resolve(trainingDatabaseFile).absolutePath
    ).also { database = it }
}

@Composable
internal actual fun rememberTrainingDatabase(): TrainingDatabase = TrainingStore.get(LocalContext.current)

@Composable
internal actual fun rememberLegacyTrainingPath(): String? {
    val file = LocalContext.current.applicationContext.noBackupFilesDir.resolve("swnl_training.db")
    return file.takeIf { it.isFile }?.absolutePath
}
