package com.example.ui.screens

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.hardware.biometrics.BiometricManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.theme.LocalIsCompactDensity
import com.example.ui.viewmodel.AlcanciaViewModel
import kotlinx.coroutines.launch

/** Checks whether the device has any enrolled biometric or system lock credential (PIN/pattern/password). */
fun hasDeviceSecurityOrBiometric(context: Context): Boolean {
    val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
    val hasCredential = keyguard?.isDeviceSecure == true
    if (hasCredential) return true

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val biometricManager = context.getSystemService(BiometricManager::class.java)
        if (biometricManager != null) {
            val res = biometricManager.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            if (res == BiometricManager.BIOMETRIC_SUCCESS) return true
        }
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val biometricManager = context.getSystemService(BiometricManager::class.java)
        if (biometricManager != null && biometricManager.canAuthenticate() == BiometricManager.BIOMETRIC_SUCCESS) {
            return true
        }
    }
    return false
}

@Composable
fun AjustesSeguridadScreen(
    viewModel: AlcanciaViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val settings by viewModel.settingsState.collectAsStateWithLifecycle()
    val palette = resolveInicioPalette(settings)
    val isCompact = LocalIsCompactDensity.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var deviceHasSecurity by remember { mutableStateOf(hasDeviceSecurityOrBiometric(context)) }
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                deviceHasSecurity = hasDeviceSecurityOrBiometric(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var showPinDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinConfirmInput by remember { mutableStateOf("") }
    var pinErrorMessage by remember { mutableStateOf<String?>(null) }

    fun openDeviceSecuritySettings() {
        try {
            val intent = Intent(Settings.ACTION_SECURITY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            scope.launch {
                snackbarHostState.showSnackbar(context.getString(R.string.security_open_manual_hint))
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
                title = stringResource(R.string.settings_security_title),
                subtitle = stringResource(R.string.settings_security_subtitle),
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
            // Warning banner if device has NO biometric AND NO lock screen credential
            if (!deviceHasSecurity) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = palette.gasto.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, palette.gasto.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("no_device_security_warning")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = palette.gasto,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.security_no_device_lock_title),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.t1
                                )
                            }
                            Text(
                                text = stringResource(R.string.security_no_device_lock_body),
                                fontSize = 13.sp,
                                color = palette.t2,
                                lineHeight = 18.sp
                            )
                            Button(
                                onClick = { openDeviceSecuritySettings() },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.brand,
                                    contentColor = palette.onBrand
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("open_system_security_settings_btn")
                            ) {
                                Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.security_open_system_settings), fontWeight = FontWeight.SemiBold)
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
                            icon = Icons.Default.Security,
                            containerColor = palette.s2,
                            iconTint = palette.accent,
                            size = 46.dp,
                            iconSize = 24.dp
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.security_app_lock_header),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.t1
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.security_app_lock_desc),
                                fontSize = 13.sp,
                                color = palette.t2,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            // Bloqueo por huella digital
            item {
                AjustesPaletteCard(palette = palette) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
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
                                    icon = Icons.Default.Fingerprint,
                                    containerColor = palette.s2,
                                    iconTint = palette.ahorro,
                                    size = 42.dp,
                                    iconSize = 22.dp
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.security_biometric_title),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.t1
                                    )
                                    Text(
                                        text = stringResource(R.string.security_biometric_sub),
                                        fontSize = 13.sp,
                                        color = palette.t2
                                    )
                                }
                            }

                            Switch(
                                checked = settings.isFingerprintEnabled,
                                enabled = deviceHasSecurity || settings.isFingerprintEnabled,
                                colors = ajustesSwitchColors(palette),
                                modifier = Modifier.testTag("switch_fingerprint"),
                                onCheckedChange = { isChecked ->
                                    if (isChecked && !hasDeviceSecurityOrBiometric(context)) {
                                        deviceHasSecurity = false
                                        return@Switch
                                    }
                                    viewModel.setFingerprintEnabled(isChecked)
                                    scope.launch {
                                        if (isChecked) {
                                            snackbarHostState.showSnackbar(context.getString(R.string.security_bio_enabled))
                                        } else {
                                            snackbarHostState.showSnackbar(context.getString(R.string.security_bio_disabled))
                                        }
                                    }
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.security_bio_desc),
                            fontSize = 13.sp,
                            color = palette.t2,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // Bloqueo por PIN
            item {
                AjustesPaletteCard(palette = palette) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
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
                                    icon = Icons.Default.Pin,
                                    containerColor = palette.s2,
                                    iconTint = palette.accent,
                                    size = 42.dp,
                                    iconSize = 22.dp
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.security_pin_title),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.t1
                                    )
                                    val subtitleText = stringResource(
                                        if (settings.isPinEnabled && settings.pinCode.isNotEmpty()) {
                                            R.string.security_pin_configured
                                        } else {
                                            R.string.security_pin_numeric_sub
                                        }
                                    )
                                    Text(
                                        text = subtitleText,
                                        fontSize = 13.sp,
                                        color = palette.t2
                                    )
                                }
                            }

                            Switch(
                                checked = settings.isPinEnabled,
                                enabled = deviceHasSecurity || settings.isPinEnabled,
                                colors = ajustesSwitchColors(palette),
                                modifier = Modifier.testTag("switch_pin"),
                                onCheckedChange = { isChecked ->
                                    if (isChecked) {
                                        if (!hasDeviceSecurityOrBiometric(context)) {
                                            deviceHasSecurity = false
                                            return@Switch
                                        }
                                        if (settings.pinCode.isNotEmpty()) {
                                            viewModel.setPinSecurity(true, settings.pinCode)
                                            scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.security_pin_enabled)) }
                                        } else {
                                            pinInput = ""
                                            pinConfirmInput = ""
                                            pinErrorMessage = null
                                            showPinDialog = true
                                        }
                                    } else {
                                        viewModel.setPinSecurity(false, settings.pinCode)
                                        scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.security_pin_disabled)) }
                                    }
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.security_pin_desc),
                            fontSize = 13.sp,
                            color = palette.t2,
                            lineHeight = 18.sp
                        )

                        if (settings.isPinEnabled && settings.pinCode.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            OutlinedButton(
                                onClick = {
                                    pinInput = ""
                                    pinConfirmInput = ""
                                    pinErrorMessage = null
                                    showPinDialog = true
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = palette.s2,
                                    contentColor = palette.t1
                                ),
                                border = BorderStroke(1.dp, palette.s3),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.security_change_pin_btn), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            containerColor = palette.s1,
            titleContentColor = palette.t1,
            textContentColor = palette.t2,
            title = {
                Text(
                    text = stringResource(
                        if (settings.pinCode.isEmpty()) R.string.security_pin_setup_title else R.string.security_pin_change_title
                    ),
                    fontWeight = FontWeight.Bold,
                    color = palette.t1
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(R.string.security_pin_hint),
                        fontSize = 13.sp,
                        color = palette.t2
                    )

                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 4 && it.all { char -> char.isDigit() }) pinInput = it },
                        label = { Text(stringResource(R.string.security_pin_new_label)) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = ajustesTextFieldColors(palette),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    OutlinedTextField(
                        value = pinConfirmInput,
                        onValueChange = { if (it.length <= 4 && it.all { char -> char.isDigit() }) pinConfirmInput = it },
                        label = { Text(stringResource(R.string.security_pin_confirm_label)) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = ajustesTextFieldColors(palette),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    if (pinErrorMessage != null) {
                        Text(
                            text = pinErrorMessage!!,
                            color = palette.gasto,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pinInput.length != 4) {
                            pinErrorMessage = context.getString(R.string.security_pin_err_len)
                        } else if (pinInput != pinConfirmInput) {
                            pinErrorMessage = context.getString(R.string.security_pin_err_mismatch)
                        } else {
                            viewModel.setPinSecurity(true, pinInput)
                            showPinDialog = false
                            scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.security_pin_saved)) }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.brand,
                        contentColor = palette.onBrand
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(stringResource(R.string.security_pin_save_btn))
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) {
                    Text(stringResource(R.string.action_cancel), color = palette.t2)
                }
            }
        )
    }
}
