package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Task
import com.example.ui.theme.*

@Composable
fun ConnectedTimelinePill(
    task: Task,
    onToggleComplete: () -> Unit,
    onToggleSubtask: (Int) -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }

    val isLight = MaterialTheme.colorScheme.background.isLight()

    // Map color string to bold theme background and text colors dynamically
    val cardBgColor = if (isLight) {
        when (task.color.lowercase()) {
            "coral" -> SereneCoralBg
            "blue" -> SereneSecondary
            "green" -> SereneTertiary
            else -> SereneCoralBg
        }
    } else {
        when (task.color.lowercase()) {
            "coral" -> SereneCoralBgDark
            "blue" -> SereneSecondaryDark
            "green" -> SereneTertiaryDark
            else -> SereneCoralBgDark
        }
    }

    val contentTextColor = if (isLight) {
        when (task.color.lowercase()) {
            "coral" -> SereneCoralOn
            "blue" -> SereneOnSecondary
            "green" -> SereneOnTertiary
            else -> SereneCoralOn
        }
    } else {
        when (task.color.lowercase()) {
            "coral" -> SereneCoralOnDark
            "blue" -> SereneOnSecondaryDark
            "green" -> SereneOnTertiaryDark
            else -> SereneCoralOnDark
        }
    }

    // Secondary items color with slight transparency of main content text
    val subTextColor = contentTextColor.copy(alpha = 0.7f)

    // Determine timeline line color dynamically based on theme outline variant
    val timelineLineColor = MaterialTheme.colorScheme.outlineVariant
    val primaryColor = MaterialTheme.colorScheme.primary
    val systemBgColor = MaterialTheme.colorScheme.background

    // Task Card Row Layout containing timeline and card
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        // 1. Timeline Column (continuous line + node circle)
        Box(
            modifier = Modifier
                .width(32.dp)
                .alignBy { it.measuredHeight }, // alignment line helper
            contentAlignment = Alignment.TopCenter
        ) {
            // Draw continuous line in background
            Spacer(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(timelineLineColor)
                    .align(Alignment.Center)
            )

            // Hollow node circle aligned to top-left of the card
            Box(
                modifier = Modifier
                    .padding(top = 22.dp) // align node to first line of task text
                    .size(12.dp)
                    .border(2.dp, primaryColor, CircleShape)
                    .background(systemBgColor, CircleShape)
            )
        }

        // 2. Horizontal bridge line
        Box(
            modifier = Modifier
                .padding(top = 27.dp) // center of the node
                .width(8.dp)
                .height(2.dp)
                .background(primaryColor)
        )

        // 3. Task Card - Colored Block style
        Card(
            modifier = Modifier
                .weight(1.0f)
                .testTag("task_item_card_${task.id}")
                .clip(RoundedCornerShape(20.dp))
                .clickable { isExpanded = !isExpanded },
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = cardBgColor
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Main card contents
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(16.dp)
                ) {
                    // Time range + repeat indicator
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${task.timeStart} - ${task.timeEnd}",
                            color = contentTextColor,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold
                        )

                        if (task.repeatRule != "None") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Repeats",
                                    tint = subTextColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = task.repeatRule,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = subTextColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Title with completion line-through/opacity
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = contentTextColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None,
                        modifier = Modifier.alpha(if (task.completed) 0.6f else 1f)
                    )

                    // Subtask progress indicator
                    if (task.subtasks.isNotEmpty()) {
                        val completedCount = task.subtasks.count { it.completed }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.alpha(0.9f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.List,
                                contentDescription = "Subtasks progress",
                                tint = contentTextColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "$completedCount/${task.subtasks.size} subtask${if (task.subtasks.size > 1) "s" else ""}",
                                style = MaterialTheme.typography.labelLarge,
                                color = contentTextColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Expanded Subtask check list
                    AnimatedVisibility(visible = isExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                        ) {
                            Divider(
                                color = contentTextColor.copy(alpha = 0.2f),
                                thickness = 1.dp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            Text(
                                text = "Subtasks",
                                style = MaterialTheme.typography.labelLarge,
                                color = contentTextColor,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )

                            task.subtasks.forEachIndexed { idx, subtask ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onToggleSubtask(idx) }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (subtask.completed) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                        contentDescription = "Toggle subtask",
                                        tint = contentTextColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = subtask.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = contentTextColor,
                                        textDecoration = if (subtask.completed) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Edit task button within expanded card
                                Button(
                                    onClick = onEdit,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.Transparent,
                                        contentColor = contentTextColor
                                    ),
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier.testTag("edit_task_button_${task.id}")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit task",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Edit",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                // Delete task button within expanded card
                                Button(
                                    onClick = onDelete,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.Transparent,
                                        contentColor = contentTextColor
                                    ),
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier.testTag("delete_task_button_${task.id}")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete task",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Delete",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Checkbox circle on the right side - fully colored matching HTML spec
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .padding(end = 16.dp)
                        .minimumInteractiveComponentSize()
                        .size(28.dp)
                        .border(
                            width = 2.dp,
                            color = contentTextColor,
                            shape = CircleShape
                        )
                        .clip(CircleShape)
                        .background(
                            if (task.completed) contentTextColor else Color.Transparent
                        )
                        .clickable { onToggleComplete() },
                    contentAlignment = Alignment.Center
                ) {
                    if (task.completed) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Completed",
                            tint = cardBgColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

// Map string icon names to standard beautiful vectors
fun getIconByName(iconName: String): ImageVector {
    return when (iconName.lowercase()) {
        "ac_unit" -> Icons.Default.AcUnit
        "call", "phone" -> Icons.Default.Call
        "cake" -> Icons.Default.Cake
        "work" -> Icons.Default.Work
        "restaurant", "cafe" -> Icons.Default.Restaurant
        "book" -> Icons.Default.Book
        "self_improvement" -> Icons.Default.Star
        else -> Icons.Default.Star
    }
}
