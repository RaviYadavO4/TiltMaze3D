package com.dev.tiltmaze3d.hardware

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TiltVector(
    val x: Float = 0f,
    val y: Float = 0f
)

class TiltSensorManager(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    // TYPE_GRAVITY hardware sensor fusion (Accelerometer + Gyroscope) use karta hai.
    // Agar kisi saste phone mein TYPE_GRAVITY na ho, toh fallback mein TYPE_ACCELEROMETER chalega.
    private val gravitySensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY)
        ?: sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val _tiltFlow = MutableStateFlow(TiltVector(0f, 0f))
    val tiltFlow: StateFlow<TiltVector> = _tiltFlow.asStateFlow()

    // Low-Pass Filter factor (0.15f se 0.20f smooth ball movement ke liye best hota hai)
    private val alpha = 0.18f
    private var smoothedX = 0f
    private var smoothedY = 0f

    fun startListening() {
        gravitySensor?.let { sensor ->
            // SENSOR_DELAY_GAME fast aur low-latency response deta hai (~20ms)
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    fun stopListening() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return

        // event.values[0] = X-axis tilt, event.values[1] = Y-axis tilt
        val rawX = -event.values[0]
        val rawY = event.values[1]

        // Low-Pass Filter formula: purani value aur nayi value ko smoothly blend karna
        smoothedX += alpha * (rawX - smoothedX)
        smoothedY += alpha * (rawY - smoothedY)

        _tiltFlow.value = TiltVector(x = smoothedX, y = smoothedY)
    }


    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Basic gameplay ke liye zaroorat nahi
    }
}
