package com.dev.tiltmaze3d

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.dev.tiltmaze3d.hardware.TiltSensorManager
import com.dev.tiltmaze3d.ui.game.MazeGameScreen

class MainActivity : ComponentActivity() {
    private lateinit var tiltSensorManager: TiltSensorManager


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tiltSensorManager = TiltSensorManager(this)

        setContent {
            val tilt by tiltSensorManager.tiltFlow.collectAsState()
            MazeGameScreen(tilt = tilt)
        }
    }

    override fun onResume() {
        super.onResume()
        tiltSensorManager.startListening()
    }

    override fun onPause() {
        super.onPause()
        tiltSensorManager.stopListening()
    }
}
