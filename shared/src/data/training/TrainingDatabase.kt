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
import kotlinx.coroutines.IO

@Database(entities = [TrainingEntity::class, LegacyTrainingImport::class, GymRoutineEntity::class, NutritionEntity::class, NutritionTargetsEntity::class, SportGoalEntity::class, BodyWeightEntity::class], version = 10, exportSchema = true)
@ConstructedBy(TrainingDatabaseConstructor::class)
internal abstract class TrainingDatabase : RoomDatabase() {
    abstract fun sessions(): TrainingDao
    abstract fun routines(): GymRoutineDao
    abstract fun nutrition(): NutritionDao
    abstract fun goals(): SportGoalDao
    abstract fun bodyWeights(): BodyWeightDao
}

@Suppress("KotlinNoActualForExpect")
internal expect object TrainingDatabaseConstructor : RoomDatabaseConstructor<TrainingDatabase> {
    override fun initialize(): TrainingDatabase
}

internal fun buildTrainingDatabase(builder: RoomDatabase.Builder<TrainingDatabase>): TrainingDatabase = builder
    .addMigrations(trainingMigration1To2, trainingMigration2To3, trainingMigration3To4, trainingMigration4To5, trainingMigration5To6, trainingMigration6To7, trainingMigration7To8, trainingMigration8To9, trainingMigration9To10)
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
    val legacyPath = rememberLegacyTrainingPath()
    return remember(database, userId, legacyPath) { RoomTrainingRepository(database.sessions(), userId, legacyPath) }
}

internal val trainingMigration1To2 = Migration(1, 2) { connection ->
    connection.execSQL("ALTER TABLE training_sessions ADD COLUMN perceivedPerformance INTEGER")
}

internal val trainingMigration2To3 = Migration(2, 3) { connection ->
    connection.execSQL("ALTER TABLE training_sessions ADD COLUMN status TEXT NOT NULL DEFAULT 'COMPLETED'")
}

@Composable
internal expect fun rememberLegacyTrainingPath(): String?

internal val trainingMigration3To4 = Migration(3, 4) { connection ->
    connection.execSQL("ALTER TABLE training_sessions ADD COLUMN distanceMeters INTEGER")
    connection.execSQL("ALTER TABLE training_sessions ADD COLUMN effort INTEGER")
    connection.execSQL("ALTER TABLE training_sessions ADD COLUMN gymExercisesJson TEXT")
    connection.execSQL("CREATE TABLE IF NOT EXISTS legacy_training_imports (userId TEXT NOT NULL, PRIMARY KEY(userId))")
}

internal val trainingMigration4To5 = Migration(4, 5) { connection ->
    connection.execSQL("CREATE TABLE IF NOT EXISTS `gym_routines` (`userId` TEXT NOT NULL, `id` TEXT NOT NULL, `name` TEXT NOT NULL, `exercisesJson` TEXT NOT NULL, PRIMARY KEY(`userId`, `id`))")
}

internal val trainingMigration5To6 = Migration(5, 6) { connection ->
    connection.execSQL("CREATE TABLE IF NOT EXISTS `nutrition_entries` (`userId` TEXT NOT NULL, `id` TEXT NOT NULL, `day` TEXT NOT NULL, `kind` TEXT NOT NULL, `name` TEXT NOT NULL, `calories` INTEGER NOT NULL, `protein` REAL NOT NULL, `carbs` REAL NOT NULL, `fat` REAL NOT NULL, `waterMl` INTEGER NOT NULL, PRIMARY KEY(`userId`, `id`))")
    connection.execSQL("CREATE TABLE IF NOT EXISTS `nutrition_targets` (`userId` TEXT NOT NULL, `calories` INTEGER NOT NULL, `protein` INTEGER NOT NULL, `carbs` INTEGER NOT NULL, `fat` INTEGER NOT NULL, `waterMl` INTEGER NOT NULL, PRIMARY KEY(`userId`))")
}

internal val trainingMigration6To7 = Migration(6, 7) { connection ->
    connection.execSQL("ALTER TABLE training_sessions ADD COLUMN executionJson TEXT")
}

internal val trainingMigration7To8 = Migration(7, 8) { connection ->
    connection.execSQL("CREATE TABLE IF NOT EXISTS sport_goals (userId TEXT NOT NULL, id TEXT NOT NULL, sport TEXT NOT NULL, metric TEXT NOT NULL, target REAL NOT NULL, startDay TEXT NOT NULL, endDay TEXT NOT NULL, PRIMARY KEY(userId, id))")
}

internal val trainingMigration8To9 = Migration(8, 9) { connection ->
    connection.execSQL("CREATE TABLE IF NOT EXISTS body_weights (userId TEXT NOT NULL, day TEXT NOT NULL, kilograms REAL NOT NULL, PRIMARY KEY(userId, day))")
}

internal val trainingMigration9To10 = Migration(9, 10) { connection ->
    connection.execSQL("ALTER TABLE training_sessions ADD COLUMN physicalRating INTEGER")
    connection.execSQL("ALTER TABLE training_sessions ADD COLUMN technicalRating INTEGER")
}
