package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Task
import com.example.ui.theme.*
import com.example.ui.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ProductivityReportScreen(
    viewModel: TaskViewModel,
    modifier: Modifier = Modifier
) {
    val allTasks by viewModel.allTasks.collectAsState()
    var isWeeklySelected by remember { mutableStateOf(true) }

    val isLight = MaterialTheme.colorScheme.background.isLight()
    val primaryColor = if (isLight) SerenePrimary else SerenePrimaryDark
    val accentColor = if (isLight) SereneSecondary else SereneSecondaryDark
    val surfaceColor = MaterialTheme.colorScheme.surfaceVariant

    // Calculate dates and counts
    val reportData = remember(allTasks, isWeeklySelected) {
        val daysCount = if (isWeeklySelected) 7 else 30
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val labelSdf = if (isWeeklySelected) {
            SimpleDateFormat("EEE", Locale.getDefault()) // "Mon", "Tue"
        } else {
            SimpleDateFormat("MM/dd", Locale.getDefault())
        }

        val list = mutableListOf<ProductivityDataPoint>()
        val calendar = Calendar.getInstance()
        // Start from today and go back
        calendar.add(Calendar.DAY_OF_YEAR, -(daysCount - 1))

        for (i in 0 until daysCount) {
            val dateStr = sdf.format(calendar.time)
            val label = labelSdf.format(calendar.time)
            val completedCount = allTasks.count { it.completed && it.date == dateStr }
            list.add(ProductivityDataPoint(dateStr, label, completedCount))
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        list
    }

    val totalCompleted = remember(reportData) { reportData.sumOf { it.count } }
    val averageCompleted = remember(reportData) {
        if (reportData.isEmpty()) 0.0 else totalCompleted.toDouble() / reportData.size
    }
    val peakDataPoint = remember(reportData) {
        reportData.maxByOrNull { it.count }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .testTag("productivity_report_layout"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Toggle Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isWeeklySelected) primaryColor else Color.Transparent)
                    .clickable { isWeeklySelected = true }
                    .padding(vertical = 10.dp)
                    .testTag("weekly_report_tab"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Weekly Report",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isWeeklySelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (!isWeeklySelected) primaryColor else Color.Transparent)
                    .clickable { isWeeklySelected = false }
                    .padding(vertical = 10.dp)
                    .testTag("monthly_report_tab"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Monthly Report",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (!isWeeklySelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Stats summary cards row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = surfaceColor)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Completed",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$totalCompleted",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                        color = primaryColor
                    )
                    Text(
                        text = "Total tasks",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = surfaceColor)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Daily Average",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = String.format(Locale.US, "%.1f", averageCompleted),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                        color = accentColor
                    )
                    Text(
                        text = "Tasks/day",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        }

        // Main Line Graph Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = surfaceColor)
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = "Trend Icon",
                            tint = primaryColor
                        )
                        Text(
                            text = "Productivity Trend",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (peakDataPoint != null && peakDataPoint.count > 0) {
                        Text(
                            text = "Peak: ${peakDataPoint.count} (${peakDataPoint.label})",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Beautiful Line Graph Custom Canvas drawing
                ProductivityLineGraph(
                    dataPoints = reportData,
                    lineColor = primaryColor,
                    fillColor = primaryColor.copy(alpha = 0.15f),
                    gridColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f),
                    textColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
            }
        }

        // Recent completions list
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
                    text = "Historical Completion Feed",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                val completedTasksList = remember(allTasks) {
                    allTasks.filter { it.completed }.sortedByDescending { it.completionTimestamp ?: 0L }
                }

                if (completedTasksList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No tasks completed yet. Go check some off!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    completedTasksList.take(6).forEach { task ->
                        val formattedTime = remember(task.completionTimestamp) {
                            if (task.completionTimestamp != null) {
                                SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(task.completionTimestamp))
                            } else {
                                task.date
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = formattedTime,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }

                            val taskColor = when (task.color) {
                                "coral" -> if (isLight) SerenePrimary else SerenePrimaryDark
                                "blue" -> if (isLight) SereneSecondary else SereneSecondaryDark
                                else -> if (isLight) SereneTertiary else SereneTertiaryDark
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(taskColor.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = task.color.replaceFirstChar { it.titlecase() },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = taskColor
                                )
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f))
                    }
                }
            }
        }
    }
}

@Composable
fun ProductivityLineGraph(
    dataPoints: List<ProductivityDataPoint>,
    lineColor: Color,
    fillColor: Color,
    gridColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        val labelPadding = 24.dp.toPx()
        val graphHeight = height - labelPadding - 16.dp.toPx()
        val graphWidth = width - 16.dp.toPx()

        if (dataPoints.isEmpty()) return@Canvas

        val maxCount = dataPoints.maxOf { it.count }.coerceAtLeast(3)
        val horizontalStep = graphWidth / (dataPoints.size - 1).coerceAtLeast(1)

        // 1. Draw horizontal grid lines and Y-axis labels
        val gridLines = 4
        val gridStepVal = maxCount / gridLines.toFloat()
        val gridStepPx = graphHeight / gridLines

        for (i in 0..gridLines) {
            val y = graphHeight - (i * gridStepPx)
            // Grid Line
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(width, y),
                strokeWidth = 1.dp.toPx()
            )
            // Grid Value Text
            val gridVal = (i * gridStepVal).toInt()
            drawContext.canvas.nativeCanvas.drawText(
                "$gridVal",
                8.dp.toPx(),
                y - 4.dp.toPx(),
                android.graphics.Paint().apply {
                    color = textColor.toArgb()
                    textSize = 10.sp.toPx()
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                }
            )
        }

        // 2. Compute path points
        val points = dataPoints.mapIndexed { index, dataPoint ->
            val x = index * horizontalStep
            val yFraction = dataPoint.count.toFloat() / maxCount.toFloat()
            val y = graphHeight - (yFraction * graphHeight)
            Offset(x, y)
        }

        // 3. Draw gradient background path under the line
        if (points.size > 1) {
            val fillPath = Path().apply {
                moveTo(points.first().x, graphHeight)
                points.forEach { lineTo(it.x, it.y) }
                lineTo(points.last().x, graphHeight)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(fillColor, Color.Transparent),
                    startY = 0f,
                    endY = graphHeight
                )
            )
        }

        // 4. Draw the main trend line
        if (points.size > 1) {
            val strokePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    lineTo(points[i].x, points[i].y)
                }
            }
            drawPath(
                path = strokePath,
                color = lineColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        // 5. Draw data point dots & X-axis labels
        val maxLabelCount = if (dataPoints.size > 7) 6 else dataPoints.size
        val labelInterval = (dataPoints.size / maxLabelCount).coerceAtLeast(1)

        dataPoints.forEachIndexed { index, dataPoint ->
            val point = points[index]

            // Draw dot on the line
            drawCircle(
                color = lineColor,
                radius = 4.dp.toPx(),
                center = point
            )
            drawCircle(
                color = Color.White,
                radius = 2.dp.toPx(),
                center = point
            )

            // Draw label at index intervals to prevent text overlapping
            if (index % labelInterval == 0 || index == dataPoints.lastIndex) {
                drawContext.canvas.nativeCanvas.drawText(
                    dataPoint.label,
                    point.x,
                    height - 4.dp.toPx(),
                    android.graphics.Paint().apply {
                        color = textColor.toArgb()
                        textSize = 10.sp.toPx()
                        textAlign = android.graphics.Paint.Align.CENTER
                        typeface = android.graphics.Typeface.DEFAULT_BOLD
                    }
                )
            }
        }
    }
}

data class ProductivityDataPoint(
    val date: String,
    val label: String,
    val count: Int
)
