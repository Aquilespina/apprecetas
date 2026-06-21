# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Architecture Overview

**AppRecetas** is a Jetpack Compose-based Android application demonstrating navigation, state management, and MVVM architecture patterns.

### Core Architecture Layers

1. **Model Layer** (`model/Recipe.kt`)
   - Data class `Recipe` containing recipe details (name, ingredients, instructions, etc.)

2. **ViewModel Layer** (`viewmodel/RecipeViewModel.kt`)
   - Manages application state via `StateFlow` (reactive state holders)
   - Exposes two main state flows:
     - `recipes: StateFlow<List<Recipe>>` - all available recipes
     - `selectedRecipe: StateFlow<Recipe?>` - currently selected recipe
   - Provides methods: `selectRecipe(id)`, `selectRecipeByName(name)`
   - Initializes with 5 sample recipes

3. **UI Layer** (`ui/screens/`)
   - **ListScreen.kt**: Displays paginated list of recipes, triggers navigation on item click
   - **DetailScreen.kt**: Shows full recipe details, receives recipe ID via navigation argument
   - Uses `collectAsState()` to subscribe to ViewModel state flows
   - Organized into reusable composables (RecipeCard, IngredientsSection, etc.)

4. **Navigation Layer** (`navigation/NavGraph.kt`)
   - Centralizes all routes in `Routes` object
   - Two routes: `home` (ListScreen) and `detail/{recipeId}` (DetailScreen)
   - `AppNavGraph` composable sets up NavHost with type-safe navigation

### Key Technologies

- **Jetpack Compose**: UI framework (fully declarative, no XML)
- **Navigation Compose**: In-app navigation with type-safe routing
- **ViewModel + StateFlow**: State management and reactivity
- **Material3**: Design system components

### Data Flow

```
User clicks recipe in ListScreen 
  → onRecipeClick(id) fires
  → navController.navigate("detail/$id")
  → DetailScreen receives id
  → LaunchedEffect calls viewModel.selectRecipe(id)
  → selectedRecipe StateFlow updates
  → UI recomposes with new recipe details
```

## Build & Development

### Prerequisites
- Android SDK 37 (compileSdk), min SDK 24
- Java 11+
- Gradle 8.x

### Common Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Compile Kotlin only (fast check without packaging)
./gradlew compileDebugKotlin

# Run all unit tests
./gradlew test

# Run instrumentation tests (Android device/emulator required)
./gradlew connectedAndroidTest

# Build and install on connected device
./gradlew installDebug

# Clean and rebuild
./gradlew clean build

# Check for lint warnings
./gradlew lint
```

### Gradle Structure

- **libs.versions.toml**: Version catalog with dependency versions
  - Key versions: compileSdk=37, compose-bom=2026.02.01, navigation-compose=2.8.7
- **build.gradle.kts (root)**: Project configuration
- **app/build.gradle.kts**: App module configuration
  - Java 11 compatibility, Compose enabled, Material3 + Navigation dependencies

### Running the App

1. Open in Android Studio (File → Open)
2. Select emulator or connect device
3. Click "Run" or `./gradlew installDebug && adb shell am start -n com.example.apprecetas/.MainActivity`

## Project Structure

```
apprecetas/
├── app/src/main/
│   ├── java/com/example/apprecetas/
│   │   ├── MainActivity.kt              # Entry point, sets up NavHost
│   │   ├── model/Recipe.kt              # Data class
│   │   ├── viewmodel/RecipeViewModel.kt # State management
│   │   ├── ui/
│   │   │   ├── screens/ListScreen.kt    # Recipe list display
│   │   │   ├── screens/DetailScreen.kt  # Recipe details display
│   │   │   └── theme/                   # Material3 theme
│   │   └── navigation/NavGraph.kt       # Navigation setup
│   └── res/                             # Drawables, strings, colors
├── gradle/libs.versions.toml            # Dependency versions
├── build.gradle.kts                     # Root build config
└── app/build.gradle.kts                 # App module config
```

## Navigation Routes

- **home**: ListScreen (start destination)
- **detail/{recipeId}**: DetailScreen, expects Int parameter `recipeId`

To navigate: `navController.navigate("detail/$id")` or `navigate("${Routes.DETAIL}/$id")`
To go back: `navController.navigateUp()`

## State Management Pattern

**All state flows through ViewModel:**
- Composables call `viewModel.property.collectAsState()` to subscribe
- ViewModel updates `_privateFlow.value = newState`
- UI automatically recomposes on state changes
- No local mutable state in presentational composables (except UI-only state like form fields)

## Testing Notes

- Unit tests: `src/test/` (JUnit 4)
- Integration tests: `src/androidTest/` (Compose test framework)
- Test instrumentation runner: AndroidJUnitRunner
- Debug builds include Compose tooling and test manifest

## Common Modifications

**Add a new screen:**
1. Create composable in `ui/screens/`
2. Add route to `Routes` object in `navigation/NavGraph.kt`
3. Add `composable(...)` block to `AppNavGraph`

**Add state to ViewModel:**
1. Create private `MutableStateFlow` in RecipeViewModel
2. Expose public `StateFlow` via `.asStateFlow()`
3. Provide methods to update state
4. Use `collectAsState()` in composables

**Add dependencies:**
1. Update version in `gradle/libs.versions.toml` [versions] and [libraries] sections
2. Add to `app/build.gradle.kts` dependencies block
3. Run `./gradlew build` to sync

## Key Dependencies

- `androidx.navigation:navigation-compose`: In-app navigation
- `androidx.lifecycle:lifecycle-viewmodel-compose`: ViewModel integration
- `androidx.compose.material3`: UI components
- `androidx.compose.ui`: Core Compose framework

## Documentation References

- Full navigation guide: `GUIA_NAVEGACION.md`
- Extension examples: `EJEMPLOS_EXTENSION.md`
- Architecture details: `README_APP_STRUCTURE.md`
