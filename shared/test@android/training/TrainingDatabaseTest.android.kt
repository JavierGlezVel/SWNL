package com.app.swnl.training

import androidx.room3.Room
import com.app.swnl.data.training.*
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
