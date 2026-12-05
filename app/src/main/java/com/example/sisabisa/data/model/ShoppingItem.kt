package com.example.sisabisa.data.model

data class ShoppingItem(
    val id: Int,
    val name: String,
    val quantity: Double = 1.0,
    val unit: String = "pcs",
    val source: String = "manual"
)