package com.example.ui.components

import android.content.Context
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.rectangle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.util.LocalAlcanciaHaptics
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val SHAPE_PRESS_SCALE = 0.86f
private const val SHAPE_REBOUND_DAMPING = 0.30f

/**
 * Shared ordered catalog of Material 3 Expressive shapes matching the app's balance hero.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun expressiveShapeList(): List<RoundedPolygon> = listOf(
    MaterialShapes.Cookie9Sided,
    MaterialShapes.Flower,
    MaterialShapes.Sunny,
    MaterialShapes.Clover4Leaf
)

/**
 * Swappable 4-shape catalog for Inicio's coin-slot balance cookie:
 * Cookie (Galleta), Clover (Trébol), Sun (Sol), and pillowy Cushion (Cojín).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal fun expressiveHeroShapeList(): List<RoundedPolygon> {
    val cushion = RoundedPolygon.rectangle(
        width = 0.92f,
        height = 0.92f,
        rounding = CornerRounding(radius = 0.30f, smoothing = 0.7f)
    ).normalized()
    return listOf(
        MaterialShapes.Cookie9Sided,
        MaterialShapes.Clover4Leaf,
        MaterialShapes.Sunny,
        cushion
    )
}

/**
 * Deterministic shape index (0..3) derived strictly from [goalId].
 */
fun goalShapeIndexForId(goalId: Long): Int = ((goalId % 4L + 4L) % 4L).toInt()

private fun wcagContrastRatio(c1: Color, c2: Color): Float {
    val l1 = c1.luminance()
    val l2 = c2.luminance()
    val lighter = maxOf(l1, l2)
    val darker = minOf(l1, l2)
    return (lighter + 0.05f) / (darker + 0.05f)
}

/**
 * Picks [preferred] when it meets WCAG AA (4.5:1) against [background],
 * otherwise selects whichever of [lightFallback] or [darkFallback] contrasts best.
 */
fun expressiveContrastTextColor(
    background: Color,
    preferred: Color,
    lightFallback: Color = Color.White,
    darkFallback: Color = Color.Black
): Color {
    if (wcagContrastRatio(preferred, background) >= 4.5f) return preferred
    val lightRatio = wcagContrastRatio(lightFallback, background)
    val darkRatio = wcagContrastRatio(darkFallback, background)
    return if (lightRatio >= darkRatio) lightFallback else darkFallback
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun buildShapeMorphs(): List<Morph> {
    val shapes = expressiveShapeList()
    return List(shapes.size) { index ->
        Morph(shapes[index], shapes[(index + 1) % shapes.size])
    }
}

private fun readSystemAnimationsEnabled(context: Context): Boolean {
    return try {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) > 0f
    } catch (_: Exception) {
        true
    }
}

/**
 * Observes system "Remove animations" (ANIMATOR_DURATION_SCALE) across lifecycle resumes.
 */
@Composable
fun rememberSystemAnimationsEnabled(): Boolean {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var enabled by remember(context) { mutableStateOf(readSystemAnimationsEnabled(context)) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START || event == Lifecycle.Event.ON_RESUME) {
                enabled = readSystemAnimationsEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    return enabled
}

/**
 * Static MaterialShapes silhouette badge used for subtle headers and small goal icons.
 * Drawn strictly in Canvas with zero frame overhead.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StaticExpressiveShape(
    shapeIndex: Int,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    content: @Composable () -> Unit = {}
) {
    val morph = remember(shapeIndex) {
        val shapes = expressiveShapeList()
        val safeIdx = ((shapeIndex % shapes.size) + shapes.size) % shapes.size
        Morph(shapes[safeIdx], shapes[safeIdx])
    }
    val reusablePath = remember { Path() }
    val reusableMatrix = remember { Matrix() }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sidePx = this.size.minDimension
            reusablePath.reset()
            morph.toPath(progress = 0f, path = reusablePath)
            reusableMatrix.reset()
            reusableMatrix.translate(
                x = (this.size.width - sidePx) / 2f,
                y = (this.size.height - sidePx) / 2f
            )
            reusableMatrix.scale(x = sidePx, y = sidePx)
            reusablePath.transform(reusableMatrix)
            drawPath(path = reusablePath, color = color)
        }
        content()
    }
}

/**
 * Small goal emblem displaying the goal's emoji inside its stable MaterialShape silhouette.
 */
@Composable
fun GoalShapeBadge(
    goalId: Long,
    emoji: String,
    containerColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    emojiFontSize: TextUnit = 15.sp
) {
    val displayEmoji = emoji.ifBlank { "🎯" }
    StaticExpressiveShape(
        shapeIndex = goalShapeIndexForId(goalId),
        color = containerColor,
        size = size,
        modifier = modifier
    ) {
        Text(
            text = displayEmoji,
            fontSize = emojiFontSize,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

/**
 * MaterialShapes progress silhouette that fills bottom-to-top clipped to the exact shape bounds.
 * Dual-pass clipRect text drawing ensures the percentage stays crisp and legible in both
 * the unfilled and filled portions even around 50%.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun GoalShapeProgress(
    goalId: Long,
    progress: Float,
    size: Dp,
    trackColor: Color,
    fillColor: Color,
    unfilledTextColor: Color,
    filledTextColor: Color,
    modifier: Modifier = Modifier,
    percentageFontSize: TextUnit = 16.sp
) {
    val animationsEnabled = rememberSystemAnimationsEnabled()
    val clampedProgress = progress.coerceIn(0f, 1f)
    val percentage = (clampedProgress * 100).toInt()
    val percentageText = "$percentage%"

    val animatedProgress = remember { Animatable(clampedProgress) }
    LaunchedEffect(clampedProgress, animationsEnabled) {
        if (!animationsEnabled) {
            animatedProgress.snapTo(clampedProgress)
        } else {
            animatedProgress.animateTo(
                targetValue = clampedProgress,
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
    }

    val morph = remember(goalId) {
        val shapes = expressiveShapeList()
        val idx = goalShapeIndexForId(goalId)
        Morph(shapes[idx], shapes[idx])
    }
    val reusablePath = remember { Path() }
    val reusableMatrix = remember { Matrix() }

    val textMeasurer = rememberTextMeasurer()
    val textStyle = remember(percentageFontSize) {
        TextStyle(
            fontSize = percentageFontSize,
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum",
            textAlign = TextAlign.Center
        )
    }
    val textLayout = remember(percentageText, textStyle) {
        textMeasurer.measure(
            text = percentageText,
            style = textStyle,
            maxLines = 1,
            softWrap = false
        )
    }

    val colorScheme = MaterialTheme.colorScheme
    val effectiveUnfilledTextColor = remember(
        unfilledTextColor,
        trackColor,
        colorScheme.background,
        colorScheme.onBackground
    ) {
        if (wcagContrastRatio(unfilledTextColor, trackColor) >= 4.5f) {
            unfilledTextColor
        } else {
            val bgRatio = wcagContrastRatio(colorScheme.background, trackColor)
            val onBgRatio = wcagContrastRatio(colorScheme.onBackground, trackColor)
            if (bgRatio >= onBgRatio) colorScheme.background else colorScheme.onBackground
        }
    }
    val effectiveFilledTextColor = remember(
        filledTextColor,
        fillColor,
        colorScheme.background,
        colorScheme.onBackground
    ) {
        if (wcagContrastRatio(filledTextColor, fillColor) >= 4.5f) {
            filledTextColor
        } else {
            val bgRatio = wcagContrastRatio(colorScheme.background, fillColor)
            val onBgRatio = wcagContrastRatio(colorScheme.onBackground, fillColor)
            if (bgRatio >= onBgRatio) colorScheme.background else colorScheme.onBackground
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .semantics {
                contentDescription = percentageText
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sidePx = this.size.minDimension
            reusablePath.reset()
            morph.toPath(progress = 0f, path = reusablePath)
            reusableMatrix.reset()
            reusableMatrix.translate(
                x = (this.size.width - sidePx) / 2f,
                y = (this.size.height - sidePx) / 2f
            )
            reusableMatrix.scale(x = sidePx, y = sidePx)
            reusablePath.transform(reusableMatrix)

            val bounds = reusablePath.getBounds()
            val fillLevel = animatedProgress.value.coerceIn(0f, 1f)
            val fillTopY = bounds.bottom - (bounds.height * fillLevel)

            // Unfilled silhouette backdrop
            drawPath(path = reusablePath, color = trackColor)

            // Filled portion clipped to exact bottom-to-top height inside silhouette
            if (fillLevel > 0f) {
                clipRect(
                    left = 0f,
                    top = fillTopY,
                    right = this.size.width,
                    bottom = this.size.height
                ) {
                    drawPath(path = reusablePath, color = fillColor)
                }
            }

            val textTopLeft = Offset(
                x = (this.size.width - textLayout.size.width) / 2f,
                y = (this.size.height - textLayout.size.height) / 2f
            )

            // Upper pass: text over unfilled track
            if (fillTopY > 0f) {
                clipRect(
                    left = 0f,
                    top = 0f,
                    right = this.size.width,
                    bottom = fillTopY
                ) {
                    drawText(
                        textLayoutResult = textLayout,
                        color = effectiveUnfilledTextColor,
                        topLeft = textTopLeft
                    )
                }
            }

            // Lower pass: text over filled progress
            if (fillTopY < this.size.height) {
                clipRect(
                    left = 0f,
                    top = fillTopY,
                    right = this.size.width,
                    bottom = this.size.height
                ) {
                    drawText(
                        textLayoutResult = textLayout,
                        color = effectiveFilledTextColor,
                        topLeft = textTopLeft
                    )
                }
            }
        }
    }
}

/**
 * Interactive MaterialShapes figure for empty states.
 * - No continuous rotation.
 * - On tap: squashes to 0.86, rebounds with dampingRatio 0.30, morphs to the next shape,
 *   and plays one AlcanciaHaptics.tick(). Completes cleanly even on a quick tap.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun InteractiveEmptyShape(
    containerColor: Color,
    modifier: Modifier = Modifier,
    initialShapeIndex: Int = 0,
    size: Dp = 68.dp,
    touchTargetSize: Dp = size,
    content: @Composable () -> Unit = {}
) {
    val haptics = LocalAlcanciaHaptics.current
    val animationsEnabled = rememberSystemAnimationsEnabled()
    val scope = rememberCoroutineScope()
    val morphs = remember { buildShapeMorphs() }

    var morphIndex by remember(initialShapeIndex) {
        mutableIntStateOf(((initialShapeIndex % morphs.size) + morphs.size) % morphs.size)
    }
    val morphProgress = remember { Animatable(0f) }
    val pressScale = remember { Animatable(1f) }
    val interactionSource = remember { MutableInteractionSource() }
    var activeMorphJob by remember { mutableStateOf<Job?>(null) }

    val reusablePath = remember { Path() }
    val reusableMatrix = remember { Matrix() }

    LaunchedEffect(interactionSource, animationsEnabled) {
        pressScale.snapTo(1f)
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
                        pressScale.animateTo(
                            targetValue = SHAPE_PRESS_SCALE,
                            animationSpec = tween(durationMillis = 75, easing = FastOutSlowInEasing)
                        )
                    }
                }
                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    val activePressJob = pressJob
                    reboundJob?.cancel()
                    reboundJob = launch {
                        activePressJob?.join()
                        pressScale.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(
                                dampingRatio = SHAPE_REBOUND_DAMPING,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                    }
                }
            }
        }
    }

    val outerSize = if (touchTargetSize > size) touchTargetSize else size
    Box(
        modifier = modifier
            .size(outerSize)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button
            ) {
                haptics.tick()
                val prevJob = activeMorphJob
                activeMorphJob = scope.launch {
                    if (!animationsEnabled) {
                        prevJob?.cancel()
                        morphIndex = (morphIndex + 1) % morphs.size
                        morphProgress.snapTo(0f)
                    } else {
                        if (prevJob?.isActive == true) {
                            prevJob.cancel()
                            morphIndex = (morphIndex + 1) % morphs.size
                        }
                        morphProgress.snapTo(0f)
                        morphProgress.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(
                                dampingRatio = 0.62f,
                                stiffness = 260f
                            )
                        )
                        morphIndex = (morphIndex + 1) % morphs.size
                        morphProgress.snapTo(0f)
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    val s = pressScale.value
                    scaleX = s
                    scaleY = s
                }
        ) {
            val sidePx = this.size.minDimension
            reusablePath.reset()
            morphs[morphIndex].toPath(
                progress = morphProgress.value.coerceIn(0f, 1f),
                path = reusablePath
            )
            reusableMatrix.reset()
            reusableMatrix.translate(
                x = (this.size.width - sidePx) / 2f,
                y = (this.size.height - sidePx) / 2f
            )
            reusableMatrix.scale(x = sidePx, y = sidePx)
            reusablePath.transform(reusableMatrix)
            drawPath(path = reusablePath, color = containerColor)
        }
        content()
    }
}

private data class CelebrationParticle(
    val angleRad: Float,
    val speedFactor: Float,
    val shapeIndex: Int,
    val colorSlot: Int,
    val sizeDp: Float,
    val spinSpeedDegPerSec: Float
)

/**
 * Full-screen celebratory overlay shown once when a deposit completes a goal.
 * - Hero shape starts from the goal's own shape, scales up with bounce, and morphs continuously.
 * - Small MaterialShapes particles burst outward strictly inside Canvas (zero recomposition per frame).
 * - Auto-dismisses after ~2.5s or immediately on tap / Back press.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun GoalCompletionCelebrationOverlay(
    goalId: Long,
    goalName: String,
    goalEmoji: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animationsEnabled = rememberSystemAnimationsEnabled()
    val morphs = remember { buildShapeMorphs() }
    val startIdx = remember(goalId) { goalShapeIndexForId(goalId) }
    val particleMorphs = remember {
        val shapes = expressiveShapeList()
        shapes.map { Morph(it, it) }
    }

    val particles = remember(goalId) {
        val count = 18
        List(count) { i ->
            val baseAngle = (2.0 * PI * i / count).toFloat()
            val jitter = (((i * 37) % 11) - 5) * 0.04f
            CelebrationParticle(
                angleRad = baseAngle + jitter,
                speedFactor = 0.68f + ((i * 23) % 7) * 0.09f,
                shapeIndex = (startIdx + i) % 4,
                colorSlot = i % 3,
                sizeDp = 12f + ((i * 13) % 5) * 3.5f,
                spinSpeedDegPerSec = (if (i % 2 == 0) 1f else -1f) * (140f + (i % 4) * 55f)
            )
        }
    }

    val heroScale = remember { Animatable(if (animationsEnabled) 0.25f else 1f) }
    val overlayAlpha = remember { Animatable(if (animationsEnabled) 0f else 1f) }
    val elapsedMs = remember { mutableFloatStateOf(0f) }

    val reusablePath = remember { Path() }
    val reusableMatrix = remember { Matrix() }

    BackHandler(onBack = onDismiss)

    LaunchedEffect(Unit) {
        if (!animationsEnabled) {
            delay(2500L)
            onDismiss()
            return@LaunchedEffect
        }
        launch {
            overlayAlpha.animateTo(1f, tween(durationMillis = 180))
        }
        launch {
            heroScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.42f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            val totalMs = 2250L
            var startNanos = 0L
            while (elapsedMs.floatValue < totalMs.toFloat()) {
                withFrameNanos { frameNanos ->
                    if (startNanos == 0L) startNanos = frameNanos
                    elapsedMs.floatValue = ((frameNanos - startNanos) / 1_000_000f)
                }
            }
        }
        delay(2250L)
        overlayAlpha.animateTo(0f, tween(durationMillis = 250))
        onDismiss()
    }

    val scheme = MaterialTheme.colorScheme
    val heroFillColor = scheme.primaryContainer
    val heroContentColor = scheme.onPrimaryContainer
    val scrimColor = scheme.scrim.copy(alpha = 0.56f)
    val particleColors = remember(scheme) {
        listOf(scheme.primary, scheme.secondary, scheme.tertiary)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = overlayAlpha.value }
            .background(scrimColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .testTag("goal_celebration_overlay"),
        contentAlignment = Alignment.Center
    ) {
        // Particle burst + morphing hero shape drawn entirely in Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val tSec = elapsedMs.floatValue / 1000f
            val maxRadius = size.minDimension * 0.46f

            if (animationsEnabled && tSec > 0f) {
                val burstNorm = (tSec / 1.45f).coerceIn(0f, 1f)
                val eased = 1f - (1f - burstNorm) * (1f - burstNorm) * (1f - burstNorm)
                val fadeOut = (1f - ((tSec - 0.9f) / 0.95f).coerceIn(0f, 1f))
                if (fadeOut > 0.01f) {
                    val gravityPx = 90.dp.toPx() * burstNorm * burstNorm
                    for (p in particles) {
                        val dist = maxRadius * p.speedFactor * eased
                        val px = center.x + cos(p.angleRad) * dist
                        val py = center.y + sin(p.angleRad) * dist + gravityPx
                        val pSizePx = p.sizeDp.dp.toPx() * (0.65f + 0.35f * (1f - burstNorm))
                        val spinDeg = p.spinSpeedDegPerSec * tSec

                        reusablePath.reset()
                        particleMorphs[p.shapeIndex].toPath(progress = 0f, path = reusablePath)
                        reusableMatrix.reset()
                        reusableMatrix.translate(x = px, y = py)
                        reusableMatrix.rotateZ(spinDeg)
                        reusableMatrix.translate(x = -pSizePx / 2f, y = -pSizePx / 2f)
                        reusableMatrix.scale(x = pSizePx, y = pSizePx)
                        reusablePath.transform(reusableMatrix)
                        drawPath(
                            path = reusablePath,
                            color = particleColors[p.colorSlot].copy(alpha = fadeOut)
                        )
                    }
                }
            }

            // Central morphing hero shape
            val heroSizePx = 228.dp.toPx() * heroScale.value
            val cyclePos = if (animationsEnabled) (tSec / 0.65f) else 0f
            val activeMorphIdx = (startIdx + cyclePos.toInt()) % morphs.size
            val localProgress = if (animationsEnabled) (cyclePos - cyclePos.toInt()).coerceIn(0f, 1f) else 0f
            val heroRotDeg = if (animationsEnabled) tSec * 36f else 0f

            reusablePath.reset()
            morphs[activeMorphIdx].toPath(progress = localProgress, path = reusablePath)
            reusableMatrix.reset()
            reusableMatrix.translate(x = center.x, y = center.y)
            reusableMatrix.rotateZ(heroRotDeg)
            reusableMatrix.translate(x = -heroSizePx / 2f, y = -heroSizePx / 2f)
            reusableMatrix.scale(x = heroSizePx, y = heroSizePx)
            reusablePath.transform(reusableMatrix)
            drawPath(path = reusablePath, color = heroFillColor)
        }

        // Goal emoji + name stay upright and crisp over hero shape
        Column(
            modifier = Modifier
                .widthIn(max = 180.dp)
                .graphicsLayer {
                    val s = heroScale.value
                    scaleX = s
                    scaleY = s
                }
                .padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = goalEmoji.ifBlank { "🎯" },
                fontSize = 48.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = goalName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = heroContentColor,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Bottom-anchored liquid fill wave that rises smoothly once to [progress] and performs
 * a spring-damped horizontal ripple with a subtle crest sheen and one-shot rising bubbles
 * that settle flat. Drawn strictly in Canvas without recomposing per frame, and snaps
 * directly to final level when system animations are disabled.
 */
@Composable
fun OneShotLiquidWave(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    minVisibleFraction: Float = 0.20f,
    maxFillFraction: Float = 0.88f
) {
    val animationsEnabled = rememberSystemAnimationsEnabled()
    val clamped = progress.coerceIn(0f, 1f)
    val visualTarget = when {
        clamped <= 0f -> 0f
        else -> minVisibleFraction + (maxFillFraction - minVisibleFraction) * clamped
    }

    val fillAnim = remember { Animatable(if (animationsEnabled) 0f else visualTarget) }
    val ripplePhase = remember { Animatable(0f) }
    val rippleAmplitude = remember { Animatable(0f) }
    val bubbleProgress = remember { Animatable(1f) }
    val wavePath = remember { Path() }
    val crestPath = remember { Path() }
    val highlightColor = remember(color) {
        if (color.luminance() > 0.5f) Color.White.copy(alpha = 0.36f) else Color.White.copy(alpha = 0.24f)
    }

    LaunchedEffect(visualTarget, animationsEnabled) {
        if (!animationsEnabled) {
            fillAnim.snapTo(visualTarget)
            rippleAmplitude.snapTo(0f)
            bubbleProgress.snapTo(1f)
            return@LaunchedEffect
        }
        launch {
            fillAnim.animateTo(
                targetValue = visualTarget,
                animationSpec = spring(
                    dampingRatio = 0.56f,
                    stiffness = Spring.StiffnessVeryLow
                )
            )
        }
        if (visualTarget > 0f) {
            rippleAmplitude.snapTo(1f)
            ripplePhase.snapTo(0f)
            bubbleProgress.snapTo(0f)
            launch {
                ripplePhase.animateTo(
                    targetValue = (2f * PI).toFloat() * 1.65f,
                    animationSpec = spring(
                        dampingRatio = 0.72f,
                        stiffness = 75f
                    )
                )
            }
            launch {
                bubbleProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.90f,
                        stiffness = 55f
                    )
                )
            }
            rippleAmplitude.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.48f,
                    stiffness = 95f
                )
            )
        } else {
            rippleAmplitude.snapTo(0f)
            bubbleProgress.snapTo(1f)
        }
    }

    Canvas(modifier = modifier) {
        val level = fillAnim.value.coerceIn(0f, 1f)
        if (level <= 0.001f) return@Canvas

        val w = size.width
        val h = size.height
        val baseY = h * (1f - level)
        val ampPx = (h * 0.16f) * rippleAmplitude.value.coerceIn(0f, 1f)
        val phase = ripplePhase.value

        wavePath.reset()
        crestPath.reset()
        wavePath.moveTo(0f, h)
        if (ampPx <= 0.25f) {
            wavePath.lineTo(0f, baseY)
            wavePath.lineTo(w, baseY)
            crestPath.moveTo(0f, baseY)
            crestPath.lineTo(w, baseY)
        } else {
            val steps = 32
            for (i in 0..steps) {
                val frac = i.toFloat() / steps
                val x = w * frac
                val y = (baseY + sin(frac * (2f * PI.toFloat()) * 1.35f - phase) * ampPx)
                    .coerceIn(0f, h)
                wavePath.lineTo(x, y)
                if (i == 0) crestPath.moveTo(x, y) else crestPath.lineTo(x, y)
            }
        }
        wavePath.lineTo(w, h)
        wavePath.close()

        drawPath(path = wavePath, color = color)

        // Subtle crest sheen while liquid is moving
        val crestAlpha = rippleAmplitude.value.coerceIn(0f, 1f)
        if (crestAlpha > 0.02f) {
            drawPath(
                path = crestPath,
                color = highlightColor.copy(alpha = highlightColor.alpha * crestAlpha),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
            )
        }

        // One-shot rising milestone bubbles settling cleanly away
        val bT = bubbleProgress.value.coerceIn(0f, 1f)
        if (bT < 0.98f && animationsEnabled) {
            val fade = ((1f - bT) * 1.2f).coerceIn(0f, 1f)
            val bubbleSpecs = floatArrayOf(0.18f, 0.36f, 0.56f, 0.74f, 0.86f)
            val sizeSpecs = floatArrayOf(3.5f, 5f, 3f, 4.5f, 2.8f)
            for (i in bubbleSpecs.indices) {
                val bx = w * bubbleSpecs[i] + sin(bT * 5f + i) * 4.dp.toPx()
                val localProgress = ((bT - i * 0.07f) / 0.78f).coerceIn(0f, 1f)
                val by = h - (h * level * (0.15f + localProgress * 0.85f))
                if (by >= baseY - 2.dp.toPx() && localProgress > 0f) {
                    drawCircle(
                        color = highlightColor.copy(alpha = highlightColor.alpha * fade * 0.85f),
                        radius = sizeSpecs[i].dp.toPx() * (0.7f + 0.3f * (1f - localProgress)),
                        center = Offset(bx, by)
                    )
                }
            }
        }
    }
}

