package com.example.repradar.profile

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.repradar.auth.AuthViewModel
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

class ProfileManager {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val profilesCollection = firestore.collection("user_profiles")

    // Update user display name - now with fallback to Auth-only updates
    suspend fun updateDisplayName(newName: String): Boolean {
        return try {
            val user = auth.currentUser ?: throw Exception("User not authenticated")

            // Update Firebase Auth profile (this is the most important part)
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(newName)
                .build()

            user.updateProfile(profileUpdates).await()

            try {
                // Try to update Firestore as well (with shorter timeout)
                withTimeout(5000) {
                    // Update Firestore profile document
                    val profileData = mapOf(
                        "displayName" to newName,
                        "updatedAt" to com.google.firebase.Timestamp.now()
                    )

                    profilesCollection.document(user.uid)
                        .set(profileData, com.google.firebase.firestore.SetOptions.merge())
                        .await()
                }
            } catch (e: Exception) {
                // Log but don't fail - we consider the operation successful if Auth was updated
                Log.w("ProfileManager", "Firestore update failed, but Auth profile was updated: ${e.message}")
            }

            // Reload the user to ensure we get the latest data
            user.reload().await()

            // Return true because the Auth profile was updated successfully
            true
        } catch (e: Exception) {
            Log.e("ProfileManager", "Error updating display name: ${e.message}")
            false
        }
    }

    // Get profile picture - simplify to just return null
    // We'll implement this later when we add Firebase Storage dependency
    suspend fun getProfilePicture(context: Context): Uri? {
        return null
    }

    // Save profile picture - simplified version that only returns success
    // We'll implement this later when we add Firebase Storage dependency
    suspend fun saveProfilePicture(imageUri: Uri): String? {
        return null
    }

    // Change password
    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> {
        return try {
            val user = auth.currentUser ?: throw Exception("User not authenticated")
            val email = user.email ?: throw Exception("User email not available")

            // Re-authenticate user before changing password
            val credential = EmailAuthProvider.getCredential(email, currentPassword)
            user.reauthenticate(credential).await()

            // Change password
            user.updatePassword(newPassword).await()

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("ProfileManager", "Error changing password: ${e.message}")
            Result.failure(e)
        }
    }
}