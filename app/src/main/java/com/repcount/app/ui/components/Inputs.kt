package com.repcount.app.ui.components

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
import androidx.compose.ui.unit.dp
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
            Icon(icon, contentDescription = null, tint = RepColors.OnVariant, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            IconTileButton(RemoveIcon, "Decrease $label", modifier = Modifier.size(48.dp), onClick = onMinus)
            Text(value.toString(), color = RepColors.OnSurface, style = MaterialTheme.typography.headlineLarge)
            IconTileButton(AddIcon, "Increase $label", modifier = Modifier.size(48.dp), onClick = onPlus)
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
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Icon(icon, contentDescription = null, tint = RepColors.OnVariant, modifier = Modifier.size(28.dp))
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
            .clip(RoundedCornerShape(12.dp))
            .background(RepColors.SurfaceHighest)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        values.forEach { value ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (value == selected) RepColors.SurfaceLow else Color.Transparent)
                    .border(
                        BorderStroke(1.dp, if (value == selected) RepColors.Outline.copy(alpha = 0.9f) else Color.Transparent),
                        RoundedCornerShape(8.dp),
                    )
                    .clickable { onSelected(value) },
                contentAlignment = Alignment.Center,
            ) {
                Label(value, accent = value == selected)
            }
        }
    }
}
