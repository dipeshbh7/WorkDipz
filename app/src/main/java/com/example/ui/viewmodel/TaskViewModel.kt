package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.Subtask
import com.example.data.model.Task
import com.example.data.model.SleepLog
import com.example.data.repository.TaskRepository
import com.example.data.StreakCalculator
import com.example.data.StreakState
import com.example.ui.widget.HabitStreakWidgetProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalCoroutinesApi::class)
class TaskViewModel(
    application: Application,
    private val repository: TaskRepository
) : AndroidViewModel(application) {

    private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    
    // SharedPreferences to persist theme preferences
    private val prefs = application.getSharedPreferences("app_settings", android.content.Context.MODE_PRIVATE)
    private val _isDarkMode = MutableStateFlow(prefs.getBoolean("dark_mode", false))
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    fun toggleDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean("dark_mode", enabled).apply()
        _isDarkMode.value = enabled
    }
    
    // Selected date in "yyyy-MM-dd" format
    private val _selectedDate = MutableStateFlow(sdf.format(Date()))
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    // Tasks for the selected date
    val tasksForSelectedDate: StateFlow<List<Task>> = _selectedDate
        .flatMapLatest { date -> repository.getTasksByDate(date) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Pinned shortcuts (always visible on top of Timeline Home)
    val pinnedTasks: StateFlow<List<Task>> = repository.pinnedTasks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Inbox tasks (unscheduled tasks - date is empty)
    val inboxTasks: StateFlow<List<Task>> = repository.inboxTasks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Yesterday's Debt tasks (uncompleted, non-empty date, before today's date, non-recurring)
    val yesterdayDebtTasks: StateFlow<List<Task>> = repository.allTasks
        .map { tasks ->
            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            tasks.filter { task ->
                task.date.isNotEmpty() && task.date < todayStr && !task.completed && task.repeatRule == "None"
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Streak logic - current and longest streak (1+ task completed = streak day)
    val streakState: StateFlow<StreakState> = repository.allTasks
        .map { tasks ->
            val completedDates = tasks
                .filter { it.completed && it.date.isNotEmpty() }
                .map { it.date }
            StreakCalculator.calculateStreak(completedDates)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = StreakState(0, 0)
        )

    val allTasks: StateFlow<List<Task>> = repository.allTasks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allSleepLogs: StateFlow<List<SleepLog>> = repository.allSleepLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val recentSleepLogs: StateFlow<List<SleepLog>> = repository.recentSleepLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun logSleep(sleepLog: SleepLog) {
        viewModelScope.launch {
            repository.insertSleepLog(sleepLog)
        }
    }

    fun deleteSleepLog(sleepLog: SleepLog) {
        viewModelScope.launch {
            repository.deleteSleepLog(sleepLog)
        }
    }

    // All week days generated for Mon-Sun of current week
    private val _weekDays = MutableStateFlow<List<WeekDay>>(emptyList())
    val weekDays: StateFlow<List<WeekDay>> = _weekDays.asStateFlow()

    init {
        generateCurrentWeek()
        prepopulateDemoDataIfNeeded()
        injectRecurringTasks()
        monitorMidnightDateChange()
    }

    private fun monitorMidnightDateChange() {
        viewModelScope.launch {
            var lastDateStr = sdf.format(Date())
            while (true) {
                kotlinx.coroutines.delay(15000) // check every 15s
                val currentDateStr = sdf.format(Date())
                if (currentDateStr != lastDateStr) {
                    lastDateStr = currentDateStr
                    generateCurrentWeek()
                    if (_selectedDate.value == lastDateStr) {
                        _selectedDate.value = currentDateStr
                    }
                }
            }
        }
    }

    fun selectDate(dateString: String) {
        _selectedDate.value = dateString
    }

    fun addTask(
        title: String,
        timeStart: String,
        timeEnd: String,
        color: String,
        icon: String,
        repeatRule: String,
        subtasks: List<Subtask>,
        isPinned: Boolean = false,
        date: String = _selectedDate.value
    ) {
        viewModelScope.launch {
            val task = Task(
                title = title,
                timeStart = timeStart,
                timeEnd = timeEnd,
                color = color,
                icon = icon,
                repeatRule = repeatRule,
                subtasks = subtasks,
                completed = false,
                isPinned = isPinned,
                date = date,
                isRecurring = (repeatRule == "Daily")
            )
            repository.insertTask(task)
            HabitStreakWidgetProvider.triggerUpdate(getApplication())
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            val taskToSave = if (task.repeatRule == "Daily") {
                task.copy(isRecurring = true)
            } else {
                task
            }
            repository.updateTask(taskToSave)
            HabitStreakWidgetProvider.triggerUpdate(getApplication())
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            val isCompleted = !task.completed
            val updatedTask = task.copy(
                completed = isCompleted,
                completionTimestamp = if (isCompleted) System.currentTimeMillis() else null
            )
            repository.updateTask(updatedTask)
            HabitStreakWidgetProvider.triggerUpdate(getApplication())
        }
    }

    fun toggleSubtaskCompletion(task: Task, subtaskIndex: Int) {
        viewModelScope.launch {
            val updatedSubtasks = task.subtasks.mapIndexed { index, subtask ->
                if (index == subtaskIndex) {
                    subtask.copy(completed = !subtask.completed)
                } else {
                    subtask
                }
            }
            val updatedTask = task.copy(subtasks = updatedSubtasks)
            repository.updateTask(updatedTask)
            HabitStreakWidgetProvider.triggerUpdate(getApplication())
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            if (task.isRecurring || task.repeatRule == "Daily") {
                repository.deleteMasterBlueprintOnly(task.title)
            }
            repository.deleteTask(task)
            HabitStreakWidgetProvider.triggerUpdate(getApplication())
        }
    }

    fun deleteById(id: Int) {
        viewModelScope.launch {
            val task = repository.allTasks.first().find { it.id == id }
            if (task != null && (task.isRecurring || task.repeatRule == "Daily")) {
                repository.deleteMasterBlueprintOnly(task.title)
            }
            repository.deleteTaskById(id)
            HabitStreakWidgetProvider.triggerUpdate(getApplication())
        }
    }

    fun rescheduleTask(task: Task, newDate: String) {
        viewModelScope.launch {
            val warningTitle = if (task.title.startsWith("⚠️ ")) task.title else "⚠️ ${task.title}"
            val updatedTask = task.copy(date = newDate, title = warningTitle)
            repository.updateTask(updatedTask)
            HabitStreakWidgetProvider.triggerUpdate(getApplication())
        }
    }

    fun injectRecurringTasks() {
        viewModelScope.launch {
            while (true) {
                val allTasksList = repository.getAllTasksSync()
                val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                
                // 1. Process standard blueprints (isRecurring = true)
                val blueprints = repository.getRecurringBlueprintsSync()
                for (blueprint in blueprints) {
                    val alreadyGenerated = repository.hasGeneratedInstance(blueprint.title, todayStr)
                    if (!alreadyGenerated) {
                        val clonedSubtasks = blueprint.subtasks.map { it.copy(completed = false) }
                        val clonedTask = Task(
                            title = blueprint.title,
                            timeStart = blueprint.timeStart,
                            timeEnd = blueprint.timeEnd,
                            color = blueprint.color,
                            icon = blueprint.icon,
                            repeatRule = blueprint.repeatRule,
                            subtasks = clonedSubtasks,
                            completed = false,
                            isPinned = false,
                            date = todayStr,
                            isRecurring = false
                        )
                        repository.insertTask(clonedTask)
                    }
                }

                // 2. Process other legacy/non-blueprint recurring rules (Weekly, Monthly, Yearly)
                val recurringTemplates = allTasksList
                    .filter { it.repeatRule != "None" && it.repeatRule != "Daily" && it.date.isNotEmpty() && it.date != todayStr }
                    .groupBy { it.title }
                    .map { (_, list) -> list.minByOrNull { it.date }!! }
                    
                val todayTasks = allTasksList.filter { it.date == todayStr }
                val todayCalendar = Calendar.getInstance()
                val todayDayOfWeek = todayCalendar.get(Calendar.DAY_OF_WEEK)
                val todayDayOfMonth = todayCalendar.get(Calendar.DAY_OF_MONTH)
                val todayMonth = todayCalendar.get(Calendar.MONTH)
                
                for (template in recurringTemplates) {
                    if (todayTasks.any { it.title == template.title }) continue
                    
                    var shouldInject = false
                    val templateCalendar = Calendar.getInstance().apply {
                        val dateObj = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(template.date)
                        if (dateObj != null) time = dateObj
                    }
                    
                    when (template.repeatRule) {
                        "Weekly" -> {
                            if (templateCalendar.get(Calendar.DAY_OF_WEEK) == todayDayOfWeek) {
                                shouldInject = true
                            }
                        }
                        "Monthly" -> {
                            if (templateCalendar.get(Calendar.DAY_OF_MONTH) == todayDayOfMonth) {
                                shouldInject = true
                            }
                        }
                        "Yearly" -> {
                            if (templateCalendar.get(Calendar.DAY_OF_MONTH) == todayDayOfMonth &&
                                templateCalendar.get(Calendar.MONTH) == todayMonth) {
                                shouldInject = true
                            }
                        }
                    }
                    
                    if (shouldInject) {
                        val clonedSubtasks = template.subtasks.map { it.copy(completed = false) }
                        val clonedTask = Task(
                            title = template.title,
                            timeStart = template.timeStart,
                            timeEnd = template.timeEnd,
                            color = template.color,
                            icon = template.icon,
                            repeatRule = template.repeatRule,
                            subtasks = clonedSubtasks,
                            completed = false,
                            isPinned = false,
                            date = todayStr,
                            isRecurring = false
                        )
                        repository.insertTask(clonedTask)
                    }
                }
                
                HabitStreakWidgetProvider.triggerUpdate(getApplication())
                
                // Sleep for 15 minutes before checking again
                kotlinx.coroutines.delay(15 * 60 * 1000L)
            }
        }
    }

    private fun generateCurrentWeek() {
        val calendar = Calendar.getInstance()
        // Generate from 7 days ago to 21 days from now (total 29 days)
        calendar.add(Calendar.DAY_OF_YEAR, -7)

        val days = mutableListOf<WeekDay>()
        val dayNameFormat = SimpleDateFormat("EEE", Locale.getDefault())
        val dayNumFormat = SimpleDateFormat("d", Locale.getDefault())

        for (i in 0..28) {
            val dateStr = sdf.format(calendar.time)
            val nepaliDate = NepaliCalendarHelper.convertAdToBs(calendar)
            days.add(
                WeekDay(
                    name = dayNameFormat.format(calendar.time),
                    number = dayNumFormat.format(calendar.time),
                    dateString = dateStr,
                    nepaliNumber = nepaliDate.day.toString(),
                    nepaliMonth = nepaliDate.monthName
                )
            )
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }
        _weekDays.value = days
    }

    fun resetDatabaseToDemoPlan() {
        viewModelScope.launch {
            // Delete all tasks in the database
            val all = repository.allTasks.first()
            for (task in all) {
                repository.deleteTask(task)
            }
            insertDefaultDemoData()
        }
    }

    private suspend fun insertDefaultDemoData() {
        val todayStr = sdf.format(Date())

        // Insert standard pinned shortcuts as requested in screenshot
        repository.insertTask(
            Task(
                title = "Period",
                timeStart = "",
                timeEnd = "",
                color = "coral",
                icon = "ac_unit",
                repeatRule = "Monthly",
                subtasks = emptyList(),
                completed = false,
                isPinned = true,
                date = "" // Global pinned shortcut
            )
        )
        repository.insertTask(
            Task(
                title = "Call Mum",
                timeStart = "",
                timeEnd = "",
                color = "blue",
                icon = "call",
                repeatRule = "Weekly",
                subtasks = emptyList(),
                completed = false,
                isPinned = true,
                date = "" // Global pinned shortcut
            )
        )
        repository.insertTask(
            Task(
                title = "Kevin's B'day",
                timeStart = "",
                timeEnd = "",
                color = "green",
                icon = "cake",
                repeatRule = "Yearly",
                subtasks = emptyList(),
                completed = false,
                isPinned = true,
                date = "" // Global pinned shortcut
            )
        )

        // Insert standard active tasks for today as shown in the screenshot
        repository.insertTask(
            Task(
                title = "Morning Yoga",
                timeStart = "09:00",
                timeEnd = "10:00",
                color = "coral",
                icon = "self_improvement",
                repeatRule = "Daily",
                subtasks = listOf(
                    Subtask("Deep breathing exercises", true),
                    Subtask("Sun salutations stretching", false)
                ),
                completed = false,
                isPinned = false,
                date = todayStr,
                isRecurring = true
            )
        )

        repository.insertTask(
            Task(
                title = "Project Deep Work",
                timeStart = "10:30",
                timeEnd = "11:30",
                color = "blue",
                icon = "work",
                repeatRule = "None",
                subtasks = listOf(
                    Subtask("Draft database schemas", false),
                    Subtask("Implement Riverpod providers", false),
                    Subtask("Design custom widgets UI", false)
                ),
                completed = false,
                isPinned = false,
                date = todayStr,
                isRecurring = false
            )
        )

        repository.insertTask(
            Task(
                title = "Lunch Break",
                timeStart = "12:00",
                timeEnd = "13:00",
                color = "green",
                icon = "restaurant",
                repeatRule = "Daily",
                subtasks = emptyList(),
                completed = false,
                isPinned = false,
                date = todayStr,
                isRecurring = true
            )
        )

        // Add an inbox unscheduled task
        repository.insertTask(
            Task(
                title = "Review book recommendations",
                timeStart = "",
                timeEnd = "",
                color = "blue",
                icon = "book",
                repeatRule = "None",
                subtasks = emptyList(),
                completed = false,
                isPinned = false,
                date = "" // Unscheduled
            )
        )
        HabitStreakWidgetProvider.triggerUpdate(getApplication())
    }

    private fun prepopulateDemoDataIfNeeded() {
        viewModelScope.launch {
            // Check if we already have tasks in database
            repository.allTasks.first().let { existingTasks ->
                if (existingTasks.isEmpty()) {
                    insertDefaultDemoData()
                }
            }
        }
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
                val database = AppDatabase.getDatabase(application)
                val repository = TaskRepository(database.taskDao(), database.sleepDao())
                @Suppress("UNCHECKED_CAST")
                return TaskViewModel(application, repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

data class WeekDay(
    val name: String,          // e.g. "Mon"
    val number: String,        // e.g. "29"
    val dateString: String,    // e.g. "2026-06-29"
    val nepaliNumber: String,  // e.g. "15"
    val nepaliMonth: String    // e.g. "Ashadh"
)
