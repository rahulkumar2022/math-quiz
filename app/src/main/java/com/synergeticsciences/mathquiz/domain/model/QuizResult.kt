package com.synergeticsciences.mathquiz.domain.model

data class QuizResult(
    val questions: List<Question>,
    val score: Int,
    val totalQuestions: Int,
    val totalTimeTakenMs: Long,
    val difficulty: Difficulty,
    val timestamp: Long = System.currentTimeMillis()
) {
    val accuracy: Float
        get() = if (totalQuestions > 0) (score.toFloat() / totalQuestions) * 100 else 0f
    
    val averageTimePerQuestion: Long
        get() = if (totalQuestions > 0) totalTimeTakenMs / totalQuestions else 0
        
    fun isPerfectScore(): Boolean = score == totalQuestions
}

