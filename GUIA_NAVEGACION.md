# Guía de Navegación - AppRecetas

## 📱 Pantallas de la Aplicación

### 1. ListScreen - Pantalla de Lista
**Ruta:** `home`

**Características:**
- Muestra todas las recetas en una lista vertical desplazable (LazyColumn)
- Cada receta se presenta en un `RecipeCard`
- Al hacer clic en una receta, navega a DetailScreen pasando el ID

**Composables:**
```kotlin
ListScreen(
    viewModel: RecipeViewModel = viewModel(),
    onRecipeClick: (Int) -> Unit
)
```

**RecipeCard muestra:**
- Nombre de la receta (título)
- Descripción
- Tiempo de preparación ⏱️
- Número de porciones 👥
- Nivel de dificultad 📊

---

### 2. DetailScreen - Pantalla de Detalle
**Ruta:** `detail/{recipeId}`

**Características:**
- Muestra todos los detalles de una receta seleccionada
- Recibe el ID de la receta como parámetro de navegación
- Usa `LaunchedEffect` para cargar la receta cuando cambia el ID
- Botón atrás en la TopAppBar para volver a la lista

**Composables:**
```kotlin
DetailScreen(
    recipeId: Int,
    viewModel: RecipeViewModel = viewModel(),
    onBackClick: () -> Unit
)
```

**Secciones mostradas:**
- **RecipeHeader**: Título y descripción
- **RecipeMetadata**: Iconos con tiempo, porciones y dificultad
- **IngredientsSection**: Lista de ingredientes con viñetas
- **InstructionsSection**: Instrucciones paso a paso
- **Servings**: Número de porciones

---

## 🧭 Rutas de Navegación

### Objeto Routes
```kotlin
object Routes {
    const val HOME = "home"
    const val DETAIL = "detail"
}
```

### NavHost Configuration
```kotlin
NavHost(
    navController = navController,
    startDestination = Routes.HOME  // Inicia en la lista
) {
    composable(Routes.HOME) { ... }
    composable("${Routes.DETAIL}/{recipeId}", ...) { ... }
}
```

---

## 🔄 Flujo de Navegación

### De Lista a Detalle
```kotlin
// En ListScreen, al hacer clic:
onRecipeClick = { recipeId ->
    navController.navigate("${Routes.DETAIL}/$recipeId")
}
```

**Ejemplo:** Si haces clic en la Pasta Carbonara (ID=1), navega a:
```
detail/1
```

### De Detalle a Lista
```kotlin
// En DetailScreen, al pulsar el botón atrás:
onBackClick = {
    navController.navigateUp()
}
```

---

## 📊 ViewModel - Gestión de Estado

### RecipeViewModel
Responsable de:
- Cargar y mantener la lista de recetas
- Gestionar la receta actualmente seleccionada
- Exponer los datos a través de StateFlow (reactivo)

```kotlin
class RecipeViewModel : ViewModel() {
    // Lista completa de recetas
    val recipes: StateFlow<List<Recipe>>
    
    // Receta seleccionada actualmente
    val selectedRecipe: StateFlow<Recipe?>
    
    // Métodos para seleccionar receta
    fun selectRecipe(id: Int)
    fun selectRecipeByName(name: String)
}
```

### Uso en Composables
```kotlin
// Suscribirse a los datos del ViewModel
@Composable
fun DetailScreen(recipeId: Int, viewModel: RecipeViewModel) {
    val selectedRecipe = viewModel.selectedRecipe.collectAsState()
    
    // Cuando cambias el recipeId, cargar la receta
    LaunchedEffect(recipeId) {
        viewModel.selectRecipe(recipeId)
    }
    
    // Usar selectedRecipe.value para acceder a los datos
    selectedRecipe.value?.let { recipe ->
        Text(recipe.name)
    }
}
```

---

## 🎯 Estructura de Datos

### Modelo Recipe
```kotlin
data class Recipe(
    val id: Int,                        // ID único
    val name: String,                   // "Pasta Carbonara"
    val description: String,            // "Clásica pasta italiana..."
    val ingredients: List<String>,      // ["400g spaghetti", ...]
    val instructions: String,           // "1. Cocina la pasta..."
    val servings: Int,                  // 4
    val prepTime: String,               // "25 min"
    val difficulty: String              // "Medio"
)
```

---

## 📝 Recetas de Ejemplo

| ID | Nombre | Dificultad | Tiempo | Porciones |
|----|--------|-----------|--------|-----------|
| 1  | Pasta Carbonara | Medio | 25 min | 4 |
| 2  | Tacos al Pastor | Difícil | 30 min | 6 |
| 3  | Ensalada César | Fácil | 15 min | 4 |
| 4  | Risotto de Champiñones | Medio | 35 min | 4 |
| 5  | Tiramisú | Medio | 20 min | 8 |

---

## 🛠️ Modificar la Navegación

### Agregar una nueva pantalla
1. **Crear el composable:**
   ```kotlin
   @Composable
   fun NewScreen(onNavigate: () -> Unit) {
       // Tu contenido aquí
   }
   ```

2. **Agregar la ruta en NavGraph:**
   ```kotlin
   composable("new_route") {
       NewScreen(onNavigate = { navController.navigate(...) })
   }
   ```

### Pasar más parámetros
```kotlin
// Navegar con múltiples parámetros
navController.navigate("detail/$id?name=$name")

// Definir la ruta
composable(
    "detail/{id}?name={name}",
    arguments = listOf(
        navArgument("id") { type = NavType.IntType },
        navArgument("name") { type = NavType.StringType; defaultValue = "" }
    )
)
```

---

## ⚡ Ventajas de esta Arquitectura

✅ **Separación de responsabilidades**: ViewModel maneja lógica, UI maneja presentación
✅ **Reactividad**: StateFlow notifica cambios automáticamente
✅ **Navegación limpia**: Rutas centralizadas en NavGraph
✅ **Reutilización**: Componentes como RecipeCard son reutilizables
✅ **Testeable**: ViewModel se puede testear sin Compose
✅ **Escalable**: Fácil agregar nuevas pantallas y funcionalidades

---

## 🔍 Debugging

### Ver la ruta actual
```kotlin
val currentRoute = navBackStackEntry.destination.route
Log.d("Navigation", "Current route: $currentRoute")
```

### Monitorear cambios de ViewModel
```kotlin
viewModel.selectedRecipe.collect { recipe ->
    Log.d("ViewModel", "Recipe changed: ${recipe?.name}")
}
```

---

## 📚 Recursos Adicionales

- [Jetpack Compose Navigation](https://developer.android.com/jetpack/compose/navigation)
- [ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel)
- [StateFlow](https://developer.android.com/kotlin/flow/stateflow-and-sharedflow)
- [Compose Layouts](https://developer.android.com/jetpack/compose/layouts)
