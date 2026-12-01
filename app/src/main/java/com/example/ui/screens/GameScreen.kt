package com.example.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameSettings
import com.example.data.Vec2
import com.example.physics.GameOverReason
import com.example.physics.GamePlayStatus
import com.example.physics.SimulationState
import com.example.ui.LevelResult
import com.example.ui.TouchControlMode
import com.example.ui.components.CyberGridBackground
import com.example.ui.components.DirectionalMovePad
import com.example.ui.components.MazeCanvas
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.VirtualJoystick
import com.example.ui.components.formatCountdownClock
import com.example.ui.components.formatTimeSeconds
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonMagentaBright
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun GameScreen(
    simulationState: SimulationState,
    settings: GameSettings,
    hasAccelerometer: Boolean,
    touchControlMode: TouchControlMode,
    liveTiltVector: Vec2,
    lastGameOverReason: GameOverReason?,
    lastLevelResult: LevelResult?,
    onStepFrame: (Float) -> Unit,
    onJoystickChanged: (Vec2) -> Unit,
    onCycleControlMode: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onNextLevel: () -> Unit,
    onOpenSettings: () -> Unit,
    onQuitToLevels: () -> Unit,
) {
    val context = LocalContext.current
    val effectiveMode = if (settings.forceVirtualJoystick && touchControlMode == TouchControlMode.TILT_ONLY) {
        TouchControlMode.JOYSTICK
    } else if (!hasAccelerometer && touchControlMode == TouchControlMode.TILT_ONLY) {
        TouchControlMode.BUTTONS
    } else {
        touchControlMode
    }

    // Keep screen awake during active gameplay when enabled
    DisposableEffect(settings.keepScreenAwake, simulationState.status) {
        val window = (context as? Activity)?.window
        val shouldKeepAwake = settings.keepScreenAwake && simulationState.status == GamePlayStatus.PLAYING
        if (shouldKeepAwake) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Frame-rate independent game loop using withFrameNanos
    LaunchedEffect(simulationState.status, simulationState.level.id) {
        if (simulationState.status != GamePlayStatus.PLAYING) return@LaunchedEffect
        var lastNanos = 0L
        while (isActive) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    onStepFrame(dt)
                }
                lastNanos = frameNanos
            }
        }
    }

    CyberGridBackground(gridAlpha = 0.05f) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Top HUD
                GameHudBar(
                    levelId = simulationState.level.id,
                    levelName = simulationState.level.name,
                    heartsRemaining = simulationState.heartsRemaining,
                    remainingTime = simulationState.remainingTime,
                    onPause = onPause,
                    onRestart = onRestart,
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Interactive Maze Canvas
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    MazeCanvas(
                        simulationState = simulationState,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Bottom Controls Area (D-Pad Move Buttons / Virtual Joystick / Tilt Mode Toggle)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    when (effectiveMode) {
                        TouchControlMode.BUTTONS -> {
                            DirectionalMovePad(
                                onDirectionChanged = onJoystickChanged,
                            )
                        }
                        TouchControlMode.JOYSTICK -> {
                            VirtualJoystick(
                                onTiltChanged = onJoystickChanged,
                                size = 128.dp,
                            )
                        }
                        TouchControlMode.TILT_ONLY -> {
                            TiltTelemetryStrip(
                                tiltVector = liveTiltVector,
                                shakeEnabled = settings.shakeToRestart,
                            )
                        }
                    }

                    // Always-accessible Control Mode Switcher Button
                    ControlModeToggleBar(
                        mode = effectiveMode,
                        hasAccelerometer = hasAccelerometer,
                        onCycleControlMode = onCycleControlMode,
                    )
                }
            }

            // Pause Overlay
            AnimatedVisibility(
                visible = simulationState.status == GamePlayStatus.PAUSED,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(150)),
            ) {
                PauseOverlay(
                    levelId = simulationState.level.id,
                    levelName = simulationState.level.name,
                    onResume = onResume,
                    onRestart = onRestart,
                    onOpenSettings = onOpenSettings,
                    onQuitToLevels = onQuitToLevels,
                )
            }

            // Level Complete Overlay
            AnimatedVisibility(
                visible = simulationState.status == GamePlayStatus.LEVEL_COMPLETE,
                enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.92f, animationSpec = spring()),
                exit = fadeOut(tween(150)),
            ) {
                LevelCompleteOverlay(
                    result = lastLevelResult ?: LevelResult(
                        levelId = simulationState.level.id,
                        levelName = simulationState.level.name,
                        starsEarned = simulationState.level.calculateStars(simulationState.remainingTime),
                        completionTimeSeconds = simulationState.elapsedTime,
                        isNewBest = false,
                        isFinalLevel = simulationState.level.id >= 8,
                    ),
                    onNextLevel = onNextLevel,
                    onReplay = onRestart,
                    onLevelSelect = onQuitToLevels,
                )
            }

            // Game Over Overlay
            AnimatedVisibility(
                visible = simulationState.status == GamePlayStatus.GAME_OVER,
                enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.92f, animationSpec = spring()),
                exit = fadeOut(tween(150)),
            ) {
                GameOverOverlay(
                    reason = lastGameOverReason ?: GameOverReason.OUT_OF_HEARTS,
                    levelId = simulationState.level.id,
                    onRetry = onRestart,
                    onLevelSelect = onQuitToLevels,
                )
            }
        }
    }
}

@Composable
private fun GameHudBar(
    levelId: Int,
    levelName: String,
    heartsRemaining: Int,
    remainingTime: Float,
    onPause: () -> Unit,
    onRestart: () -> Unit,
) {
    val isLowTime = remainingTime < 10f
    val pulseTransition = rememberInfiniteTransition(label = "timer_pulse")
    val timerScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isLowTime) 1.14f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 420),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "timer_scale",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NavySurface.copy(alpha = 0.92f))
            .border(1.dp, NeonCyan.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(
            onClick = onPause,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("pause_button"),
        ) {
            Icon(
                imageVector = Icons.Filled.Pause,
                contentDescription = stringResource(R.string.cd_pause),
                tint = NeonCyan,
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "LVL ${String.format("%02d", levelId)}",
                style = MaterialTheme.typography.labelMedium,
                color = NeonCyan,
            )
            Text(
                text = levelName,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
            )
        }

        // Hearts
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for (i in 1..3) {
                val active = i <= heartsRemaining
                Icon(
                    imageVector = if (active) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = stringResource(
                        if (active) R.string.cd_heart_active else R.string.cd_heart_lost
                    ),
                    tint = if (active) NeonMagentaBright else TextMuted.copy(alpha = 0.45f),
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        // Countdown Timer
        Text(
            text = formatCountdownClock(remainingTime),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (isLowTime) NeonMagentaBright else TextPrimary,
            modifier = Modifier
                .scale(if (isLowTime) timerScale else 1f)
                .padding(horizontal = 4.dp)
                .testTag("hud_timer"),
        )

        IconButton(
            onClick = onRestart,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("hud_restart_button"),
        ) {
            Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = stringResource(R.string.cd_restart),
                tint = TextSecondary,
            )
        }
    }
}

@Composable
private fun TiltTelemetryStrip(
    tiltVector: Vec2,
    shakeEnabled: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Canvas(modifier = Modifier.size(26.dp)) {
                val c = Offset(size.width * 0.5f, size.height * 0.5f)
                val r = size.minDimension * 0.44f
                drawCircle(color = NeonCyan.copy(alpha = 0.4f), radius = r, center = c, style = Stroke(2f))
                val dot = Offset(
                    c.x + tiltVector.x.coerceIn(-1f, 1f) * r * 0.72f,
                    c.y + tiltVector.y.coerceIn(-1f, 1f) * r * 0.72f,
                )
                drawCircle(color = NeonCyan, radius = 4.5f, center = dot)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "TILT TO STEER",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
            )
        }
        if (shakeEnabled) {
            Text(
                text = "SHAKE TO RESTART",
                style = MaterialTheme.typography.labelSmall,
                color = NeonCyan.copy(alpha = 0.75f),
            )
        }
    }
}

@Composable
private fun ControlModeToggleBar(
    mode: TouchControlMode,
    hasAccelerometer: Boolean,
    onCycleControlMode: () -> Unit,
) {
    val label = when (mode) {
        TouchControlMode.BUTTONS -> "CONTROL: D-PAD  •  SWITCH"
        TouchControlMode.JOYSTICK -> "CONTROL: JOYSTICK  •  SWITCH"
        TouchControlMode.TILT_ONLY -> "CONTROL: TILT  •  SHOW BUTTONS"
    }
    androidx.compose.material3.Surface(
        onClick = onCycleControlMode,
        shape = RoundedCornerShape(10.dp),
        color = NavyCard.copy(alpha = 0.85f),
        border = androidx.compose.foundation.BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("control_mode_button"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Gamepad,
                contentDescription = "Switch movement controls",
                tint = NeonCyan,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = if (!hasAccelerometer && mode == TouchControlMode.JOYSTICK) {
                    "CONTROL: JOYSTICK  •  SWITCH"
                } else {
                    label
                },
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun PauseOverlay(
    levelId: Int,
    levelName: String,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onOpenSettings: () -> Unit,
    onQuitToLevels: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavyBg.copy(alpha = 0.84f))
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        NeonCard(
            modifier = Modifier.widthIn(max = 380.dp).fillMaxWidth(),
            borderColor = NeonCyan.copy(alpha = 0.7f),
            containerColor = NavySurface.copy(alpha = 0.96f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = stringResource(R.string.pause_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = NeonCyan,
                )
                Text(
                    text = "SECTOR ${String.format("%02d", levelId)} • $levelName",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                NeonPrimaryButton(
                    text = stringResource(R.string.resume),
                    onClick = onResume,
                    icon = Icons.Filled.PlayArrow,
                    accentColor = NeonCyan,
                    testTag = "resume_button",
                    modifier = Modifier.fillMaxWidth(),
                )
                NeonOutlinedButton(
                    text = stringResource(R.string.restart_level),
                    onClick = onRestart,
                    icon = Icons.Filled.Refresh,
                    borderColor = NeonMagentaBright,
                    testTag = "pause_restart_button",
                    modifier = Modifier.fillMaxWidth(),
                )
                NeonOutlinedButton(
                    text = stringResource(R.string.home_settings),
                    onClick = onOpenSettings,
                    icon = Icons.Filled.Settings,
                    borderColor = NeonCyan,
                    testTag = "pause_settings_button",
                    modifier = Modifier.fillMaxWidth(),
                )
                NeonOutlinedButton(
                    text = stringResource(R.string.quit_to_levels),
                    onClick = onQuitToLevels,
                    icon = Icons.Filled.GridView,
                    borderColor = TextSecondary,
                    testTag = "pause_quit_button",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun LevelCompleteOverlay(
    result: LevelResult,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    onLevelSelect: () -> Unit,
) {
    var revealedStars by remember(result.levelId) { mutableIntStateOf(0) }
    LaunchedEffect(result.levelId, result.starsEarned) {
        revealedStars = 0
        for (i in 1..result.starsEarned) {
            delay(200L)
            revealedStars = i
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavyBg.copy(alpha = 0.86f))
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        NeonCard(
            modifier = Modifier.widthIn(max = 390.dp).fillMaxWidth(),
            borderColor = NeonGold.copy(alpha = 0.78f),
            containerColor = NavySurface.copy(alpha = 0.96f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (result.isFinalLevel) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(NeonGold.copy(alpha = 0.16f))
                            .border(1.dp, NeonGold, RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.quest_complete),
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonGold,
                        )
                    }
                }

                Text(
                    text = "SECTOR CLEARED",
                    style = MaterialTheme.typography.headlineLarge,
                    color = NeonEmerald,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "LVL ${String.format("%02d", result.levelId)} • ${result.levelName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                )

                // Animated Star Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 6.dp),
                ) {
                    for (i in 1..3) {
                        val earned = i <= revealedStars
                        Icon(
                            imageVector = if (earned) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = stringResource(
                                if (earned) R.string.cd_star_earned else R.string.cd_star_unearned
                            ),
                            tint = if (earned) NeonGold else TextMuted.copy(alpha = 0.45f),
                            modifier = Modifier.size(44.dp),
                        )
                    }
                }

                // Completion Time + New Best
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "TIME: ${formatTimeSeconds(result.completionTimeSeconds)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                    )
                    if (result.isNewBest) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(NeonGold.copy(alpha = 0.18f))
                                .border(1.dp, NeonGold, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = "NEW BEST!",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonGold,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                if (!result.isFinalLevel) {
                    NeonPrimaryButton(
                        text = stringResource(R.string.next_level),
                        onClick = onNextLevel,
                        icon = Icons.AutoMirrored.Filled.ArrowForward,
                        accentColor = NeonCyan,
                        testTag = "next_level_button",
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                NeonOutlinedButton(
                    text = stringResource(R.string.replay_level),
                    onClick = onReplay,
                    icon = Icons.Filled.Refresh,
                    borderColor = NeonGold,
                    testTag = "replay_level_button",
                    modifier = Modifier.fillMaxWidth(),
                )
                NeonOutlinedButton(
                    text = stringResource(R.string.quit_to_levels),
                    onClick = onLevelSelect,
                    icon = Icons.Filled.GridView,
                    borderColor = TextSecondary,
                    testTag = "complete_levels_button",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun GameOverOverlay(
    reason: GameOverReason,
    levelId: Int,
    onRetry: () -> Unit,
    onLevelSelect: () -> Unit,
) {
    val reasonText = when (reason) {
        GameOverReason.OUT_OF_HEARTS -> "OUT OF HEARTS!"
        GameOverReason.TIME_UP -> "TIME'S UP!"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavyBg.copy(alpha = 0.86f))
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        NeonCard(
            modifier = Modifier.widthIn(max = 380.dp).fillMaxWidth(),
            borderColor = NeonMagentaBright.copy(alpha = 0.8f),
            containerColor = NavySurface.copy(alpha = 0.96f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "SIGNAL LOST",
                    style = MaterialTheme.typography.headlineLarge,
                    color = NeonMagentaBright,
                )
                Text(
                    text = reasonText,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "SECTOR ${String.format("%02d", levelId)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                NeonPrimaryButton(
                    text = stringResource(R.string.retry_level),
                    onClick = onRetry,
                    icon = Icons.Filled.Refresh,
                    accentColor = NeonMagentaBright,
                    testTag = "retry_button",
                    modifier = Modifier.fillMaxWidth(),
                )
                NeonOutlinedButton(
                    text = stringResource(R.string.quit_to_levels),
                    onClick = onLevelSelect,
                    icon = Icons.Filled.GridView,
                    borderColor = NeonCyan,
                    testTag = "gameover_levels_button",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
