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

object RepDimens {
    val Dp1 = 1.dp
    val Dp2 = 2.dp
    val Dp3 = 3.dp
    val Dp4 = 4.dp
    val Dp5 = 5.dp
    val Dp6 = 6.dp
    val Dp8 = 8.dp
    val Dp9 = 9.dp
    val Dp10 = 10.dp
    val Dp11 = 11.dp
    val Dp12 = 12.dp
    val Dp14 = 14.dp
    val Dp16 = 16.dp
    val Dp18 = 18.dp
    val Dp20 = 20.dp
    val Dp22 = 22.dp
    val Dp24 = 24.dp
    val Dp26 = 26.dp
    val Dp28 = 28.dp
    val Dp32 = 32.dp
    val Dp34 = 34.dp
    val Dp36 = 36.dp
    val Dp38 = 38.dp
    val Dp42 = 42.dp
    val Dp44 = 44.dp
    val Dp46 = 46.dp
    val Dp48 = 48.dp
    val Dp52 = 52.dp
    val Dp56 = 56.dp
    val Dp62 = 62.dp
    val Dp64 = 64.dp
    val Dp68 = 68.dp
    val Dp72 = 72.dp
    val Dp76 = 76.dp
    val Dp78 = 78.dp
    val Dp88 = 88.dp
    val Dp92 = 92.dp
    val Dp96 = 96.dp
    val Dp110 = 110.dp
    val Dp132 = 132.dp
    val Dp150 = 150.dp
    val Dp178 = 178.dp
    val Dp206 = 206.dp
    val Dp208 = 208.dp
    val Dp214 = 214.dp
    val Dp240 = 240.dp
    val Dp286 = 286.dp
    val Dp520 = 520.dp
    val Pill = 999.dp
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
            extraSmall = RoundedCornerShape(RepDimens.Dp2),
            small = RoundedCornerShape(RepDimens.Dp4),
            medium = RoundedCornerShape(RepDimens.Dp6),
            large = RoundedCornerShape(RepDimens.Dp8),
            extraLarge = RoundedCornerShape(RepDimens.Dp12),
        ),
        content = content,
    )
}
