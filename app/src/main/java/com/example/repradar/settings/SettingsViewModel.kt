package com.example.repradar.settings

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class SettingsViewModel : ViewModel() {
    private val firestore = FirebaseFirestore.getInstance()
    private val settingsCollection = firestore.collection("user_settings")

    private val _userSettings = MutableStateFlow(UserSettings())
    val userSettings: StateFlow<UserSettings> = _userSettings

    fun loadUserSettings(userId: String) {
        viewModelScope.launch {
            try {
                val document = settingsCollection.document(userId).get().await()
                if (document.exists()) {
                    val settings = document.toObject(UserSettings::class.java)
                    if (settings != null) {
                        _userSettings.value = settings.copy(userId = userId)
                        Log.d("SettingsViewModel", "Loaded settings for user $userId")
                    }
                } else {
                    // Create default settings for new user
                    val defaultSettings = UserSettings(userId = userId)
                    _userSettings.value = defaultSettings
                    saveSettings(defaultSettings)
                    Log.d("SettingsViewModel", "Created default settings for new user $userId")
                }
            } catch (e: Exception) {
                Log.e("SettingsViewModel", "Error loading settings: ${e.message}")
            }
        }
    }

    fun updateSettings(settings: UserSettings) {
        _userSettings.value = settings
        saveSettings(settings)
    }

    private fun saveSettings(settings: UserSettings) {
        viewModelScope.launch {
            try {
                val updatedSettings = settings.copy(
                    lastUpdated = Timestamp.now()
                )
                settingsCollection.document(settings.userId).set(updatedSettings).await()
                Log.d("SettingsViewModel", "Saved settings for user ${settings.userId}")
            } catch (e: Exception) {
                Log.e("SettingsViewModel", "Error saving settings: ${e.message}")
            }
        }
    }
}