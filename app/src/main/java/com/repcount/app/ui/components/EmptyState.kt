package com.repcount.app.ui.components

import com.repcount.app.ui.design.RepDimens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.repcount.app.ui.design.RepColors

@Composable
fun EmptyState(
    title: String,
    body: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    HudPanel(modifier = modifier) {
        Icon(icon, contentDescription = null, tint = RepColors.Volt, modifier = Modifier.size(RepDimens.Dp28))
        Spacer(Modifier.height(RepDimens.Dp12))
        Text(title, color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium)
        Text(body, color = RepColors.OnVariant, style = MaterialTheme.typography.bodyMedium)
    }
}
