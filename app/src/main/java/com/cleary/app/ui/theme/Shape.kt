package com.cleary.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Corner-radius scale from the design spec. Nothing in between these — mixing radii grammars isn't allowed. */
object ClearyRadius {
    val none = 0.dp
    val xs = 5.dp
    val sm = 8.dp
    val md = 11.dp
    val lg = 18.dp
    val xl = 24.dp // hero cards (review card, quiz question)
    // "pill" is expressed as RoundedCornerShape(percent = 50) below, not a fixed dp value —
    // it always reads as a full stadium/capsule whatever the element's height.
}

val ClearyPillShape = RoundedCornerShape(percent = 50)

val ClearyShapes = Shapes(
    extraSmall = RoundedCornerShape(ClearyRadius.xs),
    small = RoundedCornerShape(ClearyRadius.sm),
    medium = RoundedCornerShape(ClearyRadius.lg), // utility cards use the "lg" radius, not M3's default
    large = RoundedCornerShape(ClearyRadius.lg),
    // Dialogs and sheets use extraLarge. It was a pill, which made every dialog a stadium; use lg instead.
    // Use ClearyPillShape explicitly for buttons.
    extraLarge = RoundedCornerShape(ClearyRadius.lg)
)
