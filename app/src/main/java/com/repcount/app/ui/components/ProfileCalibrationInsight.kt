package com.repcount.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.repcount.app.R
import com.repcount.app.domain.profile.BodyMassIndex
import com.repcount.app.domain.profile.BodyMassIndexCalculator
import com.repcount.app.domain.profile.BodyMassIndexCategory
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepDimens

private const val BmiChartMinimum = 15f
private const val BmiChartMaximum = 40f

@Composable
fun ProfileCalibrationInsight(
    bmi: BodyMassIndex?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .border(BorderStroke(RepDimens.Dp1, RepColors.Outline.copy(alpha = 0.45f)), RoundedCornerShape(RepDimens.Dp8))
            .padding(RepDimens.Dp12),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp8)) {
                Box(Modifier.size(RepDimens.Dp8).background(RepColors.Volt, CircleShape))
                Label(stringResource(R.string.setup_system_calibrated), accent = true)
            }
            Icon(InsightsIcon, contentDescription = null, tint = RepColors.OnVariant, modifier = Modifier.size(RepDimens.Dp18))
        }
        Spacer(Modifier.height(RepDimens.Dp14))
        BodyMassIndexInsight(bmi = bmi)
    }
}

@Composable
private fun BodyMassIndexInsight(bmi: BodyMassIndex?) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(RepDimens.Dp10),
    ) {
        if (bmi == null) {
            Label(stringResource(R.string.setup_bmi_current))
            Text(
                text = stringResource(R.string.setup_bmi_missing),
                color = RepColors.OnVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        } else {
            val categoryLabel = bmi.category.displayLabel()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Label(stringResource(R.string.setup_bmi_current))
                    Text(
                        text = bmi.displayValue,
                        color = RepColors.OnSurface,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                StatusPill(
                    text = stringResource(R.string.setup_bmi_range_status, categoryLabel),
                    accent = bmi.category == BodyMassIndexCategory.Healthy,
                )
            }
            BodyMassIndexRangeGraph(bmi = bmi, categoryLabel = categoryLabel)
            BodyMassIndexLegend()
        }
    }
}

@Composable
private fun BodyMassIndexRangeGraph(
    bmi: BodyMassIndex,
    categoryLabel: String,
) {
    val chartDescription = stringResource(R.string.setup_bmi_chart_description, bmi.displayValue, categoryLabel)
    val bands = listOf(
        BodyMassIndexChartBand(BmiChartMinimum, BodyMassIndexCalculator.healthyMinimum, RepColors.Cyan),
        BodyMassIndexChartBand(BodyMassIndexCalculator.healthyMinimum, BodyMassIndexCalculator.overweightMinimum, RepColors.Volt),
        BodyMassIndexChartBand(BodyMassIndexCalculator.overweightMinimum, BodyMassIndexCalculator.obeseMinimum, RepColors.OutlineStrong),
        BodyMassIndexChartBand(BodyMassIndexCalculator.obeseMinimum, BmiChartMaximum, RepColors.Error),
    )

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(RepDimens.Dp22)
            .semantics { contentDescription = chartDescription },
    ) {
        val range = BmiChartMaximum - BmiChartMinimum
        val barTop = RepDimens.Dp6.toPx()
        val barHeight = RepDimens.Dp10.toPx()
        val radius = RepDimens.Dp3.toPx()

        bands.forEach { band ->
            val left = ((band.start - BmiChartMinimum) / range).coerceIn(0f, 1f) * size.width
            val right = ((band.end - BmiChartMinimum) / range).coerceIn(0f, 1f) * size.width
            drawRoundRect(
                color = band.color.copy(alpha = 0.9f),
                topLeft = Offset(left, barTop),
                size = Size((right - left).coerceAtLeast(0f), barHeight),
                cornerRadius = CornerRadius(radius, radius),
            )
        }

        val markerX = ((bmi.value - BmiChartMinimum) / range).coerceIn(0f, 1f) * size.width
        drawLine(
            color = RepColors.Black.copy(alpha = 0.82f),
            start = Offset(markerX, RepDimens.Dp1.toPx()),
            end = Offset(markerX, size.height - RepDimens.Dp1.toPx()),
            strokeWidth = RepDimens.Dp4.toPx(),
            cap = StrokeCap.Round,
        )
        drawLine(
            color = bmi.category.color(),
            start = Offset(markerX, RepDimens.Dp2.toPx()),
            end = Offset(markerX, size.height - RepDimens.Dp2.toPx()),
            strokeWidth = RepDimens.Dp2.toPx(),
            cap = StrokeCap.Round,
        )
        drawCircle(
            color = RepColors.OnSurface,
            radius = RepDimens.Dp4.toPx(),
            center = Offset(markerX, barTop + barHeight / 2f),
        )
        drawCircle(
            color = bmi.category.color(),
            radius = RepDimens.Dp2.toPx(),
            center = Offset(markerX, barTop + barHeight / 2f),
        )
    }
}

@Composable
private fun BodyMassIndexLegend() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp8),
    ) {
        BodyMassIndexLegendItem(
            label = stringResource(R.string.setup_bmi_under_short),
            color = RepColors.Cyan,
            modifier = Modifier.weight(1f),
        )
        BodyMassIndexLegendItem(
            label = stringResource(R.string.setup_bmi_healthy_short),
            color = RepColors.Volt,
            modifier = Modifier.weight(1f),
        )
        BodyMassIndexLegendItem(
            label = stringResource(R.string.setup_bmi_over_short),
            color = RepColors.OutlineStrong,
            modifier = Modifier.weight(1f),
        )
        BodyMassIndexLegendItem(
            label = stringResource(R.string.setup_bmi_obese),
            color = RepColors.Error,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun BodyMassIndexLegendItem(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp4),
    ) {
        Box(
            modifier = Modifier
                .size(RepDimens.Dp6)
                .background(color, CircleShape),
        )
        Text(
            text = label,
            color = RepColors.OnVariant,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private data class BodyMassIndexChartBand(
    val start: Float,
    val end: Float,
    val color: Color,
)

@Composable
private fun BodyMassIndexCategory.displayLabel(): String {
    return when (this) {
        BodyMassIndexCategory.Underweight -> stringResource(R.string.setup_bmi_underweight)
        BodyMassIndexCategory.Healthy -> stringResource(R.string.setup_bmi_healthy)
        BodyMassIndexCategory.Overweight -> stringResource(R.string.setup_bmi_overweight)
        BodyMassIndexCategory.Obese -> stringResource(R.string.setup_bmi_obese)
    }
}

private fun BodyMassIndexCategory.color(): Color {
    return when (this) {
        BodyMassIndexCategory.Underweight -> RepColors.Cyan
        BodyMassIndexCategory.Healthy -> RepColors.Volt
        BodyMassIndexCategory.Overweight -> RepColors.OutlineStrong
        BodyMassIndexCategory.Obese -> RepColors.Error
    }
}
