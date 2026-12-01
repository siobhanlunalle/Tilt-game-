package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.tiltQuestDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tilt_quest_preferences"
)

data class PersistedState(
    val settings: GameSettings = GameSettings(),
    val highestUnlockedLevel: Int = 1,
    val levelProgress: List<LevelProgress> = emptyList(),
)

class GamePreferencesRepository(private val context: Context) {

    private object Keys {
        val TILT_SENSITIVITY = floatPreferencesKey("tilt_sensitivity")
        val FLAT_OFFSET_X = floatPreferencesKey("flat_offset_x")
        val FLAT_OFFSET_Y = floatPreferencesKey("flat_offset_y")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SHAKE_TO_RESTART = booleanPreferencesKey("shake_to_restart")
        val AUTO_PAUSE = booleanPreferencesKey("auto_pause")
        val KEEP_SCREEN_AWAKE = booleanPreferencesKey("keep_screen_awake")
        val FORCE_VIRTUAL_JOYSTICK = booleanPreferencesKey("force_virtual_joystick")
        val HIGHEST_UNLOCKED_LEVEL = intPreferencesKey("highest_unlocked_level")

        fun starsKey(levelId: Int) = intPreferencesKey("level_${levelId}_stars")
        fun bestTimeKey(levelId: Int) = floatPreferencesKey("level_${levelId}_best_time")
    }

    val stateFlow: Flow<PersistedState> = context.tiltQuestDataStore.data.map { prefs ->
        val highestUnlocked = (prefs[Keys.HIGHEST_UNLOCKED_LEVEL] ?: 1).coerceIn(1, LevelRepository.levels.size)
        val settings = GameSettings(
            tiltSensitivity = prefs[Keys.TILT_SENSITIVITY] ?: 1.2f,
            flatOffsetX = prefs[Keys.FLAT_OFFSET_X] ?: 0f,
            flatOffsetY = prefs[Keys.FLAT_OFFSET_Y] ?: 0f,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            shakeToRestart = prefs[Keys.SHAKE_TO_RESTART] ?: true,
            autoPause = prefs[Keys.AUTO_PAUSE] ?: true,
            keepScreenAwake = prefs[Keys.KEEP_SCREEN_AWAKE] ?: true,
            forceVirtualJoystick = prefs[Keys.FORCE_VIRTUAL_JOYSTICK] ?: false,
        )
        val progress = LevelRepository.levels.map { level ->
            LevelProgress(
                levelId = level.id,
                unlocked = level.id <= highestUnlocked,
                bestStars = prefs[Keys.starsKey(level.id)] ?: 0,
                bestTimeSeconds = prefs[Keys.bestTimeKey(level.id)],
            )
        }
        PersistedState(
            settings = settings,
            highestUnlockedLevel = highestUnlocked,
            levelProgress = progress,
        )
    }

    suspend fun updateSettings(transform: (GameSettings) -> GameSettings) {
        context.tiltQuestDataStore.edit { prefs ->
            val current = GameSettings(
                tiltSensitivity = prefs[Keys.TILT_SENSITIVITY] ?: 1.2f,
                flatOffsetX = prefs[Keys.FLAT_OFFSET_X] ?: 0f,
                flatOffsetY = prefs[Keys.FLAT_OFFSET_Y] ?: 0f,
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
                shakeToRestart = prefs[Keys.SHAKE_TO_RESTART] ?: true,
                autoPause = prefs[Keys.AUTO_PAUSE] ?: true,
                keepScreenAwake = prefs[Keys.KEEP_SCREEN_AWAKE] ?: true,
                forceVirtualJoystick = prefs[Keys.FORCE_VIRTUAL_JOYSTICK] ?: false,
            )
            val updated = transform(current)
            prefs[Keys.TILT_SENSITIVITY] = updated.tiltSensitivity
            prefs[Keys.FLAT_OFFSET_X] = updated.flatOffsetX
            prefs[Keys.FLAT_OFFSET_Y] = updated.flatOffsetY
            prefs[Keys.SOUND_ENABLED] = updated.soundEnabled
            prefs[Keys.HAPTICS_ENABLED] = updated.hapticsEnabled
            prefs[Keys.SHAKE_TO_RESTART] = updated.shakeToRestart
            prefs[Keys.AUTO_PAUSE] = updated.autoPause
            prefs[Keys.KEEP_SCREEN_AWAKE] = updated.keepScreenAwake
            prefs[Keys.FORCE_VIRTUAL_JOYSTICK] = updated.forceVirtualJoystick
        }
    }

    suspend fun recordLevelCompletion(
        levelId: Int,
        starsEarned: Int,
        completionTimeSeconds: Float,
    ): Boolean {
        var isNewBest = false
        context.tiltQuestDataStore.edit { prefs ->
            val prevStars = prefs[Keys.starsKey(levelId)] ?: 0
            if (starsEarned > prevStars) {
                prefs[Keys.starsKey(levelId)] = starsEarned
                isNewBest = true
            }
            val prevBestTime = prefs[Keys.bestTimeKey(levelId)]
            if (prevBestTime == null || completionTimeSeconds < prevBestTime) {
                prefs[Keys.bestTimeKey(levelId)] = completionTimeSeconds
                isNewBest = true
            }
            val currentUnlocked = prefs[Keys.HIGHEST_UNLOCKED_LEVEL] ?: 1
            val nextLevel = (levelId + 1).coerceAtMost(LevelRepository.levels.size)
            if (nextLevel > currentUnlocked) {
                prefs[Keys.HIGHEST_UNLOCKED_LEVEL] = nextLevel
            }
        }
        return isNewBest
    }

    suspend fun resetProgress() {
        context.tiltQuestDataStore.edit { prefs ->
            prefs[Keys.HIGHEST_UNLOCKED_LEVEL] = 1
            LevelRepository.levels.forEach { level ->
                prefs.remove(Keys.starsKey(level.id))
                prefs.remove(Keys.bestTimeKey(level.id))
            }
        }
    }
}
