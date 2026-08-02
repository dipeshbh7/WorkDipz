package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SleepLog
import com.example.ui.theme.*
import com.example.ui.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SleepTrackerScreen(
    viewModel: TaskViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sleepLogs by viewModel.allSleepLogs.collectAsState()

    val isLight = MaterialTheme.colorScheme.background.isLight()
    val primaryColor = if (isLight) SerenePrimary else SerenePrimaryDark
    val secondaryColor = if (isLight) SereneSecondary else SereneSecondaryDark
    val tertiaryColor = if (isLight) SereneTertiary else SereneTertiaryDark
    val surfaceColor = MaterialTheme.colorScheme.surfaceVariant

    // Form inputs state
    val todayCalendar = Calendar.getInstance()
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    var selectedDate by remember { mutableStateOf(sdf.format(todayCalendar.time)) }

    // Went to bed state: default 22:30 (10:30 PM)
    var bedHour by remember { mutableStateOf(22) }
    var bedMinute by remember { mutableStateOf(30) }

    // Woke up state: default 06:30 (6:30 AM)
    var wakeHour by remember { mutableStateOf(6) }
    var wakeMinute by remember { mutableStateOf(30) }

    // Calculate duration in hours based on chosen times
    val computedDurationHours = remember(bedHour, bedMinute, wakeHour, wakeMinute) {
        val bedMins = bedHour * 60 + bedMinute
        val wakeMins = wakeHour * 60 + wakeMinute
        var diffMins = wakeMins - bedMins
        if (diffMins < 0) {
            diffMins += 24 * 60 // Crossed midnight
        }
        diffMins / 60.0
    }

    // Average sleep calculations
    val averageSleep = remember(sleepLogs) {
        if (sleepLogs.isEmpty()) 0.0 else sleepLogs.map { it.sleepDurationHours }.average()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .testTag("sleep_tracker_layout"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Sleep Logger Form Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = surfaceColor)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Log Last Night's Sleep",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Date Picker field
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .clickable {
                            val calendar = Calendar.getInstance()
                            DatePickerDialog(
                                context,
                                { _, year, month, dayOfMonth ->
                                    val newCal = Calendar.getInstance().apply {
                                        set(Calendar.YEAR, year)
                                        set(Calendar.MONTH, month)
                                        set(Calendar.DAY_OF_MONTH, dayOfMonth)
                                    }
                                    selectedDate = sdf.format(newCal.time)
                                },
                                calendar.get(Calendar.YEAR),
                                calendar.get(Calendar.MONTH),
                                calendar.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Date",
                            tint = primaryColor
                        )
                        Text(
                            text = "Sleep Log Date",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = selectedDate,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Went to Bed Time Picker
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .clickable {
                            TimePickerDialog(
                                context,
                                { _, h, m ->
                                    bedHour = h
                                    bedMinute = m
                                },
                                bedHour,
                                bedMinute,
                                false
                            ).show()
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bedtime,
                            contentDescription = "Bedtime",
                            tint = secondaryColor
                        )
                        Text(
                            text = "Time I Went to Bed",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = String.format(Locale.US, "%02d:%02d", bedHour, bedMinute),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Woke up Time Picker
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .clickable {
                            TimePickerDialog(
                                context,
                                { _, h, m ->
                                    wakeHour = h
                                    wakeMinute = m
                                },
                                wakeHour,
                                wakeMinute,
                                false
                            ).show()
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LightMode,
                            contentDescription = "Wake up time",
                            tint = tertiaryColor
                        )
                        Text(
                            text = "Time I Woke Up",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = String.format(Locale.US, "%02d:%02d", wakeHour, wakeMinute),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Automatic sleep duration display
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = primaryColor.copy(alpha = 0.12f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(primaryColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = "Duration",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column {
                                Text(
                                    text = "Calculated Sleep",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Duration",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Text(
                            text = String.format(Locale.US, "%.1f Hours", computedDurationHours),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                            color = primaryColor
                        )
                    }
                }

                // Save button
                Button(
                    onClick = {
                        val calendar = Calendar.getInstance()
                        val sdfWithTime = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                        
                        // Parse Bed timestamp
                        val bedDateStr = "$selectedDate ${String.format(Locale.US, "%02d:%02d", bedHour, bedMinute)}"
                        val bedDate = sdfWithTime.parse(bedDateStr) ?: Date()
                        var bedTimeMillis = bedDate.time
                        
                        // Parse Wake timestamp
                        val wakeDateStr = "$selectedDate ${String.format(Locale.US, "%02d:%02d", wakeHour, wakeMinute)}"
                        val wakeDate = sdfWithTime.parse(wakeDateStr) ?: Date()
                        var wakeTimeMillis = wakeDate.time
                        
                        // If wakeTime is before bedTime, it spans across midnight, so bedTime is on the previous day
                        if (wakeTimeMillis <= bedTimeMillis) {
                            val c = Calendar.getInstance().apply {
                                time = bedDate
                                add(Calendar.DAY_OF_YEAR, -1)
                            }
                            bedTimeMillis = c.timeInMillis
                        }

                        val newLog = SleepLog(
                            sleepDate = selectedDate,
                            bedTime = bedTimeMillis,
                            wakeTime = wakeTimeMillis,
                            sleepDurationHours = computedDurationHours
                        )
                        viewModel.logSleep(newLog)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("log_sleep_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = "Log", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Log Sleep Record", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }

        // Summary Insights Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = surfaceColor)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Circular Sleep quality ring comparing average to target 8 hours
                Box(
                    modifier = Modifier.size(80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val progress = (averageSleep / 8.0).coerceIn(0.0, 1.0).toFloat()
                    CircularProgressIndicator(
                        progress = progress,
                        modifier = Modifier.fillMaxSize(),
                        color = secondaryColor,
                        strokeWidth = 10.dp,
                        trackColor = MaterialTheme.colorScheme.background
                    )
                    Icon(
                        imageVector = Icons.Default.NightsStay,
                        contentDescription = "Sleep quality",
                        tint = secondaryColor,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Sleep Consistency",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = String.format(Locale.US, "Your average sleep is %.1f hours per night. Recommended is 8.0 hours.", averageSleep),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 20.sp
                    )
                }
            }
        }

        // 7 Day History Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = surfaceColor)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Sleep Log History (Last 7 Days)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (sleepLogs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No sleep logs recorded yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                } else {
                    sleepLogs.take(7).forEach { log ->
                        val displayBedTime = remember(log.bedTime) {
                            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(log.bedTime))
                        }
                        val displayWakeTime = remember(log.wakeTime) {
                            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(log.wakeTime))
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = log.sleepDate,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "$displayBedTime to $displayWakeTime",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(secondaryColor.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = String.format(Locale.US, "%.1f hrs", log.sleepDurationHours),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = secondaryColor
                                    )
                                }

                                IconButton(
                                    onClick = { viewModel.deleteSleepLog(log) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f))
                    }
                }
            }
        }
    }
}
