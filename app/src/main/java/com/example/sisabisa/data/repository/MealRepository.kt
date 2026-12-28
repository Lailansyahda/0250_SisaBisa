package com.example.sisabisa.data.repository

import com.example.sisabisa.data.api.MealDbApi
import com.example.sisabisa.data.model.Meal
import com.example.sisabisa.data.model.RecommendedMeal

class MealRepository(
    private val api: MealDbApi
) {

    private val ingredientTranslations = mapOf(
        "ayam" to "chicken",
        "daging ayam" to "chicken",
        "dada ayam" to "chicken breast",
        "paha ayam" to "chicken thigh",
        "sapi" to "beef",
        "daging sapi" to "beef",
        "daging kambing" to "lamb",
        "ikan" to "fish",
        "ikan salmon" to "salmon",
        "udang" to "prawns",
        "cumi" to "squid",

        "telur" to "egg",
        "telur ayam" to "egg",
        "susu" to "milk",
        "keju" to "cheese",
        "mentega" to "butter",
        "yogurt" to "yogurt",

        "bawang putih" to "garlic",
        "bawang merah" to "shallots",
        "bawang bombay" to "onion",
        "bawang" to "onion",
        "cabai" to "chili",
        "cabe" to "chili",
        "cabai merah" to "red chilli",
        "cabai rawit" to "bird's eye chili",
        "jahe" to "ginger",
        "kunyit" to "turmeric",
        "lengkuas" to "galangal",
        "serai" to "lemongrass",
        "daun bawang" to "spring onion",
        "seledri" to "celery",
        "ketumbar" to "coriander",
        "kemiri" to "candlenut",
        "merica" to "pepper",
        "lada" to "pepper",

        "kentang" to "potato",
        "wortel" to "carrot",
        "tomat" to "tomato",
        "kubis" to "cabbage",
        "kol" to "cabbage",
        "sawi" to "chinese cabbage",
        "bayam" to "spinach",
        "kangkung" to "water spinach",
        "brokoli" to "broccoli",
        "buncis" to "green beans",
        "kacang panjang" to "long beans",
        "terong" to "aubergine",
        "mentimun" to "cucumber",
        "timun" to "cucumber",
        "jagung" to "sweetcorn",
        "jamur" to "mushrooms",
        "paprika" to "pepper",
        "labu" to "pumpkin",

        "nasi" to "rice",
        "beras" to "rice",
        "tepung terigu" to "plain flour",
        "tepung" to "flour",
        "tepung maizena" to "cornstarch",
        "mie" to "noodles",
        "mi" to "noodles",
        "pasta" to "pasta",
        "roti" to "bread",
        "gula" to "sugar",
        "garam" to "salt",
        "kecap manis" to "soy sauce",
        "kecap asin" to "soy sauce",
        "saus tomat" to "tomato sauce",
        "minyak goreng" to "oil",
        "minyak zaitun" to "olive oil",

        "pisang" to "banana",
        "apel" to "apple",
        "jeruk" to "orange",
        "lemon" to "lemon",
        "alpukat" to "avocado",
        "nanas" to "pineapple"
    )

    private fun normalizeIngredient(name: String): String {
        return name.lowercase()
            .trim()
            .replace("_", " ")
            .replace("-", " ")
            .replace("'", "")
            .replace(Regex("[^a-z0-9 ]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun translateIngredient(name: String): String {
        val normalized = normalizeIngredient(name)
        return ingredientTranslations[normalized] ?: normalized
    }

    // Menyamakan bentuk tunggal, jamak, dan variasi nama bahan.
    private fun canonicalIngredient(name: String): String {
        val normalized = normalizeIngredient(name)

        return when (normalized) {
            "chicken breast",
            "chicken breasts",
            "chicken thigh",
            "chicken thighs" -> "chicken"

            "potatoes" -> "potato"
            "onions" -> "onion"
            "tomatoes" -> "tomato"
            "carrots" -> "carrot"
            "mushrooms" -> "mushroom"
            "prawns" -> "prawn"
            "noodles" -> "noodle"
            "shallots" -> "shallot"
            "peas" -> "pea"
            "eggs" -> "egg"
            "apples" -> "apple"
            "bananas" -> "banana"
            "oranges" -> "orange"
            "lemons" -> "lemon"

            else -> normalized
        }
    }

    // Membandingkan bahan berdasarkan nama bahan yang sudah dinormalisasi.
    private fun isIngredientMatch(
        available: String,
        recipeIngredient: String
    ): Boolean {
        val availableCanonical = canonicalIngredient(
            translateIngredient(available)
        )

        val recipeCanonical = canonicalIngredient(recipeIngredient)

        return availableCanonical.isNotBlank() &&
                availableCanonical == recipeCanonical
    }

    suspend fun searchMeals(keyword: String): List<Meal> {
        val response = api.searchMeals(keyword)

        if (!response.isSuccessful) {
            throw Exception(
                "Gagal mengambil resep: ${response.code()}"
            )
        }

        return response.body()?.meals.orEmpty()
    }

    suspend fun filterMealsByIngredient(
        ingredient: String
    ): List<Meal> {

        val translatedIngredient = translateIngredient(ingredient)

        val response = api.filterMealsByIngredient(
            translatedIngredient.replace(" ", "_")
        )

        if (!response.isSuccessful) {
            throw Exception(
                "Gagal mencari resep berdasarkan bahan: ${response.code()}"
            )
        }

        return response.body()?.meals.orEmpty()
    }

    suspend fun getRecommendedMeals(
        availableIngredients: List<String>
    ): List<RecommendedMeal> {

        // Mengambil bahan stok pengguna yang tidak kosong.
        val ingredients = availableIngredients
            .filter { it.isNotBlank() }
            .distinctBy {
                canonicalIngredient(translateIngredient(it))
            }

        if (ingredients.isEmpty()) {
            return emptyList()
        }

        // Mengambil kandidat resep berdasarkan bahan yang tersedia.
        val candidateMeals = mutableMapOf<String, Meal>()

        for (ingredient in ingredients) {
            val results = filterMealsByIngredient(ingredient)

            results.forEach { meal ->
                candidateMeals[meal.idMeal] = meal
            }
        }

        val recommendedMeals = mutableListOf<RecommendedMeal>()

        // Mengambil detail resep agar daftar bahan lengkap tersedia.
        for (candidate in candidateMeals.values.take(20)) {

            val detail = getMealDetail(candidate.idMeal)

            // Memisahkan nama bahan dari takarannya.
            // Format dari Meal.kt adalah: "Chicken Breast - 500g".
            val recipeIngredients = detail.getIngredientDetails()
                .map { ingredient ->
                    ingredient.substringBefore(" - ").trim()
                }
                .filter { it.isNotBlank() }
                .distinctBy {
                    canonicalIngredient(it)
                }

            if (recipeIngredients.isEmpty()) {
                continue
            }

            // Menghitung bahan resep yang tersedia di stok pengguna.
            val matchedRecipeIngredients = recipeIngredients.filter { recipeIngredient ->
                ingredients.any { available ->
                    isIngredientMatch(
                        available,
                        recipeIngredient
                    )
                }
            }

            // Menampilkan nama bahan stok pengguna yang cocok.
            val matchedIngredients = ingredients.filter { available ->
                matchedRecipeIngredients.any { recipeIngredient ->
                    isIngredientMatch(
                        available,
                        recipeIngredient
                    )
                }
            }

            // Menghitung persentase kecocokan bahan.
            if (matchedRecipeIngredients.isNotEmpty()) {

                val percentage = (
                        matchedRecipeIngredients.size.toDouble() /
                                recipeIngredients.size * 100
                        ).toInt().coerceIn(0, 100)

                recommendedMeals.add(
                    RecommendedMeal(
                        meal = detail,
                        matchPercentage = percentage,
                        matchedIngredients = matchedIngredients
                    )
                )
            }
        }

        return recommendedMeals.sortedByDescending {
            it.matchPercentage
        }
    }

    suspend fun getMealDetail(mealId: String): Meal {
        val response = api.getMealDetail(mealId)

        if (!response.isSuccessful) {
            throw Exception(
                "Gagal mengambil detail resep: ${response.code()}"
            )
        }

        return response.body()?.meals?.firstOrNull()
            ?: throw Exception("Detail resep tidak ditemukan")
    }

    suspend fun getRandomMeal(): Meal {
        val response = api.getRandomMeal()

        if (!response.isSuccessful) {
            throw Exception(
                "Gagal mengambil resep acak: ${response.code()}"
            )
        }

        return response.body()?.meals?.firstOrNull()
            ?: throw Exception("Resep tidak ditemukan")
    }
}
