package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.screens.InicioPalette
import com.example.ui.theme.LocalNumberFontFamily
import com.example.util.LocalAlcanciaHaptics
import com.example.util.LocaleDateHelper
import java.util.Calendar
import java.util.Locale

object TimeFormatUtils {
    /** Converts 24-hour clock (0..23, 0..59) to display string "h:mm AM/PM" (never "15:34"). */
    fun format12Hour(hour24: Int, minute: Int): String {
        val h = hour24.coerceIn(0, 23)
        val m = minute.coerceIn(0, 59)
        val isPm = h >= 12
        val hour12 = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        val amPm = if (isPm) "PM" else "AM"
        return String.format(Locale.US, "%d:%02d %s", hour12, m, amPm)
    }

    /** Formats a stored "HH:mm" string as "h:mm AM/PM". */
    fun format12HourFromStorage(hhMm: String): String {
        val parts = hhMm.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 20
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return format12Hour(h, m)
    }

    /** Formats "HH:mm" for internal storage and AlarmManager scheduling. */
    fun format24HourStorage(hour24: Int, minute: Int): String {
        return String.format(Locale.US, "%02d:%02d", hour24.coerceIn(0, 23), minute.coerceIn(0, 59))
    }

    /** Formats a timestamp millis clock time as "h:mm AM/PM". */
    fun format12HourFromMillis(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return format12Hour(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
    }

    fun to12HourParts(hour24: Int): Pair<Int, Boolean> {
        val h = hour24.coerceIn(0, 23)
        val isPm = h >= 12
        val hour12 = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        return hour12 to isPm
    }

    fun to24Hour(hour12: Int, isPm: Boolean): Int {
        val h = hour12.coerceIn(1, 12)
        return when {
            !isPm && h == 12 -> 0
            isPm && h == 12 -> 12
            isPm -> h + 12
            else -> h
        }
    }
}

/** Compact `< YYYY >` year stepper pill reused across Date Picker and Month Summary sheet. */
@Composable
fun YearStepperPill(
    year: Int,
    palette: InicioPalette.Colors,
    onYearChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    minYear: Int = 2000,
    maxYear: Int = 2100
) {
    val haptics = LocalAlcanciaHaptics.current
    val numberFont = LocalNumberFontFamily.current

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.s2,
        border = BorderStroke(0.5.dp, palette.s3),
        modifier = modifier.height(48.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            AlcanciaIconButton(
                onClick = {
                    haptics.tick()
                    onYearChange((year - 1).coerceAtLeast(minYear))
                },
                enabled = year > minYear,
                gesture = IconGesture.NudgeLeft,
                visualSize = 40.dp,
                modifier = Modifier.testTag("year_prev_btn")
            ) { iconModifier ->
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.picker_prev_year),
                    tint = if (year > minYear) palette.t1 else palette.t2.copy(alpha = 0.4f),
                    modifier = iconModifier.size(20.dp)
                )
            }

            Text(
                text = year.toString(),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = numberFont,
                color = palette.t1,
                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            AlcanciaIconButton(
                onClick = {
                    haptics.tick()
                    onYearChange((year + 1).coerceAtMost(maxYear))
                },
                enabled = year < maxYear,
                gesture = IconGesture.NudgeRight,
                visualSize = 40.dp,
                modifier = Modifier.testTag("year_next_btn")
            ) { iconModifier ->
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.picker_next_year),
                    tint = if (year < maxYear) palette.t1 else palette.t2.copy(alpha = 0.4f),
                    modifier = iconModifier.size(20.dp)
                )
            }
        }
    }
}

/** Expressive Plate 4 Time Picker in 12-hour format with large Hour:Minute cards, horizontal AM/PM toggle, 5-min grid + exact -1/+1 minute stepper. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomTimePickerSheet(
    initialHour24: Int,
    initialMinute: Int,
    palette: InicioPalette.Colors,
    onDismiss: () -> Unit,
    onConfirm: (hour24: Int, minute: Int) -> Unit,
    title: String? = null,
    originBounds: Rect? = null
) {
    val resolvedTitle = title ?: stringResource(R.string.picker_select_time)
    val haptics = LocalAlcanciaHaptics.current
    val animationsEnabled = rememberSystemAnimationsEnabled()
    val numberFont = LocalNumberFontFamily.current
    val (initHour12, initIsPm) = remember(initialHour24) { TimeFormatUtils.to12HourParts(initialHour24) }

    var selectedHour12 by remember { mutableIntStateOf(initHour12) }
    var selectedMinute by remember { mutableIntStateOf(initialMinute.coerceIn(0, 59)) }
    var isPm by remember { mutableStateOf(initIsPm) }
    var selectingMinutes by remember { mutableStateOf(false) }
    var pendingConfirm by remember { mutableStateOf(false) }

    val hourGrid = remember { (1..12).toList() }
    val minuteGrid = remember { listOf(0, 5, 10, 15, 20, 25, 30, 35, 40, 45, 50, 55) }
    val isSpanish = LocalConfiguration.current.locales[0].language.startsWith("es", ignoreCase = true)

    val brandContentColor = expressiveContrastTextColor(
        background = palette.brand,
        preferred = palette.onBrand
    )
    val tertiaryBg = MaterialTheme.colorScheme.tertiary
    val tertiaryContentColor = expressiveContrastTextColor(
        background = tertiaryBg,
        preferred = MaterialTheme.colorScheme.onTertiary
    )

    ExpressiveOriginDialog(
        visible = true,
        originBounds = originBounds,
        scrimColor = palette.bg.copy(alpha = 0.65f),
        onDismissRequest = { pendingConfirm = false },
        onDismissFinished = {
            if (pendingConfirm) {
                pendingConfirm = false
                onConfirm(TimeFormatUtils.to24Hour(selectedHour12, isPm), selectedMinute)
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
            color = palette.s1,
            border = BorderStroke(1.dp, palette.s3.copy(alpha = palette.s3.alpha * progress)),
            shadowElevation = (12f * progress).dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = resolvedTitle,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.t1,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Large interactive Hour : Minute display cards (Plate 4)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val hourActive = !selectingMinutes
                    val hourBg by animateColorAsState(
                        targetValue = if (hourActive) palette.brand else palette.s2,
                        animationSpec = if (!animationsEnabled) snap() else tween(durationMillis = 120),
                        label = "time_hour_card_bg"
                    )
                    val hourFg by animateColorAsState(
                        targetValue = if (hourActive) brandContentColor else palette.t1,
                        animationSpec = if (!animationsEnabled) snap() else tween(durationMillis = 120),
                        label = "time_hour_card_fg"
                    )
                    val hourInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = {
                            if (selectingMinutes) {
                                haptics.tick()
                                selectingMinutes = false
                            }
                        },
                        interactionSource = hourInteraction,
                        shape = RoundedCornerShape(24.dp),
                        color = hourBg,
                        modifier = Modifier
                            .weight(1f)
                            .height(84.dp)
                            .expressivePress(hourInteraction, pressedScale = 0.95f)
                            .testTag("time_picker_hour_wheel")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = selectedHour12.toString(),
                                fontSize = 42.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = numberFont,
                                color = hourFg,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFeatureSettings = "tnum"
                                )
                            )
                        }
                    }

                    Text(
                        text = ":",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = numberFont,
                        color = palette.t2,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )

                    val minuteActive = selectingMinutes
                    val minBg by animateColorAsState(
                        targetValue = if (minuteActive) palette.brand else palette.s2,
                        animationSpec = if (!animationsEnabled) snap() else tween(durationMillis = 120),
                        label = "time_min_card_bg"
                    )
                    val minFg by animateColorAsState(
                        targetValue = if (minuteActive) brandContentColor else palette.t1,
                        animationSpec = if (!animationsEnabled) snap() else tween(durationMillis = 120),
                        label = "time_min_card_fg"
                    )
                    val minInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = {
                            if (!selectingMinutes) {
                                haptics.tick()
                                selectingMinutes = true
                            }
                        },
                        interactionSource = minInteraction,
                        shape = RoundedCornerShape(24.dp),
                        color = minBg,
                        modifier = Modifier
                            .weight(1f)
                            .height(84.dp)
                            .expressivePress(minInteraction, pressedScale = 0.95f)
                            .testTag("time_picker_minute_wheel")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = String.format(Locale.US, "%02d", selectedMinute),
                                fontSize = 42.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = numberFont,
                                color = minFg,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFeatureSettings = "tnum"
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Horizontal AM / PM segmented pill toggle
                Surface(
                    shape = CircleShape,
                    color = palette.s2,
                    border = BorderStroke(1.dp, palette.s3),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AmPmSegmentButton(
                            label = "AM",
                            selected = !isPm,
                            activeBg = tertiaryBg,
                            activeFg = tertiaryContentColor,
                            inactiveFg = palette.t2,
                            animationsEnabled = animationsEnabled,
                            onClick = {
                                if (isPm) {
                                    isPm = false
                                    haptics.tick()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("time_picker_am_btn")
                        )
                        AmPmSegmentButton(
                            label = "PM",
                            selected = isPm,
                            activeBg = tertiaryBg,
                            activeFg = tertiaryContentColor,
                            inactiveFg = palette.t2,
                            animationsEnabled = animationsEnabled,
                            onClick = {
                                if (!isPm) {
                                    isPm = true
                                    haptics.tick()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("time_picker_pm_btn")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Hour (1..12) or 5-min (00..55) grid with smooth transition
                AnimatedContent(
                    targetState = selectingMinutes,
                    transitionSpec = {
                        if (!animationsEnabled) {
                            EnterTransition.None togetherWith ExitTransition.None
                        } else {
                            (fadeIn(tween(150)) + slideInHorizontally(tween(180)) { if (targetState) it / 4 else -it / 4 }) togetherWith
                                (fadeOut(tween(100)) + slideOutHorizontally(tween(150)) { if (targetState) -it / 5 else it / 5 })
                        }
                    },
                    label = "time_grid_mode"
                ) { isMinuteMode ->
                    val items = if (isMinuteMode) minuteGrid else hourGrid
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items.chunked(4).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { value ->
                                    val isSelected = if (isMinuteMode) selectedMinute == value else selectedHour12 == value
                                    val cellInteraction = remember { MutableInteractionSource() }
                                    val cellBg by animateColorAsState(
                                        targetValue = if (isSelected) palette.brand else palette.s2,
                                        animationSpec = if (!animationsEnabled) snap() else tween(durationMillis = 120),
                                        label = "time_grid_bg"
                                    )
                                    val cellFg by animateColorAsState(
                                        targetValue = if (isSelected) brandContentColor else palette.t1,
                                        animationSpec = if (!animationsEnabled) snap() else tween(durationMillis = 120),
                                        label = "time_grid_fg"
                                    )
                                    val cellShape = if (isSelected) ExpressiveCornerShapes.AsymmetricBadge else RoundedCornerShape(16.dp)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .expressivePress(cellInteraction, pressedScale = 0.90f)
                                            .clip(cellShape)
                                            .background(cellBg)
                                            .clickable(
                                                interactionSource = cellInteraction,
                                                indication = null
                                            ) {
                                                haptics.tick()
                                                if (isMinuteMode) {
                                                    selectedMinute = value
                                                } else {
                                                    selectedHour12 = value
                                                    selectingMinutes = true
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (isMinuteMode) String.format(Locale.US, "%02d", value) else value.toString(),
                                            fontSize = 15.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontFamily = numberFont,
                                            color = cellFg,
                                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum")
                                        )
                                    }
                                }
                            }
                        }

                        if (isMinuteMode) {
                            Spacer(modifier = Modifier.height(2.dp))
                            // Exact minute (-1 / +1) stepper pill so any minute 0..59 can be picked cleanly
                            Surface(
                                shape = CircleShape,
                                color = palette.s2,
                                border = BorderStroke(1.dp, palette.s3),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AlcanciaIconButton(
                                        onClick = {
                                            haptics.tick()
                                            selectedMinute = if (selectedMinute == 0) 59 else selectedMinute - 1
                                        },
                                        visualSize = 40.dp,
                                        containerColor = palette.s3,
                                        modifier = Modifier.testTag("time_picker_min_minus_btn")
                                    ) { iconMod ->
                                        Icon(
                                            imageVector = Icons.Default.Remove,
                                            contentDescription = if (isSpanish) "Restar 1 minuto" else "Subtract 1 minute",
                                            tint = palette.t1,
                                            modifier = iconMod.size(18.dp)
                                        )
                                    }
                                    Text(
                                        text = if (isSpanish) {
                                            String.format(Locale.US, "Minuto exacto: %02d", selectedMinute)
                                        } else {
                                            String.format(Locale.US, "Exact minute: %02d", selectedMinute)
                                        },
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        fontFamily = numberFont,
                                        color = palette.t2
                                    )
                                    AlcanciaIconButton(
                                        onClick = {
                                            haptics.tick()
                                            selectedMinute = if (selectedMinute == 59) 0 else selectedMinute + 1
                                        },
                                        visualSize = 40.dp,
                                        containerColor = palette.s3,
                                        modifier = Modifier.testTag("time_picker_min_plus_btn")
                                    ) { iconMod ->
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = if (isSpanish) "Sumar 1 minuto" else "Add 1 minute",
                                            tint = palette.t1,
                                            modifier = iconMod.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val cancelTimeInteraction = remember { MutableInteractionSource() }
                    TextButton(
                        onClick = {
                            haptics.tick()
                            pendingConfirm = false
                            requestClose()
                        },
                        interactionSource = cancelTimeInteraction,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .expressivePress(cancelTimeInteraction, pressedScale = 0.92f)
                    ) {
                        Text(
                            text = stringResource(R.string.action_cancel),
                            color = palette.t2,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    val acceptTimeInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = {
                            haptics.confirm()
                            pendingConfirm = true
                            requestClose()
                        },
                        interactionSource = acceptTimeInteraction,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.brand,
                            contentColor = brandContentColor
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .expressivePress(acceptTimeInteraction, pressedScale = 0.92f)
                            .testTag("time_picker_confirm_btn")
                    ) {
                        Text(stringResource(R.string.action_accept), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AmPmSegmentButton(
    label: String,
    selected: Boolean,
    activeBg: Color,
    activeFg: Color,
    inactiveFg: Color,
    animationsEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bg by animateColorAsState(
        targetValue = if (selected) activeBg else Color.Transparent,
        animationSpec = if (!animationsEnabled) snap() else tween(durationMillis = 160),
        label = "ampm_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) activeFg else inactiveFg,
        animationSpec = if (!animationsEnabled) snap() else tween(durationMillis = 160),
        label = "ampm_fg"
    )
    val selectedScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.96f,
        animationSpec = if (!animationsEnabled) snap() else ExpressiveSoftSpring,
        label = "ampm_selected_scale"
    )
    Box(
        modifier = modifier
            .height(48.dp)
            .graphicsLayer {
                scaleX = selectedScale
                scaleY = selectedScale
            }
            .expressivePress(interactionSource, pressedScale = 0.94f)
            .clip(CircleShape)
            .background(bg)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = fg
            )
        }
    }
}

/** Expressive Plate 4 Date Picker dialog expanding from origin with Hoy/Ayer shortcuts, `< YYYY >`, animated month nav, and AsymmetricBadge selected day. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomDatePickerSheet(
    initialDateMillis: Long,
    palette: InicioPalette.Colors,
    onDismiss: () -> Unit,
    onConfirm: (selectedYear: Int, selectedMonth: Int, selectedDay: Int) -> Unit,
    title: String? = null,
    showQuickShortcuts: Boolean = true,
    originBounds: Rect? = null
) {
    val resolvedTitle = title ?: stringResource(R.string.picker_select_date)
    val languageCode = LocalConfiguration.current.locales[0].language
    val weekdayInitials = remember(languageCode) { LocaleDateHelper.weekdayInitialsMondayFirst(languageCode) }
    val haptics = LocalAlcanciaHaptics.current
    val animationsEnabled = rememberSystemAnimationsEnabled()
    val numberFont = LocalNumberFontFamily.current

    val initialCal = remember(initialDateMillis) {
        Calendar.getInstance().apply { timeInMillis = initialDateMillis }
    }
    val todayCal = remember { Calendar.getInstance() }
    val yesterdayCal = remember {
        Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -1) }
    }

    var displayedYear by remember { mutableIntStateOf(initialCal.get(Calendar.YEAR)) }
    var displayedMonth by remember { mutableIntStateOf(initialCal.get(Calendar.MONTH)) }
    var monthNavDirection by remember { mutableIntStateOf(1) }
    var selectedYear by remember { mutableIntStateOf(initialCal.get(Calendar.YEAR)) }
    var selectedMonth by remember { mutableIntStateOf(initialCal.get(Calendar.MONTH)) }
    var selectedDay by remember { mutableIntStateOf(initialCal.get(Calendar.DAY_OF_MONTH)) }
    var pendingConfirm by remember { mutableStateOf(false) }

    val brandContentColor = expressiveContrastTextColor(
        background = palette.brand,
        preferred = palette.onBrand
    )

    fun daysInMonth(year: Int, month: Int): Int {
        val c = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return c.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun leadingEmptyCells(year: Int, month: Int): Int {
        val c = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return (c.get(Calendar.DAY_OF_WEEK) + 5) % 7
    }

    val isTodaySelected = selectedYear == todayCal.get(Calendar.YEAR) &&
        selectedMonth == todayCal.get(Calendar.MONTH) &&
        selectedDay == todayCal.get(Calendar.DAY_OF_MONTH)

    val isYesterdaySelected = selectedYear == yesterdayCal.get(Calendar.YEAR) &&
        selectedMonth == yesterdayCal.get(Calendar.MONTH) &&
        selectedDay == yesterdayCal.get(Calendar.DAY_OF_MONTH)

    ExpressiveOriginDialog(
        visible = true,
        originBounds = originBounds,
        scrimColor = palette.bg.copy(alpha = 0.65f),
        onDismissRequest = { pendingConfirm = false },
        onDismissFinished = {
            if (pendingConfirm) {
                pendingConfirm = false
                onConfirm(selectedYear, selectedMonth, selectedDay)
            } else {
                onDismiss()
            }
        },
        contentAlignment = Alignment.Center,
        contentPadding = 18.dp
    ) { progress, requestClose ->
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(32.dp),
            color = palette.s1,
            border = BorderStroke(1.dp, palette.s3.copy(alpha = palette.s3.alpha * progress)),
            shadowElevation = (12f * progress).dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header row with title & `< YYYY >` pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = resolvedTitle,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.t1
                    )
                    YearStepperPill(
                        year = displayedYear,
                        palette = palette,
                        onYearChange = { newYear ->
                            monthNavDirection = if (newYear >= displayedYear) 1 else -1
                            displayedYear = newYear
                            val maxDay = daysInMonth(newYear, displayedMonth)
                            if (selectedYear == newYear && selectedDay > maxDay) selectedDay = maxDay
                        }
                    )
                }

                if (showQuickShortcuts) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickDateShortcutChip(
                            label = stringResource(R.string.action_today),
                            selected = isTodaySelected,
                            palette = palette,
                            onClick = {
                                haptics.tick()
                                val y = todayCal.get(Calendar.YEAR)
                                val m = todayCal.get(Calendar.MONTH)
                                val d = todayCal.get(Calendar.DAY_OF_MONTH)
                                monthNavDirection = if (y * 12 + m >= displayedYear * 12 + displayedMonth) 1 else -1
                                displayedYear = y; displayedMonth = m
                                selectedYear = y; selectedMonth = m; selectedDay = d
                            },
                            modifier = Modifier.testTag("date_shortcut_today")
                        )
                        QuickDateShortcutChip(
                            label = stringResource(R.string.action_yesterday),
                            selected = isYesterdaySelected,
                            palette = palette,
                            onClick = {
                                haptics.tick()
                                val y = yesterdayCal.get(Calendar.YEAR)
                                val m = yesterdayCal.get(Calendar.MONTH)
                                val d = yesterdayCal.get(Calendar.DAY_OF_MONTH)
                                monthNavDirection = if (y * 12 + m >= displayedYear * 12 + displayedMonth) 1 else -1
                                displayedYear = y; displayedMonth = m
                                selectedYear = y; selectedMonth = m; selectedDay = d
                            },
                            modifier = Modifier.testTag("date_shortcut_yesterday")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Month navigation row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AlcanciaIconButton(
                        onClick = {
                            haptics.tick()
                            monthNavDirection = -1
                            if (displayedMonth == 0) {
                                displayedMonth = 11
                                displayedYear -= 1
                            } else {
                                displayedMonth -= 1
                            }
                        },
                        gesture = IconGesture.NudgeLeft,
                        visualSize = 40.dp,
                        containerColor = palette.s2,
                        modifier = Modifier.testTag("date_prev_month_btn")
                    ) { iconModifier ->
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = stringResource(R.string.picker_prev_month),
                            tint = palette.t1,
                            modifier = iconModifier.size(20.dp)
                        )
                    }

                    AnimatedContent(
                        targetState = displayedYear to displayedMonth,
                        transitionSpec = {
                            if (!animationsEnabled) {
                                EnterTransition.None togetherWith ExitTransition.None
                            } else {
                                val dir = monthNavDirection
                                (fadeIn(tween(150)) + slideInHorizontally(tween(190)) { dir * it / 3 }) togetherWith
                                    (fadeOut(tween(110)) + slideOutHorizontally(tween(150)) { -dir * it / 4 })
                            }
                        },
                        label = "date_month_label_slide"
                    ) { (yr, mo) ->
                        val displayedCal = remember(yr, mo) {
                            Calendar.getInstance().apply {
                                clear()
                                set(Calendar.YEAR, yr)
                                set(Calendar.MONTH, mo)
                                set(Calendar.DAY_OF_MONTH, 1)
                            }
                        }
                        Text(
                            text = LocaleDateHelper.formatMonthYear(displayedCal, languageCode),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.t1
                        )
                    }

                    AlcanciaIconButton(
                        onClick = {
                            haptics.tick()
                            monthNavDirection = 1
                            if (displayedMonth == 11) {
                                displayedMonth = 0
                                displayedYear += 1
                            } else {
                                displayedMonth += 1
                            }
                        },
                        gesture = IconGesture.NudgeRight,
                        visualSize = 40.dp,
                        containerColor = palette.s2,
                        modifier = Modifier.testTag("date_next_month_btn")
                    ) { iconModifier ->
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = stringResource(R.string.picker_next_month),
                            tint = palette.t1,
                            modifier = iconModifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Weekday header
                Row(modifier = Modifier.fillMaxWidth()) {
                    weekdayInitials.forEach { wd ->
                        Text(
                            text = wd,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.t2,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Animated calendar grid (48.dp touch rows, AsymmetricBadge selected day)
                AnimatedContent(
                    targetState = displayedYear to displayedMonth,
                    transitionSpec = {
                        if (!animationsEnabled) {
                            EnterTransition.None togetherWith ExitTransition.None
                        } else {
                            val dir = monthNavDirection
                            (fadeIn(tween(150)) + slideInHorizontally(tween(210)) { dir * it / 5 }) togetherWith
                                (fadeOut(tween(100)) + slideOutHorizontally(tween(160)) { -dir * it / 6 })
                        }
                    },
                    label = "date_calendar_grid_slide"
                ) { (gridYear, gridMonth) ->
                    val totalDays = remember(gridYear, gridMonth) { daysInMonth(gridYear, gridMonth) }
                    val leadingBlanks = remember(gridYear, gridMonth) { leadingEmptyCells(gridYear, gridMonth) }
                    val totalCells = leadingBlanks + totalDays
                    val rows = (totalCells + 6) / 7

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        for (r in 0 until rows) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                for (c in 0..6) {
                                    val cellIndex = r * 7 + c
                                    val dayNum = cellIndex - leadingBlanks + 1
                                    if (dayNum in 1..totalDays) {
                                        val isSelected = gridYear == selectedYear &&
                                            gridMonth == selectedMonth &&
                                            dayNum == selectedDay
                                        val isToday = gridYear == todayCal.get(Calendar.YEAR) &&
                                            gridMonth == todayCal.get(Calendar.MONTH) &&
                                            dayNum == todayCal.get(Calendar.DAY_OF_MONTH)

                                        val dayInteraction = remember { MutableInteractionSource() }
                                        val dayBg by animateColorAsState(
                                            targetValue = if (isSelected) palette.brand else Color.Transparent,
                                            animationSpec = if (!animationsEnabled) snap() else tween(durationMillis = 140),
                                            label = "date_day_bg"
                                        )
                                        val dayScale by animateFloatAsState(
                                            targetValue = if (isSelected) 1.04f else 1f,
                                            animationSpec = if (!animationsEnabled) snap() else ExpressiveMotion.SpatialBouncy,
                                            label = "date_day_scale"
                                        )
                                        val dayShape = if (isSelected) ExpressiveCornerShapes.AsymmetricBadge else CircleShape
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .graphicsLayer {
                                                    scaleX = dayScale
                                                    scaleY = dayScale
                                                }
                                                .expressivePress(dayInteraction, pressedScale = 0.86f)
                                                .clickable(
                                                    interactionSource = dayInteraction,
                                                    indication = null
                                                ) {
                                                    haptics.tick()
                                                    selectedYear = gridYear
                                                    selectedMonth = gridMonth
                                                    selectedDay = dayNum
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(dayShape)
                                                    .background(dayBg),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = dayNum.toString(),
                                                    fontSize = 14.sp,
                                                    fontFamily = numberFont,
                                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                                    color = when {
                                                        isSelected -> brandContentColor
                                                        isToday -> palette.accent
                                                        else -> palette.t1
                                                    }
                                                )
                                            }
                                        }
                                    } else {
                                        Spacer(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val cancelDateInteraction = remember { MutableInteractionSource() }
                    TextButton(
                        onClick = {
                            haptics.tick()
                            pendingConfirm = false
                            requestClose()
                        },
                        interactionSource = cancelDateInteraction,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .expressivePress(cancelDateInteraction, pressedScale = 0.92f)
                    ) {
                        Text(
                            text = stringResource(R.string.action_cancel),
                            color = palette.t2,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    val acceptDateInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = {
                            haptics.confirm()
                            pendingConfirm = true
                            requestClose()
                        },
                        interactionSource = acceptDateInteraction,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.brand,
                            contentColor = brandContentColor
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .expressivePress(acceptDateInteraction, pressedScale = 0.92f)
                            .testTag("date_picker_confirm_btn")
                    ) {
                        Text(stringResource(R.string.action_accept), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickDateShortcutChip(
    label: String,
    selected: Boolean,
    palette: InicioPalette.Colors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = CircleShape,
        color = if (selected) palette.accent.copy(alpha = 0.18f) else palette.s2,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) palette.accent else palette.s3
        ),
        modifier = modifier
            .height(48.dp)
            .expressivePress(interactionSource, pressedScale = 0.92f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) palette.accent else palette.t1
            )
        }
    }
}
