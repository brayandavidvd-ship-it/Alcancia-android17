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
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import com.example.ui.components.ExpressiveCornerShapes
import com.example.ui.components.ExpressiveMotion
import com.example.ui.components.ExpressiveSpringDp
import com.example.ui.components.expressivePress
import com.example.ui.components.expressiveShake
import com.example.ui.components.rememberSystemAnimationsEnabled
import com.example.ui.theme.LocalIncomeColor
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
    var errorShakeCount by remember { mutableIntStateOf(0) }
    var showErrorDiamonds by remember { mutableStateOf(false) }
    var isUnlockSuccess by remember { mutableStateOf(false) }
    var successWaveCount by remember { mutableIntStateOf(0) }
    val animationsEnabled = rememberSystemAnimationsEnabled()
    val incomeColor = LocalIncomeColor.current
    val isLockedOut = lockMode == LockScreenMode.VERIFY_PIN && lockoutRemainingSeconds > 0

    LaunchedEffect(errorShakeCount, animationsEnabled) {
        if (errorShakeCount <= 0) return@LaunchedEffect
        if (!animationsEnabled) {
            showErrorDiamonds = false
            return@LaunchedEffect
        }
        showErrorDiamonds = true
        delay(850L)
        showErrorDiamonds = false
    }

    LaunchedEffect(isUnlockSuccess, animationsEnabled) {
        if (!isUnlockSuccess) return@LaunchedEffect
        if (!animationsEnabled) {
            onUnlock()
            return@LaunchedEffect
        }
        for (i in 1..4) {
            successWaveCount = i
            delay(60L)
        }
        delay(100L)
        onUnlock()
    }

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
            .padding(horizontal = 20.dp, vertical = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 380.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(0.55f))
            if (lockMode != LockScreenMode.VERIFY_PIN) {
                Surface(
                    shape = ExpressiveCornerShapes.AsymmetricBadge,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.LockReset,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            Text(
                text = stringResource(
                    when (lockMode) {
                        LockScreenMode.VERIFY_PIN -> R.string.app_name
                        LockScreenMode.CREATE_NEW_PIN -> R.string.lock_new_pin_title
                        LockScreenMode.CONFIRM_NEW_PIN -> R.string.lock_confirm_pin_title
                    }
                ),
                fontSize = 32.sp,
                lineHeight = 38.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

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

            Spacer(modifier = Modifier.height(30.dp))

            // 4-state Expressive PIN Indicators (Plate 3):
            // Idle hollow circle / Filling tilted organic leaf / Error red diamonds + shake / Success income stagger
            if ((settings.isPinEnabled && settings.pinCode.isNotEmpty()) || lockMode != LockScreenMode.VERIFY_PIN) {
                Row(
                    modifier = Modifier.expressiveShake(triggerCount = errorShakeCount, amplitudeDp = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 0 until 4) {
                        val isFilled = i < pinEntered.length
                        val isErrorState = showErrorDiamonds && !isUnlockSuccess
                        val isSuccessDot = isUnlockSuccess && i < successWaveCount

                        val dotScale by animateFloatAsState(
                            targetValue = when {
                                isSuccessDot -> 1.30f
                                isErrorState -> 1.10f
                                isFilled -> 1.18f
                                else -> 1f
                            },
                            animationSpec = if (!animationsEnabled) snap() else ExpressiveMotion.SpatialBouncy,
                            label = "pin_dot_scale_$i"
                        )
                        val dotRotation by animateFloatAsState(
                            targetValue = when {
                                isErrorState -> 45f
                                isSuccessDot -> 0f
                                isFilled -> -22f
                                else -> 0f
                            },
                            animationSpec = if (!animationsEnabled) snap() else ExpressiveMotion.SpatialFast,
                            label = "pin_dot_rot_$i"
                        )
                        val dotWidth by animateDpAsState(
                            targetValue = when {
                                isErrorState -> 22.dp
                                isSuccessDot -> 24.dp
                                isFilled -> 28.dp
                                else -> 20.dp
                            },
                            animationSpec = if (!animationsEnabled) snap() else ExpressiveSpringDp,
                            label = "pin_dot_w_$i"
                        )
                        val dotHeight by animateDpAsState(
                            targetValue = when {
                                isErrorState -> 22.dp
                                isSuccessDot -> 24.dp
                                isFilled -> 22.dp
                                else -> 20.dp
                            },
                            animationSpec = if (!animationsEnabled) snap() else ExpressiveSpringDp,
                            label = "pin_dot_h_$i"
                        )
                        val dotFillColor by animateColorAsState(
                            targetValue = when {
                                isSuccessDot -> incomeColor
                                isErrorState -> MaterialTheme.colorScheme.error
                                isFilled -> MaterialTheme.colorScheme.primary
                                else -> androidx.compose.ui.graphics.Color.Transparent
                            },
                            animationSpec = if (!animationsEnabled) snap() else tween(durationMillis = 120),
                            label = "pin_dot_fill_$i"
                        )
                        val dotBorderColor by animateColorAsState(
                            targetValue = when {
                                isSuccessDot -> incomeColor
                                isErrorState -> MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.primary
                            },
                            animationSpec = if (!animationsEnabled) snap() else tween(durationMillis = 120),
                            label = "pin_dot_border_$i"
                        )
                        val dotShape = when {
                            isErrorState -> RoundedCornerShape(5.dp)
                            isFilled && !isSuccessDot -> ExpressiveCornerShapes.AsymmetricPill
                            else -> CircleShape
                        }

                        Box(
                            modifier = Modifier
                                .size(width = dotWidth, height = dotHeight)
                                .graphicsLayer {
                                    scaleX = dotScale
                                    scaleY = dotScale
                                    rotationZ = dotRotation
                                }
                                .clip(dotShape)
                                .background(dotFillColor)
                                .border(
                                    width = if (isFilled || isErrorState || isSuccessDot) 0.dp else 2.2.dp,
                                    color = dotBorderColor,
                                    shape = dotShape
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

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
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("pin_use_fingerprint_reminder_btn")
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
                            shape = CircleShape,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("reset_pin_after_failures_btn")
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

                Spacer(modifier = Modifier.weight(0.55f))

                // Keypad (3x4) — Plate 3 bold full-width organic asymmetric petal keys (row 4 = empty | 0 | DEL)
                val keypadButtons = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("", "0", "DEL")
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    for (row in keypadButtons) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (key in row) {
                                when (key) {
                                    "" -> {
                                        Spacer(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(72.dp)
                                        )
                                    }
                                    "DEL" -> {
                                        KeypadIconButton(
                                            onClick = {
                                                if (!isLockedOut && !isUnlockSuccess && pinEntered.isNotEmpty()) {
                                                    pinEntered = pinEntered.dropLast(1)
                                                    errorMessage = null
                                                    showErrorDiamonds = false
                                                    viewModel.vibrateDevice("LOW")
                                                }
                                            },
                                            animationsEnabled = animationsEnabled,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                                contentDescription = stringResource(R.string.action_delete),
                                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    }
                                    else -> {
                                        KeypadDigitButton(
                                            digit = key,
                                            animationsEnabled = animationsEnabled,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                if (!isLockedOut && !isUnlockSuccess && pinEntered.length < 4) {
                                                    showErrorDiamonds = false
                                                    val newPin = pinEntered + key
                                                    pinEntered = newPin
                                                    viewModel.vibrateDevice("LOW")

                                                    if (newPin.length == 4) {
                                                        when (lockMode) {
                                                            LockScreenMode.VERIFY_PIN -> {
                                                                if (PinHasher.verify(newPin, settings.pinCode)) {
                                                                    viewModel.vibrateDevice("MEDIUM")
                                                                    resetLockState()
                                                                    isUnlockSuccess = true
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
                                                                    errorShakeCount += 1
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
                                                                    isUnlockSuccess = true
                                                                } else {
                                                                    viewModel.vibrateDevice("HIGH")
                                                                    errorMessage = context.getString(R.string.lock_err_mismatch)
                                                                    errorShakeCount += 1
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
                    }
                }

                // Bottom full-width biometrics pill (Plate 3)
                if (settings.isFingerprintEnabled && lockMode == LockScreenMode.VERIFY_PIN) {
                    Spacer(modifier = Modifier.height(18.dp))
                    val bioInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = { authenticateWithBiometrics() },
                        interactionSource = bioInteraction,
                        shape = RoundedCornerShape(32.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        tonalElevation = 2.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .expressivePress(bioInteraction, pressedScale = 0.96f)
                            .testTag("lock_biometric_pill_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fingerprint,
                                contentDescription = stringResource(R.string.lock_fp_desc),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.lock_fp_hint),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            } else if (settings.isFingerprintEnabled) {
                val fpInteraction = remember { MutableInteractionSource() }
                Spacer(modifier = Modifier.height(20.dp))
                Surface(
                    shape = ExpressiveCornerShapes.AsymmetricLargeEmblem,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier
                        .size(84.dp)
                        .expressivePress(fpInteraction, pressedScale = 0.90f)
                        .clip(ExpressiveCornerShapes.AsymmetricLargeEmblem)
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
                Spacer(modifier = Modifier.weight(0.55f))
            }
        }
    }
}

@Composable
private fun KeypadDigitButton(
    digit: String,
    animationsEnabled: Boolean = rememberSystemAnimationsEnabled(),
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val cornerRadiusMajor by animateDpAsState(
        targetValue = if (isPressed) 16.dp else 36.dp,
        animationSpec = if (!animationsEnabled) snap() else ExpressiveSpringDp,
        label = "pin_digit_major"
    )
    val cornerRadiusMinor by animateDpAsState(
        targetValue = if (isPressed) 16.dp else 16.dp,
        animationSpec = if (!animationsEnabled) snap() else ExpressiveSpringDp,
        label = "pin_digit_minor"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isPressed) cs.primaryContainer else cs.surfaceContainerHigh,
        animationSpec = if (!animationsEnabled) snap() else tween(durationMillis = 85),
        label = "pin_digit_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isPressed) cs.primary.copy(alpha = 0.55f) else cs.outlineVariant.copy(alpha = 0.22f),
        animationSpec = if (!animationsEnabled) snap() else tween(durationMillis = 85),
        label = "pin_digit_border"
    )
    val keyShape = RoundedCornerShape(
        topStart = cornerRadiusMajor,
        topEnd = cornerRadiusMinor,
        bottomStart = cornerRadiusMinor,
        bottomEnd = cornerRadiusMajor
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = keyShape,
        color = bgColor,
        tonalElevation = if (isPressed) 0.dp else 3.dp,
        shadowElevation = if (isPressed) 0.dp else 1.dp,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .height(72.dp)
            .expressivePress(interactionSource, pressedScale = 0.88f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = digit,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 28.sp,
                color = if (isPressed) cs.onPrimaryContainer else cs.onSurface
            )
        }
    }
}

@Composable
private fun KeypadIconButton(
    onClick: () -> Unit,
    animationsEnabled: Boolean = rememberSystemAnimationsEnabled(),
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val cornerRadiusMajor by animateDpAsState(
        targetValue = if (isPressed) 16.dp else 36.dp,
        animationSpec = if (!animationsEnabled) snap() else ExpressiveSpringDp,
        label = "pin_icon_major"
    )
    val cornerRadiusMinor by animateDpAsState(
        targetValue = if (isPressed) 16.dp else 16.dp,
        animationSpec = if (!animationsEnabled) snap() else ExpressiveSpringDp,
        label = "pin_icon_minor"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isPressed) cs.primaryContainer else cs.secondaryContainer,
        animationSpec = if (!animationsEnabled) snap() else tween(durationMillis = 85),
        label = "pin_icon_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isPressed) cs.primary.copy(alpha = 0.50f) else cs.outlineVariant.copy(alpha = 0.22f),
        animationSpec = if (!animationsEnabled) snap() else tween(durationMillis = 85),
        label = "pin_icon_border"
    )
    val keyShape = RoundedCornerShape(
        topStart = cornerRadiusMajor,
        topEnd = cornerRadiusMinor,
        bottomStart = cornerRadiusMinor,
        bottomEnd = cornerRadiusMajor
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = keyShape,
        color = bgColor,
        tonalElevation = if (isPressed) 0.dp else 3.dp,
        shadowElevation = if (isPressed) 0.dp else 1.dp,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .height(72.dp)
            .expressivePress(interactionSource, pressedScale = 0.88f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}
