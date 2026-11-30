package com.dev.tiltmaze3d.hardware

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.annotation.RequiresApi

class HapticManager(context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        manager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    // Wall collision ke liye: takkar ki speed (intensity 0.1f se 1.0f) ke hisaab se vibration
    @RequiresApi(Build.VERSION_CODES.O)
    fun vibrateWallHit(intensity: Float) {
        val clamped = intensity.coerceIn(0.15f, 1.0f)
        val durationMs = (15 + (clamped * 35)).toLong() // 15ms se 50ms tak
        val amplitude = (clamped * 255).toInt().coerceIn(30, 255)

        vibrator?.vibrate(
            VibrationEffect.createOneShot(durationMs, amplitude)
        )
    }

    // Laser ya Black Hole hit hone par double-pulse warning vibration
    @RequiresApi(Build.VERSION_CODES.O)
    fun vibrateTrapHit() {
        val timings = longArrayOf(0, 70, 50, 120)
        val amplitudes = intArrayOf(0, 220, 0, 255)
        vibrator?.vibrate(
            VibrationEffect.createWaveform(timings, amplitudes, -1)
        )
    }

    // Level jeetne par celebration pulse
    @RequiresApi(Build.VERSION_CODES.O)
    fun vibrateWin() {
        val timings = longArrayOf(0, 40, 40, 40, 40, 100)
        val amplitudes = intArrayOf(0, 120, 0, 180, 0, 255)
        vibrator?.vibrate(
            VibrationEffect.createWaveform(timings, amplitudes, -1)
        )
    }
}
