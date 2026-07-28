package com.example.repradar.ui


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue



class TrackingViewModel : ViewModel(){
    var time by mutableStateOf(0)
        private set

    private var isRunning = false

    fun startStopwatch(){
        if (isRunning) {
            return
        }
        isRunning = true
        viewModelScope.launch{
            while (isRunning){
                delay(1000L)
                time++
            }
        }


    }
    fun stopStopwatch(){
        isRunning = false
    }
    fun resetStopwatch(){
        isRunning = false
        time = 0
    }



}