package com.example.sisabisa.data.repository

import com.example.sisabisa.data.api.MealDbApi
import com.example.sisabisa.data.model.Meal

class MealRepository(
    private val api: MealDbApi
) {

    // Mencari resep berdasarkan nama
    suspend fun searchMeals(keyword: String): List<Meal> {
        val response = api.searchMeals(keyword)

        if (!response.isSuccessful) {
            throw Exception("Gagal mengambil resep: ${response.code()}")
        }

        return response.body()?.meals.orEmpty()
    }

    // Mengambil detail resep berdasarkan ID
    suspend fun getMealDetail(mealId: String): Meal {
        val response = api.getMealDetail(mealId)

        if (!response.isSuccessful) {
            throw Exception("Gagal mengambil detail resep: ${response.code()}")
        }

        return response.body()?.meals?.firstOrNull()
            ?: throw Exception("Detail resep tidak ditemukan")
    }

    // Mengambil resep secara acak
    suspend fun getRandomMeal(): Meal {
        val response = api.getRandomMeal()

        if (!response.isSuccessful) {
            throw Exception("Gagal mengambil resep acak: ${response.code()}")
        }

        return response.body()?.meals?.firstOrNull()
            ?: throw Exception("Resep tidak ditemukan")
    }
}
