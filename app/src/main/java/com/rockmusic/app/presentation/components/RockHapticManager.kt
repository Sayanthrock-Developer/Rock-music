package com.rockmusic.app.presentation.components

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

class RockHapticManager(private val context: Context) {
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun playPause() {
        vibrate(15L, 180)
    }

    fun scrub() {
        vibrate(5L, 80)
    }

    fun sliderTick() {
        vibrate(3L, 60)
    }

    fun trackChange() {
        vibratePattern(longArrayOf(0, 10, 30, 10), intArrayOf(0, 150, 0, 150))
    }

    fun bassPulse() {
        vibrate(25L, 100)
    }

    @Suppress("MissingPermission")
    private fun vibrate(durationMs: Long, amplitude: Int) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val clampedAmplitude = amplitude.coerceIn(1, 255)
                v.vibrate(VibrationEffect.createOneShot(durationMs, clampedAmplitude))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(durationMs)
            }
        }
    }

    @Suppress("MissingPermission")
    private fun vibratePattern(timings: LongArray, amplitudes: IntArray) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val safeAmplitudes = amplitudes.map { it.coerceIn(0, 255) }.toIntArray()
                v.vibrate(VibrationEffect.createWaveform(timings, safeAmplitudes, -1))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(timings, -1)
            }
        }
    }
}

@Composable
fun rememberRockHapticManager(): RockHapticManager {
    val context = LocalContext.current
    return remember(context) { RockHapticManager(context) }
}
