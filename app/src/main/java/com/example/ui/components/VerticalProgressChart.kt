package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ChartDarkBrown
import com.example.ui.theme.ChartLavender
import com.example.ui.theme.ChartSageGreen
import com.example.ui.theme.ChartTerracotta
import com.example.ui.theme.WorkDipzTextPrimary
import com.example.ui.theme.WorkDipzTextSecondary

data class HabitProgressData(
    val habitName: String,
    val percentage: Int,
    val barColor: Color
)

@Composable
fun VerticalProgressChart(
    progressList: List<HabitProgressData>,
    modifier: Modifier = Modifier
) {
    if (progressList.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No progress data yet. Complete habits to view insights!",
                style = MaterialTheme.typography.bodyMedium,
                color = WorkDipzTextSecondary
            )
        }
        return
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        val displayList = progressList.take(4) // Max 4 pillars to fit screen comfortably like reference

        displayList.forEach { data ->
            val animatedPercentage by animateFloatAsState(
                targetValue = (data.percentage.coerceIn(5, 100)) / 100f,
                animationSpec = tween(durationMillis = 800),
                label = "progressAnim"
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 4.dp)
            ) {
                // Pill Bar container
                Box(
                    modifier = Modifier
                        .width(60.dp)
                        .weight(1f)
                        .clip(RoundedCornerShape(30.dp))
                        .background(Color(0xFFEFECE6)),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    // Diagonal striped background texture
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val stripeColor = Color(0xFFE2DDD3)
                        val step = 16.dp.toPx()
                        var x = -size.height
                        while (x < size.width + size.height) {
                            drawLine(
                                color = stripeColor,
                                start = Offset(x, 0f),
                                end = Offset(x + size.height, size.height),
                                strokeWidth = 1.5.dp.toPx()
                            )
                            x += step
                        }
                    }

                    // Solid Filled Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(animatedPercentage)
                            .clip(RoundedCornerShape(30.dp))
                            .background(data.barColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${data.percentage}%",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            ),
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Habit Name Label
                Text(
                    text = data.habitName,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ),
                    color = WorkDipzTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
