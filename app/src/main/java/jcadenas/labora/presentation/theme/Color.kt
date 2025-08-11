package jcadenas.labora.presentation.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Corporate palette
val BluePrimary = Color(0xFF1E3A8A) // #1E3A8A
val BluePrimaryAlt = Color(0xFF0D47A1) // #0D47A1
val GrayBackground = Color(0xFFF5F5F5) // #F5F5F5
val GraySecondaryText = Color(0xFF9E9E9E) // #9E9E9E
val White = Color(0xFFFFFFFF)

// Accents
val GreenSuccess = Color(0xFF4CAF50) // #4CAF50
val GreenSuccessDark = Color(0xFF2E7D32) // #2E7D32
val OrangeWarning = Color(0xFFFB8C00) // #FB8C00
val OrangeWarningDark = Color(0xFFF57C00) // #F57C00
val RedAlert = Color(0xFFE53935) // #E53935
val RedAlertDark = Color(0xFFB71C1C) // #B71C1C

// Extended colors not in Material by default
@Immutable
data class ExtendedColors(
    val success: Color,
    val successStrong: Color,
    val warning: Color,
    val warningStrong: Color,
    val alert: Color,
    val alertStrong: Color,
)

val LocalExtendedColors = staticCompositionLocalOf {
    ExtendedColors(
        success = GreenSuccess,
        successStrong = GreenSuccessDark,
        warning = OrangeWarning,
        warningStrong = OrangeWarningDark,
        alert = RedAlert,
        alertStrong = RedAlertDark,
    )
}
