package com.synergeticsciences.mathquiz.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.synergeticsciences.mathquiz.data.repository.QuizRepository
import com.synergeticsciences.mathquiz.data.repository.SettingsRepository
import com.synergeticsciences.mathquiz.domain.model.Difficulty
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val quizRepository: QuizRepository
) : ViewModel() {
    
    val userSettings = settingsRepository.userSettings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )
    
    val bestScores = settingsRepository.bestScores.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = mapOf(
            Difficulty.EASY to 0,
            Difficulty.NORMAL to 0,
            Difficulty.HARD to 0
        )
    )
    
    val recentHistory = quizRepository.getRecentHistory(5).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
    
    fun completeOnboarding() {
        viewModelScope.launch {
            settingsRepository.setFirstRunCompleted()
        }
    }
}

