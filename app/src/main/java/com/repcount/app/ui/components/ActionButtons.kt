package com.repcount.app.ui.components

import com.repcount.app.ui.design.RepDimens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import com.repcount.app.ui.design.RepColors

@Composable
fun PrimaryActionButton(
    text: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(RepDimens.Dp62),
        shape = RoundedCornerShape(RepDimens.Dp8),
        colors = ButtonDefaults.buttonColors(
            containerColor = RepColors.Volt,
            contentColor = Color.Black,
            disabledContainerColor = RepColors.SurfaceHigh,
            disabledContentColor = RepColors.OnVariant.copy(alpha = 0.55f),
        ),
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(RepDimens.Dp22))
        Spacer(Modifier.width(RepDimens.Dp8))
        Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun GhostActionButton(
    text: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    danger: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(RepDimens.Dp56),
        shape = RoundedCornerShape(RepDimens.Dp8),
        border = BorderStroke(RepDimens.Dp1, if (danger) RepColors.Error.copy(alpha = 0.6f) else RepColors.OutlineStrong.copy(alpha = 0.55f)),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = if (danger) RepColors.Error else RepColors.OnSurface,
        ),
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(RepDimens.Dp20))
        Spacer(Modifier.width(RepDimens.Dp8))
        Text(text, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun IconTileButton(
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    danger: Boolean = false,
    selected: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .size(RepDimens.Dp64)
            .clip(RoundedCornerShape(RepDimens.Dp12))
            .background(
                when {
                    !enabled -> RepColors.SurfaceHigh.copy(alpha = 0.5f)
                    selected -> RepColors.Volt
                    else -> RepColors.SurfaceLow.copy(alpha = 0.82f)
                },
            )
            .border(
                BorderStroke(
                    RepDimens.Dp1,
                    when {
                        !enabled -> RepColors.Outline.copy(alpha = 0.35f)
                        danger -> RepColors.Error.copy(alpha = 0.65f)
                        selected -> RepColors.Volt
                        else -> RepColors.Outline.copy(alpha = 0.6f)
                    },
                ),
                RoundedCornerShape(RepDimens.Dp12),
            ),
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = when {
                !enabled -> RepColors.OnVariant.copy(alpha = 0.45f)
                selected -> Color.Black
                danger -> RepColors.Error
                else -> RepColors.OnSurface
            },
        )
    }
}
