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
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.repcount.app.R
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepSpacing

enum class NavItem {
    Home,
    History,
    Workout,
    Profile,
}

@Composable
fun AppFrame(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    trailingIcon: ImageVector? = FireIcon,
    onTrailing: (() -> Unit)? = null,
    activeNav: NavItem? = null,
    onHome: (() -> Unit)? = null,
    onHistory: (() -> Unit)? = null,
    onWorkout: (() -> Unit)? = null,
    onProfile: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(RepColors.Background),
    ) {
        TechnicalGrid()
        Column(Modifier.fillMaxSize()) {
            TopHudBar(
                title = title,
                onBack = onBack,
                trailingIcon = trailingIcon,
                onTrailing = onTrailing,
            )
            Box(Modifier.weight(1f)) {
                content()
            }
            if (activeNav != null) {
                BottomHudNav(
                    active = activeNav,
                    onHome = onHome,
                    onHistory = onHistory,
                    onWorkout = onWorkout,
                    onProfile = onProfile,
                )
            }
        }
    }
}

@Composable
fun TopHudBar(
    title: String,
    onBack: (() -> Unit)? = null,
    trailingIcon: ImageVector? = FireIcon,
    onTrailing: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(RepDimens.Dp64)
            .background(RepColors.SurfaceLowest)
            .border(BorderStroke(RepDimens.Dp1, RepColors.Outline.copy(alpha = 0.8f)))
            .padding(horizontal = RepSpacing.Gutter),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(RepDimens.Dp44),
            ) {
                Icon(BackIcon, contentDescription = stringResource(R.string.cd_back), tint = RepColors.OnSurface)
            }
        } else {
            Spacer(Modifier.size(RepDimens.Dp44))
        }
        Text(
            text = title,
            color = RepColors.OnSurface,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (trailingIcon != null) {
            IconButton(
                onClick = { onTrailing?.invoke() },
                enabled = onTrailing != null,
                modifier = Modifier.size(RepDimens.Dp44),
            ) {
                Icon(
                    trailingIcon,
                    contentDescription = null,
                    tint = if (onTrailing != null) RepColors.Volt else RepColors.OnVariant,
                )
            }
        } else {
            Spacer(Modifier.size(RepDimens.Dp44))
        }
    }
}

@Composable
fun BottomHudNav(
    active: NavItem,
    onHome: (() -> Unit)?,
    onHistory: (() -> Unit)?,
    onWorkout: (() -> Unit)?,
    onProfile: (() -> Unit)?,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .height(RepDimens.Dp78)
            .background(RepColors.SurfaceLowest)
            .border(BorderStroke(RepDimens.Dp1, RepColors.Outline.copy(alpha = 0.55f)))
            .padding(horizontal = RepDimens.Dp18, vertical = RepDimens.Dp8),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NavButton(stringResource(R.string.nav_home), HomeIcon, active == NavItem.Home, onHome)
        NavButton(stringResource(R.string.nav_history), HistoryIcon, active == NavItem.History, onHistory)
        NavButton(stringResource(R.string.nav_workout), WorkoutIcon, active == NavItem.Workout, onWorkout)
        NavButton(stringResource(R.string.nav_profile), ProfileIcon, active == NavItem.Profile, onProfile)
    }
}

@Composable
private fun RowScope.NavButton(
    label: String,
    icon: ImageVector,
    active: Boolean,
    onClick: (() -> Unit)?,
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .height(RepDimens.Dp56)
            .clip(RoundedCornerShape(RepDimens.Dp8))
            .clickable(enabled = onClick != null) { onClick?.invoke() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (active) RepColors.Volt else RepColors.OnVariant,
            modifier = Modifier.size(RepDimens.Dp22),
        )
        Text(
            label,
            color = if (active) RepColors.Volt else RepColors.OnVariant,
            style = MaterialTheme.typography.labelSmall,
        )
        Spacer(Modifier.height(RepDimens.Dp3))
        Box(
            Modifier
                .width(RepDimens.Dp18)
                .height(RepDimens.Dp3)
                .background(if (active) RepColors.Volt else Color.Transparent, CircleShape),
        )
    }
}
