package com.app.swnl.training

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.app.swnl.data.training.*
import com.app.swnl.domain.model.*
import java.nio.file.Files
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.flow.first
import kotlin.test.*

class FootballRatingsMigrationTest {
    @Test fun versionNinePreservesExistingDataAndFootballRatingsPersist() = runTest {
        HostSQLite.prepare()
        val directory = Files.createTempDirectory("swnl-football").toFile()
        val path = directory.resolve("training.db").absolutePath
        val owner = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"
        val other = "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb"
        var database: TrainingDatabase? = null
        try {
            BundledSQLiteDriver().open(path).use { connection ->
                // Recreate the released v9 schema, before football ratings existed.
                val schema = kotlinx.serialization.json.Json.parseToJsonElement(
                    generateSequence(java.io.File(requireNotNull(System.getProperty("user.dir")))) { it.parentFile }
                        .map { java.io.File(it, "shared/schemas@android/com.app.swnl.data.training.TrainingDatabase/9.json") }
                        .first { it.isFile }.readText()
                )
                val db = (schema as kotlinx.serialization.json.JsonObject).getValue("database") as kotlinx.serialization.json.JsonObject
                val entities = db.getValue("entities") as kotlinx.serialization.json.JsonArray
                entities.forEach { raw ->
                    val entity = raw as kotlinx.serialization.json.JsonObject
                    fun text(key: String) = (entity.getValue(key) as kotlinx.serialization.json.JsonPrimitive).content
                    val table = text("tableName")
                    connection.execSQL(text("createSql").replace("\${TABLE_NAME}", table))
                    (entity["indices"] as? kotlinx.serialization.json.JsonArray)?.forEach { index ->
                        val sql = ((index as kotlinx.serialization.json.JsonObject).getValue("createSql") as kotlinx.serialization.json.JsonPrimitive).content
                        connection.execSQL(sql.replace("\${TABLE_NAME}", table))
                    }
                }
                connection.execSQL("INSERT INTO training_sessions VALUES ('$owner', '$owner', 'GYM', 'Anterior', 1000, 60, '', NULL, 'COMPLETED', NULL, NULL, NULL, NULL)")
                connection.execSQL("PRAGMA user_version = 9")
            }
            database = openTrainingDatabase(path)
            val repository = RoomTrainingRepository(database.sessions(), owner)
            assertNull(assertNotNull(repository.find(owner)).execution)
            assertNull(repository.find(owner)?.physicalRating)
            assertNull(repository.find(owner)?.technicalRating)
            val session = TrainingSession(other, SportType.FOOTBALL, "Partido", 1000, 5400,
                perceivedPerformance = 4, effort = 8, physicalRating = 2, technicalRating = 5)
            repository.save(session)
            database.close()
            database = openTrainingDatabase(path)
            val reopened = RoomTrainingRepository(database.sessions(), owner)
            assertEquals(session, reopened.find(other))
            val anotherAccount = RoomTrainingRepository(database.sessions(), other)
            assertNull(anotherAccount.find(other))
            reopened.save(session.copy(physicalRating = null))
            assertNull(reopened.find(other)?.physicalRating)
            assertEquals(5, reopened.find(other)?.technicalRating)
            anotherAccount.delete(other)
            assertNotNull(reopened.find(other))
            reopened.save(session.copy(physicalRating = null, technicalRating = null))
            assertNull(reopened.find(other)?.technicalRating)
            assertEquals(4, reopened.find(other)?.perceivedPerformance)
            assertEquals(8, reopened.find(other)?.effort)
            assertEquals("Anterior", RoomTrainingRepository(database.sessions(), owner).find(owner)?.title)
        } finally { database?.close(); directory.deleteRecursively() }
    }
}
