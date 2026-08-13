package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val WorkDipzColorScheme = lightColorScheme(
    primary = WorkDipzOrange,
    onPrimary = Color.White,
    primaryContainer = WorkDipzOrangeLight,
    onPrimaryContainer = WorkDipzOrange,
    secondary = WorkDipzDarkPill,
    onSecondary = Color.White,
    background = WorkDipzBg,
    onBackground = WorkDipzTextPrimary,
    surface = WorkDipzCardSurface,
    onSurface = WorkDipzTextPrimary,
    surfaceVariant = WorkDipzCardMuted,
    onSurfaceVariant = WorkDipzTextSecondary,
    outline = WorkDipzBorder
)

@Composable
fun WorkDipzTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = WorkDipzColorScheme,
        typography = Typography,
        content = content
    )
}
