package com.synergeticsciences.mathquiz.domain.model

enum class Difficulty(
    val displayName: String,
    val operandRange: IntRange,
    val timePerQuestionSeconds: Int,
    val multiplicationMaxProduct: Int = 1000
) {
    EASY(
        displayName = "Easy",
        operandRange = 1..10,
        timePerQuestionSeconds = 20,
        multiplicationMaxProduct = 100
    ),
    NORMAL(
        displayName = "Normal",
        operandRange = 1..50,
        timePerQuestionSeconds = 15,
        multiplicationMaxProduct = 500
    ),
    HARD(
        displayName = "Hard",
        operandRange = 1..200,
        timePerQuestionSeconds = 10,
        multiplicationMaxProduct = 2000
    )
}

