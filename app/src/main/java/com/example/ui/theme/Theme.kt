package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = SerenePrimaryDark,
    onPrimary = SereneOnPrimaryDark,
    primaryContainer = SerenePrimaryContainerDark,
    onPrimaryContainer = SereneOnPrimaryContainerDark,
    secondary = SereneSecondaryDark,
    onSecondary = SereneOnSecondaryDark,
    secondaryContainer = SereneSecondaryContainerDark,
    onSecondaryContainer = SereneOnSecondaryContainerDark,
    tertiary = SereneTertiaryDark,
    onTertiary = SereneOnTertiaryDark,
    tertiaryContainer = SereneTertiaryContainerDark,
    onTertiaryContainer = SereneOnTertiaryContainerDark,
    background = SereneBackgroundDark,
    onBackground = SereneOnBackgroundDark,
    surface = SereneSurfaceDark,
    onSurface = SereneOnSurfaceDark,
    surfaceVariant = SereneSurfaceVariantDark,
    onSurfaceVariant = SereneOnSurfaceVariantDark,
    outline = SereneOutlineDark,
    outlineVariant = SereneOutlineVariantDark
)

private val LightColorScheme = lightColorScheme(
    primary = SerenePrimary,
    onPrimary = SereneOnPrimary,
    primaryContainer = SerenePrimaryContainer,
    onPrimaryContainer = SereneOnPrimaryContainer,
    secondary = SereneSecondary,
    onSecondary = SereneOnSecondary,
    secondaryContainer = SereneSecondaryContainer,
    onSecondaryContainer = SereneOnSecondaryContainer,
    tertiary = SereneTertiary,
    onTertiary = SereneOnTertiary,
    tertiaryContainer = SereneTertiaryContainer,
    onTertiaryContainer = SereneOnTertiaryContainer,
    background = SereneBackground,
    onBackground = SereneOnBackground,
    surface = SereneSurface,
    onSurface = SereneOnSurface,
    surfaceVariant = SereneSurfaceVariant,
    onSurfaceVariant = SereneOnSurfaceVariant,
    outline = SereneOutline,
    outlineVariant = SereneOutlineVariant
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false, // Unused to preserve precision color palette
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
