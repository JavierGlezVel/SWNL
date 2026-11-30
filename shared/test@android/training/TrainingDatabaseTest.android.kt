package com.app.swnl.training

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import androidx.room3.Room
import com.app.swnl.data.training.*
import com.app.swnl.domain.model.TrainingStatus
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.TrainingSession
import java.nio.file.Files
import kotlinx.coroutines.test.runTest
import kotlin.test.*

internal actual fun testTrainingDatabase(): TrainingDatabase {
    HostSQLite.prepare()
    return buildTrainingDatabase(
        Room.inMemoryDatabaseBuilder<TrainingDatabase>(factory = { TrainingDatabaseConstructor.initialize() })
    )
}

class TrainingPersistenceTest {
    @Test fun sessionsSurviveClosingAndReopeningTheDatabase() = runTest {
        HostSQLite.prepare()
        val directory = Files.createTempDirectory("swnl-training").toFile()
        val path = directory.resolve("training.db").absolutePath
        val owner = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"
        val session = TrainingSession("cccccccc-cccc-cccc-cccc-cccccccccccc", SportType.FOOTBALL, "Técnica", 1_700_000_000_000, 2700)
        var database: TrainingDatabase? = null
        try {
            database = openTrainingDatabase(path)
            RoomTrainingRepository(database.sessions(), owner).save(session)
            database.close()
            database = openTrainingDatabase(path)
            assertEquals(session, RoomTrainingRepository(database.sessions(), owner).find(session.id))
        } finally {
            database?.close()
            directory.deleteRecursively()
        }
    }
}

class TrainingMigrationTest {
    @Test fun versionOneSessionsSurviveMigrationAndCanBeRated() = runTest {
        HostSQLite.prepare()
        val directory = Files.createTempDirectory("swnl-migration").toFile()
        val path = directory.resolve("training.db").absolutePath
        val owner = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"
        val id = "cccccccc-cccc-cccc-cccc-cccccccccccc"
        var database: TrainingDatabase? = null
        try {
            BundledSQLiteDriver().open(path).use { connection ->
                connection.execSQL("CREATE TABLE IF NOT EXISTS `training_sessions` (`userId` TEXT NOT NULL, `id` TEXT NOT NULL, `sport` TEXT NOT NULL, `title` TEXT NOT NULL, `startedAtEpochMillis` INTEGER NOT NULL, `durationSeconds` INTEGER NOT NULL, `notes` TEXT NOT NULL, PRIMARY KEY(`userId`, `id`))")
                connection.execSQL("CREATE INDEX IF NOT EXISTS `index_training_sessions_userId_sport_startedAtEpochMillis` ON `training_sessions` (`userId`, `sport`, `startedAtEpochMillis`)")
                connection.execSQL("INSERT INTO training_sessions VALUES ('$owner', '$id', 'FOOTBALL', 'Sesión antigua', 1000, 3600, 'Notas conservadas')")
                connection.execSQL("PRAGMA user_version = 1")
            }
            database = openTrainingDatabase(path)
            val repository = RoomTrainingRepository(database.sessions(), owner)
            val old = assertNotNull(repository.find(id))
            assertEquals("Notas conservadas", old.notes)
            assertEquals(3600L, old.durationSeconds)
            assertNull(old.perceivedPerformance)
            assertEquals(TrainingStatus.COMPLETED, old.status)
            repository.save(old.copy(perceivedPerformance = 4))
            database.close()
            database = openTrainingDatabase(path)
            val reopened = RoomTrainingRepository(database.sessions(), owner)
            assertEquals(old.copy(perceivedPerformance = 4), reopened.find(id))
            reopened.save(old)
            assertNull(reopened.find(id)?.perceivedPerformance)
        } finally { database?.close(); directory.deleteRecursively() }
    }
}

class TrainingStatusMigrationTest {
    @Test fun versionTwoRatingIsPreservedAndNewStatusesSurviveReopening() = runTest {
        HostSQLite.prepare()
        val directory = Files.createTempDirectory("swnl-status-migration").toFile()
        val path = directory.resolve("training.db").absolutePath
        val owner = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"
        val id = "cccccccc-cccc-cccc-cccc-cccccccccccc"
        var database: TrainingDatabase? = null
        try {
            BundledSQLiteDriver().open(path).use { connection ->
                connection.execSQL("CREATE TABLE IF NOT EXISTS `training_sessions` (`userId` TEXT NOT NULL, `id` TEXT NOT NULL, `sport` TEXT NOT NULL, `title` TEXT NOT NULL, `startedAtEpochMillis` INTEGER NOT NULL, `durationSeconds` INTEGER NOT NULL, `notes` TEXT NOT NULL, `perceivedPerformance` INTEGER, PRIMARY KEY(`userId`, `id`))")
                connection.execSQL("CREATE INDEX IF NOT EXISTS `index_training_sessions_userId_sport_startedAtEpochMillis` ON `training_sessions` (`userId`, `sport`, `startedAtEpochMillis`)")
                connection.execSQL("INSERT INTO training_sessions VALUES ('$owner', '$id', 'FOOTBALL', 'Sesión valorada', 1000, 3600, 'Notas', 4)")
                connection.execSQL("PRAGMA user_version = 2")
            }
            database = openTrainingDatabase(path)
            val repository = RoomTrainingRepository(database.sessions(), owner)
            val old = assertNotNull(repository.find(id))
            assertEquals(TrainingStatus.COMPLETED, old.status)
            assertEquals(4, old.perceivedPerformance)
            val planned = old.copy(id = "dddddddd-dddd-dddd-dddd-dddddddddddd", status = TrainingStatus.SCHEDULED, perceivedPerformance = null)
            repository.save(planned)
            database.close()
            database = openTrainingDatabase(path)
            val reopened = RoomTrainingRepository(database.sessions(), owner)
            assertEquals(old, reopened.find(id))
            assertEquals(planned, reopened.find(planned.id))
            reopened.save(planned.copy(status = TrainingStatus.ACTIVE))
            assertEquals(TrainingStatus.ACTIVE, reopened.find(planned.id)?.status)
        } finally { database?.close(); directory.deleteRecursively() }
    }
}
