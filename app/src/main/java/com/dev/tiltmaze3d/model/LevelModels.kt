package com.dev.tiltmaze3d.model

import kotlinx.serialization.Serializable

@Serializable
data class Vec2Data(val x: Float, val y: Float)

@Serializable
data class WallData(
    val x: Float,      // Center X (in meters, 0f se 10f ke beech)
    val y: Float,      // Center Y (in meters, 0f se 18f ke beech)
    val width: Float,  // Poori chaudai (meters mein)
    val height: Float  // Poori oonchai (meters mein)
)

@Serializable
data class TrapData(
    val type: String,  // "black_hole" ya "laser" (Phase 3 mein use hoga)
    val x: Float,
    val y: Float,
    val radius: Float = 0.6f,
    val x2: Float = 0f,
    val y2: Float = 0f
)

@Serializable
data class MazeLevel(
    val name: String,
    val spawn: Vec2Data,
    val goal: Vec2Data,
    val walls: List<WallData>,
    val traps: List<TrapData> = emptyList()
)
