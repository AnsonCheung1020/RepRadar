package com.example.repradar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean,
    fontSize: Float,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) {
        darkColorScheme()
    } else {
        lightColorScheme()
    }

    val typography = Typography(
        bodyLarge = TextStyle(fontSize = fontSize.sp),
        titleLarge = TextStyle(fontSize = (fontSize + 4).sp)
    )

    MaterialTheme(
        colorScheme = colors,
        typography = typography,
        content = content
    )
}
