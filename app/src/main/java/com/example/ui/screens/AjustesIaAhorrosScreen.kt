package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.security.AiProvider
import com.example.data.security.AppPreferences
import com.example.data.service.CloudAiService
import com.example.data.service.GeminiService
import com.example.ui.components.AlcanciaIconButton
import com.example.ui.components.IconGesture
import com.example.ui.components.expressivePress
import com.example.ui.components.iconGesture
import com.example.ui.theme.LocalIsCompactDensity
import com.example.ui.viewmodel.AlcanciaViewModel
import com.example.util.LocalAlcanciaHaptics
import kotlinx.coroutines.launch

@Composable
fun AjustesIaAhorrosScreen(
    viewModel: AlcanciaViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val haptics = LocalAlcanciaHaptics.current
    val settings by viewModel.settingsState.collectAsStateWithLifecycle()
    val activeProvider by viewModel.activeAiProvider.collectAsStateWithLifecycle()
    val openAiBaseUrl by viewModel.openAiBaseUrl.collectAsStateWithLifecycle()
    val openAiModel by viewModel.openAiModel.collectAsStateWithLifecycle()
    val openRouterModel by viewModel.openRouterModel.collectAsStateWithLifecycle()
    val isOfflineMode by viewModel.isOfflineMode.collectAsStateWithLifecycle()

    val palette = resolveInicioPalette(settings)
    val isCompact = LocalIsCompactDensity.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var apiKeyInput by remember(activeProvider) {
        mutableStateOf(viewModel.getApiKey(activeProvider))
    }
    var endpointInput by remember(activeProvider, openAiBaseUrl) {
        mutableStateOf(openAiBaseUrl)
    }
    var modelInput by remember(activeProvider, settings.cloudAiModel, openAiModel, openRouterModel) {
        mutableStateOf(
            when (activeProvider) {
                AiProvider.GEMINI -> settings.cloudAiModel
                AiProvider.OPENAI_COMPATIBLE -> openAiModel
                AiProvider.OPENROUTER -> openRouterModel
            }
        )
    }
    var showApiKey by remember(activeProvider) { mutableStateOf(false) }
    var showConsentDialog by remember { mutableStateOf(false) }

    var isTestingCloudConnection by remember { mutableStateOf(false) }
    var cloudSuccessMessage by remember(activeProvider) { mutableStateOf<String?>(null) }
    var cloudErrorMessage by remember(activeProvider) { mutableStateOf<String?>(null) }
    var endpointValidationError by remember(activeProvider) { mutableStateOf<String?>(null) }

    fun persistProviderConfig(
        enabled: Boolean = settings.isCloudAiEnabled,
        consentAccepted: Boolean = settings.cloudAiConsentAccepted
    ) {
        viewModel.saveApiKey(activeProvider, apiKeyInput)
        when (activeProvider) {
            AiProvider.GEMINI -> {
                viewModel.setCloudAiConfig(
                    enabled = enabled,
                    consentAccepted = consentAccepted,
                    model = modelInput
                )
            }
            AiProvider.OPENAI_COMPATIBLE -> {
                viewModel.setOpenAiConfig(endpointInput, modelInput)
                viewModel.setCloudAiEnabled(enabled, consentAccepted)
            }
            AiProvider.OPENROUTER -> {
                viewModel.setOpenRouterModel(modelInput)
                viewModel.setCloudAiEnabled(enabled, consentAccepted)
            }
        }
    }

    val enabledSnackbarText = stringResource(R.string.ai_enabled_snackbar, activeProvider.displayName)
    val disabledSnackbarText = stringResource(R.string.ai_disabled_snackbar)
    val testFallbackError = stringResource(R.string.ai_test_error_fallback)

    if (showConsentDialog) {
        AlertDialog(
            onDismissRequest = { showConsentDialog = false },
            containerColor = palette.s1,
            titleContentColor = palette.t1,
            textContentColor = palette.t2,
            icon = {
                Icon(
                    imageVector = Icons.Default.Cloud,
                    contentDescription = null,
                    tint = palette.ahorro,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.ai_consent_title),
                    fontWeight = FontWeight.Bold,
                    color = palette.t1
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.ai_consent_body, activeProvider.displayName),
                    fontSize = 14.sp,
                    color = palette.t2,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConsentDialog = false
                        haptics.confirm()
                        persistProviderConfig(enabled = true, consentAccepted = true)
                        scope.launch {
                            snackbarHostState.showSnackbar(enabledSnackbarText)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.brand,
                        contentColor = palette.onBrand
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("ai_consent_accept_button")
                ) {
                    Text(stringResource(R.string.action_accept))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showConsentDialog = false
                        persistProviderConfig(enabled = false, consentAccepted = false)
                    }
                ) {
                    Text(stringResource(R.string.action_cancel), color = palette.t2)
                }
            }
        )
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
                title = stringResource(R.string.settings_ai_title),
                subtitle = stringResource(R.string.settings_ai_subtitle),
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
            // Switch "Modo 100% offline"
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
                                icon = Icons.Default.CloudOff,
                                containerColor = palette.s2,
                                iconTint = if (isOfflineMode) palette.accent else palette.t2,
                                size = 44.dp,
                                iconSize = 22.dp
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.offline_mode_title),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.t1
                                )
                                Text(
                                    text = stringResource(R.string.offline_mode_subtitle),
                                    fontSize = 13.sp,
                                    color = palette.t2
                                )
                            }
                        }

                        Switch(
                            checked = isOfflineMode,
                            colors = ajustesSwitchColors(palette),
                            onCheckedChange = { enabled ->
                                haptics.tick()
                                if (enabled) {
                                    showConsentDialog = false
                                }
                                viewModel.setOfflineMode(enabled)
                            },
                            modifier = Modifier.testTag("switch_offline_mode")
                        )
                    }
                }
            }

            if (isOfflineMode) {
                item {
                    AjustesPaletteCard(
                        palette = palette,
                        containerColor = palette.s2,
                        borderColor = palette.s3
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                                .testTag("offline_mode_info_card"),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = stringResource(R.string.offline_mode_active_title),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.t1
                                )
                                Text(
                                    text = stringResource(R.string.offline_mode_active_body),
                                    fontSize = 13.sp,
                                    color = palette.t2,
                                    lineHeight = 19.sp
                                )
                            }
                        }
                    }
                }
            } else {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Cloud,
                        contentDescription = null,
                        tint = palette.ahorro,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.ai_section_header),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.ahorro,
                        letterSpacing = 1.1.sp
                    )
                }
            }

            // Switch "Usar IA en la nube"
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
                                icon = Icons.Default.AutoAwesome,
                                containerColor = palette.s2,
                                iconTint = if (settings.useDynamicColors && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    palette.accent
                                } else {
                                    InicioPalette.AiSparkle
                                },
                                size = 44.dp,
                                iconSize = 22.dp
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.ai_enable_title),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.t1
                                )
                                Text(
                                    text = if (settings.isCloudAiEnabled && settings.cloudAiConsentAccepted) {
                                        stringResource(R.string.ai_active_provider_fmt, activeProvider.displayName)
                                    } else {
                                        stringResource(R.string.ai_disabled_default)
                                    },
                                    fontSize = 13.sp,
                                    color = palette.t2
                                )
                            }
                        }

                        Switch(
                            checked = settings.isCloudAiEnabled && settings.cloudAiConsentAccepted,
                            colors = ajustesSwitchColors(palette),
                            onCheckedChange = { isChecked ->
                                if (isChecked) {
                                    showConsentDialog = true
                                } else {
                                    persistProviderConfig(enabled = false, consentAccepted = false)
                                    scope.launch {
                                        snackbarHostState.showSnackbar(disabledSnackbarText)
                                    }
                                }
                            },
                            modifier = Modifier.testTag("switch_cloud_ai")
                        )
                    }
                }
            }

            // Selector de proveedor Multi-API
            item {
                AjustesPaletteCard(palette = palette) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AjustesIconBadge(
                                icon = Icons.Default.Hub,
                                containerColor = palette.s2,
                                iconTint = palette.accent,
                                size = 42.dp,
                                iconSize = 20.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.ai_provider_title),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.t1
                                )
                                Text(
                                    text = stringResource(R.string.ai_provider_subtitle),
                                    fontSize = 13.sp,
                                    color = palette.t2
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        val providers = AiProvider.entries
                        @OptIn(ExperimentalMaterial3ExpressiveApi::class)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val cs = MaterialTheme.colorScheme
                            val toggleColors = ToggleButtonDefaults.colors(
                                containerColor = cs.surfaceContainerHigh,
                                contentColor = cs.onSurfaceVariant,
                                checkedContainerColor = cs.secondaryContainer,
                                checkedContentColor = cs.onSecondaryContainer
                            )
                            providers.forEachIndexed { index, provider ->
                                val selected = activeProvider == provider
                                val interactionSource = remember(provider) { MutableInteractionSource() }
                                val shapes = when (index) {
                                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                    providers.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                }
                                ToggleButton(
                                    checked = selected,
                                    onCheckedChange = {
                                        if (!selected) {
                                            haptics.tick()
                                            viewModel.setActiveAiProvider(provider)
                                        }
                                    },
                                    shapes = shapes,
                                    colors = toggleColors,
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                                    interactionSource = interactionSource,
                                    modifier = Modifier
                                        .weight(1f)
                                        .expressivePress(interactionSource, pressedScale = 0.90f)
                                        .testTag("ai_provider_${provider.id.lowercase()}")
                                ) {
                                    Text(
                                        text = provider.displayName,
                                        fontSize = 13.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Credenciales, endpoint (si OpenAI compatible), modelo y prueba de conexión
            item {
                AjustesPaletteCard(palette = palette) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AjustesIconBadge(
                                icon = Icons.Default.Key,
                                containerColor = palette.s2,
                                iconTint = palette.accent,
                                size = 44.dp,
                                iconSize = 22.dp
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.ai_credentials_title),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.t1
                                )
                                Text(
                                    text = stringResource(R.string.ai_credentials_subtitle),
                                    fontSize = 13.sp,
                                    color = palette.t2
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        val keyPlaceholder = when (activeProvider) {
                            AiProvider.GEMINI -> "AIzaSy..."
                            AiProvider.OPENAI_COMPATIBLE -> "sk-..."
                            AiProvider.OPENROUTER -> "sk-or-v1-..."
                        }

                        OutlinedTextField(
                            value = apiKeyInput,
                            onValueChange = {
                                apiKeyInput = it
                                viewModel.saveApiKey(activeProvider, it)
                            },
                            label = { Text(stringResource(R.string.ai_api_key_label, activeProvider.displayName)) },
                            placeholder = { Text(keyPlaceholder) },
                            singleLine = true,
                            visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = ajustesTextFieldColors(palette),
                            trailingIcon = {
                                AlcanciaIconButton(
                                    onClick = { showApiKey = !showApiKey },
                                    visualSize = 40.dp
                                ) { iconModifier ->
                                    Icon(
                                        imageVector = if (showApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = stringResource(
                                            if (showApiKey) R.string.ai_hide_key else R.string.ai_show_key
                                        ),
                                        modifier = iconModifier
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_api_key_field"),
                            shape = RoundedCornerShape(14.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        when (activeProvider) {
                            AiProvider.GEMINI -> {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            try {
                                                val browserIntent = Intent(
                                                    Intent.ACTION_VIEW,
                                                    Uri.parse("https://aistudio.google.com/app/apikey")
                                                )
                                                context.startActivity(browserIntent)
                                            } catch (_: Exception) { }
                                        }
                                        .padding(vertical = 6.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.OpenInNew,
                                        contentDescription = null,
                                        tint = palette.accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.ai_get_key_gemini),
                                        fontSize = 13.sp,
                                        color = palette.accent,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            AiProvider.OPENROUTER -> {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            try {
                                                val browserIntent = Intent(
                                                    Intent.ACTION_VIEW,
                                                    Uri.parse("https://openrouter.ai/keys")
                                                )
                                                context.startActivity(browserIntent)
                                            } catch (_: Exception) { }
                                        }
                                        .padding(vertical = 6.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.OpenInNew,
                                        contentDescription = null,
                                        tint = palette.accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.ai_get_key_openrouter),
                                        fontSize = 13.sp,
                                        color = palette.accent,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            AiProvider.OPENAI_COMPATIBLE -> {
                                Text(
                                    text = stringResource(R.string.ai_get_key_openai),
                                    fontSize = 12.sp,
                                    color = palette.t2,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = endpointInput,
                                    onValueChange = {
                                        endpointInput = it
                                        val check = CloudAiService.validateCustomEndpointUrl(it)
                                        endpointValidationError = check.exceptionOrNull()?.message
                                        if (check.isSuccess) {
                                            viewModel.setOpenAiConfig(it, modelInput)
                                        }
                                    },
                                    label = { Text(stringResource(R.string.ai_endpoint_label)) },
                                    placeholder = { Text(AppPreferences.DEFAULT_OPENAI_BASE_URL) },
                                    isError = endpointValidationError != null,
                                    supportingText = endpointValidationError?.let { err ->
                                        { Text(err, color = palette.gasto, fontSize = 12.sp) }
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                                    colors = ajustesTextFieldColors(palette),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("openai_endpoint_field"),
                                    shape = RoundedCornerShape(14.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        val modelPlaceholder = when (activeProvider) {
                            AiProvider.GEMINI -> GeminiService.DEFAULT_MODEL
                            AiProvider.OPENAI_COMPATIBLE -> AppPreferences.DEFAULT_OPENAI_MODEL
                            AiProvider.OPENROUTER -> AppPreferences.DEFAULT_OPENROUTER_MODEL
                        }

                        OutlinedTextField(
                            value = modelInput,
                            onValueChange = {
                                modelInput = it
                                persistProviderConfig()
                            },
                            label = { Text(stringResource(R.string.ai_model_label)) },
                            placeholder = { Text(modelPlaceholder) },
                            singleLine = true,
                            colors = ajustesTextFieldColors(palette),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_model_field"),
                            shape = RoundedCornerShape(14.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        val modelPresets = when (activeProvider) {
                            AiProvider.GEMINI -> listOf(
                                GeminiService.DEFAULT_MODEL to "3.5 Flash-Lite",
                                GeminiService.FLASH_MODEL to "3.5 Flash"
                            )
                            AiProvider.OPENAI_COMPATIBLE -> listOf(
                                "gpt-4o-mini" to "gpt-4o-mini",
                                "gpt-4.1-mini" to "gpt-4.1-mini"
                            )
                            AiProvider.OPENROUTER -> listOf(
                                "google/gemini-2.0-flash-001" to "Gemini 2.0 Flash",
                                "openai/gpt-4o-mini" to "GPT-4o mini"
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val chipColors = ajustesChipColors(palette)
                            for ((modelId, label) in modelPresets) {
                                FilterChip(
                                    selected = modelInput == modelId,
                                    onClick = {
                                        haptics.tick()
                                        modelInput = modelId
                                        persistProviderConfig()
                                    },
                                    label = { Text(label, fontSize = 12.sp) },
                                    colors = chipColors,
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = modelInput == modelId,
                                        borderColor = palette.s3,
                                        selectedBorderColor = palette.accent
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        val testConnInteraction = remember { MutableInteractionSource() }
                        Button(
                            onClick = {
                                if (activeProvider == AiProvider.OPENAI_COMPATIBLE) {
                                    val check = CloudAiService.validateCustomEndpointUrl(endpointInput)
                                    if (check.isFailure) {
                                        endpointValidationError = check.exceptionOrNull()?.message
                                        cloudErrorMessage = endpointValidationError
                                        cloudSuccessMessage = null
                                        return@Button
                                    }
                                    endpointValidationError = null
                                }
                                isTestingCloudConnection = true
                                cloudSuccessMessage = null
                                cloudErrorMessage = null
                                persistProviderConfig()
                                viewModel.testCloudAiConnection(
                                    provider = activeProvider,
                                    apiKey = apiKeyInput,
                                    model = modelInput,
                                    baseUrl = endpointInput
                                ) { result ->
                                    isTestingCloudConnection = false
                                    result.onSuccess { msg ->
                                        cloudSuccessMessage = msg
                                        cloudErrorMessage = null
                                    }.onFailure { err ->
                                        cloudErrorMessage = err.message ?: testFallbackError
                                        cloudSuccessMessage = null
                                    }
                                }
                            },
                            enabled = !isTestingCloudConnection,
                            interactionSource = testConnInteraction,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.brand,
                                contentColor = palette.onBrand,
                                disabledContainerColor = palette.brand,
                                disabledContentColor = palette.onBrand
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("test_ai_connection_button")
                        ) {
                            if (isTestingCloudConnection) {
                                @OptIn(ExperimentalMaterial3ExpressiveApi::class)
                                LoadingIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = palette.onBrand
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(stringResource(R.string.ai_testing_connection))
                            } else {
                                Icon(
                                    Icons.Default.Sync,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .iconGesture(testConnInteraction, IconGesture.Spin360)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.ai_test_connection), fontWeight = FontWeight.SemiBold)
                            }
                        }

                        if (cloudSuccessMessage != null) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = palette.ingreso.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, palette.ingreso.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.CloudDone,
                                        contentDescription = null,
                                        tint = palette.ingreso,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = cloudSuccessMessage!!,
                                        fontSize = 13.sp,
                                        color = palette.t1,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }

                        if (cloudErrorMessage != null) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = palette.gasto.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, palette.gasto.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.Error,
                                        contentDescription = null,
                                        tint = palette.gasto,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = cloudErrorMessage!!,
                                        fontSize = 13.sp,
                                        color = palette.t1,
                                        fontWeight = FontWeight.Medium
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
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = palette.t2,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.ai_security_footnote),
                            fontSize = 12.sp,
                            color = palette.t2,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
            }
        }
    }
}
