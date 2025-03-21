package com.example.repradar.auth

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel : ViewModel() {
    private val auth: FirebaseAuth = Firebase.auth

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState

    init {
        checkAuthState()
    }

    private fun checkAuthState() {
        val currentUser = auth.currentUser
        _authState.value = if (currentUser != null) {
            AuthState.Authenticated(currentUser)
        } else {
            AuthState.Unauthenticated
        }
    }

    fun createUserWithEmailAndPassword(email: String, password: String, name: String, onComplete: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                Log.d("AuthViewModel", "Attempting to create user with email: $email")

                val methods = auth.fetchSignInMethodsForEmail(email).await()

                if (methods.signInMethods?.isNotEmpty() == true) {
                    Log.d("AuthViewModel", "Email already exists: $email")
                    onComplete(false, "Email already exists. Try a different one or sign in.")
                    return@launch
                }

                val createTask = auth.createUserWithEmailAndPassword(email, password)

                val timeoutJob = viewModelScope.launch {
                    kotlinx.coroutines.delay(10000)
                    if (!createTask.isComplete) {
                        Log.e("AuthViewModel", "User creation timed out")
                        onComplete(false, "Request timed out. This might be due to network issues or reCAPTCHA requirements.")
                    }
                }

                try {
                    val result = createTask.await()
                    timeoutJob.cancel()

                    val profileUpdates = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                        .setDisplayName(name)
                        .build()

                    result.user?.updateProfile(profileUpdates)?.await()

                    Log.d("AuthViewModel", "User creation successful: ${result.user?.uid}, Name: $name")
                    checkAuthState()
                    onComplete(true, null)
                } catch (e: Exception) {
                    timeoutJob.cancel()
                    throw e
                }

            } catch (e: Exception) {
                Log.e("AuthViewModel", "Error creating user: ${e.message}", e)
                val errorMsg = when {
                    e.message?.contains("network") == true -> "Network error: Check your internet connection"
                    e.message?.contains("already in use") == true -> "Email already in use"
                    e.message?.contains("password") == true -> "Password is too weak"
                    e.message?.contains("CAPTCHA") == true -> "Authentication requires reCAPTCHA verification"
                    else -> "Registration failed: ${e.message}"
                }
                onComplete(false, errorMsg)
            }
        }
    }
    fun signInWithEmailAndPassword(email: String, password: String, onComplete: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                auth.signInWithEmailAndPassword(email, password).await()
                checkAuthState()
                onComplete(true, null)
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Error signing in: ${e.message}")
                onComplete(false, e.message)
            }
        }
    }

    fun signOut() {
        auth.signOut()
        checkAuthState()
    }

    fun resetPassword(email: String, onComplete: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                auth.sendPasswordResetEmail(email).await()
                onComplete(true, null)
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Error resetting password: ${e.message}")
                onComplete(false, e.message)
            }
        }
    }
    fun getGoogleSignInClient(context: Context, webClientId: String): GoogleSignInClient {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(webClientId)
            .requestEmail()
            .build()

        return GoogleSignIn.getClient(context, gso)
    }

    fun firebaseAuthWithGoogle(idToken: String, onComplete: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                auth.signInWithCredential(credential).await()
                checkAuthState()
                onComplete(true, null)
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Google sign in failed: ${e.message}")
                onComplete(false, e.message)
            }
        }
    }
}