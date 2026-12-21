package com.example.cocviewer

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

// Status colors (progress bars, MAX badges, warnings).
val OkGreen = Color(0xFF34D399)
val WarnAmber = Color(0xFFFBBF24)
val BadRed = Color(0xFFFB7185)

// "Elixir & Gold": ink-violet surfaces layered by tone (no heavy borders), gold as the single action color,
// elixir violet as the quiet second accent.
private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFC93C), onPrimary = Color(0xFF2B1D00),
    primaryContainer = Color(0xFF42330F), onPrimaryContainer = Color(0xFFFFE6A3),
    secondary = Color(0xFFB89CFF), onSecondary = Color(0xFF241047),
    secondaryContainer = Color(0xFF3A2D6B), onSecondaryContainer = Color(0xFFE6DCFF),
    background = Color(0xFF0C0A1A), onBackground = Color(0xFFEDEAFB),
    surface = Color(0xFF12102A), onSurface = Color(0xFFEDEAFB),
    surfaceVariant = Color(0xFF272248), onSurfaceVariant = Color(0xFFA9A3CC),
    surfaceContainerLowest = Color(0xFF0A0817), surfaceContainerLow = Color(0xFF110F26),
    surfaceContainer = Color(0xFF181536), surfaceContainerHigh = Color(0xFF211D45),
    surfaceContainerHighest = Color(0xFF2A2554),
    outline = Color(0xFF3A3466), outlineVariant = Color(0xFF2A2554),
    error = Color(0xFFFF7A8A)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF9A6200), onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE9B8), onPrimaryContainer = Color(0xFF3A2500),
    secondary = Color(0xFF5B3CC4), onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6DEFF), onSecondaryContainer = Color(0xFF21005D),
    background = Color(0xFFF4F2FC), onBackground = Color(0xFF17142B),
    surface = Color(0xFFFBFAFF), onSurface = Color(0xFF17142B),
    surfaceVariant = Color(0xFFE7E3F7), onSurfaceVariant = Color(0xFF5A5578),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF8F6FF),
    surfaceContainer = Color.White, surfaceContainerHigh = Color(0xFFEFEBFB),
    surfaceContainerHighest = Color(0xFFE7E3F7),
    outline = Color(0xFFC9C3E3), outlineVariant = Color(0xFFE2DEF2),
    error = Color(0xFFC62840)
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 30.sp, lineHeight = 38.sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 34.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 29.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 23.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 21.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 22.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 19.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp)
)

@Composable
fun CocTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        typography = AppTypography,
        // Different radius for different roles: chips/tiles small, cards large, hero card largest.
        shapes = Shapes(
            extraSmall = RoundedCornerShape(8.dp),
            small = RoundedCornerShape(14.dp),
            medium = RoundedCornerShape(20.dp),
            large = RoundedCornerShape(28.dp),
            extraLarge = RoundedCornerShape(36.dp)
        ),
        content = content
    )
}
