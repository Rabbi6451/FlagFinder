package com.example.flagguessing.data

import android.content.Context
import android.content.SharedPreferences
import com.example.flagguessing.model.QuizCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class UserPreferencesRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("flag_guessing_prefs", Context.MODE_PRIVATE)

    private val _totalCoins = MutableStateFlow(prefs.getInt(KEY_TOTAL_COINS, 100))
    val totalCoinsFlow: StateFlow<Int> = _totalCoins.asStateFlow()

    private val _hint5050Count = MutableStateFlow(prefs.getInt(KEY_HINT_5050_COUNT, 3))
    val hint5050CountFlow: StateFlow<Int> = _hint5050Count.asStateFlow()

    fun getHighScore(category: QuizCategory): Int {
        return prefs.getInt(highScoreKey(category), 0)
    }

    fun saveHighScore(category: QuizCategory, newScore: Int): Boolean {
        val currentHigh = getHighScore(category)
        if (newScore > currentHigh) {
            prefs.edit().putInt(highScoreKey(category), newScore).apply()
            return true
        }
        return false
    }

    fun addCoins(amount: Int) {
        val newTotal = _totalCoins.value + amount
        prefs.edit().putInt(KEY_TOTAL_COINS, newTotal).apply()
        _totalCoins.value = newTotal
    }

    fun deductCoins(amount: Int): Boolean {
        if (_totalCoins.value >= amount) {
            val newTotal = _totalCoins.value - amount
            prefs.edit().putInt(KEY_TOTAL_COINS, newTotal).apply()
            _totalCoins.value = newTotal
            return true
        }
        return false
    }

    fun use5050Hint(): Boolean {
        if (_hint5050Count.value > 0) {
            val newCount = _hint5050Count.value - 1
            prefs.edit().putInt(KEY_HINT_5050_COUNT, newCount).apply()
            _hint5050Count.value = newCount
            return true
        }
        return false
    }

    fun add5050Hints(amount: Int) {
        val newCount = _hint5050Count.value + amount
        prefs.edit().putInt(KEY_HINT_5050_COUNT, newCount).apply()
        _hint5050Count.value = newCount
    }

    companion object {
        private const val KEY_TOTAL_COINS = "key_total_coins"
        private const val KEY_HINT_5050_COUNT = "key_hint_5050_count"

        private fun highScoreKey(category: QuizCategory): String {
            return "key_high_score_${category.id}"
        }
    }
}
