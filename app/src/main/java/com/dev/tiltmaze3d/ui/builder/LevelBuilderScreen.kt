package com.dev.tiltmaze3d.ui.builder

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dev.tiltmaze3d.model.*
import kotlin.math.roundToInt

enum class BuilderTool(val label: String, val color: Color) {
    WALL_H("H-Wall", Color(0xFF00F0FF)),
    WALL_V("V-Wall", Color(0xFF00B8FF)),
    BLACK_HOLE("Trap", Color(0xFFBB66FF)),
    SPAWN("Spawn", Color(0xFFFF007F)),
    GOAL("Goal", Color(0xFF00FF88))
}

@Composable
fun LevelBuilderScreen(
    onPlayCustomLevel: (MazeLevel) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedTool by remember { mutableStateOf(BuilderTool.WALL_H) }

    var spawn by remember { mutableStateOf(Vec2Data(1.5f, 1.5f)) }
    var goal by remember { mutableStateOf(Vec2Data(8.5f, 16.5f)) }
    val walls = remember { mutableStateListOf<WallData>() }
    val traps = remember { mutableStateListOf<TrapData>() }

    // JSON Import Dialog State
    var showImportDialog by remember { mutableStateOf(false) }
    var importJsonText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07070F))
    ) {
        // Top Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF10101E))
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text("< BACK", color = Color.White, fontFamily = FontFamily.Monospace)
            }
            Text(
                "LEVEL BUILDER",
                color = Color(0xFF00F0FF),
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            TextButton(onClick = {
                walls.clear()
                traps.clear()
            }) {
                Text("CLEAR", color = Color(0xFFFF2A55), fontFamily = FontFamily.Monospace)
            }
        }

        // Tool Selector Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            BuilderTool.entries.forEach { tool ->
                val isSelected = selectedTool == tool
                Button(
                    onClick = { selectedTool = tool },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) tool.color else Color(0xFF1C1C30)
                    )
                ) {
                    Text(
                        text = tool.label,
                        color = if (isSelected) Color.Black else Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Interactive Grid Canvas (Tap to place items)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(selectedTool) {
                        detectTapGestures { offset ->
                            // Pixels ko 10x18 meter grid par snap karein
                            val meterX = ((offset.x / size.width) * 10f * 2).roundToInt() / 2f
                            val meterY = ((offset.y / size.height) * 18f * 2).roundToInt() / 2f

                            when (selectedTool) {
                                BuilderTool.WALL_H -> walls.add(WallData(meterX, meterY, 3.0f, 0.4f))
                                BuilderTool.WALL_V -> walls.add(WallData(meterX, meterY, 0.4f, 3.0f))
                                BuilderTool.BLACK_HOLE -> traps.add(TrapData("black_hole", meterX, meterY, 0.55f))
                                BuilderTool.SPAWN -> spawn = Vec2Data(meterX, meterY)
                                BuilderTool.GOAL -> goal = Vec2Data(meterX, meterY)
                            }
                        }
                    }
            ) {
                val scaleX = size.width / 10f
                val scaleY = size.height / 18f

                // Grid Lines
                val gridColor = Color(0xFF1A1A32)
                for (i in 0..10) {
                    drawLine(gridColor, Offset(i * scaleX, 0f), Offset(i * scaleX, size.height), 1.dp.toPx())
                }
                for (j in 0..18) {
                    drawLine(gridColor, Offset(0f, j * scaleY), Offset(size.width, j * scaleY), 1.dp.toPx())
                }

                // Draw Walls
                walls.forEach { wall ->
                    drawRoundRect(
                        color = Color(0xFF00F0FF),
                        topLeft = Offset((wall.x - wall.width / 2f) * scaleX, (wall.y - wall.height / 2f) * scaleY),
                        size = Size(wall.width * scaleX, wall.height * scaleY),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }

                // Draw Traps
                traps.forEach { trap ->
                    drawCircle(
                        color = Color(0xFFBB66FF),
                        radius = trap.radius * scaleX,
                        center = Offset(trap.x * scaleX, trap.y * scaleY)
                    )
                }

                // Draw Spawn & Goal
                drawCircle(Color(0xFFFF007F), 0.42f * scaleX, Offset(spawn.x * scaleX, spawn.y * scaleY))
                drawCircle(Color(0xFF00FF88), 0.45f * scaleX, Offset(goal.x * scaleX, goal.y * scaleY))
            }
        }

        // Bottom Action Bar (Share JSON, Import JSON, Play)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF10101E))
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            OutlinedButton(onClick = { showImportDialog = true }) {
                Text("IMPORT JSON", color = Color.White, fontSize = 12.sp)
            }

            OutlinedButton(onClick = {
                val customLevel = MazeLevel("Custom Maze", spawn, goal, walls.toList(), traps.toList())
                val json = LevelSerializer.toJson(customLevel)
                val sendIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT, json)
                    type = "text/plain"
                }
                context.startActivity(Intent.createChooser(sendIntent, "Share TiltMaze3D Level JSON"))
            }) {
                Text("SHARE JSON", color = Color(0xFF00F0FF), fontSize = 12.sp)
            }

            Button(
                onClick = {
                    val customLevel = MazeLevel("Custom Maze", spawn, goal, walls.toList(), traps.toList())
                    onPlayCustomLevel(customLevel)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FF88))
            ) {
                Text("PLAY LEVEL", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }

    // JSON Import Popup Dialog
    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Paste Level JSON") },
            text = {
                OutlinedTextField(
                    value = importJsonText,
                    onValueChange = { importJsonText = it },
                    modifier = Modifier.height(150.dp),
                    placeholder = { Text("{\"name\": ...}") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    LevelSerializer.fromJson(importJsonText).onSuccess { parsed ->
                        spawn = parsed.spawn
                        goal = parsed.goal
                        walls.clear()
                        walls.addAll(parsed.walls)
                        traps.clear()
                        traps.addAll(parsed.traps)
                        showImportDialog = false
                        Toast.makeText(context, "Loaded: ${parsed.name}", Toast.LENGTH_SHORT).show()
                    }.onFailure {
                        Toast.makeText(context, "Invalid JSON format!", Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Text("LOAD")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text("CANCEL") }
            }
        )
    }
}
