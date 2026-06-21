# Ejemplos de Extensión - AppRecetas

## Ejemplos de Código para Expandir la Aplicación

### 1. Agregar Favoritos con ViewModel

```kotlin
// En RecipeViewModel.kt
private val _favoriteIds = MutableStateFlow<Set<Int>>(emptySet())
val favoriteIds: StateFlow<Set<Int>> = _favoriteIds.asStateFlow()

fun toggleFavorite(id: Int) {
    val current = _favoriteIds.value
    _favoriteIds.value = if (current.contains(id)) {
        current - id
    } else {
        current + id
    }
}

fun isFavorite(id: Int): Boolean = favoriteIds.value.contains(id)
```

### 2. Buscar Recetas

```kotlin
// En RecipeViewModel.kt
private val _searchQuery = MutableStateFlow("")
val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

val filteredRecipes: StateFlow<List<Recipe>> = combine(
    recipes, searchQuery
) { recipes, query ->
    if (query.isEmpty()) recipes
    else recipes.filter { 
        it.name.contains(query, ignoreCase = true) ||
        it.description.contains(query, ignoreCase = true)
    }
}.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

fun updateSearchQuery(query: String) {
    _searchQuery.value = query
}
```

### 3. Pantalla de Búsqueda

```kotlin
@Composable
fun SearchScreen(
    viewModel: RecipeViewModel = viewModel(),
    onRecipeClick: (Int) -> Unit
) {
    val searchQuery = viewModel.searchQuery.collectAsState()
    val filteredRecipes = viewModel.filteredRecipes.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        // Barra de búsqueda
        TextField(
            value = searchQuery.value,
            onValueChange = { viewModel.updateSearchQuery(it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            placeholder = { Text("Buscar receta...") },
            leadingIcon = { Icon(Icons.Default.Search, "Buscar") }
        )

        // Resultados
        LazyColumn {
            items(filteredRecipes.value) { recipe ->
                RecipeCard(
                    recipe = recipe,
                    onClick = { onRecipeClick(recipe.id) }
                )
            }
        }
    }
}
```

### 4. Filtrar por Dificultad

```kotlin
// En RecipeViewModel.kt
private val _selectedDifficulty = MutableStateFlow<String?>(null)
val selectedDifficulty: StateFlow<String?> = _selectedDifficulty.asStateFlow()

val filteredByDifficulty: StateFlow<List<Recipe>> = combine(
    recipes, selectedDifficulty
) { recipes, difficulty ->
    if (difficulty == null) recipes
    else recipes.filter { it.difficulty == difficulty }
}.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

fun setDifficultyFilter(difficulty: String?) {
    _selectedDifficulty.value = difficulty
}
```

### 5. Pantalla con Tabs (Lista + Favoritos)

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: RecipeViewModel = viewModel(),
    onRecipeClick: (Int) -> Unit
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Todas", "Favoritos")

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTabIndex) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = { Text(title) }
                )
            }
        }

        when (selectedTabIndex) {
            0 -> ListScreen(viewModel, onRecipeClick)
            1 -> FavoritesScreen(viewModel, onRecipeClick)
        }
    }
}

@Composable
fun FavoritesScreen(
    viewModel: RecipeViewModel,
    onRecipeClick: (Int) -> Unit
) {
    val recipes = viewModel.recipes.collectAsState()
    val favoriteIds = viewModel.favoriteIds.collectAsState()

    val favoriteRecipes = recipes.value.filter { 
        it.id in favoriteIds.value 
    }

    if (favoriteRecipes.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("No hay recetas favoritas")
        }
    } else {
        LazyColumn {
            items(favoriteRecipes) { recipe ->
                RecipeCard(
                    recipe = recipe,
                    onClick = { onRecipeClick(recipe.id) }
                )
            }
        }
    }
}
```

### 6. Agregar Corazón de Favorito en RecipeCard

```kotlin
@Composable
fun RecipeCard(
    recipe: Recipe,
    onClick: () -> Unit,
    isFavorite: Boolean = false,
    onFavoriteToggle: (Boolean) -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recipe.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = recipe.description, fontSize = 14.sp)
                }
                
                IconButton(
                    onClick = { onFavoriteToggle(!isFavorite) }
                ) {
                    Icon(
                        imageVector = if (isFavorite) 
                            Icons.Filled.Favorite 
                        else 
                            Icons.Outlined.Favorite,
                        contentDescription = "Favorito",
                        tint = if (isFavorite) Color.Red else Color.Gray
                    )
                }
            }
        }
    }
}
```

### 7. Persistencia con DataStore

```kotlin
// build.gradle.kts
implementation("androidx.datastore:datastore-preferences:1.0.0")

// FavoriteRepository.kt
class FavoriteRepository(private val dataStore: DataStore<Preferences>) {
    companion object {
        private val FAVORITES_KEY = stringSetPreferencesKey("favorites")
    }

    val favorites: Flow<Set<String>> = dataStore.data
        .map { preferences ->
            preferences[FAVORITES_KEY] ?: emptySet()
        }

    suspend fun addFavorite(id: String) {
        dataStore.edit { preferences ->
            val current = preferences[FAVORITES_KEY] ?: emptySet()
            preferences[FAVORITES_KEY] = current + id
        }
    }

    suspend fun removeFavorite(id: String) {
        dataStore.edit { preferences ->
            val current = preferences[FAVORITES_KEY] ?: emptySet()
            preferences[FAVORITES_KEY] = current - id
        }
    }
}
```

### 8. Animación de Transición

```kotlin
@Composable
fun AnimatedRecipeCard(
    recipe: Recipe,
    onClick: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    AnimatedVisibility(
        visible = !isExpanded,
        exit = shrinkOut(),
        enter = expandIn()
    ) {
        RecipeCard(
            recipe = recipe,
            onClick = { 
                isExpanded = true
                onClick()
            }
        )
    }
}
```

### 9. Manejo de Estados Vacíos

```kotlin
@Composable
fun ListScreenWithEmptyState(
    viewModel: RecipeViewModel = viewModel(),
    onRecipeClick: (Int) -> Unit
) {
    val recipes = viewModel.recipes.collectAsState()

    if (recipes.value.isEmpty()) {
        EmptyStateScreen()
    } else {
        LazyColumn {
            items(recipes.value) { recipe ->
                RecipeCard(
                    recipe = recipe,
                    onClick = { onRecipeClick(recipe.id) }
                )
            }
        }
    }
}

@Composable
fun EmptyStateScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "📋",
                fontSize = 64.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Text(
                text = "No hay recetas",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "¡Agrega tu primera receta!",
                fontSize = 16.sp,
                color = Color.Gray
            )
        }
    }
}
```

### 10. Agregar Receta Nueva

```kotlin
// En RecipeViewModel.kt
fun addRecipe(recipe: Recipe) {
    _recipes.value = _recipes.value + recipe
}

// En DetailScreen con FloatingActionButton
@Composable
fun AddRecipeScreen(
    viewModel: RecipeViewModel = viewModel(),
    onSave: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    // ... más estados

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    val newRecipe = Recipe(
                        id = System.currentTimeMillis().toInt(),
                        name = name,
                        description = description,
                        // ... otros campos
                    )
                    viewModel.addRecipe(newRecipe)
                    onSave()
                }
            ) {
                Icon(Icons.Default.Add, "Agregar")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            TextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre de la receta") }
            )
            // ... más campos
        }
    }
}
```

---

## Tips para Implementar

1. **Siempre usar `viewModelScope`** para las corrutinas
2. **Mantener los composables sin estado** - el estado va en el ViewModel
3. **Usar `collectAsState()`** para transformar StateFlow a State en Compose
4. **Implementar previews** de cada composable para testing rápido
5. **Separar composables grandes** en componentes más pequeños
6. **Usar `LaunchedEffect`** para operaciones cuando cambian los parámetros

