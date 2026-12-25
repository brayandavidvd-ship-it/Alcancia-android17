package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsBackupRestore
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BottomNavMetrics
import com.example.BuildConfig
import com.example.R
import com.example.data.model.AppSettingsEntity
import com.example.ui.components.AlcanciaIconButton
import com.example.ui.components.AlcanciaModalBottomSheet
import com.example.ui.components.IconGesture
import com.example.ui.components.InteractiveEmptyShape
import com.example.ui.theme.ColorblindExpenseColor
import com.example.ui.theme.ColorblindIncomeColor
import com.example.ui.theme.ColorblindSavingsColor
import com.example.ui.theme.LocalIsCompactDensity
import com.example.ui.viewmodel.AlcanciaViewModel
import com.example.ui.viewmodel.AppTab
import com.example.util.AppConfig

enum class AjustesSection {
    PERSONALIZACION,
    INTERFAZ,
    SEGURIDAD,
    RECORDATORIOS,
    IA_AHORROS,
    COPIAS_Y_DATOS,
    INFO_APP
}

@Composable
fun resolveInicioPalette(settings: AppSettingsEntity): InicioPalette.Colors {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (settings.themeMode) {
        "LIGHT" -> false
        "DARK" -> true
        else -> systemDark
    }
    val useMaterialYou = settings.useDynamicColors && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val rawPalette = if (useMaterialYou) {
        val cs = MaterialTheme.colorScheme
        val semanticBase = if (isDark) InicioPalette.Dark else InicioPalette.Light
        InicioPalette.Colors(
            bg = cs.background,
            s1 = cs.surfaceContainerLow,
            s2 = cs.surfaceContainer,
            s3 = cs.surfaceContainerHigh,
            brand = cs.primary,
            onBrand = cs.onPrimary,
            accent = cs.primary,
            ingreso = semanticBase.ingreso,
            gasto = semanticBase.gasto,
            ahorro = cs.tertiary,
            t1 = cs.onSurface,
            t2 = cs.onSurfaceVariant,
            chipBg = cs.secondaryContainer,
            chipLight = cs.onSecondaryContainer,
            ringTrack = cs.surfaceContainerHighest,
            navPillActive = cs.secondaryContainer,
            inactiveBlueGray = cs.onSurfaceVariant
        )
    } else {
        if (isDark) InicioPalette.Dark else InicioPalette.Light
    }
    return if (settings.isColorblindPreset) {
        rawPalette.copy(
            ingreso = ColorblindIncomeColor,
            gasto = ColorblindExpenseColor,
            ahorro = ColorblindSavingsColor
        )
    } else {
        rawPalette
    }
}

@Composable
internal fun AjustesSubScreenTopBar(
    title: String,
    palette: InicioPalette.Colors,
    onBack: () -> Unit,
    subtitle: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AlcanciaIconButton(
            onClick = onBack,
            gesture = IconGesture.NudgeLeft,
            visualSize = 44.dp,
            containerColor = palette.s2,
            border = BorderStroke(1.dp, palette.s3),
            modifier = Modifier.testTag("ajustes_back_button")
        ) { iconModifier ->
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.action_back),
                tint = palette.t1,
                modifier = iconModifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = palette.t1,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = palette.t2,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun AjustesPaletteCard(
    palette: InicioPalette.Colors,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    containerColor: Color = palette.s1,
    borderColor: Color = palette.s3,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(cornerRadius),
            color = containerColor,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Column(content = content)
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(cornerRadius),
            color = containerColor,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Column(content = content)
        }
    }
}

@Composable
internal fun AjustesIconBadge(
    icon: ImageVector,
    containerColor: Color,
    iconTint: Color,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp
) {
    Surface(
        shape = CircleShape,
        color = containerColor,
        modifier = Modifier.size(size)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
internal fun ajustesSwitchColors(palette: InicioPalette.Colors): SwitchColors {
    return SwitchDefaults.colors(
        checkedThumbColor = palette.onBrand,
        checkedTrackColor = palette.brand,
        checkedBorderColor = palette.brand,
        uncheckedThumbColor = palette.t2,
        uncheckedTrackColor = palette.s2,
        uncheckedBorderColor = palette.s3
    )
}

@Composable
internal fun ajustesRadioColors(palette: InicioPalette.Colors) = RadioButtonDefaults.colors(
    selectedColor = palette.accent,
    unselectedColor = palette.t2
)

@Composable
internal fun ajustesTextFieldColors(palette: InicioPalette.Colors): TextFieldColors {
    return OutlinedTextFieldDefaults.colors(
        focusedTextColor = palette.t1,
        unfocusedTextColor = palette.t1,
        focusedContainerColor = palette.s2,
        unfocusedContainerColor = palette.s2,
        focusedBorderColor = palette.accent,
        unfocusedBorderColor = palette.s3,
        focusedLabelColor = palette.accent,
        unfocusedLabelColor = palette.t2,
        focusedPlaceholderColor = palette.t2.copy(alpha = 0.7f),
        unfocusedPlaceholderColor = palette.t2.copy(alpha = 0.7f),
        cursorColor = palette.accent,
        focusedTrailingIconColor = palette.t1,
        unfocusedTrailingIconColor = palette.t2
    )
}

@Composable
internal fun ajustesChipColors(palette: InicioPalette.Colors): SelectableChipColors {
    return FilterChipDefaults.filterChipColors(
        containerColor = palette.s2,
        labelColor = palette.t2,
        selectedContainerColor = palette.s3,
        selectedLabelColor = palette.t1,
        selectedLeadingIconColor = palette.accent
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AjustesScreen(
    viewModel: AlcanciaViewModel,
    modifier: Modifier = Modifier
) {
    var currentSection by remember { mutableStateOf<AjustesSection?>(null) }
    var showHelpFeedbackSheet by remember { mutableStateOf(false) }
    val settings by viewModel.settingsState.collectAsStateWithLifecycle()
    val palette = resolveInicioPalette(settings)
    val isCompact = LocalIsCompactDensity.current

    LaunchedEffect(viewModel) {
        viewModel.tabResetEvent.collect { tab ->
            if (tab == AppTab.AJUSTES) {
                if (currentSection != null) currentSection = null
                showHelpFeedbackSheet = false
            }
        }
    }

    AnimatedContent(
        targetState = currentSection,
        transitionSpec = {
            val enteringSub = targetState != null && initialState == null
            if (enteringSub) {
                (slideInHorizontally(tween(220)) { it / 5 } + fadeIn(tween(180))) togetherWith
                    (slideOutHorizontally(tween(200)) { -it / 8 } + fadeOut(tween(140)))
            } else {
                (slideInHorizontally(tween(220)) { -it / 8 } + fadeIn(tween(180))) togetherWith
                    (slideOutHorizontally(tween(200)) { it / 5 } + fadeOut(tween(140)))
            }
        },
        label = "ajustes_section_transition"
    ) { activeSection ->
    when (activeSection) {
        AjustesSection.PERSONALIZACION -> {
            AjustesPersonalizacionScreen(
                viewModel = viewModel,
                onBack = { currentSection = null }
            )
        }
        AjustesSection.INTERFAZ -> {
            AjustesInterfazScreen(
                viewModel = viewModel,
                onBack = { currentSection = null }
            )
        }
        AjustesSection.SEGURIDAD -> {
            AjustesSeguridadScreen(
                viewModel = viewModel,
                onBack = { currentSection = null }
            )
        }
        AjustesSection.RECORDATORIOS -> {
            AjustesRecordatoriosScreen(
                viewModel = viewModel,
                onBack = { currentSection = null }
            )
        }
        AjustesSection.IA_AHORROS -> {
            AjustesIaAhorrosScreen(
                viewModel = viewModel,
                onBack = { currentSection = null }
            )
        }
        AjustesSection.COPIAS_Y_DATOS -> {
            AjustesDatosScreen(
                viewModel = viewModel,
                onBack = { currentSection = null }
            )
        }
        AjustesSection.INFO_APP -> {
            AjustesInfoScreen(
                settings = settings,
                onBack = { currentSection = null }
            )
        }
        null -> {
            val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(palette.bg)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding(),
                    contentPadding = PaddingValues(
                        start = if (isCompact) 14.dp else 20.dp,
                        end = if (isCompact) 14.dp else 20.dp,
                        top = 16.dp,
                        bottom = navBarBottom + BottomNavMetrics.NavBarTotalOffset + 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 0.dp, bottom = 6.dp)
                                .offset(x = (-4).dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            InteractiveEmptyShape(
                                initialShapeIndex = 3,
                                containerColor = palette.s2,
                                size = 40.dp,
                                touchTargetSize = 48.dp
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.settings_title),
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.t1
                            )
                        }
                    }

                    // Fila 1: 1. Personalización | 2. Preferencias de interfaz
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AjustesNavigationCard(
                                icon = Icons.Default.Palette,
                                title = stringResource(R.string.settings_personalization_title),
                                subtitle = stringResource(R.string.settings_personalization_subtitle),
                                palette = palette,
                                badgeTint = palette.ahorro,
                                testTag = "ajustes_item_personalizacion",
                                onClick = { currentSection = AjustesSection.PERSONALIZACION },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            AjustesNavigationCard(
                                icon = Icons.Default.Vibration,
                                title = stringResource(R.string.settings_interface_title),
                                subtitle = stringResource(R.string.settings_interface_subtitle),
                                palette = palette,
                                testTag = "ajustes_item_interfaz",
                                onClick = { currentSection = AjustesSection.INTERFAZ },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }

                    // Fila 2: 3. Seguridad | 4. Recordatorios
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AjustesNavigationCard(
                                icon = Icons.Default.Security,
                                title = stringResource(R.string.settings_security_title),
                                subtitle = stringResource(R.string.settings_security_subtitle),
                                palette = palette,
                                testTag = "ajustes_item_seguridad",
                                onClick = { currentSection = AjustesSection.SEGURIDAD },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            AjustesNavigationCard(
                                icon = Icons.Default.Notifications,
                                title = stringResource(R.string.settings_reminders_title),
                                subtitle = stringResource(R.string.settings_reminders_subtitle),
                                palette = palette,
                                testTag = "ajustes_item_recordatorios",
                                onClick = { currentSection = AjustesSection.RECORDATORIOS },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }

                    // Fila 3: 5. IA de ahorros | 6. Copias de seguridad y datos
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AjustesNavigationCard(
                                icon = Icons.Default.AutoAwesome,
                                title = stringResource(R.string.settings_ai_title),
                                subtitle = stringResource(R.string.settings_ai_subtitle),
                                palette = palette,
                                badgeTint = if (settings.useDynamicColors && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    palette.accent
                                } else {
                                    InicioPalette.AiSparkle
                                },
                                testTag = "ajustes_item_ia",
                                onClick = { currentSection = AjustesSection.IA_AHORROS },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            AjustesNavigationCard(
                                icon = Icons.Default.SettingsBackupRestore,
                                title = stringResource(R.string.settings_backup_title),
                                subtitle = stringResource(R.string.settings_backup_subtitle),
                                palette = palette,
                                testTag = "ajustes_item_datos",
                                onClick = { currentSection = AjustesSection.COPIAS_Y_DATOS },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }

                    // Fila 4 (ancho completo): 7. Info de la app
                    item {
                        AjustesNavigationCard(
                            icon = Icons.Default.Info,
                            title = stringResource(R.string.settings_info_title),
                            subtitle = stringResource(R.string.settings_info_subtitle),
                            palette = palette,
                            testTag = "ajustes_item_info",
                            onClick = { currentSection = AjustesSection.INFO_APP },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Fila 5 (ancho completo): 8. Ayuda y comentarios
                    item {
                        AjustesNavigationCard(
                            icon = Icons.AutoMirrored.Filled.HelpOutline,
                            title = stringResource(R.string.settings_help_title),
                            subtitle = stringResource(R.string.settings_help_subtitle),
                            palette = palette,
                            testTag = "ajustes_item_ayuda",
                            onClick = { showHelpFeedbackSheet = true },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
    }

    if (showHelpFeedbackSheet) {
        HelpFeedbackBottomSheet(
            palette = palette,
            onDismiss = { showHelpFeedbackSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HelpFeedbackBottomSheet(
    palette: InicioPalette.Colors,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var includeTechInfo by remember { mutableStateOf(false) }

    val launchEmail: (Int, Int) -> Unit = { subjectRes, bodyRes ->
        val subject = context.getString(subjectRes)
        val baseBody = context.getString(bodyRes)
        val fullBody = if (includeTechInfo) {
            val deviceName = "${Build.MANUFACTURER} ${Build.MODEL}".trim()
            val techBlock = context.getString(
                R.string.help_email_tech_info_fmt,
                BuildConfig.VERSION_NAME,
                Build.VERSION.RELEASE,
                Build.VERSION.SDK_INT,
                deviceName
            )
            baseBody + techBlock
        } else {
            baseBody
        }
        onDismiss()
        openSupportEmail(
            context = context,
            subject = subject,
            body = fullBody,
            onNoEmailApp = {
                Toast.makeText(
                    context,
                    context.getString(R.string.help_no_email_app),
                    Toast.LENGTH_LONG
                ).show()
            }
        )
    }

    AlcanciaModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.s1,
        contentColor = palette.t1,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.padding(bottom = 4.dp)) {
                Text(
                    text = stringResource(R.string.settings_help_title),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.t1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.help_sheet_subtitle),
                    fontSize = 13.sp,
                    color = palette.t2
                )
            }

            HelpFeedbackOptionRow(
                icon = Icons.Default.BugReport,
                title = stringResource(R.string.help_option_bug_title),
                subtitle = stringResource(R.string.help_option_bug_subtitle),
                palette = palette,
                badgeTint = palette.gasto,
                testTag = "help_sheet_bug_btn",
                onClick = { launchEmail(R.string.help_email_subject_bug, R.string.help_email_body_bug) }
            )

            HelpFeedbackOptionRow(
                icon = Icons.Default.Lightbulb,
                title = stringResource(R.string.help_option_suggestion_title),
                subtitle = stringResource(R.string.help_option_suggestion_subtitle),
                palette = palette,
                badgeTint = palette.ahorro,
                testTag = "help_sheet_suggestion_btn",
                onClick = { launchEmail(R.string.help_email_subject_suggestion, R.string.help_email_body_suggestion) }
            )

            HelpFeedbackOptionRow(
                icon = Icons.Default.Email,
                title = stringResource(R.string.help_option_contact_title),
                subtitle = stringResource(R.string.help_option_contact_subtitle),
                palette = palette,
                badgeTint = palette.accent,
                testTag = "help_sheet_contact_btn",
                onClick = { launchEmail(R.string.help_email_subject_contact, R.string.help_email_body_contact) }
            )

            Spacer(modifier = Modifier.height(2.dp))

            AjustesPaletteCard(
                palette = palette,
                cornerRadius = 18.dp,
                containerColor = palette.s2,
                onClick = { includeTechInfo = !includeTechInfo }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 60.dp)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.help_include_tech_title),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.t1
                        )
                        Text(
                            text = stringResource(R.string.help_include_tech_subtitle),
                            fontSize = 12.sp,
                            color = palette.t2
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = includeTechInfo,
                        onCheckedChange = { includeTechInfo = it },
                        colors = ajustesSwitchColors(palette),
                        modifier = Modifier.testTag("help_include_tech_switch")
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = palette.t2,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.help_privacy_note),
                    fontSize = 12.sp,
                    color = palette.t2
                )
            }
        }
    }
}

@Composable
private fun HelpFeedbackOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    palette: InicioPalette.Colors,
    badgeTint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    AjustesPaletteCard(
        palette = palette,
        cornerRadius = 18.dp,
        containerColor = palette.s2,
        onClick = onClick,
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 64.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AjustesIconBadge(
                icon = icon,
                containerColor = palette.s3,
                iconTint = badgeTint,
                size = 42.dp,
                iconSize = 20.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.t1,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = palette.t2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.OpenInNew,
                contentDescription = null,
                tint = palette.t2,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

private fun openSupportEmail(
    context: Context,
    subject: String,
    body: String,
    onNoEmailApp: () -> Unit
) {
    val mailtoUri = Uri.parse(
        "mailto:${Uri.encode(AppConfig.SUPPORT_EMAIL)}" +
            "?subject=${Uri.encode(subject)}" +
            "&body=${Uri.encode(body)}"
    )
    val intent = Intent(Intent.ACTION_SENDTO, mailtoUri).apply {
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
    }
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        onNoEmailApp()
    }
}

@Composable
private fun AjustesNavigationCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    palette: InicioPalette.Colors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeTint: Color = palette.accent,
    testTag: String? = null
) {
    AjustesPaletteCard(
        palette = palette,
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minHeight = 76.dp)
            .let { if (testTag != null) it.testTag(testTag) else it }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            AjustesIconBadge(
                icon = icon,
                containerColor = palette.s2,
                iconTint = badgeTint,
                size = 46.dp,
                iconSize = 22.dp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = palette.t1,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = palette.t2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
