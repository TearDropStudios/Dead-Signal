package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.EndingType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gameDataStore by preferencesDataStore(name = "dead_signal_prefs")

data class PersistedMeta(
    val unlockedEndings: Set<EndingType> = emptySet(),
    val bestBatteryLeft: Float = 0f,
    val audioEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true
)

class GamePreferences(private val context: Context) {
    private object Keys {
        val UNLOCKED_ENDINGS = stringSetPreferencesKey("unlocked_endings")
        val BEST_BATTERY = floatPreferencesKey("best_battery_left")
        val AUDIO_ENABLED = booleanPreferencesKey("audio_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    }

    val metaFlow: Flow<PersistedMeta> = context.gameDataStore.data.map { prefs ->
        val rawEndings = prefs[Keys.UNLOCKED_ENDINGS] ?: emptySet()
        val parsed = rawEndings.mapNotNull { name ->
            runCatching { EndingType.valueOf(name) }.getOrNull()
        }.toSet()
        PersistedMeta(
            unlockedEndings = parsed,
            bestBatteryLeft = prefs[Keys.BEST_BATTERY] ?: 0f,
            audioEnabled = prefs[Keys.AUDIO_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true
        )
    }

    suspend fun recordEnding(ending: EndingType, batteryLeft: Float) {
        context.gameDataStore.edit { prefs ->
            val current = prefs[Keys.UNLOCKED_ENDINGS] ?: emptySet()
            prefs[Keys.UNLOCKED_ENDINGS] = current + ending.name
            val prevBest = prefs[Keys.BEST_BATTERY] ?: 0f
            if (ending.isVictory && batteryLeft > prevBest) {
                prefs[Keys.BEST_BATTERY] = batteryLeft
            }
        }
    }

    suspend fun setAudioEnabled(enabled: Boolean) {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.AUDIO_ENABLED] = enabled
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.HAPTICS_ENABLED] = enabled
        }
    }
}
