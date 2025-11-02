package com.synergeticsciences.mathquiz.presentation.quiz

import android.content.Context
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.synergeticsciences.mathquiz.R
import com.synergeticsciences.mathquiz.data.repository.QuizRepository
import com.synergeticsciences.mathquiz.data.repository.SettingsRepository
import com.synergeticsciences.mathquiz.domain.generator.QuestionGenerator
import com.synergeticsciences.mathquiz.domain.model.Question
import com.synergeticsciences.mathquiz.domain.model.QuizResult
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuizViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val questionGenerator: QuestionGenerator,
    private val settingsRepository: SettingsRepository,
    private val quizRepository: QuizRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()
    
    private var timerJob: Job? = null
    private var questionStartTime: Long = 0
    private var roundStartTime: Long = 0
    
    private var correctMediaPlayer: MediaPlayer? = null
    private var incorrectMediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    
    init {
        initializeSoundEffects()
        initializeVibrator()
    }
    
    private fun initializeSoundEffects() {
        try {
            correctMediaPlayer = MediaPlayer.create(context, R.raw.correct)
            incorrectMediaPlayer = MediaPlayer.create(context, R.raw.incorrect)
        } catch (e: Exception) {
            // Sound files might not exist yet, handle gracefully
        }
    }
    
    private fun initializeVibrator() {
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }
    
    fun startQuiz() {
        viewModelScope.launch {
            val settings = settingsRepository.userSettings.first()
            
            val questions = questionGenerator.generateQuestions(
                count = 10,
                difficulty = settings.difficulty,
                enabledOperations = settings.enabledOperations,
                divisionMode = settings.divisionMode,
                timePerQuestionSeconds = settings.timePerQuestionSeconds
            )
            
            roundStartTime = System.currentTimeMillis()
            
            _uiState.update {
                it.copy(
                    questions = questions,
                    currentQuestionIndex = 0,
                    currentQuestion = questions.firstOrNull(),
                    remainingTimeMs = questions.firstOrNull()?.timeAllowedMs ?: 0,
                    score = 0,
                    isPaused = false,
                    isRoundOver = false,
                    totalTimeTakenMs = 0,
                    userInput = "",
                    showFeedback = false
                )
            }
            
            startTimer()
        }
    }
    
    private fun startTimer() {
        questionStartTime = System.currentTimeMillis()
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            val currentQuestion = _uiState.value.currentQuestion ?: return@launch
            var remainingTime = currentQuestion.timeAllowedMs
            
            while (remainingTime > 0 && !_uiState.value.isPaused && !_uiState.value.isRoundOver) {
                delay(50) // Update every 50ms for smooth animation
                remainingTime -= 50
                _uiState.update { it.copy(remainingTimeMs = remainingTime.coerceAtLeast(0)) }
            }
            
            if (remainingTime <= 0 && !_uiState.value.isPaused && !_uiState.value.isRoundOver) {
                submitAnswer("") // Auto-submit as incorrect
            }
        }
    }
    
    fun updateUserInput(input: String) {
        _uiState.update { it.copy(userInput = input) }
    }
    
    fun submitAnswer(answer: String = _uiState.value.userInput) {
        timerJob?.cancel()
        
        val currentQuestion = _uiState.value.currentQuestion ?: return
        val timeTaken = System.currentTimeMillis() - questionStartTime
        
        val userAnswerValue = answer.toDoubleOrNull()
        val isCorrect = userAnswerValue?.let { currentQuestion.checkAnswer(it) } ?: false
        
        // Update question with user's answer
        currentQuestion.userAnswer = userAnswerValue
        currentQuestion.timeTakenMs = timeTaken
        currentQuestion.isCorrect = isCorrect
        
        // Play feedback
        playFeedback(isCorrect)
        
        // Update score
        val newScore = if (isCorrect) _uiState.value.score + 1 else _uiState.value.score
        
        _uiState.update {
            it.copy(
                score = newScore,
                showFeedback = true,
                lastAnswerCorrect = isCorrect,
                totalTimeTakenMs = it.totalTimeTakenMs + timeTaken
            )
        }
        
        // Wait for feedback animation, then move to next question
        viewModelScope.launch {
            delay(800)
            _uiState.update { it.copy(showFeedback = false) }
            delay(200)
            moveToNextQuestion()
        }
    }
    
    fun skipQuestion() {
        submitAnswer("") // Treat as incorrect
    }
    
    private fun moveToNextQuestion() {
        val nextIndex = _uiState.value.currentQuestionIndex + 1
        
        if (nextIndex >= _uiState.value.questions.size) {
            endQuiz()
        } else {
            val nextQuestion = _uiState.value.questions[nextIndex]
            _uiState.update {
                it.copy(
                    currentQuestionIndex = nextIndex,
                    currentQuestion = nextQuestion,
                    remainingTimeMs = nextQuestion.timeAllowedMs,
                    userInput = ""
                )
            }
            startTimer()
        }
    }
    
    private fun endQuiz() {
        timerJob?.cancel()
        
        val totalTime = System.currentTimeMillis() - roundStartTime
        
        _uiState.update {
            it.copy(
                isRoundOver = true,
                totalTimeTakenMs = totalTime
            )
        }
        
        // Save results
        viewModelScope.launch {
            val settings = settingsRepository.userSettings.first()
            val result = QuizResult(
                questions = _uiState.value.questions,
                score = _uiState.value.score,
                totalQuestions = _uiState.value.questions.size,
                totalTimeTakenMs = totalTime,
                difficulty = settings.difficulty
            )
            
            quizRepository.saveQuizResult(result)
            settingsRepository.updateBestScore(settings.difficulty, result.score)
        }
    }
    
    fun pauseQuiz() {
        timerJob?.cancel()
        _uiState.update { it.copy(isPaused = true) }
    }
    
    fun resumeQuiz() {
        _uiState.update { it.copy(isPaused = false) }
        startTimer()
    }
    
    private fun playFeedback(isCorrect: Boolean) {
        viewModelScope.launch {
            val settings = settingsRepository.userSettings.first()
            
            if (settings.soundEnabled) {
                try {
                    val player = if (isCorrect) correctMediaPlayer else incorrectMediaPlayer
                    player?.let {
                        if (it.isPlaying) it.seekTo(0)
                        it.start()
                    }
                } catch (e: Exception) {
                    // Handle sound playback errors gracefully
                }
            }
            
            if (settings.vibrationEnabled) {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        val duration = if (isCorrect) 50L else 200L
                        vibrator?.vibrate(
                            VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE)
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator?.vibrate(if (isCorrect) 50L else 200L)
                    }
                } catch (e: Exception) {
                    // Handle vibration errors gracefully
                }
            }
        }
    }
    
    fun resetQuiz() {
        timerJob?.cancel()
        _uiState.update { QuizUiState() }
    }
    
    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        correctMediaPlayer?.release()
        incorrectMediaPlayer?.release()
    }
}

