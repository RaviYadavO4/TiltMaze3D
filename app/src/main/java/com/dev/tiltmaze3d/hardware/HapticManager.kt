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

    @RequiresApi(Build.VERSION_CODES.O)
    fun vibrateWallHit(intensity: Float) {
        val clamped = intensity.coerceIn(0.15f, 1.0f)
        val durationMs = (15 + (clamped * 35)).toLong()
        val amplitude = (clamped * 255).toInt().coerceIn(30, 255)

        vibrator?.vibrate(
            VibrationEffect.createOneShot(durationMs, amplitude)
        )
    }

    fun vibrateTrapHit() {
        val timings = longArrayOf(0, 70, 50, 120)
        val amplitudes = intArrayOf(0, 220, 0, 255)
        vibrator?.vibrate(
            VibrationEffect.createWaveform(timings, amplitudes, -1)
        )
    }

    fun vibrateWin() {
        val timings = longArrayOf(0, 40, 40, 40, 40, 100)
        val amplitudes = intArrayOf(0, 120, 0, 180, 0, 255)
        vibrator?.vibrate(
            VibrationEffect.createWaveform(timings, amplitudes, -1)
        )
    }
}
