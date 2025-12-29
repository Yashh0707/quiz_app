package com.example.quizapp.ui.quiz

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.quizapp.data.Answer
import com.example.quizapp.ui.common.GlassmorphismCard
import com.example.quizapp.ui.theme.CorrectAnswer
import com.example.quizapp.ui.theme.IncorrectAnswer
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    topic: String,
    difficulty: String,
    onQuizFinished: (Int, Int, Int, Long) -> Unit,
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val viewModel: QuizViewModel = viewModel(factory = QuizViewModelFactory(application, topic, difficulty))

    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isFinished) {
        if (uiState.isFinished) {
            onQuizFinished(
                uiState.score,
                uiState.score,
                uiState.quiz.questions.size - uiState.score,
                uiState.finalDuration
            )
        }
    }

    if (uiState.quiz.questions.isEmpty()) {
        // Show a loading indicator or an empty state
        return
    }
    val question = uiState.quiz.questions[uiState.currentQuestionIndex]
    var selectedAnswer by remember { mutableStateOf<Answer?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.quiz.title, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = "Question ${uiState.currentQuestionIndex + 1} of ${uiState.quiz.questions.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
                Text(
                    text = formatDuration(uiState.remainingTime),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
            GlassmorphismCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = question.text,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                }
            }

            question.answers.forEach { answer ->
                val isSelected = selectedAnswer == answer
                val hasSubmitted = uiState.selectedAnswerId != null
                val isCorrect = hasSubmitted && answer.id == question.correctAnswerId
                val isIncorrect = hasSubmitted && isSelected && answer.id != question.correctAnswerId

                val cardColors = when {
                    isCorrect -> CardDefaults.cardColors(containerColor = CorrectAnswer.copy(alpha = 0.5f))
                    isIncorrect -> CardDefaults.cardColors(containerColor = IncorrectAnswer.copy(alpha = 0.5f))
                    else -> CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.2f))
                }

                GlassmorphismCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = isSelected,
                            onClick = { if (!hasSubmitted) selectedAnswer = answer },
                            enabled = !hasSubmitted
                        ),
                    colors = cardColors
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { if (!hasSubmitted) selectedAnswer = answer },
                            enabled = !hasSubmitted,
                            colors = RadioButtonDefaults.colors(selectedColor = Color.White, unselectedColor = Color.White)
                        )
                        Text(text = answer.text, color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.selectedAnswerId == null) {
                Button(
                    onClick = { selectedAnswer?.let { viewModel.submitAnswer(it) } },
                    enabled = selectedAnswer != null,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.3f))
                ) {
                    Text("Submit", color = Color.White)
                }
            } else {
                Button(
                    onClick = { viewModel.nextQuestion() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.3f))
                ) {
                    Text("Next", color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Score: ${uiState.score}",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
        }
    }
}

private fun formatDuration(millis: Long): String {
    val minutes = TimeUnit.MILLISECONDS.toMinutes(millis)
    val seconds = TimeUnit.MILLISECONDS.toSeconds(millis) % 60
    return String.format("%02d:%02d", minutes, seconds)
}
