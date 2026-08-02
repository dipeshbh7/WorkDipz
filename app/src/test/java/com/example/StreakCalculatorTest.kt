package com.example

import com.example.data.StreakCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class StreakCalculatorTest {

    @Test
    fun testEmptyCompletedDates() {
        val state = StreakCalculator.calculateStreak(emptyList(), "2026-06-29")
        assertEquals(0, state.currentStreak)
        assertEquals(0, state.longestStreak)
    }

    @Test
    fun testStreakActiveToday() {
        // Today is 2026-06-29. User completed tasks on 27, 28, 29.
        val completed = listOf("2026-06-27", "2026-06-28", "2026-06-29")
        val state = StreakCalculator.calculateStreak(completed, "2026-06-29")
        assertEquals(3, state.currentStreak)
        assertEquals(3, state.longestStreak)
    }

    @Test
    fun testStreakActiveYesterdayNotToday() {
        // Today is 2026-06-29. User completed tasks on 27, 28, but not today yet.
        val completed = listOf("2026-06-27", "2026-06-28")
        val state = StreakCalculator.calculateStreak(completed, "2026-06-29")
        assertEquals(2, state.currentStreak)
        assertEquals(2, state.longestStreak)
    }

    @Test
    fun testStreakBroken() {
        // Today is 2026-06-29. User completed tasks on 25, 26, but missed 27 and 28.
        val completed = listOf("2026-06-25", "2026-06-26")
        val state = StreakCalculator.calculateStreak(completed, "2026-06-29")
        assertEquals(0, state.currentStreak)
        assertEquals(2, state.longestStreak)
    }

    @Test
    fun testLongestStreakIsPreserved() {
        // Today is 2026-06-29. User had a 4-day streak in the past (20-23), then missed 24, and now has a 2-day streak (28-29).
        val completed = listOf("2026-06-20", "2026-06-21", "2026-06-22", "2026-06-23", "2026-06-28", "2026-06-29")
        val state = StreakCalculator.calculateStreak(completed, "2026-06-29")
        assertEquals(2, state.currentStreak)
        assertEquals(4, state.longestStreak)
    }

    @Test
    fun testUnsortedDuplicateDates() {
        val completed = listOf("2026-06-29", "2026-06-28", "2026-06-29", "2026-06-28", "2026-06-27")
        val state = StreakCalculator.calculateStreak(completed, "2026-06-29")
        assertEquals(3, state.currentStreak)
        assertEquals(3, state.longestStreak)
    }
}
