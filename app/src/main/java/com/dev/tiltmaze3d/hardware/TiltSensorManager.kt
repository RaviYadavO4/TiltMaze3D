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

    // TYPE_ACCELEROMETER sabhi Android phones mein 100% hardware support ke saath kaam karta hai
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val _tiltFlow = MutableStateFlow(TiltVector(0f, 0f))
    val tiltFlow: StateFlow<TiltVector> = _tiltFlow.asStateFlow()

    // Low-Pass Filter smoothing factor
    private val alpha = 0.22f
    private var smoothedX = 0f
    private var smoothedY = 0f

    fun startListening() {
        accelerometer?.let { sensor ->
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    fun stopListening() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return

        val rawX = -event.values[0]
        val rawY = event.values[1]

        smoothedX += alpha * (rawX - smoothedX)
        smoothedY += alpha * (rawY - smoothedY)

        _tiltFlow.value = TiltVector(x = smoothedX, y = smoothedY)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
