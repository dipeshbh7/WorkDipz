package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.WorkDipzCardMuted
import com.example.ui.theme.WorkDipzCardSurface
import com.example.ui.theme.WorkDipzOrange
import com.example.ui.theme.WorkDipzTextPrimary
import com.example.ui.theme.WorkDipzTextSecondary
import com.example.ui.viewmodel.HabitWithStats

@Composable
fun HabitCardItem(
    item: HabitWithStats,
    isFirst: Boolean,
    isLast: Boolean,
    onToggleCompletion: () -> Unit,
    onHabitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Vertical Timeline node on left
        Box(
            modifier = Modifier
                .width(28.dp)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            // Dotted vertical line
            Canvas(modifier = Modifier.fillMaxHeight()) {
                val startY = if (isFirst) size.height / 2 else 0f
                val endY = if (isLast) size.height / 2 else size.height
                drawLine(
                    color = Color(0xFFD6CFC4),
                    start = Offset(size.width / 2, startY),
                    end = Offset(size.width / 2, endY),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                )
            }

            val checkBg by animateColorAsState(
                targetValue = if (item.isCompletedToday) WorkDipzOrange else Color.Transparent,
                label = "checkBg"
            )

            // Timeline Node Button
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(checkBg)
                    .border(
                        width = 2.dp,
                        color = if (item.isCompletedToday) WorkDipzOrange else Color(0xFFB5ACA1),
                        shape = CircleShape
                    )
                    .clickable { onToggleCompletion() }
                    .testTag("habit_check_${item.habit.id}"),
                contentAlignment = Alignment.Center
            ) {
                if (item.isCompletedToday) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Completed",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Main Habit Card
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(WorkDipzCardSurface)
                .clickable { onHabitClick() }
                .padding(14.dp)
                .testTag("habit_card_${item.habit.id}")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category Icon
                HabitCategoryIcon(
                    category = item.habit.category,
                    iconName = item.habit.iconName,
                    size = 46.dp,
                    iconSize = 24.dp
                )

                Spacer(modifier = Modifier.width(12.dp))

                // Name & Streak
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.habit.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ),
                        color = WorkDipzTextPrimary
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        if (item.currentStreak > 0) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = "Streak Flame",
                                tint = WorkDipzOrange,
                                modifier = Modifier
                                    .size(15.dp)
                                    .padding(end = 2.dp)
                            )
                            Text(
                                text = "${item.currentStreak} day${if (item.currentStreak > 1) "s" else ""} streak",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = WorkDipzOrange
                            )
                        } else {
                            Text(
                                text = "Start your streak today",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                color = WorkDipzTextSecondary
                            )
                        }
                    }
                }

                // Duration badge on right if set
                if (item.habit.durationMinutes > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(WorkDipzCardMuted)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = "Duration",
                            tint = WorkDipzTextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${item.habit.durationMinutes} min",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp
                            ),
                            color = WorkDipzTextSecondary
                        )
                    }
                }
            }
        }
    }
}
