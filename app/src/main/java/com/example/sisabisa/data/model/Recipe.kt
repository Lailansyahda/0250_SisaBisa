package com.example.sisabisa.data.model

data class Recipe(
    val id: Int,
    val name: String,
    val description: String,
    val ingredients: List<String>,
    val steps: List<String>,
    val notes: String = ""
)