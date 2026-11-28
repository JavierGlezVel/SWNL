package com.app.swnl.training

import androidx.room3.Room
import com.app.swnl.data.training.TrainingDatabase
import com.app.swnl.data.training.TrainingDatabaseConstructor
import com.app.swnl.data.training.buildTrainingDatabase

internal actual fun testTrainingDatabase(): TrainingDatabase = buildTrainingDatabase(
    Room.inMemoryDatabaseBuilder<TrainingDatabase>(factory = { TrainingDatabaseConstructor.initialize() })
)
