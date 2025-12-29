package com.example.quizapp.data

data class Quiz(
    val id: String,
    val title: String,
    val questions: List<Question>
)
