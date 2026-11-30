package com.dev.tiltmaze3d.model

object DefaultLevels {
    val level1 = MazeLevel(
        name = "01. Cyber Grid",
        spawn = Vec2Data(1.5f, 1.5f),
        goal = Vec2Data(8.5f, 16.5f),
        walls = listOf(
            WallData(x = 3.5f, y = 3.5f, width = 7.0f, height = 0.4f),
            WallData(x = 6.5f, y = 7.0f, width = 7.0f, height = 0.4f),
            WallData(x = 3.5f, y = 10.5f, width = 7.0f, height = 0.4f),
            WallData(x = 6.5f, y = 14.0f, width = 7.0f, height = 0.4f)
        ),
        traps = listOf(
            TrapData(type = "black_hole", x = 8.2f, y = 2.0f, radius = 0.55f),
            TrapData(type = "laser", x = 7.0f, y = 3.5f, x2 = 10.0f, y2 = 3.5f)
        )
    )

    val level2 = MazeLevel(
        name = "02. Laser Corridor",
        spawn = Vec2Data(5.0f, 1.5f),
        goal = Vec2Data(5.0f, 16.5f),
        walls = listOf(
            WallData(x = 2.5f, y = 4.5f, width = 0.4f, height = 6.0f),
            WallData(x = 7.5f, y = 4.5f, width = 0.4f, height = 6.0f),
            WallData(x = 5.0f, y = 9.0f, width = 5.4f, height = 0.4f),
            WallData(x = 2.5f, y = 13.5f, width = 0.4f, height = 6.0f),
            WallData(x = 7.5f, y = 13.5f, width = 0.4f, height = 6.0f)
        ),
        traps = listOf(
            TrapData(type = "laser", x = 2.7f, y = 5.0f, x2 = 7.3f, y2 = 5.0f),
            TrapData(type = "black_hole", x = 1.2f, y = 9.0f, radius = 0.6f),
            TrapData(type = "black_hole", x = 8.8f, y = 9.0f, radius = 0.6f),
            TrapData(type = "laser", x = 2.7f, y = 13.0f, x2 = 7.3f, y2 = 13.0f)
        )
    )

    val level3 = MazeLevel(
        name = "03. Event Horizon",
        spawn = Vec2Data(1.2f, 1.2f),
        goal = Vec2Data(8.8f, 16.8f),
        walls = listOf(
            WallData(x = 5.0f, y = 5.0f, width = 4.0f, height = 0.4f),
            WallData(x = 5.0f, y = 13.0f, width = 4.0f, height = 0.4f),
            WallData(x = 3.0f, y = 9.0f, width = 0.4f, height = 4.0f),
            WallData(x = 7.0f, y = 9.0f, width = 0.4f, height = 4.0f)
        ),
        traps = listOf(
            TrapData(type = "black_hole", x = 5.0f, y = 9.0f, radius = 0.85f),
            TrapData(type = "black_hole", x = 2.0f, y = 6.0f, radius = 0.55f),
            TrapData(type = "black_hole", x = 8.0f, y = 12.0f, radius = 0.55f),
            TrapData(type = "laser", x = 0.0f, y = 9.0f, x2 = 2.8f, y2 = 9.0f),
            TrapData(type = "laser", x = 7.2f, y = 9.0f, x2 = 10.0f, y2 = 9.0f)
        )
    )

    val campaignLevels = listOf(level1, level2, level3)
}
