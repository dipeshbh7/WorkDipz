package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ==========================================
// LIGHT THEME COLORS (Bold Typography Style)
// ==========================================
val SerenePrimary = Color(0xFF6750A4) // Royal Purple Accent
val SereneOnPrimary = Color(0xFFFFFFFF)
val SerenePrimaryContainer = Color(0xFFEADDFF)
val SereneOnPrimaryContainer = Color(0xFF21005D)

// Category Accent Colors for Bold Typography Card Blocking
val SereneCoralBg = Color(0xFFFFB4AB) // Bold Coral Pink
val SereneCoralOn = Color(0xFF410002)

val SereneSecondary = Color(0xFFD3E3FD) // Soft Focused Blue
val SereneOnSecondary = Color(0xFF041E49)
val SereneSecondaryContainer = Color(0xFFE8F0FE)
val SereneOnSecondaryContainer = Color(0xFF041E49)

val SereneTertiary = Color(0xFFC4EED0) // Pastel Mint Green
val SereneOnTertiary = Color(0xFF072711)
val SereneTertiaryContainer = Color(0xFFE6F4EA)
val SereneOnTertiaryContainer = Color(0xFF072711)

val SereneBackground = Color(0xFFFEF7FF) // Main Canvas Cream-Lavender
val SereneOnBackground = Color(0xFF1D1B20)

val SereneSurface = Color(0xFFFEF7FF)
val SereneOnSurface = Color(0xFF1D1B20)
val SereneSurfaceVariant = Color(0xFFF3EDF7) // Mauve navigation/container grey
val SereneOnSurfaceVariant = Color(0xFF49454F)

val SereneOutline = Color(0xFFCAC4D0)
val SereneOutlineVariant = Color(0xFFCAC4D0)

val SereneLevel1Card = Color(0xFFF3EDF7) // Raised Tonal Layer
val SereneLevel2Overlay = Color(0xFFEADDFF) // Selected/Pop-up High Contrast


// ==========================================
// DARK THEME COLORS (Premium Slate Style)
// ==========================================
val SerenePrimaryDark = Color(0xFFD0BCFF) // Light Pastel Purple
val SereneOnPrimaryDark = Color(0xFF381E72)
val SerenePrimaryContainerDark = Color(0xFF4F378B)
val SereneOnPrimaryContainerDark = Color(0xFFEADDFF)

// Category Accent Colors for Bold Typography Card Blocking (Dark mode friendly)
val SereneCoralBgDark = Color(0xFF5F1512) // Deep Coral Pink Burgundy
val SereneCoralOnDark = Color(0xFFFFDAD6)

val SereneSecondaryDark = Color(0xFF003366) // Deep Indigo/Blue Block
val SereneOnSecondaryDark = Color(0xFFD3E3FD)
val SereneSecondaryContainerDark = Color(0xFF004494)
val SereneOnSecondaryContainerDark = Color(0xFFD3E3FD)

val SereneTertiaryDark = Color(0xFF0E5224) // Deep Mint Forest Green
val SereneOnTertiaryDark = Color(0xFFC4EED0)
val SereneTertiaryContainerDark = Color(0xFF1A5A30)
val SereneOnTertiaryContainerDark = Color(0xFFC4EED0)

val SereneBackgroundDark = Color(0xFF131315) // Solid deep charcoal black
val SereneOnBackgroundDark = Color(0xFFE6E1E5)

val SereneSurfaceDark = Color(0xFF131315)
val SereneOnSurfaceDark = Color(0xFFE6E1E5)
val SereneSurfaceVariantDark = Color(0xFF2A282F) // Dark container grey
val SereneOnSurfaceVariantDark = Color(0xFFCAC4D0)

val SereneOutlineDark = Color(0xFF938F99)
val SereneOutlineVariantDark = Color(0xFF49454F)

val SereneLevel1CardDark = Color(0xFF232128) // Raised Tonal Layer (Dark)
val SereneLevel2OverlayDark = Color(0xFF38353F) // High Contrast Selected Overlay


// ==========================================
// HELPER EXTENSIONS
// ==========================================
/**
 * Extension helper to detect if a color is light.
 * Used to automatically adapt components to current theme mode dynamically.
 */
fun Color.isLight(): Boolean {
    val r = this.red
    val g = this.green
    val b = this.blue
    val luminance = 0.2126f * r + 0.7152f * g + 0.0722f * b
    return luminance > 0.45f
}


// Legacy colors for compatibility
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)
