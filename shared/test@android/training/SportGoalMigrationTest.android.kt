package com.app.swnl.training

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.app.swnl.data.training.*
import com.app.swnl.domain.model.*
import java.nio.file.Files
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.flow.first
import kotlin.test.*

class SportGoalMigrationTest {
    @Test fun versionSevenPreservesTrainingAndGoalsPersistByAccountAndSport() = runTest {
        HostSQLite.prepare()
        val directory = Files.createTempDirectory("swnl-goals").toFile()
        val path = directory.resolve("training.db").absolutePath
        val owner = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"
        val other = "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb"
        var database: TrainingDatabase? = null
        try {
            BundledSQLiteDriver().open(path).use { connection ->
                // Recreate the released v7 schema, before sport_goals existed.
                val schema = kotlinx.serialization.json.Json.parseToJsonElement(
                    generateSequence(java.io.File(requireNotNull(System.getProperty("user.dir")))) { it.parentFile }
                        .map { java.io.File(it, "shared/schemas@android/com.app.swnl.data.training.TrainingDatabase/7.json") }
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
                connection.execSQL("PRAGMA user_version = 7")
            }
            database = openTrainingDatabase(path)
            val repository = RoomTrainingRepository(database.sessions(), owner)
            assertNull(assertNotNull(repository.find(owner)).execution)
            val goal = SportGoal(other, SportType.RUNNING, GoalMetric.DISTANCE, 20.0,
                kotlinx.datetime.LocalDate(2026, 12, 10), kotlinx.datetime.LocalDate(2026, 12, 16))
            RoomSportGoalRepository(database.goals(), owner).save(goal)
            database.close()
            database = openTrainingDatabase(path)
            val goals = RoomSportGoalRepository(database.goals(), owner)
            assertEquals(listOf(goal), goals.observe(SportType.RUNNING).first())
            assertTrue(goals.observe(SportType.GYM).first().isEmpty())
            assertTrue(RoomSportGoalRepository(database.goals(), other).observe(SportType.RUNNING).first().isEmpty())
            goals.save(goal.copy(target = 25.0))
            assertEquals(25.0, goals.observe(SportType.RUNNING).first().single().target)
            RoomSportGoalRepository(database.goals(), other).delete(other)
            assertEquals(1, goals.observe(SportType.RUNNING).first().size)
            goals.delete(other)
            assertTrue(goals.observe(SportType.RUNNING).first().isEmpty())
            assertEquals("Anterior", RoomTrainingRepository(database.sessions(), owner).find(owner)?.title)
        } finally { database?.close(); directory.deleteRecursively() }
    }
}
