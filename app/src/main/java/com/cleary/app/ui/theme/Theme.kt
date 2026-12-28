package com.cleary.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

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
    outlineVariant = ClearyColors.SurfaceTile3,
    error = ClearyColors.Error,
    onError = ClearyColors.SurfaceBlack
)

@Composable
fun ClearyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ClearyDarkColors else ClearyLightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = ClearyTypography,
        shapes = ClearyShapes,
        content = content
    )
}
