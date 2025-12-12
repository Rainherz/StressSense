package com.example.stresssense.ui.theme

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

private val DarkColorScheme = darkColorScheme(
    primary = SoftTealLight,
    onPrimary = DeepForest,
    primaryContainer = SoftTealDark,
    onPrimaryContainer = LightMint,
    secondary = SoftLavenderLight,
    onSecondary = Color.Black,
    secondaryContainer = SoftLavenderDark,
    onSecondaryContainer = Color.White,
    tertiary = StressLowLight,
    onTertiary = Color.Black,
    background = BackgroundDark,
    onBackground = TextOnDark,
    surface = SurfaceDark,
    onSurface = TextOnDark,
    surfaceVariant = Color(0xFF2D3D38),
    onSurfaceVariant = Color(0xFFBDCCC6),
    error = StressCriticalLight,
    onError = Color.Black
)

private val LightColorScheme = lightColorScheme(
    primary = SoftTeal,
    onPrimary = Color.White,
    primaryContainer = LightMint,
    onPrimaryContainer = DeepForest,
    secondary = SoftLavender,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE8E0F0),
    onSecondaryContainer = SoftLavenderDark,
    tertiary = StressLow,
    onTertiary = Color.White,
    background = BackgroundLight,
    onBackground = TextPrimary,
    surface = SurfaceLight,
    onSurface = TextPrimary,
    surfaceVariant = SoftGray,
    onSurfaceVariant = TextSecondary,
    error = StressCritical,
    onError = Color.White
)

@Composable
fun StressSenseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}