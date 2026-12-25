
package com.example.sisabisa.data.model

import com.google.gson.annotations.SerializedName

data class Ingredient(
    val id: Int,
    val name: String,
    val quantity: Double,
    val unit: String,

    @SerializedName("expiry_date")
    val expiryDate: String? = null,

    val category: String = "Lainnya",

    @SerializedName("user_id")
    val userId: Int? = null,

    @SerializedName("default_unit")
    val defaultUnit: String? = null,

    @SerializedName("photo_path")
    val photoPath: String? = null,

    @SerializedName("received_date")
    val receivedDate: String? = null
)
