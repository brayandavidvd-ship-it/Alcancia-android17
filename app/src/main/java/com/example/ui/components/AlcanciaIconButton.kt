package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Icon gestures played when an interactive icon button or text button containing an icon is tapped.
 * Each gesture starts immediately on press and runs to completion even on a quick tap.
 */
enum class IconGesture {
    None,
    NudgeLeft,
    NudgeRight,
    NudgeUp,
    NudgeDown,
    Rotate90,
    Shake,
    Tilt,
    Jump,
    Pop,
    Spin360
}

private class MorphingCircleSquareShape(
    private val progressProvider: () -> Float
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val p = progressProvider().coerceIn(0f, 1.3f)
        val minDim = size.minDimension
        val cornerRatio = (0.50f - 0.24f * p).coerceIn(0.18f, 0.50f)
        val radius = minDim * cornerRatio
        return Outline.Rounded(
            RoundRect(
                left = 0f,
                top = 0f,
                right = size.width,
                bottom = size.height,
                cornerRadius = CornerRadius(radius, radius)
            )
        )
    }
}

/**
 * Animates only the icon with the requested [gesture] using the parent button's [interactionSource].
 * Gestures are launched without being canceled by Release so they finish cleanly even on a quick tap.
 */
fun Modifier.iconGesture(
    interactionSource: MutableInteractionSource,
    gesture: IconGesture
): Modifier = if (gesture == IconGesture.None) {
    this
} else {
    composed {
        val density = LocalDensity.current
        val offsetX = remember(interactionSource, gesture) { Animatable(0f) }
        val offsetY = remember(interactionSource, gesture) { Animatable(0f) }
        val rotation = remember(interactionSource, gesture) { Animatable(0f) }
        val scaleDelta = remember(interactionSource, gesture) { Animatable(0f) }

        val nudgePx = with(density) { 6.dp.toPx() }
        val jumpPx = with(density) { 7.dp.toPx() }

        LaunchedEffect(interactionSource, gesture) {
            offsetX.snapTo(0f)
            offsetY.snapTo(0f)
            rotation.snapTo(0f)
            scaleDelta.snapTo(0f)
            var gestureJob: Job? = null
            var targetRotation = 0f

            interactionSource.interactions.collect { interaction ->
                if (interaction is PressInteraction.Press) {
                    when (gesture) {
                        IconGesture.None -> Unit
                        IconGesture.NudgeLeft -> {
                            gestureJob?.cancel()
                            gestureJob = launch {
                                offsetX.animateTo(
                                    targetValue = -nudgePx,
                                    animationSpec = tween(durationMillis = 70, easing = FastOutSlowInEasing)
                                )
                                offsetX.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = 0.38f,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                        }
                        IconGesture.NudgeRight -> {
                            gestureJob?.cancel()
                            gestureJob = launch {
                                offsetX.animateTo(
                                    targetValue = nudgePx,
                                    animationSpec = tween(durationMillis = 70, easing = FastOutSlowInEasing)
                                )
                                offsetX.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = 0.38f,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                        }
                        IconGesture.NudgeUp -> {
                            gestureJob?.cancel()
                            gestureJob = launch {
                                offsetY.animateTo(
                                    targetValue = -nudgePx,
                                    animationSpec = tween(durationMillis = 70, easing = FastOutSlowInEasing)
                                )
                                offsetY.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = 0.38f,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                        }
                        IconGesture.NudgeDown -> {
                            gestureJob?.cancel()
                            gestureJob = launch {
                                offsetY.animateTo(
                                    targetValue = nudgePx,
                                    animationSpec = tween(durationMillis = 70, easing = FastOutSlowInEasing)
                                )
                                offsetY.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = 0.38f,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                        }
                        IconGesture.Rotate90 -> {
                            targetRotation += 90f
                            gestureJob?.cancel()
                            gestureJob = launch {
                                rotation.animateTo(
                                    targetValue = targetRotation,
                                    animationSpec = spring(
                                        dampingRatio = 0.45f,
                                        stiffness = 380f
                                    )
                                )
                            }
                        }
                        IconGesture.Spin360 -> {
                            targetRotation += 360f
                            gestureJob?.cancel()
                            gestureJob = launch {
                                rotation.animateTo(
                                    targetValue = targetRotation,
                                    animationSpec = spring(
                                        dampingRatio = 0.55f,
                                        stiffness = 220f
                                    )
                                )
                            }
                        }
                        IconGesture.Shake -> {
                            gestureJob?.cancel()
                            gestureJob = launch {
                                val steps = listOf(-16f, 14f, -10f, 6f, 0f)
                                for (angle in steps) {
                                    rotation.animateTo(
                                        targetValue = angle,
                                        animationSpec = tween(durationMillis = 45, easing = FastOutSlowInEasing)
                                    )
                                }
                            }
                        }
                        IconGesture.Tilt -> {
                            gestureJob?.cancel()
                            gestureJob = launch {
                                rotation.animateTo(
                                    targetValue = -18f,
                                    animationSpec = tween(durationMillis = 75, easing = FastOutSlowInEasing)
                                )
                                rotation.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = 0.38f,
                                        stiffness = Spring.StiffnessMedium
                                    )
                                )
                            }
                        }
                        IconGesture.Jump -> {
                            gestureJob?.cancel()
                            gestureJob = launch {
                                offsetY.animateTo(
                                    targetValue = -jumpPx,
                                    animationSpec = tween(durationMillis = 80, easing = FastOutSlowInEasing)
                                )
                                offsetY.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = 0.34f,
                                        stiffness = Spring.StiffnessMedium
                                    )
                                )
                            }
                        }
                        IconGesture.Pop -> {
                            gestureJob?.cancel()
                            gestureJob = launch {
                                scaleDelta.animateTo(
                                    targetValue = 0.28f,
                                    animationSpec = tween(durationMillis = 70, easing = FastOutSlowInEasing)
                                )
                                scaleDelta.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = 0.34f,
                                        stiffness = Spring.StiffnessMedium
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        this.graphicsLayer {
            translationX = offsetX.value
            translationY = offsetY.value
            rotationZ = rotation.value
            val s = 1f + scaleDelta.value
            scaleX = s
            scaleY = s
        }
    }
}

/**
 * Reusable Expressive icon button with:
 * - [expressivePress] at 0.85f (unchanged rebound 0.30f)
 * - Circle -> rounded square -> circle morph that completes even on a quick tap
 * - Optional [gesture] applied solely to the inner icon
 *
 * Preserves size, touch target, contentDescription, testTag, enabled state, colors, and immediate action.
 */
@Composable
fun AlcanciaIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    gesture: IconGesture = IconGesture.None,
    pressedScale: Float = 0.85f,
    visualSize: Dp = 40.dp,
    enforceMinTouchTarget: Boolean = true,
    containerColor: Color = Color.Transparent,
    contentColor: Color = LocalContentColor.current,
    disabledContainerColor: Color = containerColor,
    disabledContentColor: Color = contentColor.copy(alpha = 0.38f),
    border: BorderStroke? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable (iconModifier: Modifier) -> Unit
) {
    val shapeProgress = remember(interactionSource) { Animatable(0f) }
    val morphShape = remember(shapeProgress) {
        MorphingCircleSquareShape { shapeProgress.value }
    }

    LaunchedEffect(interactionSource) {
        shapeProgress.snapTo(0f)
        var pressJob: Job? = null
        var releaseJob: Job? = null

        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    releaseJob?.cancel()
                    releaseJob = null
                    pressJob?.cancel()
                    pressJob = launch {
                        shapeProgress.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 90, easing = FastOutSlowInEasing)
                        )
                    }
                }
                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    val activePressJob = pressJob
                    releaseJob?.cancel()
                    releaseJob = launch {
                        activePressJob?.join()
                        shapeProgress.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = 0.45f,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                    }
                }
            }
        }
    }

    val effectiveContainerColor = if (enabled) containerColor else disabledContainerColor
    val effectiveContentColor = if (enabled) contentColor else disabledContentColor
    val touchTargetModifier = if (enforceMinTouchTarget) Modifier.minimumInteractiveComponentSize() else Modifier

    Box(
        modifier = modifier
            .then(touchTargetModifier)
            .size(visualSize)
            .expressivePress(interactionSource, pressedScale = pressedScale)
            .graphicsLayer {
                shape = morphShape
                clip = true
            }
            .background(effectiveContainerColor, morphShape)
            .then(if (border != null) Modifier.border(border, morphShape) else Modifier)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides effectiveContentColor) {
            content(Modifier.iconGesture(interactionSource, gesture))
        }
    }
}
