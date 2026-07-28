package com.example.repradar.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.repradar.repository.FirestoreRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.content.Context
import android.net.Uri
import java.io.File

class ProgressViewModel : ViewModel() {

    private val firestoreRepository = FirestoreRepository(
        com.google.firebase.firestore.FirebaseFirestore.getInstance()
    )

    private val _progressEntries = MutableStateFlow<List<ProgressEntry>>(emptyList())
    val progressEntries: StateFlow<List<ProgressEntry>> = _progressEntries

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    // Current progress data being entered
    private val _currentProgressData = MutableStateFlow(ProgressData(0, OneRepMax()))
    val currentProgressData: StateFlow<ProgressData> = _currentProgressData

    private val auth = FirebaseAuth.getInstance()

    private val _currentPhotoUri = MutableStateFlow<Uri?>(null)
    val currentPhotoUri: StateFlow<Uri?> = _currentPhotoUri

    init {
        loadProgressEntries()
    }

    fun setProgressPhoto(photoUri: Uri?){
        _currentPhotoUri.value = photoUri
    }

    fun loadProgressEntries() {
        val userId = auth.currentUser?.uid ?: return
        _isLoading.value = true
        _error.value = null

        viewModelScope.launch {
            try {
                val entries = firestoreRepository.getProgressEntry(userId)
                _progressEntries.value = entries
            } catch (e: Exception) {
                _error.value = "Failed to load progress: ${e.message}"
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateProgressData(data: ProgressData) {
        _currentProgressData.value = data
    }

    fun updateOneRepMax(oneRepMax: OneRepMax) {
        _currentProgressData.value = _currentProgressData.value.copy(oneRepMax = oneRepMax)
    }


    fun saveProgressEntry(context: Context) {
        val userId = auth.currentUser?.uid ?: return
        _isLoading.value = true

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val currentDate = dateFormat.format(Date())

        viewModelScope.launch {
            try {
                // Upload photo if available
                var photoUrl: String? = null
                _currentPhotoUri.value?.let { uri ->
                    photoUrl = firestoreRepository.uploadProgressPhoto(userId, uri, context)
                }

                val progressData = _currentProgressData.value
                val progressEntry = ProgressEntry(
                    id = firestoreRepository.generateUniqueId(),
                    date = currentDate,
                    weight = progressData.weight,
                    hasImage = photoUrl != null,
                    imageUrl = photoUrl,
                    oneRepMax = progressData.oneRepMax
                )

                firestoreRepository.addProgressEntry(userId, progressEntry)
                _currentPhotoUri.value = null
                loadProgressEntries()
            } catch (e: Exception) {
                _error.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteProgressEntries(id:String){
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch{
            try{
                val success = firestoreRepository.deleteProgressEntry(userId, id)
                if (success){
                    loadProgressEntries()
                }
            } catch(e:Exception){
                _error.value = "Error deleteing entry : ${e.message}"
            }

        }



    }
    fun refresh(){
        val userId = auth.currentUser?.uid?: return
        viewModelScope.launch{
            try{
                val updatedValue = firestoreRepository.getProgressEntry(userId)
                _progressEntries.value = updatedValue



            } catch(e:Exception){
                _error.value = "Error refreshing entry ${e.message}"
            }

        }
    }
}