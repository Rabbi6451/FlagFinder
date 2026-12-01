package com.example.flagguessing.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.ui.graphics.vector.ImageVector

enum class QuizCategory(
    val id: String,
    val title: String,
    val description: String,
    val promptTitle: String,
    val icon: ImageVector
) {
    FLAG_GUESS(
        id = "flag_guess",
        title = "Flag Master",
        description = "Identify the country from its national flag image.",
        promptTitle = "Which country owns this flag?",
        icon = Icons.Default.Flag
    ),
    CAPITAL_GUESS(
        id = "capital_guess",
        title = "Capital Clash",
        description = "Match the country to its official capital city.",
        promptTitle = "Identify the country with this capital city:",
        icon = Icons.Default.LocationCity
    ),
    MAP_OUTLINE_GUESS(
        id = "map_outline_guess",
        title = "Map Outline",
        description = "Recognize the country from its geographical map shape.",
        promptTitle = "Which country has this map silhouette?",
        icon = Icons.Default.Map
    ),
    FOOD_GUESS(
        id = "food_guess",
        title = "Traditional Dishes",
        description = "Guess the country based on famous culinary dishes & clues.",
        promptTitle = "Which country is famous for this national dish?",
        icon = Icons.Default.Restaurant
    ),
    CLOTHES_GUESS(
        id = "clothes_guess",
        title = "Cultural Attire",
        description = "Match iconic traditional clothing & garments to the country.",
        promptTitle = "Which country wears this traditional attire?",
        icon = Icons.Default.Checkroom
    ),
    SPORT_GUESS(
        id = "sport_guess",
        title = "National Sports",
        description = "Test your knowledge on traditional and national sports.",
        promptTitle = "Which country is renowned for this national sport?",
        icon = Icons.Default.SportsSoccer
    );

    companion object {
        fun fromId(id: String): QuizCategory {
            return entries.find { it.id == id } ?: FLAG_GUESS
        }
    }
}
