package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.Subtask

class Converters {
    @TypeConverter
    fun fromSubtaskList(subtasks: List<Subtask>?): String {
        if (subtasks.isNullOrEmpty()) return ""
        return subtasks.joinToString(";;") { subtask ->
            val safeTitle = subtask.title.replace("|", " ").replace(";", " ")
            "$safeTitle|${subtask.completed}"
        }
    }

    @TypeConverter
    fun toSubtaskList(data: String?): List<Subtask> {
        if (data.isNullOrBlank()) return emptyList()
        return data.split(";;").mapNotNull { item ->
            val parts = item.split("|")
            if (parts.size >= 2) {
                val title = parts[0]
                val completed = parts[1].toBoolean()
                Subtask(title, completed)
            } else {
                null
            }
        }
    }
}
