package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sleep_logs")
data class SleepLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sleepDate: String, // YYYY-MM-DD
    val bedTime: Long,    // millisecond timestamp
    val wakeTime: Long,   // millisecond timestamp
    val sleepDurationHours: Double
)
