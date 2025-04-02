package com.example.repradar.profile

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class ProfileViewModel : ViewModel() {
    private val profileManager = ProfileManager()
    private val auth = FirebaseAuth.getInstance()

    private val _profileState = MutableStateFlow<ProfileState>(ProfileState.Loading)
    val profileState: StateFlow<ProfileState> = _profileState

    private val _profilePictureUri = MutableStateFlow<Uri?>(null)
    val profilePictureUri: StateFlow<Uri?> = _profilePictureUri

    private val _currentName = MutableStateFlow("")
    val currentName: StateFlow<String> = _currentName

    private val _profileUpdateState = MutableStateFlow<ProfileUpdateState>(ProfileUpdateState.Idle)
    val profileUpdateState: StateFlow<ProfileUpdateState> = _profileUpdateState

    private val _passwordChangeState = MutableStateFlow<PasswordChangeState>(PasswordChangeState.Idle)
    val passwordChangeState: StateFlow<PasswordChangeState> = _passwordChangeState

    init {
        loadProfile()
    }

    private fun loadProfile() {
        val user = auth.currentUser
        if (user != null) {
            _currentName.value = user.displayName ?: ""
            _profileState.value = ProfileState.Loaded(user.displayName ?: "", user.email ?: "")
        } else {
            _profileState.value = ProfileState.Error("User not logged in")
        }
    }

    fun loadProfilePicture(context: Context) {
        viewModelScope.launch {
            try {
                val pictureUri = profileManager.getProfilePicture(context)
                _profilePictureUri.value = pictureUri
            } catch (e: Exception) {
                // Handle error silently - profile picture will remain null
                Log.e("ProfileViewModel", "Error loading profile picture: ${e.message}")
            }
        }
    }

    fun updateProfilePicture(imageUri: Uri) {
        viewModelScope.launch {
            _profileUpdateState.value = ProfileUpdateState.Updating
            try {
                val downloadUrl = profileManager.saveProfilePicture(imageUri)
                if (downloadUrl != null) {
                    _profilePictureUri.value = Uri.parse(downloadUrl)
                    _profileUpdateState.value = ProfileUpdateState.Success("Profile picture updated")
                } else {
                    _profileUpdateState.value = ProfileUpdateState.Error("Failed to update profile picture")
                }
            } catch (e: Exception) {
                _profileUpdateState.value = ProfileUpdateState.Error("Error: ${e.message}")
            }
        }
    }

    fun updateDisplayName(newName: String) {
        if (newName.isBlank()) {
            _profileUpdateState.value = ProfileUpdateState.Error("Name cannot be empty")
            return
        }

        viewModelScope.launch {
            _profileUpdateState.value = ProfileUpdateState.Updating

            try {
                // Add a timeout of 10 seconds to prevent hanging
                val success = withTimeoutOrNull(10000) {
                    profileManager.updateDisplayName(newName)
                } ?: false

                if (success) {
                    _currentName.value = newName
                    _profileState.value = ProfileState.Loaded(newName, auth.currentUser?.email ?: "")
                    _profileUpdateState.value = ProfileUpdateState.Success("Profile updated successfully")
                    // Refresh user in case it changed
                    auth.currentUser?.reload()
                } else {
                    _profileUpdateState.value = ProfileUpdateState.Error("Failed to update profile")
                }
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error updating name: ${e.message}")
                _profileUpdateState.value = ProfileUpdateState.Error("Error: ${e.message ?: "Unknown error"}")
            }
        }
    }

    fun changePassword(currentPassword: String, newPassword: String, confirmPassword: String) {
        if (currentPassword.isBlank() || newPassword.isBlank() || confirmPassword.isBlank()) {
            _passwordChangeState.value = PasswordChangeState.Error("All fields are required")
            return
        }

        if (newPassword != confirmPassword) {
            _passwordChangeState.value = PasswordChangeState.Error("New passwords don't match")
            return
        }

        if (newPassword.length < 6) {
            _passwordChangeState.value = PasswordChangeState.Error("Password must be at least 6 characters")
            return
        }

        viewModelScope.launch {
            _passwordChangeState.value = PasswordChangeState.Loading

            try {
                // Add a timeout of 10 seconds to prevent hanging
                val result = withTimeoutOrNull(10000) {
                    profileManager.changePassword(currentPassword, newPassword)
                } ?: Result.failure(Exception("Operation timed out"))

                result.fold(
                    onSuccess = {
                        _passwordChangeState.value = PasswordChangeState.Success("Password changed successfully")
                    },
                    onFailure = { error ->
                        val errorMessage = when {
                            error.message?.contains("password is invalid") == true ->
                                "Current password is incorrect"
                            error.message?.contains("timed out") == true ->
                                "The operation timed out. Please try again later."
                            else -> error.message ?: "Failed to change password"
                        }
                        _passwordChangeState.value = PasswordChangeState.Error(errorMessage)
                    }
                )
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error changing password: ${e.message}")
                _passwordChangeState.value = PasswordChangeState.Error("Error: ${e.message ?: "Unknown error"}")
            }
        }
    }

    fun resetUpdateState() {
        _profileUpdateState.value = ProfileUpdateState.Idle
    }

    fun resetPasswordChangeState() {
        _passwordChangeState.value = PasswordChangeState.Idle
    }
}

sealed class ProfileState {
    object Loading : ProfileState()
    data class Loaded(val displayName: String, val email: String) : ProfileState()
    data class Error(val message: String) : ProfileState()
}

sealed class ProfileUpdateState {
    object Idle : ProfileUpdateState()
    object Updating : ProfileUpdateState()
    data class Success(val message: String) : ProfileUpdateState()
    data class Error(val message: String) : ProfileUpdateState()
}

sealed class PasswordChangeState {
    object Idle : PasswordChangeState()
    object Loading : PasswordChangeState()
    data class Success(val message: String) : PasswordChangeState()
    data class Error(val message: String) : PasswordChangeState()
}