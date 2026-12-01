package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GamePreferencesRepository
import com.example.data.LevelDefinition
import com.example.data.LevelRepository
import com.example.data.PersistedState
import com.example.data.Vec2
import com.example.hardware.HapticFeedbackHelper
import com.example.hardware.SoundSynthesizer
import com.example.hardware.TiltSensorManager
import com.example.physics.GameOverReason
import com.example.physics.GamePlayStatus
import com.example.physics.PhysicsEngine
import com.example.physics.PhysicsEvent
import com.example.physics.SimulationState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AppRoute {
    data object Home : AppRoute
    data object LevelSelect : AppRoute
    data object Game : AppRoute
    data object Settings : AppRoute
}

enum class TouchControlMode {
    BUTTONS,
    JOYSTICK,
    TILT_ONLY,
}

data class LevelResult(
    val levelId: Int,
    val levelName: String,
    val starsEarned: Int,
    val completionTimeSeconds: Float,
    val isNewBest: Boolean,
    val isFinalLevel: Boolean,
)

class TiltQuestViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepo = GamePreferencesRepository(application)
    val sensorManager = TiltSensorManager(application)
    private val soundSynthesizer = SoundSynthesizer()
    private val haptics = HapticFeedbackHelper(application)

    val persistedState: StateFlow<PersistedState> = preferencesRepo.stateFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = PersistedState(),
    )

    private val _backStack = MutableStateFlow<List<AppRoute>>(listOf(AppRoute.Home))
    val backStack: StateFlow<List<AppRoute>> = _backStack.asStateFlow()

    private val _simulationState = MutableStateFlow(
        SimulationState.initial(LevelRepository.levels.first())
    )
    val simulationState: StateFlow<SimulationState> = _simulationState.asStateFlow()

    private val _lastGameOverReason = MutableStateFlow<GameOverReason?>(null)
    val lastGameOverReason: StateFlow<GameOverReason?> = _lastGameOverReason.asStateFlow()

    private val _lastLevelResult = MutableStateFlow<LevelResult?>(null)
    val lastLevelResult: StateFlow<LevelResult?> = _lastLevelResult.asStateFlow()

    private val _joystickInput = MutableStateFlow(Vec2(0f, 0f))
    val joystickInput: StateFlow<Vec2> = _joystickInput.asStateFlow()

    private val _touchControlMode = MutableStateFlow(TouchControlMode.BUTTONS)
    val touchControlMode: StateFlow<TouchControlMode> = _touchControlMode.asStateFlow()

    private val _calibrationMessage = MutableStateFlow<String?>(null)
    val calibrationMessage: StateFlow<String?> = _calibrationMessage.asStateFlow()

    val hasAccelerometer: Boolean = sensorManager.hasAccelerometer
    val rawAccel: StateFlow<Vec2> = sensorManager.rawFilteredAccel

    init {
        viewModelScope.launch {
            persistedState.collectLatest { state ->
                soundSynthesizer.enabled = state.settings.soundEnabled
                haptics.enabled = state.settings.hapticsEnabled
            }
        }
        viewModelScope.launch {
            sensorManager.shakeEvents.collectLatest {
                val route = _backStack.value.lastOrNull()
                val sim = _simulationState.value
                val settings = persistedState.value.settings
                if (route == AppRoute.Game &&
                    sim.status == GamePlayStatus.PLAYING &&
                    settings.shakeToRestart
                ) {
                    haptics.lightTap()
                    restartCurrentLevel()
                }
            }
        }
    }

    fun playUiTap() {
        soundSynthesizer.playUiTap()
        haptics.lightTap()
    }

    fun playContinue() {
        playUiTap()
        val levelId = persistedState.value.highestUnlockedLevel
        startLevel(levelId, pushFromHome = true)
    }

    fun openLevelSelect() {
        playUiTap()
        pushRoute(AppRoute.LevelSelect)
    }

    fun openSettings() {
        playUiTap()
        pushRoute(AppRoute.Settings)
    }

    private fun pushRoute(route: AppRoute) {
        _backStack.update { stack ->
            if (stack.lastOrNull() == route) stack else stack + route
        }
    }

    fun handleBack(): Boolean {
        val stack = _backStack.value
        val current = stack.lastOrNull() ?: return false
        if (current == AppRoute.Game) {
            val status = _simulationState.value.status
            if (status == GamePlayStatus.PLAYING) {
                pauseGame()
                return true
            }
        }
        if (stack.size > 1) {
            playUiTap()
            _backStack.update { it.dropLast(1) }
            return true
        }
        return false
    }

    fun quitToLevelSelect() {
        playUiTap()
        _backStack.update { stack ->
            if (AppRoute.LevelSelect in stack) {
                stack.dropLastWhile { it != AppRoute.LevelSelect }
            } else {
                listOf(AppRoute.Home, AppRoute.LevelSelect)
            }
        }
    }

    fun startLevel(levelId: Int, pushFromHome: Boolean = false) {
        val level = LevelRepository.getLevel(levelId)
        _lastGameOverReason.value = null
        _lastLevelResult.value = null
        _joystickInput.value = Vec2(0f, 0f)
        _simulationState.value = SimulationState.initial(level)
        _backStack.update { stack ->
            when {
                stack.lastOrNull() == AppRoute.Game -> stack
                pushFromHome -> listOf(AppRoute.Home, AppRoute.LevelSelect, AppRoute.Game)
                else -> stack + AppRoute.Game
            }
        }
    }

    fun restartCurrentLevel() {
        playUiTap()
        val currentLevel = _simulationState.value.level
        _lastGameOverReason.value = null
        _lastLevelResult.value = null
        _joystickInput.value = Vec2(0f, 0f)
        _simulationState.value = SimulationState.initial(currentLevel)
    }

    fun nextLevel() {
        playUiTap()
        val currentId = _simulationState.value.level.id
        val nextId = (currentId + 1).coerceAtMost(LevelRepository.levels.size)
        startLevel(nextId)
    }

    fun pauseGame() {
        _simulationState.update { sim ->
            if (sim.status == GamePlayStatus.PLAYING) {
                sim.copy(status = GamePlayStatus.PAUSED)
            } else {
                sim
            }
        }
    }

    fun resumeGame() {
        playUiTap()
        _simulationState.update { sim ->
            if (sim.status == GamePlayStatus.PAUSED) {
                sim.copy(status = GamePlayStatus.PLAYING)
            } else {
                sim
            }
        }
    }

    fun onAppBackgrounded() {
        val current = _backStack.value.lastOrNull()
        if (current == AppRoute.Game && persistedState.value.settings.autoPause) {
            pauseGame()
        }
    }

    fun updateJoystickInput(input: Vec2) {
        _joystickInput.value = input
    }

    fun cycleTouchControlMode() {
        playUiTap()
        _joystickInput.value = Vec2(0f, 0f)
        val settings = persistedState.value.settings
        val canHideTouch = hasAccelerometer && !settings.forceVirtualJoystick
        _touchControlMode.update { current ->
            when (current) {
                TouchControlMode.BUTTONS -> TouchControlMode.JOYSTICK
                TouchControlMode.JOYSTICK -> if (canHideTouch) TouchControlMode.TILT_ONLY else TouchControlMode.BUTTONS
                TouchControlMode.TILT_ONLY -> TouchControlMode.BUTTONS
            }
        }
    }

    fun stepSimulation(dt: Float) {
        val current = _simulationState.value
        if (current.status != GamePlayStatus.PLAYING) return

        val settings = persistedState.value.settings
        val touchVec = _joystickInput.value
        val useSensor = hasAccelerometer && !settings.forceVirtualJoystick
        val tiltInput = when {
            touchVec.length() > 0.01f -> touchVec
            useSensor -> sensorManager.computeTiltInput(settings.flatOffsetX, settings.flatOffsetY)
            else -> Vec2(0f, 0f)
        }

        val (nextState, events) = PhysicsEngine.step(
            current = current,
            tiltInput = tiltInput,
            sensitivity = settings.tiltSensitivity,
            rawDt = dt,
        )
        _simulationState.value = nextState

        for (event in events) {
            when (event) {
                is PhysicsEvent.WallBounce -> {
                    soundSynthesizer.playWallBounce(event.intensity)
                    haptics.wallBounce(event.intensity)
                }
                PhysicsEvent.ObstacleHit -> {
                    soundSynthesizer.playObstacleHit()
                    haptics.obstacleHit()
                }
                PhysicsEvent.GatePassed -> {
                    soundSynthesizer.playGatePass()
                    haptics.lightTap()
                }
                PhysicsEvent.HoleEntered -> {
                    soundSynthesizer.playHoleFall()
                    haptics.holeFall()
                }
                PhysicsEvent.LevelGoalReached -> {
                    soundSynthesizer.playLevelWin()
                    haptics.levelWin()
                    handleLevelCompleted(nextState.level, nextState.remainingTime, nextState.elapsedTime)
                }
                is PhysicsEvent.GameOver -> {
                    soundSynthesizer.playGameOver()
                    haptics.holeFall()
                    _lastGameOverReason.value = event.reason
                }
            }
        }
    }

    private fun handleLevelCompleted(
        level: LevelDefinition,
        remainingTime: Float,
        elapsedTime: Float,
    ) {
        val stars = level.calculateStars(remainingTime)
        val isFinal = level.id >= LevelRepository.levels.size
        viewModelScope.launch {
            val isNewBest = preferencesRepo.recordLevelCompletion(
                levelId = level.id,
                starsEarned = stars,
                completionTimeSeconds = elapsedTime,
            )
            _lastLevelResult.value = LevelResult(
                levelId = level.id,
                levelName = level.name,
                starsEarned = stars,
                completionTimeSeconds = elapsedTime,
                isNewBest = isNewBest,
                isFinalLevel = isFinal,
            )
        }
    }

    fun setTiltSensitivity(value: Float) {
        viewModelScope.launch {
            preferencesRepo.updateSettings { it.copy(tiltSensitivity = value.coerceIn(0.5f, 2.5f)) }
        }
    }

    fun calibrateFlat() {
        playUiTap()
        val currentRaw = sensorManager.rawFilteredAccel.value
        viewModelScope.launch {
            preferencesRepo.updateSettings {
                it.copy(flatOffsetX = currentRaw.x, flatOffsetY = currentRaw.y)
            }
            _calibrationMessage.value =
                "Calibrated at (${String.format("%.2f", currentRaw.x)}, ${String.format("%.2f", currentRaw.y)})"
        }
    }

    fun resetCalibration() {
        playUiTap()
        viewModelScope.launch {
            preferencesRepo.updateSettings { it.copy(flatOffsetX = 0f, flatOffsetY = 0f) }
            _calibrationMessage.value = "Calibration reset to factory zero"
        }
    }

    fun clearCalibrationMessage() {
        _calibrationMessage.value = null
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepo.updateSettings { it.copy(soundEnabled = enabled) }
            if (enabled) soundSynthesizer.playUiTap()
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepo.updateSettings { it.copy(hapticsEnabled = enabled) }
            if (enabled) haptics.lightTap()
        }
    }

    fun setShakeToRestart(enabled: Boolean) {
        playUiTap()
        viewModelScope.launch {
            preferencesRepo.updateSettings { it.copy(shakeToRestart = enabled) }
        }
    }

    fun setAutoPause(enabled: Boolean) {
        playUiTap()
        viewModelScope.launch {
            preferencesRepo.updateSettings { it.copy(autoPause = enabled) }
        }
    }

    fun setKeepScreenAwake(enabled: Boolean) {
        playUiTap()
        viewModelScope.launch {
            preferencesRepo.updateSettings { it.copy(keepScreenAwake = enabled) }
        }
    }

    fun setForceVirtualJoystick(enabled: Boolean) {
        playUiTap()
        viewModelScope.launch {
            preferencesRepo.updateSettings { it.copy(forceVirtualJoystick = enabled) }
        }
    }

    fun resetAllProgress() {
        playUiTap()
        viewModelScope.launch {
            preferencesRepo.resetProgress()
        }
    }

    override fun onCleared() {
        sensorManager.stop()
        super.onCleared()
    }
}
