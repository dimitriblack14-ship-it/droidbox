package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkWorkbenchScheme = darkColorScheme(
    primary = MintPrimary,
    onPrimary = MintOnPrimary,
    primaryContainer = MintContainer,
    onPrimaryContainer = MintOnContainer,
    secondary = CyanSecondary,
    onSecondary = CyanOnSecondary,
    secondaryContainer = CyanContainer,
    onSecondaryContainer = CyanOnContainer,
    tertiary = AmberTertiary,
    onTertiary = AmberOnTertiary,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = AmberOnContainer,
    error = CoralError,
    onError = CoralOnError,
    errorContainer = CoralContainer,
    onErrorContainer = CoralOnContainer,
    background = ObsidianBackground,
    onBackground = ObsidianOnSurface,
    surface = ObsidianSurface,
    onSurface = ObsidianOnSurface,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = ObsidianOnSurfaceVariant,
    surfaceContainer = ObsidianSurface,
    surfaceContainerLow = ObsidianBackground,
    surfaceContainerHigh = ObsidianSurfaceContainerHigh,
    surfaceContainerHighest = ObsidianSurfaceContainerHighest,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineVariant
)

private val LightWorkbenchScheme = lightColorScheme(
    primary = Color(0xFF0A8749),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC2F5D8),
    onPrimaryContainer = Color(0xFF022914),
    secondary = Color(0xFF007EA7),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC7EEFC),
    onSecondaryContainer = Color(0xFF00202C),
    tertiary = Color(0xFFB37400),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE5B4),
    onTertiaryContainer = Color(0xFF2B1A00),
    error = Color(0xFFC72540),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD9),
    onErrorContainer = Color(0xFF41000C),
    background = LabLightBackground,
    onBackground = LabLightOnSurface,
    surface = LabLightSurface,
    onSurface = LabLightOnSurface,
    surfaceVariant = LabLightSurfaceVariant,
    onSurfaceVariant = LabLightOnSurfaceVariant,
    outline = LabLightOutline,
    outlineVariant = Color(0xFFDCE3EB)
)

val DroidBoxShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun DroidBoxTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkWorkbenchScheme else LightWorkbenchScheme,
        typography = DroidBoxTypography,
        shapes = DroidBoxShapes,
        content = content
    )
}
