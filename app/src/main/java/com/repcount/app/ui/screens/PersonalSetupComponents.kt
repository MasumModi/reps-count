package com.repcount.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.repcount.app.R
import com.repcount.app.domain.profile.GenderSelection
import com.repcount.app.domain.profile.HeightUnit
import com.repcount.app.domain.profile.PersonalProfile
import com.repcount.app.domain.profile.WeightUnit
import com.repcount.app.ui.components.AddIcon
import com.repcount.app.ui.components.CheckIcon
import com.repcount.app.ui.components.HudPanel
import com.repcount.app.ui.components.IconTileButton
import com.repcount.app.ui.components.Label
import com.repcount.app.ui.components.RemoveIcon
import com.repcount.app.ui.components.StatusPill
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepDimens
import com.repcount.app.ui.design.RepSpacing
import kotlin.math.abs

@Composable
internal fun SetupStepScaffold(
    title: String,
    body: String,
    actions: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(horizontal = RepSpacing.Gutter, vertical = RepDimens.Dp24),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                title,
                color = RepColors.OnSurface,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(RepDimens.Dp10))
            Text(
                body,
                color = RepColors.OnVariant,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(0.92f),
            )
            Spacer(Modifier.height(RepDimens.Dp28))
            content()
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = RepDimens.Dp20),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(RepDimens.Dp12),
            content = actions,
        )
    }
}

@Composable
internal fun GenderOptionCard(
    label: String,
    selected: Boolean,
    icon: ImageVector,
    compact: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (compact) RepDimens.Dp72 else RepDimens.Dp92)
            .clip(RoundedCornerShape(RepDimens.Dp8))
            .background(if (selected) RepColors.SurfaceLow else RepColors.SurfaceLowest)
            .border(
                BorderStroke(RepDimens.Dp1, if (selected) RepColors.Volt else RepColors.Outline.copy(alpha = 0.55f)),
                RoundedCornerShape(RepDimens.Dp8),
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = RepDimens.Dp18, vertical = RepDimens.Dp14),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp16),
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) RepDimens.Dp44 else RepDimens.Dp56)
                .background(if (selected) RepColors.Volt.copy(alpha = 0.14f) else RepColors.SurfaceHigh, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = if (selected) RepColors.Volt else RepColors.OnVariant)
        }
        Text(
            label,
            color = RepColors.OnSurface,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (selected) {
            Icon(CheckIcon, contentDescription = null, tint = RepColors.Volt)
        }
    }
}

@Composable
internal fun NumericSelectorPanel(
    label: String,
    value: String,
    unit: String,
    rangeLabel: String,
    min: Int,
    max: Int,
    current: Int,
    majorInterval: Int,
    onValueChange: ((Int) -> Unit)? = null,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
) {
    HudPanel(modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Label(label)
            StatusPill(text = rangeLabel, accent = true)
        }
        Spacer(Modifier.height(RepDimens.Dp22))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = RepDimens.Dp132),
            contentAlignment = Alignment.Center,
        ) {
            ValueRuler(
                min = min,
                max = max,
                current = current,
                majorInterval = majorInterval,
                onValueChange = onValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(RepDimens.Dp132),
            )
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.Center) {
                Text(
                    value,
                    color = RepColors.Volt,
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 58.sp, lineHeight = 60.sp),
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                if (unit.isNotBlank()) {
                    Spacer(Modifier.width(RepDimens.Dp8))
                    Text(
                        unit,
                        color = RepColors.OnVariant,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(bottom = RepDimens.Dp10),
                    )
                }
            }
        }
        Spacer(Modifier.height(RepDimens.Dp26))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconTileButton(
                icon = RemoveIcon,
                contentDescription = stringResource(R.string.cd_decrease, label),
                modifier = Modifier.size(RepDimens.Dp56),
                onClick = onDecrease,
            )
            Label(
                if (onValueChange == null) {
                    stringResource(R.string.setup_tap_to_adjust)
                } else {
                    stringResource(R.string.setup_drag_or_tap)
                },
                accent = true,
            )
            IconTileButton(
                icon = AddIcon,
                contentDescription = stringResource(R.string.cd_increase, label),
                modifier = Modifier.size(RepDimens.Dp56),
                onClick = onIncrease,
            )
        }
    }
}

@Composable
private fun ValueRuler(
    min: Int,
    max: Int,
    current: Int,
    majorInterval: Int,
    modifier: Modifier = Modifier,
    onValueChange: ((Int) -> Unit)? = null,
) {
    var dragResidual by remember { mutableFloatStateOf(0f) }
    var rulerWidthPx by remember { mutableIntStateOf(0) }

    Canvas(
        modifier
            .onSizeChanged { rulerWidthPx = it.width }
            .draggable(
                enabled = onValueChange != null,
                orientation = Orientation.Horizontal,
                state = rememberDraggableState { delta ->
                    val tickSpacing = (rulerWidthPx / 18f).coerceAtLeast(1f)
                    dragResidual += delta
                    val steps = (dragResidual / tickSpacing).toInt()
                    if (steps != 0) {
                        onValueChange?.invoke((current - steps).coerceIn(min, max))
                        dragResidual -= steps * tickSpacing
                    }
                },
                onDragStopped = { dragResidual = 0f },
            ),
    ) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val tickSpacing = size.width / 18f
        val visibleTicks = 18

        drawRect(
            Brush.horizontalGradient(
                listOf(
                    RepColors.SurfaceLowest.copy(alpha = 0.88f),
                    Color.Transparent,
                    RepColors.SurfaceLowest.copy(alpha = 0.88f),
                ),
            ),
        )
        drawLine(
            RepColors.Cyan.copy(alpha = 0.92f),
            Offset(centerX, 0f),
            Offset(centerX, size.height),
            strokeWidth = RepDimens.Dp2.toPx(),
            cap = StrokeCap.Round,
        )
        drawLine(
            RepColors.Volt.copy(alpha = 0.32f),
            Offset(0f, centerY),
            Offset(size.width, centerY),
            strokeWidth = RepDimens.Dp1.toPx(),
        )
        for (offset in -visibleTicks..visibleTicks) {
            val tickValue = current + offset
            if (tickValue !in min..max) continue

            val x = centerX + offset * tickSpacing
            val distance = abs(offset)
            val isMajor = tickValue % majorInterval == 0
            val height = when {
                offset == 0 -> size.height * 0.62f
                isMajor -> size.height * 0.46f
                tickValue % (majorInterval / 2).coerceAtLeast(1) == 0 -> size.height * 0.32f
                else -> size.height * 0.22f
            }
            val alpha = (1f - distance / visibleTicks.toFloat()).coerceIn(0.18f, 0.9f)
            val color = if (offset == 0) RepColors.Cyan else RepColors.OutlineStrong.copy(alpha = alpha)

            drawLine(
                color,
                Offset(x, centerY - height / 2f),
                Offset(x, centerY + height / 2f),
                strokeWidth = if (isMajor || offset == 0) RepDimens.Dp2.toPx() else RepDimens.Dp1.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
internal fun <T> UnitToggle(
    values: List<T>,
    selected: T,
    label: (T) -> String,
    onSelected: (T) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RepDimens.Pill))
            .background(RepColors.SurfaceHigh)
            .border(BorderStroke(RepDimens.Dp1, RepColors.Outline.copy(alpha = 0.45f)), RoundedCornerShape(RepDimens.Pill))
            .padding(RepDimens.Dp4),
        horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp4),
    ) {
        values.forEach { value ->
            val active = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(RepDimens.Dp42)
                    .clip(RoundedCornerShape(RepDimens.Pill))
                    .background(if (active) RepColors.SurfaceBright else Color.Transparent)
                    .border(
                        BorderStroke(RepDimens.Dp1, if (active) RepColors.OutlineStrong.copy(alpha = 0.55f) else Color.Transparent),
                        RoundedCornerShape(RepDimens.Pill),
                    )
                    .clickable(role = Role.Button) { onSelected(value) },
                contentAlignment = Alignment.Center,
            ) {
                Label(label(value), accent = active)
            }
        }
    }
}

@Composable
internal fun SummaryGrid(
    profile: PersonalProfile,
    heightUnit: HeightUnit,
    weightUnit: WeightUnit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(RepDimens.Dp18)) {
        Row(horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp14), modifier = Modifier.fillMaxWidth()) {
            SummaryMetric(stringResource(R.string.profile_gender), profile.gender?.displayLabel() ?: stringResource(R.string.setup_gender_skipped), Modifier.weight(1f))
            SummaryMetric(
                stringResource(R.string.profile_age),
                profile.age?.let { pluralStringResource(R.plurals.setup_age_value, it, it) }
                    ?: stringResource(R.string.setup_gender_skipped),
                Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp14), modifier = Modifier.fillMaxWidth()) {
            SummaryMetric(stringResource(R.string.profile_height), profile.height?.display(heightUnit) ?: stringResource(R.string.setup_gender_skipped), Modifier.weight(1f))
            SummaryMetric(stringResource(R.string.profile_weight), profile.weight?.display(weightUnit) ?: stringResource(R.string.setup_gender_skipped), Modifier.weight(1f))
        }
    }
}

@Composable
private fun SummaryMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        val skipped = stringResource(R.string.setup_gender_skipped)
        Label(label)
        Spacer(Modifier.height(RepDimens.Dp4))
        Text(
            value,
            color = if (value == skipped) RepColors.OnVariant else RepColors.OnSurface,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun GenderSelection.displayLabel(): String {
    return when (this) {
        GenderSelection.Male -> stringResource(R.string.gender_male)
        GenderSelection.Female -> stringResource(R.string.gender_female)
        GenderSelection.NonBinary -> stringResource(R.string.gender_non_binary)
        GenderSelection.PreferNotToSay -> stringResource(R.string.gender_prefer_not_to_say)
    }
}

@Composable
internal fun SkipAction(onClick: () -> Unit) {
    Text(
        stringResource(R.string.action_skip_for_now),
        color = RepColors.OnVariant,
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier
            .clip(RoundedCornerShape(RepDimens.Pill))
            .clickable(onClick = onClick)
            .padding(horizontal = RepDimens.Dp18, vertical = RepDimens.Dp10),
    )
}
