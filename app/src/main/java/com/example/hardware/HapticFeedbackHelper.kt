package com.example.hardware

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class HapticFeedbackHelper(context: Context) {

    @Volatile
    var enabled: Boolean = true

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun lightTap() {
        vibrate(14L, 70)
    }

    fun wallBounce(intensity: Float) {
        val amp = (55 + (intensity * 110)).toInt().coerceIn(40, 180)
        vibrate(18L, amp)
    }

    fun obstacleHit() {
        vibrate(45L, 210)
    }

    fun holeFall() {
        vibrate(95L, 240)
    }

    fun levelWin() {
        if (!enabled) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val timings = longArrayOf(0L, 35L, 45L, 65L)
                val amps = intArrayOf(0, 140, 0, 230)
                vibrator?.vibrate(VibrationEffect.createWaveform(timings, amps, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(80L)
            }
        }
    }

    private fun vibrate(durationMs: Long, amplitude: Int) {
        if (!enabled) return
        runCatching {
            val vib = vibrator ?: return
            if (!vib.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(durationMs)
            }
        }
    }
}
