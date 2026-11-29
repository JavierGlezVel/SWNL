package com.app.swnl.data.training

import androidx.room3.ConstructedBy
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.room3.migration.Migration
import androidx.sqlite.async.executeSQL
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

@Entity(tableName = "training_sessions", indices = [Index(value = ["userId", "sport"])])
data class TrainingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val sport: String,
    val title: String,
    val durationMinutes: Int,
    val recordedAtEpochMillis: Long,
    val distanceMeters: Int?,
    val effort: Int?,
    val notes: String,
    val gymExercisesJson: String? = null
)

@Dao
interface TrainingDao {
    @Insert
    suspend fun insert(training: TrainingEntity): Long

    @Query("""
        SELECT * FROM training_sessions
        WHERE userId = :userId AND sport = :sport
        ORDER BY recordedAtEpochMillis DESC, id DESC
    """)
    suspend fun getSessions(userId: String, sport: String): List<TrainingEntity>
}

@Database(entities = [TrainingEntity::class], version = 2, exportSchema = true)
@ConstructedBy(TrainingDatabaseConstructor::class)
abstract class TrainingDatabase : RoomDatabase() {
    abstract fun trainingDao(): TrainingDao
}

@Suppress("KotlinNoActualForExpect")
expect object TrainingDatabaseConstructor : RoomDatabaseConstructor<TrainingDatabase> {
    override fun initialize(): TrainingDatabase
}

// The original sessions are preserved; old sessions have no exercise detail.
internal val trainingMigration1To2 = Migration(1, 2) { connection ->
    connection.executeSQL("ALTER TABLE training_sessions ADD COLUMN gymExercisesJson TEXT")
}

internal fun createTrainingDatabase(builder: RoomDatabase.Builder<TrainingDatabase>): TrainingDatabase {
    return builder.setDriver(BundledSQLiteDriver())
        .addMigrations(trainingMigration1To2)
        .build()
}
