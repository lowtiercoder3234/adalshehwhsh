package com.cleary.app.settings

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.cleary.app.batch.BatchFormatConfig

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

    /** What to call the user. Empty until they type it on the landing page. */
    var userName by mutableStateOf(prefs.getString(KEY_USER_NAME, "") ?: "")
        private set

    fun updateUserName(name: String) {
        userName = name.trim()
        prefs.edit().putString(KEY_USER_NAME, userName).apply()
    }

    /** How pasted text is read in Batch Add (the user's own delimiters). */
    var batchFormat by mutableStateOf(loadBatchFormat())
        private set

    fun updateBatchFormat(config: BatchFormatConfig) {
        batchFormat = config
        prefs.edit()
            .putString(KEY_CARD_TEMPLATE, config.cardTemplate)
            .putString(KEY_CARD_SEP, config.cardSeparator)
            .putString(KEY_QUIZ_TEMPLATE, config.quizTemplate)
            .putString(KEY_QUIZ_SEP, config.quizSeparator)
            .putString(KEY_CHOICE_SEP, config.choiceSeparator)
            .putString(KEY_MARKER, config.correctMarker)
            .putString(KEY_FOLDER_SEP, config.folderSeparator)
            .apply()
    }

    private fun loadBatchFormat(): BatchFormatConfig {
        val d = BatchFormatConfig()
        return BatchFormatConfig(
            cardTemplate = prefs.getString(KEY_CARD_TEMPLATE, d.cardTemplate) ?: d.cardTemplate,
            cardSeparator = prefs.getString(KEY_CARD_SEP, d.cardSeparator) ?: d.cardSeparator,
            quizTemplate = prefs.getString(KEY_QUIZ_TEMPLATE, d.quizTemplate) ?: d.quizTemplate,
            quizSeparator = prefs.getString(KEY_QUIZ_SEP, d.quizSeparator) ?: d.quizSeparator,
            choiceSeparator = prefs.getString(KEY_CHOICE_SEP, d.choiceSeparator) ?: d.choiceSeparator,
            correctMarker = prefs.getString(KEY_MARKER, d.correctMarker) ?: d.correctMarker,
            folderSeparator = prefs.getString(KEY_FOLDER_SEP, d.folderSeparator) ?: d.folderSeparator
        )
    }

    private companion object {
        const val KEY_USER_NAME = "user_name"
        const val KEY_CARD_TEMPLATE = "batch_card_template"
        const val KEY_CARD_SEP = "batch_card_separator"
        const val KEY_QUIZ_TEMPLATE = "batch_quiz_template"
        const val KEY_QUIZ_SEP = "batch_quiz_separator"
        const val KEY_CHOICE_SEP = "batch_choice_separator"
        const val KEY_MARKER = "batch_correct_marker"
        const val KEY_FOLDER_SEP = "batch_folder_separator"
        const val KEY_THEME = "theme_mode"
        const val KEY_GLASS = "frosted_glass"
        const val KEY_ANIMATED = "animated_background"
    }
}
