package com.synergeticsciences.mathquiz.domain.model

data class UserSettings(
    val difficulty: Difficulty = Difficulty.NORMAL,
    val timePerQuestionSeconds: Int = Difficulty.NORMAL.timePerQuestionSeconds,
    val enabledOperations: Set<Operation> = Operation.entries.toSet(),
    val divisionMode: DivisionMode = DivisionMode.INTEGER_ONLY,
    val theme: AppTheme = AppTheme.DEFAULT,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val isFirstRun: Boolean = true
)

