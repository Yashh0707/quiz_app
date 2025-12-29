package com.example.quizapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.quizapp.ui.history.HistoryScreen
import com.example.quizapp.ui.home.HomeScreen
import com.example.quizapp.ui.level.LevelScreen
import com.example.quizapp.ui.quiz.QuizScreen
import com.example.quizapp.ui.result.ResultScreen
import com.example.quizapp.ui.splash.SplashScreen
import com.example.quizapp.ui.theme.QuizAppTheme
import com.example.quizapp.ui.topic.TopicScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuizAppTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.tertiary
                                )
                            )
                        )
                ) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = Color.Transparent
                    ) { innerPadding ->
                        QuizNavHost(modifier = Modifier.padding(innerPadding))
                    }
                }
            }
        }
    }
}

@Composable
fun QuizNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "splash",
        modifier = modifier
    ) {
        composable("splash") {
            SplashScreen(onAnimationFinished = {
                navController.navigate("home") { popUpTo("splash") { inclusive = true } }
            })
        }
        composable("home") {
            HomeScreen(
                onStartQuiz = { navController.navigate("topic") },
                onShowHistory = { navController.navigate("history") }
            )
        }
        composable("topic") {
            TopicScreen(
                onTopicSelected = { topic -> navController.navigate("level/$topic") },
                onRandomQuiz = { navController.navigate("level/random") }
            )
        }
        composable("level/{topic}", arguments = listOf(navArgument("topic") { type = NavType.StringType })) { backStackEntry ->
            val topic = backStackEntry.arguments?.getString("topic") ?: "random"
            LevelScreen(onLevelSelected = { difficulty ->
                navController.navigate("quiz/$topic/$difficulty")
            })
        }
        composable(
            "quiz/{topic}/{difficulty}",
            arguments = listOf(
                navArgument("topic") { type = NavType.StringType },
                navArgument("difficulty") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val topic = backStackEntry.arguments?.getString("topic") ?: "random"
            val difficulty = backStackEntry.arguments?.getString("difficulty") ?: "Easy"
            QuizScreen(
                topic = topic,
                difficulty = difficulty,
                onQuizFinished = { score, correct, incorrect, duration ->
                    navController.navigate("result/$score/$correct/$incorrect/$duration") {
                        popUpTo("home")
                    }
                }
            )
        }
        composable(
            "result/{score}/{correct}/{incorrect}/{duration}",
            arguments = listOf(
                navArgument("score") { type = NavType.IntType },
                navArgument("correct") { type = NavType.IntType },
                navArgument("incorrect") { type = NavType.IntType },
                navArgument("duration") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val score = backStackEntry.arguments?.getInt("score") ?: 0
            val correct = backStackEntry.arguments?.getInt("correct") ?: 0
            val incorrect = backStackEntry.arguments?.getInt("incorrect") ?: 0
            val duration = backStackEntry.arguments?.getLong("duration") ?: 0L
            ResultScreen(
                score = score,
                correctAnswers = correct,
                incorrectAnswers = incorrect,
                durationInMillis = duration,
                onRestartQuiz = { navController.navigate("home") { popUpTo("home") { inclusive = true } } }
            )
        }
        composable("history") {
            HistoryScreen(viewModel = viewModel())
        }
    }
}
