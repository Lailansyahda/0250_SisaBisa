package com.example.sisabisa.data.api

import com.example.sisabisa.data.model.FavoriteRecipe
import retrofit2.Response
import retrofit2.http.*

data class FavoriteResponse(
    val message: String,
    val data: List<FavoriteRecipe>
)

data class FavoriteSingleResponse(
    val message: String,
    val data: FavoriteRecipe
)

interface FavoriteApi {

    @GET("api/favorites")
    suspend fun getFavorites(
        @Header("Authorization") token: String
    ): Response<FavoriteResponse>

    @POST("api/favorites")
    suspend fun createFavorite(
        @Header("Authorization") token: String,
        @Body favorite: FavoriteRecipeRequest
    ): Response<FavoriteSingleResponse>

    @PUT("api/favorites/{id}")
    suspend fun updateFavorite(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: FavoriteNoteRequest
    ): Response<FavoriteSingleResponse>

    @DELETE("api/favorites/{id}")
    suspend fun deleteFavorite(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<FavoriteSingleResponse>
}

data class FavoriteRecipeRequest(
    val external_recipe_id: String,
    val recipe_name: String,
    val image_url: String?,
    val source_url: String?,
    val personal_note: String?
)

data class FavoriteNoteRequest(
    val personal_note: String?
)
