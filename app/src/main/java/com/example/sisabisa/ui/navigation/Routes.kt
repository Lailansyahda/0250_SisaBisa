package com.example.sisabisa.ui.navigation

object Routes {
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val STOCK = "stock"
    const val EXPIRY = "expiry"
    const val RECIPES = "recipes"
    const val RECIPE_SEARCH = "recipe_search"
    const val RECIPE_DETAIL = "recipe_detail/{recipeId}"
    const val FAVORITES = "favorites"
    const val SHOPPING = "shopping"

    fun recipeDetail(id: String): String {
        return "recipe_detail/$id"
    }
}
