package com.cleary.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Light scheme: "museum gallery" mode — parchment background, pure-white
 * canvas cards, near-black ink text, Action Blue as the one accent.
 */
private val ClearyLightColors = lightColorScheme(
    primary = ClearyColors.ActionBlue,
    onPrimary = ClearyColors.OnDark,
    primaryContainer = ClearyColors.ActionBlue,
    onPrimaryContainer = ClearyColors.OnDark,
    secondary = ClearyColors.ActionBlue,
    onSecondary = ClearyColors.OnDark,
    background = ClearyColors.CanvasParchment,
    onBackground = ClearyColors.Ink,
    surface = ClearyColors.Canvas,
    onSurface = ClearyColors.Ink,
    surfaceVariant = ClearyColors.SurfacePearl,
    onSurfaceVariant = ClearyColors.InkMuted80,
    outline = ClearyColors.Hairline,
    outlineVariant = ClearyColors.DividerSoft,
    // Without these, Material falls back to its purple-tinted baseline greys for
    // cards, dialogs, sheets and chips — which is what made the app look off-palette.
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = ClearyColors.Canvas,
    surfaceContainerLow = ClearyColors.Canvas,
    surfaceContainer = ClearyColors.Canvas,
    surfaceContainerHigh = ClearyColors.Canvas,
    surfaceContainerHighest = ClearyColors.CanvasParchment,
    secondaryContainer = ClearyColors.AccentTint,
    onSecondaryContainer = ClearyColors.ActionBlue,
    errorContainer = ClearyColors.ErrorTint,
    onErrorContainer = ClearyColors.Error,
    error = ClearyColors.Error,
    onError = ClearyColors.OnDark
)

/**
 * Dark scheme: the "near-black tile" mode from the spec — surface-tile-1
 * as the resting surface, white/muted text, Sky Link Blue as the accent
 * (Action Blue would disappear against a dark tile).
 */
private val ClearyDarkColors = darkColorScheme(
    primary = ClearyColors.SkyLinkBlue,
    onPrimary = ClearyColors.SurfaceBlack,
    primaryContainer = ClearyColors.SkyLinkBlue,
    onPrimaryContainer = ClearyColors.SurfaceBlack,
    secondary = ClearyColors.SkyLinkBlue,
    onSecondary = ClearyColors.SurfaceBlack,
    background = ClearyColors.SurfaceBlack,
    onBackground = ClearyColors.OnDark,
    surface = ClearyColors.SurfaceTile1,
    onSurface = ClearyColors.OnDark,
    surfaceVariant = ClearyColors.SurfaceTile2,
    onSurfaceVariant = ClearyColors.BodyMutedOnDark,
    outline = ClearyColors.SurfaceTile3,
    outlineVariant = Color(0xFF38383A),
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = ClearyColors.SurfaceBlack,
    surfaceContainerLow = ClearyColors.SurfaceTile1,
    surfaceContainer = ClearyColors.SurfaceTile1,
    surfaceContainerHigh = ClearyColors.SurfaceTile2,
    surfaceContainerHighest = ClearyColors.SurfaceTile2,
    secondaryContainer = ClearyColors.AccentTintDark,
    onSecondaryContainer = ClearyColors.SkyLinkBlue,
    errorContainer = ClearyColors.ErrorTintDark,
    onErrorContainer = ClearyColors.ErrorOnDark,
    error = ClearyColors.ErrorOnDark,
    onError = ClearyColors.SurfaceBlack
)

/** True when the app is currently drawing its dark scheme (which can differ from the system setting). */
val LocalClearyDark = compositionLocalOf { false }

/** True when cards should be drawn as translucent frosted glass instead of solid surfaces. */
val LocalClearyGlass = compositionLocalOf { true }

@Composable
fun ClearyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    glass: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ClearyDarkColors else ClearyLightColors
    CompositionLocalProvider(
        LocalClearyDark provides darkTheme,
        LocalClearyGlass provides glass
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ClearyTypography,
            shapes = ClearyShapes,
            content = content
        )
    }
}
