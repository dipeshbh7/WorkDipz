package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import com.example.ui.theme.WorkDipzDarkPill
import com.example.ui.theme.WorkDipzTextPrimary

data class DayItem(val dayNumber: Int, val label: String)

val daysList = listOf(
    DayItem(1, "M"),
    DayItem(2, "T"),
    DayItem(3, "W"),
    DayItem(4, "T"),
    DayItem(5, "F"),
    DayItem(6, "S"),
    DayItem(7, "S")
)

@Composable
fun DaysOfWeekSelector(
    selectedDayNumbers: List<Int>,
    onToggleDay: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        daysList.forEach { day ->
            val isSelected = selectedDayNumbers.contains(day.dayNumber)

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) WorkDipzDarkPill else Color(0xFFF2EFE9))
                    .clickable { onToggleDay(day.dayNumber) }
                    .testTag("day_toggle_${day.dayNumber}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = day.label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = if (isSelected) Color.White else WorkDipzTextPrimary
                )
            }
        }
    }
}
