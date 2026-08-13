package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.example.data.entity.HabitEntity
import com.example.ui.components.HabitCategoryIcon
import com.example.ui.theme.WorkDipzBg
import com.example.ui.theme.WorkDipzCardMuted
import com.example.ui.theme.WorkDipzCardSurface
import com.example.ui.theme.WorkDipzDarkPill
import com.example.ui.theme.WorkDipzOrange
import com.example.ui.theme.WorkDipzTextPrimary
import com.example.ui.theme.WorkDipzTextSecondary

@Composable
fun HabitsScreen(
    habits: List<HabitEntity>,
    onHabitClick: (HabitEntity) -> Unit,
    onTogglePause: (HabitEntity) -> Unit,
    onAddHabitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf("All") } // "All", "Active", "Paused"

    val activeCount = habits.count { !it.isPaused }
    val pausedCount = habits.count { it.isPaused }

    val filteredHabits = habits.filter { habit ->
        when (selectedFilter) {
            "Active" -> !habit.isPaused
            "Paused" -> habit.isPaused
            else -> true
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WorkDipzBg)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp, top = 20.dp, start = 20.dp, end = 20.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "My Routines",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp
                            ),
                            color = WorkDipzTextPrimary
                        )
                        Text(
                            text = "$activeCount active • $pausedCount paused",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                            color = WorkDipzTextSecondary,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Filter pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All", "Active", "Paused").forEach { filterName ->
                        val isSelected = selectedFilter == filterName
                        val count = when (filterName) {
                            "Active" -> activeCount
                            "Paused" -> pausedCount
                            else -> habits.size
                        }

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isSelected) WorkDipzDarkPill else WorkDipzCardSurface)
                                .clickable { selectedFilter = filterName }
                                .padding(horizontal = 18.dp, vertical = 8.dp)
                                .testTag("filter_$filterName"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$filterName ($count)",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                ),
                                color = if (isSelected) Color.White else WorkDipzTextPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }

            if (filteredHabits.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = WorkDipzCardSurface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(WorkDipzBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (selectedFilter == "Paused") Icons.Default.Schedule else Icons.Default.CheckCircleOutline,
                                    contentDescription = "Empty",
                                    tint = WorkDipzOrange,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = when (selectedFilter) {
                                    "Active" -> "No active routines"
                                    "Paused" -> "No paused routines"
                                    else -> "No routines set up yet"
                                },
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = WorkDipzTextPrimary
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = when (selectedFilter) {
                                    "Active" -> "All your routines are currently paused."
                                    "Paused" -> "You don't have any paused habits."
                                    else -> "Tap '+' below to add your first habit routine!"
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                color = WorkDipzTextSecondary
                            )
                        }
                    }
                }
            } else {
                items(filteredHabits, key = { it.id }) { habit ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable { onHabitClick(habit) }
                            .testTag("manage_habit_${habit.id}"),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = WorkDipzCardSurface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HabitCategoryIcon(
                                category = habit.category,
                                iconName = habit.iconName,
                                size = 48.dp,
                                iconSize = 24.dp
                            )

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = habit.name,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        ),
                                        color = WorkDipzTextPrimary,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )

                                    if (habit.isPaused) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(WorkDipzCardMuted)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "PAUSED",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = WorkDipzTextSecondary
                                            )
                                        }
                                    }
                                }

                                val detailSubtext = buildString {
                                    append(habit.category)
                                    append(" • ")
                                    append("${habit.targetValue} ${habit.targetUnit}")
                                    if (habit.durationMinutes > 0) {
                                        append(" • ${habit.durationMinutes} min")
                                    }
                                }

                                Text(
                                    text = detailSubtext,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                    color = WorkDipzTextSecondary,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }

                            IconButton(
                                onClick = { onTogglePause(habit) },
                                modifier = Modifier.testTag("pause_toggle_${habit.id}")
                            ) {
                                Icon(
                                    imageVector = if (habit.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                    contentDescription = if (habit.isPaused) "Resume" else "Pause",
                                    tint = if (habit.isPaused) WorkDipzOrange else WorkDipzTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddHabitClick,
            containerColor = WorkDipzDarkPill,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 80.dp, end = 20.dp)
                .size(58.dp)
                .testTag("habits_screen_fab")
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Habit",
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

