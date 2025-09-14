package com.matherror.autosilent.repository

import android.content.Context
import android.content.SharedPreferences
import com.matherror.autosilent.model.AppTheme

class ThemeManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)

    fun saveTheme(theme: AppTheme) {
        prefs.edit().putString("selected_theme", theme.name).apply()
    }

    fun getTheme(): AppTheme {
        val themeName = prefs.getString("selected_theme", AppTheme.LIGHT.name)
        return when (themeName) {
            "DARK" -> AppTheme.LIGHT // Handle removed DARK theme
            else -> try {
                AppTheme.valueOf(themeName ?: AppTheme.LIGHT.name)
            } catch (e: IllegalArgumentException) {
                AppTheme.LIGHT
            }
        }
    }
}