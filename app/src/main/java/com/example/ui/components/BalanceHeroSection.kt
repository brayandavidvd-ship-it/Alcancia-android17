package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.Morph
import com.example.util.LocalAlcanciaHaptics
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val HERO_PRESS_SCALE_X = 1.045f
private const val HERO_PRESS_SCALE_Y = 0.875f
private const val HERO_SLOT_DROP_DURATION_MS = 210
private const val HERO_NEGATIVE_SHAPE_INDEX = 3 // Cushion silhouette

/**
 * Visual state of the coin-slot piggy-bank cookie in Inicio.
 */
enum class HeroBalanceState {
    NO_MOVEMENTS,
    POSITIVE,
    NEGATIVE,
    GOAL_COMPLETED,
    HIDDEN
}

/**
 * Evolving coin-slot balance hero for Inicio:
 * - Single exclusive horizontal pill coin slot anchored at the top center.
 * - Tap cycles Cookie -> Clover -> Sun -> Cushion with organic spring morph,
 *   volume-preserving elastic squash/stretch, alternating micro-wobble, and inner follow-through.
 * - Long press invokes [onToggleHidden] to hide/reveal the amount ("••••").
 * - Reflects 5 real financial states (no movements, positive, flattened negative cushion,
 *   celebratory goal completed with one-shot radial burst, and hidden fluted tertiary).
 * - Animates a ~210 ms coin entering through the top slot rim with slot pulse & directional tilt.
 * - Respects system "Remove animations" via [rememberSystemAnimationsEnabled].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalFoundationApi::class)
@Composable
fun BalanceHeroSection(
    label: String,
    balance: Double,
    formattedBalance: String,
    isVisible: Boolean,
    modifier: Modifier = Modifier,
    hasMovements: Boolean = true,
    isGoalCompleted: Boolean = false,
    isBalanceHidden: Boolean = false,
    onToggleHidden: (() -> Unit)? = null,
    positiveContainerColor: Color = MaterialTheme.colorScheme.primary,
    positiveContentColor: Color = MaterialTheme.colorScheme.onPrimary,
    negativeContainerColor: Color = MaterialTheme.colorScheme.errorContainer,
    goalCompletedContainerColor: Color = MaterialTheme.colorScheme.tertiary,
    noMovementsContainerColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    noMovementsContentColor: Color = MaterialTheme.colorScheme.onSurface,
    hiddenContainerColor: Color = MaterialTheme.colorScheme.tertiaryContainer,
    hiddenContentColor: Color = MaterialTheme.colorScheme.onTertiaryContainer,
    slotCutoutColor: Color = MaterialTheme.colorScheme.background,
    overlayBadge: (@Composable BoxScope.() -> Unit)? = null
) {
    val animationsEnabled = rememberSystemAnimationsEnabled()
    val haptics = LocalAlcanciaHaptics.current
    val scope = rememberCoroutineScope()

    val heroState = remember(isBalanceHidden, balance, hasMovements, isGoalCompleted) {
        when {
            isBalanceHidden -> HeroBalanceState.HIDDEN
            balance < -0.005 -> HeroBalanceState.NEGATIVE
            isGoalCompleted -> HeroBalanceState.GOAL_COMPLETED
            !hasMovements -> HeroBalanceState.NO_MOVEMENTS
            else -> HeroBalanceState.POSITIVE
        }
    }

    val shapes = remember { expressiveHeroShapeList() }
    val morphs = remember(shapes) {
        List(shapes.size) { index ->
            Morph(shapes[index], shapes[(index + 1) % shapes.size])
        }
    }

    var selectedShapeIndex by rememberSaveable { mutableIntStateOf(0) }
    var morphFromIndex by remember { mutableIntStateOf(0) }
    var morphToIndex by remember { mutableIntStateOf(0) }
    val morphProgress = remember { Animatable(1f) }
    var activeMorphJob by remember { mutableStateOf<Job?>(null) }

    val effectiveTargetShapeIndex = when (heroState) {
        HeroBalanceState.NEGATIVE -> HERO_NEGATIVE_SHAPE_INDEX
        HeroBalanceState.HIDDEN -> 0 // Fluted scalloped cookie
        else -> selectedShapeIndex
    }

    // Morph smoothly whenever state forces a silhouette switch (e.g. negative cushion or hidden cookie)
    LaunchedEffect(effectiveTargetShapeIndex, animationsEnabled) {
        if (effectiveTargetShapeIndex == morphToIndex && morphProgress.value >= 0.999f) {
            return@LaunchedEffect
        }
        activeMorphJob?.cancel()
        if (!animationsEnabled) {
            morphFromIndex = effectiveTargetShapeIndex
            morphToIndex = effectiveTargetShapeIndex
            morphProgress.snapTo(1f)
        } else {
            morphFromIndex = morphToIndex
            morphToIndex = effectiveTargetShapeIndex
            morphProgress.snapTo(0f)
            morphProgress.animateTo(
                targetValue = 1f,
                animationSpec = ExpressiveMotion.SpatialSlow
            )
        }
    }

    val activeMorph = remember(morphFromIndex, morphToIndex, shapes, morphs) {
        if ((morphFromIndex + 1) % shapes.size == morphToIndex) {
            morphs[morphFromIndex]
        } else {
            Morph(shapes[morphFromIndex], shapes[morphToIndex])
        }
    }

    // Flatten slightly when balance is negative (cushion silhouette)
    val stateScaleY by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (heroState == HeroBalanceState.NEGATIVE) 0.80f else 1f,
        animationSpec = if (!animationsEnabled) snap() else ExpressiveMotion.SpatialSlow,
        label = "hero_state_scale_y"
    )
    val stateScaleX by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (heroState == HeroBalanceState.NEGATIVE) 1.07f else 1f,
        animationSpec = if (!animationsEnabled) snap() else ExpressiveMotion.SpatialSlow,
        label = "hero_state_scale_x"
    )

    // Smooth color transitions across the 5 financial states (critically damped, zero flicker)
    val targetContainer = when (heroState) {
        HeroBalanceState.NO_MOVEMENTS -> noMovementsContainerColor
        HeroBalanceState.POSITIVE -> positiveContainerColor
        HeroBalanceState.NEGATIVE -> negativeContainerColor
        HeroBalanceState.GOAL_COMPLETED -> goalCompletedContainerColor
        HeroBalanceState.HIDDEN -> hiddenContainerColor
    }
    val cs = MaterialTheme.colorScheme
    val targetContent = when (heroState) {
        HeroBalanceState.NO_MOVEMENTS -> expressiveContrastTextColor(
            background = noMovementsContainerColor,
            preferred = noMovementsContentColor,
            lightFallback = cs.onBackground,
            darkFallback = cs.background
        )
        HeroBalanceState.POSITIVE -> expressiveContrastTextColor(
            background = positiveContainerColor,
            preferred = positiveContentColor,
            lightFallback = cs.onBackground,
            darkFallback = cs.background
        )
        HeroBalanceState.NEGATIVE -> expressiveContrastTextColor(
            background = negativeContainerColor,
            preferred = cs.onErrorContainer,
            lightFallback = cs.onBackground,
            darkFallback = cs.background
        )
        HeroBalanceState.GOAL_COMPLETED -> expressiveContrastTextColor(
            background = goalCompletedContainerColor,
            preferred = cs.onTertiary,
            lightFallback = cs.onBackground,
            darkFallback = cs.background
        )
        HeroBalanceState.HIDDEN -> expressiveContrastTextColor(
            background = hiddenContainerColor,
            preferred = hiddenContentColor,
            lightFallback = cs.onBackground,
            darkFallback = cs.background
        )
    }

    val shapeColor by animateColorAsState(
        targetValue = targetContainer,
        animationSpec = if (!animationsEnabled) snap() else spring(dampingRatio = 1f, stiffness = 320f),
        label = "hero_shape_color"
    )
    val textColor by animateColorAsState(
        targetValue = targetContent,
        animationSpec = if (!animationsEnabled) snap() else spring(dampingRatio = 1f, stiffness = 320f),
        label = "hero_text_color"
    )

    // Physical response animatables
    val pressScaleX = remember { Animatable(1f) }
    val pressScaleY = remember { Animatable(1f) }
    val hopScaleX = remember { Animatable(1f) }
    val hopScaleY = remember { Animatable(1f) }
    val wobbleDeg = remember { Animatable(0f) }
    val innerFollowScale = remember { Animatable(1f) }
    val innerDropY = remember { Animatable(0f) }
    val slotPulse = remember { Animatable(0f) }
    val coinDropProgress = remember { Animatable(1f) } // 0 = above slot, 1 = dropped inside
    val celebrationProgress = remember { Animatable(1f) }
    var wobbleDirection by remember { mutableIntStateOf(1) }

    val interactionSource = remember { MutableInteractionSource() }
    val reusablePath = remember { Path() }
    val reusableMatrix = remember { Matrix() }

    // One-shot celebration ring + confetti pips when transitioning into GOAL_COMPLETED
    var lastGoalCompleted by remember { mutableStateOf(heroState == HeroBalanceState.GOAL_COMPLETED) }
    LaunchedEffect(heroState, animationsEnabled, isVisible) {
        val nowCompleted = heroState == HeroBalanceState.GOAL_COMPLETED
        if (nowCompleted && !lastGoalCompleted && animationsEnabled && isVisible) {
            celebrationProgress.snapTo(0f)
            celebrationProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.78f, stiffness = 85f)
            )
        } else if (!animationsEnabled) {
            celebrationProgress.snapTo(1f)
        }
        lastGoalCompleted = nowCompleted
    }

    // Volume-preserving elastic squash-and-stretch on press completing even on quick taps
    LaunchedEffect(interactionSource, animationsEnabled) {
        pressScaleX.snapTo(1f)
        pressScaleY.snapTo(1f)
        innerFollowScale.snapTo(1f)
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
                        launch {
                            pressScaleX.animateTo(HERO_PRESS_SCALE_X, ExpressiveMotion.EffectsFast)
                        }
                        launch {
                            pressScaleY.animateTo(HERO_PRESS_SCALE_Y, ExpressiveMotion.EffectsFast)
                        }
                        innerFollowScale.animateTo(0.95f, ExpressiveMotion.EffectsFast)
                    }
                }
                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    val activePressJob = pressJob
                    reboundJob?.cancel()
                    reboundJob = launch {
                        activePressJob?.join()
                        launch {
                            pressScaleX.animateTo(1f, ExpressiveMotion.SpatialBouncy)
                        }
                        launch {
                            pressScaleY.animateTo(1f, ExpressiveMotion.SpatialBouncy)
                        }
                        innerFollowScale.animateTo(1f, ExpressiveMotion.SpatialDefault)
                    }
                }
            }
        }
    }

    // Coin enters through top slot rim (~210 ms) + directional tilt + impact squash when balance changes
    var lastBalance by remember { mutableStateOf(balance) }
    LaunchedEffect(balance, animationsEnabled, isVisible) {
        if (balance == lastBalance) return@LaunchedEffect
        val delta = balance - lastBalance
        lastBalance = balance
        if (!animationsEnabled || !isVisible || isBalanceHidden) {
            hopScaleX.snapTo(1f)
            hopScaleY.snapTo(1f)
            wobbleDeg.snapTo(0f)
            innerDropY.snapTo(0f)
            slotPulse.snapTo(0f)
            coinDropProgress.snapTo(1f)
            return@LaunchedEffect
        }
        launch {
            coinDropProgress.snapTo(0f)
            coinDropProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = HERO_SLOT_DROP_DURATION_MS,
                    easing = FastOutLinearInEasing
                )
            )
        }
        launch {
            slotPulse.snapTo(1f)
            slotPulse.animateTo(0f, ExpressiveMotion.SpatialDefault)
        }
        launch {
            wobbleDeg.snapTo(if (delta >= 0.0) 2.4f else -2.8f)
            wobbleDeg.animateTo(0f, ExpressiveMotion.SpatialBouncy)
        }
        launch {
            innerDropY.snapTo(8f)
            innerDropY.animateTo(0f, ExpressiveMotion.SpatialBouncy)
        }
        launch {
            hopScaleX.snapTo(1.06f)
            hopScaleX.animateTo(1f, ExpressiveMotion.SpatialBouncy)
        }
        hopScaleY.snapTo(0.93f)
        hopScaleY.animateTo(1f, ExpressiveMotion.SpatialBouncy)
    }

    val celebrationColors = remember(cs.primary, cs.tertiary, cs.secondary) {
        listOf(cs.primary, cs.tertiary, cs.secondary)
    }

    val displayText = if (isBalanceHidden) "••••" else formattedBalance
    val a11yDescription = if (isBalanceHidden) "$label ••••" else "$label $formattedBalance"

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val heroSize = maxWidth.coerceAtMost(246.dp)
        val innerTextMaxWidth = heroSize * 0.80f

        Box(
            modifier = Modifier.widthIn(max = (heroSize + 44.dp).coerceAtMost(maxWidth)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(heroSize)
                    .semantics(mergeDescendants = true) {
                        contentDescription = a11yDescription
                    }
                    .combinedClickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onLongClick = if (onToggleHidden != null) {
                            {
                                haptics.longPress()
                                onToggleHidden()
                            }
                        } else null,
                        onClick = {
                            haptics.tick()
                            if (animationsEnabled) {
                                val dir = wobbleDirection.toFloat()
                                wobbleDirection = -wobbleDirection
                                scope.launch {
                                    wobbleDeg.snapTo(dir * 4.5f)
                                    wobbleDeg.animateTo(0f, ExpressiveMotion.SpatialBouncy)
                                }
                                scope.launch {
                                    innerDropY.snapTo(-6f)
                                    innerDropY.animateTo(0f, ExpressiveMotion.SpatialDefault)
                                }
                            }
                            if (isBalanceHidden) return@combinedClickable
                            if (heroState == HeroBalanceState.NEGATIVE) return@combinedClickable
                            val nextIdx = (selectedShapeIndex + 1) % shapes.size
                            selectedShapeIndex = nextIdx
                            val prevJob = activeMorphJob
                            activeMorphJob = scope.launch {
                                prevJob?.cancel()
                                if (!animationsEnabled) {
                                    morphFromIndex = nextIdx
                                    morphToIndex = nextIdx
                                    morphProgress.snapTo(1f)
                                } else {
                                    morphFromIndex = morphToIndex
                                    morphToIndex = nextIdx
                                    morphProgress.snapTo(0f)
                                    morphProgress.animateTo(
                                        targetValue = 1f,
                                        animationSpec = ExpressiveMotion.SpatialSlow
                                    )
                                }
                            }
                        }
                    )
                    .testTag("balance_hero_shape"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .size(heroSize)
                        .graphicsLayer {
                            scaleX = pressScaleX.value * hopScaleX.value * stateScaleX
                            scaleY = pressScaleY.value * hopScaleY.value * stateScaleY
                            rotationZ = wobbleDeg.value
                        }
                ) {
                    val sidePx = size.minDimension
                    val cx = size.width / 2f
                    val cy = size.height / 2f

                    // One-shot milestone celebration burst behind the galleta when hitting 100% goal
                    val celT = celebrationProgress.value.coerceIn(0f, 1f)
                    if (celT < 0.98f && animationsEnabled) {
                        val ringRadius = sidePx * (0.44f + 0.22f * celT)
                        val ringAlpha = (1f - celT).coerceIn(0f, 1f)
                        drawCircle(
                            color = cs.tertiary.copy(alpha = 0.55f * ringAlpha),
                            radius = ringRadius,
                            center = Offset(cx, cy),
                            style = Stroke(width = (6.dp.toPx() * (1f - celT * 0.6f)).coerceAtLeast(1f))
                        )
                        val pipCount = 8
                        for (i in 0 until pipCount) {
                            val angle = (i.toFloat() / pipCount) * (2f * PI.toFloat()) + 0.2f
                            val dist = sidePx * (0.46f + 0.24f * celT)
                            val px = cx + cos(angle) * dist
                            val py = cy + sin(angle) * dist
                            val pipSize = (5.5f - 2.5f * celT).dp.toPx().coerceAtLeast(2f)
                            drawCircle(
                                color = celebrationColors[i % celebrationColors.size].copy(alpha = ringAlpha * 0.9f),
                                radius = pipSize,
                                center = Offset(px, py)
                            )
                        }
                    }

                    reusablePath.reset()
                    activeMorph.toPath(
                        progress = morphProgress.value.coerceIn(0f, 1f),
                        path = reusablePath
                    )
                    reusableMatrix.reset()
                    reusableMatrix.translate(
                        x = (size.width - sidePx) / 2f,
                        y = (size.height - sidePx) / 2f
                    )
                    reusableMatrix.scale(x = sidePx, y = sidePx)
                    reusablePath.transform(reusableMatrix)

                    // Primary galleta silhouette
                    drawPath(path = reusablePath, color = shapeColor)

                    // Exclusive single horizontal pill coin slot anchored near top center
                    val bounds = reusablePath.getBounds()
                    val slotP = slotPulse.value.coerceIn(0f, 1f)
                    val slotWidth = sidePx * (0.25f + 0.045f * slotP)
                    val slotHeight = sidePx * (0.044f + 0.012f * slotP)
                    val slotLeft = cx - slotWidth / 2f
                    val slotTop = bounds.top + bounds.height * 0.145f - (slotHeight - sidePx * 0.044f) / 2f
                    drawRoundRect(
                        color = slotCutoutColor.copy(alpha = (0.72f + 0.16f * slotP).coerceIn(0f, 1f)),
                        topLeft = Offset(slotLeft, slotTop),
                        size = Size(slotWidth, slotHeight),
                        cornerRadius = CornerRadius(slotHeight / 2f, slotHeight / 2f)
                    )

                    // Quick ~210 ms coin entering cleanly through the slot rim when balance changes
                    val dropT = coinDropProgress.value.coerceIn(0f, 1f)
                    if (dropT < 0.99f && animationsEnabled) {
                        clipRect(
                            left = slotLeft - 8.dp.toPx(),
                            top = bounds.top - 12.dp.toPx(),
                            right = slotLeft + slotWidth + 8.dp.toPx(),
                            bottom = slotTop + bounds.height * 0.28f
                        ) {
                            val coinRadius = (sidePx * 0.044f) * 1.35f
                            val startY = slotTop - coinRadius * 1.15f
                            val endY = slotTop + bounds.height * 0.20f
                            val coinY = startY + (endY - startY) * dropT
                            val coinAlpha = (1f - dropT * 0.78f).coerceIn(0f, 1f)
                            drawCircle(
                                color = textColor.copy(alpha = 0.52f * coinAlpha),
                                radius = coinRadius * (1f - dropT * 0.25f),
                                center = Offset(cx, coinY)
                            )
                        }
                    }
                }

                // Label and balance follow through gently while staying upright and readable
                Column(
                    modifier = Modifier
                        .widthIn(max = innerTextMaxWidth)
                        .graphicsLayer {
                            val s = innerFollowScale.value
                            scaleX = s
                            scaleY = s
                            translationY = innerDropY.value
                        }
                        .padding(top = 18.dp, start = 8.dp, end = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = textColor.copy(alpha = 0.88f),
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )

                    if (isBalanceHidden) {
                        Text(
                            text = displayText,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 6.sp,
                            color = textColor,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    } else {
                        RollingCounterText(
                            formattedText = formattedBalance,
                            style = TextStyle(
                                fontSize = 42.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                                fontFeatureSettings = "tnum"
                            ),
                            color = textColor,
                            numericValue = balance,
                            animationsEnabled = animationsEnabled,
                            minFontSizeSp = 18f,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (overlayBadge != null) {
                overlayBadge()
            }
        }
    }
}
