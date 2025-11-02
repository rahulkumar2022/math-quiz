package com.synergeticsciences.mathquiz.domain.generator

import com.synergeticsciences.mathquiz.domain.model.Difficulty
import com.synergeticsciences.mathquiz.domain.model.DivisionMode
import com.synergeticsciences.mathquiz.domain.model.Operation
import com.synergeticsciences.mathquiz.domain.model.Question
import kotlin.random.Random

class QuestionGenerator {
    
    fun generateQuestions(
        count: Int = 10,
        difficulty: Difficulty,
        enabledOperations: Set<Operation>,
        divisionMode: DivisionMode,
        timePerQuestionSeconds: Int
    ): List<Question> {
        if (enabledOperations.isEmpty()) {
            throw IllegalArgumentException("At least one operation must be enabled")
        }
        
        val questions = mutableListOf<Question>()
        val operationsList = enabledOperations.toList()
        
        for (i in 0 until count) {
            val operation = operationsList.random()
            val question = generateQuestion(
                id = i,
                operation = operation,
                difficulty = difficulty,
                divisionMode = divisionMode,
                timePerQuestionSeconds = timePerQuestionSeconds
            )
            questions.add(question)
        }
        
        return questions
    }
    
    private fun generateQuestion(
        id: Int,
        operation: Operation,
        difficulty: Difficulty,
        divisionMode: DivisionMode,
        timePerQuestionSeconds: Int
    ): Question {
        return when (operation) {
            Operation.ADDITION -> generateAddition(id, difficulty, timePerQuestionSeconds)
            Operation.SUBTRACTION -> generateSubtraction(id, difficulty, timePerQuestionSeconds)
            Operation.MULTIPLICATION -> generateMultiplication(id, difficulty, timePerQuestionSeconds)
            Operation.DIVISION -> generateDivision(id, difficulty, divisionMode, timePerQuestionSeconds)
        }
    }
    
    private fun generateAddition(
        id: Int,
        difficulty: Difficulty,
        timePerQuestionSeconds: Int
    ): Question {
        val range = difficulty.operandRange
        val operandA = Random.nextInt(range.first, range.last + 1)
        val operandB = Random.nextInt(range.first, range.last + 1)
        val correctAnswer = (operandA + operandB).toDouble()
        
        return Question(
            id = id,
            operandA = operandA,
            operandB = operandB,
            operation = Operation.ADDITION,
            correctAnswer = correctAnswer,
            timeAllowedMs = timePerQuestionSeconds * 1000L
        )
    }
    
    private fun generateSubtraction(
        id: Int,
        difficulty: Difficulty,
        timePerQuestionSeconds: Int
    ): Question {
        val range = difficulty.operandRange
        // Ensure result is positive
        val operandA = Random.nextInt(range.first, range.last + 1)
        val operandB = Random.nextInt(range.first, minOf(operandA + 1, range.last + 1))
        val correctAnswer = (operandA - operandB).toDouble()
        
        return Question(
            id = id,
            operandA = operandA,
            operandB = operandB,
            operation = Operation.SUBTRACTION,
            correctAnswer = correctAnswer,
            timeAllowedMs = timePerQuestionSeconds * 1000L
        )
    }
    
    private fun generateMultiplication(
        id: Int,
        difficulty: Difficulty,
        timePerQuestionSeconds: Int
    ): Question {
        val range = difficulty.operandRange
        val maxProduct = difficulty.multiplicationMaxProduct
        
        // Generate operands that don't result in overly large products
        var operandA: Int
        var operandB: Int
        
        do {
            operandA = Random.nextInt(range.first, range.last + 1)
            // Limit operandB to keep product reasonable
            val maxB = minOf(range.last, maxProduct / operandA)
            operandB = if (maxB >= range.first) {
                Random.nextInt(range.first, maxB + 1)
            } else {
                range.first
            }
        } while (operandA * operandB > maxProduct)
        
        val correctAnswer = (operandA * operandB).toDouble()
        
        return Question(
            id = id,
            operandA = operandA,
            operandB = operandB,
            operation = Operation.MULTIPLICATION,
            correctAnswer = correctAnswer,
            timeAllowedMs = timePerQuestionSeconds * 1000L
        )
    }
    
    private fun generateDivision(
        id: Int,
        difficulty: Difficulty,
        divisionMode: DivisionMode,
        timePerQuestionSeconds: Int
    ): Question {
        val range = difficulty.operandRange
        
        return when (divisionMode) {
            DivisionMode.INTEGER_ONLY -> {
                // Generate quotient and divisor, then compute dividend
                val quotient = Random.nextInt(range.first, range.last + 1)
                val divisor = Random.nextInt(range.first, range.last + 1)
                val dividend = quotient * divisor
                
                Question(
                    id = id,
                    operandA = dividend,
                    operandB = divisor,
                    operation = Operation.DIVISION,
                    correctAnswer = quotient.toDouble(),
                    timeAllowedMs = timePerQuestionSeconds * 1000L
                )
            }
            DivisionMode.ALLOW_DECIMALS -> {
                val dividend = Random.nextInt(range.first, range.last + 1)
                val divisor = Random.nextInt(range.first, range.last + 1)
                val result = dividend.toDouble() / divisor.toDouble()
                // Round to 2 decimal places
                val correctAnswer = Math.round(result * 100.0) / 100.0
                
                Question(
                    id = id,
                    operandA = dividend,
                    operandB = divisor,
                    operation = Operation.DIVISION,
                    correctAnswer = correctAnswer,
                    timeAllowedMs = timePerQuestionSeconds * 1000L
                )
            }
        }
    }
}

