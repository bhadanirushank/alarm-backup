package com.example.mathalarm.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = PlayfulMint,
    secondary = PlayfulOrange,
    tertiary = PlayfulOrange,
    background = PlayfulBg,
    surface = PlayfulCard,
    surfaceVariant = PlayfulCard,
    onPrimary = PlayfulBg,
    onSecondary = PlayfulBg,
    onBackground = White,
    onSurface = White,
    onSurfaceVariant = PlayfulTextMuted,
    error = Red
)

@Composable
fun MathAlarmDarkTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = PlayfulTypography,
        content = content
    )
}

@Composable
fun MathAlarmTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PlayfulTypography,
        content = content
    )
}
