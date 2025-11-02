package com.synergeticsciences.mathquiz.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.synergeticsciences.mathquiz.data.repository.SettingsRepository
import com.synergeticsciences.mathquiz.domain.model.AppTheme
import com.synergeticsciences.mathquiz.domain.model.Difficulty
import com.synergeticsciences.mathquiz.domain.model.DivisionMode
import com.synergeticsciences.mathquiz.domain.model.Operation
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    
    val userSettings = settingsRepository.userSettings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )
    
    fun updateDifficulty(difficulty: Difficulty) {
        viewModelScope.launch {
            settingsRepository.updateDifficulty(difficulty)
        }
    }
    
    fun updateTimePerQuestion(seconds: Int) {
        viewModelScope.launch {
            settingsRepository.updateTimePerQuestion(seconds)
        }
    }
    
    fun toggleOperation(operation: Operation) {
        viewModelScope.launch {
            val currentSettings = userSettings.value ?: return@launch
            val newOperations = if (currentSettings.enabledOperations.contains(operation)) {
                currentSettings.enabledOperations - operation
            } else {
                currentSettings.enabledOperations + operation
            }
            
            // Ensure at least one operation is enabled
            if (newOperations.isNotEmpty()) {
                settingsRepository.updateEnabledOperations(newOperations)
            }
        }
    }
    
    fun updateDivisionMode(mode: DivisionMode) {
        viewModelScope.launch {
            settingsRepository.updateDivisionMode(mode)
        }
    }
    
    fun updateTheme(theme: AppTheme) {
        viewModelScope.launch {
            settingsRepository.updateTheme(theme)
        }
    }
    
    fun toggleSound() {
        viewModelScope.launch {
            val currentSettings = userSettings.value ?: return@launch
            settingsRepository.updateSoundEnabled(!currentSettings.soundEnabled)
        }
    }
    
    fun toggleVibration() {
        viewModelScope.launch {
            val currentSettings = userSettings.value ?: return@launch
            settingsRepository.updateVibrationEnabled(!currentSettings.vibrationEnabled)
        }
    }
}

