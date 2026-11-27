package com.caltrack.ai.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val EmeraldPrimary = Color(0xFF047857)
val EmeraldBright = Color(0xFF34D399)
val EmeraldDark = Color(0xFF065F46)
val EmeraldContainer = Color(0xFFD1FAE5)
val CitrusAmber = Color(0xFFD97706)
val CitrusGlow = Color(0xFFFBBF24)
val CitrusContainer = Color(0xFFFEF3C7)
val CoralOver = Color(0xFFE11D48)
val CoralContainer = Color(0xFFFFE4E6)
val SkyAccent = Color(0xFF0284C7)
val SkyContainer = Color(0xFFE0F2FE)

private val LightColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = CitrusAmber,
    onSecondary = Color.White,
    secondaryContainer = CitrusContainer,
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = SkyAccent,
    onTertiary = Color.White,
    tertiaryContainer = SkyContainer,
    onTertiaryContainer = Color(0xFF0C4A6E),
    error = CoralOver,
    onError = Color.White,
    errorContainer = CoralContainer,
    onErrorContainer = Color(0xFF881337),
    background = Color(0xFFEEF5F1),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFF8FCFA),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE1ECE6),
    onSurfaceVariant = Color(0xFF475569),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF4F9F6),
    surfaceContainer = Color(0xFFECF4EF),
    surfaceContainerHigh = Color(0xFFE3EFE8),
    surfaceContainerHighest = Color(0xFFD8E8DF),
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFD5E2DC)
)

private val DarkColors = darkColorScheme(
    primary = EmeraldBright,
    onPrimary = Color(0xFF022C22),
    primaryContainer = Color(0xFF064E3B),
    onPrimaryContainer = EmeraldContainer,
    secondary = CitrusGlow,
    onSecondary = Color(0xFF451A03),
    secondaryContainer = Color(0xFF78350F),
    onSecondaryContainer = CitrusContainer,
    tertiary = Color(0xFF38BDF8),
    onTertiary = Color(0xFF082F49),
    tertiaryContainer = Color(0xFF0C4A6E),
    onTertiaryContainer = SkyContainer,
    error = Color(0xFFFB7185),
    onError = Color(0xFF4C0519),
    errorContainer = Color(0xFF881337),
    onErrorContainer = CoralContainer,
    background = Color(0xFF081015),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF101C24),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1B2B36),
    onSurfaceVariant = Color(0xFFA3B6C6),
    surfaceContainerLowest = Color(0xFF0B141A),
    surfaceContainerLow = Color(0xFF111E26),
    surfaceContainer = Color(0xFF162630),
    surfaceContainerHigh = Color(0xFF1E313E),
    surfaceContainerHighest = Color(0xFF263D4C),
    outline = Color(0xFF334857),
    outlineVariant = Color(0xFF223440)
)

private val CalTrackTypography = Typography(
    displaySmall = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 38.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.75).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 23.sp,
        lineHeight = 29.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp
    )
)

private val CalTrackShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun CalTrackTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = CalTrackTypography,
        shapes = CalTrackShapes,
        content = content
    )
}
