package com.app.swnl.training

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.app.swnl.data.training.*
import com.app.swnl.domain.model.*
import java.nio.file.Files
import kotlinx.coroutines.test.runTest
import kotlin.test.*

class RoutineExecutionMigrationTest {
    @Test fun versionSixMigratesAndExecutionSurvivesReopeningWithoutMixingAccounts() = runTest {
        HostSQLite.prepare()
        val directory = Files.createTempDirectory("swnl-execution").toFile()
        val path = directory.resolve("training.db").absolutePath
        val owner = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"
        val other = "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb"
        var database: TrainingDatabase? = null
        try {
            BundledSQLiteDriver().open(path).use { connection ->
                // Recreate the released v6 schema, before executionJson existed.
                val schema = kotlinx.serialization.json.Json.parseToJsonElement(
                    generateSequence(java.io.File(requireNotNull(System.getProperty("user.dir")))) { it.parentFile }
                        .map { java.io.File(it, "shared/schemas@android/com.app.swnl.data.training.TrainingDatabase/6.json") }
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
                connection.execSQL("INSERT INTO training_sessions VALUES ('$owner', '$owner', 'GYM', 'Anterior', 1000, 60, '', NULL, 'COMPLETED', NULL, NULL, NULL)")
                connection.execSQL("PRAGMA user_version = 6")
            }
            database = openTrainingDatabase(path)
            val repository = RoomTrainingRepository(database.sessions(), owner)
            assertNull(assertNotNull(repository.find(owner)).execution)
            val execution = RoutineExecution("Fuerza", listOf(ExecutionExercise("Press", listOf(ExecutionSet(8, 25.0, true), ExecutionSet(10, 20.0)))))
            val active = TrainingSession(other, SportType.GYM, "Fuerza", 1000, 1, status = TrainingStatus.ACTIVE, execution = execution)
            repository.save(active)
            database.close()
            database = openTrainingDatabase(path)
            assertEquals(active, RoomTrainingRepository(database.sessions(), owner).find(other))
            assertNull(RoomTrainingRepository(database.sessions(), other).find(other))
            assertEquals("Anterior", RoomTrainingRepository(database.sessions(), owner).find(owner)?.title)
        } finally { database?.close(); directory.deleteRecursively() }
    }
}
