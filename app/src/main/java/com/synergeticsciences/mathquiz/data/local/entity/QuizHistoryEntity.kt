package com.synergeticsciences.mathquiz.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.synergeticsciences.mathquiz.domain.model.Difficulty

@Entity(tableName = "quiz_history")
data class QuizHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val score: Int,
    val totalQuestions: Int,
    val accuracy: Float,
    val totalTimeTakenMs: Long,
    val difficulty: String,
    val timestamp: Long
) {
    fun toDifficultyEnum(): Difficulty {
        return Difficulty.valueOf(difficulty)
    }
}

