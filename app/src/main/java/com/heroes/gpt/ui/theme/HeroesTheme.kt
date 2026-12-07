package com.heroes.gpt.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.heroes.gpt.ui.viewmodel.HeroesViewModel

private val DarkHeroes = darkColorScheme(
    primary = Color(0xFF00F2FF),
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF00B4D8),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFF7000FF),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF9D00FF),
    onSecondaryContainer = Color(0xFFFFFFFF),
    tertiary = Color(0xFF00FF88),
    onTertiary = Color(0xFF000000),
    tertiaryContainer = Color(0xFF00CC6A),
    onTertiaryContainer = Color(0xFFFFFFFF),
    error = Color(0xFFFF3B30),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFF453A),
    onErrorContainer = Color(0xFFFFFFFF),
    background = Color(0xFF05050A),
    onBackground = Color(0xFFE4E6EB),
    surface = Color(0xFF0A0A12),
    onSurface = Color(0xFFE4E6EB),
    surfaceVariant = Color(0xFF12121C),
    onSurfaceVariant = Color(0xFF8E8E93),
    outline = Color(0xFF1C1C1E),
    outlineVariant = Color(0xFF1C1C1E),
    shadow = Color(0xFF000000),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFE4E6EB),
    inverseOnSurface = Color(0xFF05050A),
    inversePrimary = Color(0xFF00F2FF)
)

private val LightHeroes = lightColorScheme(
    primary = Color(0xFF0084FF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF00A8FF),
    onPrimaryContainer = Color(0xFF000000),
    secondary = Color(0xFF5E3EE6),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF7D5AFF),
    onSecondaryContainer = Color(0xFFFFFFFF),
    tertiary = Color(0xFF00C454),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF00E676),
    onTertiaryContainer = Color(0xFF000000),
    error = Color(0xFFFF3B30),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFF453A),
    onErrorContainer = Color(0xFFFFFFFF),
    background = Color(0xFFF5F5F7),
    onBackground = Color(0xFF000000),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF000000),
    surfaceVariant = Color(0xFFEEEEF0),
    onSurfaceVariant = Color(0xFF424245),
    outline = Color(0xFFD1D1D6),
    outlineVariant = Color(0xFFD1D1D6),
    shadow = Color(0xFF000000),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF000000),
    inverseOnSurface = Color(0xFFFFFFFF),
    inversePrimary = Color(0xFF00F2FF)
)

@Composable
fun HeroesTheme(
    darkMode: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkMode) DarkHeroes else LightHeroes
    MaterialTheme(
        colorScheme = colorScheme,
        typography = HeroesTypography,
        shapes = HeroesShapes,
        content = content
    )
}

object HeroesTypography {
    // Material 3 defaults with HEROES styling
}

object HeroesShapes {
    // Material 3 defaults
}

fun darkColorScheme(
    primary: Color,
    onPrimary: Color,
    primaryContainer: Color,
    onPrimaryContainer: Color,
    secondary: Color,
    onSecondary: Color,
    secondaryContainer: Color,
    onSecondaryContainer: Color,
    tertiary: Color,
    onTertiary: Color,
    tertiaryContainer: Color,
    onTertiaryContainer: Color,
    error: Color,
    onError: Color,
    errorContainer: Color,
    onErrorContainer: Color,
    background: Color,
    onBackground: Color,
    surface: Color,
    onSurface: Color,
    surfaceVariant: Color,
    onSurfaceVariant: Color,
    outline: Color,
    outlineVariant: Color,
    shadow: Color,
    scrim: Color,
    inverseSurface: Color,
    inverseOnSurface: Color,
    inversePrimary: Color
): androidx.compose.material3.ColorScheme = androidx.compose.material3.darkColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryContainer,
    onPrimaryContainer = onPrimaryContainer,
    secondary = secondary,
    onSecondary = onSecondary,
    secondaryContainer = secondaryContainer,
    onSecondaryContainer = onSecondaryContainer,
    tertiary = tertiary,
    onTertiary = onTertiary,
    tertiaryContainer = tertiaryContainer,
    onTertiaryContainer = onTertiaryContainer,
    error = error,
    onError = onError,
    errorContainer = errorContainer,
    onErrorContainer = onErrorContainer,
    background = background,
    onBackground = onBackground,
    surface = surface,
    onSurface = onSurface,
    surfaceVariant = surfaceVariant,
    onSurfaceVariant = onSurfaceVariant,
    outline = outline,
    outlineVariant = outlineVariant,
    shadow = shadow,
    scrim = scrim,
    inverseSurface = inverseSurface,
    inverseOnSurface = inverseOnSurface,
    inversePrimary = inversePrimary
)

fun lightColorScheme(
    primary: Color,
    onPrimary: Color,
    primaryContainer: Color,
    onPrimaryContainer: Color,
    secondary: Color,
    onSecondary: Color,
    secondaryContainer: Color,
    onSecondaryContainer: Color,
    tertiary: Color,
    onTertiary: Color,
    tertiaryContainer: Color,
    onTertiaryContainer: Color,
    error: Color,
    onError: Color,
    errorContainer: Color,
    onErrorContainer: Color,
    background: Color,
    onBackground: Color,
    surface: Color,
    onSurface: Color,
    surfaceVariant: Color,
    onSurfaceVariant: Color,
    outline: Color,
    outlineVariant: Color,
    shadow: Color,
    scrim: Color,
    inverseSurface: Color,
    inverseOnSurface: Color,
    inversePrimary: Color
): androidx.compose.material3.ColorScheme = androidx.compose.material3.lightColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryContainer,
    onPrimaryContainer = onPrimaryContainer,
    secondary = secondary,
    onSecondary = onSecondary,
    secondaryContainer = secondaryContainer,
    onSecondaryContainer = onSecondaryContainer,
    tertiary = tertiary,
    onTertiary = onTertiary,
    tertiaryContainer = tertiaryContainer,
    onTertiaryContainer = onTertiaryContainer,
    error = error,
    onError = onError,
    errorContainer = errorContainer,
    onErrorContainer = onErrorContainer,
    background = background,
    onBackground = onBackground,
    surface = surface,
    onSurface = onSurface,
    surfaceVariant = surfaceVariant,
    onSurfaceVariant = onSurfaceVariant,
    outline = outline,
    outlineVariant = outlineVariant,
    shadow = shadow,
    scrim = scrim,
    inverseSurface = inverseSurface,
    inverseOnSurface = inverseOnSurface,
    inversePrimary = inversePrimary
)