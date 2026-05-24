package com.repcount.app.ui.components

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
import androidx.compose.ui.unit.dp
import com.repcount.app.ui.design.RepColors

@Composable
fun MetricTile(
    label: String,
    value: String,
    suffix: String? = null,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accent: Boolean = false,
) {
    HudPanel(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (icon != null) Icon(icon, contentDescription = null, tint = if (accent) RepColors.Volt else RepColors.OnVariant, modifier = Modifier.size(18.dp))
            Label(label, accent = accent)
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, color = if (accent) RepColors.Volt else RepColors.OnSurface, style = MaterialTheme.typography.headlineLarge)
            if (suffix != null) {
                Spacer(Modifier.width(6.dp))
                Text(suffix, color = RepColors.OnVariant, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(bottom = 8.dp))
            }
        }
    }
}

@Composable
fun TelemetryBars(
    values: List<Float>,
    modifier: Modifier = Modifier,
    activeIndex: Int? = null,
    height: Dp = 42.dp,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        values.forEachIndexed { index, raw ->
            val value = raw.coerceIn(0.1f, 1f)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(value)
                    .background(
                        if (activeIndex == index) RepColors.Volt else RepColors.OnVariant.copy(alpha = 0.34f + value * 0.34f),
                        RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp),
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
    Box(modifier = modifier.size(206.dp), contentAlignment = Alignment.Center) {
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
