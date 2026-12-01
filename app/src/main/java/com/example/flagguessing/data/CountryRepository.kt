package com.example.flagguessing.data

import android.content.Context
import com.example.flagguessing.R
import com.example.flagguessing.model.Country
import com.example.flagguessing.model.QuizCategory
import com.example.flagguessing.model.QuizQuestion

class CountryRepository(context: Context? = null) {

    private val loadedCountries: List<Country> = if (context != null) {
        val fromAssets = AssetDataLoader(context).loadCountriesFromAssets()
        fromAssets.ifEmpty { fallbackCountries }
    } else {
        fallbackCountries
    }

    fun getAllCountries(): List<Country> = loadedCountries

    fun getQuestionsForCategory(category: QuizCategory, count: Int = 10): List<QuizQuestion> {
        val pool = loadedCountries.shuffled()
        val totalToTake = if (count <= 0) pool.size else minOf(count, pool.size)
        val questions = mutableListOf<QuizQuestion>()

        for (i in 0 until totalToTake) {
            val target = pool[i]
            val wrongOptions = loadedCountries.filter { it.id != target.id }
                .shuffled()
                .take(3)
                .map { it.name }

            val correctAnswer = target.name
            val allOptions = (wrongOptions + correctAnswer).shuffled()

            val question = QuizQuestion(
                country = target,
                promptText = category.promptTitle,
                detailClue = getDetailClue(target, category),
                imageResId = getImageResId(target, category),
                correctAnswer = correctAnswer,
                options = allOptions
            )
            questions.add(question)
        }

        return questions
    }

    private fun getDetailClue(country: Country, category: QuizCategory): String? {
        return when (category) {
            QuizCategory.CAPITAL_GUESS -> "Capital: ${country.capital}"
            QuizCategory.FOOD_GUESS -> "${country.nationalFood}: ${country.foodHint}"
            QuizCategory.CLOTHES_GUESS -> "${country.traditionalClothes}: ${country.clothesHint}"
            QuizCategory.SPORT_GUESS -> "${country.popularSport}: ${country.sportHint}"
            else -> null
        }
    }

    private fun getImageResId(country: Country, category: QuizCategory): Int? {
        val code = country.id.lowercase().replace("-", "_")
        val cleanName = country.name.lowercase().replace(" ", "_").replace("-", "_")

        return when (category) {
            QuizCategory.FLAG_GUESS -> {
                getDrawableId(country.flagAssetName)
                    ?: getDrawableId("flag_$code")
                    ?: getDrawableId("ic_flag_$code")
                    ?: getDrawableId("ic_flag_$cleanName")
                    ?: R.drawable.ic_flag_japan
            }
            QuizCategory.MAP_OUTLINE_GUESS -> {
                getDrawableId(country.mapAssetName)
                    ?: getDrawableId("map_$code")
                    ?: getDrawableId("ic_map_$code")
                    ?: getDrawableId("ic_map_$cleanName")
                    ?: R.drawable.ic_map_japan
            }
            QuizCategory.FOOD_GUESS -> {
                getDrawableId("ic_food_$code")
                    ?: getDrawableId("ic_food_$cleanName")
                    ?: R.drawable.ic_food_japan
            }
            QuizCategory.CLOTHES_GUESS -> {
                getDrawableId("ic_clothes_$code")
                    ?: getDrawableId("ic_clothes_$cleanName")
                    ?: R.drawable.ic_clothes_japan
            }
            QuizCategory.SPORT_GUESS -> {
                getDrawableId("ic_sport_$code")
                    ?: getDrawableId("ic_sport_$cleanName")
                    ?: R.drawable.ic_sport_japan
            }
            QuizCategory.CAPITAL_GUESS -> null
        }
    }

    private fun getDrawableId(resourceName: String?): Int? {
        if (resourceName.isNullOrEmpty()) return null
        return try {
            val field = R.drawable::class.java.getField(resourceName)
            val id = field.getInt(null)
            if (id != 0) id else null
        } catch (e: Exception) {
            null
        }
    }

    companion object {
        private val fallbackCountries = listOf(
            Country(
                id = "jp", name = "Japan", continent = "Asia", capital = "Tokyo",
                flagAssetName = "ic_flag_japan", mapAssetName = "ic_map_japan",
                nationalFood = "Sushi & Ramen", foodHint = "Vinegared rice paired with fresh raw fish & savory noodle broth.",
                traditionalClothes = "Kimono", clothesHint = "Traditional T-shaped wrapped robe tied with a wide obi sash.",
                popularSport = "Sumo Wrestling", sportHint = "Ancient ritualistic full-contact wrestling in a circular ring."
            ),
            Country(
                id = "br", name = "Brazil", continent = "South America", capital = "Brasília",
                flagAssetName = "ic_flag_brazil", mapAssetName = "ic_map_brazil",
                nationalFood = "Feijoada", foodHint = "Hearty black bean stew slow-cooked with cuts of pork.",
                traditionalClothes = "Baiana Dress", clothesHint = "Flowing white cotton skirts & colorful beaded necklaces.",
                popularSport = "Football", sportHint = "Five World Cup championship titles."
            )
        )
    }
}
