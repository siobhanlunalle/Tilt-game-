package com.example.physics

import com.example.data.BOARD_BORDER
import com.example.data.BOARD_HEIGHT
import com.example.data.BOARD_WIDTH
import com.example.data.GateDirection
import com.example.data.HazardHole
import com.example.data.LevelDefinition
import com.example.data.MovingObstacle
import com.example.data.RectBounds
import com.example.data.Vec2
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

enum class ParticleKind {
    CYAN_SPARK,
    MAGENTA_SHOCK,
    EMERALD_CHIME,
    GOLD_BURST,
}

data class ImpactParticle(
    val pos: Vec2,
    val vel: Vec2,
    val life: Float,
    val maxLife: Float,
    val kind: ParticleKind,
)

enum class GameOverReason {
    OUT_OF_HEARTS,
    TIME_UP,
}

enum class GamePlayStatus {
    PLAYING,
    PAUSED,
    LEVEL_COMPLETE,
    GAME_OVER,
}

sealed interface PhysicsEvent {
    data class WallBounce(val intensity: Float) : PhysicsEvent
    data object ObstacleHit : PhysicsEvent
    data object GatePassed : PhysicsEvent
    data object HoleEntered : PhysicsEvent
    data object LevelGoalReached : PhysicsEvent
    data class GameOver(val reason: GameOverReason) : PhysicsEvent
}

data class SimulationState(
    val level: LevelDefinition,
    val ballPos: Vec2,
    val ballVel: Vec2 = Vec2(0f, 0f),
    val trail: List<Vec2> = emptyList(),
    val heartsRemaining: Int = 3,
    val elapsedTime: Float = 0f,
    val remainingTime: Float,
    val status: GamePlayStatus = GamePlayStatus.PLAYING,
    val fallingHole: HazardHole? = null,
    val fallProgress: Float = 0f,
    val stunTimer: Float = 0f,
    val obstacleHitCooldown: Float = 0f,
    val activePassGateIds: Set<String> = emptySet(),
    val particles: List<ImpactParticle> = emptyList(),
    val currentObstacleRects: Map<String, RectBounds> = emptyMap(),
) {
    companion object {
        fun initial(level: LevelDefinition): SimulationState {
            return SimulationState(
                level = level,
                ballPos = level.startPos,
                remainingTime = level.timeLimitSeconds.toFloat(),
                currentObstacleRects = level.movingObstacles.associate {
                    it.id to PhysicsEngine.computeObstacleRect(it, 0f)
                },
            )
        }
    }
}

object PhysicsEngine {
    private const val BASE_ACCEL = 2.65f
    private const val FRICTION = 1.95f
    private const val MAX_SPEED = 1.35f
    private const val WALL_RESTITUTION = 0.44f
    private const val OBSTACLE_RESTITUTION = 0.82f
    private const val OBSTACLE_KNOCKBACK = 0.42f
    private const val MAX_DT = 0.033f
    private const val SUBSTEPS = 2

    fun computeObstacleRect(obstacle: MovingObstacle, elapsedTime: Float): RectBounds {
        val delta = obstacle.end - obstacle.start
        val distance = delta.length()
        if (distance < 1e-5f || obstacle.speed <= 0f) {
            return RectBounds.fromCenter(
                obstacle.start.x,
                obstacle.start.y,
                obstacle.size.x,
                obstacle.size.y,
            )
        }
        val travelTime = distance / obstacle.speed
        val halfCycle = travelTime + obstacle.pauseDuration
        val fullCycle = halfCycle * 2f
        val shifted = ((elapsedTime + obstacle.initialPhase * fullCycle) % fullCycle + fullCycle) % fullCycle

        val t = when {
            shifted < travelTime -> {
                val u = shifted / travelTime
                u * u * (3f - 2f * u) // smoothstep
            }
            shifted < halfCycle -> 1f
            shifted < halfCycle + travelTime -> {
                val u = 1f - (shifted - halfCycle) / travelTime
                u * u * (3f - 2f * u)
            }
            else -> 0f
        }

        val cx = obstacle.start.x + delta.x * t
        val cy = obstacle.start.y + delta.y * t
        return RectBounds.fromCenter(cx, cy, obstacle.size.x, obstacle.size.y)
    }

    fun step(
        current: SimulationState,
        tiltInput: Vec2,
        sensitivity: Float,
        rawDt: Float,
    ): Pair<SimulationState, List<PhysicsEvent>> {
        if (current.status != GamePlayStatus.PLAYING) {
            return current to emptyList()
        }

        val dt = rawDt.coerceIn(0f, MAX_DT)
        val events = mutableListOf<PhysicsEvent>()

        var pos = current.ballPos
        var vel = current.ballVel
        var hearts = current.heartsRemaining
        val newElapsed = current.elapsedTime + dt
        val newRemaining = max(0f, current.remainingTime - dt)
        var fallingHole = current.fallingHole
        var fallProgress = current.fallProgress
        var stunTimer = max(0f, current.stunTimer - dt)
        var obstacleCooldown = max(0f, current.obstacleHitCooldown - dt)
        val activeGates = current.activePassGateIds.toMutableSet()
        val particles = updateParticles(current.particles, dt).toMutableList()
        val level = current.level

        val obstacleRects = level.movingObstacles.associate {
            it.id to computeObstacleRect(it, newElapsed)
        }

        if (newRemaining <= 0f && fallingHole == null) {
            events += PhysicsEvent.GameOver(GameOverReason.TIME_UP)
            return current.copy(
                elapsedTime = newElapsed,
                remainingTime = 0f,
                status = GamePlayStatus.GAME_OVER,
                particles = particles,
                currentObstacleRects = obstacleRects,
            ) to events
        }

        if (fallingHole != null) {
            fallProgress += dt / 0.45f
            // Pull ball smoothly toward hole center
            pos = Vec2(
                x = pos.x + (fallingHole.center.x - pos.x) * min(1f, dt * 10f),
                y = pos.y + (fallingHole.center.y - pos.y) * min(1f, dt * 10f),
            )
            if (fallProgress >= 1f) {
                hearts -= 1
                if (hearts <= 0) {
                    events += PhysicsEvent.GameOver(GameOverReason.OUT_OF_HEARTS)
                    return current.copy(
                        ballPos = pos,
                        ballVel = Vec2(),
                        trail = emptyList(),
                        heartsRemaining = 0,
                        elapsedTime = newElapsed,
                        remainingTime = newRemaining,
                        status = GamePlayStatus.GAME_OVER,
                        fallingHole = fallingHole,
                        fallProgress = 1f,
                        particles = particles,
                        currentObstacleRects = obstacleRects,
                    ) to events
                } else {
                    return current.copy(
                        ballPos = level.startPos,
                        ballVel = Vec2(),
                        trail = emptyList(),
                        heartsRemaining = hearts,
                        elapsedTime = newElapsed,
                        remainingTime = newRemaining,
                        fallingHole = null,
                        fallProgress = 0f,
                        stunTimer = 0f,
                        activePassGateIds = emptySet(),
                        particles = particles,
                        currentObstacleRects = obstacleRects,
                    ) to events
                }
            }
            return current.copy(
                ballPos = pos,
                ballVel = Vec2(),
                elapsedTime = newElapsed,
                remainingTime = newRemaining,
                fallingHole = fallingHole,
                fallProgress = fallProgress,
                particles = particles,
                currentObstacleRects = obstacleRects,
            ) to events
        }

        val subDt = dt / SUBSTEPS
        val radius = level.ballRadius
        var maxWallImpact = 0f
        var hitObstacleThisFrame = false
        var passedGateThisFrame = false

        repeat(SUBSTEPS) {
            val controlFactor = if (stunTimer > 0f) 0.25f else 1f
            val accelX = tiltInput.x.coerceIn(-1f, 1f) * BASE_ACCEL * sensitivity * controlFactor
            val accelY = tiltInput.y.coerceIn(-1f, 1f) * BASE_ACCEL * sensitivity * controlFactor

            vel = Vec2(vel.x + accelX * subDt, vel.y + accelY * subDt)
            val damp = exp(-FRICTION * subDt)
            vel = Vec2(vel.x * damp, vel.y * damp)

            val speed = vel.length()
            if (speed > MAX_SPEED) {
                vel = vel * (MAX_SPEED / speed)
            }

            pos = Vec2(pos.x + vel.x * subDt, pos.y + vel.y * subDt)

            // 1. Outer border boundaries
            val minX = BOARD_BORDER + radius
            val maxX = BOARD_WIDTH - BOARD_BORDER - radius
            val minY = BOARD_BORDER + radius
            val maxY = BOARD_HEIGHT - BOARD_BORDER - radius

            if (pos.x < minX) {
                val impact = abs(vel.x)
                pos = pos.copy(x = minX)
                if (vel.x < 0f) vel = vel.copy(x = -vel.x * WALL_RESTITUTION)
                maxWallImpact = max(maxWallImpact, impact)
            } else if (pos.x > maxX) {
                val impact = abs(vel.x)
                pos = pos.copy(x = maxX)
                if (vel.x > 0f) vel = vel.copy(x = -vel.x * WALL_RESTITUTION)
                maxWallImpact = max(maxWallImpact, impact)
            }

            if (pos.y < minY) {
                val impact = abs(vel.y)
                pos = pos.copy(y = minY)
                if (vel.y < 0f) vel = vel.copy(y = -vel.y * WALL_RESTITUTION)
                maxWallImpact = max(maxWallImpact, impact)
            } else if (pos.y > maxY) {
                val impact = abs(vel.y)
                pos = pos.copy(y = maxY)
                if (vel.y > 0f) vel = vel.copy(y = -vel.y * WALL_RESTITUTION)
                maxWallImpact = max(maxWallImpact, impact)
            }

            // 2. Static maze walls
            for (wall in level.walls) {
                val collision = resolveCircleRect(pos, vel, radius, wall.rect, WALL_RESTITUTION)
                if (collision != null) {
                    pos = collision.pos
                    vel = collision.vel
                    maxWallImpact = max(maxWallImpact, collision.impactSpeed)
                    if (collision.impactSpeed > 0.25f) {
                        spawnParticles(particles, collision.contactPoint, ParticleKind.CYAN_SPARK, 4)
                    }
                }
            }

            // 3. One-way gates
            for (gate in level.oneWayGates) {
                val overlaps = circleOverlapsRect(pos, radius, gate.rect)
                if (overlaps) {
                    if (gate.id in activeGates) {
                        // Currently passing through in allowed direction
                    } else if (isApproachingFromAllowedSide(pos, gate.rect, gate.allowDirection)) {
                        activeGates.add(gate.id)
                        passedGateThisFrame = true
                        spawnParticles(particles, pos, ParticleKind.EMERALD_CHIME, 8)
                    } else {
                        val collision = resolveCircleRect(pos, vel, radius, gate.rect, WALL_RESTITUTION)
                        if (collision != null) {
                            pos = collision.pos
                            vel = collision.vel
                            maxWallImpact = max(maxWallImpact, collision.impactSpeed)
                        }
                    }
                } else {
                    if (!circleOverlapsRect(pos, radius + 0.005f, gate.rect)) {
                        activeGates.remove(gate.id)
                    }
                }
            }

            // 4. Moving obstacles
            for (obs in level.movingObstacles) {
                val rect = obstacleRects[obs.id] ?: continue
                val collision = resolveCircleRect(pos, vel, radius, rect, OBSTACLE_RESTITUTION)
                if (collision != null) {
                    pos = collision.pos
                    vel = collision.vel + collision.normal * OBSTACLE_KNOCKBACK
                    val newSpeed = vel.length()
                    if (newSpeed > MAX_SPEED * 1.15f) {
                        vel = vel * ((MAX_SPEED * 1.15f) / newSpeed)
                    }
                    if (obstacleCooldown <= 0f) {
                        hitObstacleThisFrame = true
                        stunTimer = 0.26f
                        obstacleCooldown = 0.22f
                        spawnParticles(particles, collision.contactPoint, ParticleKind.MAGENTA_SHOCK, 10)
                    }
                }
            }

            // 5. Holes check
            for (hole in level.holes) {
                val dist = (pos - hole.center).length()
                if (dist < hole.radius * 0.86f) {
                    fallingHole = hole
                    fallProgress = 0f
                    vel = Vec2()
                    events += PhysicsEvent.HoleEntered
                    spawnParticles(particles, hole.center, ParticleKind.MAGENTA_SHOCK, 12)
                    break
                }
            }
            if (fallingHole != null) return@repeat

            // 6. Goal check
            val goalDist = (pos - level.goalPos).length()
            if (goalDist < level.goalRadius * 0.86f) {
                events += PhysicsEvent.LevelGoalReached
                spawnParticles(particles, level.goalPos, ParticleKind.GOLD_BURST, 20)
                return current.copy(
                    ballPos = level.goalPos,
                    ballVel = Vec2(),
                    elapsedTime = newElapsed,
                    remainingTime = newRemaining,
                    status = GamePlayStatus.LEVEL_COMPLETE,
                    particles = particles,
                    currentObstacleRects = obstacleRects,
                ) to events
            }
        }

        if (hitObstacleThisFrame) {
            events += PhysicsEvent.ObstacleHit
        } else if (maxWallImpact > 0.22f) {
            events += PhysicsEvent.WallBounce((maxWallImpact / MAX_SPEED).coerceIn(0.15f, 1f))
        }
        if (passedGateThisFrame) {
            events += PhysicsEvent.GatePassed
        }

        val updatedTrail = if (vel.length() > 0.05f) {
            (listOf(pos) + current.trail).take(10)
        } else {
            current.trail.dropLast(1)
        }

        return current.copy(
            ballPos = pos,
            ballVel = vel,
            trail = updatedTrail,
            heartsRemaining = hearts,
            elapsedTime = newElapsed,
            remainingTime = newRemaining,
            fallingHole = fallingHole,
            fallProgress = fallProgress,
            stunTimer = stunTimer,
            obstacleHitCooldown = obstacleCooldown,
            activePassGateIds = activeGates,
            particles = particles,
            currentObstacleRects = obstacleRects,
        ) to events
    }

    private fun isApproachingFromAllowedSide(
        ballPos: Vec2,
        rect: RectBounds,
        direction: GateDirection,
    ): Boolean {
        return when (direction) {
            GateDirection.UP -> ballPos.y >= rect.centerY
            GateDirection.DOWN -> ballPos.y <= rect.centerY
            GateDirection.LEFT -> ballPos.x >= rect.centerX
            GateDirection.RIGHT -> ballPos.x <= rect.centerX
        }
    }

    private fun circleOverlapsRect(center: Vec2, radius: Float, rect: RectBounds): Boolean {
        val closestX = center.x.coerceIn(rect.left, rect.right)
        val closestY = center.y.coerceIn(rect.top, rect.bottom)
        val dx = center.x - closestX
        val dy = center.y - closestY
        return dx * dx + dy * dy < radius * radius
    }

    private data class CollisionResult(
        val pos: Vec2,
        val vel: Vec2,
        val normal: Vec2,
        val contactPoint: Vec2,
        val impactSpeed: Float,
    )

    private fun resolveCircleRect(
        pos: Vec2,
        vel: Vec2,
        radius: Float,
        rect: RectBounds,
        restitution: Float,
    ): CollisionResult? {
        val closestX = pos.x.coerceIn(rect.left, rect.right)
        val closestY = pos.y.coerceIn(rect.top, rect.bottom)
        val dx = pos.x - closestX
        val dy = pos.y - closestY
        val distSq = dx * dx + dy * dy

        if (distSq >= radius * radius) return null

        val nx: Float
        val ny: Float
        val penetration: Float

        if (distSq > 1e-8f) {
            val dist = sqrt(distSq)
            nx = dx / dist
            ny = dy / dist
            penetration = radius - dist
        } else {
            val leftPen = abs(pos.x - rect.left)
            val rightPen = abs(rect.right - pos.x)
            val topPen = abs(pos.y - rect.top)
            val bottomPen = abs(rect.bottom - pos.y)
            val minPen = min(min(leftPen, rightPen), min(topPen, bottomPen))
            when (minPen) {
                leftPen -> {
                    nx = -1f; ny = 0f; penetration = leftPen + radius
                }
                rightPen -> {
                    nx = 1f; ny = 0f; penetration = rightPen + radius
                }
                topPen -> {
                    nx = 0f; ny = -1f; penetration = topPen + radius
                }
                else -> {
                    nx = 0f; ny = 1f; penetration = bottomPen + radius
                }
            }
        }

        val resolvedPos = Vec2(pos.x + nx * penetration, pos.y + ny * penetration)
        val normal = Vec2(nx, ny)
        val vn = vel.x * nx + vel.y * ny
        val resolvedVel = if (vn < 0f) {
            Vec2(
                vel.x - (1f + restitution) * vn * nx,
                vel.y - (1f + restitution) * vn * ny,
            )
        } else {
            vel
        }
        val impactSpeed = if (vn < 0f) -vn else 0f
        return CollisionResult(
            pos = resolvedPos,
            vel = resolvedVel,
            normal = normal,
            contactPoint = Vec2(closestX, closestY),
            impactSpeed = impactSpeed,
        )
    }

    private fun updateParticles(particles: List<ImpactParticle>, dt: Float): List<ImpactParticle> {
        if (particles.isEmpty()) return emptyList()
        return particles.mapNotNull { p ->
            val nextLife = p.life - dt
            if (nextLife <= 0f) null
            else p.copy(
                pos = Vec2(p.pos.x + p.vel.x * dt, p.pos.y + p.vel.y * dt),
                vel = p.vel * 0.92f,
                life = nextLife,
            )
        }
    }

    private fun spawnParticles(
        out: MutableList<ImpactParticle>,
        origin: Vec2,
        kind: ParticleKind,
        count: Int,
    ) {
        if (out.size > 48) return
        val baseAngleStep = (2.0 * PI / count).toFloat()
        for (i in 0 until count) {
            val angle = i * baseAngleStep + (origin.x * 13.7f)
            val speed = 0.25f + ((i % 3) * 0.14f)
            val maxLife = when (kind) {
                ParticleKind.GOLD_BURST -> 0.55f
                ParticleKind.MAGENTA_SHOCK -> 0.38f
                else -> 0.28f
            }
            out += ImpactParticle(
                pos = origin,
                vel = Vec2(cos(angle) * speed, sin(angle) * speed),
                life = maxLife,
                maxLife = maxLife,
                kind = kind,
            )
        }
    }
}
