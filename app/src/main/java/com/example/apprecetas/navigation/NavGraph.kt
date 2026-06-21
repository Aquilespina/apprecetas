package com.example.apprecetas.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.apprecetas.ui.screens.DetailScreen
import com.example.apprecetas.ui.screens.ListScreen

object Routes {
    const val HOME = "home"
    const val DETAIL = "detail"
}

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            ListScreen(
                onRecipeClick = { recipeId ->
                    navController.navigate("${Routes.DETAIL}/$recipeId")
                }
            )
        }

        composable(
            route = "${Routes.DETAIL}/{recipeId}",
            arguments = listOf(
                navArgument("recipeId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getInt("recipeId") ?: 0
            DetailScreen(
                recipeId = recipeId,
                onBackClick = {
                    navController.navigateUp()
                }
            )
        }
    }
}
