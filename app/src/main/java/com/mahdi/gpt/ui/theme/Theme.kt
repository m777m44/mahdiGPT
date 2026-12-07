package com.mahdi.gpt.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import com.mahdi.gpt.ui.viewmodel.MainViewModel

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF58A6FF),
    onPrimary = Color(0xFF0D1117),
    primaryContainer = Color(0xFF1F6FEB),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFFA371F7),
    onSecondary = Color(0xFF0D1117),
    secondaryContainer = Color(0xFF6E40C9),
    onSecondaryContainer = Color(0xFFFFFFFF),
    tertiary = Color(0xFF3FB950),
    onTertiary = Color(0xFF0D1117),
    tertiaryContainer = Color(0xFF238636),
    onTertiaryContainer = Color(0xFFFFFFFF),
    error = Color(0xFFF85149),
    onError = Color(0xFF0D1117),
    errorContainer = Color(0xFFDA3633),
    onErrorContainer = Color(0xFFFFFFFF),
    background = Color(0xFF0D1117),
    onBackground = Color(0xFFE6EDF3),
    surface = Color(0xFF161B22),
    onSurface = Color(0xFFE6EDF3),
    surfaceVariant = Color(0xFF21262D),
    onSurfaceVariant = Color(0xFF8B949E),
    outline = Color(0xFF30363D),
    outlineVariant = Color(0xFF21262D),
    shadow = Color(0xFF000000),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFE6EDF3),
    inverseOnSurface = Color(0xFF0D1117),
    inversePrimary = Color(0xFF0969DA)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF0969DA),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD0E8FF),
    onPrimaryContainer = Color(0xFF00335C),
    secondary = Color(0xFF6E40C9),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEDE0FF),
    onSecondaryContainer = Color(0xFF2D1B5E),
    tertiary = Color(0xFF1A7F37),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCFF3D4),
    onTertiaryContainer = Color(0xFF003B0F),
    error = Color(0xFFCF222E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF5F5F5),
    onBackground = Color(0xFF1F2328),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1F2328),
    surfaceVariant = Color(0xFFF6F8FA),
    onSurfaceVariant = Color(0xFF6E7781),
    outline = Color(0xFFD0D7DE),
    outlineVariant = Color(0xFFD0D7DE),
    shadow = Color(0xFF000000),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF1F2328),
    inverseOnSurface = Color(0xFFF5F5F5),
    inversePrimary = Color(0xFF58A6FF)
)

@Composable
fun Theme(
    darkMode: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkMode) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

object Typography {
    // Default Material 3 typography
}