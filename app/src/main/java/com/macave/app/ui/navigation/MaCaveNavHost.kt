package com.macave.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.macave.app.MaCaveViewModel
import com.macave.app.ui.detail.BottleDetailScreen
import com.macave.app.ui.edit.BottleEditScreen
import com.macave.app.ui.list.BottleListScreen
import com.macave.app.ui.stats.StatsScreen

@Composable
fun MaCaveNavHost(
    navController: NavHostController,
    viewModel: MaCaveViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(navController = navController, startDestination = Route.List.route, modifier = modifier) {
        composable(Route.List.route) {
            BottleListScreen(
                viewModel = viewModel,
                onBottleClick = { id -> navController.navigate("detail/$id") },
                onAddClick = { navController.navigate("edit/-1") }
            )
        }
        composable(Route.Stats.route) {
            StatsScreen(viewModel = viewModel)
        }
        composable(
            route = "detail/{bottleId}",
            arguments = listOf(navArgument("bottleId") { type = NavType.LongType })
        ) { entry ->
            val bottleId = entry.arguments?.getLong("bottleId") ?: return@composable
            BottleDetailScreen(
                viewModel = viewModel,
                bottleId = bottleId,
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.navigate("edit/$id") }
            )
        }
        composable(
            route = "edit/{bottleId}",
            arguments = listOf(navArgument("bottleId") { type = NavType.LongType })
        ) { entry ->
            val bottleId = entry.arguments?.getLong("bottleId") ?: -1L
            BottleEditScreen(
                viewModel = viewModel,
                bottleId = bottleId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
