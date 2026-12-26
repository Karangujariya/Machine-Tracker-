package com.example.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BentoGridColorScheme = lightColorScheme(
    primary = BentoPurple,
    onPrimary = Color.White,
    primaryContainer = BentoPurpleLight,
    onPrimaryContainer = BentoPurpleDark,
    secondary = BentoBlueAccent,
    onSecondary = Color.White,
    secondaryContainer = BentoCardBlue,
    onSecondaryContainer = BentoBlueBadgeText,
    tertiary = BentoPurpleDark,
    onTertiary = Color.White,
    background = BentoBg,
    onBackground = BentoTextPrimary,
    surface = BentoCardBg,
    onSurface = BentoTextPrimary,
    surfaceVariant = BentoCardLavender,
    onSurfaceVariant = BentoTextSecondary,
    outline = BentoBorder,
    outlineVariant = BentoBorderLight,
    error = BentoAlertRed,
    onError = Color.White
)

private val BentoDarkColorScheme = darkColorScheme(
    primary = BentoPurpleMid,
    onPrimary = BentoPurpleDark,
    primaryContainer = BentoPurpleDark,
    onPrimaryContainer = BentoPurpleLight,
    secondary = BentoBlueAccent,
    onSecondary = Color.White,
    secondaryContainer = BentoBlueBadgeText,
    onSecondaryContainer = BentoBlueBadgeBg,
    tertiary = BentoPurpleLight,
    onTertiary = BentoPurpleDark,
    background = Color(0xFF141218),
    onBackground = Color(0xFFE6E1E5),
    surface = Color(0xFF1D1B20),
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = Color(0xFF2B2930),
    onSurfaceVariant = Color(0xFFCAC4D0),
    outline = Color(0xFF49454F),
    outlineVariant = Color(0xFF322F37),
    error = BentoAlertRed,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Default to clean Bento Grid light theme
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) BentoDarkColorScheme else BentoGridColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

