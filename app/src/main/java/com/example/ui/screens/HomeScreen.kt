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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.HabitCardItem
import com.example.ui.components.HeaderGreeting
import com.example.ui.components.ReminderCard
import com.example.ui.components.WeeklyDateSelector
import com.example.ui.theme.WorkDipzBg
import com.example.ui.theme.WorkDipzDarkPill
import com.example.ui.theme.WorkDipzOrange
import com.example.ui.theme.WorkDipzTextPrimary
import com.example.ui.theme.WorkDipzTextSecondary
import com.example.ui.viewmodel.HabitWithStats
import java.time.LocalDate


@Composable
fun HomeScreen(
    userName: String,
    selectedDate: LocalDate,
    habitsWithStats: List<HabitWithStats>,
    reminderConfigured: Boolean,
    onDateSelected: (LocalDate) -> Unit,
    onToggleCompletion: (Long, Boolean) -> Unit,
    onHabitClick: (HabitWithStats) -> Unit,
    onAddHabitClick: () -> Unit,
    onAvatarClick: () -> Unit,
    onSetReminderClick: () -> Unit,
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WorkDipzBg)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // Header Greeting
            item {
                HeaderGreeting(
                    userName = userName,
                    selectedDate = selectedDate,
                    onAvatarClick = onAvatarClick
                )
            }

            // Weekly Date Selector
            item {
                WeeklyDateSelector(
                    selectedDate = selectedDate,
                    onDateSelected = onDateSelected
                )
            }

            // Contextual Reminder Card
            item {
                ReminderCard(
                    isConfigured = reminderConfigured,
                    onSetReminderClick = onSetReminderClick
                )
            }

            // Today's Routine Section Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Today's routine",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = WorkDipzTextPrimary
                    )

                    Text(
                        text = "See all",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = WorkDipzOrange,
                        modifier = Modifier
                            .clickable { onSeeAllClick() }
                            .padding(4.dp)
                            .testTag("see_all_button")
                    )
                }
            }

            // Habit Cards or Empty State
            if (habitsWithStats.isEmpty()) {
                item {
                    EmptyHabitsCard(onAddHabitClick = onAddHabitClick)
                }
            } else {
                itemsIndexed(habitsWithStats) { index, item ->
                    HabitCardItem(
                        item = item,
                        isFirst = index == 0,
                        isLast = index == habitsWithStats.size - 1,
                        onToggleCompletion = {
                            onToggleCompletion(item.habit.id, !item.isCompletedToday)
                        },
                        onHabitClick = { onHabitClick(item) }
                    )
                }
            }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = onAddHabitClick,
            containerColor = WorkDipzDarkPill,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 80.dp, end = 20.dp)
                .size(58.dp)
                .testTag("add_habit_fab")
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Habit",
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
fun EmptyHabitsCard(
    onAddHabitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 20.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.AddCircleOutline,
                contentDescription = null,
                tint = WorkDipzOrange,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Nothing planned yet",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                ),
                color = WorkDipzTextPrimary
            )
            Text(
                text = "Start with one small habit and build from there.",
                style = MaterialTheme.typography.bodyMedium,
                color = WorkDipzTextSecondary,
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(WorkDipzOrange)
                    .clickable { onAddHabitClick() }
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Create your first habit",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = Color.White
                )
            }
        }
    }
}
