package com.example.geoquiz_galorpot

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val buttonBlack = Color.Black
private val buttonWhite = Color.White

@Composable
fun QuizScreen(
    modifier: Modifier = Modifier,
    currentIndex: Int = 0,
    onCurrentIndexChange: (Int) -> Unit = {},
    answers: Map<Int, Boolean?> = emptyMap(),
    onAnswersChange: (Map<Int, Boolean?>) -> Unit = {},
    score: Int = 0,
    onScoreChange: (Int) -> Unit = {},
    totalAnswered: Int = 0,
    onTotalAnsweredChange: (Int) -> Unit = {},
    showResults: Boolean = false,
    onShowResultsChange: (Boolean) -> Unit = {},
    cheatCount: Int = 0,
    cheatResultFromCheatScreen: Boolean? = null,
    onCheatResultConsumed: () -> Unit = {},
    onCheatClick: (correctAnswer: Boolean) -> Unit = {},
    onQuizRestart: () -> Unit = {},
    onQuizReview: () -> Unit = {}
) {
    var didCheatOnCurrentQuestion by remember { mutableStateOf(false) }

    val questions = quizQuestions
    val question = questions[currentIndex]
    val hasAnswered = answers[currentIndex] != null
    val selectedAnswer = answers[currentIndex]
    val isCorrect = selectedAnswer != null && selectedAnswer == question.answer

    // Reset cheat status when question changes
    LaunchedEffect(currentIndex) {
        didCheatOnCurrentQuestion = false
    }

    // Apply cheat result when returning from cheat screen
    LaunchedEffect(cheatResultFromCheatScreen) {
        if (cheatResultFromCheatScreen != null) {
            didCheatOnCurrentQuestion = cheatResultFromCheatScreen
            onCheatResultConsumed()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Score at tanong (text) – tanong ay pwedeng i-tap para mag-auto next pag may sagot na
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Score: $score / $totalAnswered",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Question ${currentIndex + 1} of ${questions.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = question.question,
                style = MaterialTheme.typography.titleLarge,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (currentIndex < questions.size - 1) {
                            onCurrentIndexChange(currentIndex + 1)
                        } else if (answers.size == questions.size) {
                            onShowResultsChange(true)
                        }
                    }
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Tama / Mali feedback (lumalabas lang pag may sagot na); special message kung nag-cheat
            AnimatedVisibility(visible = hasAnswered, enter = fadeIn()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = when {
                                didCheatOnCurrentQuestion -> Color(0xFF424242)
                                isCorrect -> Color(0xFF2E7D32)
                                else -> Color(0xFFC62828)
                            },
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when {
                            didCheatOnCurrentQuestion -> "You cheated!"
                            isCorrect -> "Correct!"
                            else -> "Wrong!"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            // Cheat button (before answering only)
            if (!hasAnswered) {
                Button(
                    onClick = { onCheatClick(question.answer) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = buttonWhite, contentColor = buttonBlack),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("CHEAT", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            // True / False buttons (naka-disable pag may sagot na) – black and white
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
            ) {
                Button(
                    onClick = {
                        if (!hasAnswered) {
                            onTotalAnsweredChange(totalAnswered + 1)
                            if (question.answer) onScoreChange(score + 1)
                            val newAnswers = answers + (currentIndex to true)
                            onAnswersChange(newAnswers)
                            if (newAnswers.size == questions.size && currentIndex == questions.size - 1) {
                                onShowResultsChange(true)
                            }
                        }
                    },
                    enabled = !hasAnswered,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = buttonBlack,
                        contentColor = buttonWhite,
                        disabledContainerColor = Color(0xFFE0E0E0),
                        disabledContentColor = Color(0xFF9E9E9E)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("TRUE", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = {
                        if (!hasAnswered) {
                            onTotalAnsweredChange(totalAnswered + 1)
                            if (!question.answer) onScoreChange(score + 1)
                            val newAnswers = answers + (currentIndex to false)
                            onAnswersChange(newAnswers)
                            if (newAnswers.size == questions.size && currentIndex == questions.size - 1) {
                                onShowResultsChange(true)
                            }
                        }
                    },
                    enabled = !hasAnswered,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = buttonBlack,
                        contentColor = buttonWhite,
                        disabledContainerColor = Color(0xFFE0E0E0),
                        disabledContentColor = Color(0xFF9E9E9E)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("FALSE", fontWeight = FontWeight.Bold)
                }
            }

            // Previous and Next buttons – laging visible para makabalik o mag-next anytime
            AnimatedVisibility(visible = true, enter = fadeIn()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = {
                            if (currentIndex > 0) {
                                onCurrentIndexChange(currentIndex - 1)
                            }
                        },
                        enabled = currentIndex > 0,
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = buttonWhite,
                            contentColor = buttonBlack,
                            disabledContainerColor = Color(0xFFEEEEEE),
                            disabledContentColor = Color(0xFF9E9E9E)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("‹", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("PREVIOUS", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                    Button(
                        onClick = {
                            if (currentIndex < questions.size - 1) {
                                onCurrentIndexChange(currentIndex + 1)
                            } else {
                                if (answers.size == questions.size) {
                                    onShowResultsChange(true)
                                }
                            }
                        },
                        enabled = currentIndex < questions.size - 1 || answers.size == questions.size,
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = buttonWhite,
                            contentColor = buttonBlack,
                            disabledContainerColor = Color(0xFFEEEEEE),
                            disabledContentColor = Color(0xFF9E9E9E)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                if (currentIndex < questions.size - 1) "NEXT" else "VIEW RESULTS",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("›", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Results screen
    if (showResults) {
        ResultsScreen(
            score = score,
            totalQuestions = questions.size,
            cheatCount = cheatCount,
            onRestart = onQuizRestart,
            onReview = onQuizReview
        )
    }
}

@Composable
fun ResultsScreen(
    score: Int,
    totalQuestions: Int,
    cheatCount: Int = 0,
    onRestart: () -> Unit,
    onReview: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E1E1E))
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                text = "Quiz Complete!",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = Color(0xFF212121),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${(score * 100 / totalQuestions)}%",
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            
            if (cheatCount > 0) {
                Text(
                    text = "Times cheated: $cheatCount",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = onReview,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("REVIEW ANSWERS", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            
            Button(
                onClick = onRestart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("RESTART QUIZ", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun CheatScreen(
    correctAnswer: Boolean,
    onBack: (didCheat: Boolean) -> Unit
) {
    var answerRevealed by remember { mutableStateOf(false) }

    BackHandler { onBack(answerRevealed) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E1E1E))
            .padding(24.dp)
    ) {
        Text(
            text = "Cheating is wrong. Using this screen to see the answer is considered cheating.",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp)
        )
        
        Button(
            onClick = { answerRevealed = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black, contentColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("SHOW ANSWER", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        
        AnimatedVisibility(visible = answerRevealed, enter = fadeIn()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .background(Color(0xFF2D2D2D), RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "The answer is: ${if (correctAnswer) "True" else "False"}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        Button(
            onClick = { onBack(answerRevealed) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("BACK TO QUIZ", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}
