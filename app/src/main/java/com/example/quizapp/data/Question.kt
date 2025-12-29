package com.example.quizapp.data

data class Question(
    val id: String,
    val text: String,
    val answers: List<Answer>,
    val correctAnswerId: String,
    val topic: String
)
