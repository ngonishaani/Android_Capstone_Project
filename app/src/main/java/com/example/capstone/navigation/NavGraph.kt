package com.example.capstone.navigation

import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.capstone.triviaViewModel
import com.example.capstone.ui.Screens.DetailsScreen
import com.example.capstone.ui.Screens.HomeScreen
import com.example.capstone.ui.Screens.SplashScreen

@Composable
fun NavGraph(vm: triviaViewModel) {
    val navController = rememberNavController()
    var showSplash by remember { mutableStateOf(true) }

    if (showSplash) {
        SplashScreen(onFinished = { showSplash = false })
    } else {
        NavHost(navController = navController, startDestination = "Home") {
            composable("Home") {
                HomeScreen(triviaViewModel = vm, navController = navController)
            }
            composable("Details") {
                DetailsScreen(triviaViewModel = vm)
            }
        }
    }
}