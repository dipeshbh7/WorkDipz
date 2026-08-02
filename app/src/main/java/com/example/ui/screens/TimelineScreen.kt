package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import com.example.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Task
import com.example.ui.components.ConnectedTimelinePill
import com.example.ui.components.getIconByName
import com.example.ui.theme.*
import com.example.ui.viewmodel.TaskViewModel
import com.example.ui.viewmodel.WeekDay
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.delay

@Composable
fun TimelineScreen(
    viewModel: TaskViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    
    val weekDays by viewModel.weekDays.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val tasks by viewModel.tasksForSelectedDate.collectAsState()
    val pinnedTasks by viewModel.pinnedTasks.collectAsState()
    val yesterdayDebtTasks by viewModel.yesterdayDebtTasks.collectAsState()
    val soundEffects = true

    var showAddDialog by remember { mutableStateOf(false) }
    var showStatsScreen by remember { mutableStateOf(false) }
    var showFlamePopup by remember { mutableStateOf(false) }
    var selectedViewTab by remember { mutableStateOf("List") } // "List" or "Timeline"
    var clickedHourStart by remember { mutableStateOf<String?>(null) }
    var clickedHourEnd by remember { mutableStateOf<String?>(null) }
    var taskToEdit by remember { mutableStateOf<Task?>(null) }

    // Confetti particles state
    var confettiParticles by remember { mutableStateOf<List<ConfettiParticle>>(emptyList()) }
    
    // Animate confetti
    LaunchedEffect(confettiParticles) {
        if (confettiParticles.isNotEmpty()) {
            delay(16)
            confettiParticles = confettiParticles.mapNotNull { particle ->
                if (particle.life <= 0f) null
                else particle.copy(
                    x = particle.x + (particle.vx * 0.016f),
                    y = particle.y + (particle.vy * 0.016f),
                    vy = particle.vy + (400f * 0.016f),
                    life = particle.life - 0.02f
                )
            }
        }
    }
    
    val triggerCompletionEffects = {
        // Haptic feedback
        view.performHapticFeedback(android.view.HapticFeedbackConstants.CONFIRM)
        
        // Sound effect
        if (soundEffects) {
            try {
                val toneGen = android.media.ToneGenerator(android.media.AudioManager.STREAM_MUSIC, 100)
                toneGen.startTone(android.media.ToneGenerator.TONE_PROP_ACK, 120)
            } catch (e: Exception) {
                // Ignore audio errors gracefully
            }
        }
        
        // Confetti explosion
        val random = java.util.Random()
        val colors = listOf(SereneCoralBg, SerenePrimary, SereneSecondary, Color.Yellow, Color.Cyan, Color.Green)
        val newParticles = List(35) {
            ConfettiParticle(
                x = 0f,
                y = 0f,
                vx = (random.nextFloat() - 0.5f) * 600f,
                vy = -300f - random.nextFloat() * 600f,
                color = colors[random.nextInt(colors.size)],
                life = 1.0f
            )
        }
        confettiParticles = newParticles
    }
    
    val handleToggleComplete: (Task) -> Unit = { task ->
        if (!task.completed) {
            triggerCompletionEffects()
        }
        viewModel.toggleTaskCompletion(task)
    }

    // Determine if there is a task scheduled for the current hour
    val activeTask = remember(tasks) {
        getActiveTaskForCurrentTime(tasks)
    }
    
    // State for the 1-tap countdown focus timer
    var timerSecondsRemaining by remember { mutableStateOf(1500) } // 25 mins Pomodoro default
    var isTimerRunning by remember { mutableStateOf(false) }
    
    // If activeTask changes, let's reset focus timer to remaining task time
    LaunchedEffect(activeTask) {
        if (activeTask != null) {
            val calendar = Calendar.getInstance()
            val currentMins = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
            val currentSecs = calendar.get(Calendar.SECOND)
            try {
                val endParts = activeTask.timeEnd.split(":")
                if (endParts.size == 2) {
                    val endMins = endParts[0].toInt() * 60 + endParts[1].toInt()
                    val diffSecs = (endMins - currentMins) * 60 - currentSecs
                    timerSecondsRemaining = if (diffSecs > 0) diffSecs else 1500
                } else {
                    timerSecondsRemaining = 1500
                }
            } catch (e: Exception) {
                timerSecondsRemaining = 1500
            }
        } else {
            timerSecondsRemaining = 1500
        }
        isTimerRunning = false
    }
    
    // Ticker
    LaunchedEffect(isTimerRunning) {
        if (isTimerRunning) {
            while (timerSecondsRemaining > 0) {
                delay(1000)
                timerSecondsRemaining--
            }
            isTimerRunning = false
        }
    }

    // Parse Month Year title dynamically based on selectedDate
    val monthYearText = remember(selectedDate) {
        try {
            val sdfInput = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = sdfInput.parse(selectedDate)
            if (date != null) {
                SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(date)
            } else {
                "June 2026"
            }
        } catch (e: Exception) {
            "June 2026"
        }
    }

    val selectedDayNameText = remember(selectedDate) {
        try {
            val sdfInput = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = sdfInput.parse(selectedDate)
            if (date != null) {
                SimpleDateFormat("EEEE, d", Locale.getDefault()).format(date)
            } else {
                "Wednesday, 24"
            }
        } catch (e: Exception) {
            "Wednesday, 24"
        }
    }

    if (showStatsScreen) {
        StatsScreen(
            viewModel = viewModel,
            onBack = { showStatsScreen = false },
            modifier = modifier
        )
    } else if (yesterdayDebtTasks.isNotEmpty()) {
        YesterdayDebtLockoutScreen(
            debtTasks = yesterdayDebtTasks,
            viewModel = viewModel,
            modifier = modifier
        )
    } else {
        Box(modifier = modifier.fillMaxSize()) {
            Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(16.dp), // Bold rounded square style FAB
                    modifier = Modifier
                        .padding(bottom = 80.dp) // elevate FAB above custom bottom navigation bar
                        .testTag("add_task_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Task",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding())
            ) {
                // Header: workDipZ and Avatar with custom Bold theme colors
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "workDipZ",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-1).sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Flame + Number Header Widget
                        val streakState by viewModel.streakState.collectAsState()
                        val highlightColor = if (MaterialTheme.colorScheme.background.isLight()) SerenePrimary else SerenePrimaryDark
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(highlightColor.copy(alpha = 0.15f))
                                .clickable { showFlamePopup = true }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("header_streak_widget"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = "Streak",
                                tint = highlightColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "${streakState.currentStreak}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = highlightColor
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(24.dp)
                        )

                        // Avatar circle loading the user's custom portrait image with elegant styling
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_app_icon_1782796742556),
                                contentDescription = "User profile avatar",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }

            // Month and Year label
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            ) {
                Text(
                    text = monthYearText.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = selectedDayNameText, // Dynamic highlight based on selectedDate
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Horizontal Week Strip Calendar
            CalendarRow(
                weekDays = weekDays,
                selectedDate = selectedDate,
                onDateSelected = { dateStr -> viewModel.selectDate(dateStr) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // ----------------------------------------------------
            // HIGH-DISCIPLINE DEEP WORK HUD
            // ----------------------------------------------------
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (activeTask != null) MaterialTheme.colorScheme.primaryContainer 
                                     else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .testTag("deep_work_hud")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (activeTask != null) Icons.Default.Adjust else Icons.Default.HourglassEmpty,
                                contentDescription = "Active Target",
                                tint = if (activeTask != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "CURRENT TARGET",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                ),
                                color = if (activeTask != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        
                        // Focus Timer Countdown text and 1-tap play/pause trigger
                        val timerMins = timerSecondsRemaining / 60
                        val timerSecs = timerSecondsRemaining % 60
                        val timerString = String.format("%02d:%02d", timerMins, timerSecs)
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isTimerRunning) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                )
                                .clickable { isTimerRunning = !isTimerRunning }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("hud_focus_timer")
                        ) {
                            Icon(
                                imageVector = if (isTimerRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isTimerRunning) "Pause" else "Start focus timer",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = timerString,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    
                    if (activeTask != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = activeTask.title,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Block: ${activeTask.timeStart} - ${activeTask.timeEnd}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        
                        // Quick-complete button for active task
                        Button(
                            onClick = { handleToggleComplete(activeTask) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("hud_complete_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Complete Target",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "COMPLETE TARGET NOW",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "No Active Scheduled Task",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Start a 25-minute Pomodoro session to stay productive!",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                            )
                        }
                        
                        Button(
                            onClick = { isTimerRunning = !isTimerRunning },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.outlineVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("hud_start_pomodoro")
                        ) {
                            Icon(
                                imageVector = if (isTimerRunning) Icons.Default.Pause else Icons.Default.Timer,
                                contentDescription = "Toggle Pomodoro",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isTimerRunning) "PAUSE POMODORO FOCUS" else "START POMODORO FOCUS (25M)",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Horizontal row of 3 pinned shortcuts - styled beautifully with bold icons & colored circle backdrops
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val displayPinned = pinnedTasks.take(3)
                if (displayPinned.isEmpty()) {
                    // Placeholder if no pinned tasks
                    Text(
                        text = "Add tasks with 'Pin Shortcut' to show them here",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        displayPinned.forEach { pinnedTask ->
                            val isLight = MaterialTheme.colorScheme.background.isLight()
                            val (taskBg, taskOn) = if (isLight) {
                                when (pinnedTask.color.lowercase()) {
                                    "coral" -> Pair(SereneCoralBg, SereneCoralOn)
                                    "blue" -> Pair(SereneSecondary, SereneOnSecondary)
                                    "green" -> Pair(SereneTertiary, SereneOnTertiary)
                                    else -> Pair(SereneCoralBg, SereneCoralOn)
                                }
                            } else {
                                when (pinnedTask.color.lowercase()) {
                                    "coral" -> Pair(SereneCoralBgDark, SereneCoralOnDark)
                                    "blue" -> Pair(SereneSecondaryDark, SereneOnSecondaryDark)
                                    "green" -> Pair(SereneTertiaryDark, SereneOnTertiaryDark)
                                    else -> Pair(SereneCoralBgDark, SereneCoralOnDark)
                                }
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        viewModel.toggleTaskCompletion(pinnedTask)
                                        Toast.makeText(context, "${pinnedTask.title} toggled!", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(taskBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = getIconByName(pinnedTask.icon),
                                        contentDescription = pinnedTask.title,
                                        tint = taskOn,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Text(
                                    text = pinnedTask.title.take(6) + if (pinnedTask.title.length > 6) ".." else "",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Beautiful View Switcher Tab Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // List View Tab
                val listActive = selectedViewTab == "List"
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (listActive) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .clickable { selectedViewTab = "List" }
                        .padding(vertical = 10.dp)
                        .testTag("list_view_tab"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "List View",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (listActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Timeline View Tab
                val timelineActive = selectedViewTab == "Timeline"
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (timelineActive) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .clickable { selectedViewTab = "Timeline" }
                        .padding(vertical = 10.dp)
                        .testTag("timeline_view_tab"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Vertical Timeline",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (timelineActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (selectedViewTab == "List") {
                // Vertical scrolling list of tasks
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 96.dp) // extra padding to avoid navigation cut-offs
                ) {
                    if (tasks.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 40.dp, vertical = 60.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "✨",
                                        fontSize = 32.sp
                                    )
                                }
                                Text(
                                    text = "Interval over, what's next?",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Enjoy the focused serenity or tap '+' to schedule a daily task.",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        items(tasks, key = { it.id }) { task ->
                            val isActive = activeTask != null && task.id == activeTask.id
                            val isDimmed = activeTask != null && !isActive
                            ConnectedTimelinePill(
                                task = task,
                                onToggleComplete = { handleToggleComplete(task) },
                                onToggleSubtask = { subtaskIdx -> viewModel.toggleSubtaskCompletion(task, subtaskIdx) },
                                onDelete = { viewModel.deleteTask(task) },
                                onEdit = { taskToEdit = task },
                                modifier = Modifier.alpha(if (isDimmed) 0.35f else 1f)
                            )
                        }
                    }
                }
            } else {
                // Vertical hourly timeline slots from 6 AM to 10 PM
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    val hoursRange = 6..22
                    items(hoursRange.toList()) { hour ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            // Hour label
                            Column(
                                modifier = Modifier
                                    .width(72.dp)
                                    .padding(top = 10.dp),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text(
                                    text = formatHourLabel(hour),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Horizontal spacer or thin vertical line
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 12.dp)
                                    .width(2.dp)
                                    .height(64.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant)
                                    .align(Alignment.CenterVertically)
                            )

                            // Main area for task or empty state
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 4.dp)
                            ) {
                                val slotTasks = tasks.filter { task ->
                                    val startHour = parseHour(task.timeStart)
                                    startHour == hour
                                }

                                if (slotTasks.isEmpty()) {
                                    // Empty slot container - Clickable to schedule a task at this hour
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                            .border(
                                                width = 1.dp,
                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable {
                                                clickedHourStart = formatHour24(hour)
                                                clickedHourEnd = formatHour24PlusOne(hour)
                                                showAddDialog = true
                                            }
                                            .padding(horizontal = 12.dp)
                                            .testTag("timeline_hour_slot_$hour"),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = "Add task at ${formatHourLabel(hour)}",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Schedule task",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                            )
                                        }
                                    }
                                } else {
                                    // Scheduled tasks at this hour
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        slotTasks.forEach { task ->
                                            val isLight = MaterialTheme.colorScheme.background.isLight()
                                            val (taskBg, taskOn) = if (isLight) {
                                                when (task.color.lowercase()) {
                                                    "coral" -> Pair(SereneCoralBg, SereneCoralOn)
                                                    "blue" -> Pair(SereneSecondary, SereneOnSecondary)
                                                    "green" -> Pair(SereneTertiary, SereneOnTertiary)
                                                    else -> Pair(SereneCoralBg, SereneCoralOn)
                                                }
                                            } else {
                                                when (task.color.lowercase()) {
                                                    "coral" -> Pair(SereneCoralBgDark, SereneCoralOnDark)
                                                    "blue" -> Pair(SereneSecondaryDark, SereneOnSecondaryDark)
                                                    "green" -> Pair(SereneTertiaryDark, SereneOnTertiaryDark)
                                                    else -> Pair(SereneCoralBgDark, SereneCoralOnDark)
                                                }
                                            }

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(taskBg)
                                                    .clickable {
                                                        taskToEdit = task
                                                    }
                                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                                    .alpha(if (activeTask != null && task.id != activeTask.id) 0.35f else 1f)
                                                    .testTag("timeline_task_item_${task.id}"),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Icon(
                                                        imageVector = getIconByName(task.icon),
                                                        contentDescription = task.title,
                                                        tint = taskOn,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                    Column {
                                                        Text(
                                                            text = task.title,
                                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                            color = taskOn
                                                        )
                                                        Text(
                                                            text = "${task.timeStart} - ${task.timeEnd}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = taskOn.copy(alpha = 0.8f)
                                                        )
                                                    }
                                                }

                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    IconButton(
                                                        onClick = { taskToEdit = task },
                                                        modifier = Modifier.size(36.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Edit,
                                                            contentDescription = "Edit task",
                                                            tint = taskOn,
                                                            modifier = Modifier.size(18.dp)
                                                         )
                                                     }
                                                     IconButton(
                                                         onClick = { viewModel.deleteTask(task) },
                                                         modifier = Modifier.size(36.dp)
                                                     ) {
                                                         Icon(
                                                             imageVector = Icons.Default.Delete,
                                                             contentDescription = "Delete task",
                                                             tint = MaterialTheme.colorScheme.error,
                                                             modifier = Modifier.size(18.dp)
                                                         )
                                                     }
                                                     Checkbox(
                                                         checked = task.completed,
                                                         onCheckedChange = { handleToggleComplete(task) },
                                                         colors = CheckboxDefaults.colors(
                                                             checkedColor = taskOn,
                                                             uncheckedColor = taskOn.copy(alpha = 0.6f),
                                                             checkmarkColor = taskBg
                                                         ),
                                                         modifier = Modifier.size(24.dp)
                                                     )
                                                 }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal dialog trigger
    if (showAddDialog) {
        AddTaskDialog(
            onDismiss = { 
                showAddDialog = false
                clickedHourStart = null
                clickedHourEnd = null
            },
            initialTimeStart = clickedHourStart ?: "09:00",
            initialTimeEnd = clickedHourEnd ?: "10:00",
            onSave = { title, start, end, color, icon, repeat, subtasks, isPinned ->
                viewModel.addTask(
                    title = title,
                    timeStart = start,
                    timeEnd = end,
                    color = color,
                    icon = icon,
                    repeatRule = repeat,
                    subtasks = subtasks,
                    isPinned = isPinned,
                    date = selectedDate
                )
                showAddDialog = false
                clickedHourStart = null
                clickedHourEnd = null
                Toast.makeText(context, "Task created!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (taskToEdit != null) {
        AddTaskDialog(
            taskToEdit = taskToEdit,
            onDismiss = { taskToEdit = null },
            onDelete = {
                val currentTask = taskToEdit
                if (currentTask != null) {
                    viewModel.deleteTask(currentTask)
                    Toast.makeText(context, "Task deleted!", Toast.LENGTH_SHORT).show()
                }
                taskToEdit = null
            },
            onSave = { title, start, end, color, icon, repeat, subtasks, isPinned ->
                val currentTask = taskToEdit
                if (currentTask != null) {
                    val updated = currentTask.copy(
                        title = title,
                        timeStart = start,
                        timeEnd = end,
                        color = color,
                        icon = icon,
                        repeatRule = repeat,
                        subtasks = subtasks,
                        isPinned = isPinned
                    )
                    viewModel.updateTask(updated)
                    Toast.makeText(context, "Task updated!", Toast.LENGTH_SHORT).show()
                }
                taskToEdit = null
            }
        )
    }

    if (showFlamePopup) {
        StreakFlameDialog(
            onDismiss = { showFlamePopup = false },
            onViewStats = {
                showFlamePopup = false
                showStatsScreen = true
            },
            viewModel = viewModel
        )
    }

    // Confetti Canvas Overlay
    if (confettiParticles.isNotEmpty()) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            confettiParticles.forEach { particle ->
                drawCircle(
                    color = particle.color.copy(alpha = particle.life),
                    radius = 6.dp.toPx(),
                    center = androidx.compose.ui.geometry.Offset(size.width / 2 + particle.x, size.height / 2 + particle.y)
                )
            }
        }
    }
    }
    }
}

data class ConfettiParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val life: Float
)

@Composable
fun YesterdayDebtLockoutScreen(
    debtTasks: List<Task>,
    viewModel: TaskViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val soundEffects = true
    
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFF1E1010) // Rich serious dark crimson/coral background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE05252).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "⚠️",
                        fontSize = 40.sp
                    )
                }
                
                Text(
                    text = "YESTERDAY'S DEBT",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFE05252)
                    ),
                    textAlign = TextAlign.Center
                )
                
                Text(
                    text = "Discipline equals freedom! To safeguard your habit streak and schedule today's timeline, you must first settle yesterday's uncompleted tasks.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFE2B6B6),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Debt tasks list
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(debtTasks, key = { it.id }) { task ->
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFF2C1C1C)
                            ),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF4E2C2C)),
                            modifier = Modifier.fillMaxWidth().testTag("debt_task_${task.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = task.title,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        )
                                        if (task.timeStart.isNotEmpty()) {
                                            Text(
                                                text = "Scheduled: ${task.timeStart} - ${task.timeEnd}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color(0xFFA1A1A5)
                                            )
                                        }
                                    }
                                }
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Settle button
                                    Button(
                                        onClick = {
                                            view.performHapticFeedback(android.view.HapticFeedbackConstants.CONFIRM)
                                            if (soundEffects) {
                                                try {
                                                    val toneGen = android.media.ToneGenerator(android.media.AudioManager.STREAM_MUSIC, 100)
                                                    toneGen.startTone(android.media.ToneGenerator.TONE_PROP_ACK, 120)
                                                } catch (e: Exception) {}
                                            }
                                            viewModel.toggleTaskCompletion(task)
                                            Toast.makeText(context, "Task Settled!", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF4CAF50),
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).testTag("settle_debt_button_${task.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Settle complete",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("SETTLE COMPLETE", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                    }
                                    
                                    // Push to today button
                                    Button(
                                        onClick = {
                                            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                            viewModel.rescheduleTask(task, todayStr)
                                            Toast.makeText(context, "Rescheduled to Today!", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFE05252),
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).testTag("push_debt_button_${task.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Schedule,
                                            contentDescription = "Push to today",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("PUSH TO TODAY", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StreakFlameDialog(
    onDismiss: () -> Unit,
    onViewStats: () -> Unit,
    viewModel: TaskViewModel
) {
    val streakState by viewModel.streakState.collectAsState()
    val allTasks by viewModel.allTasks.collectAsState()

    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val sdfDayName = SimpleDateFormat("EEE", Locale.getDefault())
    val sdfDayNum = SimpleDateFormat("d", Locale.getDefault())

    val last7Days = remember(allTasks) {
        val list = mutableListOf<Triple<String, String, String>>()
        val cal = Calendar.getInstance()
        for (i in 0..6) {
            list.add(
                Triple(
                    sdf.format(cal.time),
                    sdfDayName.format(cal.time).first().toString(),
                    sdfDayNum.format(cal.time)
                )
            )
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        list.reversed()
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("flame_streak_popup")
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val highlightColor = if (MaterialTheme.colorScheme.background.isLight()) SerenePrimary else SerenePrimaryDark
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = "Streak Flame",
                        tint = highlightColor,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "7-Day Flame History",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = "Complete at least 1 task daily to keep your streak glowing!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${streakState.currentStreak}",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Current Streak",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(32.dp)
                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${streakState.longestStreak}",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Longest Streak",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    last7Days.forEach { (dateStr, dayLetter, dayNum) ->
                        val isCompletedDay = allTasks.any { it.completed && it.date == dateStr }
                        val highlightColor = if (MaterialTheme.colorScheme.background.isLight()) SerenePrimary else SerenePrimaryDark

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = dayLetter,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )

                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isCompletedDay) highlightColor.copy(alpha = 0.15f)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = if (isCompletedDay) "Active streak day" else "Inactive streak day",
                                    tint = if (isCompletedDay) highlightColor else Color.Gray.copy(alpha = 0.4f),
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Text(
                                text = dayNum,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isCompletedDay) highlightColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (isCompletedDay) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onViewStats,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "View Detailed Stats",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Go",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun parseHour(timeStr: String): Int? {
    return try {
        val parts = timeStr.split(":")
        if (parts.isNotEmpty()) {
            parts[0].trim().toInt()
        } else {
            null
        }
    } catch (e: Exception) {
        null
    }
}

private fun formatHourLabel(hour: Int): String {
    return when {
        hour < 12 -> "$hour:00 AM"
        hour == 12 -> "12:00 PM"
        else -> "${hour - 12}:00 PM"
    }
}

private fun formatHour24(hour: Int): String {
    return String.format(Locale.US, "%02d:00", hour)
}

private fun formatHour24PlusOne(hour: Int): String {
    return String.format(Locale.US, "%02d:00", (hour + 1) % 24)
}

fun getActiveTaskForCurrentTime(tasks: List<Task>): Task? {
    val calendar = Calendar.getInstance()
    val currentMins = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
    
    return tasks.firstOrNull { task ->
        if (task.completed) return@firstOrNull false
        try {
            val startParts = task.timeStart.split(":")
            val endParts = task.timeEnd.split(":")
            if (startParts.size == 2 && endParts.size == 2) {
                val startMins = startParts[0].toInt() * 60 + startParts[1].toInt()
                val endMins = endParts[0].toInt() * 60 + endParts[1].toInt()
                currentMins in startMins..endMins
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }
}
