package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map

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
        shape = CircleShape,
        color = palette.s2,
        border = BorderStroke(0.5.dp, palette.s3),
        modifier = modifier.height(40.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            val prevYearInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(38.dp)
                    .expressivePress(prevYearInteraction, pressedScale = 0.86f)
                    .clip(CircleShape)
                    .clickable(
                        enabled = year > minYear,
                        interactionSource = prevYearInteraction,
                        indication = null
                    ) {
                        haptics.tick()
                        onYearChange((year - 1).coerceAtLeast(minYear))
                    }
                    .testTag("year_prev_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.picker_prev_year),
                    tint = if (year > minYear) palette.t1 else palette.t2.copy(alpha = 0.4f),
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = year.toString(),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = numberFont,
                color = palette.t1,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            val nextYearInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(38.dp)
                    .expressivePress(nextYearInteraction, pressedScale = 0.86f)
                    .clip(CircleShape)
                    .clickable(
                        enabled = year < maxYear,
                        interactionSource = nextYearInteraction,
                        indication = null
                    ) {
                        haptics.tick()
                        onYearChange((year + 1).coerceAtMost(maxYear))
                    }
                    .testTag("year_next_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.picker_next_year),
                    tint = if (year < maxYear) palette.t1 else palette.t2.copy(alpha = 0.4f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/** Custom Material You / dark wheel time picker in 12-hour format with AM/PM segmented toggle. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomTimePickerSheet(
    initialHour24: Int,
    initialMinute: Int,
    palette: InicioPalette.Colors,
    onDismiss: () -> Unit,
    onConfirm: (hour24: Int, minute: Int) -> Unit,
    title: String? = null
) {
    val resolvedTitle = title ?: stringResource(R.string.picker_select_time)
    val haptics = LocalAlcanciaHaptics.current
    val numberFont = LocalNumberFontFamily.current
    val (initHour12, initIsPm) = remember(initialHour24) { TimeFormatUtils.to12HourParts(initialHour24) }

    var selectedHour12 by remember { mutableIntStateOf(initHour12) }
    var selectedMinute by remember { mutableIntStateOf(initialMinute.coerceIn(0, 59)) }
    var isPm by remember { mutableStateOf(initIsPm) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val hourItems = remember { (1..12).toList() }
    val minuteItems = remember { (0..59).toList() }

    val previewText = remember(selectedHour12, selectedMinute, isPm) {
        val amPm = if (isPm) "PM" else "AM"
        String.format(Locale.US, "%d:%02d %s", selectedHour12, selectedMinute, amPm)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = palette.s1,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(palette.s3)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = resolvedTitle,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = palette.t1,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Live 12h preview pill
            Surface(
                shape = CircleShape,
                color = palette.s2,
                border = BorderStroke(1.dp, palette.s3)
            ) {
                Text(
                    text = previewText,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = numberFont,
                    color = palette.accent,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                WheelNumberColumn(
                    items = hourItems,
                    initialIndex = hourItems.indexOf(selectedHour12).coerceAtLeast(0),
                    formatItem = { it.toString() },
                    palette = palette,
                    onSelectedChanged = { newValue ->
                        if (newValue != selectedHour12) {
                            selectedHour12 = newValue
                            haptics.tick()
                        }
                    },
                    modifier = Modifier
                        .width(76.dp)
                        .testTag("time_picker_hour_wheel")
                )

                Text(
                    text = ":",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = numberFont,
                    color = palette.t1,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )

                WheelNumberColumn(
                    items = minuteItems,
                    initialIndex = selectedMinute.coerceIn(0, 59),
                    formatItem = { String.format(Locale.US, "%02d", it) },
                    palette = palette,
                    onSelectedChanged = { newValue ->
                        if (newValue != selectedMinute) {
                            selectedMinute = newValue
                            haptics.tick()
                        }
                    },
                    modifier = Modifier
                        .width(76.dp)
                        .testTag("time_picker_minute_wheel")
                )

                Spacer(modifier = Modifier.width(18.dp))

                // Segmented AM / PM toggle
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.s2,
                    border = BorderStroke(1.dp, palette.s3)
                ) {
                    Column(
                        modifier = Modifier.padding(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AmPmSegmentButton(
                            label = "AM",
                            selected = !isPm,
                            palette = palette,
                            onClick = {
                                if (isPm) {
                                    isPm = false
                                    haptics.tick()
                                }
                            },
                            modifier = Modifier.testTag("time_picker_am_btn")
                        )
                        AmPmSegmentButton(
                            label = "PM",
                            selected = isPm,
                            palette = palette,
                            onClick = {
                                if (!isPm) {
                                    isPm = true
                                    haptics.tick()
                                }
                            },
                            modifier = Modifier.testTag("time_picker_pm_btn")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val cancelTimeInteraction = remember { MutableInteractionSource() }
                TextButton(
                    onClick = {
                        haptics.tick()
                        onDismiss()
                    },
                    interactionSource = cancelTimeInteraction,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .expressivePress(cancelTimeInteraction, pressedScale = 0.94f)
                ) {
                    Text(stringResource(R.string.action_cancel), color = palette.t2, fontWeight = FontWeight.Medium)
                }

                val acceptTimeInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = {
                        haptics.confirm()
                        onConfirm(TimeFormatUtils.to24Hour(selectedHour12, isPm), selectedMinute)
                    },
                    interactionSource = acceptTimeInteraction,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.brand,
                        contentColor = palette.onBrand
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .expressivePress(acceptTimeInteraction, pressedScale = 0.94f)
                        .testTag("time_picker_confirm_btn")
                ) {
                    Text(stringResource(R.string.action_accept), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun AmPmSegmentButton(
    label: String,
    selected: Boolean,
    palette: InicioPalette.Colors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bg by animateColorAsState(
        targetValue = if (selected) palette.brand else Color.Transparent,
        animationSpec = tween(durationMillis = 160),
        label = "ampm_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) palette.onBrand else palette.t2,
        animationSpec = tween(durationMillis = 160),
        label = "ampm_fg"
    )
    val selectedScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.95f,
        animationSpec = ExpressiveSoftSpring,
        label = "ampm_selected_scale"
    )
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(width = 58.dp, height = 42.dp)
            .graphicsLayer {
                scaleX = selectedScale
                scaleY = selectedScale
            }
            .expressivePress(interactionSource, pressedScale = 0.90f)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = fg
        )
    }
}

@Composable
private fun WheelNumberColumn(
    items: List<Int>,
    initialIndex: Int,
    formatItem: (Int) -> String,
    palette: InicioPalette.Colors,
    onSelectedChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val itemHeight = 46.dp
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex.coerceIn(0, items.lastIndex))
    val snapBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val numberFont = LocalNumberFontFamily.current

    val centeredIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
            layoutInfo.visibleItemsInfo.minByOrNull { item ->
                kotlin.math.abs((item.offset + item.size / 2) - viewportCenter)
            }?.index ?: initialIndex
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow { centeredIndex }
            .distinctUntilChanged()
            .filter { it in items.indices }
            .map { items[it] }
            .collect { value -> onSelectedChanged(value) }
    }

    Box(
        modifier = modifier.height(itemHeight * 3),
        contentAlignment = Alignment.Center
    ) {
        // Center selection highlight bar
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.s2,
            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.25f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(itemHeight)
        ) {}

        LazyColumn(
            state = listState,
            flingBehavior = snapBehavior,
            contentPadding = PaddingValues(vertical = itemHeight),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {
            items(items.size) { index ->
                val isCentered = index == centeredIndex
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = formatItem(items[index]),
                        fontSize = if (isCentered) 24.sp else 18.sp,
                        fontWeight = if (isCentered) FontWeight.SemiBold else FontWeight.Normal,
                        fontFamily = numberFont,
                        color = if (isCentered) palette.t1 else palette.t2.copy(alpha = 0.55f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/** Custom Material You / dark Date Picker sheet with Hoy/Ayer shortcuts, `< YYYY >`, month nav, and day grid. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomDatePickerSheet(
    initialDateMillis: Long,
    palette: InicioPalette.Colors,
    onDismiss: () -> Unit,
    onConfirm: (selectedYear: Int, selectedMonth: Int, selectedDay: Int) -> Unit,
    title: String? = null,
    showQuickShortcuts: Boolean = true
) {
    val resolvedTitle = title ?: stringResource(R.string.picker_select_date)
    val languageCode = LocalConfiguration.current.locales[0].language
    val weekdayInitials = remember(languageCode) { LocaleDateHelper.weekdayInitialsMondayFirst(languageCode) }
    val haptics = LocalAlcanciaHaptics.current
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
    var selectedYear by remember { mutableIntStateOf(initialCal.get(Calendar.YEAR)) }
    var selectedMonth by remember { mutableIntStateOf(initialCal.get(Calendar.MONTH)) }
    var selectedDay by remember { mutableIntStateOf(initialCal.get(Calendar.DAY_OF_MONTH)) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
        // Convert Sunday=1..Saturday=7 to Monday=0..Sunday=6
        return (c.get(Calendar.DAY_OF_WEEK) + 5) % 7
    }

    val totalDays = remember(displayedYear, displayedMonth) { daysInMonth(displayedYear, displayedMonth) }
    val leadingBlanks = remember(displayedYear, displayedMonth) { leadingEmptyCells(displayedYear, displayedMonth) }

    val isTodaySelected = selectedYear == todayCal.get(Calendar.YEAR) &&
        selectedMonth == todayCal.get(Calendar.MONTH) &&
        selectedDay == todayCal.get(Calendar.DAY_OF_MONTH)

    val isYesterdaySelected = selectedYear == yesterdayCal.get(Calendar.YEAR) &&
        selectedMonth == yesterdayCal.get(Calendar.MONTH) &&
        selectedDay == yesterdayCal.get(Calendar.DAY_OF_MONTH)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = palette.s1,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(palette.s3)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = resolvedTitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.t1
                )
                YearStepperPill(
                    year = displayedYear,
                    palette = palette,
                    onYearChange = { newYear ->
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
                val prevMonthInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .expressivePress(prevMonthInteraction, pressedScale = 0.86f)
                        .clip(CircleShape)
                        .background(palette.s2)
                        .clickable(
                            interactionSource = prevMonthInteraction,
                            indication = null
                        ) {
                            haptics.tick()
                            if (displayedMonth == 0) {
                                displayedMonth = 11
                                displayedYear -= 1
                            } else {
                                displayedMonth -= 1
                            }
                        }
                        .testTag("date_prev_month_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.picker_prev_month),
                        tint = palette.t1,
                        modifier = Modifier.size(20.dp)
                    )
                }

                val displayedCal = remember(displayedYear, displayedMonth) {
                    Calendar.getInstance().apply {
                        clear()
                        set(Calendar.YEAR, displayedYear)
                        set(Calendar.MONTH, displayedMonth)
                        set(Calendar.DAY_OF_MONTH, 1)
                    }
                }
                Text(
                    text = LocaleDateHelper.formatMonthYear(displayedCal, languageCode),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.t1
                )

                val nextMonthInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .expressivePress(nextMonthInteraction, pressedScale = 0.86f)
                        .clip(CircleShape)
                        .background(palette.s2)
                        .clickable(
                            interactionSource = nextMonthInteraction,
                            indication = null
                        ) {
                            haptics.tick()
                            if (displayedMonth == 11) {
                                displayedMonth = 0
                                displayedYear += 1
                            } else {
                                displayedMonth += 1
                            }
                        }
                        .testTag("date_next_month_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.picker_next_month),
                        tint = palette.t1,
                        modifier = Modifier.size(20.dp)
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
                        fontWeight = FontWeight.Medium,
                        color = palette.t2,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Calendar grid (6 rows max, compact height)
            val totalCells = leadingBlanks + totalDays
            val rows = (totalCells + 6) / 7
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (r in 0 until rows) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (c in 0..6) {
                            val cellIndex = r * 7 + c
                            val dayNum = cellIndex - leadingBlanks + 1
                            if (dayNum in 1..totalDays) {
                                val isSelected = displayedYear == selectedYear &&
                                    displayedMonth == selectedMonth &&
                                    dayNum == selectedDay
                                val isToday = displayedYear == todayCal.get(Calendar.YEAR) &&
                                    displayedMonth == todayCal.get(Calendar.MONTH) &&
                                    dayNum == todayCal.get(Calendar.DAY_OF_MONTH)

                                val dayInteraction = remember { MutableInteractionSource() }
                                val dayBg by animateColorAsState(
                                    targetValue = if (isSelected) palette.brand else Color.Transparent,
                                    animationSpec = tween(durationMillis = 140),
                                    label = "date_day_bg"
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp)
                                        .expressivePress(dayInteraction, pressedScale = 0.86f)
                                        .clip(CircleShape)
                                        .background(dayBg)
                                        .clickable(
                                            interactionSource = dayInteraction,
                                            indication = null
                                        ) {
                                            haptics.tick()
                                            selectedYear = displayedYear
                                            selectedMonth = displayedMonth
                                            selectedDay = dayNum
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dayNum.toString(),
                                        fontSize = 13.sp,
                                        fontFamily = numberFont,
                                        fontWeight = if (isSelected || isToday) FontWeight.SemiBold else FontWeight.Normal,
                                        color = when {
                                            isSelected -> palette.onBrand
                                            isToday -> palette.accent
                                            else -> palette.t1
                                        }
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f).height(40.dp))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val cancelDateInteraction = remember { MutableInteractionSource() }
                TextButton(
                    onClick = {
                        haptics.tick()
                        onDismiss()
                    },
                    interactionSource = cancelDateInteraction,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .expressivePress(cancelDateInteraction, pressedScale = 0.94f)
                ) {
                    Text(stringResource(R.string.action_cancel), color = palette.t2, fontWeight = FontWeight.Medium)
                }

                val acceptDateInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = {
                        haptics.confirm()
                        onConfirm(selectedYear, selectedMonth, selectedDay)
                    },
                    interactionSource = acceptDateInteraction,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.brand,
                        contentColor = palette.onBrand
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .expressivePress(acceptDateInteraction, pressedScale = 0.94f)
                        .testTag("date_picker_confirm_btn")
                ) {
                    Text(stringResource(R.string.action_accept), fontWeight = FontWeight.SemiBold)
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
            .minimumInteractiveComponentSize()
            .height(36.dp)
            .expressivePress(interactionSource, pressedScale = 0.93f)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = if (selected) palette.accent else palette.t1
            )
        }
    }
}
