package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp

/**
 * Reusable Material 3 Expressive springs calibrated slightly above standard
 * for crisp, tactile rebound without exaggeration.
 */
val ExpressiveSpringFloat: SpringSpec<Float> = spring(
    dampingRatio = 0.56f,
    stiffness = Spring.StiffnessMedium
)

val ExpressiveSpringDp: SpringSpec<Dp> = spring(
    dampingRatio = 0.58f,
    stiffness = Spring.StiffnessMediumLow
)

val ExpressiveSoftSpring: SpringSpec<Float> = spring(
    dampingRatio = 0.68f,
    stiffness = Spring.StiffnessMediumLow
)

/**
 * Scales a component down on press and rebounds with an Expressive spring.
 * Pass the exact same [interactionSource] used by the component's clickable/onClick
 * so clicks and ripples remain unaffected.
 */
fun Modifier.expressivePress(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.95f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = ExpressiveSpringFloat,
        label = "expressive_press_scale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Subtle fade + scale entrance for cards and containers using [ExpressiveSoftSpring].
 */
fun Modifier.expressiveEntrance(
    enabled: Boolean = true,
    initialScale: Float = 0.97f
): Modifier = composed {
    if (!enabled) return@composed this
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "expressive_entrance_alpha"
    )
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else initialScale,
        animationSpec = ExpressiveSoftSpring,
        label = "expressive_entrance_scale"
    )
    this.graphicsLayer {
        this.alpha = alpha.coerceIn(0f, 1f)
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Standard text display without rolling counters or custom frame animations.
 * Provides instant response and zero overhead.
 */
@Composable
fun RollingCounterText(
    formattedText: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier
) {
    Text(
        text = formattedText,
        style = style,
        color = color,
        modifier = modifier
    )
}
