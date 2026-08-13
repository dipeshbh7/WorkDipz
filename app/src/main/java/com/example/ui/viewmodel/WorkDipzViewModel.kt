package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.WorkDipzDatabase
import com.example.data.entity.HabitCompletionEntity
import com.example.data.entity.HabitEntity
import com.example.data.notification.NotificationHelper
import com.example.data.repository.HabitRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class HabitWithStats(
    val habit: HabitEntity,
    val isCompletedToday: Boolean,
    val currentStreak: Int,
    val bestStreak: Int,
    val completionRate: Int
)

data class WeeklyProgressPoint(
    val habitName: String,
    val category: String,
    val colorHex: String,
    val completionPercentage: Int
)

class WorkDipzViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HabitRepository

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _userName = MutableStateFlow("Manxe")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _reminderConfigured = MutableStateFlow(false)
    val reminderConfigured: StateFlow<Boolean> = _reminderConfigured.asStateFlow()

    val habits: StateFlow<List<HabitEntity>>
    val completionsForSelectedDate: StateFlow<List<HabitCompletionEntity>>
    val allCompletions: StateFlow<List<HabitCompletionEntity>>

    val habitsWithStatsForSelectedDate: StateFlow<List<HabitWithStats>>

    init {
        val database = WorkDipzDatabase.getInstance(application)
        repository = HabitRepository(database.habitDao())
        NotificationHelper.createNotificationChannel(application)

        habits = repository.allHabits
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allCompletions = repository.allCompletions
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        completionsForSelectedDate = _selectedDate.flatMapLatest { date ->
            val dateIso = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
            repository.getCompletionsForDate(dateIso)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        habitsWithStatsForSelectedDate = combine(
            habits,
            completionsForSelectedDate,
            allCompletions,
            _selectedDate
        ) { habitList, dateCompletions, allComps, date ->
            val dateIso = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
            val completedHabitIds = dateCompletions.map { it.habitId }.toSet()

            habitList.filter { !it.isPaused }.map { habit ->
                val isCompleted = completedHabitIds.contains(habit.id)
                val currStreak = repository.calculateCurrentStreak(habit, allComps)
                val maxStreak = repository.calculateBestStreak(habit, allComps)
                val rate = repository.calculateCompletionRate(habit, allComps, 30)

                HabitWithStats(
                    habit = habit,
                    isCompletedToday = isCompleted,
                    currentStreak = currStreak,
                    bestStreak = maxStreak,
                    completionRate = rate
                )
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Seed initial default habits if empty on first start
        viewModelScope.launch {
            if (repository.allHabits.first().isEmpty()) {
                seedInitialHabits()
            }
        }
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun setUserName(name: String) {
        if (name.isNotBlank()) {
            _userName.value = name
        }
    }

    fun toggleReminderConfigured() {
        _reminderConfigured.value = !_reminderConfigured.value
    }

    fun toggleHabitCompletion(habitId: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            val dateIso = _selectedDate.value.format(DateTimeFormatter.ISO_LOCAL_DATE)
            repository.toggleHabitCompletion(habitId, dateIso, isCompleted)
        }
    }

    fun addHabit(
        name: String,
        category: String,
        iconName: String,
        targetValue: Int,
        targetUnit: String,
        durationMinutes: Int,
        repeatDays: List<Int>,
        reminderEnabled: Boolean,
        reminderTime: String
    ) {
        viewModelScope.launch {
            val repeatStr = repeatDays.sorted().joinToString(",")
            val newHabit = HabitEntity(
                name = name,
                category = category,
                iconName = iconName,
                targetValue = targetValue,
                targetUnit = targetUnit,
                durationMinutes = durationMinutes,
                repeatDays = if (repeatStr.isBlank()) "1,2,3,4,5,6,7" else repeatStr,
                reminderEnabled = reminderEnabled,
                reminderTime = reminderTime,
                startDate = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            )
            val id = repository.insertHabit(newHabit)
            if (reminderEnabled) {
                NotificationHelper.scheduleReminder(
                    getApplication(),
                    id,
                    name,
                    reminderTime
                )
            }
        }
    }

    fun updateHabit(habit: HabitEntity) {
        viewModelScope.launch {
            repository.updateHabit(habit)
            if (habit.reminderEnabled) {
                NotificationHelper.scheduleReminder(
                    getApplication(),
                    habit.id,
                    habit.name,
                    habit.reminderTime
                )
            } else {
                NotificationHelper.cancelReminder(getApplication(), habit.id)
            }
        }
    }

    fun togglePauseHabit(habit: HabitEntity) {
        viewModelScope.launch {
            val updated = habit.copy(isPaused = !habit.isPaused)
            repository.updateHabit(updated)
        }
    }

    fun deleteHabit(habitId: Long) {
        viewModelScope.launch {
            NotificationHelper.cancelReminder(getApplication(), habitId)
            repository.deleteHabit(habitId)
        }
    }

    private suspend fun seedInitialHabits() {
        val nowIso = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val habitsToSeed = listOf(
            HabitEntity(
                name = "Drink a glass of water",
                category = "Health",
                iconName = "water",
                targetValue = 8,
                targetUnit = "glasses",
                durationMinutes = 5,
                repeatDays = "1,2,3,4,5,6,7",
                reminderEnabled = true,
                reminderTime = "08:00",
                startDate = nowIso
            ),
            HabitEntity(
                name = "Meditate to relax",
                category = "Mindfulness",
                iconName = "meditate",
                targetValue = 15,
                targetUnit = "min",
                durationMinutes = 15,
                repeatDays = "1,2,3,4,5,6,7",
                reminderEnabled = true,
                reminderTime = "09:00",
                startDate = nowIso
            ),
            HabitEntity(
                name = "Stretch for 10 minutes",
                category = "Fitness",
                iconName = "stretch",
                targetValue = 10,
                targetUnit = "min",
                durationMinutes = 10,
                repeatDays = "1,2,3,4,5,6,7",
                reminderEnabled = false,
                startDate = nowIso
            ),
            HabitEntity(
                name = "Go for a short walk",
                category = "Health",
                iconName = "walk",
                targetValue = 30,
                targetUnit = "min",
                durationMinutes = 20,
                repeatDays = "1,2,3,4,5,6,7",
                reminderEnabled = false,
                startDate = nowIso
            )
        )

        for (habit in habitsToSeed) {
            repository.insertHabit(habit)
        }
    }
}
