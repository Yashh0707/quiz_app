package com.example.quizapp.data.history

import androidx.room.Entity

@Entity(primaryKeys = ["topic", "difficulty"])
data class FastestRecord(
    val topic: String,
    val difficulty: String,
    val durationInMillis: Long,
    val score: Int
)
