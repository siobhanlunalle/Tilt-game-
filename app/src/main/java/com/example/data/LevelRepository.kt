package com.example.data

object LevelRepository {

    val levels: List<LevelDefinition> = listOf(
        // Level 1: Neon Genesis — Teaches basic tilt & S-curve navigation
        LevelDefinition(
            id = 1,
            name = "NEON GENESIS",
            subtitle = "Navigate the S-curve grid",
            timeLimitSeconds = 45,
            threeStarTimeRemaining = 26,
            twoStarTimeRemaining = 14,
            startPos = Vec2(0.14f, 0.14f),
            goalPos = Vec2(0.84f, 1.15f),
            walls = listOf(
                MazeWall(RectBounds(0.025f, 0.38f, 0.72f, 0.415f)),
                MazeWall(RectBounds(0.28f, 0.82f, 0.975f, 0.855f)),
                MazeWall(RectBounds(0.45f, 0.025f, 0.485f, 0.21f)),
                MazeWall(RectBounds(0.52f, 0.59f, 0.555f, 0.82f)),
            ),
            holes = listOf(
                HazardHole(Vec2(0.86f, 0.22f), 0.038f),
                HazardHole(Vec2(0.48f, 1.15f), 0.040f),
            ),
        ),

        // Level 2: Grid Runner — Multi-lane circuit with safe vs tight paths
        LevelDefinition(
            id = 2,
            name = "GRID RUNNER",
            subtitle = "Thread the central spine",
            timeLimitSeconds = 45,
            threeStarTimeRemaining = 25,
            twoStarTimeRemaining = 12,
            startPos = Vec2(0.14f, 1.16f),
            goalPos = Vec2(0.85f, 0.14f),
            walls = listOf(
                MazeWall(RectBounds(0.26f, 0.24f, 0.295f, 1.295f)),
                MazeWall(RectBounds(0.26f, 0.24f, 0.725f, 0.275f)),
                MazeWall(RectBounds(0.69f, 0.025f, 0.725f, 0.52f)),
                MazeWall(RectBounds(0.475f, 0.46f, 0.51f, 1.04f)),
                MazeWall(RectBounds(0.475f, 1.005f, 0.80f, 1.04f)),
            ),
            holes = listOf(
                HazardHole(Vec2(0.095f, 0.62f), 0.038f),
                HazardHole(Vec2(0.35f, 0.72f), 0.036f),
                HazardHole(Vec2(0.79f, 0.86f), 0.038f),
                HazardHole(Vec2(0.91f, 0.44f), 0.038f),
            ),
        ),

        // Level 3: Crossfire Alley — Precision turns & dual routes
        LevelDefinition(
            id = 3,
            name = "CROSSFIRE ALLEY",
            subtitle = "Precision turns under pressure",
            timeLimitSeconds = 50,
            threeStarTimeRemaining = 27,
            twoStarTimeRemaining = 14,
            startPos = Vec2(0.50f, 0.13f),
            goalPos = Vec2(0.50f, 1.17f),
            walls = listOf(
                MazeWall(RectBounds(0.20f, 0.26f, 0.80f, 0.295f)),
                MazeWall(RectBounds(0.025f, 0.51f, 0.415f, 0.545f)),
                MazeWall(RectBounds(0.585f, 0.51f, 0.975f, 0.545f)),
                MazeWall(RectBounds(0.482f, 0.68f, 0.518f, 0.94f)),
                MazeWall(RectBounds(0.18f, 0.76f, 0.35f, 0.795f)),
                MazeWall(RectBounds(0.65f, 0.76f, 0.82f, 0.795f)),
                MazeWall(RectBounds(0.22f, 1.02f, 0.78f, 1.055f)),
            ),
            holes = listOf(
                HazardHole(Vec2(0.11f, 0.40f), 0.038f),
                HazardHole(Vec2(0.89f, 0.40f), 0.038f),
                HazardHole(Vec2(0.33f, 0.64f), 0.036f),
                HazardHole(Vec2(0.67f, 0.64f), 0.036f),
                HazardHole(Vec2(0.11f, 0.90f), 0.038f),
                HazardHole(Vec2(0.89f, 0.90f), 0.038f),
            ),
        ),

        // Level 4: Pulse Gateways — Introduces Moving Obstacles
        LevelDefinition(
            id = 4,
            name = "PULSE GATEWAYS",
            subtitle = "Time your dash past sweepers",
            timeLimitSeconds = 55,
            threeStarTimeRemaining = 30,
            twoStarTimeRemaining = 15,
            startPos = Vec2(0.14f, 0.14f),
            goalPos = Vec2(0.85f, 1.17f),
            walls = listOf(
                MazeWall(RectBounds(0.025f, 0.40f, 0.70f, 0.435f)),
                MazeWall(RectBounds(0.30f, 0.84f, 0.975f, 0.875f)),
            ),
            holes = listOf(
                HazardHole(Vec2(0.89f, 0.13f), 0.040f),
                HazardHole(Vec2(0.11f, 0.64f), 0.040f),
                HazardHole(Vec2(0.89f, 0.64f), 0.040f),
                HazardHole(Vec2(0.35f, 1.15f), 0.040f),
            ),
            movingObstacles = listOf(
                MovingObstacle(
                    id = "m4_1",
                    start = Vec2(0.38f, 0.22f),
                    end = Vec2(0.76f, 0.22f),
                    size = Vec2(0.15f, 0.038f),
                    speed = 0.26f,
                    pauseDuration = 0.35f,
                ),
                MovingObstacle(
                    id = "m4_2",
                    start = Vec2(0.24f, 0.64f),
                    end = Vec2(0.76f, 0.64f),
                    size = Vec2(0.040f, 0.18f),
                    speed = 0.30f,
                    pauseDuration = 0.30f,
                    initialPhase = 0.5f,
                ),
            ),
        ),

        // Level 5: Reactor Core — Dual pistons + central sweeper
        LevelDefinition(
            id = 5,
            name = "REACTOR CORE",
            subtitle = "Outmaneuver the core pistons",
            timeLimitSeconds = 60,
            threeStarTimeRemaining = 32,
            twoStarTimeRemaining = 16,
            startPos = Vec2(0.50f, 1.18f),
            goalPos = Vec2(0.50f, 0.13f),
            walls = listOf(
                MazeWall(RectBounds(0.025f, 0.95f, 0.36f, 0.985f)),
                MazeWall(RectBounds(0.64f, 0.95f, 0.975f, 0.985f)),
                MazeWall(RectBounds(0.36f, 0.56f, 0.64f, 0.68f)),
                MazeWall(RectBounds(0.025f, 0.30f, 0.36f, 0.335f)),
                MazeWall(RectBounds(0.64f, 0.30f, 0.975f, 0.335f)),
            ),
            holes = listOf(
                HazardHole(Vec2(0.14f, 1.16f), 0.040f),
                HazardHole(Vec2(0.86f, 1.16f), 0.040f),
                HazardHole(Vec2(0.50f, 0.44f), 0.038f),
                HazardHole(Vec2(0.14f, 0.14f), 0.040f),
                HazardHole(Vec2(0.86f, 0.14f), 0.040f),
            ),
            movingObstacles = listOf(
                MovingObstacle(
                    id = "m5_1",
                    start = Vec2(0.24f, 0.82f),
                    end = Vec2(0.76f, 0.82f),
                    size = Vec2(0.16f, 0.036f),
                    speed = 0.32f,
                    pauseDuration = 0.25f,
                ),
                MovingObstacle(
                    id = "m5_2",
                    start = Vec2(0.19f, 0.42f),
                    end = Vec2(0.19f, 0.76f),
                    size = Vec2(0.12f, 0.040f),
                    speed = 0.28f,
                    pauseDuration = 0.30f,
                ),
                MovingObstacle(
                    id = "m5_3",
                    start = Vec2(0.81f, 0.76f),
                    end = Vec2(0.81f, 0.42f),
                    size = Vec2(0.12f, 0.040f),
                    speed = 0.28f,
                    pauseDuration = 0.30f,
                ),
            ),
        ),

        // Level 6: One-Way Vector — Introduces One-Way Emerald Gates
        LevelDefinition(
            id = 6,
            name = "ONE-WAY VECTOR",
            subtitle = "Follow the emerald diodes",
            timeLimitSeconds = 60,
            threeStarTimeRemaining = 33,
            twoStarTimeRemaining = 17,
            startPos = Vec2(0.14f, 0.14f),
            goalPos = Vec2(0.85f, 1.17f),
            walls = listOf(
                MazeWall(RectBounds(0.32f, 0.025f, 0.355f, 0.94f)),
                MazeWall(RectBounds(0.645f, 0.36f, 0.68f, 1.295f)),
                MazeWall(RectBounds(0.025f, 0.44f, 0.16f, 0.475f)),
                MazeWall(RectBounds(0.50f, 0.88f, 0.645f, 0.915f)),
                MazeWall(RectBounds(0.82f, 0.50f, 0.975f, 0.535f)),
            ),
            holes = listOf(
                HazardHole(Vec2(0.24f, 0.32f), 0.038f),
                HazardHole(Vec2(0.10f, 1.10f), 0.040f),
                HazardHole(Vec2(0.57f, 0.18f), 0.038f),
                HazardHole(Vec2(0.75f, 0.98f), 0.038f),
            ),
            oneWayGates = listOf(
                OneWayGate(
                    id = "g6_1",
                    rect = RectBounds(0.025f, 0.67f, 0.32f, 0.70f),
                    allowDirection = GateDirection.DOWN,
                ),
                OneWayGate(
                    id = "g6_2",
                    rect = RectBounds(0.355f, 0.64f, 0.645f, 0.67f),
                    allowDirection = GateDirection.UP,
                ),
                OneWayGate(
                    id = "g6_3",
                    rect = RectBounds(0.68f, 0.74f, 0.975f, 0.77f),
                    allowDirection = GateDirection.DOWN,
                ),
            ),
        ),

        // Level 7: Cyber Gauntlet — Moving Obstacles + One-Way Gates
        LevelDefinition(
            id = 7,
            name = "CYBER GAUNTLET",
            subtitle = "Gates & sweepers combined",
            timeLimitSeconds = 65,
            threeStarTimeRemaining = 35,
            twoStarTimeRemaining = 18,
            startPos = Vec2(0.86f, 0.14f),
            goalPos = Vec2(0.14f, 1.16f),
            walls = listOf(
                MazeWall(RectBounds(0.28f, 0.28f, 0.975f, 0.315f)),
                MazeWall(RectBounds(0.025f, 0.64f, 0.72f, 0.675f)),
                MazeWall(RectBounds(0.28f, 0.97f, 0.975f, 1.005f)),
            ),
            holes = listOf(
                HazardHole(Vec2(0.10f, 0.13f), 0.038f),
                HazardHole(Vec2(0.11f, 0.52f), 0.038f),
                HazardHole(Vec2(0.88f, 0.48f), 0.038f),
                HazardHole(Vec2(0.24f, 0.78f), 0.038f),
                HazardHole(Vec2(0.56f, 1.16f), 0.040f),
                HazardHole(Vec2(0.89f, 1.16f), 0.040f),
            ),
            movingObstacles = listOf(
                MovingObstacle(
                    id = "m7_1",
                    start = Vec2(0.30f, 0.40f),
                    end = Vec2(0.30f, 0.56f),
                    size = Vec2(0.14f, 0.036f),
                    speed = 0.25f,
                    pauseDuration = 0.25f,
                ),
                MovingObstacle(
                    id = "m7_2",
                    start = Vec2(0.38f, 0.82f),
                    end = Vec2(0.76f, 0.82f),
                    size = Vec2(0.040f, 0.15f),
                    speed = 0.34f,
                    pauseDuration = 0.25f,
                ),
            ),
            oneWayGates = listOf(
                OneWayGate(
                    id = "g7_1",
                    rect = RectBounds(0.47f, 0.025f, 0.50f, 0.28f),
                    allowDirection = GateDirection.LEFT,
                ),
                OneWayGate(
                    id = "g7_2",
                    rect = RectBounds(0.51f, 0.315f, 0.54f, 0.64f),
                    allowDirection = GateDirection.RIGHT,
                ),
            ),
        ),

        // Level 8: Singularity — Final Master Labyrinth
        LevelDefinition(
            id = 8,
            name = "SINGULARITY",
            subtitle = "The final cyber labyrinth",
            timeLimitSeconds = 75,
            threeStarTimeRemaining = 38,
            twoStarTimeRemaining = 20,
            startPos = Vec2(0.50f, 1.18f),
            goalPos = Vec2(0.50f, 0.13f),
            walls = listOf(
                MazeWall(RectBounds(0.025f, 0.95f, 0.34f, 0.985f)),
                MazeWall(RectBounds(0.66f, 0.95f, 0.975f, 0.985f)),
                MazeWall(RectBounds(0.482f, 0.59f, 0.518f, 0.83f)),
                MazeWall(RectBounds(0.22f, 0.48f, 0.78f, 0.515f)),
                MazeWall(RectBounds(0.34f, 0.23f, 0.66f, 0.265f)),
            ),
            holes = listOf(
                HazardHole(Vec2(0.14f, 1.12f), 0.040f),
                HazardHole(Vec2(0.86f, 1.12f), 0.040f),
                HazardHole(Vec2(0.10f, 0.70f), 0.038f),
                HazardHole(Vec2(0.78f, 0.70f), 0.038f),
                HazardHole(Vec2(0.50f, 0.55f), 0.035f),
                HazardHole(Vec2(0.12f, 0.14f), 0.040f),
                HazardHole(Vec2(0.88f, 0.14f), 0.040f),
            ),
            movingObstacles = listOf(
                MovingObstacle(
                    id = "m8_1",
                    start = Vec2(0.24f, 0.88f),
                    end = Vec2(0.76f, 0.88f),
                    size = Vec2(0.16f, 0.034f),
                    speed = 0.35f,
                    pauseDuration = 0.20f,
                ),
                MovingObstacle(
                    id = "m8_2",
                    start = Vec2(0.28f, 0.60f),
                    end = Vec2(0.28f, 0.78f),
                    size = Vec2(0.12f, 0.034f),
                    speed = 0.28f,
                    pauseDuration = 0.25f,
                ),
                MovingObstacle(
                    id = "m8_3",
                    start = Vec2(0.24f, 0.36f),
                    end = Vec2(0.76f, 0.36f),
                    size = Vec2(0.17f, 0.036f),
                    speed = 0.38f,
                    pauseDuration = 0.20f,
                    initialPhase = 0.4f,
                ),
            ),
            oneWayGates = listOf(
                OneWayGate(
                    id = "g8_1",
                    rect = RectBounds(0.34f, 0.952f, 0.66f, 0.982f),
                    allowDirection = GateDirection.UP,
                ),
                OneWayGate(
                    id = "g8_2",
                    rect = RectBounds(0.025f, 0.482f, 0.22f, 0.512f),
                    allowDirection = GateDirection.UP,
                ),
                OneWayGate(
                    id = "g8_3",
                    rect = RectBounds(0.78f, 0.482f, 0.975f, 0.512f),
                    allowDirection = GateDirection.UP,
                ),
            ),
        ),
    )

    fun getLevel(levelId: Int): LevelDefinition {
        return levels.firstOrNull { it.id == levelId } ?: levels.first()
    }
}
