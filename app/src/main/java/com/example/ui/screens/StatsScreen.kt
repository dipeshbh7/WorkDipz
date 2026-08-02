package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StreakState
import com.example.data.model.Task
import com.example.ui.theme.*
import com.example.ui.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    viewModel: TaskViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allTasks by viewModel.allTasks.collectAsState()
    val streakState by viewModel.streakState.collectAsState()

    var isWeeklySelected by remember { mutableStateOf(true) }
    var currentSection by remember { mutableStateOf("Streaks") }

    // Set theme-aware primary, secondary, and tertiary colors
    val isLight = MaterialTheme.colorScheme.background.isLight()
    val coralColor = if (isLight) SerenePrimary else SerenePrimaryDark
    val blueColor = if (isLight) SereneSecondary else SereneSecondaryDark
    val greenColor = if (isLight) SereneTertiary else SereneTertiaryDark

    // Helper calendars
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    // Weekly calculations: Mon-Sun of current week
    val currentWeekDates = remember(allTasks) {
        val calendar = Calendar.getInstance()
        calendar.firstDayOfWeek = Calendar.MONDAY
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        val list = mutableListOf<String>()
        for (i in 0..6) {
            list.add(sdf.format(calendar.time))
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        list
    }

    // Monthly calculations: Past 28 days grouped in 4 weeks
    val monthlyWeeksDates = remember(allTasks) {
        val list = mutableListOf<List<String>>()
        val calendar = Calendar.getInstance()
        // End of range is today. Go back 27 days to get 28 days total.
        calendar.add(Calendar.DAY_OF_YEAR, -27)
        for (w in 0..3) {
            val weekDates = mutableListOf<String>()
            for (d in 0..6) {
                weekDates.add(sdf.format(calendar.time))
                calendar.add(Calendar.DAY_OF_YEAR, 1)
            }
            list.add(weekDates)
        }
        list
    }

    // Task completions per day/week
    val completedCounts = remember(allTasks, isWeeklySelected, currentWeekDates, monthlyWeeksDates) {
        if (isWeeklySelected) {
            currentWeekDates.map { dateStr ->
                allTasks.count { it.completed && it.date == dateStr }
            }
        } else {
            monthlyWeeksDates.map { weekList ->
                allTasks.count { it.completed && weekList.contains(it.date) }
            }
        }
    }

    val barLabels = if (isWeeklySelected) {
        listOf("M", "T", "W", "T", "F", "S", "S")
    } else {
        listOf("Week 1", "Week 2", "Week 3", "Week 4")
    }

    // Average Completed count
    val averageCompleted = remember(completedCounts) {
        if (completedCounts.isEmpty()) 0.0 else completedCounts.average()
    }

    // Total completed vs total scheduled tasks in the range
    val completionStats = remember(allTasks, isWeeklySelected, currentWeekDates, monthlyWeeksDates) {
        val rangeDates = if (isWeeklySelected) {
            currentWeekDates
        } else {
            monthlyWeeksDates.flatten()
        }
        val scheduledTasks = allTasks.filter { rangeDates.contains(it.date) }
        val totalScheduled = scheduledTasks.size
        val totalCompleted = scheduledTasks.count { it.completed }
        val rate = if (totalScheduled == 0) 0 else ((totalCompleted.toFloat() / totalScheduled.toFloat()) * 100).toInt()
        Pair(totalCompleted, rate)
    }

    // Category breakdown counts
    val categoryCounts = remember(allTasks, isWeeklySelected, currentWeekDates, monthlyWeeksDates) {
        val rangeDates = if (isWeeklySelected) {
            currentWeekDates
        } else {
            monthlyWeeksDates.flatten()
        }
        val tasksInRange = allTasks.filter { rangeDates.contains(it.date) && it.completed }
        val coralCount = tasksInRange.count { it.color == "coral" }
        val blueCount = tasksInRange.count { it.color == "blue" }
        val greenCount = tasksInRange.count { it.color == "green" }
        listOf(
            Triple("Morning Focus", coralCount, coralColor),
            Triple("Deep Work", blueCount, blueColor),
            Triple("Mindfulness/Other", greenCount, greenColor)
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("stats_screen_layout"),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Timeline",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = "YourHabits",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Weekly / Monthly Toggle Pills
                if (currentSection == "Streaks") {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isWeeklySelected) coralColor else Color.Transparent)
                                .clickable { isWeeklySelected = true }
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Weekly",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isWeeklySelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (!isWeeklySelected) coralColor else Color.Transparent)
                                .clickable { isWeeklySelected = false }
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Monthly",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (!isWeeklySelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Main Section Selector Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf(
                    Triple("Streaks", Icons.Default.LocalFireDepartment, "Streaks"),
                    Triple("Productivity", Icons.Default.ShowChart, "Productivity"),
                    Triple("Sleep", Icons.Default.NightsStay, "Sleep")
                ).forEach { (label, icon, tabName) ->
                    val isSelected = currentSection == tabName
                    val tabColor = if (isSelected) coralColor else MaterialTheme.colorScheme.surfaceVariant
                    val contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(tabColor)
                            .clickable { currentSection = tabName }
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = contentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = contentColor,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Dynamic Content Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (currentSection) {
                    "Streaks" -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // 1. Streak Card
                            Card(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(CircleShape)
                                                .background(coralColor.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.LocalFireDepartment,
                                                contentDescription = "Streak Flame",
                                                tint = coralColor,
                                                modifier = Modifier.size(32.dp)
                                            )
                                        }

                                        Column {
                                            Row(
                                                verticalAlignment = Alignment.Bottom,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = "${streakState.currentStreak}",
                                                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 36.sp),
                                                    fontWeight = FontWeight.Black,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "DAY STREAK",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(bottom = 6.dp)
                                                )
                                            }
                                            Text(
                                                text = "Longest streak: ${streakState.longestStreak} days",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "More details",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // 2. Tasks Completed Graph Card
                            Card(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Tasks Completed",
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(MaterialTheme.colorScheme.surface)
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = String.format(Locale.US, "Average: %.1f", averageCompleted),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    // Custom Bar Chart representing Real Historical completed counts
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(160.dp)
                                            .padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Bottom
                                    ) {
                                        val maxCount = completedCounts.maxOrNull()?.coerceAtLeast(1) ?: 1
                                        completedCounts.forEachIndexed { idx, count ->
                                            val label = barLabels[idx]
                                            val barFraction = count.toFloat() / maxCount.toFloat()

                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = if (count > 0) "$count" else "0",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (count > 0) coralColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                                    fontWeight = FontWeight.Bold
                                                )

                                                Box(
                                                    modifier = Modifier
                                                        .width(16.dp)
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(MaterialTheme.colorScheme.background)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .fillMaxHeight(barFraction.coerceIn(0.05f, 1f))
                                                            .align(Alignment.BottomCenter)
                                                            .clip(RoundedCornerShape(4.dp))
                                                            .background(coralColor)
                                                    )
                                                }

                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    fontWeight = FontWeight.Bold,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // 3. Completion Rate Ring Card
                            Card(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                                ) {
                                    // Custom Circular Ring Progress Component
                                    Box(
                                        modifier = Modifier.size(96.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val targetProgress = completionStats.second / 100f
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            // Background ring
                                            drawCircle(
                                                color = Color.LightGray.copy(alpha = 0.3f),
                                                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                                            )
                                            // Active arc (starting from top, i.e., -90 degrees)
                                            drawArc(
                                                color = coralColor,
                                                startAngle = -90f,
                                                sweepAngle = 360f * targetProgress,
                                                useCenter = false,
                                                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                                            )
                                        }

                                        Text(
                                            text = "${completionStats.second}%",
                                            style = MaterialTheme.typography.headlineMedium.copy(
                                                fontWeight = FontWeight.Black,
                                                fontSize = 20.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    // Info Details column
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "Completion Rate",
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        val rangeLabel = if (isWeeklySelected) "this week" else "this month"
                                        Text(
                                            text = "You've finished ${completionStats.first} tasks $rangeLabel. Keep focused!",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            lineHeight = 20.sp
                                        )
                                    }
                                }
                            }

                            // 4. Category Breakdown Card
                            Card(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Text(
                                        text = "Category Breakdown",
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        categoryCounts.forEach { (catName, catCount, catColor) ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(16.dp)
                                                            .clip(CircleShape)
                                                            .background(catColor)
                                                    )

                                                    Text(
                                                        text = catName,
                                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }

                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(CircleShape)
                                                        .background(MaterialTheme.colorScheme.background),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "$catCount",
                                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                    "Productivity" -> {
                        ProductivityReportScreen(viewModel = viewModel)
                    }
                    "Sleep" -> {
                        SleepTrackerScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
