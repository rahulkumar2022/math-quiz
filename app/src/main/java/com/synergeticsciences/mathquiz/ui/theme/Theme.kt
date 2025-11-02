package com.synergeticsciences.mathquiz.ui.theme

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
import com.synergeticsciences.mathquiz.domain.model.AppTheme

// Default Color Schemes
private val DefaultLightColorScheme = lightColorScheme(
    primary = DefaultPrimary,
    secondary = DefaultSecondary,
    tertiary = DefaultTertiary,
    background = DefaultBackground,
    surface = DefaultSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F)
)

private val DefaultDarkColorScheme = darkColorScheme(
    primary = DefaultPrimaryDark,
    secondary = DefaultSecondaryDark,
    tertiary = DefaultTertiaryDark,
    background = DefaultBackgroundDark,
    surface = DefaultSurfaceDark,
    onPrimary = Color(0xFF381E72),
    onSecondary = Color(0xFF332D41),
    onTertiary = Color(0xFF492532),
    onBackground = Color(0xFFE6E1E5),
    onSurface = Color(0xFFE6E1E5)
)

// Pastel Color Schemes
private val PastelLightColorScheme = lightColorScheme(
    primary = PastelPrimary,
    secondary = PastelSecondary,
    tertiary = PastelTertiary,
    background = PastelBackground,
    surface = PastelSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color(0xFF5D4037),
    onBackground = Color(0xFF3E2723),
    onSurface = Color(0xFF3E2723)
)

private val PastelDarkColorScheme = darkColorScheme(
    primary = PastelPrimaryDark,
    secondary = PastelSecondaryDark,
    tertiary = PastelTertiaryDark,
    background = PastelBackgroundDark,
    surface = PastelSurfaceDark,
    onPrimary = Color(0xFF5C1F2B),
    onSecondary = Color(0xFF2A4D4E),
    onTertiary = Color(0xFF5D4037),
    onBackground = Color(0xFFFFE4E1),
    onSurface = Color(0xFFFFE4E1)
)

// High Contrast Color Schemes
private val HighContrastLightColorScheme = lightColorScheme(
    primary = HighContrastPrimary,
    secondary = HighContrastSecondary,
    tertiary = HighContrastTertiary,
    background = HighContrastBackground,
    surface = HighContrastSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color.Black,
    onSurface = Color.Black
)

private val HighContrastDarkColorScheme = darkColorScheme(
    primary = HighContrastPrimaryDark,
    secondary = HighContrastSecondaryDark,
    tertiary = HighContrastTertiaryDark,
    background = HighContrastBackgroundDark,
    surface = HighContrastSurfaceDark,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun MathQuizTheme(
    appTheme: AppTheme = AppTheme.DEFAULT,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when (appTheme) {
        AppTheme.DEFAULT -> if (darkTheme) DefaultDarkColorScheme else DefaultLightColorScheme
        AppTheme.PASTEL -> if (darkTheme) PastelDarkColorScheme else PastelLightColorScheme
        AppTheme.HIGH_CONTRAST -> if (darkTheme) HighContrastDarkColorScheme else HighContrastLightColorScheme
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
        typography = Typography,
        content = content
    )
}