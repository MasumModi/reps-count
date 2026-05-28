package com.repcount.app.ui.components

import com.repcount.app.ui.design.RepDimens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import com.repcount.app.ui.design.RepColors

@Composable
fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    suffix: String? = null,
    icon: ImageVector? = null,
    accent: Boolean = false,
) {
    HudPanel(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp8)) {
            if (icon != null) Icon(icon, contentDescription = null, tint = if (accent) RepColors.Volt else RepColors.OnVariant, modifier = Modifier.size(RepDimens.Dp18))
            Label(label, accent = accent)
        }
        Spacer(Modifier.height(RepDimens.Dp8))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, color = if (accent) RepColors.Volt else RepColors.OnSurface, style = MaterialTheme.typography.headlineLarge)
            if (suffix != null) {
                Spacer(Modifier.width(RepDimens.Dp6))
                Text(suffix, color = RepColors.OnVariant, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(bottom = RepDimens.Dp8))
            }
        }
    }
}

@Composable
fun TelemetryBars(
    values: List<Float>,
    modifier: Modifier = Modifier,
    activeIndex: Int? = null,
    height: Dp = RepDimens.Dp42,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp5),
    ) {
        values.forEachIndexed { index, raw ->
            val value = raw.coerceIn(0.1f, 1f)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(value)
                    .background(
                        if (activeIndex == index) RepColors.Volt else RepColors.OnVariant.copy(alpha = 0.34f + value * 0.34f),
                        RoundedCornerShape(topStart = RepDimens.Dp2, topEnd = RepDimens.Dp2),
                    ),
            )
        }
    }
}

@Composable
fun RadialMetric(
    label: String,
    value: String,
    suffix: String,
    progress: Float,
    modifier: Modifier = Modifier,
    ringColor: Color = RepColors.Volt,
) {
    Box(modifier = modifier.size(RepDimens.Dp206), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(RepColors.SurfaceHighest, style = Stroke(width = 10f))
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = progress.coerceIn(0f, 1f) * 360f,
                useCenter = false,
                style = Stroke(width = 14f, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Label(label)
            Text(value, color = RepColors.OnSurface, style = MaterialTheme.typography.displayLarge)
            Label(suffix)
        }
    }
}
