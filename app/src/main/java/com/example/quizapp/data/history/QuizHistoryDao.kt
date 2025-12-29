package com.example.quizapp.data.history

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizHistoryDao {
    @Insert
    suspend fun insert(quizHistory: QuizHistory)

    @Query("SELECT * FROM QuizHistory ORDER BY timestamp DESC")
    fun getAll(): Flow<List<QuizHistory>>
}
