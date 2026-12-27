package com.example.sisabisa.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // Backend SisaBisa
    private const val BASE_URL = "http://10.0.2.2:3000/"

    // TheMealDB
    private const val MEAL_DB_URL =
        "https://www.themealdb.com/"

    val instance: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val mealDbInstance: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(MEAL_DB_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val authApi: AuthApi by lazy {
        instance.create(AuthApi::class.java)
    }

    val favoriteApi: FavoriteApi by lazy {
        instance.create(FavoriteApi::class.java)
    }

    val mealDbApi: MealDbApi by lazy {
        mealDbInstance.create(MealDbApi::class.java)
    }
}
