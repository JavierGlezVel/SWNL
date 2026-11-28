package com.app.swnl.preferences

import androidx.datastore.core.CorruptionException
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.app.swnl.data.preferences.DataStoreUnitsRepository
import com.app.swnl.domain.model.UnitSystem
import java.nio.file.Files
import kotlinx.coroutines.*
import kotlinx.coroutines.test.runTest
import kotlin.test.*
import okio.Path.Companion.toPath

class DataStoreUnitsTest {
    private val firstId = "11111111-1111-1111-1111-111111111111"
    private val secondId = "22222222-2222-2222-2222-222222222222"

    @Test fun corruptedFileIsReportedWithoutResettingPreferences() = runTest {
        val directory = Files.createTempDirectory("swnl-corrupt-units").toFile()
        val file = directory.resolve("test.preferences_pb")
        val original = byteArrayOf(15)
        file.writeBytes(original)
        val job = SupervisorJob()
        try {
            val repository = DataStoreUnitsRepository(PreferenceDataStoreFactory.createWithPath(
                scope = CoroutineScope(Dispatchers.IO + job),
                produceFile = { file.absolutePath.toPath() },
            ))
            assertFailsWith<CorruptionException> { repository.load(firstId) }
            assertContentEquals(original, file.readBytes())
        } finally {
            job.cancelAndJoin()
            directory.deleteRecursively()
        }
    }

    @Test fun persistedPreferencesSurviveReopeningAndRemainSeparate() = runTest {
        val directory = Files.createTempDirectory("swnl-units").toFile()
        val path = directory.resolve("test.preferences_pb").absolutePath.toPath()
        var job = SupervisorJob()
        fun repository() = DataStoreUnitsRepository(PreferenceDataStoreFactory.createWithPath(
            scope = CoroutineScope(Dispatchers.IO + job), produceFile = { path }
        ))
        try {
            val first = repository()
            assertEquals(UnitSystem.METRIC, first.load(firstId))
            first.save(firstId, UnitSystem.IMPERIAL)
            assertEquals(UnitSystem.METRIC, first.load(secondId))
            job.cancelAndJoin()
            job = SupervisorJob()
            val reopened = repository()
            assertEquals(UnitSystem.IMPERIAL, reopened.load(firstId))
            assertEquals(UnitSystem.METRIC, reopened.load(secondId))
            assertFailsWith<IllegalArgumentException> { reopened.save("", UnitSystem.METRIC) }
            assertEquals(UnitSystem.IMPERIAL, reopened.load(firstId))
        } finally {
            job.cancelAndJoin()
            directory.deleteRecursively()
        }
    }
}
