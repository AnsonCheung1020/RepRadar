package com.example.repradar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp

// High contrast color schemes
private val highContrastLightColorScheme = lightColorScheme(
    primary = Color(0xFF0000C0),
    onPrimary = Color.White,
    secondary = Color(0xFF990000),
    onSecondary = Color.White,
    background = Color.White,
    onBackground = Color.Black,
    surface = Color(0xFFF0F0F0),
    onSurface = Color.Black,
    error = Color(0xFFB00020),
    onError = Color.White
)

private val highContrastDarkColorScheme = darkColorScheme(
    primary = Color(0xFF7F7FFF),
    onPrimary = Color.Black,
    secondary = Color(0xFFFF7F7F),
    onSecondary = Color.Black,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color(0xFF202020),
    onSurface = Color.White,
    error = Color(0xFFFF6666),
    onError = Color.Black
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean,
    fontSize: Float,
    language: String = "English",
    highContrast: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = when {
        highContrast && darkTheme -> highContrastDarkColorScheme
        highContrast -> highContrastLightColorScheme
        darkTheme -> darkColorScheme()
        else -> lightColorScheme()
    }

    val typography = Typography(
        bodyLarge = TextStyle(fontSize = fontSize.sp),
        bodyMedium = TextStyle(fontSize = (fontSize - 2).sp),
        bodySmall = TextStyle(fontSize = (fontSize - 4).sp),
        titleLarge = TextStyle(fontSize = (fontSize + 4).sp),
        titleMedium = TextStyle(fontSize = (fontSize + 2).sp),
        titleSmall = TextStyle(fontSize = fontSize.sp),
        labelLarge = TextStyle(fontSize = fontSize.sp),
        labelMedium = TextStyle(fontSize = (fontSize - 2).sp),
        labelSmall = TextStyle(fontSize = (fontSize - 4).sp),
    )

    MaterialTheme(
        colorScheme = colors,
        typography = typography,
        content = content
    )
}