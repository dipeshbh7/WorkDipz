package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.HabitCompletionEntity
import com.example.ui.components.HabitCategoryIcon
import com.example.ui.theme.WorkDipzBg
import com.example.ui.theme.WorkDipzCardSurface
import com.example.ui.theme.WorkDipzDarkPill
import com.example.ui.theme.WorkDipzOrange
import com.example.ui.theme.WorkDipzTextPrimary
import com.example.ui.theme.WorkDipzTextSecondary
import com.example.ui.viewmodel.HabitWithStats
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun HabitDetailScreen(
    habitWithStats: HabitWithStats,
    allCompletions: List<HabitCompletionEntity>,
    onBackClick: () -> Unit,
    onTogglePause: () -> Unit,
    onDeleteHabit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    val habit = habitWithStats.habit
    val habitCompletions = allCompletions.filter { it.habitId == habit.id }.map { it.date }.toSet()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WorkDipzBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("detail_back_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = WorkDipzTextPrimary
                    )
                }

                Row {
                    IconButton(
                        onClick = onTogglePause,
                        modifier = Modifier.testTag("detail_pause_button")
                    ) {
                        Icon(
                            imageVector = if (habit.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = if (habit.isPaused) "Resume" else "Pause",
                            tint = WorkDipzTextPrimary
                        )
                    }

                    IconButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.testTag("detail_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = Color(0xFFC0522B)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Habit Hero Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                HabitCategoryIcon(
                    category = habit.category,
                    iconName = habit.iconName,
                    size = 64.dp,
                    iconSize = 32.dp
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = habit.name,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        ),
                        color = WorkDipzTextPrimary
                    )

                    Text(
                        text = "${habit.category} • ${if (habit.isPaused) "Paused" else "Active"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WorkDipzTextSecondary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Stats Grid Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Current Streak",
                    value = "${habitWithStats.currentStreak} Days",
                    color = WorkDipzOrange,
                    modifier = Modifier.weight(1f)
                )

                StatCard(
                    title = "Best Streak",
                    value = "${habitWithStats.bestStreak} Days",
                    color = WorkDipzDarkPill,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Completion Rate",
                    value = "${habitWithStats.completionRate}%",
                    color = Color(0xFF5E7D22),
                    modifier = Modifier.weight(1f)
                )

                StatCard(
                    title = "Goal / Target",
                    value = "${habit.targetValue} ${habit.targetUnit}",
                    color = Color(0xFF5B40C2),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Last 7 Days History Row
            Text(
                text = "Last 7 Days History",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                ),
                color = WorkDipzTextPrimary
            )

            Spacer(modifier = Modifier.height(10.dp))

            val today = LocalDate.now()
            val past7Days = (6 downTo 0).map { today.minusDays(it.toLong()) }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                past7Days.forEach { date ->
                    val dateIso = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
                    val isDone = habitCompletions.contains(dateIso)
                    val dayAbbrev = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(2)

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = dayAbbrev,
                            style = MaterialTheme.typography.labelMedium,
                            color = WorkDipzTextSecondary,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )

                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (isDone) WorkDipzOrange else Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isDone) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Done",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Text(
                                    text = "${date.dayOfMonth}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = WorkDipzTextSecondary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Reminder & Schedule info
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = WorkDipzCardSurface)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Schedule Details",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ),
                        color = WorkDipzTextPrimary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = WorkDipzOrange,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (habit.reminderEnabled) "Reminder set at ${habit.reminderTime}" else "Reminders disabled",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WorkDipzTextPrimary
                        )
                    }

                    if (habit.durationMinutes > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = WorkDipzOrange,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Duration: ${habit.durationMinutes} minutes per session",
                                style = MaterialTheme.typography.bodyMedium,
                                color = WorkDipzTextPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }

        // Delete Confirmation Dialog
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Delete Habit?") },
                text = { Text("Are you sure you want to delete '${habit.name}'? All history and streak records will be removed.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDeleteDialog = false
                            onDeleteHabit()
                        },
                        modifier = Modifier.testTag("confirm_delete_button")
                    ) {
                        Text("Delete", color = Color(0xFFC0522B), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancel", color = WorkDipzTextPrimary)
                    }
                }
            )
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = WorkDipzCardSurface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = WorkDipzTextSecondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                ),
                color = color,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
