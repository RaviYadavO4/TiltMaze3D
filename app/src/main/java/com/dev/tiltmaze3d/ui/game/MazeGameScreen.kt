package com.dev.tiltmaze3d.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dev.tiltmaze3d.hardware.HapticManager
import com.dev.tiltmaze3d.hardware.TiltVector
import com.dev.tiltmaze3d.model.DefaultLevels
import com.dev.tiltmaze3d.model.MazeLevel
import com.dev.tiltmaze3d.model.ScoreStorage
import com.dev.tiltmaze3d.physics.MazePhysicsWorld

@Composable
fun MazeGameScreen(
    tilt: TiltVector,
    level: MazeLevel = DefaultLevels.level1,
    onNextLevel: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val hapticManager = remember { HapticManager(context) }
    val scoreStorage = remember { ScoreStorage(context) }

    // Hamesha latest sensor tilt value ko game loop ke andar bhejne ke liye
    val currentTilt by rememberUpdatedState(tilt)

    val physicsWorld = remember(level) {
        MazePhysicsWorld(
            onWallHit = { intensity -> hapticManager.vibrateWallHit(intensity) }
        ).apply {
            loadLevel(level)
        }
    }

    var ballPos by remember(level) { mutableStateOf(physicsWorld.getBallPosition()) }
    var hasWon by remember(level) { mutableStateOf(false) }
    var isNewRecord by remember(level) { mutableStateOf(false) }
    var elapsedSeconds by remember(level) { mutableFloatStateOf(0f) }
    var bestTime by remember(level) { mutableStateOf(scoreStorage.getBestTime(level.name)) }

    val isLaserActive = ((elapsedSeconds / 2.5f).toInt() % 2) == 0
    // IMPORTANT FIX: Latest laser ON/OFF state ko 60 FPS loop ke andar update rakhne ke liye
    val currentLaserActive by rememberUpdatedState(isLaserActive)

    // 60 FPS Game Loop
    LaunchedEffect(level) {
        var lastTimeNanos = withFrameNanos { it }
        while (true) {
            withFrameNanos { frameTimeNanos ->
                val dt = ((frameTimeNanos - lastTimeNanos) / 1_000_000_000f).coerceAtMost(0.05f)
                lastTimeNanos = frameTimeNanos

                if (!hasWon) {
                    elapsedSeconds += dt
                    val hitTrap = physicsWorld.step(dt, currentTilt, currentLaserActive)

                    if (hitTrap) {
                        hapticManager.vibrateTrapHit()
                        physicsWorld.resetBall()
                    }

                    val currentPos = physicsWorld.getBallPosition()
                    ballPos = currentPos

                    // Goal Check
                    val dx = currentPos.x - level.goal.x
                    val dy = currentPos.y - level.goal.y
                    if (dx * dx + dy * dy < 0.6f) {
                        hasWon = true
                        hapticManager.vibrateWin()
                        isNewRecord = scoreStorage.saveTimeIfBest(level.name, elapsedSeconds)
                        bestTime = scoreStorage.getBestTime(level.name)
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

            // 1. Cyber Grid
            val gridColor = Color(0xFF141428)
            for (i in 1..9) {
                drawLine(gridColor, Offset(i * scaleX, 0f), Offset(i * scaleX, size.height), 1.dp.toPx())
            }
            for (j in 1..17) {
                drawLine(gridColor, Offset(0f, j * scaleY), Offset(size.width, j * scaleY), 1.dp.toPx())
            }

            // 2. Finish Goal Portal
            val goalCenter = Offset(level.goal.x * scaleX, level.goal.y * scaleY)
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

            // 3. Traps (Black Holes & Blinking Lasers)
            level.traps.forEach { trap ->
                if (trap.type == "black_hole") {
                    val center = Offset(trap.x * scaleX, trap.y * scaleY)
                    val r = trap.radius * scaleX
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.Black, Color(0xFF7B00FF), Color.Transparent),
                            center = center,
                            radius = r * 1.6f
                        ),
                        radius = r * 1.6f,
                        center = center
                    )
                    drawCircle(color = Color.Black, radius = r * 0.85f, center = center)
                    drawCircle(
                        color = Color(0xFFBB66FF),
                        radius = r * 0.85f,
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )
                } else if (trap.type == "laser") {
                    val start = Offset(trap.x * scaleX, trap.y * scaleY)
                    val end = Offset(trap.x2 * scaleX, trap.y2 * scaleY)

                    drawCircle(color = Color(0xFFFF2A55), radius = 6.dp.toPx(), center = start)
                    drawCircle(color = Color(0xFFFF2A55), radius = 6.dp.toPx(), center = end)

                    if (isLaserActive) {
                        drawLine(
                            color = Color(0x55FF0033),
                            start = start,
                            end = end,
                            strokeWidth = 14.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color(0xFFFF1E56),
                            start = start,
                            end = end,
                            strokeWidth = 4.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    } else {
                        drawLine(
                            color = Color(0x44FF1E56),
                            start = start,
                            end = end,
                            strokeWidth = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f))
                        )
                    }
                }
            }

            // 4. Neon Walls
            level.walls.forEach { wall ->
                val left = (wall.x - wall.width / 2f) * scaleX
                val top = (wall.y - wall.height / 2f) * scaleY
                val w = wall.width * scaleX
                val h = wall.height * scaleY

                drawRoundRect(
                    color = Color(0x4400F0FF),
                    topLeft = Offset(left - 6f, top - 6f),
                    size = Size(w + 12f, h + 12f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawRoundRect(
                    color = Color(0xFF00F0FF),
                    topLeft = Offset(left, top),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(8f, 8f)
                )
            }

            // 5. 3D-Shaded Neon Ball
            val ballCenter = Offset(ballPos.x * scaleX, ballPos.y * scaleY)
            val radiusPx = physicsWorld.ballRadiusMeters * scaleX

            drawCircle(
                color = Color(0x88000000),
                radius = radiusPx,
                center = Offset(ballCenter.x + 8f, ballCenter.y + 10f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFFF007F), Color(0xFF59002C)),
                    center = Offset(ballCenter.x - radiusPx * 0.3f, ballCenter.y - radiusPx * 0.3f),
                    radius = radiusPx * 1.3f
                ),
                radius = radiusPx,
                center = ballCenter
            )
        }

        // Top-Left HUD (Level Name, Timer, Best Record & Live Sensor Debug)
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .background(Color(0xAA0A0A16))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = level.name,
                color = Color(0xFF00F0FF),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "TIME: ${"%.2f".format(elapsedSeconds)}s",
                color = Color.White,
                fontSize = 16.sp,
                fontFamily = FontFamily.Monospace
            )
            bestTime?.let {
                Text(
                    text = "BEST: ${"%.2f".format(it)}s",
                    color = Color(0xFF00FF88),
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            Text(
                text = "SENSOR: ${"%.1f".format(tilt.x)}, ${"%.1f".format(tilt.y)}",
                color = Color(0xFFFFD700),
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
        }
// Win Overlay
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
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Time: ${"%.2f".format(elapsedSeconds)}s",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Monospace
                )
                if (isNewRecord) {
                    Text(
                        text = "★ NEW BEST RECORD! ★",
                        color = Color(0xFFFFD700),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = {
                            physicsWorld.resetBall()
                            elapsedSeconds = 0f
                            hasWon = false
                        }
                    ) {
                        Text("REPLAY", color = Color.White)
                    }
                    if (onNextLevel != null) {
                        Button(
                            onClick = onNextLevel,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00F0FF))
                        ) {
                            Text("NEXT LEVEL >", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}