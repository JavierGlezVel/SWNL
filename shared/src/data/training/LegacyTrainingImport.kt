package com.app.swnl.data.training

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.driver.bundled.SQLITE_OPEN_READONLY
import com.app.swnl.domain.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

/** Read-only import. The source file is retained; marker + rows commit atomically per account. */
internal suspend fun importLegacyTraining(dao: TrainingDao, owner: String, path: String?) {
    if (path == null || dao.wasImported(owner) != 0) return
    val rows = withContext(Dispatchers.IO) {
        BundledSQLiteDriver().open(path, SQLITE_OPEN_READONLY).use { connection ->
            val version = connection.prepare("PRAGMA user_version").use { statement ->
                check(statement.step())
                statement.getLong(0).toInt()
            }
            require(version in 1..2) { "Versión de la base de entrenamientos anterior no compatible." }
            val gymColumn = if (version >= 2) "gymExercisesJson" else "NULL"
            connection.prepare("SELECT id, sport, title, durationMinutes, recordedAtEpochMillis, distanceMeters, effort, notes, $gymColumn FROM training_sessions WHERE lower(userId) = ?").use { statement ->
                statement.bindText(1, owner)
                buildList {
                    while (statement.step()) {
                        val session = trainingSessionFromDraft(statement.getLong(0), TrainingDraft(
                            sport = SportType.valueOf(statement.getText(1)), title = statement.getText(2),
                            durationMinutes = statement.getLong(3).toInt(), recordedAtEpochMillis = statement.getLong(4),
                            distanceMeters = if (statement.isNull(5)) null else statement.getLong(5).toInt(),
                            effort = if (statement.isNull(6)) null else statement.getLong(6).toInt(), notes = statement.getText(7),
                            gymExercises = decodeGymExercises(if (statement.isNull(8)) null else statement.getText(8)),
                        ))
                        add(TrainingEntity(owner, session.id, session.sport.name, session.title, session.startedAtEpochMillis,
                            session.durationSeconds, session.notes, null, TrainingStatus.COMPLETED.name,
                            session.distanceMeters, session.effort, encodeGymExercises(session.gymExercises)))
                    }
                }
            }
        }
    }
    dao.importLegacy(rows, owner)
}
