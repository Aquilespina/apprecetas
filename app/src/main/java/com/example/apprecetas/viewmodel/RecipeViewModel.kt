package com.example.apprecetas.viewmodel

import androidx.lifecycle.ViewModel
import com.example.apprecetas.model.Recipe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RecipeViewModel : ViewModel() {

    private val _recipes = MutableStateFlow<List<Recipe>>(emptyList())
    val recipes: StateFlow<List<Recipe>> = _recipes.asStateFlow()

    private val _selectedRecipe = MutableStateFlow<Recipe?>(null)
    val selectedRecipe: StateFlow<Recipe?> = _selectedRecipe.asStateFlow()

    init {
        _recipes.value = getSampleRecipes()
    }

    fun selectRecipe(id: Int) {
        val recipe = _recipes.value.find { it.id == id }
        _selectedRecipe.value = recipe
    }

    fun selectRecipeByName(name: String) {
        val recipe = _recipes.value.find { it.name == name }
        _selectedRecipe.value = recipe
    }

    private fun getSampleRecipes(): List<Recipe> = listOf(
        Recipe(
            id = 1,
            name = "Pasta Carbonara",
            description = "Clásica pasta italiana con salsa cremosa",
            ingredients = listOf(
                "400g de spaghetti",
                "200g de panceta",
                "4 huevos",
                "100g de queso Pecorino",
                "Sal y pimienta"
            ),
            instructions = "1. Cocina la pasta\n2. Fríe la panceta\n3. Mezcla huevos con queso\n4. Combina todo",
            servings = 4,
            prepTime = "25 min",
            difficulty = "Medio"
        ),
        Recipe(
            id = 2,
            name = "Tacos al Pastor",
            description = "Deliciosos tacos mexicanos con carne marinada",
            ingredients = listOf(
                "800g de carne de cerdo",
                "Piña",
                "Tortillas de maíz",
                "Cebolla",
                "Cilantro",
                "Limón"
            ),
            instructions = "1. Marina la carne\n2. Cocina en el trompo\n3. Prepara las tortillas\n4. Arma los tacos",
            servings = 6,
            prepTime = "30 min",
            difficulty = "Difícil"
        ),
        Recipe(
            id = 3,
            name = "Ensalada César",
            description = "Ensalada fresca con aderezo César casero",
            ingredients = listOf(
                "Lechuga romana",
                "Crutones",
                "Queso Parmesano",
                "Anchoas",
                "Mayonesa",
                "Limón"
            ),
            instructions = "1. Prepara el aderezo\n2. Corta la lechuga\n3. Mezcla ingredientes\n4. Sirve frío",
            servings = 4,
            prepTime = "15 min",
            difficulty = "Fácil"
        ),
        Recipe(
            id = 4,
            name = "Risotto de Champiñones",
            description = "Cremoso risotto italiano con champiñones frescos",
            ingredients = listOf(
                "300g de arroz Arborio",
                "300g de champiñones",
                "1L de caldo de verduras",
                "100ml de vino blanco",
                "Cebolla",
                "Queso Parmesano"
            ),
            instructions = "1. Sofríe cebolla\n2. Añade arroz\n3. Agrega caldo gradualmente\n4. Termina con queso",
            servings = 4,
            prepTime = "35 min",
            difficulty = "Medio"
        ),
        Recipe(
            id = 5,
            name = "Tiramisú",
            description = "Postre italiano tradicional con café y mascarpone",
            ingredients = listOf(
                "500g de mascarpone",
                "6 huevos",
                "100g de azúcar",
                "400ml de café fuerte",
                "Galletas de soletilla",
                "Cacao en polvo"
            ),
            instructions = "1. Prepara la crema de mascarpone\n2. Remoja galletas en café\n3. Alterna capas\n4. Refrigera 4 horas",
            servings = 8,
            prepTime = "20 min (+ refrigeración)",
            difficulty = "Medio"
        )
    )
}
