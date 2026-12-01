package com.example

import com.example.data.BOARD_BORDER
import com.example.data.BOARD_HEIGHT
import com.example.data.BOARD_WIDTH
import com.example.data.GateDirection
import com.example.data.LevelDefinition
import com.example.data.LevelRepository
import com.example.data.MazeWall
import com.example.data.OneWayGate
import com.example.data.RectBounds
import com.example.data.Vec2
import com.example.physics.GameOverReason
import com.example.physics.GamePlayStatus
import com.example.physics.PhysicsEngine
import com.example.physics.PhysicsEvent
import com.example.physics.SimulationState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhysicsAndLevelsTest {

    @Test
    fun `all 8 levels have valid non-overlapping start and goal positions`() {
        assertEquals(8, LevelRepository.levels.size)
        LevelRepository.levels.forEachIndexed { idx, level ->
            assertEquals(idx + 1, level.id)
            assertTrue("Start X out of bounds in L${level.id}", level.startPos.x in (BOARD_BORDER + level.ballRadius)..(BOARD_WIDTH - BOARD_BORDER - level.ballRadius))
            assertTrue("Start Y out of bounds in L${level.id}", level.startPos.y in (BOARD_BORDER + level.ballRadius)..(BOARD_HEIGHT - BOARD_BORDER - level.ballRadius))
            assertTrue("Goal X out of bounds in L${level.id}", level.goalPos.x in (BOARD_BORDER + level.goalRadius)..(BOARD_WIDTH - BOARD_BORDER - level.goalRadius))
            assertTrue("Goal Y out of bounds in L${level.id}", level.goalPos.y in (BOARD_BORDER + level.goalRadius)..(BOARD_HEIGHT - BOARD_BORDER - level.goalRadius))

            for (wall in level.walls) {
                assertFalse(
                    "Start overlaps wall in L${level.id}",
                    circleHitsRect(level.startPos, level.ballRadius, wall.rect),
                )
                assertFalse(
                    "Goal overlaps wall in L${level.id}",
                    circleHitsRect(level.goalPos, level.goalRadius, wall.rect),
                )
            }
            for (hole in level.holes) {
                assertTrue(
                    "Start overlaps hole in L${level.id}",
                    (level.startPos - hole.center).length() > level.ballRadius + hole.radius,
                )
                assertTrue(
                    "Goal overlaps hole in L${level.id}",
                    (level.goalPos - hole.center).length() > level.goalRadius + hole.radius,
                )
            }
        }
    }

    @Test
    fun `ball collides with wall and stays outside rect`() {
        val level = LevelDefinition(
            id = 99,
            name = "Wall Test",
            subtitle = "",
            timeLimitSeconds = 30,
            threeStarTimeRemaining = 20,
            twoStarTimeRemaining = 10,
            startPos = Vec2(0.30f, 0.50f),
            goalPos = Vec2(0.85f, 1.10f),
            walls = listOf(MazeWall(RectBounds(0.45f, 0.30f, 0.50f, 0.70f))),
            holes = emptyList(),
        )
        var state = SimulationState.initial(level)
        repeat(90) {
            val (next, _) = PhysicsEngine.step(state, Vec2(1f, 0f), sensitivity = 1.5f, rawDt = 0.016f)
            state = next
        }
        assertTrue("Ball penetrated wall: x=${state.ballPos.x}", state.ballPos.x <= 0.45f - level.ballRadius + 0.002f)
    }

    @Test
    fun `one way gate allows passage from allowed side and blocks from opposite side`() {
        val gate = OneWayGate(
            id = "g_test",
            rect = RectBounds(0.20f, 0.60f, 0.80f, 0.63f),
            allowDirection = GateDirection.UP,
        )
        val level = LevelDefinition(
            id = 98,
            name = "Gate Test",
            subtitle = "",
            timeLimitSeconds = 30,
            threeStarTimeRemaining = 20,
            twoStarTimeRemaining = 10,
            startPos = Vec2(0.50f, 0.78f),
            goalPos = Vec2(0.50f, 0.15f),
            walls = emptyList(),
            holes = emptyList(),
            oneWayGates = listOf(gate),
        )
        var state = SimulationState.initial(level)
        // Tilt UP -> should pass through y < 0.60
        repeat(80) {
            state = PhysicsEngine.step(state, Vec2(0f, -1f), sensitivity = 1.5f, rawDt = 0.016f).first
        }
        assertTrue("Ball should pass UP through gate, y=${state.ballPos.y}", state.ballPos.y < 0.55f)

        // Now tilt DOWN -> should be blocked above y = 0.60 - ballRadius
        repeat(90) {
            state = PhysicsEngine.step(state, Vec2(0f, 1f), sensitivity = 1.5f, rawDt = 0.016f).first
        }
        assertTrue("Ball should be blocked going DOWN, y=${state.ballPos.y}", state.ballPos.y <= 0.60f - level.ballRadius + 0.002f)
    }

    @Test
    fun `time expiration triggers game over TIME_UP`() {
        val level = LevelRepository.getLevel(1).copy(timeLimitSeconds = 1)
        var state = SimulationState.initial(level)
        var reason: GameOverReason? = null
        repeat(80) {
            val (next, events) = PhysicsEngine.step(state, Vec2(0f, 0f), sensitivity = 1f, rawDt = 0.02f)
            state = next
            events.filterIsInstance<PhysicsEvent.GameOver>().firstOrNull()?.let { reason = it.reason }
        }
        assertEquals(GamePlayStatus.GAME_OVER, state.status)
        assertEquals(GameOverReason.TIME_UP, reason)
    }

    private fun circleHitsRect(c: Vec2, r: Float, rect: RectBounds): Boolean {
        val cx = c.x.coerceIn(rect.left, rect.right)
        val cy = c.y.coerceIn(rect.top, rect.bottom)
        val dx = c.x - cx
        val dy = c.y - cy
        return dx * dx + dy * dy < r * r
    }
}
