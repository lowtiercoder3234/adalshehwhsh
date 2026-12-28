package com.cleary.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.cleary.app.ui.theme.LocalClearyDark
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private class Blob(
    val color: Color,
    val cx: Float, val cy: Float,      // home position, as a fraction of the screen
    val ax: Float, val ay: Float,      // how far it wanders, as a fraction of the screen
    val kx: Int, val ky: Int,          // whole-number speeds, so the loop is seamless
    val phase: Float,
    val kFade: Int,                    // how fast it fades in and out
    val radius: Float                  // fraction of the screen's shorter side
)

private val blobs = listOf(
    Blob(Color(0xFF4DA3FF), 0.20f, 0.18f, 0.22f, 0.12f, 1, 2, 0.0f, 2, 0.75f),
    Blob(Color(0xFFB57BFF), 0.82f, 0.30f, 0.18f, 0.16f, 2, 1, 1.7f, 1, 0.70f),
    Blob(Color(0xFFFF7BA9), 0.30f, 0.78f, 0.24f, 0.14f, 1, 1, 3.1f, 3, 0.72f),
    Blob(Color(0xFF3FD6C6), 0.80f, 0.82f, 0.16f, 0.12f, 2, 3, 4.4f, 2, 0.68f),
    Blob(Color(0xFFFFB45E), 0.52f, 0.50f, 0.26f, 0.20f, 3, 2, 5.6f, 1, 0.60f)
)

/**
 * Backdrop behind every screen: a flat base color with soft gradient "orbs" that drift around and
 * fade in and out. In review/quiz sessions the base turns pure white (or black in dark mode) and
 * the orbs are stronger; elsewhere they stay faint so lists remain easy to read.
 */
@Composable
fun AmbientBackground(
    session: Boolean,
    animated: Boolean,
    modifier: Modifier = Modifier
) {
    val dark = LocalClearyDark.current
    val scheme = MaterialTheme.colorScheme

    val base by animateColorAsState(
        targetValue = if (session) {
            if (dark) Color.Black else Color.White
        } else {
            scheme.background
        },
        animationSpec = tween(400),
        label = "ambientBase"
    )
    val strength: State<Float> = animateFloatAsState(
        targetValue = when {
            session && dark -> 0.50f
            session -> 0.62f
            dark -> 0.20f
            else -> 0.30f
        },
        animationSpec = tween(600),
        label = "ambientStrength"
    )

    val transition = rememberInfiniteTransition(label = "ambient")
    val theta: State<Float> = if (animated) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(durationMillis = 48000, easing = LinearEasing), RepeatMode.Restart),
            label = "ambientTheta"
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        // State is read here, in the draw phase, so animating never recomposes anything.
        drawRect(base)
        val t = theta.value
        val k = strength.value
        val w = size.width
        val h = size.height
        val shortSide = min(w, h)
        blobs.forEach { b ->
            val x = (b.cx + b.ax * sin(b.kx * t + b.phase)) * w
            val y = (b.cy + b.ay * cos(b.ky * t + b.phase)) * h
            // 0..1, eased, so each orb gently appears and disappears.
            val pulse = 0.5f + 0.5f * sin(b.kFade * t + b.phase * 1.3f)
            val eased = pulse * pulse * (3f - 2f * pulse)
            val alpha = (0.15f + 0.85f * eased) * k
            val radius = b.radius * shortSide * 1.25f
            val center = Offset(x, y)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(b.color.copy(alpha = alpha), b.color.copy(alpha = 0f)),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
        }
    }
}
