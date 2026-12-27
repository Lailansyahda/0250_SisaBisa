package com.example.sisabisa.data.model

import com.google.gson.annotations.SerializedName

data class FavoriteRecipe(
    val id: Int,

    @SerializedName("user_id")
    val userId: Int? = null,

    @SerializedName("external_recipe_id")
    val externalRecipeId: String,

    @SerializedName("recipe_name")
    val recipeName: String,

    @SerializedName("image_url")
    val imageUrl: String? = null,

    @SerializedName("source_url")
    val sourceUrl: String? = null,

    @SerializedName("personal_note")
    val personalNote: String? = null,

    @SerializedName("saved_at")
    val savedAt: String? = null
)
