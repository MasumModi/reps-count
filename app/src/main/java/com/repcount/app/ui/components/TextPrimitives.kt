package com.repcount.app.ui.components

import com.repcount.app.ui.design.RepDimens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.repcount.app.ui.design.RepColors
import java.util.Locale

@Composable
fun Label(text: String, modifier: Modifier = Modifier, accent: Boolean = false) {
    Text(
        text = text.uppercase(Locale.US),
        modifier = modifier,
        color = if (accent) RepColors.Volt else RepColors.OnVariant,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
    )
}

@Composable
fun SectionHeader(
    title: String,
    action: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium)
        if (action != null) {
            Text(
                action.uppercase(Locale.US),
                color = RepColors.Volt,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.clickable(enabled = onAction != null) { onAction?.invoke() },
            )
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    modifier: Modifier = Modifier,
    danger: Boolean = false,
    accent: Boolean = false,
) {
    Row(
        modifier = modifier
            .background(
                when {
                    danger -> RepColors.ErrorContainer.copy(alpha = 0.88f)
                    accent -> RepColors.Volt.copy(alpha = 0.12f)
                    else -> RepColors.SurfaceLow.copy(alpha = 0.82f)
                },
                RoundedCornerShape(RepDimens.Pill),
            )
            .border(
                BorderStroke(RepDimens.Dp1, if (danger) RepColors.Error.copy(alpha = 0.45f) else RepColors.Outline.copy(alpha = 0.55f)),
                RoundedCornerShape(RepDimens.Pill),
            )
            .padding(horizontal = RepDimens.Dp16, vertical = RepDimens.Dp8),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp8),
    ) {
        Box(
            Modifier
                .size(RepDimens.Dp8)
                .background(if (danger) RepColors.Error else RepColors.Volt, CircleShape),
        )
        Text(text.uppercase(Locale.US), color = RepColors.OnSurface, style = MaterialTheme.typography.labelSmall)
    }
}
