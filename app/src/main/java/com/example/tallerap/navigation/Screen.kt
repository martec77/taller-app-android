package com.example.tallerap.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Clients : Screen("clients")
    object Vehicles : Screen("vehicles")
    object Services : Screen("services/{vehiculoId}")
    object Profile : Screen("profile")
    object Settings : Screen("settings")
    object Help : Screen("help")
    object ImportExportDB : Screen("import_export_db")
    object ClientDetail : Screen("client_detail/{clientId}")
    object VehicleDetail : Screen("vehicle_detail/{vehicleId}")
    object AddService : Screen("add_service/{vehicleId}")
    object EditService : Screen("edit_service/{serviceId}")
    object AddClient : Screen("add_client")
    object Tecnicos : Screen("tecnicos")
    object ServicesHistory : Screen("services_history")
    object About : Screen("about")
    object AppFunctionsHelp : Screen("app_functions_help")

    fun createRoute(vararg params: String): String {
        var result = route
        params.forEach { param ->
            result = result.replaceFirst(Regex("""\{[^/]+\}"""), param)
        }
        return result
    }
} 