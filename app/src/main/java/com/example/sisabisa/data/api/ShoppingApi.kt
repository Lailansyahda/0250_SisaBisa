package com.example.sisabisa.data.api

import com.example.sisabisa.data.model.ShoppingItem
import retrofit2.Response
import retrofit2.http.*

data class ShoppingResponse(
    val message: String,
    val data: List<ShoppingItem>
)

data class SingleShoppingResponse(
    val message: String,
    val data: ShoppingItem
)

data class ShoppingRequest(
    val name: String,
    val quantity: Double,
    val unit: String
)

interface ShoppingApi {

    @GET("api/shopping")
    suspend fun getShoppingItems(
        @Header("Authorization") token: String
    ): Response<ShoppingResponse>

    @POST("api/shopping")
    suspend fun createShoppingItem(
        @Header("Authorization") token: String,
        @Body request: ShoppingRequest
    ): Response<SingleShoppingResponse>

    @PUT("api/shopping/{id}")
    suspend fun updateShoppingItem(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: ShoppingRequest
    ): Response<SingleShoppingResponse>

    @DELETE("api/shopping/{id}")
    suspend fun deleteShoppingItem(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<SingleShoppingResponse>
}
