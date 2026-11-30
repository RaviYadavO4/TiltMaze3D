package com.dev.tiltmaze3d

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dev.tiltmaze3d.hardware.TiltSensorManager
import com.dev.tiltmaze3d.model.DefaultLevels
import com.dev.tiltmaze3d.model.MazeLevel
import com.dev.tiltmaze3d.ui.builder.LevelBuilderScreen
import com.dev.tiltmaze3d.ui.game.MazeGameScreen

class MainActivity : ComponentActivity() {
    private lateinit var tiltSensorManager: TiltSensorManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tiltSensorManager = TiltSensorManager(this)

        setContent {
            val tilt by tiltSensorManager.tiltFlow.collectAsState()
            var isBuilding by remember { mutableStateOf(false) }
            var activeLevel by remember { mutableStateOf<MazeLevel>(DefaultLevels.level1) }

            if (isBuilding) {
                LevelBuilderScreen(
                    onPlayCustomLevel = { customLevel ->
                        activeLevel = customLevel
                        isBuilding = false
                    },
                    onBack = { isBuilding = false }
                )
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    MazeGameScreen(tilt = tilt, level = activeLevel)

                    // Top-Right "BUILD LEVEL" Floating Button
                    Button(
                        onClick = { isBuilding = true },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xCC16162A))
                    ) {
                        Text("BUILD LEVEL", color = Color(0xFF00F0FF), fontWeight = FontWeight.Bold)
                    }
                }
            }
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
