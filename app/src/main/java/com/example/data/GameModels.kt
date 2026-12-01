package com.example.data

import kotlin.math.sqrt

const val BOARD_WIDTH = 1.0f
const val BOARD_HEIGHT = 1.32f
const val BOARD_BORDER = 0.025f

data class Vec2(val x: Float = 0f, val y: Float = 0f) {
    operator fun plus(other: Vec2) = Vec2(x + other.x, y + other.y)
    operator fun minus(other: Vec2) = Vec2(x - other.x, y - other.y)
    operator fun times(scalar: Float) = Vec2(x * scalar, y * scalar)
    fun length(): Float = sqrt(x * x + y * y)
    fun normalized(): Vec2 {
        val len = length()
        return if (len > 1e-6f) Vec2(x / len, y / len) else Vec2(0f, 0f)
    }
}

data class RectBounds(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top
    val centerX: Float get() = (left + right) * 0.5f
    val centerY: Float get() = (top + bottom) * 0.5f

    companion object {
        fun fromCenter(cx: Float, cy: Float, w: Float, h: Float): RectBounds {
            val hw = w * 0.5f
            val hh = h * 0.5f
            return RectBounds(cx - hw, cy - hh, cx + hw, cy + hh)
        }
    }
}

data class MazeWall(val rect: RectBounds)

data class HazardHole(val center: Vec2, val radius: Float)

data class MovingObstacle(
    val id: String,
    val start: Vec2,
    val end: Vec2,
    val size: Vec2,
    val speed: Float,
    val pauseDuration: Float = 0.25f,
    val initialPhase: Float = 0f,
)

enum class GateDirection {
    UP,
    DOWN,
    LEFT,
    RIGHT,
}

data class OneWayGate(
    val id: String,
    val rect: RectBounds,
    val allowDirection: GateDirection,
)

data class LevelDefinition(
    val id: Int,
    val name: String,
    val subtitle: String,
    val timeLimitSeconds: Int,
    val threeStarTimeRemaining: Int,
    val twoStarTimeRemaining: Int,
    val ballRadius: Float = 0.032f,
    val startPos: Vec2,
    val goalPos: Vec2,
    val goalRadius: Float = 0.054f,
    val walls: List<MazeWall>,
    val holes: List<HazardHole>,
    val movingObstacles: List<MovingObstacle> = emptyList(),
    val oneWayGates: List<OneWayGate> = emptyList(),
) {
    val hasMovingObstacles: Boolean get() = movingObstacles.isNotEmpty()
    val hasOneWayGates: Boolean get() = oneWayGates.isNotEmpty()

    fun calculateStars(remainingSeconds: Float): Int {
        return when {
            remainingSeconds >= threeStarTimeRemaining -> 3
            remainingSeconds >= twoStarTimeRemaining -> 2
            else -> 1
        }
    }
}

data class GameSettings(
    val tiltSensitivity: Float = 1.2f,
    val flatOffsetX: Float = 0f,
    val flatOffsetY: Float = 0f,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val shakeToRestart: Boolean = true,
    val autoPause: Boolean = true,
    val keepScreenAwake: Boolean = true,
    val forceVirtualJoystick: Boolean = false,
)

data class LevelProgress(
    val levelId: Int,
    val unlocked: Boolean,
    val bestStars: Int = 0,
    val bestTimeSeconds: Float? = null,
)
