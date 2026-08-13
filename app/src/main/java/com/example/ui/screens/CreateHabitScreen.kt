package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.ui.components.DaysOfWeekSelector
import com.example.ui.theme.WorkDipzBg
import com.example.ui.theme.WorkDipzDarkPill
import com.example.ui.theme.WorkDipzOrange
import com.example.ui.theme.WorkDipzTextPrimary
import com.example.ui.theme.WorkDipzTextSecondary

val categories = listOf("Health", "Mindfulness", "Fitness", "Study", "Work", "Personal")
val timeOptions = listOf("07:00", "08:00", "09:00", "12:00", "18:00", "20:00")
val durationOptions = listOf(5, 10, 15, 20, 30, 45, 60)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateHabitScreen(
    onCloseClick: () -> Unit,
    onSaveHabit: (
        name: String,
        category: String,
        iconName: String,
        targetValue: Int,
        targetUnit: String,
        durationMinutes: Int,
        repeatDays: List<Int>,
        reminderEnabled: Boolean,
        reminderTime: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var habitName by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Health") }
    var targetValueText by remember { mutableStateOf("10") }
    var targetUnit by remember { mutableStateOf("min") }
    var selectedDuration by remember { mutableStateOf(10) }
    var selectedDays by remember { mutableStateOf(listOf(1, 2, 3, 4, 5, 6, 7)) }
    var reminderEnabled by remember { mutableStateOf(true) }
    var selectedReminderTime by remember { mutableStateOf("08:00") }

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
            // Header: New habit & Close button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "New habit",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp
                    ),
                    color = WorkDipzTextPrimary
                )

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable { onCloseClick() }
                        .testTag("close_create_habit"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = WorkDipzTextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Playful Calendar Graphic Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFE2ECBE)),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = Color(0xFF5E7D22),
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Build a New Routine",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            ),
                            color = Color(0xFF384D13)
                        )
                        Text(
                            text = "Small steps every day lead to great results.",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = Color(0xFF5E7D22)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Name your habit
            Text(
                text = "Name your habit",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                color = WorkDipzTextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = habitName,
                onValueChange = { habitName = it },
                placeholder = { Text("e.g. Morning Meditation", color = WorkDipzTextSecondary) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("habit_name_input"),
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = WorkDipzOrange,
                    unfocusedBorderColor = Color(0xFFE5DFD5)
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Category Picker
            Text(
                text = "Category",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                color = WorkDipzTextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val isSelected = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) WorkDipzDarkPill else Color.White)
                            .border(
                                1.dp,
                                if (isSelected) WorkDipzDarkPill else Color(0xFFE5DFD5),
                                CircleShape
                            )
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("category_$cat"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cat,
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

            // Set a goal section
            Text(
                text = "Set a goal",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                color = WorkDipzTextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Goal Amount Field
                OutlinedTextField(
                    value = targetValueText,
                    onValueChange = { targetValueText = it.filter { char -> char.isDigit() } },
                    label = { Text("Target Amount") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("target_amount_input"),
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = WorkDipzOrange,
                        unfocusedBorderColor = Color(0xFFE5DFD5)
                    ),
                    singleLine = true
                )

                // Goal Unit Field
                OutlinedTextField(
                    value = targetUnit,
                    onValueChange = { targetUnit = it },
                    label = { Text("Unit (min/glasses)") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("target_unit_input"),
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = WorkDipzOrange,
                        unfocusedBorderColor = Color(0xFFE5DFD5)
                    ),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Duration selector
            Text(
                text = "Duration per session",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                color = WorkDipzTextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                durationOptions.forEach { dur ->
                    val isSelected = selectedDuration == dur
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) WorkDipzOrange else Color.White)
                            .border(
                                1.dp,
                                if (isSelected) WorkDipzOrange else Color(0xFFE5DFD5),
                                CircleShape
                            )
                            .clickable { selectedDuration = dur }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$dur min",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = if (isSelected) Color.White else WorkDipzTextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Repeat days
            Text(
                text = "Repeat days",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                color = WorkDipzTextPrimary
            )

            DaysOfWeekSelector(
                selectedDayNumbers = selectedDays,
                onToggleDay = { dayNum ->
                    selectedDays = if (selectedDays.contains(dayNum)) {
                        if (selectedDays.size > 1) selectedDays - dayNum else selectedDays
                    } else {
                        selectedDays + dayNum
                    }
                }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Get reminders toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Get reminders",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = WorkDipzTextPrimary
                )

                Switch(
                    checked = reminderEnabled,
                    onCheckedChange = { reminderEnabled = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = WorkDipzOrange
                    ),
                    modifier = Modifier.testTag("reminder_toggle")
                )
            }

            if (reminderEnabled) {
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    timeOptions.forEach { timeStr ->
                        val isSelected = selectedReminderTime == timeStr
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isSelected) WorkDipzDarkPill else Color.White)
                                .border(
                                    1.dp,
                                    if (isSelected) WorkDipzDarkPill else Color(0xFFE5DFD5),
                                    CircleShape
                                )
                                .clickable { selectedReminderTime = timeStr }
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = timeStr,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ),
                                color = if (isSelected) Color.White else WorkDipzTextPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Save Habit Button
            Button(
                onClick = {
                    val finalName = if (habitName.isBlank()) "New Habit" else habitName
                    val targetVal = targetValueText.toIntOrNull() ?: 1
                    val icon = when (selectedCategory) {
                        "Health" -> "water"
                        "Mindfulness" -> "meditate"
                        "Fitness" -> "stretch"
                        "Study" -> "book"
                        "Work" -> "work"
                        else -> "personal"
                    }
                    onSaveHabit(
                        finalName,
                        selectedCategory,
                        icon,
                        targetVal,
                        targetUnit,
                        selectedDuration,
                        selectedDays,
                        reminderEnabled,
                        selectedReminderTime
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("save_habit_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = WorkDipzOrange,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Save Habit",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
