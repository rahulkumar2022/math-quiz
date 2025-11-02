package com.synergeticsciences.mathquiz.domain.generator

import com.synergeticsciences.mathquiz.domain.model.Difficulty
import com.synergeticsciences.mathquiz.domain.model.DivisionMode
import com.synergeticsciences.mathquiz.domain.model.Operation
import com.google.common.truth.Truth.assertThat
import org.junit.Before
import org.junit.Test

class QuestionGeneratorTest {
    
    private lateinit var questionGenerator: QuestionGenerator
    
    @Before
    fun setup() {
        questionGenerator = QuestionGenerator()
    }
    
    @Test
    fun `generateQuestions returns correct number of questions`() {
        val questions = questionGenerator.generateQuestions(
            count = 10,
            difficulty = Difficulty.NORMAL,
            enabledOperations = Operation.entries.toSet(),
            divisionMode = DivisionMode.INTEGER_ONLY,
            timePerQuestionSeconds = 15
        )
        
        assertThat(questions).hasSize(10)
    }
    
    @Test
    fun `generateQuestions assigns unique IDs`() {
        val questions = questionGenerator.generateQuestions(
            count = 10,
            difficulty = Difficulty.NORMAL,
            enabledOperations = Operation.entries.toSet(),
            divisionMode = DivisionMode.INTEGER_ONLY,
            timePerQuestionSeconds = 15
        )
        
        val ids = questions.map { it.id }
        assertThat(ids.distinct()).hasSize(10)
    }
    
    @Test
    fun `addition question generates correct answer`() {
        val questions = questionGenerator.generateQuestions(
            count = 20,
            difficulty = Difficulty.EASY,
            enabledOperations = setOf(Operation.ADDITION),
            divisionMode = DivisionMode.INTEGER_ONLY,
            timePerQuestionSeconds = 15
        )
        
        questions.forEach { question ->
            assertThat(question.operation).isEqualTo(Operation.ADDITION)
            val expected = (question.operandA + question.operandB).toDouble()
            assertThat(question.correctAnswer).isEqualTo(expected)
        }
    }
    
    @Test
    fun `subtraction question generates correct answer`() {
        val questions = questionGenerator.generateQuestions(
            count = 20,
            difficulty = Difficulty.EASY,
            enabledOperations = setOf(Operation.SUBTRACTION),
            divisionMode = DivisionMode.INTEGER_ONLY,
            timePerQuestionSeconds = 15
        )
        
        questions.forEach { question ->
            assertThat(question.operation).isEqualTo(Operation.SUBTRACTION)
            val expected = (question.operandA - question.operandB).toDouble()
            assertThat(question.correctAnswer).isEqualTo(expected)
            // Subtraction should produce non-negative results
            assertThat(question.correctAnswer).isAtLeast(0.0)
        }
    }
    
    @Test
    fun `multiplication question generates correct answer`() {
        val questions = questionGenerator.generateQuestions(
            count = 20,
            difficulty = Difficulty.EASY,
            enabledOperations = setOf(Operation.MULTIPLICATION),
            divisionMode = DivisionMode.INTEGER_ONLY,
            timePerQuestionSeconds = 15
        )
        
        questions.forEach { question ->
            assertThat(question.operation).isEqualTo(Operation.MULTIPLICATION)
            val expected = (question.operandA * question.operandB).toDouble()
            assertThat(question.correctAnswer).isEqualTo(expected)
        }
    }
    
    @Test
    fun `division integer mode generates exact integer results`() {
        val questions = questionGenerator.generateQuestions(
            count = 20,
            difficulty = Difficulty.NORMAL,
            enabledOperations = setOf(Operation.DIVISION),
            divisionMode = DivisionMode.INTEGER_ONLY,
            timePerQuestionSeconds = 15
        )
        
        questions.forEach { question ->
            assertThat(question.operation).isEqualTo(Operation.DIVISION)
            // Verify no remainder
            assertThat(question.correctAnswer % 1.0).isEqualTo(0.0)
            // Verify the answer is correct
            val expected = question.operandA.toDouble() / question.operandB.toDouble()
            assertThat(question.correctAnswer).isEqualTo(expected)
        }
    }
    
    @Test
    fun `division decimal mode allows decimal results`() {
        val questions = questionGenerator.generateQuestions(
            count = 20,
            difficulty = Difficulty.NORMAL,
            enabledOperations = setOf(Operation.DIVISION),
            divisionMode = DivisionMode.ALLOW_DECIMALS,
            timePerQuestionSeconds = 15
        )
        
        questions.forEach { question ->
            assertThat(question.operation).isEqualTo(Operation.DIVISION)
            val expected = question.operandA.toDouble() / question.operandB.toDouble()
            // Allow small tolerance due to rounding
            assertThat(question.correctAnswer).isWithin(0.01).of(expected)
        }
    }
    
    @Test
    fun `easy difficulty generates operands within range`() {
        val questions = questionGenerator.generateQuestions(
            count = 50,
            difficulty = Difficulty.EASY,
            enabledOperations = setOf(Operation.ADDITION, Operation.SUBTRACTION, Operation.MULTIPLICATION),
            divisionMode = DivisionMode.INTEGER_ONLY,
            timePerQuestionSeconds = 20
        )
        
        val range = Difficulty.EASY.operandRange
        questions.forEach { question ->
            assertThat(question.operandA).isIn(range)
            assertThat(question.operandB).isIn(range)
            assertThat(question.timeAllowedMs).isEqualTo(20_000L)
        }
    }
    
    @Test
    fun `hard difficulty generates operands within range`() {
        val questions = questionGenerator.generateQuestions(
            count = 50,
            difficulty = Difficulty.HARD,
            enabledOperations = setOf(Operation.ADDITION, Operation.SUBTRACTION, Operation.MULTIPLICATION),
            divisionMode = DivisionMode.INTEGER_ONLY,
            timePerQuestionSeconds = 10
        )
        
        val range = Difficulty.HARD.operandRange
        questions.forEach { question ->
            assertThat(question.operandA).isIn(range)
            assertThat(question.operandB).isIn(range)
            assertThat(question.timeAllowedMs).isEqualTo(10_000L)
        }
    }
    
    @Test
    fun `multiplication respects max product constraint`() {
        val questions = questionGenerator.generateQuestions(
            count = 50,
            difficulty = Difficulty.EASY,
            enabledOperations = setOf(Operation.MULTIPLICATION),
            divisionMode = DivisionMode.INTEGER_ONLY,
            timePerQuestionSeconds = 15
        )
        
        val maxProduct = Difficulty.EASY.multiplicationMaxProduct
        questions.forEach { question ->
            val product = question.operandA * question.operandB
            assertThat(product).isAtMost(maxProduct)
        }
    }
    
    @Test
    fun `checkAnswer returns true for correct answer`() {
        val questions = questionGenerator.generateQuestions(
            count = 1,
            difficulty = Difficulty.NORMAL,
            enabledOperations = setOf(Operation.ADDITION),
            divisionMode = DivisionMode.INTEGER_ONLY,
            timePerQuestionSeconds = 15
        )
        
        val question = questions.first()
        assertThat(question.checkAnswer(question.correctAnswer)).isTrue()
    }
    
    @Test
    fun `checkAnswer returns false for incorrect answer`() {
        val questions = questionGenerator.generateQuestions(
            count = 1,
            difficulty = Difficulty.NORMAL,
            enabledOperations = setOf(Operation.ADDITION),
            divisionMode = DivisionMode.INTEGER_ONLY,
            timePerQuestionSeconds = 15
        )
        
        val question = questions.first()
        assertThat(question.checkAnswer(question.correctAnswer + 1.0)).isFalse()
    }
    
    @Test
    fun `checkAnswer allows tolerance for decimal answers`() {
        val questions = questionGenerator.generateQuestions(
            count = 1,
            difficulty = Difficulty.NORMAL,
            enabledOperations = setOf(Operation.DIVISION),
            divisionMode = DivisionMode.ALLOW_DECIMALS,
            timePerQuestionSeconds = 15
        )
        
        val question = questions.first()
        // Answer within tolerance should be accepted
        assertThat(question.checkAnswer(question.correctAnswer + 0.005)).isTrue()
        assertThat(question.checkAnswer(question.correctAnswer - 0.005)).isTrue()
        // Answer outside tolerance should be rejected
        assertThat(question.checkAnswer(question.correctAnswer + 0.02)).isFalse()
    }
    
    @Test(expected = IllegalArgumentException::class)
    fun `generateQuestions throws exception when no operations enabled`() {
        questionGenerator.generateQuestions(
            count = 10,
            difficulty = Difficulty.NORMAL,
            enabledOperations = emptySet(),
            divisionMode = DivisionMode.INTEGER_ONLY,
            timePerQuestionSeconds = 15
        )
    }
    
    @Test
    fun `only enabled operations are generated`() {
        val enabledOps = setOf(Operation.ADDITION, Operation.MULTIPLICATION)
        val questions = questionGenerator.generateQuestions(
            count = 50,
            difficulty = Difficulty.NORMAL,
            enabledOperations = enabledOps,
            divisionMode = DivisionMode.INTEGER_ONLY,
            timePerQuestionSeconds = 15
        )
        
        questions.forEach { question ->
            assertThat(question.operation).isIn(enabledOps)
        }
    }
}

