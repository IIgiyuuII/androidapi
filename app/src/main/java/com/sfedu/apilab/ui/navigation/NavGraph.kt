package com.sfedu.apilab.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.sfedu.apilab.data.repository.AnimeRepository
import com.sfedu.apilab.ui.detail.AnimeDetailScreen
import com.sfedu.apilab.ui.detail.AnimeDetailViewModel
import com.sfedu.apilab.ui.list.AnimeListScreen
import com.sfedu.apilab.ui.list.AnimeListViewModel

sealed class Screen(val route: String) {
    object AnimeList : Screen("anime_list")
    object AnimeDetail : Screen("anime_detail/{animeId}") {
        fun createRoute(animeId: Int) = "anime_detail/$animeId"
    }
}

@Composable
fun NavGraph(
    navController: NavHostController,
    repository: AnimeRepository,
    isNetworkAvailable: Boolean
) {
    NavHost(
        navController = navController,
        startDestination = Screen.AnimeList.route
    ) {
        composable(Screen.AnimeList.route) {
            val viewModel: AnimeListViewModel = viewModel(
                factory = AnimeListViewModel.Factory(repository)
            )
            AnimeListScreen(
                onAnimeClick = { animeId ->
                    navController.navigate(Screen.AnimeDetail.createRoute(animeId))
                },
                viewModel = viewModel,
                isNetworkAvailable = isNetworkAvailable
            )
        }

        composable(
            route = Screen.AnimeDetail.route,
            arguments = listOf(
                navArgument("animeId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val animeId = backStackEntry.arguments?.getInt("animeId") ?: return@composable
            val viewModel: AnimeDetailViewModel = viewModel(
                factory = AnimeDetailViewModel.Factory(repository, animeId)
            )
            AnimeDetailScreen(
                onNavigateBack = { navController.popBackStack() },
                viewModel = viewModel
            )
        }
    }
}