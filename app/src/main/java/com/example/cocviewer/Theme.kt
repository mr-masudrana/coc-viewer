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

val OkGreen = Color(0xFF3DBE7A)
val WarnAmber = Color(0xFFF5A524)
val BadRed = Color(0xFFEF5350)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFC53D), onPrimary = Color(0xFF2B1D00),
    primaryContainer = Color(0xFF3D2E05), onPrimaryContainer = Color(0xFFFFE2A0),
    secondary = Color(0xFF7CC4FF),
    background = Color(0xFF0E1320), onBackground = Color(0xFFE8ECF5),
    surface = Color(0xFF151B2B), onSurface = Color(0xFFE8ECF5),
    surfaceVariant = Color(0xFF1E2638), onSurfaceVariant = Color(0xFF9AA6BF),
    outline = Color(0xFF2C3650), error = Color(0xFFFF6B6B)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFFB77900), onPrimary = Color.White,
    primaryContainer = Color(0xFFFFEFC7), onPrimaryContainer = Color(0xFF3D2800),
    secondary = Color(0xFF1565C0),
    background = Color(0xFFF5F7FB), onBackground = Color(0xFF1A2230),
    surface = Color.White, onSurface = Color(0xFF1A2230),
    surfaceVariant = Color(0xFFEBEFF7), onSurfaceVariant = Color(0xFF5A6479),
    outline = Color(0xFFD5DBE8), error = Color(0xFFD32F2F)
)

private val AppTypography = Typography(
    headlineSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
)

@Composable
fun CocTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        typography = AppTypography,
        shapes = Shapes(
            small = RoundedCornerShape(10.dp),
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(24.dp)
        ),
        content = content
    )
}
