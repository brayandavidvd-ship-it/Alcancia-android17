package com.example.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

class AlcanciaHaptics(
    private val context: Context?,
    private val level: String
) {
    private fun vibrator(): Vibrator? {
        val ctx = context ?: return null
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun isEnabled(): Boolean = level != "OFF"

    private fun scaleAmplitude(base: Int): Int {
        val factor = when (level) {
            "LOW" -> 0.45f
            "HIGH" -> 1.0f
            else -> 0.72f
        }
        return (base * factor).toInt().coerceIn(20, 255)
    }

    private fun scaleDuration(baseMs: Long): Long {
        val factor = when (level) {
            "LOW" -> 0.65f
            "HIGH" -> 1.35f
            else -> 1.0f
        }
        return (baseMs * factor).toLong().coerceAtLeast(8L)
    }

    private fun vibrateOneShot(durationMs: Long, amplitude: Int) {
        if (!isEnabled()) return
        try {
            val vib = vibrator() ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(durationMs)
            }
        } catch (_: Exception) {
            // Ignore devices without vibrator hardware
        }
    }

    /** Subtle tick for bottom bar scrubbing, tab changes, month arrows, and unchecking items. */
    fun tick() {
        if (!isEnabled()) return
        try {
            val vib = vibrator() ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && level == "MEDIUM") {
                vib.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
            } else {
                vibrateOneShot(scaleDuration(12L), scaleAmplitude(110))
            }
        } catch (_: Exception) {
            // Ignore
        }
    }

    /** Firm tactile press for AI bar quick action buttons (Mic and +). */
    fun press() {
        if (!isEnabled()) return
        try {
            val vib = vibrator() ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && level == "MEDIUM") {
                vib.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
            } else {
                vibrateOneShot(scaleDuration(22L), scaleAmplitude(190))
            }
        } catch (_: Exception) {
            // Ignore
        }
    }

    /** Crisp confirmation pulse for saving a deposit or marking a shopping item purchased. */
    fun confirm() {
        if (!isEnabled()) return
        try {
            val vib = vibrator() ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && level == "MEDIUM") {
                vib.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_DOUBLE_CLICK))
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val amp = scaleAmplitude(200)
                val timings = longArrayOf(0L, scaleDuration(18L), 45L, scaleDuration(24L))
                val amps = intArrayOf(0, amp, 0, (amp * 0.9f).toInt().coerceIn(30, 255))
                vib.vibrate(VibrationEffect.createWaveform(timings, amps, -1))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(longArrayOf(0L, scaleDuration(18L), 45L, scaleDuration(24L)), -1)
            }
        } catch (_: Exception) {
            // Ignore
        }
    }

    /** Celebratory double-pulse when a savings goal reaches 100%. */
    fun celebrate() {
        if (!isEnabled()) return
        try {
            val vib = vibrator() ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val ampStrong = scaleAmplitude(235)
                val ampSoft = scaleAmplitude(140)
                val timings = longArrayOf(0L, scaleDuration(22L), 55L, scaleDuration(18L), 55L, scaleDuration(36L))
                val amps = intArrayOf(0, ampSoft, 0, ampStrong, 0, ampStrong)
                vib.vibrate(VibrationEffect.createWaveform(timings, amps, -1))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(longArrayOf(0L, scaleDuration(22L), 55L, scaleDuration(32L)), -1)
            }
        } catch (_: Exception) {
            // Ignore
        }
    }

    /** Distinct long-press feedback for context menus. */
    fun longPress() {
        if (!isEnabled()) return
        try {
            val vib = vibrator() ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && level == "MEDIUM") {
                vib.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK))
            } else {
                vibrateOneShot(scaleDuration(34L), scaleAmplitude(220))
            }
        } catch (_: Exception) {
            // Ignore
        }
    }
}

val LocalAlcanciaHaptics = compositionLocalOf { AlcanciaHaptics(context = null, level = "MEDIUM") }

@Composable
fun rememberAlcanciaHaptics(level: String): AlcanciaHaptics {
    val context = LocalContext.current.applicationContext
    return remember(context, level) {
        AlcanciaHaptics(context = context, level = level)
    }
}
