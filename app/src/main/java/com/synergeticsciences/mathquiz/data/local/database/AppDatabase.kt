package com.synergeticsciences.mathquiz.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.synergeticsciences.mathquiz.data.local.dao.QuizHistoryDao
import com.synergeticsciences.mathquiz.data.local.entity.QuizHistoryEntity

@Database(
    entities = [QuizHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun quizHistoryDao(): QuizHistoryDao
}

