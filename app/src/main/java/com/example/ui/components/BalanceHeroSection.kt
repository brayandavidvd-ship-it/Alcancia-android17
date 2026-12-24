package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.util.LocalAlcanciaHaptics
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

private const val HERO_SPIN_PERIOD_MS = 11_000f
private const val HERO_BREATH_PERIOD_MS = 3_600f
private const val HERO_BREATH_AMPLITUDE = 0.015f
private const val HERO_PRESS_SCALE = 0.86f
private const val HERO_REBOUND_DAMPING = 0.30f

/**
 * Hero balance display for Inicio with an animated morphing MaterialShapes backdrop.
 * - Starts on Cookie9Sided and cycles Cookie -> Flower -> Sunny -> Clover4Leaf -> Cookie on tap.
 * - Shape uses tertiaryContainer; label and balance text use onTertiaryContainer.
 * - Spins continuously (1 full turn / 11s) and breathes gently (1.5%); text stays completely still.
 * - Tap squashes to 0.86, rebounds with dampingRatio 0.30, morphs smoothly, and fires one haptics.tick().
 * - Pauses continuous animation when off-screen, in background, or when "Remove animations" is active.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BalanceHeroSection(
    label: String,
    balance: Double,
    formattedBalance: String,
    isVisible: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = LocalAlcanciaHaptics.current
    val scope = rememberCoroutineScope()

    var isLifecycleActive by remember(lifecycleOwner) {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
    }
    var animationsEnabled by remember(context) {
        mutableStateOf(readAnimatorScaleEnabled(context))
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START, Lifecycle.Event.ON_RESUME -> {
                    isLifecycleActive = true
                    animationsEnabled = readAnimatorScaleEnabled(context)
                }
                Lifecycle.Event.ON_STOP -> {
                    isLifecycleActive = false
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val morphs = remember {
        val shapes = listOf(
            MaterialShapes.Cookie9Sided,
            MaterialShapes.Flower,
            MaterialShapes.Sunny,
            MaterialShapes.Clover4Leaf
        )
        List(shapes.size) { index ->
            Morph(shapes[index], shapes[(index + 1) % shapes.size])
        }
    }

    var morphIndex by remember { mutableIntStateOf(0) }
    val morphProgress = remember { Animatable(0f) }
    val pressScale = remember { Animatable(1f) }
    val jumpScale = remember { Animatable(1f) }
    val interactionSource = remember { MutableInteractionSource() }

    val rotationDeg = remember { mutableFloatStateOf(0f) }
    val breathPhaseRad = remember { mutableFloatStateOf(0f) }
    val breathScale = remember { mutableFloatStateOf(1f) }

    val reusablePath = remember { Path() }
    val reusableMatrix = remember { Matrix() }

    // Continuous spin + breathing strictly in draw layer (no recomposition per frame)
    val shouldAnimateContinuous = isVisible && isLifecycleActive && animationsEnabled
    LaunchedEffect(shouldAnimateContinuous) {
        if (!shouldAnimateContinuous) {
            breathScale.floatValue = 1f
            return@LaunchedEffect
        }
        var lastNanos = 0L
        val degPerMs = 360f / HERO_SPIN_PERIOD_MS
        val radPerMs = (2f * PI.toFloat()) / HERO_BREATH_PERIOD_MS
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dtMs = ((frameNanos - lastNanos) / 1_000_000f).coerceIn(0f, 100f)
                    rotationDeg.floatValue = (rotationDeg.floatValue + dtMs * degPerMs) % 360f
                    val nextPhase = (breathPhaseRad.floatValue + dtMs * radPerMs) % (2f * PI.toFloat())
                    breathPhaseRad.floatValue = nextPhase
                    breathScale.floatValue = 1f + HERO_BREATH_AMPLITUDE * sin(nextPhase)
                }
                lastNanos = frameNanos
            }
        }
    }

    // Press squash + expressive 0.30 rebound that completes even on a quick tap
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
                            targetValue = HERO_PRESS_SCALE,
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
                                dampingRatio = HERO_REBOUND_DAMPING,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                    }
                }
            }
        }
    }

    // Hop the shape when balance changes (skip initial composition)
    var lastBalance by remember { mutableStateOf(balance) }
    LaunchedEffect(balance, animationsEnabled) {
        if (balance == lastBalance) return@LaunchedEffect
        lastBalance = balance
        if (!animationsEnabled) {
            jumpScale.snapTo(1f)
            return@LaunchedEffect
        }
        jumpScale.snapTo(1f)
        jumpScale.animateTo(
            targetValue = 1.09f,
            animationSpec = tween(durationMillis = 90, easing = FastOutSlowInEasing)
        )
        jumpScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.36f,
                stiffness = Spring.StiffnessMedium
            )
        )
    }

    // Track active morph transition job so quick taps still morph smoothly
    var activeMorphJob by remember { mutableStateOf<Job?>(null) }

    val shapeColor = MaterialTheme.colorScheme.tertiaryContainer
    val textColor = MaterialTheme.colorScheme.onTertiaryContainer

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val heroSize = maxWidth.coerceAtMost(240.dp)
        val innerTextMaxWidth = heroSize * 0.84f

        Box(
            modifier = Modifier
                .size(heroSize)
                .semantics(mergeDescendants = true) {
                    contentDescription = "$label $formattedBalance"
                }
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button
                ) {
                    haptics.tick()
                    val currentMorphJob = activeMorphJob
                    activeMorphJob = scope.launch {
                        if (!animationsEnabled) {
                            currentMorphJob?.cancel()
                            morphIndex = (morphIndex + 1) % morphs.size
                            morphProgress.snapTo(0f)
                        } else {
                            if (currentMorphJob?.isActive == true) {
                                currentMorphJob.cancel()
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
                }
                .testTag("balance_hero_shape"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .size(heroSize)
                    .graphicsLayer {
                        rotationZ = rotationDeg.floatValue
                        val s = breathScale.floatValue * pressScale.value * jumpScale.value
                        scaleX = s
                        scaleY = s
                    }
            ) {
                val sidePx = size.minDimension
                val currentMorph = morphs[morphIndex]
                reusablePath.reset()
                currentMorph.toPath(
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
                drawPath(path = reusablePath, color = shapeColor)
            }

            // Label and balance stay completely still (no rotation or breathing)
            Column(
                modifier = Modifier
                    .widthIn(max = innerTextMaxWidth)
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    letterSpacing = 1.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = textColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )

                RollingCounterText(
                    formattedText = formattedBalance,
                    style = TextStyle(
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Bold,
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
}

private fun readAnimatorScaleEnabled(context: android.content.Context): Boolean {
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
