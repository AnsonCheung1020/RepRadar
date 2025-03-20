package com.example.repradar.navigation

sealed class NavRoutes(val route: String) {
    object Home : NavRoutes("home")
    object Analytics : NavRoutes("analytics")
    object Tracking : NavRoutes("tracking")
    object Calendar : NavRoutes("calendar")
    object Settings : NavRoutes("settings")
    object Auth : NavRoutes("auth")
    object Splash : NavRoutes("splash")
}