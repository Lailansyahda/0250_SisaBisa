package com.example.sisabisa.data.api

import com.example.sisabisa.data.model.Ingredient
import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.*

data class IngredientResponse(
    val message: String,
    val data: List<Ingredient>
)

data class SingleIngredientResponse(
    val message: String,
    val data: Ingredient
)

data class BasicMessageResponse(
    val message: String
)

data class IngredientRequest(
    val category: String,
    val name: String,

    @SerializedName("default_unit")
    val defaultUnit: String,

    @SerializedName("photo_path")
    val photoPath: String? = null,

    val quantity: Double,
    val unit: String,

    @SerializedName("received_date")
    val receivedDate: String? = null,

    @SerializedName("expiry_date")
    val expiryDate: String? = null
)

interface IngredientApi {

    @GET("api/ingredients")
    suspend fun getIngredients(
        @Header("Authorization") token: String
    ): Response<IngredientResponse>

    @POST("api/ingredients")
    suspend fun createIngredient(
        @Header("Authorization") token: String,
        @Body request: IngredientRequest
    ): Response<SingleIngredientResponse>

    @PUT("api/ingredients/{id}")
    suspend fun updateIngredient(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: IngredientRequest
    ): Response<SingleIngredientResponse>

    @DELETE("api/ingredients/{id}")
    suspend fun deleteIngredient(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<BasicMessageResponse>
}
