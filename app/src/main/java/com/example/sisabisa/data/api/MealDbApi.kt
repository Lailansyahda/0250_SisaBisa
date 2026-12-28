package com.example.sisabisa.data.api

import com.example.sisabisa.data.model.MealResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface MealDbApi {

    // Mencari resep berdasarkan nama
    @GET("api/json/v1/1/search.php")
    suspend fun searchMeals(
        @Query("s") search: String
    ): Response<MealResponse>

    // Mencari resep berdasarkan bahan makanan
    @GET("api/json/v1/1/filter.php")
    suspend fun filterMealsByIngredient(
        @Query("i") ingredient: String
    ): Response<MealResponse>

    // Mengambil detail resep berdasarkan ID
    @GET("api/json/v1/1/lookup.php")
    suspend fun getMealDetail(
        @Query("i") mealId: String
    ): Response<MealResponse>

    // Mengambil resep secara acak
    @GET("api/json/v1/1/random.php")
    suspend fun getRandomMeal(): Response<MealResponse>
}
