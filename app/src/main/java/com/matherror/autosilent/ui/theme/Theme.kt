package com.matherror.autosilent.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.matherror.autosilent.model.AppTheme

@Composable
fun AutoSilentTheme(
    appTheme: AppTheme = AppTheme.LIGHT,
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val themeColors = getThemeColors(appTheme)

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            dynamicLightColorScheme(context)
        }

        else -> lightColorScheme(
            primary = themeColors.primary,
            secondary = themeColors.secondary,
            tertiary = themeColors.silentModeIndicator,
            background = themeColors.backgroundGradientEnd,
            surface = themeColors.surfaceCard,
            onPrimary = Color.White,
            onSecondary = themeColors.textPrimary,
            onTertiary = Color.White,
            onBackground = themeColors.textPrimary,
            onSurface = themeColors.textPrimary
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}