package com.ternakku.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ternakku.app.ui.screen.EditHewanScreen
import com.ternakku.app.ui.screen.HomeScreen
import com.ternakku.app.ui.screen.LoginScreen
import com.ternakku.app.ui.screen.RegisterScreen
import com.ternakku.app.ui.screen.TambahHewanScreen
import com.ternakku.app.viewmodel.HewanViewModel

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    var authToken by remember {
        mutableStateOf<String?>(null)
    }

    val hewanViewModel: HewanViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        // Halaman Login
        composable("login") {
            LoginScreen(
                onNavigateToRegister = {
                    navController.navigate("register")
                },
                onLoginSuccess = { token ->
                    authToken = token

                    hewanViewModel.clearMessages()

                    navController.navigate("home") {
                        popUpTo("login") {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // Halaman Register
        composable("register") {
            RegisterScreen(
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // Halaman Home
        composable("home") {
            HomeScreen(
                token = authToken.orEmpty(),
                hewanViewModel = hewanViewModel,
                onNavigateToTambah = {
                    hewanViewModel.clearMessages()
                    navController.navigate("tambah_hewan")
                },
                onNavigateToEdit = { hewanId ->
                    hewanViewModel.clearMessages()
                    navController.navigate("edit_hewan/$hewanId")
                }
            )
        }

        // Halaman Tambah Hewan
        composable("tambah_hewan") {
            val token = authToken

            if (!token.isNullOrBlank()) {
                TambahHewanScreen(
                    token = token,
                    onBack = {
                        navController.popBackStack()
                    },
                    hewanViewModel = hewanViewModel
                )
            }
        }

        // Halaman Edit Hewan
        composable(
            route = "edit_hewan/{hewanId}",
            arguments = listOf(
                navArgument("hewanId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val hewanId =
                backStackEntry.arguments?.getInt("hewanId") ?: 0

            val token = authToken

            if (!token.isNullOrBlank() && hewanId > 0) {
                EditHewanScreen(
                    token = token,
                    hewanId = hewanId,
                    onBack = {
                        navController.popBackStack()
                    },
                    hewanViewModel = hewanViewModel
                )
            }
        }
    }
}