package com.example.sisabisa.data.repository

import com.example.sisabisa.data.api.ShoppingApi
import com.example.sisabisa.data.api.ShoppingRequest
import com.example.sisabisa.data.api.RetrofitClient

class ShoppingRepository {

    private val api = RetrofitClient.instance.create(
        ShoppingApi::class.java
    )

    suspend fun getShoppingItems(token: String) =
        api.getShoppingItems("Bearer $token")

    suspend fun createShoppingItem(
        token: String,
        request: ShoppingRequest
    ) = api.createShoppingItem("Bearer $token", request)

    suspend fun updateShoppingItem(
        token: String,
        id: Int,
        request: ShoppingRequest
    ) = api.updateShoppingItem("Bearer $token", id, request)

    suspend fun deleteShoppingItem(
        token: String,
        id: Int
    ) = api.deleteShoppingItem("Bearer $token", id)
}
