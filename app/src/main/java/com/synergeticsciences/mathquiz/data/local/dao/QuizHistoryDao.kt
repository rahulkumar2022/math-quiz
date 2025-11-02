package com.synergeticsciences.mathquiz.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.synergeticsciences.mathquiz.data.local.entity.QuizHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizHistoryDao {
    
    @Insert
    suspend fun insertQuizHistory(history: QuizHistoryEntity)
    
    @Query("SELECT * FROM quiz_history ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentHistory(limit: Int = 10): Flow<List<QuizHistoryEntity>>
    
    @Query("SELECT * FROM quiz_history WHERE difficulty = :difficulty ORDER BY score DESC LIMIT 1")
    suspend fun getBestScoreForDifficulty(difficulty: String): QuizHistoryEntity?
    
    @Query("SELECT * FROM quiz_history ORDER BY score DESC LIMIT 5")
    fun getTopScores(): Flow<List<QuizHistoryEntity>>
    
    @Query("DELETE FROM quiz_history")
    suspend fun clearHistory()
}

