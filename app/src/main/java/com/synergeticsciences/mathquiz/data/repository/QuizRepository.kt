package com.synergeticsciences.mathquiz.data.repository

import com.synergeticsciences.mathquiz.data.local.dao.QuizHistoryDao
import com.synergeticsciences.mathquiz.data.local.entity.QuizHistoryEntity
import com.synergeticsciences.mathquiz.domain.model.QuizResult
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuizRepository @Inject constructor(
    private val quizHistoryDao: QuizHistoryDao
) {
    
    suspend fun saveQuizResult(result: QuizResult) {
        val entity = QuizHistoryEntity(
            score = result.score,
            totalQuestions = result.totalQuestions,
            accuracy = result.accuracy,
            totalTimeTakenMs = result.totalTimeTakenMs,
            difficulty = result.difficulty.name,
            timestamp = result.timestamp
        )
        quizHistoryDao.insertQuizHistory(entity)
    }
    
    fun getRecentHistory(limit: Int = 10): Flow<List<QuizHistoryEntity>> {
        return quizHistoryDao.getRecentHistory(limit)
    }
    
    fun getTopScores(): Flow<List<QuizHistoryEntity>> {
        return quizHistoryDao.getTopScores()
    }
    
    suspend fun getBestScoreForDifficulty(difficulty: String): QuizHistoryEntity? {
        return quizHistoryDao.getBestScoreForDifficulty(difficulty)
    }
    
    suspend fun clearHistory() {
        quizHistoryDao.clearHistory()
    }
}

