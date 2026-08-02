package com.example.ui.viewmodel

import java.util.Calendar

data class NepaliDate(
    val year: Int,
    val month: Int, // 1 to 12
    val day: Int,
    val monthName: String
)

object NepaliCalendarHelper {
    val nepaliMonths = listOf(
        "Baisakh", "Jestha", "Ashadh", "Shrawan", "Bhadra", "Ashwin",
        "Kartik", "Mangsir", "Poush", "Magh", "Falgun", "Chaitra"
    )

    // Number of days in each month of BS from 2070 to 2095
    private val monthDaysMap = mapOf(
        2070 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2071 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 30),
        2072 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 30),
        2073 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2074 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 30, 29, 30),
        2075 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 30, 29, 30, 30, 30),
        2076 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 30),
        2077 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 30),
        2078 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2079 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 30, 29, 30, 29, 30),
        2080 to intArrayOf(31, 32, 31, 31, 31, 31, 29, 30, 29, 30, 30, 30),
        2081 to intArrayOf(31, 31, 32, 31, 31, 30, 30, 30, 29, 29, 30, 30),
        2082 to intArrayOf(31, 31, 32, 31, 31, 30, 30, 30, 29, 30, 29, 30),
        2083 to intArrayOf(31, 32, 31, 31, 31, 31, 29, 30, 29, 30, 30, 30),
        2084 to intArrayOf(31, 31, 32, 31, 31, 30, 30, 30, 29, 29, 30, 30),
        2085 to intArrayOf(31, 32, 31, 31, 31, 31, 29, 30, 29, 30, 30, 30),
        2086 to intArrayOf(31, 31, 32, 31, 31, 30, 30, 30, 29, 29, 30, 30),
        2087 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 30, 29, 30),
        2088 to intArrayOf(30, 31, 32, 32, 31, 30, 30, 29, 30, 30, 30, 30),
        2089 to intArrayOf(31, 31, 32, 31, 31, 30, 30, 30, 29, 30, 30, 30),
        2090 to intArrayOf(30, 31, 32, 31, 31, 31, 30, 29, 30, 30, 30, 30),
        2091 to intArrayOf(31, 31, 32, 31, 31, 30, 30, 30, 29, 30, 30, 30),
        2092 to intArrayOf(30, 31, 32, 32, 31, 30, 30, 29, 30, 30, 30, 30),
        2093 to intArrayOf(31, 31, 32, 31, 31, 30, 30, 30, 29, 30, 30, 30),
        2094 to intArrayOf(31, 31, 32, 31, 31, 30, 30, 30, 29, 30, 30, 30),
        2095 to intArrayOf(31, 32, 31, 31, 31, 31, 29, 30, 29, 30, 30, 30)
    )

    // Reference Date: April 14, 2013 AD = Baisakh 1, 2070 BS
    private val refAdYear = 2013
    private val refAdMonth = 4  // April
    private val refAdDay = 14

    private val refBsYear = 2070
    private val refBsMonth = 1  // Baisakh
    private val refBsDay = 1

    fun convertAdToBs(adCalendar: Calendar): NepaliDate {
        val refCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, refAdYear)
            set(Calendar.MONTH, refAdMonth - 1)
            set(Calendar.DAY_OF_MONTH, refAdDay)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val targetCal = Calendar.getInstance().apply {
            timeInMillis = adCalendar.timeInMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        var daysDiff = (targetCal.timeInMillis - refCal.timeInMillis) / (24 * 60 * 60 * 1000)

        if (daysDiff == 0L) {
            return NepaliDate(refBsYear, refBsMonth, refBsDay, nepaliMonths[0])
        }

        if (daysDiff < 0) {
            return NepaliDate(refBsYear, refBsMonth, refBsDay, nepaliMonths[0])
        }

        var bsYear = refBsYear
        var bsMonth = refBsMonth
        var bsDay = refBsDay

        while (daysDiff > 0) {
            val monthDays = monthDaysMap[bsYear] ?: intArrayOf(30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30)
            val daysInCurrentMonth = monthDays[bsMonth - 1]
            val daysToMonthEnd = daysInCurrentMonth - bsDay + 1

            if (daysDiff >= daysToMonthEnd) {
                daysDiff -= daysToMonthEnd
                bsDay = 1
                bsMonth++
                if (bsMonth > 12) {
                    bsMonth = 1
                    bsYear++
                }
            } else {
                bsDay += daysDiff.toInt()
                daysDiff = 0
            }
        }

        val monthName = nepaliMonths.getOrElse(bsMonth - 1) { "Baisakh" }
        return NepaliDate(bsYear, bsMonth, bsDay, monthName)
    }
}
