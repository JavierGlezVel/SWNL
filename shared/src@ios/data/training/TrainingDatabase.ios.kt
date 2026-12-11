@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.app.swnl.data.training

import androidx.compose.runtime.Composable
import androidx.room3.Room
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

internal actual fun openTrainingDatabase(path: String): TrainingDatabase = buildTrainingDatabase(
    Room.databaseBuilder<TrainingDatabase>(name = path, factory = { TrainingDatabaseConstructor.initialize() })
)

private val trainingDatabase: TrainingDatabase by lazy {
    val directory = NSFileManager.defaultManager.URLForDirectory(
        directory = NSApplicationSupportDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )
    openTrainingDatabase("${requireNotNull(directory?.path)}/$trainingDatabaseFile")
}

@Composable
internal actual fun rememberTrainingDatabase(): TrainingDatabase = trainingDatabase

@Composable
internal actual fun rememberLegacyTrainingPath(): String? {
    val directory = NSFileManager.defaultManager.URLForDirectory(
        directory = NSApplicationSupportDirectory, inDomain = NSUserDomainMask,
        appropriateForURL = null, create = false, error = null,
    )?.path ?: return null
    val path = "$directory/swnl_training.db"
    return path.takeIf { NSFileManager.defaultManager.fileExistsAtPath(it) }
}
