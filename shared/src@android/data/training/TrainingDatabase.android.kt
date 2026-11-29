package com.app.swnl.data.training

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.room3.Room

private object TrainingDatabaseHolder {

    private var database: TrainingDatabase? = null

    @Synchronized
    fun get(context: Context): TrainingDatabase {

        database?.let {
            return it
        }

        val appContext = context.applicationContext

        val file = appContext.noBackupFilesDir
            .resolve("swnl_training.db")

        val created = createTrainingDatabase(
            Room.databaseBuilder<TrainingDatabase>(
                context = appContext,
                name = file.absolutePath,
                factory =
                    TrainingDatabaseConstructor::initialize
            )
        )

        database = created

        return created
    }
}

@Composable
actual fun rememberTrainingRepository(
    userId: String
): TrainingRepository {

    val context =
        LocalContext.current.applicationContext

    val database =
        TrainingDatabaseHolder.get(context)

    return remember(database, userId) {

        RoomTrainingRepository(
            dao = database.trainingDao(),
            userId = userId
        )
    }
}