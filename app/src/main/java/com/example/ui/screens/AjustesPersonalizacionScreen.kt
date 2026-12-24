package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.expressivePress
import com.example.ui.theme.LocalIsCompactDensity
import com.example.ui.theme.LocalNumberFontFamily
import com.example.ui.viewmodel.AlcanciaViewModel
import com.example.util.LocalAlcanciaHaptics

@Composable
fun AjustesPersonalizacionScreen(
    viewModel: AlcanciaViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val settings by viewModel.settingsState.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val haptics = LocalAlcanciaHaptics.current
    val palette = resolveInicioPalette(settings)
    val numberFont = LocalNumberFontFamily.current
    val isCompact = LocalIsCompactDensity.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        AjustesSubScreenTopBar(
            title = stringResource(R.string.settings_personalization_title),
            subtitle = stringResource(R.string.settings_personalization_subtitle),
            palette = palette,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = if (isCompact) 14.dp else 20.dp,
                end = if (isCompact) 14.dp else 20.dp,
                top = 8.dp,
                bottom = 124.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. VISTA PREVIA EN VIVO
            item {
                Text(
                    text = stringResource(R.string.personalization_preview_header),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.accent,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))

                AjustesPaletteCard(palette = palette) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.personalization_demo_name),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.t1
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.s3
                            ) {
                                Text(
                                    text = settings.currencyCode,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.accent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "${settings.currencySymbol}14,500.00",
                            style = TextStyle(
                                fontFamily = numberFont,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.t1
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PreviewMetricPill(
                                icon = Icons.Default.ArrowUpward,
                                label = "+${settings.currencySymbol}22,000",
                                color = palette.ingreso,
                                surfaceColor = palette.s2,
                                numberFont = numberFont,
                                modifier = Modifier.weight(1f)
                            )
                            PreviewMetricPill(
                                icon = Icons.Default.ArrowDownward,
                                label = "-${settings.currencySymbol}7,500",
                                color = palette.gasto,
                                surfaceColor = palette.s2,
                                numberFont = numberFont,
                                modifier = Modifier.weight(1f)
                            )
                            PreviewMetricPill(
                                icon = Icons.Default.Savings,
                                label = "${settings.currencySymbol}5,000",
                                color = palette.ahorro,
                                surfaceColor = palette.s2,
                                numberFont = numberFont,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 2. IDIOMA (Español / English — cambio inmediato)
            item {
                AjustesPaletteCard(palette = palette) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AjustesIconBadge(
                                icon = Icons.Default.Language,
                                containerColor = palette.s2,
                                iconTint = palette.accent,
                                size = 40.dp,
                                iconSize = 20.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.personalization_language_title),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.t1
                                )
                                Text(
                                    text = stringResource(R.string.personalization_language_subtitle),
                                    fontSize = 13.sp,
                                    color = palette.t2
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        @OptIn(ExperimentalMaterial3ExpressiveApi::class)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
                        ) {
                            val cs = MaterialTheme.colorScheme
                            val toggleColors = ToggleButtonDefaults.colors(
                                containerColor = cs.surfaceContainerHigh,
                                contentColor = cs.onSurfaceVariant,
                                checkedContainerColor = cs.secondaryContainer,
                                checkedContentColor = cs.onSecondaryContainer
                            )
                            val languages = listOf(
                                "es" to stringResource(R.string.personalization_language_es),
                                "en" to stringResource(R.string.personalization_language_en)
                            )
                            languages.forEachIndexed { index, (code, label) ->
                                val isSelected = appLanguage == code
                                val interactionSource = remember(code) { MutableInteractionSource() }
                                val shapes = if (index == 0) {
                                    ButtonGroupDefaults.connectedLeadingButtonShapes()
                                } else {
                                    ButtonGroupDefaults.connectedTrailingButtonShapes()
                                }
                                ToggleButton(
                                    checked = isSelected,
                                    onCheckedChange = {
                                        if (!isSelected) {
                                            haptics.tick()
                                            viewModel.setAppLanguage(code)
                                        }
                                    },
                                    shapes = shapes,
                                    colors = toggleColors,
                                    contentPadding = PaddingValues(vertical = 12.dp, horizontal = 12.dp),
                                    interactionSource = interactionSource,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .expressivePress(interactionSource, pressedScale = 0.90f)
                                        .testTag("language_option_$code")
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 14.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. MODO DE TEMA (Sistema / Claro / Oscuro)
            item {
                AjustesPaletteCard(palette = palette) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.personalization_theme_title),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.t1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.personalization_theme_subtitle),
                            fontSize = 13.sp,
                            color = palette.t2
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        @OptIn(ExperimentalMaterial3ExpressiveApi::class)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
                        ) {
                            val cs = MaterialTheme.colorScheme
                            val toggleColors = ToggleButtonDefaults.colors(
                                containerColor = cs.surfaceContainerHigh,
                                contentColor = cs.onSurfaceVariant,
                                checkedContainerColor = cs.secondaryContainer,
                                checkedContentColor = cs.onSecondaryContainer
                            )
                            val modes = listOf(
                                Triple("SYSTEM", stringResource(R.string.personalization_theme_system), Icons.Default.SettingsBrightness),
                                Triple("LIGHT", stringResource(R.string.personalization_theme_light), Icons.Default.LightMode),
                                Triple("DARK", stringResource(R.string.personalization_theme_dark), Icons.Default.DarkMode)
                            )
                            modes.forEachIndexed { index, (modeKey, modeTitle, modeIcon) ->
                                val isSelected = settings.themeMode == modeKey
                                val interactionSource = remember(modeKey) { MutableInteractionSource() }
                                val shapes = when (index) {
                                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                    modes.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                }
                                ToggleButton(
                                    checked = isSelected,
                                    onCheckedChange = {
                                        if (!isSelected) {
                                            haptics.tick()
                                            viewModel.setThemeMode(modeKey)
                                        }
                                    },
                                    shapes = shapes,
                                    colors = toggleColors,
                                    contentPadding = PaddingValues(vertical = 10.dp, horizontal = 6.dp),
                                    interactionSource = interactionSource,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 56.dp)
                                        .expressivePress(interactionSource, pressedScale = 0.90f)
                                        .testTag("theme_mode_$modeKey")
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = modeIcon,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = modeTitle,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. MODO DALTÓNICO ACCESIBLE
            item {
                AjustesPaletteCard(palette = palette) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AjustesIconBadge(
                                    icon = Icons.Default.Visibility,
                                    containerColor = palette.s2,
                                    iconTint = palette.ahorro,
                                    size = 42.dp,
                                    iconSize = 20.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.personalization_colorblind_title),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.t1
                                    )
                                    Text(
                                        text = stringResource(R.string.personalization_colorblind_subtitle),
                                        fontSize = 13.sp,
                                        color = palette.t2
                                    )
                                }
                            }
                            Switch(
                                checked = settings.isColorblindPreset,
                                onCheckedChange = { viewModel.setColorblindPreset(it) },
                                colors = ajustesSwitchColors(palette),
                                modifier = Modifier.testTag("switch_colorblind")
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = palette.s2,
                            border = BorderStroke(1.dp, palette.s3),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                FinancialColorDot(stringResource(R.string.label_income), palette.ingreso, palette.t2)
                                FinancialColorDot(stringResource(R.string.label_expense), palette.gasto, palette.t2)
                                FinancialColorDot(stringResource(R.string.label_saving), palette.ahorro, palette.t2)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewMetricPill(
    icon: ImageVector,
    label: String,
    color: Color,
    surfaceColor: Color,
    numberFont: androidx.compose.ui.text.font.FontFamily,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = surfaceColor,
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = numberFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FinancialColorDot(
    label: String,
    color: Color,
    labelColor: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = labelColor
        )
    }
}
