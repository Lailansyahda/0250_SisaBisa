package com.example.sisabisa.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    val appViewModel: SisaBisaViewModel = viewModel()

    // Tunggu sampai pemeriksaan sesi selesai.
    if (!appViewModel.isSessionChecked) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

    } else {

        NavHost(
            navController = navController,
            startDestination = if (appViewModel.isLoggedIn) {
                Routes.HOME
            } else {
                Routes.WELCOME
            }
        ) {

            // ==========================================
            // WELCOME
            // ==========================================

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

            // ==========================================
            // LOGIN
            // ==========================================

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

            // ==========================================
            // REGISTER
            // ==========================================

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

            // ==========================================
            // HOME
            // ==========================================

            composable(Routes.HOME) {
                HomeScreen(
                    onLogoutClick = {
                        appViewModel.logout {
                            navController.navigate(Routes.WELCOME) {
                                popUpTo(Routes.HOME) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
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

            // ==========================================
            // STOK BAHAN
            // ==========================================

            composable(Routes.STOCK) {
                StockScreen(appViewModel) {
                    navController.popBackStack()
                }
            }

            // ==========================================
            // KEDALUWARSA
            // ==========================================

            composable(Routes.EXPIRY) {
                ExpiryScreen(appViewModel) {
                    navController.popBackStack()
                }
            }

            // ==========================================
            // DAFTAR RESEP
            // ==========================================

            composable(Routes.RECIPES) {
                RecipeScreen(
                    vm = appViewModel,
                    onBack = {
                        navController.popBackStack()
                    },
                    onSearch = {
                        navController.navigate(Routes.RECIPE_SEARCH)
                    },
                    onDetail = { mealId ->
                        navController.navigate(
                            Routes.recipeDetail(mealId)
                        )
                    }
                )
            }

            // ==========================================
            // PENCARIAN RESEP
            // ==========================================

            composable(Routes.RECIPE_SEARCH) {
                RecipeSearchScreen(
                    vm = appViewModel,
                    onBack = {
                        navController.popBackStack()
                    },
                    onDetail = { mealId ->
                        navController.navigate(
                            Routes.recipeDetail(mealId)
                        )
                    }
                )
            }

            // ==========================================
            // DETAIL RESEP
            // ==========================================

            composable(
                route = Routes.RECIPE_DETAIL,
                arguments = listOf(
                    navArgument("recipeId") {
                        type = NavType.StringType
                    }
                )
            ) { entry ->

                val recipeId = entry.arguments
                    ?.getString("recipeId")
                    .orEmpty()

                RecipeDetailScreen(
                    recipeId = recipeId,
                    vm = appViewModel,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            // ==========================================
            // RESEP FAVORIT
            // ==========================================

            composable(Routes.FAVORITES) {
                FavoritesScreen(
                    vm = appViewModel,
                    onBack = {
                        navController.popBackStack()
                    },
                    onDetail = { mealId ->
                        navController.navigate(
                            Routes.recipeDetail(mealId)
                        )
                    }
                )
            }

            // ==========================================
            // DAFTAR BELANJA
            // ==========================================

            composable(Routes.SHOPPING) {
                ShoppingScreen(appViewModel) {
                    navController.popBackStack()
                }
            }
        }
    }
}
