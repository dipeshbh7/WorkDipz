package com.example.data.local

import androidx.room.*
import com.example.data.model.SleepLog
import kotlinx.coroutines.flow.Flow

@Dao
interface SleepDao {
    @Query("SELECT * FROM sleep_logs ORDER BY sleepDate DESC")
    fun getAllSleepLogs(): Flow<List<SleepLog>>

    @Query("SELECT * FROM sleep_logs ORDER BY sleepDate DESC LIMIT 30")
    fun getRecentSleepLogs(): Flow<List<SleepLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSleepLog(sleepLog: SleepLog): Long

    @Delete
    suspend fun deleteSleepLog(sleepLog: SleepLog)

    @Query("SELECT * FROM sleep_logs WHERE sleepDate = :date LIMIT 1")
    suspend fun getSleepLogByDate(date: String): SleepLog?
}
