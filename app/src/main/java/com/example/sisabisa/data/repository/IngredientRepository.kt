package com.example.sisabisa.data.repository

import com.example.sisabisa.data.api.IngredientApi
import com.example.sisabisa.data.api.IngredientRequest
import com.example.sisabisa.data.api.RetrofitClient

class IngredientRepository {

    private val api = RetrofitClient.instance.create(IngredientApi::class.java)

    suspend fun getIngredients(token: String) =
        api.getIngredients("Bearer $token")

    suspend fun createIngredient(
        token: String,
        request: IngredientRequest
    ) = api.createIngredient("Bearer $token", request)

    suspend fun updateIngredient(
        token: String,
        id: Int,
        request: IngredientRequest
    ) = api.updateIngredient("Bearer $token", id, request)

    suspend fun deleteIngredient(
        token: String,
        id: Int
    ) = api.deleteIngredient("Bearer $token", id)
}
