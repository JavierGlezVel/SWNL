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
)
