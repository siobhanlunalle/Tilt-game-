package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameSettings
import com.example.data.Vec2
import com.example.ui.components.CyberGridBackground
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonMagentaBright
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun SettingsScreen(
    settings: GameSettings,
    hasAccelerometer: Boolean,
    rawAccel: Vec2,
    calibrationMessage: String?,
    onClearCalibrationMessage: () -> Unit,
    onBack: () -> Unit,
    onSensitivityChange: (Float) -> Unit,
    onCalibrateFlat: () -> Unit,
    onResetCalibration: () -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onShakeChange: (Boolean) -> Unit,
    onAutoPauseChange: (Boolean) -> Unit,
    onKeepScreenAwakeChange: (Boolean) -> Unit,
    onForceJoystickChange: (Boolean) -> Unit,
    onResetProgress: () -> Unit,
) {
    var showResetDialog by remember { mutableStateOf(false) }

    LaunchedEffect(calibrationMessage) {
        if (calibrationMessage != null) {
            delay(2800L)
            onClearCalibrationMessage()
        }
    }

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
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
            ) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("settings_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = NeonCyan,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Tilt Sensitivity Card
                    NeonCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = NeonCyan.copy(alpha = 0.4f),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "TILT SENSITIVITY",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                )
                                Text(
                                    text = String.format("%.2fx", settings.tiltSensitivity),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NeonCyan,
                                )
                            }
                            Slider(
                                value = settings.tiltSensitivity,
                                onValueChange = onSensitivityChange,
                                valueRange = 0.5f..2.5f,
                                colors = SliderDefaults.colors(
                                    thumbColor = NeonCyan,
                                    activeTrackColor = NeonCyan,
                                    inactiveTrackColor = NavyCard,
                                ),
                                modifier = Modifier.testTag("sensitivity_slider"),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("0.5x PRECISE", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                Text("2.5x TURBO", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                        }
                    }

                    // Flat Calibration Card
                    NeonCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = NeonCyan.copy(alpha = 0.4f),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "FLAT CALIBRATION",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                            )
                            Text(
                                text = if (hasAccelerometer) {
                                    "Hold your device at a comfortable angle and tap Calibrate Flat to set your neutral zero-point."
                                } else {
                                    "No hardware accelerometer detected on this device. Virtual Joystick mode is active automatically."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                            Text(
                                text = "SAVED OFFSET: (${String.format("%.2f", settings.flatOffsetX)}, ${String.format("%.2f", settings.flatOffsetY)}) • LIVE: (${String.format("%.2f", rawAccel.x)}, ${String.format("%.2f", rawAccel.y)})",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan,
                            )

                            AnimatedVisibility(visible = calibrationMessage != null) {
                                Text(
                                    text = calibrationMessage.orEmpty(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonEmerald,
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                NeonPrimaryButton(
                                    text = "CALIBRATE",
                                    onClick = onCalibrateFlat,
                                    icon = Icons.Filled.CenterFocusStrong,
                                    accentColor = NeonCyan,
                                    testTag = "calibrate_flat_button",
                                    modifier = Modifier.weight(1f),
                                )
                                NeonOutlinedButton(
                                    text = "RESET",
                                    onClick = onResetCalibration,
                                    icon = Icons.Filled.RestartAlt,
                                    borderColor = TextSecondary,
                                    testTag = "reset_calibration_button",
                                    modifier = Modifier.weight(0.8f),
                                )
                            }
                        }
                    }

                    // Feedback & Controls Toggles
                    NeonCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = NeonCyan.copy(alpha = 0.35f),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SettingToggleRow(
                                title = "Sound Effects",
                                subtitle = "Synthesized neon arcade SFX",
                                checked = settings.soundEnabled,
                                onCheckedChange = onSoundChange,
                                testTag = "toggle_sound",
                            )
                            SettingToggleRow(
                                title = "Vibration / Haptics",
                                subtitle = "Tactile feedback on hits & wins",
                                checked = settings.hapticsEnabled,
                                onCheckedChange = onHapticsChange,
                                testTag = "toggle_haptics",
                            )
                            SettingToggleRow(
                                title = "Shake-to-Restart",
                                subtitle = "Shake device mid-game to retry",
                                checked = settings.shakeToRestart,
                                onCheckedChange = onShakeChange,
                                testTag = "toggle_shake",
                            )
                            SettingToggleRow(
                                title = "Auto-Pause",
                                subtitle = "Pause automatically when switching apps",
                                checked = settings.autoPause,
                                onCheckedChange = onAutoPauseChange,
                                testTag = "toggle_autopause",
                            )
                            SettingToggleRow(
                                title = "Keep Screen Awake",
                                subtitle = "Prevent screen dim during gameplay",
                                checked = settings.keepScreenAwake,
                                onCheckedChange = onKeepScreenAwakeChange,
                                testTag = "toggle_keep_awake",
                            )
                            SettingToggleRow(
                                title = "Force On-Screen Joystick",
                                subtitle = "Override tilt sensor with virtual stick",
                                checked = settings.forceVirtualJoystick,
                                onCheckedChange = onForceJoystickChange,
                                testTag = "toggle_virtual_joystick",
                            )
                        }
                    }

                    // Reset Progress
                    NeonOutlinedButton(
                        text = "RESET ALL PROGRESS",
                        onClick = { showResetDialog = true },
                        icon = Icons.Filled.DeleteForever,
                        borderColor = NeonMagentaBright,
                        contentColor = NeonMagentaBright,
                        testTag = "reset_progress_button",
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = NavySurface,
            titleContentColor = NeonMagentaBright,
            textContentColor = TextPrimary,
            title = {
                Text(
                    text = "RESET PROGRESS?",
                    style = MaterialTheme.typography.headlineMedium,
                )
            },
            text = {
                Text(
                    text = "This will permanently clear all earned stars, best completion times, and unlocked levels (resetting to Level 1).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetProgress()
                    },
                    modifier = Modifier.testTag("confirm_reset_button"),
                ) {
                    Text("RESET", color = NeonMagentaBright, style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetDialog = false },
                    modifier = Modifier.testTag("cancel_reset_button"),
                ) {
                    Text("CANCEL", color = NeonCyan, style = MaterialTheme.typography.labelLarge)
                }
            },
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = DeepNavyBg,
                checkedTrackColor = NeonCyan,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = NavyCard,
                uncheckedBorderColor = TextMuted,
            ),
        )
    }
}
