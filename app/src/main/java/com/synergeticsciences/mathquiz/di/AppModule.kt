package com.synergeticsciences.mathquiz.di

import android.content.Context
import androidx.room.Room
import com.synergeticsciences.mathquiz.data.local.database.AppDatabase
import com.synergeticsciences.mathquiz.domain.generator.QuestionGenerator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    
    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "math_quiz_database"
        ).build()
    }
    
    @Provides
    @Singleton
    fun provideQuizHistoryDao(database: AppDatabase) = database.quizHistoryDao()
    
    @Provides
    @Singleton
    fun provideQuestionGenerator(): QuestionGenerator {
        return QuestionGenerator()
    }
}

