package com.example.quizapp.data.history

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class QuizHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val topic: String,
    val difficulty: String,
    val score: Int,
    val correctAnswers: Int,
    val incorrectAnswers: Int,
    val durationInMillis: Long,
    val timestamp: Long = System.currentTimeMillis()
)
