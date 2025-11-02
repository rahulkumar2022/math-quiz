package com.synergeticsciences.mathquiz.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class QuestionTest {
    
    @Test
    fun `getQuestionText formats correctly for addition`() {
        val question = Question(
            id = 0,
            operandA = 5,
            operandB = 3,
            operation = Operation.ADDITION,
            correctAnswer = 8.0,
            timeAllowedMs = 15000
        )
        
        assertThat(question.getQuestionText()).isEqualTo("5 + 3 = ?")
    }
    
    @Test
    fun `getQuestionText formats correctly for division`() {
        val question = Question(
            id = 0,
            operandA = 20,
            operandB = 4,
            operation = Operation.DIVISION,
            correctAnswer = 5.0,
            timeAllowedMs = 15000
        )
        
        assertThat(question.getQuestionText()).isEqualTo("20 ÷ 4 = ?")
    }
    
    @Test
    fun `formatCorrectAnswer returns integer string for whole numbers`() {
        val question = Question(
            id = 0,
            operandA = 5,
            operandB = 3,
            operation = Operation.ADDITION,
            correctAnswer = 8.0,
            timeAllowedMs = 15000
        )
        
        assertThat(question.formatCorrectAnswer()).isEqualTo("8")
    }
    
    @Test
    fun `formatCorrectAnswer returns decimal string for decimal numbers`() {
        val question = Question(
            id = 0,
            operandA = 7,
            operandB = 3,
            operation = Operation.DIVISION,
            correctAnswer = 2.33,
            timeAllowedMs = 15000
        )
        
        assertThat(question.formatCorrectAnswer()).isEqualTo("2.33")
    }
    
    @Test
    fun `formatUserAnswer returns no answer for null`() {
        val question = Question(
            id = 0,
            operandA = 5,
            operandB = 3,
            operation = Operation.ADDITION,
            correctAnswer = 8.0,
            timeAllowedMs = 15000,
            userAnswer = null
        )
        
        assertThat(question.formatUserAnswer()).isEqualTo("No answer")
    }
    
    @Test
    fun `formatUserAnswer returns integer string for whole numbers`() {
        val question = Question(
            id = 0,
            operandA = 5,
            operandB = 3,
            operation = Operation.ADDITION,
            correctAnswer = 8.0,
            timeAllowedMs = 15000,
            userAnswer = 8.0
        )
        
        assertThat(question.formatUserAnswer()).isEqualTo("8")
    }
}

