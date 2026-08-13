package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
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
import com.example.ui.theme.WorkDipzBg
import com.example.ui.theme.WorkDipzCardSurface
import com.example.ui.theme.WorkDipzOrange
import com.example.ui.theme.WorkDipzTextPrimary
import com.example.ui.theme.WorkDipzTextSecondary

@Composable
fun ReminderCard(
    isConfigured: Boolean,
    onSetReminderClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(WorkDipzCardSurface)
            .padding(22.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isConfigured) "Reminders Active" else "Stay on track",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    color = WorkDipzTextPrimary
                )

                Text(
                    text = if (isConfigured)
                        "Your routine reminders are configured to keep your streak going."
                    else
                        "Small habits become big changes when you repeat them.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    ),
                    color = WorkDipzTextSecondary,
                    modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
                )

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(WorkDipzOrange)
                        .clickable { onSetReminderClick() }
                        .padding(horizontal = 18.dp, vertical = 9.dp)
                        .testTag("set_reminder_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isConfigured) "MANAGE" else "SET REMINDER",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp
                        ),
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Decorative Sparkle Badge
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(WorkDipzBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Sparkles",
                    tint = WorkDipzOrange,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

