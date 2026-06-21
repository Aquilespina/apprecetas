package com.example.apprecetas.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.apprecetas.model.Recipe
import com.example.apprecetas.viewmodel.RecipeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    recipeId: Int,
    viewModel: RecipeViewModel = viewModel(),
    onBackClick: () -> Unit
) {
    val selectedRecipe = viewModel.selectedRecipe.collectAsState()

    LaunchedEffect(recipeId) {
        viewModel.selectRecipe(recipeId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(selectedRecipe.value?.name ?: "Detalle de Receta") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        selectedRecipe.value?.let { recipe ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    RecipeHeader(recipe)
                }
                item {
                    RecipeMetadata(recipe)
                }
                item {
                    IngredientsSection(recipe.ingredients)
                }
                item {
                    InstructionsSection(recipe.instructions)
                }
                item {
                    Text(
                        text = "Porciones: ${recipe.servings}",
                        fontSize = 14.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun RecipeHeader(recipe: Recipe) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Text(
            text = recipe.name,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = recipe.description,
            fontSize = 16.sp,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun RecipeMetadata(recipe: Recipe) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Column(
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            Text(
                text = "⏱️",
                fontSize = 24.sp
            )
            Text(
                text = recipe.prepTime,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Column(
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            Text(
                text = "👥",
                fontSize = 24.sp
            )
            Text(
                text = "${recipe.servings}",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Column(
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            Text(
                text = "📊",
                fontSize = 24.sp
            )
            Text(
                text = recipe.difficulty,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun IngredientsSection(ingredients: List<String>) {
    Column {
        Text(
            text = "Ingredientes",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Column(
            modifier = Modifier.padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ingredients.forEach { ingredient ->
                Text(
                    text = "• $ingredient",
                    fontSize = 14.sp,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

@Composable
fun InstructionsSection(instructions: String) {
    Column {
        Text(
            text = "Instrucciones",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = instructions,
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
