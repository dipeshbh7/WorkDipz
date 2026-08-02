package com.example.data.repository

import com.example.data.local.TaskDao
import com.example.data.local.SleepDao
import com.example.data.model.Task
import com.example.data.model.SleepLog
import kotlinx.coroutines.flow.Flow

class TaskRepository(
    private val taskDao: TaskDao,
    private val sleepDao: SleepDao
) {
    val allTasks: Flow<List<Task>> = taskDao.getAllTasks()
    val pinnedTasks: Flow<List<Task>> = taskDao.getPinnedTasks()
    val inboxTasks: Flow<List<Task>> = taskDao.getInboxTasks()

    fun getTasksByDate(date: String): Flow<List<Task>> = taskDao.getTasksByDate(date)

    suspend fun insertTask(task: Task): Long = taskDao.insertTask(task)

    suspend fun updateTask(task: Task) = taskDao.updateTask(task)

    suspend fun deleteTask(task: Task) = taskDao.deleteTask(task)

    suspend fun deleteTaskById(id: Int) = taskDao.deleteTaskById(id)

    suspend fun getAllTasksSync(): List<Task> = taskDao.getAllTasksSync()

    suspend fun hasGeneratedInstance(title: String, date: String): Boolean = taskDao.hasGeneratedInstance(title, date)

    suspend fun getRecurringBlueprintsSync(): List<Task> = taskDao.getRecurringBlueprintsSync()

    suspend fun deleteMasterBlueprintOnly(title: String) = taskDao.deleteMasterBlueprintOnly(title)

    // Sleep log operations
    val allSleepLogs: Flow<List<SleepLog>> = sleepDao.getAllSleepLogs()
    val recentSleepLogs: Flow<List<SleepLog>> = sleepDao.getRecentSleepLogs()

    suspend fun insertSleepLog(sleepLog: SleepLog): Long = sleepDao.insertSleepLog(sleepLog)
    suspend fun deleteSleepLog(sleepLog: SleepLog) = sleepDao.deleteSleepLog(sleepLog)
    suspend fun getSleepLogByDate(date: String): SleepLog? = sleepDao.getSleepLogByDate(date)
}
