package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CatFitnessBg
import com.example.ui.theme.CatFitnessFg
import com.example.ui.theme.CatHealthBg
import com.example.ui.theme.CatHealthFg
import com.example.ui.theme.CatMindfulnessBg
import com.example.ui.theme.CatMindfulnessFg
import com.example.ui.theme.CatPersonalBg
import com.example.ui.theme.CatPersonalFg
import com.example.ui.theme.CatStudyBg
import com.example.ui.theme.CatStudyFg
import com.example.ui.theme.CatWorkBg
import com.example.ui.theme.CatWorkFg

data class CategoryStyle(
    val icon: ImageVector,
    val bgColor: Color,
    val fgColor: Color
)

fun getCategoryStyle(category: String, iconName: String): CategoryStyle {
    val normIcon = iconName.lowercase()
    val normCat = category.lowercase()

    val iconVector = when {
        normIcon.contains("water") || normIcon.contains("drink") -> Icons.Default.LocalDrink
        normIcon.contains("meditate") || normIcon.contains("relax") || normIcon.contains("mind") -> Icons.Default.SelfImprovement
        normIcon.contains("stretch") || normIcon.contains("fit") || normIcon.contains("gym") -> Icons.Default.FitnessCenter
        normIcon.contains("walk") -> Icons.Default.DirectionsWalk
        normIcon.contains("run") -> Icons.Default.DirectionsRun
        normIcon.contains("book") || normIcon.contains("read") || normIcon.contains("study") -> Icons.Default.Book
        normIcon.contains("work") -> Icons.Default.Work
        else -> Icons.Default.WorkspacePremium
    }

    return when {
        normCat.contains("health") -> CategoryStyle(iconVector, CatHealthBg, CatHealthFg)
        normCat.contains("mindful") -> CategoryStyle(iconVector, CatMindfulnessBg, CatMindfulnessFg)
        normCat.contains("fit") -> CategoryStyle(iconVector, CatFitnessBg, CatFitnessFg)
        normCat.contains("study") -> CategoryStyle(iconVector, CatStudyBg, CatStudyFg)
        normCat.contains("work") -> CategoryStyle(iconVector, CatWorkBg, CatWorkFg)
        else -> CategoryStyle(iconVector, CatPersonalBg, CatPersonalFg)
    }
}

@Composable
fun HabitCategoryIcon(
    category: String,
    iconName: String,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    iconSize: Dp = 24.dp
) {
    val style = getCategoryStyle(category, iconName)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(style.bgColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = style.icon,
            contentDescription = category,
            tint = style.fgColor,
            modifier = Modifier.size(iconSize)
        )
    }
}
