package io.github.angelabosilkovska.plantassistant.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// The container colours carry meaning in this app: error = late, tertiary (amber) = one day late,
// secondary (blue) = due today, primary (green) = on time.
private val LightColors = lightColorScheme(
    primary = Color(0xFF2B6B4A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDDEFE3),
    onPrimaryContainer = Color(0xFF1D4D34),
    secondary = Color(0xFF1B5296),
    secondaryContainer = Color(0xFFE0ECFA),
    onSecondaryContainer = Color(0xFF1B5296),
    tertiaryContainer = Color(0xFFFCEBD3),
    onTertiaryContainer = Color(0xFF864106),
    errorContainer = Color(0xFFFCE3DF),
    onErrorContainer = Color(0xFFA32117),
    background = Color(0xFFF4F6F1),
    onBackground = Color(0xFF18241D),
    surface = Color(0xFFF4F6F1),
    onSurface = Color(0xFF18241D),
    surfaceVariant = Color(0xFFE6EBE4),
    onSurfaceVariant = Color(0xFF4E5D54),
    surfaceContainerLow = Color(0xFFFFFFFF), // Cards
    surfaceContainerHigh = Color(0xFFFFFFFF), // Dialogs
    outlineVariant = Color(0xFFDCE3D9),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF84CBA4),
    onPrimary = Color(0xFF0D2B1B),
    primaryContainer = Color(0xFF1F3F2E),
    onPrimaryContainer = Color(0xFFABE0C2),
    secondary = Color(0xFF9CC2F3),
    secondaryContainer = Color(0xFF1D2E45),
    onSecondaryContainer = Color(0xFF9CC2F3),
    tertiaryContainer = Color(0xFF3E2D16),
    onTertiaryContainer = Color(0xFFF3BC78),
    errorContainer = Color(0xFF43211D),
    onErrorContainer = Color(0xFFFF9C8E),
    background = Color(0xFF101712),
    onBackground = Color(0xFFE4ECE6),
    surface = Color(0xFF101712),
    onSurface = Color(0xFFE4ECE6),
    surfaceVariant = Color(0xFF26312A),
    onSurfaceVariant = Color(0xFFA9B9AE),
    surfaceContainerLow = Color(0xFF19221B),
    surfaceContainerHigh = Color(0xFF222D25),
    outlineVariant = Color(0xFF2E3A32),
)

/** Follows the phone's light or dark setting. */
@Composable
fun PlantTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors, content = content)
}
