package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.CustomTimePickerSheet
import com.example.ui.components.IconGesture
import com.example.ui.components.TimeFormatUtils
import com.example.ui.components.expressivePress
import com.example.ui.components.iconGesture
import com.example.ui.theme.LocalIsCompactDensity
import com.example.ui.viewmodel.AlcanciaViewModel
import com.example.util.LocalAlcanciaHaptics
import com.example.util.ReminderHelper
import kotlinx.coroutines.launch

@Composable
fun AjustesRecordatoriosScreen(
    viewModel: AlcanciaViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val settings by viewModel.settingsState.collectAsStateWithLifecycle()
    val customMessage by viewModel.reminderCustomMessage.collectAsStateWithLifecycle()
    val palette = resolveInicioPalette(settings)
    val isCompact = LocalIsCompactDensity.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var hasNotificationPermission by remember {
        mutableStateOf(ReminderHelper.areNotificationsEnabled(context))
    }
    var isBatteryOptimized by remember {
        mutableStateOf(!ReminderHelper.isBatteryOptimizationIgnored(context))
    }
    var showTimePicker by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotificationPermission = ReminderHelper.areNotificationsEnabled(context)
                isBatteryOptimized = !ReminderHelper.isBatteryOptimizationIgnored(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasNotificationPermission = isGranted
        scope.launch {
            if (isGranted) {
                snackbarHostState.showSnackbar(context.getString(R.string.rem_perm_granted))
            } else {
                snackbarHostState.showSnackbar(context.getString(R.string.rem_perm_denied))
            }
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(palette.bg),
        containerColor = palette.bg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 92.dp)
            )
        },
        topBar = {
            AjustesSubScreenTopBar(
                title = stringResource(R.string.settings_reminders_title),
                subtitle = stringResource(R.string.rem_subtitle),
                palette = palette,
                onBack = onBack
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = if (isCompact) 14.dp else 20.dp,
                end = if (isCompact) 14.dp else 20.dp,
                top = 8.dp,
                bottom = 124.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!hasNotificationPermission) {
                item {
                    AjustesPaletteCard(
                        palette = palette,
                        borderColor = palette.gasto.copy(alpha = 0.45f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AjustesIconBadge(
                                    icon = Icons.Default.NotificationsOff,
                                    containerColor = palette.gasto.copy(alpha = 0.16f),
                                    iconTint = palette.gasto,
                                    size = 46.dp,
                                    iconSize = 24.dp
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.rem_perm_card_title),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.t1
                                    )
                                    Text(
                                        text = stringResource(R.string.rem_perm_card_sub),
                                        fontSize = 13.sp,
                                        color = palette.gasto
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = stringResource(R.string.rem_perm_card_body),
                                fontSize = 13.sp,
                                color = palette.t2,
                                lineHeight = 19.sp
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            ReminderHelper.openNotificationSettings(context)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.brand,
                                        contentColor = palette.onBrand
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.rem_grant_permission), fontWeight = FontWeight.SemiBold)
                                }

                                OutlinedButton(
                                    onClick = { ReminderHelper.openNotificationSettings(context) },
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = palette.s2,
                                        contentColor = palette.t1
                                    ),
                                    border = BorderStroke(1.dp, palette.s3),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.settings_title))
                                }
                            }
                        }
                    }
                }
            }

            item {
                AjustesPaletteCard(palette = palette) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AjustesIconBadge(
                            icon = Icons.Default.NotificationsActive,
                            containerColor = palette.s2,
                            iconTint = palette.accent,
                            size = 46.dp,
                            iconSize = 24.dp
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.rem_habit_title),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.t1
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.rem_habit_body),
                                fontSize = 13.sp,
                                color = palette.t2,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            item {
                AjustesPaletteCard(palette = palette) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AjustesIconBadge(
                                icon = Icons.Default.Notifications,
                                containerColor = palette.s2,
                                iconTint = palette.ahorro,
                                size = 42.dp,
                                iconSize = 22.dp
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.rem_enable_title),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.t1
                                )
                                val statusText = stringResource(
                                    when {
                                        !settings.remindersEnabled -> R.string.rem_status_off
                                        hasNotificationPermission -> R.string.rem_status_active
                                        else -> R.string.rem_status_waiting
                                    }
                                )
                                Text(
                                    text = statusText,
                                    fontSize = 13.sp,
                                    color = if (settings.remindersEnabled && !hasNotificationPermission) palette.gasto else palette.t2
                                )
                            }
                        }

                        Switch(
                            checked = settings.remindersEnabled,
                            colors = ajustesSwitchColors(palette),
                            modifier = Modifier.testTag("switch_reminders"),
                            onCheckedChange = { isChecked ->
                                if (isChecked && !hasNotificationPermission) {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        ReminderHelper.openNotificationSettings(context)
                                    }
                                }
                                viewModel.setRemindersConfig(isChecked, settings.reminderTime, settings.reminderFrequency)
                                scope.launch {
                                    if (isChecked) {
                                        val displayTime = TimeFormatUtils.format12HourFromStorage(settings.reminderTime)
                                        snackbarHostState.showSnackbar(
                                            context.getString(R.string.rem_scheduled_fmt, displayTime)
                                        )
                                    } else {
                                        snackbarHostState.showSnackbar(context.getString(R.string.rem_disabled_snackbar))
                                    }
                                }
                            }
                        )
                    }
                }
            }

            if (settings.remindersEnabled) {
                item {
                    val parts = settings.reminderTime.split(":")
                    val currentHour = parts.getOrNull(0)?.toIntOrNull() ?: 20
                    val currentMinute = parts.getOrNull(1)?.toIntOrNull() ?: 0

                    AjustesPaletteCard(
                        palette = palette,
                        onClick = { showTimePicker = true }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                AjustesIconBadge(
                                    icon = Icons.Default.AccessTime,
                                    containerColor = palette.s2,
                                    iconTint = palette.accent,
                                    size = 42.dp,
                                    iconSize = 22.dp
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.rem_time_title),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.t1
                                    )
                                    Text(
                                        text = stringResource(R.string.rem_time_sub),
                                        fontSize = 13.sp,
                                        color = palette.t2
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = palette.s3,
                                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.35f)),
                                modifier = Modifier.padding(start = 8.dp)
                            ) {
                                Text(
                                    text = TimeFormatUtils.format12HourFromStorage(settings.reminderTime),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.accent,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                item {
                    AjustesPaletteCard(palette = palette) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AjustesIconBadge(
                                    icon = Icons.Default.DateRange,
                                    containerColor = palette.s2,
                                    iconTint = palette.accent,
                                    size = 42.dp,
                                    iconSize = 22.dp
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.rem_freq_title),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.t1
                                    )
                                    Text(
                                        text = stringResource(R.string.rem_freq_sub),
                                        fontSize = 13.sp,
                                        color = palette.t2
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            val frequencies = listOf(
                                "DAILY" to stringResource(R.string.rem_freq_daily),
                                "WEEKDAYS" to stringResource(R.string.rem_freq_weekdays),
                                "WEEKENDS" to stringResource(R.string.rem_freq_weekends)
                            )

                            val haptics = LocalAlcanciaHaptics.current
                            val cs = MaterialTheme.colorScheme
                            @OptIn(ExperimentalMaterial3ExpressiveApi::class)
                            val toggleColors = ToggleButtonDefaults.colors(
                                containerColor = cs.surfaceContainerHigh,
                                contentColor = cs.onSurfaceVariant,
                                checkedContainerColor = cs.secondaryContainer,
                                checkedContentColor = cs.onSecondaryContainer
                            )
                            @OptIn(ExperimentalMaterial3ExpressiveApi::class)
                            Column(verticalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
                                frequencies.forEachIndexed { index, (key, label) ->
                                    val isSelected = settings.reminderFrequency == key
                                    val interactionSource = remember(key) { MutableInteractionSource() }
                                    val shapes = when (index) {
                                        0 -> ToggleButtonShapes(
                                            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 8.dp, bottomEnd = 8.dp),
                                            pressedShape = RoundedCornerShape(10.dp),
                                            checkedShape = RoundedCornerShape(50)
                                        )
                                        frequencies.lastIndex -> ToggleButtonShapes(
                                            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
                                            pressedShape = RoundedCornerShape(10.dp),
                                            checkedShape = RoundedCornerShape(50)
                                        )
                                        else -> ToggleButtonShapes(
                                            shape = RoundedCornerShape(8.dp),
                                            pressedShape = RoundedCornerShape(10.dp),
                                            checkedShape = RoundedCornerShape(50)
                                        )
                                    }
                                    ToggleButton(
                                        checked = isSelected,
                                        onCheckedChange = {
                                            if (!isSelected) {
                                                haptics.tick()
                                                viewModel.setRemindersConfig(true, settings.reminderTime, key)
                                            }
                                        },
                                        shapes = shapes,
                                        colors = toggleColors,
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                        interactionSource = interactionSource,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                            .expressivePress(interactionSource, pressedScale = 0.90f)
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 14.sp,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    AjustesPaletteCard(
                        palette = palette,
                        containerColor = palette.s2,
                        borderColor = palette.s3
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AjustesIconBadge(
                                    icon = Icons.Default.Edit,
                                    containerColor = palette.s1,
                                    iconTint = palette.accent,
                                    size = 42.dp,
                                    iconSize = 22.dp
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.rem_msg_title),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.t1
                                    )
                                    Text(
                                        text = stringResource(R.string.rem_msg_sub),
                                        fontSize = 13.sp,
                                        color = palette.t2
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            OutlinedTextField(
                                value = customMessage,
                                onValueChange = { viewModel.updateReminderCustomMessage(it) },
                                label = { Text(stringResource(R.string.rem_msg_label)) },
                                placeholder = { Text(ReminderHelper.DEFAULT_REMINDER_MESSAGE) },
                                minLines = 2,
                                maxLines = 4,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = palette.t1,
                                    unfocusedTextColor = palette.t1,
                                    focusedContainerColor = palette.s1,
                                    unfocusedContainerColor = palette.s1,
                                    focusedBorderColor = palette.accent,
                                    unfocusedBorderColor = palette.s3,
                                    focusedLabelColor = palette.accent,
                                    unfocusedLabelColor = palette.t2,
                                    focusedPlaceholderColor = palette.t2.copy(alpha = 0.7f),
                                    unfocusedPlaceholderColor = palette.t2.copy(alpha = 0.7f),
                                    cursorColor = palette.accent
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reminder_custom_message_field")
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = stringResource(R.string.rem_msg_helper),
                                fontSize = 12.sp,
                                color = palette.t2,
                                lineHeight = 16.sp
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            val resetMsgInteraction = remember { MutableInteractionSource() }
                            OutlinedButton(
                                onClick = {
                                    viewModel.resetReminderCustomMessage()
                                    scope.launch {
                                        snackbarHostState.showSnackbar(context.getString(R.string.rem_msg_restored))
                                    }
                                },
                                interactionSource = resetMsgInteraction,
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = palette.s1,
                                    contentColor = palette.t1
                                ),
                                border = BorderStroke(1.dp, palette.s3),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("reset_reminder_message_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RestartAlt,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .iconGesture(resetMsgInteraction, IconGesture.Spin360)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.rem_msg_reset_btn),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                item {
                    AjustesPaletteCard(palette = palette) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AjustesIconBadge(
                                    icon = if (isBatteryOptimized) Icons.Default.BatteryAlert else Icons.Default.BatteryChargingFull,
                                    containerColor = palette.s2,
                                    iconTint = if (isBatteryOptimized) palette.accent else palette.ingreso,
                                    size = 42.dp,
                                    iconSize = 22.dp
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.rem_battery_title),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.t1
                                    )
                                    Text(
                                        text = stringResource(
                                            if (isBatteryOptimized) R.string.rem_battery_optimized else R.string.rem_battery_unrestricted
                                        ),
                                        fontSize = 13.sp,
                                        color = if (isBatteryOptimized) palette.accent else palette.ingreso
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = stringResource(
                                    if (isBatteryOptimized) R.string.rem_battery_body_optimized else R.string.rem_battery_body_ok
                                ),
                                fontSize = 13.sp,
                                color = palette.t2,
                                lineHeight = 18.sp
                            )

                            if (isBatteryOptimized) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = {
                                        ReminderHelper.requestIgnoreBatteryOptimization(context)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.s2,
                                        contentColor = palette.t1
                                    ),
                                    border = BorderStroke(1.dp, palette.s3),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.rem_battery_allow_btn), fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }

                item {
                    AjustesPaletteCard(palette = palette) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.rem_test_title),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.t1
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.rem_test_body),
                                fontSize = 13.sp,
                                color = palette.t2,
                                lineHeight = 18.sp
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            val testNotifInteraction = remember { MutableInteractionSource() }
                            OutlinedButton(
                                onClick = {
                                    if (!hasNotificationPermission) {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            ReminderHelper.openNotificationSettings(context)
                                        }
                                    } else {
                                        ReminderHelper.sendSavingsNotification(context, isTest = true)
                                        scope.launch {
                                            snackbarHostState.showSnackbar(context.getString(R.string.rem_test_sent))
                                        }
                                    }
                                },
                                interactionSource = testNotifInteraction,
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = palette.s2,
                                    contentColor = palette.t1
                                ),
                                border = BorderStroke(1.dp, palette.s3),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(
                                    Icons.Default.Send,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .iconGesture(testNotifInteraction, IconGesture.NudgeRight)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.rem_test_btn), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTimePicker) {
        val parts = settings.reminderTime.split(":")
        val currentHour = parts.getOrNull(0)?.toIntOrNull() ?: 20
        val currentMinute = parts.getOrNull(1)?.toIntOrNull() ?: 0
        CustomTimePickerSheet(
            initialHour24 = currentHour,
            initialMinute = currentMinute,
            palette = palette,
            title = stringResource(R.string.rem_time_title),
            onDismiss = { showTimePicker = false },
            onConfirm = { hour24, minute ->
                val storageTime = TimeFormatUtils.format24HourStorage(hour24, minute)
                val displayTime = TimeFormatUtils.format12Hour(hour24, minute)
                viewModel.setRemindersConfig(true, storageTime, settings.reminderFrequency)
                showTimePicker = false
                scope.launch {
                    snackbarHostState.showSnackbar(
                        context.getString(R.string.rem_time_updated_fmt, displayTime)
                    )
                }
            }
        )
    }
}
