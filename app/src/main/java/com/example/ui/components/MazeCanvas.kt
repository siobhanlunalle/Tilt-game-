package com.example.ui.components

import android.graphics.BlurMaskFilter
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.example.data.BOARD_BORDER
import com.example.data.BOARD_HEIGHT
import com.example.data.BOARD_WIDTH
import com.example.data.GateDirection
import com.example.data.RectBounds
import com.example.physics.ParticleKind
import com.example.physics.SimulationState
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.DeepNavyBottom
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonMagentaBright
import kotlin.math.min

@Composable
fun MazeCanvas(
    simulationState: SimulationState,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "maze_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "spin",
    )

    val glowPaint = remember {
        Paint().asFrameworkPaint().apply {
            isAntiAlias = true
        }
    }

    Canvas(modifier = modifier) {
        val scale = min(size.width / BOARD_WIDTH, size.height / BOARD_HEIGHT)
        val boardPxW = BOARD_WIDTH * scale
        val boardPxH = BOARD_HEIGHT * scale
        val offsetX = (size.width - boardPxW) * 0.5f
        val offsetY = (size.height - boardPxH) * 0.5f

        fun toPx(v: com.example.data.Vec2) = Offset(offsetX + v.x * scale, offsetY + v.y * scale)
        fun toPxRect(r: RectBounds): Pair<Offset, Size> {
            return Offset(offsetX + r.left * scale, offsetY + r.top * scale) to
                Size(r.width * scale, r.height * scale)
        }

        val level = simulationState.level

        // 1. Board dark navy backdrop & subtle internal grid
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(DeepNavyBg, DeepNavyBottom, DeepNavyBg),
                startY = offsetY,
                endY = offsetY + boardPxH,
            ),
            topLeft = Offset(offsetX, offsetY),
            size = Size(boardPxW, boardPxH),
            cornerRadius = CornerRadius(14f, 14f),
        )

        val gridCols = 10
        val gridRows = 13
        val gridColor = NeonCyan.copy(alpha = 0.06f)
        for (i in 1 until gridCols) {
            val gx = offsetX + (boardPxW * i / gridCols)
            drawLine(gridColor, Offset(gx, offsetY), Offset(gx, offsetY + boardPxH), strokeWidth = 1f)
        }
        for (j in 1 until gridRows) {
            val gy = offsetY + (boardPxH * j / gridRows)
            drawLine(gridColor, Offset(offsetX, gy), Offset(offsetX + boardPxW, gy), strokeWidth = 1f)
        }

        // 2. Outer maze neon border
        val borderStroke = BOARD_BORDER * scale
        val outerInset = borderStroke * 0.5f
        drawNeonRectOutline(
            topLeft = Offset(offsetX + outerInset, offsetY + outerInset),
            rectSize = Size(boardPxW - borderStroke, boardPxH - borderStroke),
            color = NeonCyan,
            strokeWidth = borderStroke,
            glowPaint = glowPaint,
        )

        // 3. Moving obstacle dashed track guides (behind everything else)
        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
        for (obs in level.movingObstacles) {
            drawLine(
                color = NeonMagenta.copy(alpha = 0.25f),
                start = toPx(obs.start),
                end = toPx(obs.end),
                strokeWidth = 2f,
                pathEffect = dashEffect,
            )
        }

        // 4. Hazard Holes (dark void + pulsing neon magenta rings)
        for (hole in level.holes) {
            val center = toPx(hole.center)
            val r = hole.radius * scale
            drawCircle(
                color = NeonMagenta.copy(alpha = 0.20f + 0.14f * pulse),
                radius = r * (1.25f + 0.10f * pulse),
                center = center,
            )
            drawCircle(
                color = Color(0xFF02040A),
                radius = r,
                center = center,
            )
            drawCircle(
                color = NeonMagentaBright,
                radius = r,
                center = center,
                style = Stroke(width = 2.8f),
            )
            drawCircle(
                color = NeonMagenta.copy(alpha = 0.45f),
                radius = r * 0.62f,
                center = center,
                style = Stroke(width = 1.4f),
            )
        }

        // 5. Goal Portal (spinning concentric neon gold rings)
        val goalCenter = toPx(level.goalPos)
        val goalR = level.goalRadius * scale
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    NeonGold.copy(alpha = 0.42f + 0.15f * pulse),
                    NeonGold.copy(alpha = 0.08f),
                    Color.Transparent,
                ),
                center = goalCenter,
                radius = goalR * 1.5f,
            ),
            radius = goalR * 1.5f,
            center = goalCenter,
        )
        drawArc(
            color = NeonGold,
            startAngle = spinAngle,
            sweepAngle = 260f,
            useCenter = false,
            topLeft = Offset(goalCenter.x - goalR, goalCenter.y - goalR),
            size = Size(goalR * 2f, goalR * 2f),
            style = Stroke(width = 4f, cap = StrokeCap.Round),
        )
        drawArc(
            color = Color(0xFFFFF3A1),
            startAngle = -spinAngle * 1.4f,
            sweepAngle = 200f,
            useCenter = false,
            topLeft = Offset(goalCenter.x - goalR * 0.62f, goalCenter.y - goalR * 0.62f),
            size = Size(goalR * 1.24f, goalR * 1.24f),
            style = Stroke(width = 3f, cap = StrokeCap.Round),
        )
        drawCircle(
            color = NeonGold.copy(alpha = 0.7f + 0.3f * pulse),
            radius = goalR * 0.22f,
            center = goalCenter,
        )

        // 6. One-Way Gates (Neon Emerald bars + animated direction chevrons)
        for (gate in level.oneWayGates) {
            val (tl, sz) = toPxRect(gate.rect)
            val isPassing = gate.id in simulationState.activePassGateIds
            drawNeonFilledRect(
                topLeft = tl,
                rectSize = sz,
                color = NeonEmerald,
                fillAlpha = if (isPassing) 0.55f else 0.25f,
                glowPaint = glowPaint,
            )
            drawGateChevrons(
                topLeft = tl,
                rectSize = sz,
                direction = gate.allowDirection,
                pulse = pulse,
            )
        }

        // 7. Static Maze Walls
        for (wall in level.walls) {
            val (tl, sz) = toPxRect(wall.rect)
            drawNeonFilledRect(
                topLeft = tl,
                rectSize = sz,
                color = NeonCyan,
                fillAlpha = 0.22f,
                glowPaint = glowPaint,
            )
        }

        // 8. Moving Obstacles
        for (obs in level.movingObstacles) {
            val rect = simulationState.currentObstacleRects[obs.id] ?: continue
            val (tl, sz) = toPxRect(rect)
            drawNeonFilledRect(
                topLeft = tl,
                rectSize = sz,
                color = NeonMagentaBright,
                fillAlpha = 0.45f,
                glowPaint = glowPaint,
            )
        }

        // 9. Ball motion trail
        val ballRadiusPx = level.ballRadius * scale
        if (simulationState.fallingHole == null) {
            val trail = simulationState.trail
            trail.forEachIndexed { idx, pt ->
                val frac = 1f - (idx.toFloat() / trail.size.coerceAtLeast(1))
                drawCircle(
                    color = NeonCyan.copy(alpha = frac * 0.24f),
                    radius = ballRadiusPx * (0.4f + 0.5f * frac),
                    center = toPx(pt),
                )
            }
        }

        // 10. Player Ball (with hole-fall shrink animation & stun magenta rim)
        val ballCenter = toPx(simulationState.ballPos)
        val fallFactor = if (simulationState.fallingHole != null) {
            (1f - simulationState.fallProgress).coerceIn(0f, 1f)
        } else {
            1f
        }
        val activeRadius = ballRadiusPx * fallFactor
        if (activeRadius > 1f) {
            val ballTint = if (simulationState.stunTimer > 0f) NeonMagentaBright else NeonCyan
            drawCircle(
                color = ballTint.copy(alpha = 0.28f * fallFactor),
                radius = activeRadius * 1.48f,
                center = ballCenter,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White,
                        ballTint,
                        ballTint.copy(alpha = 0.72f),
                    ),
                    center = ballCenter - Offset(activeRadius * 0.28f, activeRadius * 0.28f),
                    radius = activeRadius * 1.35f,
                ),
                radius = activeRadius,
                center = ballCenter,
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.75f * fallFactor),
                radius = activeRadius * 0.24f,
                center = ballCenter - Offset(activeRadius * 0.30f, activeRadius * 0.30f),
            )
        }

        // 11. Impact Spark Particles
        for (p in simulationState.particles) {
            val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
            val color = when (p.kind) {
                ParticleKind.CYAN_SPARK -> NeonCyan
                ParticleKind.MAGENTA_SHOCK -> NeonMagentaBright
                ParticleKind.EMERALD_CHIME -> NeonEmerald
                ParticleKind.GOLD_BURST -> NeonGold
            }
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = (3.5f + 2f * alpha),
                center = toPx(p.pos),
            )
        }
    }
}

private fun DrawScope.drawNeonRectOutline(
    topLeft: Offset,
    rectSize: Size,
    color: Color,
    strokeWidth: Float,
    glowPaint: android.graphics.Paint,
) {
    drawIntoCanvas { canvas ->
        glowPaint.style = android.graphics.Paint.Style.STROKE
        glowPaint.strokeWidth = strokeWidth * 1.4f
        glowPaint.color = color.copy(alpha = 0.45f).toArgb()
        glowPaint.maskFilter = BlurMaskFilter(14f, BlurMaskFilter.Blur.NORMAL)
        canvas.nativeCanvas.drawRoundRect(
            topLeft.x,
            topLeft.y,
            topLeft.x + rectSize.width,
            topLeft.y + rectSize.height,
            10f,
            10f,
            glowPaint,
        )
        glowPaint.maskFilter = null
    }
    drawRoundRect(
        color = color.copy(alpha = 0.28f),
        topLeft = topLeft,
        size = rectSize,
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = strokeWidth * 1.15f),
    )
    drawRoundRect(
        color = Color(0xFFBDFBFF),
        topLeft = topLeft,
        size = rectSize,
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = (strokeWidth * 0.32f).coerceAtLeast(2f)),
    )
}

private fun DrawScope.drawNeonFilledRect(
    topLeft: Offset,
    rectSize: Size,
    color: Color,
    fillAlpha: Float,
    glowPaint: android.graphics.Paint,
) {
    val radius = CornerRadius(6f, 6f)
    drawIntoCanvas { canvas ->
        glowPaint.style = android.graphics.Paint.Style.FILL
        glowPaint.color = color.copy(alpha = 0.35f).toArgb()
        glowPaint.maskFilter = BlurMaskFilter(12f, BlurMaskFilter.Blur.NORMAL)
        canvas.nativeCanvas.drawRoundRect(
            topLeft.x,
            topLeft.y,
            topLeft.x + rectSize.width,
            topLeft.y + rectSize.height,
            6f,
            6f,
            glowPaint,
        )
        glowPaint.maskFilter = null
    }
    drawRoundRect(
        color = color.copy(alpha = fillAlpha),
        topLeft = topLeft,
        size = rectSize,
        cornerRadius = radius,
    )
    drawRoundRect(
        color = color,
        topLeft = topLeft,
        size = rectSize,
        cornerRadius = radius,
        style = Stroke(width = 2.4f),
    )
}

private fun DrawScope.drawGateChevrons(
    topLeft: Offset,
    rectSize: Size,
    direction: GateDirection,
    pulse: Float,
) {
    val center = Offset(topLeft.x + rectSize.width * 0.5f, topLeft.y + rectSize.height * 0.5f)
    val isHorizontalBar = direction == GateDirection.UP || direction == GateDirection.DOWN
    val count = 3
    val arrowColor = Color.White.copy(alpha = 0.65f + 0.35f * pulse)
    val arrowSize = min(rectSize.width, rectSize.height) * 0.42f

    for (i in 0 until count) {
        val frac = (i + 1).toFloat() / (count + 1)
        val cx = if (isHorizontalBar) topLeft.x + rectSize.width * frac else center.x
        val cy = if (isHorizontalBar) center.y else topLeft.y + rectSize.height * frac

        val path = Path()
        when (direction) {
            GateDirection.UP -> {
                path.moveTo(cx - arrowSize, cy + arrowSize * 0.5f)
                path.lineTo(cx, cy - arrowSize * 0.5f)
                path.lineTo(cx + arrowSize, cy + arrowSize * 0.5f)
            }
            GateDirection.DOWN -> {
                path.moveTo(cx - arrowSize, cy - arrowSize * 0.5f)
                path.lineTo(cx, cy + arrowSize * 0.5f)
                path.lineTo(cx + arrowSize, cy - arrowSize * 0.5f)
            }
            GateDirection.LEFT -> {
                path.moveTo(cx + arrowSize * 0.5f, cy - arrowSize)
                path.lineTo(cx - arrowSize * 0.5f, cy)
                path.lineTo(cx + arrowSize * 0.5f, cy + arrowSize)
            }
            GateDirection.RIGHT -> {
                path.moveTo(cx - arrowSize * 0.5f, cy - arrowSize)
                path.lineTo(cx + arrowSize * 0.5f, cy)
                path.lineTo(cx - arrowSize * 0.5f, cy + arrowSize)
            }
        }
        drawPath(
            path = path,
            color = arrowColor,
            style = Stroke(width = 2.6f, cap = StrokeCap.Round),
        )
    }
}
