package com.example.ui.components

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetDefaults
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.SheetState
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Critically damped spatial MotionScheme for ModalBottomSheet so tall sheets
 * open, settle, and close without overshooting or clipping at the top edge.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val NoBounceSheetMotionScheme: MotionScheme = object : MotionScheme {
    private val base = MotionScheme.expressive()

    override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 1f, stiffness = 380f)

    override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 1f, stiffness = 800f)

    override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 1f, stiffness = 200f)

    override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> =
        base.defaultEffectsSpec()

    override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> =
        base.fastEffectsSpec()

    override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> =
        base.slowEffectsSpec()
}

/**
 * Reusable ModalBottomSheet wrapper that disables overshoot on the sheet's own
 * open/close/drag animations while preserving the parent [MotionScheme] inside [content].
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AlcanciaModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(),
    sheetMaxWidth: Dp = BottomSheetDefaults.SheetMaxWidth,
    sheetGesturesEnabled: Boolean = true,
    shape: Shape = BottomSheetDefaults.ExpandedShape,
    containerColor: Color = BottomSheetDefaults.ContainerColor,
    contentColor: Color = contentColorFor(containerColor),
    tonalElevation: Dp = 0.dp,
    scrimColor: Color = BottomSheetDefaults.ScrimColor,
    dragHandle: @Composable (() -> Unit)? = { BottomSheetDefaults.DragHandle() },
    contentWindowInsets: @Composable () -> WindowInsets = { BottomSheetDefaults.windowInsets },
    properties: ModalBottomSheetProperties = ModalBottomSheetDefaults.properties,
    content: @Composable ColumnScope.() -> Unit
) {
    val parentColorScheme = MaterialTheme.colorScheme
    val parentMotionScheme = MaterialTheme.motionScheme
    val parentShapes = MaterialTheme.shapes
    val parentTypography = MaterialTheme.typography

    MaterialTheme(
        colorScheme = parentColorScheme,
        motionScheme = NoBounceSheetMotionScheme,
        shapes = parentShapes,
        typography = parentTypography
    ) {
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            sheetState = sheetState,
            sheetMaxWidth = sheetMaxWidth,
            sheetGesturesEnabled = sheetGesturesEnabled,
            shape = shape,
            containerColor = containerColor,
            contentColor = contentColor,
            tonalElevation = tonalElevation,
            scrimColor = scrimColor,
            dragHandle = dragHandle,
            contentWindowInsets = contentWindowInsets,
            properties = properties
        ) {
            MaterialTheme(
                colorScheme = parentColorScheme,
                motionScheme = parentMotionScheme,
                shapes = parentShapes,
                typography = parentTypography
            ) {
                content()
            }
        }
    }
}

/**
 * Picks the higher-contrast [MaterialTheme.colorScheme] surface/text role
 * against [container] without hardcoding colors.
 */
@Composable
internal fun contrastingSchemeContentColor(container: Color): Color {
    val cs = MaterialTheme.colorScheme
    val lum = container.luminance()
    val diffBg = kotlin.math.abs(lum - cs.background.luminance())
    val diffOnBg = kotlin.math.abs(lum - cs.onBackground.luminance())
    return if (diffBg >= diffOnBg) cs.background else cs.onBackground
}
