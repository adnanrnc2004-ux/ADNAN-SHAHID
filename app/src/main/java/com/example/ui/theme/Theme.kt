package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Teal80,
    secondary = Slate80,
    tertiary = Amber80,
    background = MedicalDarkBackground,
    surface = MedicalSurfaceDark,
    onPrimary = MedicalDarkBackground,
    onSecondary = MedicalDarkBackground,
    onBackground = MedicalSurfaceLight,
    onSurface = MedicalSurfaceLight
)

private val LightColorScheme = lightColorScheme(
    primary = BentoPrimary,
    secondary = BentoPrimary,
    tertiary = BentoOnPrimaryContainer,
    background = BentoBackgroundLight,
    surface = MedicalSurfaceLight,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = BentoTextLight,
    onSurface = BentoTextLight,
    surfaceVariant = BentoSurfaceVariant,
    outline = BentoOutline,
    primaryContainer = BentoPrimaryContainer,
    onPrimaryContainer = BentoOnPrimaryContainer
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Disable to preserve clinical brand identity
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

