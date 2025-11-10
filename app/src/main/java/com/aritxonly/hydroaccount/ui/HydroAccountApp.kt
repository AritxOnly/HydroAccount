package com.aritxonly.hydroaccount.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.aritxonly.hydroaccount.ui.main.MainViewModel

@Composable
fun HydroAccountApp(
    viewModel: MainViewModel
) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = "main"
    ) {
        composable("main") {
            MainScreen(
                viewModel = viewModel,
                onAddClick = { navController.navigate("add") }
            )
        }
        composable("add") {
            AddRecordScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}