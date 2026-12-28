package com.cleary.app.settings

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/**
 * User-facing appearance settings, stored in SharedPreferences (no extra dependency).
 * The properties are Compose state, so changing one recomposes the UI right away.
 */
class AppSettings(context: Context) {
    private val prefs = context.getSharedPreferences("cleary_settings", Context.MODE_PRIVATE)

    var themeMode by mutableStateOf(
        ThemeMode.values().getOrElse(prefs.getInt(KEY_THEME, 0)) { ThemeMode.SYSTEM }
    )
        private set

    /** Translucent "frosted glass" cards. Off = solid cards. */
    var frostedGlass by mutableStateOf(prefs.getBoolean(KEY_GLASS, true))
        private set

    /** Moving color blobs behind review and quiz sessions. */
    var animatedBackground by mutableStateOf(prefs.getBoolean(KEY_ANIMATED, true))
        private set

    fun updateThemeMode(mode: ThemeMode) {
        themeMode = mode
        prefs.edit().putInt(KEY_THEME, mode.ordinal).apply()
    }

    fun updateFrostedGlass(enabled: Boolean) {
        frostedGlass = enabled
        prefs.edit().putBoolean(KEY_GLASS, enabled).apply()
    }

    fun updateAnimatedBackground(enabled: Boolean) {
        animatedBackground = enabled
        prefs.edit().putBoolean(KEY_ANIMATED, enabled).apply()
    }

    private companion object {
        const val KEY_THEME = "theme_mode"
        const val KEY_GLASS = "frosted_glass"
        const val KEY_ANIMATED = "animated_background"
    }
}
