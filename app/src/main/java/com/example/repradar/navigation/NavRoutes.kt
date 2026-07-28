package com.example.repradar.navigation

sealed class NavRoutes(val route: String) {
    object Home : NavRoutes("home")
    object Analytics : NavRoutes("analytics")
    object Tracking : NavRoutes("tracking/{workoutLogId}") {
        fun createRoute(workoutLogId: String) = "tracking/$workoutLogId"
    }
    object Calendar : NavRoutes("calendar")
    object Settings : NavRoutes("settings")
    object Auth : NavRoutes("auth")
    object Splash : NavRoutes("splash")
    object Progress: NavRoutes("progress")
    object ProgressNavigation: NavRoutes("progressNavigation")
    object AddProgress : NavRoutes("addProgress")
    object OneRepMax: NavRoutes("oneRepMax")
    object CameraScreen: NavRoutes("camera")
}