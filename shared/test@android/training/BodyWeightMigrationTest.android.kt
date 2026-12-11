package com.app.swnl.training

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.app.swnl.data.training.*
import com.app.swnl.domain.model.*
import java.nio.file.Files
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.flow.first
import kotlin.test.*

class BodyWeightMigrationTest {
    @Test fun versionEightPreservesTrainingAndWeightPersistsByAccount() = runTest {
        HostSQLite.prepare()
        val directory = Files.createTempDirectory("swnl-weight").toFile()
        val path = directory.resolve("training.db").absolutePath
        val owner = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"
        val other = "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb"
        var database: TrainingDatabase? = null
        try {
            BundledSQLiteDriver().open(path).use { connection ->
                // Recreate the released v8 schema, before body_weights existed.
                val schema = kotlinx.serialization.json.Json.parseToJsonElement(
                    generateSequence(java.io.File(requireNotNull(System.getProperty("user.dir")))) { it.parentFile }
                        .map { java.io.File(it, "shared/schemas@android/com.app.swnl.data.training.TrainingDatabase/8.json") }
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
                connection.execSQL("PRAGMA user_version = 8")
            }
            database = openTrainingDatabase(path)
            val repository = RoomTrainingRepository(database.sessions(), owner)
            assertNull(assertNotNull(repository.find(owner)).execution)
            val entry = BodyWeight(kotlinx.datetime.LocalDate(2026, 1, 1), 72.5)
            RoomBodyWeightRepository(database.bodyWeights(), owner).save(entry)
            database.close()
            database = openTrainingDatabase(path)
            val weights = RoomBodyWeightRepository(database.bodyWeights(), owner)
            val otherWeights = RoomBodyWeightRepository(database.bodyWeights(), other)
            assertEquals(listOf(entry), weights.observe().first())
            assertTrue(otherWeights.observe().first().isEmpty())
            weights.save(entry.copy(kilograms = 73.0))
            assertEquals(73.0, weights.observe().first().single().kilograms)
            otherWeights.save(entry.copy(kilograms = 80.0))
            otherWeights.delete(entry.day)
            assertEquals(73.0, weights.observe().first().single().kilograms)
            assertTrue(otherWeights.observe().first().isEmpty())
            weights.delete(entry.day)
            assertTrue(weights.observe().first().isEmpty())
            assertEquals("Anterior", RoomTrainingRepository(database.sessions(), owner).find(owner)?.title)
        } finally { database?.close(); directory.deleteRecursively() }
    }
}
