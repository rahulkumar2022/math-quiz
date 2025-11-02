package com.synergeticsciences.mathquiz.domain.model

enum class Operation(val symbol: String, val displayName: String) {
    ADDITION("+", "Addition"),
    SUBTRACTION("-", "Subtraction"),
    MULTIPLICATION("×", "Multiplication"),
    DIVISION("÷", "Division");
    
    companion object {
        fun fromSymbol(symbol: String): Operation? {
            return entries.find { it.symbol == symbol }
        }
    }
}

