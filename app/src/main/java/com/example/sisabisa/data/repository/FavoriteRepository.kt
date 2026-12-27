package com.example.sisabisa.data.repository

import com.example.sisabisa.data.api.FavoriteApi
import com.example.sisabisa.data.api.FavoriteNoteRequest
import com.example.sisabisa.data.api.FavoriteRecipeRequest
import com.example.sisabisa.data.model.FavoriteRecipe

class FavoriteRepository(
    private val api: FavoriteApi
) {

    suspend fun getFavorites(token: String): List<FavoriteRecipe> {
        val response = api.getFavorites("Bearer $token")

        if (!response.isSuccessful) {
            throw Exception("Gagal mengambil resep favorit: ${response.code()}")
        }

        return response.body()?.data
            ?: throw Exception("Data resep favorit kosong")
    }

    suspend fun addFavorite(
        token: String,
        favorite: FavoriteRecipeRequest
    ): FavoriteRecipe {
        val response = api.createFavorite("Bearer $token", favorite)

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Gagal menambahkan resep favorit"
            )
        }

        return response.body()?.data
            ?: throw Exception("Respons resep favorit kosong")
    }

    suspend fun updateFavorite(
        token: String,
        id: Int,
        note: String?
    ): FavoriteRecipe {
        val response = api.updateFavorite(
            "Bearer $token",
            id,
            FavoriteNoteRequest(note)
        )

        if (!response.isSuccessful) {
            throw Exception("Gagal memperbarui catatan: ${response.code()}")
        }

        return response.body()?.data
            ?: throw Exception("Respons pembaruan catatan kosong")
    }

    suspend fun deleteFavorite(
        token: String,
        id: Int
    ) {
        val response = api.deleteFavorite("Bearer $token", id)

        if (!response.isSuccessful) {
            throw Exception("Gagal menghapus resep favorit: ${response.code()}")
        }
    }
}
