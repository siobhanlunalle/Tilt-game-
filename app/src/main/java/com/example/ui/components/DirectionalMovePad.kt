package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.Vec2
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NeonCyan

@Composable
fun DirectionalMovePad(
    onDirectionChanged: (Vec2) -> Unit,
    modifier: Modifier = Modifier,
) {
    var upPressed by remember { mutableStateOf(false) }
    var downPressed by remember { mutableStateOf(false) }
    var leftPressed by remember { mutableStateOf(false) }
    var rightPressed by remember { mutableStateOf(false) }

    fun emitVector() {
        val x = (if (rightPressed) 1f else 0f) - (if (leftPressed) 1f else 0f)
        val y = (if (downPressed) 1f else 0f) - (if (upPressed) 1f else 0f)
        val raw = Vec2(x, y)
        val len = raw.length()
        onDirectionChanged(if (len > 1f) raw * (1f / len) else raw)
    }

    DisposableEffect(Unit) {
        onDispose {
            onDirectionChanged(Vec2(0f, 0f))
        }
    }

    Column(
        modifier = modifier.testTag("directional_move_pad"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        DpadButton(
            icon = Icons.Filled.KeyboardArrowUp,
            contentDescription = "Move ball up",
            pressed = upPressed,
            onPressedChange = {
                upPressed = it
                emitVector()
            },
            testTag = "move_up_button",
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DpadButton(
                icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Move ball left",
                pressed = leftPressed,
                onPressedChange = {
                    leftPressed = it
                    emitVector()
                },
                testTag = "move_left_button",
            )
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(NeonCyan.copy(alpha = 0.16f))
                    .border(1.dp, NeonCyan.copy(alpha = 0.4f), CircleShape),
            )
            DpadButton(
                icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Move ball right",
                pressed = rightPressed,
                onPressedChange = {
                    rightPressed = it
                    emitVector()
                },
                testTag = "move_right_button",
            )
        }
        DpadButton(
            icon = Icons.Filled.KeyboardArrowDown,
            contentDescription = "Move ball down",
            pressed = downPressed,
            onPressedChange = {
                downPressed = it
                emitVector()
            },
            testTag = "move_down_button",
        )
    }
}

@Composable
private fun DpadButton(
    icon: ImageVector,
    contentDescription: String,
    pressed: Boolean,
    onPressedChange: (Boolean) -> Unit,
    testTag: String,
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .size(width = 58.dp, height = 48.dp)
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(if (pressed) NeonCyan else NavyCard.copy(alpha = 0.85f))
            .border(
                width = if (pressed) 2.dp else 1.4.dp,
                color = if (pressed) NeonCyan else NeonCyan.copy(alpha = 0.65f),
                shape = shape,
            )
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onPressedChange(true)
                    try {
                        waitForUpOrCancellation()
                    } finally {
                        onPressedChange(false)
                    }
                }
            }
            .padding(4.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (pressed) DeepNavyBg else NeonCyan,
            modifier = Modifier.size(30.dp),
        )
    }
}
