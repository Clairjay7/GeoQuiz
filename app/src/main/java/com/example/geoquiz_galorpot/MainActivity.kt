package com.example.geoquiz_galorpot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.geoquiz_galorpot.ui.theme.GEOQUIZGALORPOTTheme

sealed class Screen {
    data class Quiz(val cheatResult: Boolean? = null) : Screen()
    data class Cheat(val correctAnswer: Boolean) : Screen()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GEOQUIZGALORPOTTheme {
                var currentScreen by remember { mutableStateOf<Screen>(Screen.Quiz()) }
                // Hoist quiz state here so it survives navigation to Cheat and back
                var quizCurrentIndex by remember { mutableIntStateOf(0) }
                var quizAnswers by remember { mutableStateOf<Map<Int, Boolean?>>(emptyMap()) }
                var quizScore by remember { mutableIntStateOf(0) }
                var quizTotalAnswered by remember { mutableIntStateOf(0) }
                var quizShowResults by remember { mutableStateOf(false) }
                var quizCheatCount by remember { mutableIntStateOf(0) }
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    when (val screen = currentScreen) {
                        is Screen.Quiz -> QuizScreen(
                            modifier = Modifier.padding(innerPadding),
                            currentIndex = quizCurrentIndex,
                            onCurrentIndexChange = { quizCurrentIndex = it },
                            answers = quizAnswers,
                            onAnswersChange = { quizAnswers = it },
                            score = quizScore,
                            onScoreChange = { quizScore = it },
                            totalAnswered = quizTotalAnswered,
                            onTotalAnsweredChange = { quizTotalAnswered = it },
                            showResults = quizShowResults,
                            onShowResultsChange = { quizShowResults = it },
                            cheatCount = quizCheatCount,
                            cheatResultFromCheatScreen = screen.cheatResult,
                            onCheatResultConsumed = { currentScreen = Screen.Quiz(null) },
                            onCheatClick = { correctAnswer ->
                                currentScreen = Screen.Cheat(correctAnswer)
                            },
                            onQuizRestart = {
                                quizCurrentIndex = 0
                                quizAnswers = emptyMap()
                                quizScore = 0
                                quizTotalAnswered = 0
                                quizShowResults = false
                                quizCheatCount = 0
                            },
                            onQuizReview = {
                                quizShowResults = false
                                quizCurrentIndex = 0
                            }
                        )
                        is Screen.Cheat -> CheatScreen(
                            correctAnswer = screen.correctAnswer,
                            onBack = { didCheat ->
                                if (didCheat) quizCheatCount++
                                currentScreen = Screen.Quiz(cheatResult = didCheat)
                            }
                        )
                    }
                }
            }
        }
    }
}
