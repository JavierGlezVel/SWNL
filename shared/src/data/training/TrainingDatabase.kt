package com.app.swnl.data.training

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.room3.ConstructedBy
import androidx.room3.migration.Migration
import androidx.sqlite.execSQL
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.app.swnl.domain.repository.TrainingRepository
import kotlinx.coroutines.Dispatchers

@Database(entities = [TrainingEntity::class], version = 3, exportSchema = true)
@ConstructedBy(TrainingDatabaseConstructor::class)
internal abstract class TrainingDatabase : RoomDatabase() {
    abstract fun sessions(): TrainingDao
}

@Suppress("KotlinNoActualForExpect")
internal expect object TrainingDatabaseConstructor : RoomDatabaseConstructor<TrainingDatabase> {
    override fun initialize(): TrainingDatabase
}

internal fun buildTrainingDatabase(builder: RoomDatabase.Builder<TrainingDatabase>): TrainingDatabase = builder
    .addMigrations(trainingMigration1To2, trainingMigration2To3)
    .setDriver(BundledSQLiteDriver())
    .setQueryCoroutineContext(Dispatchers.IO)
    .build()

internal const val trainingDatabaseFile = "training.db"
internal expect fun openTrainingDatabase(path: String): TrainingDatabase

@Composable
internal expect fun rememberTrainingDatabase(): TrainingDatabase

@Composable
fun rememberTrainingRepository(userId: String): TrainingRepository {
    val database = rememberTrainingDatabase()
    return remember(database, userId) { RoomTrainingRepository(database.sessions(), userId) }
}

internal val trainingMigration1To2 = Migration(1, 2) { connection ->
    connection.execSQL("ALTER TABLE training_sessions ADD COLUMN perceivedPerformance INTEGER")
}

internal val trainingMigration2To3 = Migration(2, 3) { connection ->
    connection.execSQL("ALTER TABLE training_sessions ADD COLUMN status TEXT NOT NULL DEFAULT 'COMPLETED'")
}
