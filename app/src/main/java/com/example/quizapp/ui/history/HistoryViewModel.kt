package com.example.quizapp.ui.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.quizapp.data.history.QuizDatabase
import com.example.quizapp.data.history.QuizHistory
import kotlinx.coroutines.flow.Flow

class HistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val quizHistoryDao = QuizDatabase.getDatabase(application).quizHistoryDao()

    val history: Flow<List<QuizHistory>> = quizHistoryDao.getAll()
}
