@file:OptIn(
    kotlinx.cinterop.ExperimentalForeignApi::class
)

package com.app.swnl.data.training

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.room3.Room
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

private val trainingDatabase: TrainingDatabase by lazy {

    val directory = requireNotNull(
        NSFileManager.defaultManager.URLForDirectory(
            directory = NSApplicationSupportDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = true,
            error = null
        )
    )

    val path = requireNotNull(directory.path) +
            "/swnl_training.db"

    createTrainingDatabase(
        Room.databaseBuilder<TrainingDatabase>(
            name = path,
            factory =
                TrainingDatabaseConstructor::initialize
        )
    )
}

@Composable
actual fun rememberTrainingRepository(
    userId: String
): TrainingRepository {

    return remember(userId) {

        RoomTrainingRepository(
            dao = trainingDatabase.trainingDao(),
            userId = userId
        )
    }
}