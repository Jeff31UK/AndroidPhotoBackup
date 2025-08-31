package com.example.myapplication.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ui.screen.AddEditDestinationScreen
import com.example.myapplication.ui.screen.HomeScreen

@Composable
fun PhotoBackupNavigation(
    navController: NavHostController = rememberNavController(),
    onRequestPermissions: () -> Unit,
    hasPermissions: Boolean = false
) {
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                onNavigateToAddDestination = {
                    navController.navigate("add_destination")
                },
                onNavigateToEditDestination = { destinationId ->
                    navController.navigate("edit_destination/$destinationId")
                },
                onRequestPermissions = onRequestPermissions,
                hasPermissions = hasPermissions
            )
        }
        
        composable("add_destination") {
            AddEditDestinationScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                isEditMode = false
            )
        }
        
        composable("edit_destination/{destinationId}") {
            AddEditDestinationScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                isEditMode = true
            )
        }
    }
}