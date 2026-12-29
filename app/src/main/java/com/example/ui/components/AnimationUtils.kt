package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.floor

private const val EXPRESSIVE_PRESS_REBOUND_DAMPING = 0.30f

/**
 * Coherent Material 3 Expressive spring language shared across Inicio and navigation.
 * Spatial springs allow controlled elasticity; Effects springs are critically damped
 * so opacity/color transitions never flicker or overshoot.
 */
object ExpressiveMotion {
    val SpatialFast: SpringSpec<Float> = spring(
        dampingRatio = 0.56f,
        stiffness = 420f
    )
    val SpatialDefault: SpringSpec<Float> = spring(
        dampingRatio = 0.58f,
        stiffness = 280f
    )
    val SpatialSlow: SpringSpec<Float> = spring(
        dampingRatio = 0.52f,
        stiffness = 200f
    )
    val SpatialBouncy: SpringSpec<Float> = spring(
        dampingRatio = EXPRESSIVE_PRESS_REBOUND_DAMPING,
        stiffness = 320f
    )
    val SpatialDpDefault: SpringSpec<Dp> = spring(
        dampingRatio = 0.58f,
        stiffness = 280f
    )
    val EffectsFast: SpringSpec<Float> = spring(
        dampingRatio = 1f,
        stiffness = 620f
    )
    val EffectsDefault: SpringSpec<Float> = spring(
        dampingRatio = 1f,
        stiffness = 340f
    )
    val CounterSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.86f,
        stiffness = 260f
    )
}

/**
 * Reusable Material 3 Expressive springs calibrated slightly above standard
 * for crisp, tactile rebound without exaggeration.
 */
val ExpressiveSpringFloat: SpringSpec<Float> = ExpressiveMotion.SpatialDefault

val ExpressiveSpringDp: SpringSpec<Dp> = ExpressiveMotion.SpatialDpDefault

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
    val animationsEnabled = rememberSystemAnimationsEnabled()
    val scale = remember(interactionSource) { Animatable(1f) }
    val currentPressedScale by rememberUpdatedState(pressedScale)

    LaunchedEffect(interactionSource, animationsEnabled) {
        scale.snapTo(1f)
        if (!animationsEnabled) return@LaunchedEffect
        var pressJob: Job? = null
        var reboundJob: Job? = null

        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    reboundJob?.cancel()
                    reboundJob = null
                    pressJob?.cancel()
                    pressJob = launch {
                        scale.animateTo(
                            targetValue = currentPressedScale,
                            animationSpec = ExpressiveMotion.EffectsFast
                        )
                    }
                }
                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    val activePressJob = pressJob
                    reboundJob?.cancel()
                    reboundJob = launch {
                        activePressJob?.join()
                        scale.animateTo(
                            targetValue = 1f,
                            animationSpec = ExpressiveMotion.SpatialBouncy
                        )
                    }
                }
            }
        }
    }

    this.graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}

/**
 * One-shot spring pop when [triggerKey] changes (skips initial composition).
 * Zero idle work and completely bypassed when system animations are disabled.
 */
fun Modifier.expressiveBump(
    triggerKey: Any?,
    peakScale: Float = 1.055f
): Modifier = composed {
    val animationsEnabled = rememberSystemAnimationsEnabled()
    if (!animationsEnabled) return@composed this

    val scale = remember { Animatable(1f) }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(triggerKey, animationsEnabled) {
        if (!initialized) {
            initialized = true
            return@LaunchedEffect
        }
        scale.snapTo(1f)
        scale.animateTo(
            targetValue = peakScale,
            animationSpec = ExpressiveMotion.EffectsFast
        )
        scale.animateTo(
            targetValue = 1f,
            animationSpec = ExpressiveMotion.SpatialBouncy
        )
    }

    this.graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}

/**
 * Staggered spring cascade entrance for bento cards and list groups.
 * Returns immediately with final state when system animations are disabled.
 */
fun Modifier.expressiveStaggeredEntrance(
    stepIndex: Int,
    delayPerStepMs: Long = 55L,
    maxSteps: Int = 6
): Modifier = composed {
    val animationsEnabled = rememberSystemAnimationsEnabled()
    if (!animationsEnabled) return@composed this

    var hasPlayed by rememberSaveable { mutableStateOf(false) }
    if (hasPlayed) return@composed this

    val clampedStep = stepIndex.coerceIn(0, maxSteps)
    val alpha = remember { Animatable(0f) }
    val offsetY = remember { Animatable(24f) }
    val scale = remember { Animatable(0.955f) }

    LaunchedEffect(Unit) {
        if (hasPlayed) return@LaunchedEffect
        hasPlayed = true
        if (clampedStep > 0) {
            delay(clampedStep * delayPerStepMs)
        }
        launch {
            alpha.animateTo(
                targetValue = 1f,
                animationSpec = ExpressiveMotion.EffectsDefault
            )
        }
        launch {
            offsetY.animateTo(
                targetValue = 0f,
                animationSpec = ExpressiveMotion.SpatialDefault
            )
        }
        launch {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = ExpressiveMotion.SpatialDefault
            )
        }
    }

    this.graphicsLayer {
        this.alpha = alpha.value.coerceIn(0f, 1f)
        translationY = offsetY.value
        scaleX = scale.value
        scaleY = scale.value
    }
}

/**
 * Subtle fade + scale entrance for cards and containers using [ExpressiveSoftSpring].
 */
fun Modifier.expressiveEntrance(
    enabled: Boolean = true,
    initialScale: Float = 0.97f
): Modifier = composed {
    if (!enabled || !rememberSystemAnimationsEnabled()) return@composed this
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
 * Draw-layer odometer-style rolling text counter for formatted currency strings.
 * - Shrinks font size automatically so long amounts never overflow or clip.
 * - Rolls changed digits vertically in the draw layer without recomposing per frame.
 * - Supports negative values and renders the exact [formattedText] string when settled.
 */
@Composable
fun RollingCounterText(
    formattedText: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    numericValue: Double? = null,
    animationsEnabled: Boolean = true,
    minFontSizeSp: Float = 18f
) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    var previousText by remember { mutableStateOf(formattedText) }
    var previousNumericValue by remember { mutableStateOf(numericValue) }
    var rollDirection by remember { mutableStateOf(1f) }
    val rollProgress = remember { Animatable(1f) }

    LaunchedEffect(formattedText, numericValue, animationsEnabled) {
        if (formattedText == previousText) {
            previousNumericValue = numericValue
            return@LaunchedEffect
        }
        val oldNum = previousNumericValue
        val newNum = numericValue
        rollDirection = if (oldNum != null && newNum != null) {
            if (newNum >= oldNum) 1f else -1f
        } else {
            1f
        }
        if (!animationsEnabled) {
            previousText = formattedText
            previousNumericValue = numericValue
            rollProgress.snapTo(1f)
            return@LaunchedEffect
        }
        rollProgress.snapTo(0f)
        rollProgress.animateTo(
            targetValue = 1f,
            animationSpec = ExpressiveMotion.CounterSpring
        )
        previousText = formattedText
        previousNumericValue = numericValue
    }

    val baseStyle = remember(style, color) {
        style.copy(
            color = color,
            fontFeatureSettings = style.fontFeatureSettings ?: "tnum"
        )
    }
    val baseFontSizeSp = if (baseStyle.fontSize.isSp) baseStyle.fontSize.value else 44f

    var measuredWidthPx by remember { mutableFloatStateOf(0f) }

    val resolvedStyle = remember(formattedText, previousText, measuredWidthPx, baseStyle, baseFontSizeSp, minFontSizeSp) {
        if (measuredWidthPx <= 0f) {
            baseStyle
        } else {
            val baseMeasured = textMeasurer.measure(
                text = formattedText,
                style = baseStyle,
                maxLines = 1,
                softWrap = false
            )
            val fittedSp = if (baseMeasured.size.width > measuredWidthPx) {
                (baseFontSizeSp * (measuredWidthPx / baseMeasured.size.width) * 0.96f)
                    .coerceIn(minFontSizeSp, baseFontSizeSp)
            } else {
                baseFontSizeSp
            }
            var candidate = baseStyle.copy(fontSize = fittedSp.sp)
            val check = textMeasurer.measure(
                text = formattedText,
                style = candidate,
                maxLines = 1,
                softWrap = false
            )
            if (check.size.width > measuredWidthPx && fittedSp > minFontSizeSp) {
                val tightSp = (fittedSp * (measuredWidthPx / check.size.width) * 0.98f)
                    .coerceIn(minFontSizeSp, fittedSp)
                candidate = baseStyle.copy(fontSize = tightSp.sp)
            }
            candidate
        }
    }

    Box(
        modifier = modifier
            .onSizeChanged { size ->
                val newW = size.width.toFloat()
                if (newW > 0f && newW != measuredWidthPx) {
                    measuredWidthPx = newW
                }
            }
            .semantics {
                contentDescription = formattedText
            },
        contentAlignment = Alignment.Center
    ) {

        val finalLayout = remember(formattedText, resolvedStyle) {
            textMeasurer.measure(
                text = formattedText,
                style = resolvedStyle,
                maxLines = 1,
                softWrap = false
            )
        }
        val oldLayout = remember(previousText, resolvedStyle) {
            textMeasurer.measure(
                text = previousText,
                style = resolvedStyle,
                maxLines = 1,
                softWrap = false
            )
        }
        val digitLayouts = remember(resolvedStyle) {
            List(10) { d ->
                textMeasurer.measure(
                    text = d.toString(),
                    style = resolvedStyle,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
        val charLayouts = remember(formattedText, previousText, resolvedStyle) {
            val uniqueChars = (formattedText + previousText).toSet()
            uniqueChars.associateWith { ch ->
                textMeasurer.measure(
                    text = ch.toString(),
                    style = resolvedStyle,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        val lineHeightPx = finalLayout.size.height.toFloat().coerceAtLeast(1f)
        val canvasHeightDp = with(density) { (lineHeightPx * 1.18f).toDp() }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(canvasHeightDp)
        ) {
            val p = rollProgress.value.coerceIn(0f, 1f)
            val dir = rollDirection
            val oldStr = previousText
            val newStr = formattedText

            val isStart = baseStyle.textAlign == TextAlign.Start || baseStyle.textAlign == TextAlign.Left
            val isEnd = baseStyle.textAlign == TextAlign.End || baseStyle.textAlign == TextAlign.Right

            if (p >= 0.999f || oldStr == newStr) {
                val x = when {
                    isStart -> 0f
                    isEnd -> (size.width - finalLayout.size.width).coerceAtLeast(0f)
                    else -> (size.width - finalLayout.size.width) / 2f
                }
                val y = (size.height - finalLayout.size.height) / 2f
                drawText(
                    textLayoutResult = finalLayout,
                    topLeft = Offset(x, y)
                )
                return@Canvas
            }

            val totalWidth = oldLayout.size.width + (finalLayout.size.width - oldLayout.size.width) * p
            val baseY = (size.height - lineHeightPx) / 2f
            val stepY = lineHeightPx * 0.95f

            val maxLen = maxOf(oldStr.length, newStr.length)
            val oldWidths = FloatArray(oldStr.length) { i ->
                oldLayout.getBoundingBox(i).width
            }
            val newWidths = FloatArray(newStr.length) { i ->
                finalLayout.getBoundingBox(i).width
            }

            // Right-align characters relative to the block end so decimal and ones columns stay anchored during roll
            var cursorRight = when {
                isStart -> totalWidth
                isEnd -> size.width
                else -> (size.width + totalWidth) / 2f
            }

            clipRect(left = 0f, top = 0f, right = size.width, bottom = size.height) {
                for (offsetFromRight in 0 until maxLen) {
                    val newIdx = newStr.length - 1 - offsetFromRight
                    val oldIdx = oldStr.length - 1 - offsetFromRight
                    val newChar = if (newIdx >= 0) newStr[newIdx] else null
                    val oldChar = if (oldIdx >= 0) oldStr[oldIdx] else null

                    val oldW = if (oldIdx >= 0) oldWidths[oldIdx] else 0f
                    val newW = if (newIdx >= 0) newWidths[newIdx] else 0f
                    val slotW = oldW + (newW - oldW) * p
                    val charX = cursorRight - slotW
                    cursorRight -= slotW

                    when {
                        newChar == oldChar && newChar != null -> {
                            val layout = charLayouts[newChar] ?: continue
                            drawText(
                                textLayoutResult = layout,
                                topLeft = Offset(charX, baseY)
                            )
                        }
                        newChar != null && oldChar != null && newChar.isDigit() && oldChar.isDigit() -> {
                            val fromD = oldChar - '0'
                            val toD = newChar - '0'
                            val steps = if (dir >= 0f) {
                                (toD - fromD + 10) % 10
                            } else {
                                (fromD - toD + 10) % 10
                            }
                            if (steps == 0) {
                                drawText(
                                    textLayoutResult = digitLayouts[toD],
                                    topLeft = Offset(charX, baseY)
                                )
                            } else {
                                val pos = steps * p
                                val stepIdx = floor(pos).toInt().coerceIn(0, steps)
                                val frac = pos - stepIdx
                                val curDigit = if (dir >= 0f) {
                                    (fromD + stepIdx) % 10
                                } else {
                                    (fromD - stepIdx + 100) % 10
                                }
                                val nextDigit = if (dir >= 0f) {
                                    (fromD + (stepIdx + 1).coerceAtMost(steps)) % 10
                                } else {
                                    (fromD - (stepIdx + 1).coerceAtMost(steps) + 100) % 10
                                }
                                val curLayout = digitLayouts[curDigit]
                                val nextLayout = digitLayouts[nextDigit]
                                val curOffsetY = baseY - dir * frac * stepY
                                val nextOffsetY = baseY + dir * (1f - frac) * stepY
                                val curAlpha = (1f - frac).coerceIn(0f, 1f)
                                val nextAlpha = frac.coerceIn(0f, 1f)

                                if (curAlpha > 0.01f) {
                                    drawText(
                                        textLayoutResult = curLayout,
                                        color = color.copy(alpha = color.alpha * curAlpha),
                                        topLeft = Offset(charX, curOffsetY)
                                    )
                                }
                                if (nextAlpha > 0.01f && curDigit != nextDigit) {
                                    drawText(
                                        textLayoutResult = nextLayout,
                                        color = color.copy(alpha = color.alpha * nextAlpha),
                                        topLeft = Offset(charX, nextOffsetY)
                                    )
                                }
                            }
                        }
                        else -> {
                            if (oldChar != null) {
                                val oldLayoutChar = charLayouts[oldChar]
                                if (oldLayoutChar != null && p < 0.99f) {
                                    drawText(
                                        textLayoutResult = oldLayoutChar,
                                        color = color.copy(alpha = color.alpha * (1f - p)),
                                        topLeft = Offset(charX, baseY - dir * p * stepY * 0.55f)
                                    )
                                }
                            }
                            if (newChar != null) {
                                val newLayoutChar = charLayouts[newChar]
                                if (newLayoutChar != null && p > 0.01f) {
                                    drawText(
                                        textLayoutResult = newLayoutChar,
                                        color = color.copy(alpha = color.alpha * p),
                                        topLeft = Offset(charX, baseY + dir * (1f - p) * stepY * 0.55f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Shared asymmetric organic corner shapes used across Phase 1B secondary surfaces.
 * Never includes a coin slot — that belongs exclusively to Inicio's balance cookie.
 */
object ExpressiveCornerShapes {
    val AsymmetricPill: Shape = RoundedCornerShape(
        topStartPercent = 50,
        topEndPercent = 24,
        bottomStartPercent = 24,
        bottomEndPercent = 50
    )
    val AsymmetricBadge: Shape = RoundedCornerShape(
        topStart = 20.dp,
        topEnd = 10.dp,
        bottomStart = 10.dp,
        bottomEnd = 20.dp
    )
    val AsymmetricLargeEmblem: Shape = RoundedCornerShape(
        topStart = 44.dp,
        topEnd = 24.dp,
        bottomStart = 24.dp,
        bottomEnd = 44.dp
    )
    val AsymmetricKey: Shape = RoundedCornerShape(
        topStart = 28.dp,
        topEnd = 18.dp,
        bottomStart = 18.dp,
        bottomEnd = 28.dp
    )
    val AsymmetricKeyPressed: Shape = RoundedCornerShape(14.dp)
}

/**
 * One-shot damped horizontal shake triggered whenever [triggerCount] increments (> 0).
 * Completely bypassed when system animations are disabled.
 */
fun Modifier.expressiveShake(
    triggerCount: Int,
    amplitudeDp: Dp = 10.dp
): Modifier = composed {
    val animationsEnabled = rememberSystemAnimationsEnabled()
    val density = LocalDensity.current
    val offsetX = remember { Animatable(0f) }

    LaunchedEffect(triggerCount, animationsEnabled) {
        if (triggerCount <= 0 || !animationsEnabled) {
            offsetX.snapTo(0f)
            return@LaunchedEffect
        }
        val ampPx = with(density) { amplitudeDp.toPx() }
        val targets = floatArrayOf(-ampPx, ampPx * 0.85f, -ampPx * 0.6f, ampPx * 0.35f, -ampPx * 0.15f, 0f)
        for (t in targets) {
            offsetX.animateTo(
                targetValue = t,
                animationSpec = tween(durationMillis = 48)
            )
        }
    }

    this.graphicsLayer {
        translationX = offsetX.value
    }
}

/**
 * Full-screen Container Transform / origin-expanding dialog that expands smoothly from [originBounds]
 * to [contentAlignment], dims the entire viewport, and reverses cleanly back to the origin on dismiss.
 * Immediately snaps when system "Remove animations" is enabled.
 */
@Composable
fun ExpressiveOriginDialog(
    visible: Boolean,
    originBounds: Rect?,
    scrimColor: Color,
    onDismissRequest: () -> Unit,
    onDismissFinished: () -> Unit,
    contentAlignment: Alignment = Alignment.Center,
    contentPadding: Dp = 16.dp,
    clipShape: Shape = RoundedCornerShape(32.dp),
    content: @Composable BoxScope.(progress: Float, requestClose: () -> Unit) -> Unit
) {
    val animationsEnabled = rememberSystemAnimationsEnabled()
    val progress = remember { Animatable(if (animationsEnabled) 0f else 1f) }
    val exitAlpha = remember { Animatable(if (animationsEnabled) 0f else 1f) }
    var isClosing by remember { mutableStateOf(false) }
    var hasDismissed by remember { mutableStateOf(false) }
    var destBounds by remember { mutableStateOf<Rect?>(null) }

    fun requestClose() {
        if (isClosing || hasDismissed) return
        if (!animationsEnabled) {
            hasDismissed = true
            onDismissFinished()
            return
        }
        isClosing = true
    }

    LaunchedEffect(visible, animationsEnabled) {
        if (!visible) return@LaunchedEffect
        isClosing = false
        hasDismissed = false
        if (!animationsEnabled) {
            progress.snapTo(1f)
            exitAlpha.snapTo(1f)
        } else {
            progress.snapTo(0f)
            exitAlpha.snapTo(0f)
            launch {
                exitAlpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing)
                )
            }
            launch {
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.74f,
                        stiffness = 320f
                    )
                )
            }
        }
    }

    LaunchedEffect(isClosing, animationsEnabled) {
        if (!isClosing || hasDismissed) return@LaunchedEffect
        if (!animationsEnabled) {
            progress.snapTo(0f)
            exitAlpha.snapTo(0f)
        } else {
            val fadeJob = launch {
                exitAlpha.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
                )
            }
            val shrinkJob = launch {
                progress.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 145, easing = FastOutSlowInEasing)
                )
            }
            fadeJob.join()
            shrinkJob.join()
        }
        if (!hasDismissed) {
            hasDismissed = true
            onDismissFinished()
        }
    }

    if (!visible || hasDismissed) return

    Dialog(
        onDismissRequest = {
            onDismissRequest()
            requestClose()
        },
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val p = progress.value
        val clampedP = p.coerceIn(0f, 1f)
        val a = exitAlpha.value.coerceIn(0f, 1f)
        val visualProgress = (clampedP * a).coerceIn(0f, 1f)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(scrimColor.copy(alpha = scrimColor.alpha * a))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    onDismissRequest()
                    requestClose()
                }
                .padding(contentPadding),
            contentAlignment = contentAlignment
        ) {
            // Un-transformed anchor captures exact resting destination coordinates in root space
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coords ->
                        val b = coords.boundsInRoot()
                        if (b.width > 1f && b.height > 1f) {
                            destBounds = b
                        }
                    }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            val dest = destBounds
                            val src = originBounds
                            clip = true
                            shape = clipShape
                            if (animationsEnabled && src != null && dest != null && dest.width > 1f && dest.height > 1f) {
                                val inv = 1f - p
                                translationX = (src.center.x - dest.center.x) * inv
                                translationY = (src.center.y - dest.center.y) * inv
                                val sx = (src.width / dest.width).coerceIn(0.28f, 1f)
                                val sy = (src.height / dest.height).coerceIn(0.28f, 1f)
                                scaleX = sx + (1f - sx) * p
                                scaleY = sy + (1f - sy) * p
                                transformOrigin = TransformOrigin.Center
                                alpha = a
                            } else if (animationsEnabled) {
                                val s = 0.90f + 0.10f * p
                                scaleX = s
                                scaleY = s
                                translationY = (1f - p) * 32f
                                alpha = a
                            } else {
                                alpha = if (hasDismissed) 0f else 1f
                            }
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { /* consume clicks inside modal card */ }
                ) {
                    content(visualProgress, ::requestClose)
                }
            }
        }
    }
}

/**
 * Three organic shapes bouncing in sequence while thinking.
 * Uses a coroutine step loop only while mounted and pauses immediately when [animationsEnabled] is false.
 */
@Composable
fun ExpressiveThinkingDots(
    color: Color,
    animationsEnabled: Boolean = rememberSystemAnimationsEnabled(),
    dotSize: Dp = 9.dp,
    modifier: Modifier = Modifier
) {
    var activeIdx by remember { mutableIntStateOf(0) }

    LaunchedEffect(animationsEnabled) {
        if (!animationsEnabled) {
            activeIdx = 0
            return@LaunchedEffect
        }
        while (true) {
            delay(280L)
            activeIdx = (activeIdx + 1) % 3
        }
    }

    val shapes = remember {
        listOf(
            CircleShape,
            RoundedCornerShape(3.dp),
            ExpressiveCornerShapes.AsymmetricPill
        )
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        for (i in 0..2) {
            val isActive = animationsEnabled && activeIdx == i
            val offsetY by animateFloatAsState(
                targetValue = if (isActive) -5f else 0f,
                animationSpec = if (!animationsEnabled) snap() else ExpressiveMotion.SpatialBouncy,
                label = "thinking_dot_y_$i"
            )
            val scale by animateFloatAsState(
                targetValue = if (isActive) 1.22f else 0.90f,
                animationSpec = if (!animationsEnabled) snap() else ExpressiveMotion.SpatialFast,
                label = "thinking_dot_scale_$i"
            )
            val alpha by animateFloatAsState(
                targetValue = if (!animationsEnabled || isActive) 0.95f else 0.42f,
                animationSpec = if (!animationsEnabled) snap() else ExpressiveMotion.EffectsFast,
                label = "thinking_dot_alpha_$i"
            )
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .graphicsLayer {
                        translationY = offsetY
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                    }
                    .clip(shapes[i])
                    .background(color)
            )
        }
    }
}

/**
 * Shared borderless destructive confirmation dialog matching Inicio's "¿Borrar este movimiento?"
 * animation and layout: asymmetric "!" badge, large title, summary card slot, large error confirm
 * button, and cancel button below. Separated strictly by surface elevation and dimmed scrim.
 */
@Composable
fun ExpressiveDeleteConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String,
    cancelLabel: String,
    containerColor: Color,
    summaryCardColor: Color,
    scrimColor: Color,
    titleColor: Color,
    bodyColor: Color,
    cancelColor: Color,
    errorColor: Color,
    errorContentColor: Color,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    originBounds: Rect? = null,
    confirmTestTag: String? = null,
    cancelTestTag: String? = null,
    onBeforeConfirm: () -> Unit = {},
    onBeforeCancel: () -> Unit = {},
    summaryContent: @Composable () -> Unit
) {
    var pendingDeleteConfirm by remember { mutableStateOf(false) }

    ExpressiveOriginDialog(
        visible = true,
        originBounds = originBounds,
        scrimColor = scrimColor,
        onDismissRequest = { pendingDeleteConfirm = false },
        onDismissFinished = {
            val shouldDelete = pendingDeleteConfirm
            pendingDeleteConfirm = false
            if (shouldDelete) {
                onConfirm()
            } else {
                onDismiss()
            }
        },
        contentAlignment = Alignment.Center,
        contentPadding = 20.dp
    ) { progress, requestClose ->
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(32.dp),
            color = containerColor,
            shadowElevation = (12f * progress).dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(ExpressiveCornerShapes.AsymmetricBadge)
                        .background(errorColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "!",
                        color = errorContentColor,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Text(
                    text = title,
                    fontSize = 26.sp,
                    lineHeight = 31.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = titleColor
                )

                Text(
                    text = body,
                    fontSize = 14.sp,
                    color = bodyColor
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(summaryCardColor)
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    summaryContent()
                }

                Spacer(modifier = Modifier.height(4.dp))

                val confirmInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = {
                        onBeforeConfirm()
                        pendingDeleteConfirm = true
                        requestClose()
                    },
                    interactionSource = confirmInteraction,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = errorColor,
                        contentColor = errorContentColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .expressivePress(confirmInteraction, pressedScale = 0.95f)
                        .then(if (confirmTestTag != null) Modifier.testTag(confirmTestTag) else Modifier)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = errorContentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = confirmLabel,
                        color = errorContentColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                TextButton(
                    onClick = {
                        onBeforeCancel()
                        pendingDeleteConfirm = false
                        requestClose()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .then(if (cancelTestTag != null) Modifier.testTag(cancelTestTag) else Modifier)
                ) {
                    Text(
                        text = cancelLabel,
                        color = cancelColor,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}


