package com.example.forge.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Standardized physics & timing curves tuned for 90/120/144 Hz displays.
 */
object MotionSpecs {
    val FastOutSlow = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)

    fun <T> snappySpring() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
    )

    fun <T> bouncySpring() = spring<T>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    fun <T> fluidTween(durationMs: Int = 260) = tween<T>(
        durationMillis = durationMs,
        easing = FastOutSlow
    )
}

/**
 * Hardware-accelerated press-scale micro-interaction using graphicsLayer
 * (skips composition & layout passes for locked 120/144 FPS).
 */
fun Modifier.pressBounce(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.96f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = MotionSpecs.bouncySpring(),
        label = "press_bounce"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
