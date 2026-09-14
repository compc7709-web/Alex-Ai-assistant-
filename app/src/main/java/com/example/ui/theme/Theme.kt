package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AlexDarkColorScheme = darkColorScheme(
    primary = AlexPrimary,
    secondary = AlexSecondary,
    tertiary = AlexTertiary,
    background = AlexBackground,
    surface = AlexSurface,
    surfaceVariant = AlexSurfaceVariant,
    error = AlexError,
    onPrimary = AlexBackground,
    onSecondary = AlexBackground,
    onBackground = AlexTextPrimary,
    onSurface = AlexTextPrimary
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AlexDarkColorScheme,
        typography = Typography,
        content = content
    )
}
