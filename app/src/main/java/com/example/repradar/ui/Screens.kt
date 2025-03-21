package com.example.repradar.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


import com.example.repradar.ui.WelcomeBar
import com.example.repradar.ui.Logo
import com.example.repradar.ui.KeyboardPicker
import com.example.repradar.ui.SearchBar
import com.example.repradar.ui.ToDoTask1
import com.example.repradar.ui.Add


import com.example.repradar.ui.CalendarViewComposable



@Composable
fun HomeScreen() {
    Logo()
    WelcomeBar()
    KeyboardPicker(
        modifier = Modifier
            .fillMaxWidth() // Makes it take full width for proper centering
            .wrapContentWidth(Alignment.CenterHorizontally) // Centers it horizontally
            .offset(y = 140.dp) // Moves it 100dp down
    )
    SearchBar(modifier = Modifier.fillMaxWidth()
        .wrapContentWidth(Alignment.CenterHorizontally)
        .offset(y=410.dp))
    ToDoTask1(modifier = Modifier.fillMaxWidth()
        .wrapContentWidth(Alignment.CenterHorizontally)
        .offset(y=480.dp))
    Add(modifier = Modifier.fillMaxWidth()
        .fillMaxHeight()
        .wrapContentWidth(Alignment.End)
        .wrapContentHeight(Alignment.Bottom)
        .padding(10.dp)
    )
}

@Composable
fun AnalyticsScreen() {
    Text(text = "Analytics Screen")
}

@Composable
fun TrackingScreen() {
    Text(text = "Tracking Screen")
}

@Composable
fun CalendarScreen() {
    Logo()
    WelcomeBar()
    CalendarViewComposable(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .wrapContentHeight(Alignment.CenterVertically)
            .wrapContentWidth(Alignment.CenterHorizontally)
    )
}

@Composable
fun SettingsScreen() {
    Text(text = "Settings Screen")
}
