package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.entity.HabitEntity
import com.example.ui.components.BottomNavBar
import com.example.ui.components.NavTab
import com.example.ui.screens.CreateHabitScreen
import com.example.ui.screens.HabitDetailScreen
import com.example.ui.screens.HabitsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.theme.WorkDipzTheme
import com.example.ui.viewmodel.HabitWithStats
import com.example.ui.viewmodel.WorkDipzViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: WorkDipzViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            WorkDipzTheme {
                WorkDipzApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun WorkDipzApp(viewModel: WorkDipzViewModel) {
    var currentTab by remember { mutableStateOf(NavTab.HOME) }

    // Screen Overlays
    var isCreatingHabit by remember { mutableStateOf(false) }
    var selectedHabitForDetail by remember { mutableStateOf<HabitWithStats?>(null) }

    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val habitsWithStats by viewModel.habitsWithStatsForSelectedDate.collectAsStateWithLifecycle()
    val allHabits by viewModel.habits.collectAsStateWithLifecycle()
    val allCompletions by viewModel.allCompletions.collectAsStateWithLifecycle()
    val reminderConfigured by viewModel.reminderConfigured.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (!isCreatingHabit && selectedHabitForDetail == null) {
                BottomNavBar(
                    currentTab = currentTab,
                    onTabSelected = { currentTab = it }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main Tab Screens
            when (currentTab) {
                NavTab.HOME -> {
                    HomeScreen(
                        userName = userName,
                        selectedDate = selectedDate,
                        habitsWithStats = habitsWithStats,
                        reminderConfigured = reminderConfigured,
                        onDateSelected = { viewModel.selectDate(it) },
                        onToggleCompletion = { habitId, isCompleted ->
                            viewModel.toggleHabitCompletion(habitId, isCompleted)
                        },
                        onHabitClick = { habitWithStats ->
                            selectedHabitForDetail = habitWithStats
                        },
                        onAddHabitClick = { isCreatingHabit = true },
                        onAvatarClick = { currentTab = NavTab.PROFILE },
                        onSetReminderClick = { viewModel.toggleReminderConfigured() },
                        onSeeAllClick = { currentTab = NavTab.HABITS }
                    )
                }

                NavTab.HABITS -> {
                    HabitsScreen(
                        habits = allHabits,
                        onHabitClick = { habitEntity ->
                            val match = habitsWithStats.find { it.habit.id == habitEntity.id }
                            selectedHabitForDetail = match ?: HabitWithStats(
                                habit = habitEntity,
                                isCompletedToday = false,
                                currentStreak = 0,
                                bestStreak = 0,
                                completionRate = 0
                            )
                        },
                        onTogglePause = { viewModel.togglePauseHabit(it) },
                        onAddHabitClick = { isCreatingHabit = true }
                    )
                }

                NavTab.PROGRESS -> {
                    ProgressScreen(
                        habits = allHabits,
                        allCompletions = allCompletions
                    )
                }

                NavTab.PROFILE -> {
                    ProfileScreen(
                        userName = userName,
                        onSaveUserName = { viewModel.setUserName(it) }
                    )
                }
            }

            // Create Habit Screen Overlay
            AnimatedVisibility(
                visible = isCreatingHabit,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                CreateHabitScreen(
                    onCloseClick = { isCreatingHabit = false },
                    onSaveHabit = { name, category, icon, targetVal, targetUnit, duration, repeatDays, reminderOn, reminderTime ->
                        viewModel.addHabit(
                            name = name,
                            category = category,
                            iconName = icon,
                            targetValue = targetVal,
                            targetUnit = targetUnit,
                            durationMinutes = duration,
                            repeatDays = repeatDays,
                            reminderEnabled = reminderOn,
                            reminderTime = reminderTime
                        )
                        isCreatingHabit = false
                    }
                )
            }

            // Habit Detail Screen Overlay
            AnimatedVisibility(
                visible = selectedHabitForDetail != null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                selectedHabitForDetail?.let { detailItem ->
                    HabitDetailScreen(
                        habitWithStats = detailItem,
                        allCompletions = allCompletions,
                        onBackClick = { selectedHabitForDetail = null },
                        onTogglePause = {
                            viewModel.togglePauseHabit(detailItem.habit)
                            selectedHabitForDetail = null
                        },
                        onDeleteHabit = {
                            viewModel.deleteHabit(detailItem.habit.id)
                            selectedHabitForDetail = null
                        }
                    )
                }
            }
        }
    }
}
