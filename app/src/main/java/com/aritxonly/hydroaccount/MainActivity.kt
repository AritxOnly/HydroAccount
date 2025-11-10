package com.aritxonly.hydroaccount

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.aritxonly.hydroaccount.ui.HydroAccountApp
import com.aritxonly.hydroaccount.ui.MainScreen
import com.aritxonly.hydroaccount.ui.main.MainViewModel
import com.aritxonly.hydroaccount.ui.main.MainViewModelFactory
import com.aritxonly.hydroaccount.ui.theme.HydroAccountTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels {
        MainViewModelFactory(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HydroAccountTheme {
                HydroAccountApp(viewModel)
            }
        }
    }
}