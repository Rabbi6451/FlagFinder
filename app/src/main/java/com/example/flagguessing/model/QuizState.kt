package com.example.flagguessing.model

data class QuizQuestion(
    val country: Country,
    val promptText: String,
    val detailClue: String? = null,
    val imageResId: Int? = null,
    val correctAnswer: String,
    val options: List<String>
)

data class QuizState(
    val category: QuizCategory = QuizCategory.FLAG_GUESS,
    val currentQuestionIndex: Int = 0,
    val totalQuestions: Int = 10,
    val selectedQuestionCount: Int = 10,
    val currentQuestion: QuizQuestion? = null,
    val selectedOption: String? = null,
    val isAnswerRevealed: Boolean = false,
    val isCorrect: Boolean? = null,
    val timerSecondsRemaining: Int = 15,
    val maxTimerSeconds: Int = 15,
    val score: Int = 0,
    val lives: Int = 3,
    val maxLives: Int = 3,
    val streak: Int = 0,
    val streakMultiplier: Float = 1.0f,
    val coinsEarnedThisRound: Int = 0,
    val totalCoins: Int = 100,
    val hint5050Count: Int = 3,
    val eliminatedOptions: List<String> = emptyList(),
    val is5050UsedForCurrentQuestion: Boolean = false,
    val isQuizOver: Boolean = false,
    val highScoreForCategory: Int = 0,
    val isNewHighScore: Boolean = false
)
