package com.example.geoquiz_galorpot

data class QuizQuestion(
    val question: String,
    val answer: Boolean  // true = Tama, false = Mali
)

val quizQuestions = listOf(
    QuizQuestion("Politics is about how a country is run.", true),
    QuizQuestion("Leaders make rules for the people.", true),
    QuizQuestion("People vote in an election.", true),
    QuizQuestion("A king is chosen by voting.", false),
    QuizQuestion("Politics affects daily life.", true),
)
