package com.example.repradar.navigation

sealed class NavRoutes(val route: String) {
    object Home : NavRoutes("home")
    object Analytics : NavRoutes("analytics")
    object Tracking : NavRoutes("tracking")
    object Calendar : NavRoutes("calendar")
    object Settings : NavRoutes("settings")
}
