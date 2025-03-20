package com.example.repradar.settings

import com.google.firebase.Timestamp

data class UserSettings(
    val userId: String = "",
    val darkModeEnabled: Boolean = false,
    val fontSize: Float = 16f,
    val highContrastEnabled: Boolean = false,
    val language: String = "English",
    val notificationsEnabled: Boolean = true,
    val emailNotificationsEnabled: Boolean = true,
    val pushNotificationsEnabled: Boolean = true,
    val lastUpdated: Timestamp = Timestamp.now()
)