package com.example.ui.screens

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppSettingsEntity
import com.example.ui.components.AlcanciaIconButton
import com.example.ui.components.expressivePress
import com.example.ui.viewmodel.AlcanciaViewModel
import com.example.util.PinHasher
import kotlinx.coroutines.delay

private enum class LockScreenMode {
    VERIFY_PIN,
    CREATE_NEW_PIN,
    CONFIRM_NEW_PIN
}

@Composable
fun AppLockScreen(
    settings: AppSettingsEntity,
    viewModel: AlcanciaViewModel,
    onUnlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lockPrefs = remember(context) {
        context.getSharedPreferences("alcancia_lock_state", Context.MODE_PRIVATE)
    }
    val maxAttemptsBeforeLockout = 5
    val lockoutDurationMs = 30_000L

    var lockMode by remember { mutableStateOf(LockScreenMode.VERIFY_PIN) }
    var pinEntered by remember { mutableStateOf("") }
    var newPinDraft by remember { mutableStateOf("") }
    var failedPinAttempts by remember(lockPrefs) {
        mutableIntStateOf(lockPrefs.getInt("failed_attempts", 0))
    }
    var lockoutUntilMs by remember(lockPrefs) {
        val savedUntil = lockPrefs.getLong("lockout_until_ms", 0L)
        val now = System.currentTimeMillis()
        val adjusted = when {
            savedUntil <= now -> {
                if (savedUntil != 0L) {
                    lockPrefs.edit().putLong("lockout_until_ms", 0L).apply()
                }
                0L
            }
            savedUntil - now > lockoutDurationMs -> {
                val capped = now + lockoutDurationMs
                lockPrefs.edit().putLong("lockout_until_ms", capped).apply()
                capped
            }
            else -> savedUntil
        }
        mutableLongStateOf(adjusted)
    }
    var lockoutRemainingSeconds by remember(lockPrefs) {
        val rem = (lockoutUntilMs - System.currentTimeMillis()).coerceIn(0L, lockoutDurationMs)
        mutableIntStateOf(if (rem > 0L) ((rem + 999L) / 1000L).toInt() else 0)
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val isLockedOut = lockMode == LockScreenMode.VERIFY_PIN && lockoutRemainingSeconds > 0

    fun resetLockState() {
        failedPinAttempts = 0
        lockoutUntilMs = 0L
        lockoutRemainingSeconds = 0
        lockPrefs.edit()
            .putInt("failed_attempts", 0)
            .putLong("lockout_until_ms", 0L)
            .apply()
    }

    LaunchedEffect(lockoutUntilMs) {
        if (lockoutUntilMs <= 0L) {
            lockoutRemainingSeconds = 0
            return@LaunchedEffect
        }
        while (true) {
            val nowMs = System.currentTimeMillis()
            var diff = lockoutUntilMs - nowMs
            if (diff > lockoutDurationMs) {
                lockoutUntilMs = nowMs + lockoutDurationMs
                lockPrefs.edit().putLong("lockout_until_ms", lockoutUntilMs).apply()
                diff = lockoutDurationMs
            }
            if (diff <= 0L) {
                lockoutRemainingSeconds = 0
                lockoutUntilMs = 0L
                lockPrefs.edit().putLong("lockout_until_ms", 0L).apply()
                break
            }
            lockoutRemainingSeconds = ((diff + 999L) / 1000L).toInt().coerceIn(1, 30)
            delay(250L)
        }
    }

    // Legacy device credential fallback for API 24-29 PIN reset
    val confirmCredentialLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.vibrateDevice("MEDIUM")
            lockMode = LockScreenMode.CREATE_NEW_PIN
            pinEntered = ""
            newPinDraft = ""
            errorMessage = null
        }
    }

    fun authenticateWithBiometrics() {
        if (!settings.isFingerprintEnabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                val cancellationSignal = CancellationSignal()
                val prompt = BiometricPrompt.Builder(context)
                    .setTitle(context.getString(R.string.app_name))
                    .setSubtitle(context.getString(R.string.lock_bio_subtitle))
                    .setDescription(context.getString(R.string.lock_bio_desc))
                    .setNegativeButton(context.getString(R.string.lock_use_pin), context.mainExecutor) { _, _ -> }
                    .build()

                prompt.authenticate(
                    cancellationSignal,
                    context.mainExecutor,
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                            super.onAuthenticationSucceeded(result)
                            viewModel.vibrateDevice("MEDIUM")
                            resetLockState()
                            onUnlock()
                        }

                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                            super.onAuthenticationError(errorCode, errString)
                        }
                    }
                )
            } catch (_: Exception) {
            }
        }
    }

    /** Launches system BiometricPrompt (or Keyguard credential fallback) strictly for PIN reset. */
    fun launchResetVerification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                val cancellationSignal = CancellationSignal()
                val prompt = BiometricPrompt.Builder(context)
                    .setTitle(context.getString(R.string.lock_reset_title))
                    .setSubtitle(context.getString(R.string.lock_reset_subtitle))
                    .setDescription(context.getString(R.string.lock_reset_desc))
                    .setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_STRONG or
                            BiometricManager.Authenticators.DEVICE_CREDENTIAL
                    )
                    .build()

                prompt.authenticate(
                    cancellationSignal,
                    context.mainExecutor,
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                            super.onAuthenticationSucceeded(result)
                            viewModel.vibrateDevice("MEDIUM")
                            lockMode = LockScreenMode.CREATE_NEW_PIN
                            pinEntered = ""
                            newPinDraft = ""
                            errorMessage = null
                        }

                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                            super.onAuthenticationError(errorCode, errString)
                            errorMessage = context.getString(R.string.lock_reset_verify_failed)
                        }
                    }
                )
            } catch (_: Exception) {
                errorMessage = context.getString(R.string.lock_reset_start_failed)
            }
        } else {
            val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            @Suppress("DEPRECATION")
            val intent = km?.createConfirmDeviceCredentialIntent(
                context.getString(R.string.lock_reset_btn),
                context.getString(R.string.lock_reset_legacy_desc)
            )
            if (intent != null) {
                confirmCredentialLauncher.launch(intent)
            } else {
                errorMessage = context.getString(R.string.lock_reset_no_device_lock)
            }
        }
    }

    // Auto-prompt biometrics once on screen display if enabled
    LaunchedEffect(Unit) {
        if (settings.isFingerprintEnabled) {
            authenticateWithBiometrics()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(76.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (lockMode == LockScreenMode.VERIFY_PIN) {
                            Icons.Default.Savings
                        } else {
                            Icons.Default.LockReset
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = stringResource(
                    when (lockMode) {
                        LockScreenMode.VERIFY_PIN -> R.string.app_name
                        LockScreenMode.CREATE_NEW_PIN -> R.string.lock_new_pin_title
                        LockScreenMode.CONFIRM_NEW_PIN -> R.string.lock_confirm_pin_title
                    }
                ),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(6.dp))

            val promptText = stringResource(
                when {
                    lockMode == LockScreenMode.CREATE_NEW_PIN -> R.string.lock_prompt_new_pin
                    lockMode == LockScreenMode.CONFIRM_NEW_PIN -> R.string.lock_prompt_confirm_pin
                    settings.isPinEnabled && settings.pinCode.isNotEmpty() -> R.string.lock_prompt_enter_pin
                    else -> R.string.lock_prompt_touch_fp
                }
            )

            Text(
                text = promptText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            // PIN Dots with short one-shot AnimatedContent on digit entry
            if ((settings.isPinEnabled && settings.pinCode.isNotEmpty()) || lockMode != LockScreenMode.VERIFY_PIN) {
                AnimatedContent(
                    targetState = pinEntered.length,
                    transitionSpec = {
                        (fadeIn(tween(100)) + slideInVertically(tween(110)) { it / 3 } + scaleIn(tween(110), initialScale = 0.9f)) togetherWith
                            fadeOut(tween(70))
                    },
                    label = "pin_dots_anim"
                ) { filledCount ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 0 until 4) {
                            val isFilled = i < filledCount
                            Box(
                                modifier = Modifier
                                    .size(if (isFilled) 18.dp else 16.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isFilled) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                val displayErrorMessage = if (isLockedOut) {
                    stringResource(R.string.lock_err_too_many_attempts, lockoutRemainingSeconds)
                } else {
                    errorMessage
                }

                if (displayErrorMessage != null) {
                    Text(
                        text = displayErrorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Spacer(modifier = Modifier.height(18.dp))
                }

                // 3-strike policy:
                // - If app biometrics IS enabled: remind user to use fingerprint (NO reset button/modal).
                // - If app biometrics is NOT enabled: offer "Restablecer PIN" via system BiometricPrompt/credential.
                if (lockMode == LockScreenMode.VERIFY_PIN && failedPinAttempts >= 3) {
                    Spacer(modifier = Modifier.height(8.dp))
                    if (settings.isFingerprintEnabled) {
                        TextButton(
                            onClick = { authenticateWithBiometrics() },
                            modifier = Modifier.testTag("pin_use_fingerprint_reminder_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fingerprint,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(stringResource(R.string.lock_fp_hint))
                        }
                    } else {
                        Button(
                            onClick = { launchResetVerification() },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("reset_pin_after_failures_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.LockReset,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(stringResource(R.string.lock_reset_btn))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Keypad (3x4) with unified 0.94f spring key depression
                val keypadButtons = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("FP", "0", "DEL")
                )

                for (row in keypadButtons) {
                    Row(
                        modifier = Modifier.fillMaxWidth(0.85f),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (key in row) {
                            when (key) {
                                "FP" -> {
                                    if (settings.isFingerprintEnabled && lockMode == LockScreenMode.VERIFY_PIN) {
                                        KeypadIconButton(
                                            onClick = { authenticateWithBiometrics() }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Fingerprint,
                                                contentDescription = stringResource(R.string.lock_fp_desc),
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.size(68.dp))
                                    }
                                }
                                "DEL" -> {
                                    KeypadIconButton(
                                        onClick = {
                                            if (!isLockedOut && pinEntered.isNotEmpty()) {
                                                pinEntered = pinEntered.dropLast(1)
                                                errorMessage = null
                                                viewModel.vibrateDevice("LOW")
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                                            contentDescription = stringResource(R.string.action_delete),
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                else -> {
                                    KeypadDigitButton(
                                        digit = key,
                                        onClick = {
                                            if (!isLockedOut && pinEntered.length < 4) {
                                                val newPin = pinEntered + key
                                                pinEntered = newPin
                                                viewModel.vibrateDevice("LOW")

                                                if (newPin.length == 4) {
                                                    when (lockMode) {
                                                        LockScreenMode.VERIFY_PIN -> {
                                                            if (PinHasher.verify(newPin, settings.pinCode)) {
                                                                viewModel.vibrateDevice("MEDIUM")
                                                                resetLockState()
                                                                onUnlock()
                                                            } else {
                                                                viewModel.vibrateDevice("HIGH")
                                                                failedPinAttempts += 1
                                                                if (failedPinAttempts % maxAttemptsBeforeLockout == 0) {
                                                                    val until = System.currentTimeMillis() + lockoutDurationMs
                                                                    lockoutUntilMs = until
                                                                    lockoutRemainingSeconds = 30
                                                                    lockPrefs.edit()
                                                                        .putInt("failed_attempts", failedPinAttempts)
                                                                        .putLong("lockout_until_ms", until)
                                                                        .apply()
                                                                } else {
                                                                    lockPrefs.edit()
                                                                        .putInt("failed_attempts", failedPinAttempts)
                                                                        .apply()
                                                                }
                                                                errorMessage = context.getString(
                                                                    if (failedPinAttempts >= 3 && settings.isFingerprintEnabled) {
                                                                        R.string.lock_err_wrong_pin_fp
                                                                    } else {
                                                                        R.string.lock_err_wrong_pin
                                                                    }
                                                                )
                                                                pinEntered = ""
                                                            }
                                                        }
                                                        LockScreenMode.CREATE_NEW_PIN -> {
                                                            newPinDraft = newPin
                                                            pinEntered = ""
                                                            errorMessage = null
                                                            lockMode = LockScreenMode.CONFIRM_NEW_PIN
                                                        }
                                                        LockScreenMode.CONFIRM_NEW_PIN -> {
                                                            if (newPin == newPinDraft) {
                                                                viewModel.vibrateDevice("MEDIUM")
                                                                viewModel.setPinSecurity(true, newPin)
                                                                resetLockState()
                                                                onUnlock()
                                                            } else {
                                                                viewModel.vibrateDevice("HIGH")
                                                                errorMessage = context.getString(R.string.lock_err_mismatch)
                                                                newPinDraft = ""
                                                                pinEntered = ""
                                                                lockMode = LockScreenMode.CREATE_NEW_PIN
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            } else if (settings.isFingerprintEnabled) {
                val fpInteraction = remember { MutableInteractionSource() }
                Spacer(modifier = Modifier.height(20.dp))
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier
                        .size(80.dp)
                        .expressivePress(fpInteraction, pressedScale = 0.85f)
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = fpInteraction,
                            indication = null,
                            onClick = { authenticateWithBiometrics() }
                        )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = stringResource(R.string.lock_retry_fp_desc),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(46.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.lock_retry_fp_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun KeypadDigitButton(
    digit: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val bgColor by animateColorAsState(
        targetValue = if (isPressed) {
            MaterialTheme.colorScheme.surfaceContainerHighest
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = tween(durationMillis = 80),
        label = "pin_digit_bg"
    )

    Surface(
        shape = CircleShape,
        color = bgColor,
        modifier = Modifier
            .size(68.dp)
            .expressivePress(interactionSource, pressedScale = 0.85f)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = digit,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun KeypadIconButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val bgColor by animateColorAsState(
        targetValue = if (isPressed) {
            MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.85f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f)
        },
        animationSpec = tween(durationMillis = 80),
        label = "pin_icon_bg"
    )

    AlcanciaIconButton(
        onClick = onClick,
        visualSize = 68.dp,
        pressedScale = 0.85f,
        containerColor = bgColor,
        interactionSource = interactionSource
    ) {
        content()
    }
}
