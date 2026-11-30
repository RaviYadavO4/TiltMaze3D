package com.dev.tiltmaze3d.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dev.tiltmaze3d.hardware.TiltVector
import com.dev.tiltmaze3d.model.DefaultLevels
import com.dev.tiltmaze3d.physics.MazePhysicsWorld

@Composable
fun MazeGameScreen(tilt: TiltVector) {
    val physicsWorld = remember {
        MazePhysicsWorld().apply {
            loadLevel(DefaultLevels.level1)
        }
    }

    var ballPos by remember { mutableStateOf(physicsWorld.getBallPosition()) }
    var hasWon by remember { mutableStateOf(false) }

    // 60 FPS Game Loop
    LaunchedEffect(Unit) {
        var lastTimeNanos = withFrameNanos { it }
        while (true) {
            withFrameNanos { frameTimeNanos ->
                val dt = ((frameTimeNanos - lastTimeNanos) / 1_000_000_000f).coerceAtMost(0.05f)
                lastTimeNanos = frameTimeNanos

                if (!hasWon) {
                    physicsWorld.step(dt, tilt)
                    val currentPos = physicsWorld.getBallPosition()
                    ballPos = currentPos

                    // Goal Check (Distance formula)
                    val goal = DefaultLevels.level1.goal
                    val dx = currentPos.x - goal.x
                    val dy = currentPos.y - goal.y
                    if (dx * dx + dy * dy < 0.6f) {
                        hasWon = true
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07070F))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val scaleX = size.width / physicsWorld.worldWidthMeters
            val scaleY = size.height / physicsWorld.worldHeightMeters

            // 1. Cyber Grid Background
            val gridColor = Color(0xFF141428)
            for (i in 1..9) {
                drawLine(gridColor, Offset(i * scaleX, 0f), Offset(i * scaleX, size.height), 1.dp.toPx())
            }
            for (j in 1..17) {
                drawLine(gridColor, Offset(0f, j * scaleY), Offset(size.width, j * scaleY), 1.dp.toPx())
            }

            // 2. Finish Goal Portal (Glowing Green)
            val goal = DefaultLevels.level1.goal
            val goalCenter = Offset(goal.x * scaleX, goal.y * scaleY)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF00FF88), Color.Transparent),
                    center = goalCenter,
                    radius = 0.9f * scaleX
                ),
                radius = 0.9f * scaleX,
                center = goalCenter
            )
            drawCircle(
                color = Color(0xFF00FF88),
                radius = 0.45f * scaleX,
                center = goalCenter,
                style = Stroke(width = 3.dp.toPx())
            )

            // 3. Neon Walls (Outer Glow + Bright Core)
            DefaultLevels.level1.walls.forEach { wall ->
                val left = (wall.x - wall.width / 2f) * scaleX
                val top = (wall.y - wall.height / 2f) * scaleY
                val w = wall.width * scaleX
                val h = wall.height * scaleY

                // Outer Neon Glow
                drawRoundRect(
                    color = Color(0x4400F0FF),
                    topLeft = Offset(left - 6f, top - 6f),
                    size = Size(w + 12f, h + 12f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                // Inner Bright Wall
                drawRoundRect(
                    color = Color(0xFF00F0FF),
                    topLeft = Offset(left, top),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(8f, 8f)
                )
            }

            // 4. 3D-Look Neon Ball (Radial Gradient Sphere + Drop Shadow)
            val ballCenter = Offset(ballPos.x * scaleX, ballPos.y * scaleY)
            val radiusPx = physicsWorld.ballRadiusMeters * scaleX

            // Drop Shadow (3D depth ke liye)
            drawCircle(
                color = Color(0x88000000),
                radius = radiusPx,
                center = Offset(ballCenter.x + 8f, ballCenter.y + 10f)
            )

            // 3D Lit Sphere Gradient
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFFFFF), // White specular highlight
                        Color(0xFFFF007F), // Neon Pink body
                        Color(0xFF59002C)  // Dark 3D edge
                    ),
                    center = Offset(ballCenter.x - radiusPx * 0.3f, ballCenter.y - radiusPx * 0.3f),
                    radius = radiusPx * 1.3f
                ),
                radius = radiusPx,
                center = ballCenter
            )
        }

        // Level Complete Overlay
        if (hasWon) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .background(Color(0xEE0A0A16))
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "LEVEL COMPLETE!",
                    color = Color(0xFF00FF88),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        physicsWorld.resetBall()
                        hasWon = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00F0FF))
                ) {
                    Text("PLAY AGAIN", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
