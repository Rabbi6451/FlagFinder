package com.example.flagguessing.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.flagguessing.data.MealApiService
import com.example.flagguessing.model.QuizCategory
import com.example.flagguessing.model.QuizState
import com.example.flagguessing.ui.components.AnswerOptionButton
import com.example.flagguessing.ui.components.CountryFlagImage
import com.example.flagguessing.ui.components.CountryMapImage
import com.example.flagguessing.ui.components.LifeIndicator
import com.example.flagguessing.ui.components.StreakBadge
import com.example.flagguessing.ui.components.TimerProgressBar

@Composable
fun QuizScreen(
    state: QuizState,
    onSelectOption: (String) -> Unit,
    onUse5050: () -> Unit,
    onWatchAdForLife: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val question = state.currentQuestion ?: return

    // Live MealDB API Food Image State
    var liveMealImage by remember(question.country) { mutableStateOf<String?>(null) }
    var liveMealName by remember(question.country) { mutableStateOf<String?>(null) }

    LaunchedEffect(question.country) {
        if (state.category == QuizCategory.FOOD_GUESS) {
            try {
                val demonym = getDemonym(question.country.name)
                val response = MealApiService.instance.getMealsByArea(demonym)
                val meal = response.meals?.randomOrNull()
                if (meal != null) {
                    liveMealImage = meal.strMealThumb
                    liveMealName = meal.strMeal
                }
            } catch (e: Exception) {
                // Fallback to local image/data
            }
        }
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Navigation & Stats Bar
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Question ${state.currentQuestionIndex + 1}/${state.totalQuestions}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Score: ${state.score}",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    LifeIndicator(currentLives = state.lives, maxLives = state.maxLives)
                }

                Spacer(modifier = Modifier.height(8.dp))
                StreakBadge(streak = state.streak, multiplier = state.streakMultiplier)
                Spacer(modifier = Modifier.height(8.dp))
                TimerProgressBar(secondsRemaining = state.timerSecondsRemaining, maxSeconds = state.maxTimerSeconds)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main Question Card (Dynamic Mode UI)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (state.category == QuizCategory.CAPITAL_GUESS)
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Mode 1: Capital Guess (Prominent & Bold Capital Card)
                    if (state.category == QuizCategory.CAPITAL_GUESS) {
                        Text(
                            text = "What is the country of this capital?",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = question.country.capital,
                            style = MaterialTheme.typography.headlineLarge,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.5.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center
                        )
                    } else {
                        Text(
                            text = question.promptText,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Mode Visuals (Flag, Live Food API Photo, Standalone Silhouette Map, or Clue)
                    when (state.category) {
                        QuizCategory.FLAG_GUESS -> {
                            CountryFlagImage(
                                country = question.country,
                                modifier = Modifier.size(width = 260.dp, height = 170.dp)
                            )
                        }
                        QuizCategory.MAP_OUTLINE_GUESS -> {
                            CountryMapImage(
                                country = question.country,
                                modifier = Modifier.size(width = 260.dp, height = 170.dp)
                            )
                        }
                        QuizCategory.FOOD_GUESS -> {
                            Box(
                                modifier = Modifier
                                    .size(width = 260.dp, height = 170.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = liveMealImage ?: question.imageResId,
                                    contentDescription = "Traditional Dish",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = liveMealName?.let { "Dish: $it" } ?: question.detailClue ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                        }
                        else -> {
                            question.imageResId?.let { resId ->
                                Box(
                                    modifier = Modifier
                                        .size(width = 260.dp, height = 170.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(id = resId),
                                        contentDescription = "Question Image",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.padding(8.dp).fillMaxSize()
                                    )
                                }
                            }
                        }
                    }

                    if (state.category != QuizCategory.CAPITAL_GUESS && state.category != QuizCategory.FOOD_GUESS) {
                        question.detailClue?.let { clue ->
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = clue,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 4 Answer Option Buttons
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                question.options.forEach { option ->
                    val isSelected = state.selectedOption == option
                    val isCorrect = option == question.correctAnswer
                    val isEliminated = state.eliminatedOptions.contains(option)

                    AnswerOptionButton(
                        optionText = option,
                        isSelected = isSelected,
                        isCorrectAnswer = isCorrect,
                        isAnswerRevealed = state.isAnswerRevealed,
                        isEliminated = isEliminated,
                        onSelect = { onSelectOption(option) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Lifeline Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = onUse5050,
                    enabled = !state.is5050UsedForCurrentQuestion && !state.isAnswerRevealed,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(imageVector = Icons.Default.Lightbulb, contentDescription = "50/50", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = if (state.hint5050Count > 0) "50/50 (${state.hint5050Count})" else "50/50 (-20 🪙)", fontWeight = FontWeight.Bold)
                }

                if (state.lives < state.maxLives) {
                    OutlinedButton(
                        onClick = onWatchAdForLife,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(imageVector = Icons.Default.MedicalServices, contentDescription = "Heart", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "+1 Heart (Ad)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

private fun getDemonym(countryName: String): String {
    return when (countryName.lowercase()) {
        "japan" -> "Japanese"
        "italy" -> "Italian"
        "france" -> "French"
        "india" -> "Indian"
        "china" -> "Chinese"
        "mexico" -> "Mexican"
        "egypt" -> "Egyptian"
        "united states", "usa" -> "American"
        "united kingdom", "uk" -> "British"
        "canada" -> "Canadian"
        "spain" -> "Spanish"
        "thailand" -> "Thai"
        else -> countryName
    }
}
