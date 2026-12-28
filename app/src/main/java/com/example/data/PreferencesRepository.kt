package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CarePhase
import com.example.model.DifficultyLevel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "march_tactical_prefs")

data class UserPreferences(
    val darkMode: Boolean = true,
    val defaultPhase: CarePhase = CarePhase.TFC,
    val defaultDifficulty: DifficultyLevel = DifficultyLevel.INTERMEDIATE
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val DEFAULT_PHASE = stringPreferencesKey("default_phase")
        val DEFAULT_DIFFICULTY = stringPreferencesKey("default_difficulty")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val darkMode = prefs[Keys.DARK_MODE] ?: true
        val phaseName = prefs[Keys.DEFAULT_PHASE] ?: CarePhase.TFC.name
        val diffName = prefs[Keys.DEFAULT_DIFFICULTY] ?: DifficultyLevel.INTERMEDIATE.name

        UserPreferences(
            darkMode = darkMode,
            defaultPhase = runCatching { CarePhase.valueOf(phaseName) }.getOrDefault(CarePhase.TFC),
            defaultDifficulty = runCatching { DifficultyLevel.valueOf(diffName) }.getOrDefault(DifficultyLevel.INTERMEDIATE)
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setDefaultPhase(phase: CarePhase) {
        context.dataStore.edit { it[Keys.DEFAULT_PHASE] = phase.name }
    }

    suspend fun setDefaultDifficulty(difficulty: DifficultyLevel) {
        context.dataStore.edit { it[Keys.DEFAULT_DIFFICULTY] = difficulty.name }
    }
}
