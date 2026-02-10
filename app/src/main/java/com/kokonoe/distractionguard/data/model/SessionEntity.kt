package com.kokonoe.distractionguard.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "package_name")
    val packageName: String,

    @ColumnInfo(name = "app_label")
    val appLabel: String,

    @ColumnInfo(name = "reason")
    val reason: String,

    @ColumnInfo(name = "intended_duration_ms")
    val intendedDurationMs: Long,

    @ColumnInfo(name = "actual_duration_ms")
    val actualDurationMs: Long,

    @ColumnInfo(name = "started_at")
    val startedAt: Long,

    @ColumnInfo(name = "ended_at")
    val endedAt: Long,

    @ColumnInfo(name = "ended_by")
    val endedBy: String
)
