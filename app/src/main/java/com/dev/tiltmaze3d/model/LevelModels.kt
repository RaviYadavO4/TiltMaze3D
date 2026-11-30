package com.dev.tiltmaze3d.model

import kotlinx.serialization.Serializable

@Serializable
data class Vec2Data(val x: Float, val y: Float)

@Serializable
data class WallData(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float
)

@Serializable
data class TrapData(
    val type: String,  // "black_hole" ya "laser"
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
