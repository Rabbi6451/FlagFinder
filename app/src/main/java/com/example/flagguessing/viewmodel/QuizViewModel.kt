package com.example.flagguessing.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.flagguessing.data.CountryRepository
import com.example.flagguessing.data.UserPreferencesRepository
import com.example.flagguessing.model.QuizCategory
import com.example.flagguessing.model.QuizQuestion
import com.example.flagguessing.model.QuizState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class QuizViewModel(application: Application) : AndroidViewModel(application) {

    private val countryRepository = CountryRepository(application)
    private val preferencesRepository = UserPreferencesRepository(application)

    private val _uiState = MutableStateFlow(QuizState())
    val uiState: StateFlow<QuizState> = _uiState.asStateFlow()

    private var questions: List<QuizQuestion> = emptyList()
    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            preferencesRepository.totalCoinsFlow.collect { totalCoins ->
                _uiState.update { it.copy(totalCoins = totalCoins) }
            }
        }
        viewModelScope.launch {
            preferencesRepository.hint5050CountFlow.collect { count ->
                _uiState.update { it.copy(hint5050Count = count) }
            }
        }
    }

    fun setQuestionCount(count: Int) {
        _uiState.update { it.copy(selectedQuestionCount = count) }
    }

    fun startQuiz(category: QuizCategory, count: Int = _uiState.value.selectedQuestionCount) {
        val totalAvailable = countryRepository.getAllCountries().size
        val actualCount = if (count <= 0) totalAvailable else minOf(count, totalAvailable)
        questions = countryRepository.getQuestionsForCategory(category, count = actualCount)
        val highScore = preferencesRepository.getHighScore(category)

        _uiState.update {
            QuizState(
                category = category,
                currentQuestionIndex = 0,
                totalQuestions = questions.size,
                selectedQuestionCount = count,
                currentQuestion = questions.getOrNull(0),
                score = 0,
                lives = 3,
                streak = 0,
                streakMultiplier = 1.0f,
                coinsEarnedThisRound = 0,
                totalCoins = preferencesRepository.totalCoinsFlow.value,
                hint5050Count = preferencesRepository.hint5050CountFlow.value,
                highScoreForCategory = highScore,
                isQuizOver = false
            )
        }
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(timerSecondsRemaining = it.maxTimerSeconds) }
        timerJob = viewModelScope.launch {
            while (_uiState.value.timerSecondsRemaining > 0 && !_uiState.value.isAnswerRevealed) {
                delay(1000L)
                _uiState.update { state ->
                    val nextTime = state.timerSecondsRemaining - 1
                    state.copy(timerSecondsRemaining = nextTime)
                }
            }
            if (_uiState.value.timerSecondsRemaining <= 0 && !_uiState.value.isAnswerRevealed) {
                onTimerExpired()
            }
        }
    }

    fun selectOption(selectedAnswer: String) {
        val currentState = _uiState.value
        if (currentState.isAnswerRevealed || currentState.isQuizOver) return

        timerJob?.cancel()
        val currentQuestion = currentState.currentQuestion ?: return
        val isCorrect = selectedAnswer == currentQuestion.correctAnswer

        if (isCorrect) {
            val newStreak = currentState.streak + 1
            val multiplier = when {
                newStreak >= 5 -> 3.0f
                newStreak >= 3 -> 2.0f
                newStreak >= 2 -> 1.5f
                else -> 1.0f
            }
            val timeBonus = currentState.timerSecondsRemaining * 10
            val questionScore = ((100 * multiplier) + timeBonus).toInt()
            val newScore = currentState.score + questionScore
            val newCoins = currentState.coinsEarnedThisRound + 10

            _uiState.update {
                it.copy(
                    selectedOption = selectedAnswer,
                    isAnswerRevealed = true,
                    isCorrect = true,
                    score = newScore,
                    streak = newStreak,
                    streakMultiplier = multiplier,
                    coinsEarnedThisRound = newCoins
                )
            }
        } else {
            val newLives = currentState.lives - 1
            preferencesRepository.recordMistake(currentQuestion.country.id, currentState.category.id)
            _uiState.update {
                it.copy(
                    selectedOption = selectedAnswer,
                    isAnswerRevealed = true,
                    isCorrect = false,
                    streak = 0,
                    streakMultiplier = 1.0f,
                    lives = newLives
                )
            }
        }

        scheduleNextQuestionOrFinish()
    }

    private fun onTimerExpired() {
        val currentState = _uiState.value
        if (currentState.isAnswerRevealed || currentState.isQuizOver) return

        val currentQuestion = currentState.currentQuestion
        if (currentQuestion != null) {
            preferencesRepository.recordMistake(currentQuestion.country.id, currentState.category.id)
        }

        val newLives = currentState.lives - 1
        _uiState.update {
            it.copy(
                selectedOption = null,
                isAnswerRevealed = true,
                isCorrect = false,
                streak = 0,
                streakMultiplier = 1.0f,
                lives = newLives
            )
        }
        scheduleNextQuestionOrFinish()
    }

    private fun scheduleNextQuestionOrFinish() {
        viewModelScope.launch {
            delay(1500L)
            val currentState = _uiState.value
            if (currentState.lives <= 0 || currentState.currentQuestionIndex >= questions.size - 1) {
                finishQuiz()
            } else {
                val nextIndex = currentState.currentQuestionIndex + 1
                _uiState.update {
                    it.copy(
                        currentQuestionIndex = nextIndex,
                        currentQuestion = questions.getOrNull(nextIndex),
                        selectedOption = null,
                        isAnswerRevealed = false,
                        isCorrect = null,
                        eliminatedOptions = emptyList(),
                        is5050UsedForCurrentQuestion = false
                    )
                }
                startTimer()
            }
        }
    }

    fun use5050Lifeline() {
        val currentState = _uiState.value
        if (currentState.is5050UsedForCurrentQuestion || currentState.isAnswerRevealed) return

        val hasFreeHint = currentState.hint5050Count > 0
        val canBuyHint = currentState.totalCoins >= 20

        if (!hasFreeHint && !canBuyHint) return

        if (hasFreeHint) {
            viewModelScope.launch { preferencesRepository.use5050Hint() }
        } else {
            viewModelScope.launch { preferencesRepository.deductCoins(20) }
        }

        val currentQuestion = currentState.currentQuestion ?: return
        val wrongOptions = currentQuestion.options.filter { it != currentQuestion.correctAnswer }
        val eliminated = wrongOptions.shuffled().take(2)

        _uiState.update {
            it.copy(
                eliminatedOptions = eliminated,
                is5050UsedForCurrentQuestion = true
            )
        }
    }

    private fun finishQuiz() {
        timerJob?.cancel()
        val finalState = _uiState.value
        val category = finalState.category
        val finalScore = finalState.score
        val coinsEarned = finalState.coinsEarnedThisRound

        viewModelScope.launch {
            if (coinsEarned > 0) {
                preferencesRepository.addCoins(coinsEarned)
            }
            val isNewHigh = preferencesRepository.saveHighScore(category, finalScore)
            val updatedHighScore = preferencesRepository.getHighScore(category)

            _uiState.update {
                it.copy(
                    isQuizOver = true,
                    isNewHighScore = isNewHigh,
                    highScoreForCategory = updatedHighScore
                )
            }

            if (isNewHigh) {
                onLaunchInAppReviewPlaceholder()
            }
            onTriggerInterstitialAdPlaceholder()
        }
    }

    fun onWatchRewardedAdForExtraLife() {
        val currentLives = _uiState.value.lives
        if (currentLives < _uiState.value.maxLives) {
            _uiState.update { it.copy(lives = currentLives + 1) }
            if (_uiState.value.isQuizOver && currentLives + 1 > 0) {
                _uiState.update { it.copy(isQuizOver = false) }
                startTimer()
            }
        }
    }

    fun onWatchRewardedAdForBonusCoins() {
        viewModelScope.launch {
            preferencesRepository.addCoins(50)
        }
    }

    fun onTriggerInterstitialAdPlaceholder() {}
    fun onLaunchInAppReviewPlaceholder() {}

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
