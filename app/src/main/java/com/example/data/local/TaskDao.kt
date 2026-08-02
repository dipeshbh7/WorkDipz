package com.example.data.local

import androidx.room.*
import com.example.data.model.Task
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY date ASC, timeStart ASC")
    fun getAllTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks ORDER BY date ASC, timeStart ASC")
    suspend fun getAllTasksSync(): List<Task>

    @Query("SELECT * FROM tasks WHERE date = :date ORDER BY timeStart ASC")
    fun getTasksByDate(date: String): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE isPinned = 1")
    fun getPinnedTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE (date = '' OR date IS NULL) AND isPinned = 0 ORDER BY id DESC")
    fun getInboxTasks(): Flow<List<Task>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task): Long

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM tasks WHERE title = :title AND date = :date AND isRecurring = 0)")
    suspend fun hasGeneratedInstance(title: String, date: String): Boolean

    @Query("SELECT * FROM tasks WHERE isRecurring = 1")
    suspend fun getRecurringBlueprintsSync(): List<Task>

    @Query("DELETE FROM tasks WHERE title = :title AND isRecurring = 1")
    suspend fun deleteMasterBlueprintOnly(title: String)
}
