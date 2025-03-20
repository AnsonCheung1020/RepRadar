package com.example.repradar.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.repradar.settings.UserSettings

@Composable
fun HomeScreen(
    userSettings: UserSettings = UserSettings(),
    userName: String = "User"
) {
    Logo()
    WelcomeBar(userName = userName)
    KeyboardPicker(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentWidth(Alignment.CenterHorizontally)
            .offset(y = 140.dp)
    )
    SearchBar(
        modifier = Modifier
            .fillMaxHeight()
            .wrapContentHeight(Alignment.CenterVertically)
    )
}

@Composable
fun CalendarScreen(
    userName: String = "User"
) {
    Logo()
    WelcomeBar(userName = userName)
    CalendarViewComposable(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .wrapContentHeight(Alignment.CenterVertically)
            .wrapContentWidth(Alignment.CenterHorizontally)
    )
}