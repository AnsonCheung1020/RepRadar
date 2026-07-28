package com.example.repradar

import android.Manifest
import android.content.pm.PackageManager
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
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.repradar.auth.AuthState
import com.example.repradar.auth.AuthViewModel
import com.example.repradar.navigation.BottomNavItem
import com.example.repradar.navigation.NavRoutes
import com.example.repradar.profile.ProfileViewModel
import com.example.repradar.settings.SettingsViewModel
import com.example.repradar.ui.AnalyticsScreen
import com.example.repradar.ui.CalendarScreen
import com.example.repradar.ui.HomeScreen
import com.example.repradar.ui.TrackingScreen
import com.example.repradar.ui.ProgressScreen
import com.example.repradar.ui.theme.MyApplicationTheme
import com.example.repradar.ui.SettingsScreen
import com.example.repradar.ui.auth.ForgotPasswordScreen
import com.example.repradar.ui.auth.LoginScreen
import com.example.repradar.ui.auth.RegisterScreen
import com.example.repradar.ui.profile.ChangePasswordScreen
import com.example.repradar.ui.profile.EditProfileScreen
import com.example.repradar.ui.TodoViewModel
import com.example.repradar.ui.TrackingViewModel
import com.example.repradar.ui.AddProgressScreen
import com.example.repradar.ui.OneRepMaxScreen
import com.example.repradar.ui.ProgressData
import com.example.repradar.ui.OneRepMax
import com.example.repradar.ui.ProgressViewModel
import com.example.repradar.ui.CameraScreen
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.FirebaseApp
// Logcat window in Android Studio helps you debug your app by displaying logs from your device in real time

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // assume users will accepts -> if not need a complete version
        if(!hasRequiredPermissions()){
            ActivityCompat.requestPermissions(
                this, CAMERAX_PERMISSIONS,0
            )
        }

        // Initialize Firebase
        FirebaseApp.initializeApp(this)

        setContent {
            MyAppContent()
        }
    }

    private fun hasRequiredPermissions(): Boolean{
        return CAMERAX_PERMISSIONS.all{
            ContextCompat.checkSelfPermission(
                applicationContext,
                it
            ) == PackageManager.PERMISSION_GRANTED
        }
    }


    // request camera permission from users
    companion object{
        private val CAMERAX_PERMISSIONS = arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO,
        )
    }



}


@Composable
fun MyAppContent() {
    val authViewModel: AuthViewModel = viewModel()
    val settingsViewModel: SettingsViewModel = viewModel()
    val profileViewModel: ProfileViewModel = viewModel()
    val todoViewModel: TodoViewModel = viewModel()
    val trackingViewModel: TrackingViewModel = viewModel()
    val progressViewModel: ProgressViewModel = viewModel()
    val authState by authViewModel.authState.collectAsState()
    val userSettings by settingsViewModel.userSettings.collectAsState()

    MyApplicationTheme(
        darkTheme = userSettings.darkModeEnabled,
        fontSize = userSettings.fontSize,
        language = userSettings.language,
        highContrast = userSettings.highContrastEnabled
    ) {
        val navController = rememberNavController()

        // Update settings when user changes
        LaunchedEffect(authState) {
            if (authState is AuthState.Authenticated) {
                val userId = (authState as AuthState.Authenticated).user.uid
                settingsViewModel.loadUserSettings(userId)
            }
        }

        // Observe auth state and navigate accordingly
        LaunchedEffect(authState) {
            when (authState) {
                is AuthState.Authenticated -> {
                    if (navController.currentDestination?.route?.startsWith("auth") == true) {
                        navController.navigate(NavRoutes.Home.route) {
                            popUpTo(NavRoutes.Auth.route) {
                                inclusive = true
                            }
                        }
                    }
                }
                is AuthState.Unauthenticated -> {
                    navController.navigate(NavRoutes.Auth.route + "/login") {
                        popUpTo(navController.graph.id) {
                            inclusive = true
                        }
                    }
                }
                else -> {} // Loading state
            }
        }

        Scaffold(
            bottomBar = {
                if (authState is AuthState.Authenticated &&
                    !isProfileScreen(navController)) {
                    val bottomNavItems = listOf(
                        BottomNavItem.Home,
                        BottomNavItem.Analytics,
                        BottomNavItem.Tracking,
                        BottomNavItem.Calendar,
                        BottomNavItem.Settings
                    )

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
                                    if (item == BottomNavItem.Tracking) {
                                        navController.navigate(NavRoutes.Tracking.createRoute("default")) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true

                                        }
                                    }

                                    else{
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = if (authState is AuthState.Loading) NavRoutes.Splash.route else NavRoutes.Auth.route + "/login",
                modifier = Modifier.padding(innerPadding)
            ) {
                // Auth routes
                composable(NavRoutes.Auth.route + "/login") {
                    LoginScreen(
                        authViewModel = authViewModel,
                        onNavigateToRegister = {
                            navController.navigate(NavRoutes.Auth.route + "/register")
                        },
                        onNavigateToForgotPassword = {
                            navController.navigate(NavRoutes.Auth.route + "/forgotPassword")
                        }
                    )
                }

                composable(NavRoutes.Auth.route + "/register") {
                    RegisterScreen(
                        authViewModel = authViewModel,
                        onNavigateToLogin = {
                            navController.navigate(NavRoutes.Auth.route + "/login") {
                                popUpTo(NavRoutes.Auth.route) {
                                    inclusive = true
                                }
                            }
                        }
                    )
                }

                composable(NavRoutes.Auth.route + "/forgotPassword") {
                    ForgotPasswordScreen(
                        authViewModel = authViewModel,
                        onNavigateBack = {
                            navController.navigateUp()
                        }
                    )
                }

                // Main app routes
                composable(NavRoutes.Home.route) {
                    HomeScreen(
                        userSettings = userSettings,
                        userName = (authState as? AuthState.Authenticated)?.user?.displayName ?: "User"
                    )
                }
                composable(NavRoutes.Analytics.route) {
                    AnalyticsScreen(
                        navController = navController,
                        userId = (authState as? AuthState.Authenticated)?.user?.uid ?: "",
                        userName = (authState as? AuthState.Authenticated)?.user?.displayName ?: "User",
                        trackingViewModel= trackingViewModel
                    )
                }
                composable(NavRoutes.Tracking.route) { backStackEntry ->
                    val workoutLogId = backStackEntry.arguments?.getString("workoutLogId")
                    if (workoutLogId != null) {
                        TrackingScreen(navController = navController, workoutLogId = workoutLogId,
                            userName = (authState as? AuthState.Authenticated)?.user?.displayName ?: "User", trackingViewModel= trackingViewModel )
                    } else {
                        // Handle the case where workoutLogId is null
                        Text("Error: Workout Log ID is missing")
                    }
                }
                composable(NavRoutes.Calendar.route) {
                    CalendarScreen(
                        userName = (authState as? AuthState.Authenticated)?.user?.displayName ?: "User",
                        todoViewModel = todoViewModel
                    )
                }
                composable(NavRoutes.Settings.route) {
                    SettingsScreen(
                        darkModeEnabled = userSettings.darkModeEnabled,
                        onDarkModeChange = { darkModeEnabled ->
                            settingsViewModel.updateSettings(
                                userSettings.copy(darkModeEnabled = darkModeEnabled)
                            )
                        },
                        fontSize = userSettings.fontSize,
                        onFontSizeChange = { fontSize ->
                            settingsViewModel.updateSettings(
                                userSettings.copy(fontSize = fontSize)
                            )
                        },
                        highContrastMode = userSettings.highContrastEnabled,
                        onHighContrastChange = { highContrast ->
                            settingsViewModel.updateSettings(
                                userSettings.copy(highContrastEnabled = highContrast)
                            )
                        },
                        language = userSettings.language,
                        onLanguageChange = { language ->
                            settingsViewModel.updateSettings(
                                userSettings.copy(language = language)
                            )
                        },
                        notificationsEnabled = userSettings.notificationsEnabled,
                        onNotificationsEnabledChange = { enabled ->
                            settingsViewModel.updateSettings(
                                userSettings.copy(notificationsEnabled = enabled)
                            )
                        },
                        emailNotifications = userSettings.emailNotificationsEnabled,
                        onEmailNotificationsChange = { enabled ->
                            settingsViewModel.updateSettings(
                                userSettings.copy(emailNotificationsEnabled = enabled)
                            )
                        },
                        pushNotifications = userSettings.pushNotificationsEnabled,
                        onPushNotificationsChange = { enabled ->
                            settingsViewModel.updateSettings(
                                userSettings.copy(pushNotificationsEnabled = enabled)
                            )
                        },
                        userName = (authState as? AuthState.Authenticated)?.user?.displayName ?: "User",
                        userEmail = (authState as? AuthState.Authenticated)?.user?.email ?: "user@example.com",
                        onSignOut = {
                            todoViewModel.reset()
                            authViewModel.signOut()
                        },
                        navController = navController
                    )
                }

                // Profile routes
                composable("profile/edit") {
                    EditProfileScreen(
                        onNavigateBack = {
                            navController.navigateUp()
                        },
                        profileViewModel = profileViewModel
                    )
                }

                composable("profile/change-password") {
                    ChangePasswordScreen(
                        onNavigateBack = {
                            navController.navigateUp()
                        },
                        profileViewModel = profileViewModel
                    )
                }

                composable(NavRoutes.Splash.route) {
                    Text("Loading...")
                }
                composable(NavRoutes.Progress.route) {
                    val progressViewModel: ProgressViewModel = viewModel()
                    ProgressScreen(
                        progressViewModel = progressViewModel,
                        navController = navController,

                    )
                }

                composable(NavRoutes.AddProgress.route) {

                    val progressData by progressViewModel.currentProgressData.collectAsState()

                    AddProgressScreen(
                        navController = navController,
                        onSave = { newData ->
                            progressViewModel.updateProgressData(newData)
                            navController.navigate(NavRoutes.OneRepMax.route)



                        }
                    )
                }
                // they should share same ViewModel for consistent data

                composable(NavRoutes.OneRepMax.route) {

                    val progressData by progressViewModel.currentProgressData.collectAsState()
                    val context = LocalContext.current

                    OneRepMaxScreen(
                        navController = navController,
                        initialValues = progressData.oneRepMax,
                        onSave = { newMax ->
                            progressViewModel.updateOneRepMax(newMax)
                            progressViewModel.saveProgressEntry(context)
                            navController.navigate(NavRoutes.Progress.route)
                            }
                    )
                }

                composable(NavRoutes.CameraScreen.route){
                    CameraScreen(
                        onNavigateBack = {navController.navigateUp()},
                        onPhotoTaken = { uri ->
                            progressViewModel.setProgressPhoto(uri)
                            navController.navigateUp()

                        }


                    )
                }






            }
        }
    }
}

/**
 * Helper function to check if the current screen is a profile-related screen
 * We don't want to show the bottom navigation on these screens
 */
@Composable
private fun isProfileScreen(navController: NavHostController): Boolean {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ""

    return currentRoute.startsWith("profile/")
}