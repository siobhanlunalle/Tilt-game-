package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LevelDefinition
import com.example.data.LevelProgress
import com.example.data.LevelRepository
import com.example.data.PersistedState
import com.example.ui.components.CyberGridBackground
import com.example.ui.components.NeonCard
import com.example.ui.components.StarRatingRow
import com.example.ui.components.formatTimeSeconds
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonMagentaBright
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LevelSelectScreen(
    persistedState: PersistedState,
    onBack: () -> Unit,
    onSelectLevel: (Int) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val progressById = persistedState.levelProgress.associateBy { it.levelId }
    val totalStars = persistedState.levelProgress.sumOf { it.bestStars }
    val maxStars = LevelRepository.levels.size * 3

    CyberGridBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
            ) {
                // Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("level_select_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = NeonCyan,
                        )
                    }

                    Text(
                        text = stringResource(R.string.level_select_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(NavyCard)
                                .border(1.dp, NeonGold.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = NeonGold,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$totalStars/$maxStars",
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonGold,
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("level_select_settings_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = stringResource(R.string.cd_settings),
                                tint = TextSecondary,
                            )
                        }
                    }
                }

                // 8-Level Grid
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 156.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(LevelRepository.levels, key = { it.id }) { level ->
                        val prog = progressById[level.id] ?: LevelProgress(
                            levelId = level.id,
                            unlocked = level.id == 1,
                        )
                        LevelGridCard(
                            level = level,
                            progress = prog,
                            onClick = {
                                if (prog.unlocked) onSelectLevel(level.id)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelGridCard(
    level: LevelDefinition,
    progress: LevelProgress,
    onClick: () -> Unit,
) {
    val unlocked = progress.unlocked
    val borderColor = if (unlocked) NeonCyan.copy(alpha = 0.55f) else TextMuted.copy(alpha = 0.25f)

    NeonCard(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (unlocked) 1f else 0.58f),
        borderColor = borderColor,
        containerColor = if (unlocked) NavySurface.copy(alpha = 0.92f) else NavySurface.copy(alpha = 0.55f),
        onClick = if (unlocked) onClick else null,
        testTag = "level_card_${level.id}",
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = String.format("%02d", level.id),
                    style = MaterialTheme.typography.headlineLarge,
                    color = if (unlocked) NeonCyan else TextMuted,
                )
                if (!unlocked) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = stringResource(R.string.cd_locked_level),
                        tint = TextMuted,
                        modifier = Modifier.size(20.dp),
                    )
                } else {
                    Text(
                        text = "${level.timeLimitSeconds}s",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                }
            }

            Text(
                text = level.name,
                style = MaterialTheme.typography.titleMedium,
                color = if (unlocked) TextPrimary else TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            // Mechanic Badges
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.height(20.dp),
            ) {
                if (level.hasMovingObstacles) {
                    MechanicBadge(text = "SWEEP", color = NeonMagentaBright)
                }
                if (level.hasOneWayGates) {
                    MechanicBadge(text = "1-WAY", color = NeonEmerald)
                }
                if (!level.hasMovingObstacles && !level.hasOneWayGates) {
                    MechanicBadge(text = "CORE", color = NeonCyan)
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StarRatingRow(stars = progress.bestStars, starSize = 18.dp)
                Text(
                    text = progress.bestTimeSeconds?.let { formatTimeSeconds(it) } ?: "--.-s",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (progress.bestTimeSeconds != null) NeonGold else TextMuted,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun MechanicBadge(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
        )
    }
}
