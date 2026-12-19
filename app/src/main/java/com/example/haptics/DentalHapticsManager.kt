package com.example.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class DentalHapticsManager(context: Context) {
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    @Volatile
    var enabled: Boolean = true
    private var lastPulseTimeMs: Long = 0L

    fun pulseUltrasonic() {
        pulseThrottled(intervalMs = 65L, durationMs = 16L, amplitude = 75)
    }

    fun pulseDrillSmooth() {
        pulseThrottled(intervalMs = 55L, durationMs = 18L, amplitude = 95)
    }

    fun pulseWarning() {
        pulseThrottled(intervalMs = 180L, durationMs = 45L, amplitude = 210)
    }

    fun pulseSoftAction() {
        pulseThrottled(intervalMs = 110L, durationMs = 14L, amplitude = 55)
    }

    fun pulseLigamentSnap() {
        if (!enabled) return
        triggerOneShot(durationMs = 55L, amplitude = 230)
    }

    fun pulseStepComplete() {
        if (!enabled) return
        try {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val timings = longArrayOf(0, 35, 50, 55)
                val amps = intArrayOf(0, 120, 0, 190)
                v.vibrate(VibrationEffect.createWaveform(timings, amps, -1))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(longArrayOf(0, 35, 50, 55), -1)
            }
        } catch (_: Throwable) {
        }
    }

    private fun pulseThrottled(intervalMs: Long, durationMs: Long, amplitude: Int) {
        if (!enabled) return
        val now = System.currentTimeMillis()
        if (now - lastPulseTimeMs < intervalMs) return
        lastPulseTimeMs = now
        triggerOneShot(durationMs, amplitude)
    }

    private fun triggerOneShot(durationMs: Long, amplitude: Int) {
        try {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(durationMs)
            }
        } catch (_: Throwable) {
        }
    }
}
