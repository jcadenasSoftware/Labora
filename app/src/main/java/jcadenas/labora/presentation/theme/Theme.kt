package jcadenas.labora.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes as M3Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun LaboraTheme(
    useDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Rounded shapes for a modern, enterprise feel
    val AppShapes = M3Shapes(
        extraSmall = RoundedCornerShape(8.dp),
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(12.dp),
        large = RoundedCornerShape(16.dp),
        extraLarge = RoundedCornerShape(24.dp)
    )

    val lightColors = lightColorScheme(
        primary = BluePrimary,
        onPrimary = White,
        primaryContainer = BluePrimaryAlt,
        onPrimaryContainer = White,

        secondary = BluePrimaryAlt,
        onSecondary = White,
        secondaryContainer = BluePrimary,
        onSecondaryContainer = White,

        background = White,
        onBackground = Color(0xFF212121),
        surface = White,
        onSurface = Color(0xFF212121),
        surfaceVariant = GrayBackground,
        onSurfaceVariant = GraySecondaryText,

        error = RedAlert,
        onError = White,
        errorContainer = RedAlertDark,
        onErrorContainer = White,
    )

    val darkColors = darkColorScheme(
        primary = BluePrimaryAlt,
        onPrimary = White,
        primaryContainer = BluePrimary,
        onPrimaryContainer = White,

        secondary = BluePrimary,
        onSecondary = White,
        secondaryContainer = BluePrimaryAlt,
        onSecondaryContainer = White,

        background = BluePrimary.copy(alpha = 0.06f),
        onBackground = White,
        surface = BluePrimary.copy(alpha = 0.08f),
        onSurface = White,
        surfaceVariant = BluePrimary.copy(alpha = 0.14f),
        onSurfaceVariant = GrayBackground,

        error = RedAlert,
        onError = White,
        errorContainer = RedAlertDark,
        onErrorContainer = White,
    )

    val colorScheme = if (useDarkTheme) darkColors else lightColors

    CompositionLocalProvider(LocalExtendedColors provides LocalExtendedColors.current) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
