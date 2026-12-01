package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LevelRepository
import com.example.data.PersistedState
import com.example.ui.components.CyberGridBackground
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonMagentaBright
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun HomeScreen(
    persistedState: PersistedState,
    onPlayClick: () -> Unit,
    onLevelsClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    val totalStars = persistedState.levelProgress.sumOf { it.bestStars }
    val maxStars = LevelRepository.levels.size * 3

    CyberGridBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // Status pill row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    NeonCard(borderColor = NeonCyan.copy(alpha = 0.4f)) {
                        Text(
                            text = "SECTOR 0${persistedState.highestUnlockedLevel}/0${LevelRepository.levels.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                    NeonCard(borderColor = NeonGold.copy(alpha = 0.45f)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = NeonGold,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "$totalStars / $maxStars",
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonGold,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Animated Cyber-Neon Title
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "TILT",
                        style = MaterialTheme.typography.displayLarge.copy(
                            shadow = Shadow(
                                color = NeonCyan.copy(alpha = 0.85f),
                                blurRadius = 26f,
                            )
                        ),
                        color = NeonCyan,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "QUEST",
                        style = MaterialTheme.typography.displayLarge.copy(
                            shadow = Shadow(
                                color = NeonMagenta.copy(alpha = 0.85f),
                                blurRadius = 26f,
                            )
                        ),
                        color = NeonMagentaBright,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "CYBER-NEON GRAVITY LABYRINTH",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                }

                // Animated Hero Maze Preview Graphic
                HomeHeroMazePreview(
                    modifier = Modifier
                        .size(210.dp)
                        .padding(vertical = 4.dp),
                )

                // Primary Actions
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    NeonPrimaryButton(
                        text = "${stringResource(R.string.home_play)} • LVL ${persistedState.highestUnlockedLevel}",
                        onClick = onPlayClick,
                        icon = Icons.Filled.PlayArrow,
                        accentColor = NeonCyan,
                        testTag = "play_button",
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        NeonOutlinedButton(
                            text = stringResource(R.string.home_levels),
                            onClick = onLevelsClick,
                            icon = Icons.Filled.GridView,
                            borderColor = NeonMagentaBright,
                            testTag = "levels_button",
                            modifier = Modifier.weight(1f),
                        )
                        NeonOutlinedButton(
                            text = stringResource(R.string.home_settings),
                            onClick = onSettingsClick,
                            icon = Icons.Filled.Settings,
                            borderColor = NeonCyan,
                            testTag = "settings_button",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // Compact Mechanics Legend
                NeonCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = NeonCyan.copy(alpha = 0.2f),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        LegendDot(color = NeonCyan, label = "ORB")
                        LegendDot(color = NeonMagentaBright, label = "HAZARD")
                        LegendDot(color = NeonEmerald, label = "1-WAY")
                        LegendDot(color = NeonGold, label = "PORTAL")
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(modifier = Modifier.size(10.dp)) {
            drawCircle(color = color.copy(alpha = 0.35f), radius = size.minDimension * 0.65f)
            drawCircle(color = color, radius = size.minDimension * 0.4f)
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun HomeHeroMazePreview(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "hero_maze")
    val t by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "orbit",
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hero_pulse",
    )

    Canvas(modifier = modifier) {
        val s = min(size.width, size.height)
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val pad = s * 0.1f

        // Outer neon square frame
        drawRoundRect(
            color = NeonCyan.copy(alpha = 0.25f),
            topLeft = Offset(pad, pad),
            size = Size(s - 2 * pad, s - 2 * pad),
            cornerRadius = CornerRadius(24f, 24f),
            style = Stroke(width = 10f),
        )
        drawRoundRect(
            color = NeonCyan,
            topLeft = Offset(pad, pad),
            size = Size(s - 2 * pad, s - 2 * pad),
            cornerRadius = CornerRadius(24f, 24f),
            style = Stroke(width = 3f),
        )

        // Inner concentric neon maze segments
        val innerR = s * 0.28f
        drawArc(
            color = NeonMagentaBright,
            startAngle = 25f,
            sweepAngle = 230f,
            useCenter = false,
            topLeft = Offset(cx - innerR, cy - innerR),
            size = Size(innerR * 2f, innerR * 2f),
            style = Stroke(width = 5f, cap = StrokeCap.Round),
        )
        drawArc(
            color = NeonEmerald,
            startAngle = 280f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(cx - innerR, cy - innerR),
            size = Size(innerR * 2f, innerR * 2f),
            style = Stroke(width = 5f, cap = StrokeCap.Round),
        )

        // Center Golden Portal
        val portalR = s * 0.10f
        drawCircle(
            color = NeonGold.copy(alpha = 0.28f * pulse),
            radius = portalR * 1.6f,
            center = Offset(cx, cy),
        )
        drawCircle(
            color = NeonGold,
            radius = portalR,
            center = Offset(cx, cy),
            style = Stroke(width = 3.5f),
        )

        // Orbiting Cyan Energy Ball
        val orbitR = s * 0.19f
        val bx = cx + cos(t) * orbitR
        val by = cy + sin(t) * orbitR
        val ballR = s * 0.055f

        drawCircle(
            color = NeonCyan.copy(alpha = 0.35f),
            radius = ballR * 1.7f,
            center = Offset(bx, by),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, NeonCyan, NeonCyan.copy(alpha = 0.6f)),
                center = Offset(bx - ballR * 0.2f, by - ballR * 0.2f),
                radius = ballR * 1.3f,
            ),
            radius = ballR,
            center = Offset(bx, by),
        )
    }
}
