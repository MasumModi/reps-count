package com.repcount.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.outlined.AllInclusive
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.repcount.app.ui.components.AppFrame
import com.repcount.app.ui.components.CloseIcon
import com.repcount.app.ui.components.GhostActionButton
import com.repcount.app.ui.components.HudPanel
import com.repcount.app.ui.components.Label
import com.repcount.app.ui.components.PrimaryActionButton
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepSpacing

@Composable
fun PremiumScreen(onBack: () -> Unit) {
    AppFrame(
        title = "Premium",
        onBack = onBack,
        trailingIcon = CloseIcon,
    ) {
        LazyColumn(
            contentPadding = PaddingValues(RepSpacing.Gutter),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Label("Premium", accent = true)
                    Text(
                        "Unleash Your\nPotential.",
                        color = RepColors.OnSurface,
                        style = MaterialTheme.typography.displayLarge,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        "Ad-free focus and deeper training telemetry when the MVP is ready for subscriptions.",
                        color = RepColors.OnVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(0.82f),
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    FeatureBento("No Ads", "Zero interruptions during your flow.", Icons.Filled.Block, Modifier.weight(1f))
                    FeatureBento("AI Insights", "Advanced form and velocity trends.", Icons.Outlined.Insights, Modifier.weight(1f), accent = true)
                }
            }
            item {
                HudPanel(active = true) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Icon(Icons.Outlined.AllInclusive, contentDescription = null, tint = RepColors.Volt, modifier = Modifier.size(38.dp))
                        Column {
                            Text("Unlimited Plans", color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium)
                            Text("Create and save infinite workout variations.", color = RepColors.OnVariant)
                        }
                    }
                }
            }
            item {
                ComparisonTable()
            }
            item {
                HudPanel {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                        Column {
                            Label("Billed Annually")
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text("\$9.99", color = RepColors.OnSurface, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                                Text("/month", color = RepColors.OnVariant, modifier = Modifier.padding(bottom = 8.dp))
                            }
                        }
                        Label("Save 20%", accent = true)
                    }
                    Spacer(Modifier.height(14.dp))
                    PrimaryActionButton("Upgrade Now", Icons.AutoMirrored.Filled.ArrowForward, Modifier.fillMaxWidth()) {}
                    Spacer(Modifier.height(10.dp))
                    GhostActionButton("Back to Training", Icons.Filled.FitnessCenter, Modifier.fillMaxWidth(), onClick = onBack)
                }
            }
        }
    }
}

@Composable
private fun FeatureBento(
    title: String,
    body: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
) {
    Box(
        modifier = modifier
            .height(150.dp)
            .background(
                Brush.linearGradient(
                    listOf(
                        if (accent) RepColors.SurfaceHigh else RepColors.SurfaceLow,
                        RepColors.Surface,
                    ),
                ),
                RoundedCornerShape(8.dp),
            )
            .border(1.dp, if (accent) RepColors.Volt.copy(alpha = 0.35f) else RepColors.Outline.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
            .padding(14.dp),
    ) {
        Column {
            Icon(icon, contentDescription = null, tint = if (accent) RepColors.Cyan else RepColors.OnSurface, modifier = Modifier.size(32.dp))
            Spacer(Modifier.height(12.dp))
            Text(title, color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium)
            Text(body, color = RepColors.OnVariant, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun ComparisonTable() {
    HudPanel {
        ComparisonRow("Feature", "Free", "Pro", header = true)
        ComparisonRow("Ad-Free", "No", "Yes")
        ComparisonRow("AI Form Check", "Basic", "Advanced")
        ComparisonRow("Saved Plans", "3", "Unlimited")
    }
}

@Composable
private fun ComparisonRow(
    feature: String,
    free: String,
    pro: String,
    header: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = if (header) 4.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(feature, color = if (header) RepColors.OnVariant else RepColors.OnSurface, modifier = Modifier.weight(1.2f), style = if (header) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodyMedium)
        Text(free, color = RepColors.OnVariant, modifier = Modifier.weight(0.8f), textAlign = TextAlign.Center)
        if (header) {
            Text(pro, color = RepColors.Volt, modifier = Modifier.weight(0.8f), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
        } else {
            Row(modifier = Modifier.weight(0.8f), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = RepColors.Volt, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(4.dp))
                Text(pro, color = RepColors.Volt, textAlign = TextAlign.Center)
            }
        }
    }
}
