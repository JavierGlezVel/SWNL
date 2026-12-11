package com.app.swnl.training

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.app.swnl.data.training.*
import com.app.swnl.domain.model.*
import java.nio.file.Files
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.*

class LegacyTrainingImportTest {
    @Test fun bothDatabasesAndAccountsArePreservedWithoutReimportingDeletedRows() = runTest {
        HostSQLite.prepare()
        val directory = Files.createTempDirectory("swnl-legacy-import").toFile()
        val source = directory.resolve("swnl_training.db")
        val target = directory.resolve("training.db")
        val a = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"
        val b = "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb"
        var db: TrainingDatabase? = null
        try {
            BundledSQLiteDriver().open(source.absolutePath).use { connection ->
                connection.execSQL(CREATE_LEGACY)
                connection.execSQL("PRAGMA user_version = 2")
                connection.prepare("INSERT INTO training_sessions (id, userId, sport, title, durationMinutes, recordedAtEpochMillis, distanceMeters, effort, notes, gymExercisesJson) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)").use { statement ->
                    statement.bindLong(1, 1); statement.bindText(2, a.uppercase()); statement.bindText(3, "GYM")
                    statement.bindText(4, "Fuerza importada"); statement.bindLong(5, 60); statement.bindLong(6, 1000)
                    statement.bindNull(7); statement.bindLong(8, 8); statement.bindText(9, "Conservar")
                    statement.bindText(10, requireNotNull(encodeGymExercises(listOf(GymExercise("Press", 3, 10, 40.0)))))
                    statement.step()
                }
                connection.execSQL("INSERT INTO training_sessions (id,userId,sport,title,durationMinutes,recordedAtEpochMillis,distanceMeters,effort,notes,gymExercisesJson) VALUES (2,'$b','RUNNING','Carrera',25,2000,5000,6,'Otra cuenta',NULL)")
            }
            val originalBytes = source.readBytes()
            db = openTrainingDatabase(target.absolutePath)
            val own = TrainingSession("cccccccc-cccc-cccc-cccc-cccccccccccc", SportType.GYM, "Propia", 3000, 1800, perceivedPerformance = 4)
            RoomTrainingRepository(db.sessions(), a).save(own)
            val first = RoomTrainingRepository(db.sessions(), a, source.absolutePath)
            val second = RoomTrainingRepository(db.sessions(), b, source.absolutePath)
            assertEquals(2, first.observe(SportType.GYM).first().size)
            val imported = assertNotNull(first.find(legacyTrainingId(1)))
            assertEquals(8, imported.effort)
            assertNull(imported.perceivedPerformance)
            assertEquals(1200.0, imported.volumeKg)
            assertEquals("Conservar", imported.notes)
            assertEquals(own, first.find(own.id))
            assertNull(second.find(legacyTrainingId(1)))
            assertEquals(5000, second.observe(SportType.RUNNING).first().single().distanceMeters)
            first.delete(imported.id)
            db.close()
            db = openTrainingDatabase(target.absolutePath)
            assertEquals(listOf(own), RoomTrainingRepository(db.sessions(), a, source.absolutePath).observe(SportType.GYM).first())
            assertContentEquals(originalBytes, source.readBytes())
        } finally { db?.close(); directory.deleteRecursively() }
    }

    @Test fun failedImportDoesNotHideErrorOrMarkAccountAsImported() = runTest {
        HostSQLite.prepare()
        val directory = Files.createTempDirectory("swnl-bad-import").toFile()
        val source = directory.resolve("swnl_training.db")
        val owner = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"
        val db = testTrainingDatabase()
        try {
            BundledSQLiteDriver().open(source.absolutePath).use {
                it.execSQL(CREATE_LEGACY)
                it.execSQL("PRAGMA user_version = 2")
                it.execSQL("INSERT INTO training_sessions (id,userId,sport,title,durationMinutes,recordedAtEpochMillis,distanceMeters,effort,notes,gymExercisesJson) VALUES (1,'$owner','GYM','Fuerza',60,1000,NULL,8,'', 'invalid json')")
            }
            val repo = RoomTrainingRepository(db.sessions(), owner, source.absolutePath)
            assertFails { repo.observe(SportType.GYM).first() }
            assertEquals(0, db.sessions().wasImported(owner))
            BundledSQLiteDriver().open(source.absolutePath).use { it.execSQL("UPDATE training_sessions SET gymExercisesJson = NULL") }
            assertEquals(1, repo.observe(SportType.GYM).first().size)
        } finally { db.close(); directory.deleteRecursively() }
    }
}

private const val CREATE_LEGACY = "CREATE TABLE IF NOT EXISTS `training_sessions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `userId` TEXT NOT NULL, `sport` TEXT NOT NULL, `title` TEXT NOT NULL, `durationMinutes` INTEGER NOT NULL, `recordedAtEpochMillis` INTEGER NOT NULL, `distanceMeters` INTEGER, `effort` INTEGER, `notes` TEXT NOT NULL, `gymExercisesJson` TEXT)"
