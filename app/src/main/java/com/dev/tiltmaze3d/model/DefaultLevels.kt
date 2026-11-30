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
        ),
        traps = listOf(
            // Black Holes
            TrapData(type = "black_hole", x = 8.2f, y = 2.0f, radius = 0.55f),
            TrapData(type = "black_hole", x = 1.8f, y = 8.8f, radius = 0.55f),
            // Blinking Neon Lasers (x, y se x2, y2 tak)
            TrapData(type = "laser", x = 7.0f, y = 3.5f, x2 = 10.0f, y2 = 3.5f),
            TrapData(type = "laser", x = 0.0f, y = 14.0f, x2 = 3.0f, y2 = 14.0f)
        )
    )
}
