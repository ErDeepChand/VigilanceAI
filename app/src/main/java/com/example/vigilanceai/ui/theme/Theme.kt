package com.example.vigilanceai.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF3498db),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEAF2F8),
    onPrimaryContainer = Color(0xFF1B4F72),
    secondary = Color(0xFF2ECC71),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD5F5E3),
    onSecondaryContainer = Color(0xFF186A3B),
    tertiary = Color(0xFFF39C12),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFDEDD4),
    onTertiaryContainer = Color(0xFF7E5109),
    error = Color(0xFFE74C3C),
    onError = Color.White,
    errorContainer = Color(0xFFFADBD8),
    onErrorContainer = Color(0xFF943126),
    background = Color(0xFFFDFEFE),
    onBackground = Color.Black,
    surface = Color(0xFFFDFEFE),
    onSurface = Color.Black
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF85C1E9),
    onPrimary = Color(0xFF1B4F72),
    primaryContainer = Color(0xFF2C3E50),
    onPrimaryContainer = Color(0xFFEAF2F8),
    secondary = Color(0xFF7DCEA0),
    onSecondary = Color(0xFF186A3B),
    secondaryContainer = Color(0xFF2E4053),
    onSecondaryContainer = Color(0xFFD5F5E3),
    tertiary = Color(0xFFF8C471),
    onTertiary = Color(0xFF7E5109),
    tertiaryContainer = Color(0xFF512E5F),
    onTertiaryContainer = Color(0xFFFDEDD4),
    error = Color(0xFFF1948A),
    onError = Color(0xFF943126),
    errorContainer = Color(0xFF5B2C6F),
    onErrorContainer = Color(0xFFFADBD8),
    background = Color(0xFF17202A),
    onBackground = Color.White,
    surface = Color(0xFF17202A),
    onSurface = Color.White
)

@Composable
fun VigilanceAITheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
