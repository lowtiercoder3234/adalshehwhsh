package com.cleary.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Type scale adapted from the Apple-style design spec (SF Pro Display / SF Pro Text).
 * SF Pro isn't available on Android, so this falls back to the platform's default
 * sans-serif — keeping the weight ladder (300 / 400 / 600 — notably no 500) and the
 * negative letter-spacing at display sizes, which is most of what reads as "Apple tight."
 * No custom font files are bundled, keeping the APK light.
 */
private val sansSerif = FontFamily.Default

val ClearyTypography = Typography(
    displayLarge = TextStyle( // hero-display
        fontFamily = sansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 48.sp, lineHeight = 52.sp, letterSpacing = (-0.3).sp
    ),
    displayMedium = TextStyle( // display-lg
        fontFamily = sansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 34.sp, lineHeight = 38.sp, letterSpacing = 0.sp
    ),
    displaySmall = TextStyle( // display-md
        fontFamily = sansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.3).sp
    ),
    headlineLarge = TextStyle( // lead
        fontFamily = sansSerif, fontWeight = FontWeight.Normal,
        fontSize = 24.sp, lineHeight = 28.sp, letterSpacing = 0.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = sansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp, lineHeight = 26.sp, letterSpacing = (-0.2).sp
    ),
    headlineSmall = TextStyle( // tagline
        fontFamily = sansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp, lineHeight = 25.sp, letterSpacing = 0.2.sp
    ),
    titleLarge = TextStyle( // tagline (component-level use)
        fontFamily = sansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp, lineHeight = 24.sp, letterSpacing = 0.sp
    ),
    titleMedium = TextStyle( // body-strong
        fontFamily = sansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp, lineHeight = 21.sp, letterSpacing = (-0.3).sp
    ),
    titleSmall = TextStyle( // caption-strong
        fontFamily = sansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp, lineHeight = 18.sp, letterSpacing = (-0.2).sp
    ),
    bodyLarge = TextStyle( // body
        fontFamily = sansSerif, fontWeight = FontWeight.Normal,
        fontSize = 17.sp, lineHeight = 25.sp, letterSpacing = (-0.3).sp
    ),
    bodyMedium = TextStyle( // caption
        fontFamily = sansSerif, fontWeight = FontWeight.Normal,
        fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = (-0.2).sp
    ),
    bodySmall = TextStyle( // fine-print
        fontFamily = sansSerif, fontWeight = FontWeight.Normal,
        fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = (-0.1).sp
    ),
    labelLarge = TextStyle( // button-utility
        fontFamily = sansSerif, fontWeight = FontWeight.Normal,
        fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = (-0.2).sp
    ),
    labelMedium = TextStyle( // caption
        fontFamily = sansSerif, fontWeight = FontWeight.Normal,
        fontSize = 13.sp, lineHeight = 17.sp, letterSpacing = (-0.1).sp
    ),
    labelSmall = TextStyle( // micro-legal
        fontFamily = sansSerif, fontWeight = FontWeight.Normal,
        fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = (-0.1).sp
    )
)
