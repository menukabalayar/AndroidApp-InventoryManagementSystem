package com.example.c37b

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.c37b.ui.screens.*
import com.example.c37b.ui.theme.C37BTheme
import com.example.c37b.ui.viewmodels.AuthViewModel
import com.example.c37b.ui.viewmodels.InventoryViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            C37BTheme {
                InventoryApp()
            }
        }
    }
}

@Composable
fun InventoryApp() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val inventoryViewModel: InventoryViewModel = viewModel()

    val currentUser = authViewModel.currentUser

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        composable("login") {
            LoginScreen(
                onNavigateToRegister = { navController.navigate("register") },
                onLoginSuccess = {
                    navController.navigate("dashboard") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                viewModel = authViewModel
            )
        }

        composable("register") {
            RegisterScreen(
                onNavigateToLogin = { navController.navigate("login") },
                onRegisterSuccess = {
                    navController.navigate("dashboard") {
                        popUpTo("register") { inclusive = true }
                    }
                },
                viewModel = authViewModel
            )
        }

        composable("dashboard") {
            DashboardScreen(
                onNavigateToProducts = { navController.navigate("products") },
                onNavigateToTransactions = { navController.navigate("transactions") },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate("login") {
                        popUpTo("dashboard") { inclusive = true }
                    }
                },
                inventoryViewModel = inventoryViewModel,
                authViewModel = authViewModel
            )
        }

        composable("products") {
            ProductListScreen(
                onBack = { navController.popBackStack() },
                viewModel = inventoryViewModel
            )
        }

        composable("transactions") {
            TransactionHistoryScreen(
                onBack = { navController.popBackStack() },
                viewModel = inventoryViewModel
            )
        }
    }
}
