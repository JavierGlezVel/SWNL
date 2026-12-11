package com.app.swnl.data.training

import androidx.room3.Entity
import androidx.room3.Index

@Entity(
    tableName = "training_sessions",
    primaryKeys = ["userId", "id"],
    indices = [Index(value = ["userId", "sport", "startedAtEpochMillis"])],
)
internal data class TrainingEntity(
    val userId: String,
    val id: String,
    val sport: String,
    val title: String,
    val startedAtEpochMillis: Long,
    val durationSeconds: Long,
    val notes: String,
    val perceivedPerformance: Int?,
    @androidx.room3.ColumnInfo(defaultValue = "'COMPLETED'")
    val status: String,
    val distanceMeters: Int?,
    val effort: Int?,
    val gymExercisesJson: String?,
    val executionJson: String? = null,
    val physicalRating: Int? = null,
    val technicalRating: Int? = null,
)

@androidx.room3.Entity(tableName = "legacy_training_imports", primaryKeys = ["userId"])
internal data class LegacyTrainingImport(val userId: String)
