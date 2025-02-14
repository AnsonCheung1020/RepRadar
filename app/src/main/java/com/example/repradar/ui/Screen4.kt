package com.example.repradar.ui

import android.util.Log
import android.widget.CalendarView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import java.util.*

@Composable
fun CalendarViewComposable(modifier: Modifier = Modifier) {
    // State to store the selected date
    var selectedDate by remember { mutableStateOf("") }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth().padding(16.dp)
    ) {
        // Android's CalendarView inside Jetpack Compose
        AndroidView(
            factory = { context ->
                CalendarView(context).apply {
                    setOnDateChangeListener { _, year, month, dayOfMonth ->
                        // Format: yyyy/MM/dd (Month is 0-based, so +1)
                        selectedDate = "$year/${month + 1}/$dayOfMonth"
                        Log.d("Calendar", "Selected date: $selectedDate\n")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        // Display the selected date below the calendar
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (selectedDate.isNotEmpty()) "Selected Date: $selectedDate \n" else "No date selected \n",
        )
        Text(text = "To-do:")
    }
}

