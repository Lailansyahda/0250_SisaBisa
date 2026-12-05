package com.example.sisabisa.data.model

data class Ingredient(
    val id: Int,
    val name: String,
    val quantity: Double,
    val unit: String,
    val expiryDate: String,
    val category: String = "Lainnya"
)