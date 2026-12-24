package com.example.ui.theme

import android.os.Build
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.example.data.model.AppSettingsEntity
import com.example.ui.screens.InicioPalette
import com.example.util.LocalAlcanciaHaptics
import com.example.util.rememberAlcanciaHaptics

private fun nativeAlcanciaColorScheme(isDark: Boolean): ColorScheme {
    return if (isDark) {
        val p = InicioPalette.Dark
        darkColorScheme(
            primary = p.brand,
            onPrimary = p.onBrand,
            primaryContainer = p.chipBg,
            onPrimaryContainer = p.chipLight,
            secondary = p.accent,
            onSecondary = p.bg,
            secondaryContainer = p.navPillActive,
            onSecondaryContainer = p.chipLight,
            tertiary = p.ahorro,
            onTertiary = p.bg,
            background = p.bg,
            onBackground = p.t1,
            surface = p.bg,
            onSurface = p.t1,
            surfaceVariant = p.s2,
            onSurfaceVariant = p.t2,
            surfaceContainerLowest = p.bg,
            surfaceContainerLow = p.s1,
            surfaceContainer = p.s2,
            surfaceContainerHigh = p.s3,
            surfaceContainerHighest = p.ringTrack,
            outline = p.s3,
            outlineVariant = p.ringTrack,
            error = p.gasto,
            onError = p.bg
        )
    } else {
        val p = InicioPalette.Light
        lightColorScheme(
            primary = p.brand,
            onPrimary = p.onBrand,
            primaryContainer = p.chipBg,
            onPrimaryContainer = p.chipLight,
            secondary = p.accent,
            onSecondary = p.onBrand,
            secondaryContainer = p.navPillActive,
            onSecondaryContainer = p.chipLight,
            tertiary = p.ahorro,
            onTertiary = p.onBrand,
            background = p.bg,
            onBackground = p.t1,
            surface = p.bg,
            onSurface = p.t1,
            surfaceVariant = p.s2,
            onSurfaceVariant = p.t2,
            surfaceContainerLowest = p.s1,
            surfaceContainerLow = p.s1,
            surfaceContainer = p.s2,
            surfaceContainerHigh = p.s3,
            surfaceContainerHighest = p.ringTrack,
            outline = p.s3,
            outlineVariant = p.ringTrack,
            error = p.gasto,
            onError = Color.White
        )
    }
}

fun getShapesForRadius(cornerRadius: String): Shapes {
    val cornerDp = when (cornerRadius) {
        "STRAIGHT" -> 4.dp
        "MEDIUM" -> 16.dp
        else -> 28.dp // "ROUNDED"
    }
    return Shapes(
        extraSmall = RoundedCornerShape((cornerDp.value * 0.4f).coerceAtLeast(4f).dp),
        small = RoundedCornerShape((cornerDp.value * 0.6f).coerceAtLeast(6f).dp),
        medium = RoundedCornerShape(cornerDp),
        large = RoundedCornerShape((cornerDp.value * 1.15f).coerceAtLeast(12f).dp),
        extraLarge = RoundedCornerShape((cornerDp.value * 1.3f).coerceAtLeast(16f).dp)
    )
}

fun getNumberFont(fontKey: String): FontFamily {
    return when (fontKey) {
        "TABULAR", "MONOSPACE" -> FontFamily.Default // Same clean font, using tabular figures
        "ROUNDED" -> FontFamily.SansSerif
        else -> FontFamily.Default
    }
}

fun getNumberFontFeatures(fontKey: String): String {
    return when (fontKey) {
        "TABULAR", "MONOSPACE" -> "tnum"
        else -> ""
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val AlcanciaMotionScheme: MotionScheme = object : MotionScheme {
    private val base = MotionScheme.expressive()

    override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.55f, stiffness = 380f)

    override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.55f, stiffness = 800f)

    override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.55f, stiffness = 200f)

    override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> =
        base.defaultEffectsSpec()

    override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> =
        base.fastEffectsSpec()

    override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> =
        base.slowEffectsSpec()
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AlcanciaTheme(
    settings: AppSettingsEntity = AppSettingsEntity(),
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (settings.themeMode) {
        "LIGHT" -> false
        "DARK" -> true
        else -> systemDark
    }

    val context = LocalContext.current
    val useMaterialYou = settings.useDynamicColors && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val colorScheme: ColorScheme = if (useMaterialYou) {
        if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        nativeAlcanciaColorScheme(isDark = isDark)
    }

    val shapes = getShapesForRadius(settings.cornerRadius)
    val numberFont = getNumberFont(settings.numberFont)
    val numberFeatures = getNumberFontFeatures(settings.numberFont)
    val incomeColor = if (settings.isColorblindPreset) ColorblindIncomeColor else Color(settings.incomeColor)
    val expenseColor = if (settings.isColorblindPreset) ColorblindExpenseColor else Color(settings.expenseColor)
    val savingsColor = when {
        settings.isColorblindPreset -> ColorblindSavingsColor
        useMaterialYou -> colorScheme.tertiary
        isDark -> InicioPalette.Dark.ahorro
        else -> InicioPalette.Light.ahorro
    }
    val isCompact = settings.density == "COMPACT"
    val alcanciaHaptics = rememberAlcanciaHaptics(settings.hapticLevel)

    CompositionLocalProvider(
        LocalIncomeColor provides incomeColor,
        LocalExpenseColor provides expenseColor,
        LocalSavingsColor provides savingsColor,
        LocalCardStyle provides settings.cardStyle,
        LocalNumberFontFamily provides numberFont,
        LocalNumberFontFeatures provides numberFeatures,
        LocalIsCompactDensity provides isCompact,
        LocalAlcanciaHaptics provides alcanciaHaptics
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = AlcanciaMotionScheme,
            typography = Typography,
            shapes = shapes,
            content = content
        )
    }
}
