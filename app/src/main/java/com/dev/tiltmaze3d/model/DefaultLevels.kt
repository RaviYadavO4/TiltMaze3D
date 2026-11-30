package com.dev.tiltmaze3d.model

object DefaultLevels {
    val level1 = MazeLevel(
        name = "Cyber Grid 01",
        spawn = Vec2Data(1.5f, 1.5f),
        goal = Vec2Data(8.5f, 16.5f),
        walls = listOf(
            WallData(x = 3.5f, y = 3.5f, width = 7.0f, height = 0.4f),
            WallData(x = 6.5f, y = 7.0f, width = 7.0f, height = 0.4f),
            WallData(x = 3.5f, y = 10.5f, width = 7.0f, height = 0.4f),
            WallData(x = 6.5f, y = 14.0f, width = 7.0f, height = 0.4f)
        )
    )
}
