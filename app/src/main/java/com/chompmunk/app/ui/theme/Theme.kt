package com.chompmunk.app.ui.theme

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

// Brand palette extracted directly from the Chompmunk IP logo (ic_chompmunk_logo.png)
val LogoPeriwinkle = Color(0xFF9096BC)
val LogoPeriwinkleDeep = Color(0xFF646B9C)
val LogoPeriwinkleSoft = Color(0xFFE7E9F6)
val LogoPeriwinkleBright = Color(0xFFB0B6DF)
val LogoCaramel = Color(0xFFD48814)
val LogoCaramelAccessible = Color(0xFFB56B00)
val LogoHoneyGold = Color(0xFFF2B441)
val LogoHoneyCream = Color(0xFFFEF1CC)
val LogoLettuce = Color(0xFF4B9634)
val LogoLettuceBright = Color(0xFF7CD957)
val LogoLettuceSoft = Color(0xFFE2F5DB)
val LogoBunPeach = Color(0xFFE69169)
val LogoPlum = Color(0xFF581C3E)
val LogoPlumInk = Color(0xFF2B1422)

// Legacy token aliases preserved for compatibility
val AcornPrimary = LogoCaramelAccessible
val AcornDeep = LogoCaramel
val AcornBright = LogoHoneyGold
val ForestPrimary = LogoLettuce
val ForestBright = LogoLettuceBright

private val LightColors = lightColorScheme(
    primary = LogoCaramelAccessible,
    onPrimary = Color.White,
    primaryContainer = LogoHoneyCream,
    onPrimaryContainer = Color(0xFF4A2500),
    secondary = LogoLettuce,
    onSecondary = Color.White,
    secondaryContainer = LogoLettuceSoft,
    onSecondaryContainer = Color(0xFF17450E),
    tertiary = LogoPeriwinkleDeep,
    onTertiary = Color.White,
    tertiaryContainer = LogoPeriwinkleSoft,
    onTertiaryContainer = Color(0xFF252A4D),
    error = Color(0xFFD70015),
    onError = Color.White,
    errorContainer = Color(0xFFFFE5E7),
    onErrorContainer = Color(0xFF8A000E),
    background = Color(0xFFF4F3F8),
    onBackground = LogoPlumInk,
    surface = Color(0xFFFFFFFF),
    onSurface = LogoPlumInk,
    surfaceVariant = Color(0xFFEBE9F3),
    onSurfaceVariant = Color(0xFF635868),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAF9FC),
    surfaceContainer = Color(0xFFECEBF4),
    surfaceContainerHigh = Color(0xFFE3E1EE),
    surfaceContainerHighest = Color(0xFFD7D4E6),
    outline = Color(0xFFBFC0D4),
    outlineVariant = Color(0x33581C3E)
)

private val DarkColors = darkColorScheme(
    primary = LogoHoneyGold,
    onPrimary = LogoPlumInk,
    primaryContainer = Color(0xFF4D2E05),
    onPrimaryContainer = Color(0xFFFFE09E),
    secondary = LogoLettuceBright,
    onSecondary = Color(0xFF0E2E07),
    secondaryContainer = Color(0xFF1C4514),
    onSecondaryContainer = Color(0xFFC5F5B5),
    tertiary = LogoPeriwinkleBright,
    onTertiary = Color(0xFF1E2240),
    tertiaryContainer = Color(0xFF31375E),
    onTertiaryContainer = Color(0xFFE2E5FA),
    error = Color(0xFFFF453A),
    onError = Color(0xFF3B0005),
    errorContainer = Color(0xFF4D1014),
    onErrorContainer = Color(0xFFFFB4B8),
    background = Color(0xFF15141E),
    onBackground = Color(0xFFF7F5FA),
    surface = Color(0xFF1F1D2B),
    onSurface = Color(0xFFF7F5FA),
    surfaceVariant = Color(0xFF2B283A),
    onSurfaceVariant = Color(0xFFA9A3B8),
    surfaceContainerLowest = Color(0xFF191724),
    surfaceContainerLow = Color(0xFF232130),
    surfaceContainer = Color(0xFF2B283A),
    surfaceContainerHigh = Color(0xFF353247),
    surfaceContainerHighest = Color(0xFF423E56),
    outline = Color(0xFF56516B),
    outlineVariant = Color(0xFF39354B)
)

private val ChompmunkTypography = Typography(
    displayLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 41.sp,
        letterSpacing = (-0.4).sp
    ),
    displaySmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.2).sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 21.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

private val ChompmunkShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun ChompmunkTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = ChompmunkTypography,
        shapes = ChompmunkShapes,
        content = content
    )
}
