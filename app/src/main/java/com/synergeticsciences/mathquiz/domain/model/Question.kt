package com.synergeticsciences.mathquiz.domain.model

data class Question(
    val id: Int,
    val operandA: Int,
    val operandB: Int,
    val operation: Operation,
    val correctAnswer: Double,
    val timeAllowedMs: Long,
    var userAnswer: Double? = null,
    var timeTakenMs: Long = 0,
    var isCorrect: Boolean = false
) {
    fun getQuestionText(): String {
        return "$operandA ${operation.symbol} $operandB = ?"
    }
    
    fun checkAnswer(answer: Double, tolerance: Double = 0.01): Boolean {
        return kotlin.math.abs(answer - correctAnswer) <= tolerance
    }
    
    fun formatCorrectAnswer(): String {
        return if (correctAnswer % 1.0 == 0.0) {
            correctAnswer.toInt().toString()
        } else {
            String.format("%.2f", correctAnswer)
        }
    }
    
    fun formatUserAnswer(): String {
        return userAnswer?.let {
            if (it % 1.0 == 0.0) {
                it.toInt().toString()
            } else {
                String.format("%.2f", it)
            }
        } ?: "No answer"
    }
}

