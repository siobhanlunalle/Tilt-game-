package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppRoute
import com.example.ui.TiltQuestViewModel
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.TiltQuestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            TiltQuestTheme {
                TiltQuestApp()
            }
        }
    }
}

@Composable
fun TiltQuestApp(viewModel: TiltQuestViewModel = viewModel()) {
    val backStack by viewModel.backStack.collectAsStateWithLifecycle()
    val persistedState by viewModel.persistedState.collectAsStateWithLifecycle()
    val simulationState by viewModel.simulationState.collectAsStateWithLifecycle()
    val lastGameOverReason by viewModel.lastGameOverReason.collectAsStateWithLifecycle()
    val lastLevelResult by viewModel.lastLevelResult.collectAsStateWithLifecycle()
    val touchControlMode by viewModel.touchControlMode.collectAsStateWithLifecycle()
    val rawAccel by viewModel.rawAccel.collectAsStateWithLifecycle()
    val calibrationMessage by viewModel.calibrationMessage.collectAsStateWithLifecycle()

    val currentRoute = backStack.lastOrNull() ?: AppRoute.Home

    // Lifecycle-safe sensor registration and auto-pause
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.sensorManager.start()
                Lifecycle.Event.ON_PAUSE -> {
                    viewModel.onAppBackgrounded()
                    viewModel.sensorManager.stop()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.sensorManager.stop()
        }
    }

    // Intercept system Back button for in-app navigation and active game pausing
    BackHandler(enabled = backStack.size > 1) {
        viewModel.handleBack()
    }

    Crossfade(
        targetState = currentRoute,
        animationSpec = tween(durationMillis = 220),
        label = "screen_transition",
    ) { route ->
        when (route) {
            AppRoute.Home -> HomeScreen(
                persistedState = persistedState,
                onPlayClick = viewModel::playContinue,
                onLevelsClick = viewModel::openLevelSelect,
                onSettingsClick = viewModel::openSettings,
            )

            AppRoute.LevelSelect -> LevelSelectScreen(
                persistedState = persistedState,
                onBack = { viewModel.handleBack() },
                onSelectLevel = { levelId ->
                    viewModel.playUiTap()
                    viewModel.startLevel(levelId)
                },
                onOpenSettings = viewModel::openSettings,
            )

            AppRoute.Game -> {
                val settings = persistedState.settings
                val liveTilt = viewModel.sensorManager.computeTiltInput(
                    settings.flatOffsetX,
                    settings.flatOffsetY,
                )
                GameScreen(
                    simulationState = simulationState,
                    settings = settings,
                    hasAccelerometer = viewModel.hasAccelerometer,
                    touchControlMode = touchControlMode,
                    liveTiltVector = liveTilt,
                    lastGameOverReason = lastGameOverReason,
                    lastLevelResult = lastLevelResult,
                    onStepFrame = viewModel::stepSimulation,
                    onJoystickChanged = viewModel::updateJoystickInput,
                    onCycleControlMode = viewModel::cycleTouchControlMode,
                    onPause = {
                        viewModel.playUiTap()
                        viewModel.pauseGame()
                    },
                    onResume = viewModel::resumeGame,
                    onRestart = viewModel::restartCurrentLevel,
                    onNextLevel = viewModel::nextLevel,
                    onOpenSettings = viewModel::openSettings,
                    onQuitToLevels = viewModel::quitToLevelSelect,
                )
            }

            AppRoute.Settings -> SettingsScreen(
                settings = persistedState.settings,
                hasAccelerometer = viewModel.hasAccelerometer,
                rawAccel = rawAccel,
                calibrationMessage = calibrationMessage,
                onClearCalibrationMessage = viewModel::clearCalibrationMessage,
                onBack = { viewModel.handleBack() },
                onSensitivityChange = viewModel::setTiltSensitivity,
                onCalibrateFlat = viewModel::calibrateFlat,
                onResetCalibration = viewModel::resetCalibration,
                onSoundChange = viewModel::setSoundEnabled,
                onHapticsChange = viewModel::setHapticsEnabled,
                onShakeChange = viewModel::setShakeToRestart,
                onAutoPauseChange = viewModel::setAutoPause,
                onKeepScreenAwakeChange = viewModel::setKeepScreenAwake,
                onForceJoystickChange = viewModel::setForceVirtualJoystick,
                onResetProgress = viewModel::resetAllProgress,
            )
        }
    }
}
