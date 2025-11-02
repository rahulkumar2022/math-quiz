package com.synergeticsciences.mathquiz.presentation.quiz

import com.synergeticsciences.mathquiz.domain.model.Question

data class QuizUiState(
    val questions: List<Question> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val currentQuestion: Question? = null,
    val remainingTimeMs: Long = 0,
    val score: Int = 0,
    val isPaused: Boolean = false,
    val isRoundOver: Boolean = false,
    val totalTimeTakenMs: Long = 0,
    val userInput: String = "",
    val showFeedback: Boolean = false,
    val lastAnswerCorrect: Boolean = false
) {
    val progress: Float
        get() = if (questions.isNotEmpty()) (currentQuestionIndex + 1) / questions.size.toFloat() else 0f
    
    val questionNumber: String
        get() = "${currentQuestionIndex + 1}/${questions.size}"
}

