package com.repcount.app.ui.components

import com.repcount.app.ui.design.RepDimens

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.repcount.app.R
import com.repcount.app.ui.design.RepColors

@Composable
fun StepperModule(
    label: String,
    value: Int,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
) {
    HudPanel(modifier = modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Label(label)
            Icon(icon, contentDescription = null, tint = RepColors.OnVariant, modifier = Modifier.size(RepDimens.Dp18))
        }
        Spacer(Modifier.height(RepDimens.Dp24))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            IconTileButton(RemoveIcon, stringResource(R.string.cd_decrease, label), modifier = Modifier.size(RepDimens.Dp48), onClick = onMinus)
            Text(value.toString(), color = RepColors.OnSurface, style = MaterialTheme.typography.headlineLarge)
            IconTileButton(AddIcon, stringResource(R.string.cd_increase, label), modifier = Modifier.size(RepDimens.Dp48), onClick = onPlus)
        }
    }
}

@Composable
fun SettingSwitchRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp14)) {
            Icon(icon, contentDescription = null, tint = RepColors.OnVariant, modifier = Modifier.size(RepDimens.Dp28))
            Column {
                Text(title, color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium)
                Label(subtitle)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = RepColors.Surface,
                checkedTrackColor = RepColors.Volt,
                uncheckedThumbColor = RepColors.OnVariant,
                uncheckedTrackColor = RepColors.SurfaceHighest,
            ),
        )
    }
}

@Composable
fun SegmentedFilter(
    values: List<String>,
    selected: String,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(RepDimens.Dp12))
            .background(RepColors.SurfaceHighest)
            .padding(RepDimens.Dp4),
        horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp4),
    ) {
        values.forEach { value ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(RepDimens.Dp38)
                    .clip(RoundedCornerShape(RepDimens.Dp8))
                    .background(if (value == selected) RepColors.SurfaceLow else Color.Transparent)
                    .border(
                        BorderStroke(RepDimens.Dp1, if (value == selected) RepColors.Outline.copy(alpha = 0.9f) else Color.Transparent),
                        RoundedCornerShape(RepDimens.Dp8),
                    )
                    .clickable { onSelected(value) },
                contentAlignment = Alignment.Center,
            ) {
                Label(value, accent = value == selected)
            }
        }
    }
}
