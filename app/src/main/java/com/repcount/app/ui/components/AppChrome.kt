package com.repcount.app.ui.components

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
import androidx.compose.ui.unit.dp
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
    trailingIcon: ImageVector = FireIcon,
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
    trailingIcon: ImageVector = FireIcon,
    onTrailing: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(64.dp)
            .background(RepColors.SurfaceLowest)
            .border(BorderStroke(1.dp, RepColors.Outline.copy(alpha = 0.8f)))
            .padding(horizontal = RepSpacing.Gutter),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(
            onClick = { onBack?.invoke() },
            enabled = onBack != null,
            modifier = Modifier.size(44.dp),
        ) {
            if (onBack != null) {
                Icon(BackIcon, contentDescription = "Back", tint = RepColors.OnSurface)
            }
        }
        Text(
            text = title,
            color = RepColors.OnSurface,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        IconButton(
            onClick = { onTrailing?.invoke() },
            enabled = onTrailing != null,
            modifier = Modifier.size(44.dp),
        ) {
            Icon(
                trailingIcon,
                contentDescription = null,
                tint = if (onTrailing != null) RepColors.Volt else RepColors.OnVariant,
            )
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
            .height(78.dp)
            .background(RepColors.SurfaceLowest)
            .border(BorderStroke(1.dp, RepColors.Outline.copy(alpha = 0.55f)))
            .padding(horizontal = 18.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NavButton("Home", HomeIcon, active == NavItem.Home, onHome)
        NavButton("History", HistoryIcon, active == NavItem.History, onHistory)
        NavButton("Workout", WorkoutIcon, active == NavItem.Workout, onWorkout)
        NavButton("Profile", ProfileIcon, active == NavItem.Profile, onProfile)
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
            .height(56.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = onClick != null) { onClick?.invoke() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (active) RepColors.Volt else RepColors.OnVariant,
            modifier = Modifier.size(22.dp),
        )
        Text(
            label,
            color = if (active) RepColors.Volt else RepColors.OnVariant,
            style = MaterialTheme.typography.labelSmall,
        )
        Spacer(Modifier.height(3.dp))
        Box(
            Modifier
                .width(18.dp)
                .height(3.dp)
                .background(if (active) RepColors.Volt else Color.Transparent, CircleShape),
        )
    }
}
