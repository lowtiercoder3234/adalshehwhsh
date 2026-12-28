package com.cleary.app.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Color tokens, named after the Apple-style design spec this theme follows:
 * a single quiet accent (Action Blue), near-black ink instead of pure black
 * for text, and a soft parchment off-white instead of stark white for canvas.
 */
object ClearyColors {
    // Accent — the one and only interactive color in the system.
    val ActionBlue = Color(0xFF0066CC)
    val FocusBlue = Color(0xFF0071E3)
    val SkyLinkBlue = Color(0xFF2997FF) // same role as ActionBlue, but legible on dark surfaces

    // Text
    val Ink = Color(0xFF1D1D1F)
    val InkMuted80 = Color(0xFF333333)
    val InkMuted48 = Color(0xFF7A7A7A)
    val OnDark = Color(0xFFFFFFFF)
    val BodyMutedOnDark = Color(0xFFCCCCCC)

    // Light surfaces
    val Canvas = Color(0xFFFFFFFF)
    val CanvasParchment = Color(0xFFF5F5F7)
    val SurfacePearl = Color(0xFFFAFAFC)
    val Hairline = Color(0xFFE0E0E0)
    val DividerSoft = Color(0xFFF0F0F0)

    // Dark surfaces
    val SurfaceTile1 = Color(0xFF272729)
    val SurfaceTile2 = Color(0xFF2A2A2C)
    val SurfaceTile3 = Color(0xFF252527)
    val SurfaceBlack = Color(0xFF000000)

    // Semantic (not in the source spec, added for app affordances)
    val Success = Color(0xFF34C759)
    val Error = Color(0xFFD70015)
    val Warning = Color(0xFFFF9500)
    val ErrorOnDark = Color(0xFFFF453A)

    // Soft tints for chips, selected states and alerts
    val AccentTint = Color(0xFFE8F1FB)
    val AccentTintDark = Color(0xFF0A2A4A)
    val ErrorTint = Color(0xFFFDECEE)
    val ErrorTintDark = Color(0xFF3A1214)
}
