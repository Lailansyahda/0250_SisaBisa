package com.example.sisabisa.data.model

data class RecommendedMeal(
    val meal: Meal,
    val matchPercentage: Int,
    val matchedIngredients: List<String>
)
