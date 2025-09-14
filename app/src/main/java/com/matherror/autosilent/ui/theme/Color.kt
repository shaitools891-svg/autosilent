package com.matherror.autosilent.ui.theme

import androidx.compose.ui.graphics.Color
import com.matherror.autosilent.model.AppTheme

// Theme Color Schemes
data class ThemeColors(
    val primary: Color,
    val primaryLight: Color,
    val primaryDark: Color,
    val secondary: Color,
    val secondaryDark: Color,
    val backgroundGradientStart: Color,
    val backgroundGradientEnd: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textHint: Color,
    val silentModeIndicator: Color,
    val activeModeIndicator: Color,
    val borderLight: Color,
    val shadowLight: Color,
    val isDark: Boolean = false
)

fun getThemeColors(theme: AppTheme): ThemeColors {
    return when (theme) {
        AppTheme.LIGHT -> ThemeColors(
            primary = Color(0xFF00695C),        // Deep Teal
            primaryLight = Color(0xFF4DB6AC),   // Light Teal
            primaryDark = Color(0xFF004D40),    // Dark Teal
            secondary = Color(0xFFFFC107),      // Golden Amber
            secondaryDark = Color(0xFFFF8F00),  // Dark Amber
            backgroundGradientStart = Color(0xFFE8F5E8),  // Very Light Teal
            backgroundGradientEnd = Color(0xFFF1F8E9),    // Light Green-Teal
            surfaceCard = Color(0xFFFFFFFF),    // Pure White
            surfaceElevated = Color(0xFFFAFAFA), // Off-White
            textPrimary = Color(0xFF2E2E2E),    // Dark Gray
            textSecondary = Color(0xFF616161),  // Medium Gray
            textHint = Color(0xFF9E9E9E),      // Light Gray
            silentModeIndicator = Color(0xFFE57373), // Soft Red
            activeModeIndicator = Color(0xFF81C784), // Soft Green
            borderLight = Color(0xFFE0E0E0),   // Light Border
            shadowLight = Color(0x1F000000),   // Subtle Shadow
            isDark = false
        )


        AppTheme.LEAF_GREEN -> ThemeColors(
            primary = Color(0xFF2E7D32),        // Deep Green
            primaryLight = Color(0xFF66BB6A),  // Light Green
            primaryDark = Color(0xFF1B5E20),   // Dark Green
            secondary = Color(0xFF8BC34A),     // Lime Green
            secondaryDark = Color(0xFF689F38), // Olive Green
            backgroundGradientStart = Color(0xFFE8F5E8), // Very Light Green
            backgroundGradientEnd = Color(0xFFF1F8E9),   // Light Green
            surfaceCard = Color(0xFFFFFFFF),   // Pure White
            surfaceElevated = Color(0xFFF8FFF8), // Very Light Green
            textPrimary = Color(0xFF1B5E20),   // Dark Green
            textSecondary = Color(0xFF388E3C), // Medium Green
            textHint = Color(0xFF81C784),     // Light Green
            silentModeIndicator = Color(0xFFE57373), // Soft Red
            activeModeIndicator = Color(0xFF4CAF50), // Green
            borderLight = Color(0xFFE0F2E0),  // Light Green Border
            shadowLight = Color(0x1F2E7D32),  // Green Shadow
            isDark = false
        )

        AppTheme.ORANGE -> ThemeColors(
            primary = Color(0xFFE65100),        // Deep Orange
            primaryLight = Color(0xFFFF8A65),  // Light Orange
            primaryDark = Color(0xFFBF360C),   // Dark Orange
            secondary = Color(0xFFFF9800),     // Orange
            secondaryDark = Color(0xFFEF6C00), // Dark Orange
            backgroundGradientStart = Color(0xFFFFF3E0), // Very Light Orange
            backgroundGradientEnd = Color(0xFFFFE0B2),   // Light Orange
            surfaceCard = Color(0xFFFFFFFF),   // Pure White
            surfaceElevated = Color(0xFFFFF8F0), // Very Light Orange
            textPrimary = Color(0xFFE65100),   // Deep Orange
            textSecondary = Color(0xFFEF6C00), // Dark Orange
            textHint = Color(0xFFFFAB91),     // Light Orange
            silentModeIndicator = Color(0xFFE57373), // Soft Red
            activeModeIndicator = Color(0xFFFF9800), // Orange
            borderLight = Color(0xFFFFE0B2),  // Light Orange Border
            shadowLight = Color(0x1FE65100),  // Orange Shadow
            isDark = false
        )
    }
}

// Legacy colors for compatibility
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)
val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)