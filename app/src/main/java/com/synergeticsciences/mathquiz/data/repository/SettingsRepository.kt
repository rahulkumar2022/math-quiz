package com.synergeticsciences.mathquiz.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.synergeticsciences.mathquiz.domain.model.AppTheme
import com.synergeticsciences.mathquiz.domain.model.Difficulty
import com.synergeticsciences.mathquiz.domain.model.DivisionMode
import com.synergeticsciences.mathquiz.domain.model.Operation
import com.synergeticsciences.mathquiz.domain.model.UserSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore
    
    private object PreferencesKeys {
        val DIFFICULTY = stringPreferencesKey("difficulty")
        val TIME_PER_QUESTION = intPreferencesKey("time_per_question")
        val ENABLED_OPERATIONS = stringSetPreferencesKey("enabled_operations")
        val DIVISION_MODE = stringPreferencesKey("division_mode")
        val THEME = stringPreferencesKey("theme")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val IS_FIRST_RUN = booleanPreferencesKey("is_first_run")
        val BEST_SCORE_EASY = intPreferencesKey("best_score_easy")
        val BEST_SCORE_NORMAL = intPreferencesKey("best_score_normal")
        val BEST_SCORE_HARD = intPreferencesKey("best_score_hard")
    }
    
    val userSettings: Flow<UserSettings> = dataStore.data.map { preferences ->
        UserSettings(
            difficulty = preferences[PreferencesKeys.DIFFICULTY]?.let { 
                Difficulty.valueOf(it) 
            } ?: Difficulty.NORMAL,
            timePerQuestionSeconds = preferences[PreferencesKeys.TIME_PER_QUESTION] 
                ?: Difficulty.NORMAL.timePerQuestionSeconds,
            enabledOperations = preferences[PreferencesKeys.ENABLED_OPERATIONS]?.mapNotNull { 
                Operation.valueOf(it) 
            }?.toSet() ?: Operation.entries.toSet(),
            divisionMode = preferences[PreferencesKeys.DIVISION_MODE]?.let { 
                DivisionMode.valueOf(it) 
            } ?: DivisionMode.INTEGER_ONLY,
            theme = preferences[PreferencesKeys.THEME]?.let { 
                AppTheme.valueOf(it) 
            } ?: AppTheme.DEFAULT,
            soundEnabled = preferences[PreferencesKeys.SOUND_ENABLED] ?: true,
            vibrationEnabled = preferences[PreferencesKeys.VIBRATION_ENABLED] ?: true,
            isFirstRun = preferences[PreferencesKeys.IS_FIRST_RUN] ?: true
        )
    }
    
    suspend fun updateDifficulty(difficulty: Difficulty) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.DIFFICULTY] = difficulty.name
            preferences[PreferencesKeys.TIME_PER_QUESTION] = difficulty.timePerQuestionSeconds
        }
    }
    
    suspend fun updateTimePerQuestion(seconds: Int) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.TIME_PER_QUESTION] = seconds
        }
    }
    
    suspend fun updateEnabledOperations(operations: Set<Operation>) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.ENABLED_OPERATIONS] = operations.map { it.name }.toSet()
        }
    }
    
    suspend fun updateDivisionMode(mode: DivisionMode) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.DIVISION_MODE] = mode.name
        }
    }
    
    suspend fun updateTheme(theme: AppTheme) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.THEME] = theme.name
        }
    }
    
    suspend fun updateSoundEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.SOUND_ENABLED] = enabled
        }
    }
    
    suspend fun updateVibrationEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.VIBRATION_ENABLED] = enabled
        }
    }
    
    suspend fun setFirstRunCompleted() {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.IS_FIRST_RUN] = false
        }
    }
    
    suspend fun updateBestScore(difficulty: Difficulty, score: Int) {
        val key = when (difficulty) {
            Difficulty.EASY -> PreferencesKeys.BEST_SCORE_EASY
            Difficulty.NORMAL -> PreferencesKeys.BEST_SCORE_NORMAL
            Difficulty.HARD -> PreferencesKeys.BEST_SCORE_HARD
        }
        
        dataStore.edit { preferences ->
            val currentBest = preferences[key] ?: 0
            if (score > currentBest) {
                preferences[key] = score
            }
        }
    }
    
    suspend fun getBestScore(difficulty: Difficulty): Int {
        val key = when (difficulty) {
            Difficulty.EASY -> PreferencesKeys.BEST_SCORE_EASY
            Difficulty.NORMAL -> PreferencesKeys.BEST_SCORE_NORMAL
            Difficulty.HARD -> PreferencesKeys.BEST_SCORE_HARD
        }
        
        var bestScore = 0
        dataStore.data.map { preferences ->
            bestScore = preferences[key] ?: 0
        }
        return bestScore
    }
    
    val bestScores: Flow<Map<Difficulty, Int>> = dataStore.data.map { preferences ->
        mapOf(
            Difficulty.EASY to (preferences[PreferencesKeys.BEST_SCORE_EASY] ?: 0),
            Difficulty.NORMAL to (preferences[PreferencesKeys.BEST_SCORE_NORMAL] ?: 0),
            Difficulty.HARD to (preferences[PreferencesKeys.BEST_SCORE_HARD] ?: 0)
        )
    }
}

