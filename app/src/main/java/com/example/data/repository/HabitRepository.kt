package com.example.data.repository

import com.example.data.dao.HabitDao
import com.example.data.entity.HabitCompletionEntity
import com.example.data.entity.HabitEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class HabitRepository(private val habitDao: HabitDao) {

    val allHabits: Flow<List<HabitEntity>> = habitDao.getAllHabits()
    val activeHabits: Flow<List<HabitEntity>> = habitDao.getActiveHabits()
    val allCompletions: Flow<List<HabitCompletionEntity>> = habitDao.getAllCompletions()

    suspend fun getHabitById(id: Long): HabitEntity? = habitDao.getHabitById(id)

    suspend fun insertHabit(habit: HabitEntity): Long = habitDao.insertHabit(habit)

    suspend fun updateHabit(habit: HabitEntity) = habitDao.updateHabit(habit)

    suspend fun deleteHabit(habitId: Long) {
        habitDao.deleteAllCompletionsForHabit(habitId)
        habitDao.deleteHabitById(habitId)
    }

    fun getCompletionsForDate(dateIso: String): Flow<List<HabitCompletionEntity>> =
        habitDao.getCompletionsForDate(dateIso)

    fun getCompletionsForHabit(habitId: Long): Flow<List<HabitCompletionEntity>> =
        habitDao.getCompletionsForHabit(habitId)

    suspend fun toggleHabitCompletion(habitId: Long, dateIso: String, isCompleted: Boolean) {
        if (isCompleted) {
            val completion = HabitCompletionEntity(
                habitId = habitId,
                date = dateIso,
                completedAt = System.currentTimeMillis()
            )
            habitDao.insertCompletion(completion)
        } else {
            habitDao.deleteCompletion(habitId, dateIso)
        }
    }

    /**
     * Calculate current active streak for a habit dynamically based on completion history & schedule.
     * Handles leap years, custom non-continuous repeat schedules, empty histories, and bounds loop counts.
     */
    fun calculateCurrentStreak(habit: HabitEntity, completions: List<HabitCompletionEntity>): Int {
        val habitCompletions = completions.filter { it.habitId == habit.id }
        if (habitCompletions.isEmpty()) return 0

        val completedDates = habitCompletions.map { it.date }.toSet()
        val requiredDays = parseRepeatDays(habit.repeatDays)

        var currentDate = LocalDate.now()
        var streak = 0
        var attempts = 0
        val maxLookback = 3650 // Guard against excessive date loops (max 10 years)

        while (attempts < maxLookback) {
            attempts++
            val dateStr = currentDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
            val isDone = completedDates.contains(dateStr)
            val isRequired = isRequiredDay(currentDate, requiredDays)

            if (isDone) {
                streak++
                currentDate = currentDate.minusDays(1)
            } else if (isRequired) {
                if (currentDate == LocalDate.now()) {
                    // Today is required but not completed yet; allow grace period to complete today, check past
                    currentDate = currentDate.minusDays(1)
                } else {
                    // Missed a required past scheduled day -> active streak broken
                    break
                }
            } else {
                // Non-required day (e.g. rest day in custom schedule) -> skip without breaking streak
                currentDate = currentDate.minusDays(1)
            }
        }

        return streak
    }

    /**
     * Calculate best (longest) streak across habit completion history.
     * Accurately accounts for leap years, custom non-continuous repeating days, and empty records.
     */
    fun calculateBestStreak(habit: HabitEntity, completions: List<HabitCompletionEntity>): Int {
        val habitCompletions = completions.filter { it.habitId == habit.id }
        if (habitCompletions.isEmpty()) return 0

        val completedDates = habitCompletions.map { it.date }.toSet()
        val requiredDays = parseRepeatDays(habit.repeatDays)

        val validDates = habitCompletions.mapNotNull {
            try {
                LocalDate.parse(it.date)
            } catch (e: Exception) {
                null
            }
        }.sorted()

        if (validDates.isEmpty()) return 0

        var maxStreak = 0
        var currentStreak = 0

        val startDate = validDates.first()
        val endDate = LocalDate.now()

        var curr = startDate
        var daysProcessed = 0
        val maxDaysToProcess = 3650 // Safety iteration limit

        while (!curr.isAfter(endDate) && daysProcessed < maxDaysToProcess) {
            daysProcessed++
            val dateStr = curr.format(DateTimeFormatter.ISO_LOCAL_DATE)
            val isDone = completedDates.contains(dateStr)
            val isRequired = isRequiredDay(curr, requiredDays)

            if (isDone) {
                currentStreak++
                if (currentStreak > maxStreak) {
                    maxStreak = currentStreak
                }
            } else if (isRequired) {
                // Required scheduled day missed (except today if still ongoing)
                if (curr != LocalDate.now()) {
                    currentStreak = 0
                }
            }
            curr = curr.plusDays(1)
        }

        val activeStreakNow = calculateCurrentStreak(habit, completions)
        return maxOf(maxStreak, activeStreakNow)
    }

    /**
     * Calculate completion percentage over a sliding window (default 30 days).
     * Bounded and resilient against zero scheduled days.
     */
    fun calculateCompletionRate(
        habit: HabitEntity,
        completions: List<HabitCompletionEntity>,
        daysBack: Int = 30
    ): Int {
        val habitCompletions = completions.filter { it.habitId == habit.id }.map { it.date }.toSet()
        val requiredDays = parseRepeatDays(habit.repeatDays)

        var totalScheduled = 0
        var completedCount = 0

        val boundedDays = daysBack.coerceIn(1, 365)
        val endDate = LocalDate.now()
        val startDate = endDate.minusDays((boundedDays - 1).toLong())

        var curr = startDate
        var daysProcessed = 0

        while (!curr.isAfter(endDate) && daysProcessed < boundedDays) {
            daysProcessed++
            val isRequired = isRequiredDay(curr, requiredDays)
            if (isRequired) {
                totalScheduled++
            }
            val dateStr = curr.format(DateTimeFormatter.ISO_LOCAL_DATE)
            if (habitCompletions.contains(dateStr)) {
                completedCount++
            }
            curr = curr.plusDays(1)
        }

        if (totalScheduled == 0) {
            return if (completedCount > 0) 100 else 0
        }
        return ((completedCount.toDouble() / totalScheduled) * 100).toInt().coerceIn(0, 100)
    }

    private fun parseRepeatDays(repeatDaysStr: String?): Set<Int> {
        if (repeatDaysStr.isNullOrBlank()) return setOf(1, 2, 3, 4, 5, 6, 7)
        val set = repeatDaysStr.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 1..7 }
            .toSet()
        return if (set.isEmpty()) setOf(1, 2, 3, 4, 5, 6, 7) else set
    }

    private fun isRequiredDay(date: LocalDate, requiredDays: Set<Int>): Boolean {
        // DayOfWeek 1 = Mon, 7 = Sun
        val dayOfWeekVal = date.dayOfWeek.value
        return requiredDays.contains(dayOfWeekVal)
    }

    suspend fun seedSampleDataIfEmpty() {
        // Unused helper stub for initialization
    }
}

