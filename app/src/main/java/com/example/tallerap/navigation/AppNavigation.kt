package com.example.tallerap.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.tallerap.ui.screens.*

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) { HomeScreen(navController) }
        composable(Screen.Clients.route) { ClientsScreen(navController) }
        composable(Screen.Vehicles.route) { VehiclesScreen(navController) }
        composable(
            route = Screen.Services.route,
            arguments = listOf(navArgument("vehiculoId") { type = NavType.StringType })
        ) { backStackEntry ->
            val vehiculoId = backStackEntry.arguments?.getString("vehiculoId") ?: ""
            ServicesScreen(navController = navController, vehiculoId = vehiculoId)
        }
        composable(Screen.Profile.route) { ProfileScreen(navController) }
        composable(Screen.Settings.route) { SettingsScreen(navController) }
        composable(Screen.Help.route) { HelpScreen(navController) }
        composable(Screen.ImportExportDB.route) { ImportExportDBScreen(navController) }
        composable(Screen.AddClient.route) { AddClientScreen(navController) }
        composable(Screen.Tecnicos.route) { TecnicosScreen(navController = navController) }
        composable(Screen.About.route) { AboutScreen(navController) }
        composable(Screen.AppFunctionsHelp.route) { AppFunctionsHelpScreen(navController) }
        
        composable(
            route = Screen.ClientDetail.route,
            arguments = listOf(navArgument("clientId") { type = NavType.StringType })
        ) { backStackEntry ->
            val clientId = backStackEntry.arguments?.getString("clientId") ?: ""
            ClientDetailScreen(navController = navController, clientId = clientId)
        }
        
        composable(
            route = Screen.VehicleDetail.route,
            arguments = listOf(navArgument("vehicleId") { type = NavType.StringType })
        ) { backStackEntry ->
            val vehicleId = backStackEntry.arguments?.getString("vehicleId") ?: ""
            VehicleDetailScreen(navController = navController, vehicleId = vehicleId)
        }
        
        composable(
            route = Screen.AddService.route,
            arguments = listOf(navArgument("vehicleId") { type = NavType.StringType })
        ) { backStackEntry ->
            val vehicleId = backStackEntry.arguments?.getString("vehicleId") ?: ""
            AddServiceScreen(navController = navController, vehicleId = vehicleId)
        }
        
        composable(
            route = Screen.EditService.route,
            arguments = listOf(navArgument("serviceId") { type = NavType.StringType })
        ) { backStackEntry ->
            val serviceId = backStackEntry.arguments?.getString("serviceId") ?: ""
            EditServiceScreen(navController = navController, serviceId = serviceId)
        }
        
        composable(
            route = Screen.ServicesHistory.route
        ) {
            ServicesHistoryScreen(navController = navController)
        }
    }
}