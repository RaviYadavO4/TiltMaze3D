package com.dev.tiltmaze3d

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
            var currentLevelIndex by remember { mutableIntStateOf(0) }
            var customLevel by remember { mutableStateOf<MazeLevel?>(null) }

            val activeLevel = customLevel ?: DefaultLevels.campaignLevels[currentLevelIndex]

            if (isBuilding) {
                LevelBuilderScreen(
                    onPlayCustomLevel = { created ->
                        customLevel = created
                        isBuilding = false
                    },
                    onBack = { isBuilding = false }
                )
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    MazeGameScreen(
                        tilt = tilt,
                        level = activeLevel,
                        onNextLevel = {
                            customLevel = null
                            currentLevelIndex = (currentLevelIndex + 1) % DefaultLevels.campaignLevels.size
                        }
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { isBuilding = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xCC16162A))
                        ) {
                            Text("BUILD LEVEL", color = Color(0xFF00F0FF), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                customLevel = null
                                currentLevelIndex = (currentLevelIndex + 1) % DefaultLevels.campaignLevels.size
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xCC16162A))
                        ) {
                            Text("SWITCH LEVEL", color = Color(0xFFFF007F), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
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
