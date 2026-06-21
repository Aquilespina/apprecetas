package com.example.apprecetas.model

data class Recipe(
    val id: Int,
    val name: String,
    val description: String,
    val ingredients: List<String>,
    val instructions: String,
    val servings: Int,
    val prepTime: String,
    val difficulty: String
)
