// app/src/main/java/com/example/repradar/MainActivity.kt
package com.example.repradar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.repradar.navigation.BottomNavItem
import com.example.repradar.navigation.NavRoutes
import com.example.repradar.ui.AnalyticsScreen
import com.example.repradar.ui.CalendarScreen
import com.example.repradar.ui.HomeScreen
import com.example.repradar.ui.TrackingScreen
import com.example.repradar.ui.theme.MyApplicationTheme
import com.example.repradar.ui.SettingsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyAppContent()
        }
    }
}

@Composable
fun MyAppContent() {
    var darkModeEnabled by remember { mutableStateOf(false) }
    var fontSize by remember { mutableStateOf(16f) }

    MyApplicationTheme(darkTheme = darkModeEnabled, fontSize = fontSize) {
        val navController = rememberNavController()
        val bottomNavItems = listOf(
            BottomNavItem.Home,
            BottomNavItem.Analytics,
            BottomNavItem.Tracking,
            BottomNavItem.Calendar,
            BottomNavItem.Settings
        )

        Scaffold(
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = Color.Black
                ) {
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentRoute = navBackStackEntry?.destination?.route

                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = NavRoutes.Home.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(NavRoutes.Home.route) { HomeScreen() }
                composable(NavRoutes.Analytics.route) { AnalyticsScreen(navController = navController) }
                composable(NavRoutes.Tracking.route) { backStackEntry ->
                    val workoutLogId = backStackEntry.arguments?.getString("workoutLogId") ?: ""
                    TrackingScreen(navController = navController, workoutLogId = workoutLogId)
                }
                composable(NavRoutes.Calendar.route) { CalendarScreen() }
                composable(NavRoutes.Settings.route) {
                    SettingsScreen(
                        darkModeEnabled = darkModeEnabled,
                        onDarkModeChange = { darkModeEnabled = it },
                        fontSize = fontSize,
                        onFontSizeChange = { fontSize = it }
                    )
                }
            }
        }
    }
}