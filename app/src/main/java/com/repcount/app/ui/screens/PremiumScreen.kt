package com.repcount.app.ui.screens

import com.repcount.app.ui.design.RepDimens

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.repcount.app.R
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
        title = stringResource(R.string.premium_title),
        onBack = onBack,
        trailingIcon = CloseIcon,
    ) {
        LazyColumn(
            contentPadding = PaddingValues(RepSpacing.Gutter),
            verticalArrangement = Arrangement.spacedBy(RepDimens.Dp18),
        ) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Label(stringResource(R.string.premium_title), accent = true)
                    Text(
                        stringResource(R.string.premium_headline),
                        color = RepColors.OnSurface,
                        style = MaterialTheme.typography.displayLarge,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        stringResource(R.string.premium_body),
                        color = RepColors.OnVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(0.82f),
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp12), modifier = Modifier.fillMaxWidth()) {
                    FeatureBento(stringResource(R.string.premium_feature_no_ads), stringResource(R.string.premium_feature_no_ads_body), Icons.Filled.Block, Modifier.weight(1f))
                    FeatureBento(stringResource(R.string.premium_feature_ai_insights), stringResource(R.string.premium_feature_ai_insights_body), Icons.Outlined.Insights, Modifier.weight(1f), accent = true)
                }
            }
            item {
                HudPanel(active = true) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp14)) {
                        Icon(Icons.Outlined.AllInclusive, contentDescription = null, tint = RepColors.Volt, modifier = Modifier.size(RepDimens.Dp38))
                        Column {
                            Text(stringResource(R.string.premium_unlimited_plans), color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(R.string.premium_unlimited_plans_body), color = RepColors.OnVariant)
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
                            Label(stringResource(R.string.premium_billed_annually))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(stringResource(R.string.premium_price), color = RepColors.OnSurface, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                                Text(stringResource(R.string.premium_price_month), color = RepColors.OnVariant, modifier = Modifier.padding(bottom = RepDimens.Dp8))
                            }
                        }
                        Label(stringResource(R.string.premium_save_20), accent = true)
                    }
                    Spacer(Modifier.height(RepDimens.Dp14))
                    PrimaryActionButton(stringResource(R.string.action_upgrade_now), Icons.AutoMirrored.Filled.ArrowForward, Modifier.fillMaxWidth()) {}
                    Spacer(Modifier.height(RepDimens.Dp10))
                    GhostActionButton(stringResource(R.string.action_back_to_training), Icons.Filled.FitnessCenter, Modifier.fillMaxWidth(), onClick = onBack)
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
            .height(RepDimens.Dp150)
            .background(
                Brush.linearGradient(
                    listOf(
                        if (accent) RepColors.SurfaceHigh else RepColors.SurfaceLow,
                        RepColors.Surface,
                    ),
                ),
                RoundedCornerShape(RepDimens.Dp8),
            )
            .border(RepDimens.Dp1, if (accent) RepColors.Volt.copy(alpha = 0.35f) else RepColors.Outline.copy(alpha = 0.55f), RoundedCornerShape(RepDimens.Dp8))
            .padding(RepDimens.Dp14),
    ) {
        Column {
            Icon(icon, contentDescription = null, tint = if (accent) RepColors.Cyan else RepColors.OnSurface, modifier = Modifier.size(RepDimens.Dp32))
            Spacer(Modifier.height(RepDimens.Dp12))
            Text(title, color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium)
            Text(body, color = RepColors.OnVariant, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun ComparisonTable() {
    HudPanel {
        ComparisonRow(stringResource(R.string.premium_feature), stringResource(R.string.premium_free), stringResource(R.string.premium_pro), header = true)
        ComparisonRow(stringResource(R.string.premium_ad_free), stringResource(R.string.premium_no), stringResource(R.string.premium_yes))
        ComparisonRow(stringResource(R.string.premium_ai_form_check), stringResource(R.string.premium_basic), stringResource(R.string.premium_advanced))
        ComparisonRow(stringResource(R.string.premium_saved_plans), stringResource(R.string.premium_saved_plan_limit), stringResource(R.string.premium_unlimited))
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
            .padding(vertical = if (header) RepDimens.Dp4 else RepDimens.Dp12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(feature, color = if (header) RepColors.OnVariant else RepColors.OnSurface, modifier = Modifier.weight(1.2f), style = if (header) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodyMedium)
        Text(free, color = RepColors.OnVariant, modifier = Modifier.weight(0.8f), textAlign = TextAlign.Center)
        if (header) {
            Text(pro, color = RepColors.Volt, modifier = Modifier.weight(0.8f), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
        } else {
            Row(modifier = Modifier.weight(0.8f), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = RepColors.Volt, modifier = Modifier.size(RepDimens.Dp18))
                Spacer(Modifier.size(RepDimens.Dp4))
                Text(pro, color = RepColors.Volt, textAlign = TextAlign.Center)
            }
        }
    }
}
