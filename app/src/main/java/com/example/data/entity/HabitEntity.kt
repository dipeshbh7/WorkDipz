package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String = "",
    val iconName: String = "water", // e.g. "water", "meditate", "stretch", "walk", "book", "dumbbell", "work"
    val category: String = "Health", // Health, Fitness, Study, Work, Mindfulness, Personal
    val colorHex: String = "#E85A1B",
    val targetValue: Int = 1,
    val targetUnit: String = "times", // min, glasses, steps, times, pages
    val startDate: String = "", // ISO string yyyy-MM-dd
    val endDate: String = "",
    val repeatDays: String = "1,2,3,4,5,6,7", // 1=Mon, 2=Tue, ..., 7=Sun
    val durationMinutes: Int = 0, // e.g., 5, 10, 15
    val reminderEnabled: Boolean = false,
    val reminderTime: String = "08:00", // HH:mm format
    val isPaused: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
