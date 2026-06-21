# AppRecetas - Navegación y Arquitectura

## Descripción General
Esta aplicación demuestra la implementación de navegación en Android Jetpack Compose, usando ViewModel, StateFlow y Navigation Controller. La app permite navegar entre una lista de recetas y sus detalles.

## Estructura del Proyecto

### 📁 Paquetes Principales

#### `model/`
- **Recipe.kt**: Clase de datos que representa una receta con propiedades:
  - `id`: Identificador único (Int)
  - `name`: Nombre de la receta
  - `description`: Descripción breve
  - `ingredients`: Lista de ingredientes
  - `instructions`: Instrucciones de preparación
  - `servings`: Número de porciones
  - `prepTime`: Tiempo de preparación
  - `difficulty`: Nivel de dificultad

#### `viewmodel/`
- **RecipeViewModel.kt**: Maneja la lógica de negocio
  - `recipes`: StateFlow que contiene todas las recetas
  - `selectedRecipe`: StateFlow de la receta seleccionada
  - `selectRecipe(id)`: Método para seleccionar una receta por ID
  - `selectRecipeByName(name)`: Método para seleccionar una receta por nombre

#### `ui/screens/`
- **ListScreen.kt**: Pantalla principal que muestra la lista de recetas
  - Utiliza LazyColumn para mostrar un RecipeCard por cada receta
  - Implementa navegación al hacer clic en una receta
  - Recibe callback `onRecipeClick` para navegar

- **DetailScreen.kt**: Pantalla de detalle de la receta
  - Recibe el ID de la receta como parámetro
  - Usa LaunchedEffect para cargar la receta del ViewModel
  - Muestra todos los detalles: ingredientes, instrucciones, tiempo, dificultad, porciones
  - Botón atrás para volver a la lista

#### `navigation/`
- **NavGraph.kt**: Define la navegación de la aplicación
  - **Routes object**: Define las constantes de rutas
    - `HOME`: Ruta de la lista de recetas
    - `DETAIL`: Ruta del detalle de recetas
  - **AppNavGraph**: Composable que configura el NavHost
    - Ruta `home`: ListScreen
    - Ruta `detail/{recipeId}`: DetailScreen (con argumento de tipo Int)

## Flujo de Navegación

```
┌─────────────────────────────────────────────┐
│           MainActivity                       │
│  (crea NavHost con AppNavGraph)             │
└────────────────┬────────────────────────────┘
                 │
         ┌───────▼───────┐
         │  Home Route    │
         │  ListScreen    │◄─────┐
         └────────┬───────┘      │
                  │ click en      │
                  │ receta        │
                  │ (onRecipeClick)
                  ▼
         ┌─────────────────┐     │
         │ Detail Route    │     │
         │ DetailScreen    │     │
         │ {recipeId}      │     │
         └─────────┬───────┘     │
                   │ (onBackClick)
                   │ navigateUp()
                   └─────────────┘
```

## Componentes Clave

### ViewModel (StateFlow)
```kotlin
// El ViewModel expone estados reactivos
val recipes: StateFlow<List<Recipe>>
val selectedRecipe: StateFlow<Recipe?>

// Los composables se suscriben a estos estados
val recipes = viewModel.recipes.collectAsState()
```

### Navegación
```kotlin
// Navegar a detalle
navController.navigate("${Routes.DETAIL}/$recipeId")

// Volver a home
navController.navigateUp()
```

### Composables Principales
- **ListScreen**: Muestra lista de recetas, dispara navegación al hacer clic
- **DetailScreen**: Muestra detalles, permite volver atrás
- **RecipeCard**: Componente reutilizable para mostrar una receta en lista
- **RecipeHeader, RecipeMetadata, IngredientsSection, InstructionsSection**: Componentes del detalle

## Dependencias Agregadas
- `androidx.navigation:navigation-compose`: Para navegación en Compose
- `androidx.lifecycle:lifecycle-viewmodel-compose`: Para ViewModel en Compose

## Datos de Muestra
La app incluye 5 recetas de ejemplo:
1. Pasta Carbonara (Nivel Medio)
2. Tacos al Pastor (Nivel Difícil)
3. Ensalada César (Nivel Fácil)
4. Risotto de Champiñones (Nivel Medio)
5. Tiramisú (Nivel Medio)

## Características Implementadas
✅ Navegación entre pantallas con NavHost
✅ Paso de argumentos entre rutas
✅ ViewModel para gestionar estado
✅ StateFlow para reactividad
✅ Layouts adaptativos con Compose
✅ Diseño modular y reutilizable
✅ Composables organizados por funcionalidad

## Cómo Usar la App
1. La aplicación abre en la pantalla de lista (Home)
2. Haz clic en cualquier receta para ver sus detalles
3. En la pantalla de detalle, usa el botón atrás para volver a la lista
4. El ViewModel mantiene el estado de la receta seleccionada
