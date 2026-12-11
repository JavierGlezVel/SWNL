package com.app.swnl.training

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.app.swnl.data.training.*
import com.app.swnl.domain.model.*
import java.nio.file.Files
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.*

class NutritionMigrationTest {
    @Test fun versionFiveDataSurvivesAndNutritionPersists() = runTest {
        HostSQLite.prepare()
        val directory = Files.createTempDirectory("swnl-nutrition").toFile()
        val path = directory.resolve("training.db").absolutePath
        val owner = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"
        val id = "cccccccc-cccc-cccc-cccc-cccccccccccc"
        val routine = GymRoutine(id, "Fuerza", listOf(GymExercise("Press", 3, 10, 40.0)))
        val exercisesJson = requireNotNull(encodeGymExercises(routine.exercises))
        var database: TrainingDatabase? = null
        try {
            BundledSQLiteDriver().open(path).use { connection ->
                connection.execSQL("CREATE TABLE IF NOT EXISTS `training_sessions` (`userId` TEXT NOT NULL, `id` TEXT NOT NULL, `sport` TEXT NOT NULL, `title` TEXT NOT NULL, `startedAtEpochMillis` INTEGER NOT NULL, `durationSeconds` INTEGER NOT NULL, `notes` TEXT NOT NULL, `perceivedPerformance` INTEGER, `status` TEXT NOT NULL DEFAULT 'COMPLETED', `distanceMeters` INTEGER, `effort` INTEGER, `gymExercisesJson` TEXT, PRIMARY KEY(`userId`, `id`))")
                connection.execSQL("CREATE INDEX IF NOT EXISTS `index_training_sessions_userId_sport_startedAtEpochMillis` ON `training_sessions` (`userId`, `sport`, `startedAtEpochMillis`)")
                connection.execSQL("CREATE TABLE IF NOT EXISTS legacy_training_imports (userId TEXT NOT NULL, PRIMARY KEY(userId))")
                connection.execSQL("CREATE TABLE IF NOT EXISTS `gym_routines` (`userId` TEXT NOT NULL, `id` TEXT NOT NULL, `name` TEXT NOT NULL, `exercisesJson` TEXT NOT NULL, PRIMARY KEY(`userId`, `id`))")
                connection.execSQL("INSERT INTO legacy_training_imports VALUES ('$owner')")
                connection.execSQL("INSERT INTO training_sessions VALUES ('$owner', '$id', 'RUNNING', 'Carrera anterior', 1000, 1500, 'Conservar', 4, 'COMPLETED', 5000, 8, NULL)")
                connection.execSQL("INSERT INTO gym_routines VALUES ('$owner', '$id', 'Fuerza', '$exercisesJson')")
                connection.execSQL("PRAGMA user_version = 5")
            }
            // Exercise the real 5 -> 6 migration with an existing routine and session.
            database = openTrainingDatabase(path)
            val old = assertNotNull(RoomTrainingRepository(database.sessions(), owner).find(id))
            assertEquals(5000, old.distanceMeters)
            assertEquals(1, database.sessions().wasImported(owner))
            assertEquals(listOf(routine), RoomGymRoutineRepository(database.routines(), owner).observe().first())
            val entry = NutritionEntry(id, "2026-12-03", NutritionKind.BREAKFAST, "Avena", 400, 20.0, 50.0, 12.0)
            val targets = NutritionTargets(2200, 130, 250, 70, 2000)
            val repository = RoomNutritionRepository(database.nutrition(), owner)
            repository.save(entry)
            repository.saveTargets(targets)
            database.close()
            database = openTrainingDatabase(path)
            val reopened = RoomNutritionRepository(database.nutrition(), owner).observe().first()
            assertEquals(listOf(entry), reopened.entries)
            assertEquals(targets, reopened.targets)
            assertEquals(old, RoomTrainingRepository(database.sessions(), owner).find(id))
            assertEquals(listOf(routine), RoomGymRoutineRepository(database.routines(), owner).observe().first())
            assertEquals(1, database.sessions().wasImported(owner))
        } finally { database?.close(); directory.deleteRecursively() }
    }
}
