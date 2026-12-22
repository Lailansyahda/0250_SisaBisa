package com.example.sisabisa.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.sisabisa.ui.screens.*
import com.example.sisabisa.ui.viewmodel.SisaBisaViewModel

@Composable
fun SisaBisaNavigation() {
    val navController = rememberNavController()

    // Satu ViewModel dipakai bersama oleh halaman-halaman aplikasi.
    val appViewModel: SisaBisaViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Routes.WELCOME
    ) {
        composable(Routes.WELCOME) {
            WelcomeScreen(
                onLoginClick = {
                    navController.navigate(Routes.LOGIN)
                },
                onRegisterClick = {
                    navController.navigate(Routes.REGISTER)
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = appViewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(
                            navController.graph.findStartDestination().id
                        ) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onRegisterClick = {
                    navController.navigate(Routes.REGISTER)
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel = appViewModel,
                onRegisterSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(
                            navController.graph.findStartDestination().id
                        ) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onLoginClick = {
                    navController.navigate(Routes.LOGIN)
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                onLogoutClick = {
                    navController.navigate(Routes.WELCOME) {
                        popUpTo(Routes.HOME) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onStockClick = {
                    navController.navigate(Routes.STOCK)
                },
                onExpiryClick = {
                    navController.navigate(Routes.EXPIRY)
                },
                onRecipeClick = {
                    navController.navigate(Routes.RECIPES)
                },
                onFavoriteClick = {
                    navController.navigate(Routes.FAVORITES)
                },
                onShoppingClick = {
                    navController.navigate(Routes.SHOPPING)
                }
            )
        }

        composable(Routes.STOCK) {
            StockScreen(appViewModel) {
                navController.popBackStack()
            }
        }

        composable(Routes.EXPIRY) {
            ExpiryScreen(appViewModel) {
                navController.popBackStack()
            }
        }

        composable(Routes.RECIPES) {
            RecipeScreen(
                vm = appViewModel,
                onBack = {
                    navController.popBackStack()
                },
                onSearch = {
                    navController.navigate(Routes.RECIPE_SEARCH)
                },
                onDetail = {
                    navController.navigate(Routes.recipeDetail(it))
                }
            )
        }

        composable(Routes.RECIPE_SEARCH) {
            RecipeSearchScreen(
                vm = appViewModel,
                onBack = {
                    navController.popBackStack()
                },
                onDetail = {
                    navController.navigate(Routes.recipeDetail(it))
                }
            )
        }

        composable(
            route = Routes.RECIPE_DETAIL,
            arguments = listOf(
                navArgument("recipeId") {
                    type = NavType.IntType
                }
            )
        ) { entry ->

            val id = entry.arguments?.getInt("recipeId") ?: -1

            RecipeDetailScreen(
                recipe = appViewModel.recipeById(id),
                isFavorite = id in appViewModel.favoriteRecipeIds,
                personalNote = appViewModel.personalNoteFor(id),
                onBack = {
                    navController.popBackStack()
                },
                onFavorite = {
                    appViewModel.toggleFavorite(id)
                },
                onSavePersonalNote = { note ->
                    appViewModel.updatePersonalNote(id, note)
                }
            )
        }

        composable(Routes.FAVORITES) {
            FavoritesScreen(
                vm = appViewModel,
                onBack = {
                    navController.popBackStack()
                },
                onDetail = {
                    navController.navigate(Routes.recipeDetail(it))
                }
            )
        }

        composable(Routes.SHOPPING) {
            ShoppingScreen(appViewModel) {
                navController.popBackStack()
            }
        }
    }
}