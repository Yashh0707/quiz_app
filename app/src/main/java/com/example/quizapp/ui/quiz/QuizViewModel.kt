package com.example.quizapp.ui.quiz

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.quizapp.data.Answer
import com.example.quizapp.data.Question
import com.example.quizapp.data.Quiz
import com.example.quizapp.data.history.QuizDatabase
import com.example.quizapp.data.history.QuizHistory
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class QuizViewModel(application: Application, private val topic: String, private val difficulty: String) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private val quizHistoryDao = QuizDatabase.getDatabase(application).quizHistoryDao()
    private var timerJob: Job? = null

    init {
        loadQuiz(topic, difficulty)
    }

    private fun startTimer(durationMillis: Long) {
        _uiState.update { it.copy(remainingTime = durationMillis) }
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            var timeLeft = durationMillis
            while (timeLeft > 0) {
                delay(1000)
                timeLeft -= 1000
                _uiState.update { it.copy(remainingTime = timeLeft) }
            }
            finishQuiz(true)
        }
    }

    fun submitAnswer(answer: Answer) {
        val currentState = _uiState.value
        val currentQuestion = currentState.quiz.questions[currentState.currentQuestionIndex]
        val isCorrect = currentQuestion.correctAnswerId == answer.id
        val newScore = if (isCorrect) currentState.score + 1 else currentState.score
        _uiState.value = currentState.copy(
            score = newScore,
            selectedAnswerId = answer.id
        )
    }

    fun nextQuestion() {
        finishQuiz(false)
    }

    private fun finishQuiz(isTimeout: Boolean) {
        val currentState = _uiState.value
        val nextIndex = currentState.currentQuestionIndex + 1
        if (!isTimeout && nextIndex < currentState.quiz.questions.size) {
            _uiState.value = currentState.copy(
                currentQuestionIndex = nextIndex,
                selectedAnswerId = null
            )
        } else {
            timerJob?.cancel()
            val correct = currentState.score
            val incorrect = currentState.quiz.questions.size - correct
            val duration = (uiState.value.totalTime - uiState.value.remainingTime)

            viewModelScope.launch {
                quizHistoryDao.insert(
                    QuizHistory(
                        topic = topic,
                        difficulty = difficulty,
                        score = currentState.score,
                        correctAnswers = correct,
                        incorrectAnswers = incorrect,
                        durationInMillis = duration
                    )
                )
            }
            _uiState.update { it.copy(isFinished = true, finalDuration = duration) }
        }
    }

    private fun loadQuiz(topic: String, difficulty: String) {
        val allQuestions = fullQuestionBank.shuffled()

        val questionsForTopic = if (topic == "random") {
            allQuestions
        } else {
            allQuestions.filter { it.topic == topic }
        }

        val (questionCount, durationMinutes) = when (difficulty) {
            "Easy" -> 10 to 5
            "Medium" -> 20 to 10
            "Hard" -> 30 to 15
            else -> 10 to 5
        }

        val finalQuestions = questionsForTopic.take(questionCount)
        val durationMillis = durationMinutes * 60 * 1000L

        val quiz = Quiz(
            id = "1",
            title = "$topic Quiz ($difficulty)",
            questions = finalQuestions
        )
        _uiState.value = QuizUiState(quiz = quiz, totalTime = durationMillis)
        startTimer(durationMillis)
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}

// Data models and question bank remain the same
val fullQuestionBank = listOf(
    // Android - Easy
    Question("1", "What layout is used for placing items in a grid?", listOf(Answer("1", "LinearLayout"), Answer("2", "FrameLayout"), Answer("3", "GridLayout"), Answer("4", "ConstraintLayout")), "3", "Android"),
    Question("2", "What file defines the UI of an Android app in XML?", listOf(Answer("1", "AndroidManifest.xml"), Answer("2", "build.gradle"), Answer("3", "layout.xml"), Answer("4", "styles.xml")), "3", "Android"),
    Question("3", "Which component is the entry point of an Android app?", listOf(Answer("1", "Service"), Answer("2", "Activity"), Answer("3", "BroadcastReceiver"), Answer("4", "ContentProvider")), "2", "Android"),
    Question("4", "What does APK stand for?", listOf(Answer("1", "Android Package Kit"), Answer("2", "Android Program Kit"), Answer("3", "Application Package"), Answer("4", "Android Packaging Kit")), "1", "Android"),
    Question("5", "What is the main purpose of an Intent?", listOf(Answer("1", "To draw graphics"), Answer("2", "To play media"), Answer("3", "To pass messages between components"), Answer("4", "To store data")), "3", "Android"),
    // ... (rest of the questions)
)

class QuizViewModelFactory(private val application: Application, private val topic: String, private val difficulty: String) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(QuizViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return QuizViewModel(application, topic, difficulty) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

data class QuizUiState(
    val quiz: Quiz = Quiz("", "", emptyList()),
    val currentQuestionIndex: Int = 0,
    val score: Int = 0,
    val selectedAnswerId: String? = null,
    val remainingTime: Long = 0L,
    val totalTime: Long = 0L,
    val isFinished: Boolean = false,
    val finalDuration: Long = 0L
)
