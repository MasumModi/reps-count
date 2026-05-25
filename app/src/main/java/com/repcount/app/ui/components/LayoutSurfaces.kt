package com.repcount.app.ui.components

import com.repcount.app.ui.design.RepDimens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepSpacing

@Composable
fun ScreenColumn(
    modifier: Modifier = Modifier,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(RepSpacing.Gap),
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = RepSpacing.Gutter, vertical = RepSpacing.Gutter),
        horizontalAlignment = horizontalAlignment,
        verticalArrangement = verticalArrangement,
        content = content,
    )
}

@Composable
fun HudPanel(
    modifier: Modifier = Modifier,
    active: Boolean = false,
    danger: Boolean = false,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    val border = when {
        danger -> RepColors.Error.copy(alpha = 0.55f)
        active -> RepColors.Volt
        else -> RepColors.Outline.copy(alpha = 0.55f)
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(RepDimens.Dp8))
            .background(RepColors.SurfaceLow.copy(alpha = 0.96f))
            .border(BorderStroke(RepDimens.Dp1, border), RoundedCornerShape(RepDimens.Dp8))
            .padding(RepDimens.Dp16),
        content = content,
    )
}

@Composable
fun TechnicalGrid(modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        val step = 48f
        var x = 0f
        while (x <= size.width) {
            drawLine(Color.White.copy(alpha = 0.025f), Offset(x, 0f), Offset(x, size.height))
            x += step
        }
        var y = 0f
        while (y <= size.height) {
            drawLine(Color.White.copy(alpha = 0.025f), Offset(0f, y), Offset(size.width, y))
            y += step
        }
    }
}

@Composable
fun GymBackdrop(modifier: Modifier = Modifier, alpha: Float = 1f) {
    Canvas(modifier.fillMaxSize()) {
        drawRect(Brush.verticalGradient(listOf(RepColors.SurfaceLow.copy(alpha = alpha), Color.Black)))
        val floorY = size.height * 0.72f
        drawLine(RepColors.Outline.copy(alpha = 0.45f), Offset(0f, floorY), Offset(size.width, floorY), strokeWidth = 2f)
        repeat(6) { index ->
            val x = size.width * (index + 1) / 7f
            drawLine(RepColors.SurfaceBright.copy(alpha = 0.24f), Offset(x, floorY), Offset(x - 80f, size.height), strokeWidth = 2f)
        }
        repeat(5) { index ->
            val x = size.width * (0.16f + index * 0.17f)
            drawLine(RepColors.SurfaceBright.copy(alpha = 0.42f), Offset(x, 0f), Offset(x, floorY), strokeWidth = 7f)
            drawLine(RepColors.SurfaceBright.copy(alpha = 0.32f), Offset(x - 34f, size.height * 0.18f), Offset(x + 34f, size.height * 0.18f), strokeWidth = 4f)
        }
        drawCircle(RepColors.Volt.copy(alpha = 0.06f), radius = size.minDimension * 0.42f, center = Offset(size.width * 0.7f, size.height * 0.2f))
        drawCircle(RepColors.Cyan.copy(alpha = 0.045f), radius = size.minDimension * 0.36f, center = Offset(size.width * 0.22f, size.height * 0.38f))
    }
}
