package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val timeStart: String, // format "HH:mm"
    val timeEnd: String,   // format "HH:mm"
    val color: String,     // "coral", "blue", "green"
    val icon: String,      // icon name/key, e.g., "ac_unit", "call", "cake"
    val repeatRule: String, // "None", "Daily", "Weekly"
    val subtasks: List<Subtask>,
    val completed: Boolean = false,
    val isPinned: Boolean = false,
    val date: String,       // YYYY-MM-DD
    val isRecurring: Boolean = false,
    val completionTimestamp: Long? = null
)
