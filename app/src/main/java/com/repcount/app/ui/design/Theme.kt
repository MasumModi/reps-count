package com.repcount.app.ui.design

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object RepColors {
    val Black = Color(0xFF050505)
    val Background = Color(0xFF131313)
    val SurfaceLowest = Color(0xFF0E0E0E)
    val SurfaceLow = Color(0xFF1C1B1B)
    val Surface = Color(0xFF201F1F)
    val SurfaceHigh = Color(0xFF2A2A2A)
    val SurfaceHighest = Color(0xFF353534)
    val SurfaceBright = Color(0xFF393939)
    val OnSurface = Color(0xFFE5E2E1)
    val OnVariant = Color(0xFFC4C9AC)
    val Outline = Color(0xFF444933)
    val OutlineStrong = Color(0xFF8E9379)
    val Volt = Color(0xFFC3F400)
    val VoltDim = Color(0xFFABD600)
    val Cyan = Color(0xFF9CF0FF)
    val CyanDim = Color(0xFF00DAF3)
    val Error = Color(0xFFFFB4AB)
    val ErrorContainer = Color(0xFF93000A)
}

object RepSpacing {
    val Grid = 8.dp
    val Gutter = 16.dp
    val Gap = 12.dp
    val ScreenMax = 520.dp
}

@Composable
fun RepCountTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = RepColors.Background,
            surface = RepColors.Surface,
            surfaceVariant = RepColors.SurfaceHighest,
            primary = RepColors.Volt,
            onPrimary = Color(0xFF161E00),
            secondary = RepColors.OnVariant,
            tertiary = RepColors.Cyan,
            error = RepColors.Error,
            onSurface = RepColors.OnSurface,
        ),
        typography = Typography(
            displayLarge = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 48.sp,
                lineHeight = 52.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.sp,
            ),
            headlineLarge = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 32.sp,
                lineHeight = 40.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.sp,
            ),
            headlineMedium = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 28.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.sp,
            ),
            titleMedium = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.sp,
            ),
            bodyMedium = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = 0.sp,
            ),
            labelSmall = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.6.sp,
            ),
        ),
        shapes = Shapes(
            extraSmall = RoundedCornerShape(2.dp),
            small = RoundedCornerShape(4.dp),
            medium = RoundedCornerShape(6.dp),
            large = RoundedCornerShape(8.dp),
            extraLarge = RoundedCornerShape(12.dp),
        ),
        content = content,
    )
}
