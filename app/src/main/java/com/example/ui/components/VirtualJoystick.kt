package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.Vec2
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import kotlin.math.min
import kotlin.math.sqrt

@Composable
fun VirtualJoystick(
    onTiltChanged: (Vec2) -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 138.dp,
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    var isDragging by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(size)
            .testTag("virtual_joystick"),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .size(size)
                .pointerInput(Unit) {
                    val maxRadius = (this.size.width * 0.5f) * 0.68f
                    detectDragGestures(
                        onDragStart = { startPos ->
                            isDragging = true
                            val center = Offset(this.size.width * 0.5f, this.size.height * 0.5f)
                            val delta = startPos - center
                            val dist = sqrt(delta.x * delta.x + delta.y * delta.y)
                            val clamped = if (dist > maxRadius && dist > 0f) {
                                delta * (maxRadius / dist)
                            } else {
                                delta
                            }
                            knobOffset = clamped
                            onTiltChanged(Vec2(clamped.x / maxRadius, clamped.y / maxRadius))
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val next = knobOffset + dragAmount
                            val dist = sqrt(next.x * next.x + next.y * next.y)
                            val clamped = if (dist > maxRadius && dist > 0f) {
                                next * (maxRadius / dist)
                            } else {
                                next
                            }
                            knobOffset = clamped
                            onTiltChanged(Vec2(clamped.x / maxRadius, clamped.y / maxRadius))
                        },
                        onDragEnd = {
                            isDragging = false
                            knobOffset = Offset.Zero
                            onTiltChanged(Vec2(0f, 0f))
                        },
                        onDragCancel = {
                            isDragging = false
                            knobOffset = Offset.Zero
                            onTiltChanged(Vec2(0f, 0f))
                        },
                    )
                }
        ) {
            val center = Offset(this.size.width * 0.5f, this.size.height * 0.5f)
            val outerRadius = min(this.size.width, this.size.height) * 0.46f
            val knobRadius = outerRadius * 0.42f

            // Outer translucent base
            drawCircle(
                color = NavyCard.copy(alpha = 0.55f),
                radius = outerRadius,
                center = center,
            )

            // Outer glow ring
            drawCircle(
                color = NeonCyan.copy(alpha = if (isDragging) 0.35f else 0.18f),
                radius = outerRadius,
                center = center,
                style = Stroke(width = 6.dp.toPx()),
            )
            drawCircle(
                color = NeonCyan.copy(alpha = if (isDragging) 0.90f else 0.55f),
                radius = outerRadius,
                center = center,
                style = Stroke(width = 2.dp.toPx()),
            )

            // Crosshair guides
            val guideColor = NeonCyan.copy(alpha = 0.22f)
            drawLine(
                color = guideColor,
                start = Offset(center.x - outerRadius * 0.65f, center.y),
                end = Offset(center.x + outerRadius * 0.65f, center.y),
                strokeWidth = 1.dp.toPx(),
            )
            drawLine(
                color = guideColor,
                start = Offset(center.x, center.y - outerRadius * 0.65f),
                end = Offset(center.x, center.y + outerRadius * 0.65f),
                strokeWidth = 1.dp.toPx(),
            )

            // Direction tether line
            val knobCenter = center + knobOffset
            if (isDragging) {
                drawLine(
                    color = NeonMagenta.copy(alpha = 0.65f),
                    start = center,
                    end = knobCenter,
                    strokeWidth = 2.5.dp.toPx(),
                )
            }

            // Thumb knob glow + radial gradient
            drawCircle(
                color = NeonCyan.copy(alpha = 0.28f),
                radius = knobRadius * 1.35f,
                center = knobCenter,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, NeonCyan, NeonCyan.copy(alpha = 0.6f)),
                    center = knobCenter - Offset(knobRadius * 0.2f, knobRadius * 0.2f),
                    radius = knobRadius * 1.2f,
                ),
                radius = knobRadius,
                center = knobCenter,
            )
        }
    }
}
