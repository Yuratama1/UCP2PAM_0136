package com.ternakku.app.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ternakku.app.ui.screen.LoginScreen
import com.ternakku.app.ui.screen.RegisterScreen
import com.ternakku.app.ui.screen.HomeScreen

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    var authToken by remember {
        mutableStateOf<String?>(null)
    }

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

        // Halaman Home sementara
        composable("home") {
            HomeScreen(
                token = authToken
            )
        }
    }
}

// Home sementara untuk pengujian token JWT
@Composable
fun HomePlaceholder(token: String?) {

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Selamat datang di TernakKU",
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = if (token != null) {
                "Token autentikasi berhasil diteruskan"
            } else {
                "Token tidak ditemukan"
            }
        )
    }
}