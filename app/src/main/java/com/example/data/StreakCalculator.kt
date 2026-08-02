package com.example.data

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

data class StreakState(
    val currentStreak: Int,
    val longestStreak: Int,
    val freezeCount: Int = 0
)

object StreakCalculator {
    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun calculateStreak(
        completedDates: List<String>,
        todayString: String = LocalDate.now().format(formatter)
    ): StreakState {
        if (completedDates.isEmpty()) {
            return StreakState(0, 0, 0)
        }

        val today = LocalDate.parse(todayString, formatter)
        val activeDatesSet = completedDates.mapNotNull { dateStr ->
            runCatching { LocalDate.parse(dateStr, formatter) }.getOrNull()
        }.toSet()

        if (activeDatesSet.isEmpty()) {
            return StreakState(0, 0, 0)
        }

        val minDate = activeDatesSet.minOrNull()!!
        
        // Track freezes used per year-month: "YYYY-MM" -> count
        val freezesUsed = mutableMapOf<String, Int>()
        
        var longestStreak = 0
        var currentRun = 0
        var checkDate = minDate
        
        // Traverse from minDate up to today to find the overall maximum streak (incorporating freeze rules)
        while (!checkDate.isAfter(today)) {
            val yearMonth = "${checkDate.year}-${String.format("%02d", checkDate.monthValue)}"
            
            if (activeDatesSet.contains(checkDate)) {
                currentRun++
                longestStreak = maxOf(longestStreak, currentRun)
                checkDate = checkDate.plusDays(1)
            } else {
                // Gap day! Check if we can apply a freeze
                val monthFreezes = freezesUsed.getOrDefault(yearMonth, 0)
                if (monthFreezes < 2) {
                    freezesUsed[yearMonth] = monthFreezes + 1
                    currentRun++
                    longestStreak = maxOf(longestStreak, currentRun)
                    checkDate = checkDate.plusDays(1)
                } else {
                    currentRun = 0
                    // Move to the next available completed date to restart calculation
                    val nextCompleted = activeDatesSet.filter { it.isAfter(checkDate) }.minOrNull()
                    if (nextCompleted != null) {
                        checkDate = nextCompleted
                    } else {
                        break
                    }
                }
            }
        }

        // Calculate current active streak ending today or yesterday
        var curStreakBackwards = 0
        var checkDateBack = today
        val backFreezesUsed = mutableMapOf<String, Int>()
        
        val isTodayCompleted = activeDatesSet.contains(today)
        val isYesterdayCompleted = activeDatesSet.contains(today.minusDays(1))
        
        if (isTodayCompleted || isYesterdayCompleted) {
            if (!isTodayCompleted) {
                checkDateBack = today.minusDays(1)
            }
            
            while (true) {
                val ym = "${checkDateBack.year}-${String.format("%02d", checkDateBack.monthValue)}"
                if (activeDatesSet.contains(checkDateBack)) {
                    curStreakBackwards++
                    checkDateBack = checkDateBack.minusDays(1)
                } else {
                    val mf = backFreezesUsed.getOrDefault(ym, 0)
                    if (mf < 2) {
                        backFreezesUsed[ym] = mf + 1
                        curStreakBackwards++
                        checkDateBack = checkDateBack.minusDays(1)
                    } else {
                        break
                    }
                }
            }
        }
        
        val currentYearMonth = "${today.year}-${String.format("%02d", today.monthValue)}"
        val currentMonthFreezes = backFreezesUsed.getOrDefault(currentYearMonth, 0)
        
        return StreakState(
            currentStreak = curStreakBackwards,
            longestStreak = maxOf(longestStreak, curStreakBackwards),
            freezeCount = currentMonthFreezes
        )
    }
}
