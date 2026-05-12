package com.snacks.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Sage = Color(0xFF6B9080)
private val SageLight = Color(0xFFA4C3B2)
private val SageDark = Color(0xFF3E5C4F)
private val Cream = Color(0xFFFFF8F0)
private val Peach = Color(0xFFECB390)
private val DarkBg = Color(0xFF1A1D21)
private val DarkSurface = Color(0xFF252830)
private val DarkCard = Color(0xFF2E3139)

private val LightColors = lightColorScheme(
    primary = Sage,
    onPrimary = Color.White,
    primaryContainer = SageLight.copy(alpha = 0.3f),
    onPrimaryContainer = SageDark,
    secondary = Peach,
    onSecondary = Color.White,
    background = Cream,
    onBackground = Color(0xFF2D3436),
    surface = Color.White,
    onSurface = Color(0xFF2D3436),
    surfaceVariant = Color(0xFFF0EDE8),
    onSurfaceVariant = Color(0xFF636E72),
    outline = Color(0xFFDFD8CE),
)

private val DarkColors = darkColorScheme(
    primary = SageLight,
    onPrimary = Color(0xFF1A1D21),
    primaryContainer = SageDark,
    onPrimaryContainer = SageLight,
    secondary = Peach,
    onSecondary = Color(0xFF1A1D21),
    background = DarkBg,
    onBackground = Color(0xFFE8E6E3),
    surface = DarkSurface,
    onSurface = Color(0xFFE8E6E3),
    surfaceVariant = DarkCard,
    onSurfaceVariant = Color(0xFFA0A4A8),
    outline = Color(0xFF3E4148),
)

private val AppTypography = Typography(
    displayLarge = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Medium),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium),
)

@Composable
fun SnackTheme(
    isDark: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (isDark) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}
