package com.example.repradar.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    object Home : BottomNavItem(
        route = NavRoutes.Home.route,
        label = "Home",
        icon = Icons.Default.Home
    )

    object Analytics : BottomNavItem(
        route = NavRoutes.Analytics.route,
        label = "Analytics",
        icon = Icons.Default.Analytics
    )

    object Tracking : BottomNavItem(
        route = NavRoutes.Tracking.route,
        label = "Tracking",
        icon = Icons.Default.Search
    )

    object Calendar : BottomNavItem(
        route = NavRoutes.Calendar.route,
        label = "Calendar",
        icon = Icons.Default.CalendarToday
    )

    object Settings : BottomNavItem(
        route = NavRoutes.Settings.route,
        label = "Settings",
        icon = Icons.Default.Settings
    )
}
