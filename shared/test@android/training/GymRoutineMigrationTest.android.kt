package com.app.swnl.training

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.app.swnl.data.training.*
import com.app.swnl.domain.model.*
import java.nio.file.Files
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.*

class GymRoutineMigrationTest {
    @Test fun versionFourDataAndImportMarkersSurviveAndRoutinesPersist() = runTest {
        HostSQLite.prepare()
        val directory = Files.createTempDirectory("swnl-routines").toFile()
        val path = directory.resolve("training.db").absolutePath
        val owner = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"
        val id = "cccccccc-cccc-cccc-cccc-cccccccccccc"
        var database: TrainingDatabase? = null
        try {
            BundledSQLiteDriver().open(path).use { connection ->
                connection.execSQL("CREATE TABLE IF NOT EXISTS `training_sessions` (`userId` TEXT NOT NULL, `id` TEXT NOT NULL, `sport` TEXT NOT NULL, `title` TEXT NOT NULL, `startedAtEpochMillis` INTEGER NOT NULL, `durationSeconds` INTEGER NOT NULL, `notes` TEXT NOT NULL, `perceivedPerformance` INTEGER, `status` TEXT NOT NULL DEFAULT 'COMPLETED', `distanceMeters` INTEGER, `effort` INTEGER, `gymExercisesJson` TEXT, PRIMARY KEY(`userId`, `id`))")
                connection.execSQL("CREATE INDEX IF NOT EXISTS `index_training_sessions_userId_sport_startedAtEpochMillis` ON `training_sessions` (`userId`, `sport`, `startedAtEpochMillis`)")
                connection.execSQL("CREATE TABLE IF NOT EXISTS legacy_training_imports (userId TEXT NOT NULL, PRIMARY KEY(userId))")
                connection.execSQL("INSERT INTO legacy_training_imports VALUES ('$owner')")
                connection.execSQL("INSERT INTO training_sessions VALUES ('$owner', '$id', 'RUNNING', 'Carrera anterior', 1000, 1500, 'Conservar', 4, 'COMPLETED', 5000, 8, NULL)")
                connection.execSQL("PRAGMA user_version = 4")
            }
            database = openTrainingDatabase(path)
            val repo = RoomTrainingRepository(database.sessions(), owner)
            val old = assertNotNull(repo.find(id))
            assertEquals(5000, old.distanceMeters)
            assertEquals(8, old.effort)
            assertEquals(4, old.perceivedPerformance)
            assertEquals(1, database.sessions().wasImported(owner))
            val routine = GymRoutine(id, "Fuerza", listOf(GymExercise("Press", 3, 10, 40.0)))
            val routines = RoomGymRoutineRepository(database.routines(), owner)
            assertTrue(routines.observe().first().isEmpty())
            routines.save(routine)
            database.close()
            database = openTrainingDatabase(path)
            assertEquals(old, RoomTrainingRepository(database.sessions(), owner).find(id))
            assertEquals(1, database.sessions().wasImported(owner))
            assertEquals(listOf(routine), RoomGymRoutineRepository(database.routines(), owner).observe().first())
        } finally { database?.close(); directory.deleteRecursively() }
    }
}
