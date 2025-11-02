package com.synergeticsciences.mathquiz.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class QuizResultTest {
    
    private fun createMockQuestions(correctCount: Int, totalCount: Int): List<Question> {
        return (0 until totalCount).map { index ->
            Question(
                id = index,
                operandA = 5,
                operandB = 3,
                operation = Operation.ADDITION,
                correctAnswer = 8.0,
                timeAllowedMs = 15000,
                userAnswer = if (index < correctCount) 8.0 else 7.0,
                timeTakenMs = 5000,
                isCorrect = index < correctCount
            )
        }
    }
    
    @Test
    fun `accuracy is calculated correctly`() {
        val questions = createMockQuestions(correctCount = 7, totalCount = 10)
        val result = QuizResult(
            questions = questions,
            score = 7,
            totalQuestions = 10,
            totalTimeTakenMs = 50000,
            difficulty = Difficulty.NORMAL
        )
        
        assertThat(result.accuracy).isWithin(0.1f).of(70f)
    }
    
    @Test
    fun `accuracy is 100 percent for perfect score`() {
        val questions = createMockQuestions(correctCount = 10, totalCount = 10)
        val result = QuizResult(
            questions = questions,
            score = 10,
            totalQuestions = 10,
            totalTimeTakenMs = 50000,
            difficulty = Difficulty.NORMAL
        )
        
        assertThat(result.accuracy).isEqualTo(100f)
    }
    
    @Test
    fun `accuracy is 0 percent for zero score`() {
        val questions = createMockQuestions(correctCount = 0, totalCount = 10)
        val result = QuizResult(
            questions = questions,
            score = 0,
            totalQuestions = 10,
            totalTimeTakenMs = 50000,
            difficulty = Difficulty.NORMAL
        )
        
        assertThat(result.accuracy).isEqualTo(0f)
    }
    
    @Test
    fun `averageTimePerQuestion is calculated correctly`() {
        val questions = createMockQuestions(correctCount = 7, totalCount = 10)
        val result = QuizResult(
            questions = questions,
            score = 7,
            totalQuestions = 10,
            totalTimeTakenMs = 100000,
            difficulty = Difficulty.NORMAL
        )
        
        assertThat(result.averageTimePerQuestion).isEqualTo(10000L)
    }
    
    @Test
    fun `isPerfectScore returns true for perfect score`() {
        val questions = createMockQuestions(correctCount = 10, totalCount = 10)
        val result = QuizResult(
            questions = questions,
            score = 10,
            totalQuestions = 10,
            totalTimeTakenMs = 50000,
            difficulty = Difficulty.NORMAL
        )
        
        assertThat(result.isPerfectScore()).isTrue()
    }
    
    @Test
    fun `isPerfectScore returns false for non-perfect score`() {
        val questions = createMockQuestions(correctCount = 9, totalCount = 10)
        val result = QuizResult(
            questions = questions,
            score = 9,
            totalQuestions = 10,
            totalTimeTakenMs = 50000,
            difficulty = Difficulty.NORMAL
        )
        
        assertThat(result.isPerfectScore()).isFalse()
    }
}

