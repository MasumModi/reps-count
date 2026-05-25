package com.repcount.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.repcount.app.domain.workout.WorkoutSession
import com.repcount.app.domain.profile.GenderSelection
import com.repcount.app.domain.profile.HeightUnit
import com.repcount.app.domain.profile.PersonalProfile
import com.repcount.app.domain.profile.ProfileStats
import com.repcount.app.domain.profile.ProfileStatsCalculator
import com.repcount.app.domain.profile.WeightUnit
import com.repcount.app.ui.components.AppFrame
import com.repcount.app.ui.components.EmptyState
import com.repcount.app.ui.components.HudPanel
import com.repcount.app.ui.components.Label
import com.repcount.app.ui.components.NavItem
import com.repcount.app.ui.components.ProfileIcon
import com.repcount.app.ui.components.SectionHeader
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepSpacing
import com.repcount.app.ui.formatDuration
import com.repcount.app.ui.formatShortDate
import java.util.Calendar
import java.util.Locale

@Composable
fun ProfileScreen(
    profile: PersonalProfile,
    sessions: List<WorkoutSession>,
    onHome: () -> Unit,
    onHistory: () -> Unit,
    onStartWorkout: () -> Unit,
    onEditProfile: () -> Unit,
    onPremium: () -> Unit,
) {
    val nowMillis = remember(sessions) { System.currentTimeMillis() }
    val stats = remember(sessions, nowMillis) {
        ProfileStatsCalculator.calculate(sessions = sessions, nowMillis = nowMillis)
    }

    AppFrame(
        title = "Profile",
        trailingIcon = Icons.Filled.Settings,
        onTrailing = onEditProfile,
        activeNav = NavItem.Profile,
        onHome = onHome,
        onHistory = onHistory,
        onWorkout = onStartWorkout,
        onProfile = {},
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(RepSpacing.Gutter),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                ProfileHeader(profile = profile)
            }
            item {
                PersonalBaselinePanel(profile = profile, onEditProfile = onEditProfile)
            }
            item {
                FitnessSnapshot(stats = stats)
            }
            item {
                ActivitySummary(stats = stats, nowMillis = nowMillis, onHistory = onHistory)
            }
            item {
                ProfileActions(
                    stats = stats,
                    onEditProfile = onEditProfile,
                    onHistory = onHistory,
                    onPremium = onPremium,
                )
            }
        }
    }
}

@Composable
private fun ProfileHeader(profile: PersonalProfile) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(RepColors.SurfaceHighest)
                .border(1.dp, RepColors.Volt.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(ProfileIcon, contentDescription = null, tint = RepColors.Volt, modifier = Modifier.size(34.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("RepCount Athlete", color = RepColors.OnSurface, style = MaterialTheme.typography.headlineMedium)
            StatusPill(
                text = if (profile.hasBaselineData()) "Baseline Set" else "Baseline Needed",
                accent = profile.hasBaselineData(),
            )
        }
    }
}

@Composable
private fun PersonalBaselinePanel(
    profile: PersonalProfile,
    onEditProfile: () -> Unit,
) {
    HudPanel(active = profile.hasBaselineData()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Label("Personal Baseline", accent = profile.hasBaselineData())
            IconButton(onClick = onEditProfile, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Filled.Settings, contentDescription = "Edit profile", tint = RepColors.OnVariant, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BaselineMetric("Gender", profile.gender.shortLabel(), Modifier.weight(1f))
            BaselineMetric("Age", profile.age?.toString() ?: "--", Modifier.weight(1f))
            BaselineMetric("Height", profile.height?.display(HeightUnit.Metric) ?: "--", Modifier.weight(1f))
            BaselineMetric("Weight", profile.weight?.display(WeightUnit.Kilograms) ?: "--", Modifier.weight(1f))
        }
    }
}

@Composable
private fun BaselineMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .height(72.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(RepColors.SurfaceHighest.copy(alpha = 0.54f))
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Label(label)
        Text(
            text = value,
            color = RepColors.OnSurface,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun FitnessSnapshot(stats: ProfileStats) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader("Fitness Snapshot")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            MomentumCard(stats = stats, modifier = Modifier.weight(1f))
            ProgressStack(stats = stats, modifier = Modifier.weight(1f))
        }
        HudPanel {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FocusMetric(
                    label = "Top Exercise",
                    value = stats.topExercise ?: "No Data",
                    icon = Icons.Filled.FitnessCenter,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(44.dp)
                        .background(RepColors.Outline.copy(alpha = 0.35f)),
                )
                FocusMetric(
                    label = "Focus Area",
                    value = stats.focusArea,
                    icon = Icons.Outlined.Insights,
                    modifier = Modifier.weight(1f),
                    accent = stats.totalWorkouts > 0,
                )
            }
        }
    }
}

@Composable
private fun MomentumCard(
    stats: ProfileStats,
    modifier: Modifier = Modifier,
) {
    HudPanel(modifier = modifier) {
        Label("Momentum")
        Spacer(Modifier.height(10.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            CircularScore(
                score = stats.momentumScore,
                modifier = Modifier.size(110.dp),
                color = if (stats.momentumScore >= 70) RepColors.Cyan else RepColors.Volt,
            )
        }
        Spacer(Modifier.height(10.dp))
        StatusPill(
            text = when {
                stats.totalWorkouts == 0 -> "No Data"
                stats.momentumScore >= 75 -> "Strong"
                stats.momentumScore >= 45 -> "Building"
                else -> "Restart"
            },
            accent = stats.momentumScore >= 45,
            cyan = stats.momentumScore >= 75,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
    }
}

@Composable
private fun CircularScore(
    score: Int,
    modifier: Modifier = Modifier,
    color: Color = RepColors.Volt,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(110.dp)) {
            drawCircle(RepColors.SurfaceHighest, style = Stroke(width = 9.dp.toPx()))
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = score.coerceIn(0, 100) / 100f * 360f,
                useCenter = false,
                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        Text(
            score.toString(),
            color = RepColors.OnSurface,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ProgressStack(
    stats: ProfileStats,
    modifier: Modifier = Modifier,
) {
    HudPanel(modifier = modifier) {
        ProgressLine("Volume", stats.volumeScore, RepColors.Volt)
        Spacer(Modifier.height(14.dp))
        ProgressLine("Consistency", stats.consistencyScore, RepColors.Volt)
        Spacer(Modifier.height(14.dp))
        ProgressLine("Recency", stats.recencyScore, RepColors.Cyan)
    }
}

@Composable
private fun ProgressLine(
    label: String,
    value: Int,
    color: Color,
) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Label(label)
            Label("${value.coerceIn(0, 100)}%", accent = color == RepColors.Volt)
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(RepColors.SurfaceHighest),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(value.coerceIn(0, 100) / 100f)
                    .height(6.dp)
                    .background(color, RoundedCornerShape(3.dp)),
            )
        }
    }
}

@Composable
private fun FocusMetric(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (accent) RepColors.Volt.copy(alpha = 0.14f) else RepColors.SurfaceHighest),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = if (accent) RepColors.Volt else RepColors.OnVariant, modifier = Modifier.size(20.dp))
        }
        Column {
            Label(label)
            Text(value, color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium, maxLines = 1)
        }
    }
}

@Composable
private fun ActivitySummary(
    stats: ProfileStats,
    nowMillis: Long,
    onHistory: () -> Unit,
) {
    HudPanel {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SummaryStat("Workouts", stats.totalWorkouts.toString(), Modifier.weight(1f))
            SummaryStat("Reps", compactNumber(stats.totalReps), Modifier.weight(1f), accent = true)
            SummaryStat("Streak", stats.currentStreakDays.toString(), Modifier.weight(1f), icon = Icons.Filled.LocalFireDepartment)
        }
        Spacer(Modifier.height(18.dp))
        SectionHeader("Recent Activity", action = if (stats.recentSessions.isEmpty()) null else "History", onAction = onHistory)
        Spacer(Modifier.height(10.dp))
        if (stats.recentSessions.isEmpty()) {
            EmptyState(
                title = "No saved workouts",
                body = "Complete a tracked workout and your saved activity will appear here.",
                icon = Icons.Filled.History,
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                stats.recentSessions.forEach { session ->
                    RecentActivityRow(session = session, nowMillis = nowMillis, onClick = onHistory)
                }
            }
        }
    }
}

@Composable
private fun SummaryStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
    icon: ImageVector? = null,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                value,
                color = if (accent) RepColors.Volt else RepColors.OnSurface,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = RepColors.Volt, modifier = Modifier.size(18.dp))
            }
        }
        Label(label)
    }
}

@Composable
private fun RecentActivityRow(
    session: WorkoutSession,
    nowMillis: Long,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .background(RepColors.SurfaceHighest.copy(alpha = 0.45f))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(RepColors.SurfaceHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.FitnessCenter, contentDescription = null, tint = RepColors.OnSurface, modifier = Modifier.size(18.dp))
            }
            Column {
                Text(session.exercise, color = RepColors.OnSurface, style = MaterialTheme.typography.bodyMedium)
                Label("${session.totalReps} reps - ${formatDuration(session.durationSeconds)}")
            }
        }
        Label(relativeActivityDate(session.startedAtMillis, nowMillis))
    }
}

@Composable
private fun ProfileActions(
    stats: ProfileStats,
    onEditProfile: () -> Unit,
    onHistory: () -> Unit,
    onPremium: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader("Account")
        HudPanel {
            ActionRow(
                title = "Personal setup",
                value = "Edit",
                icon = ProfileIcon,
                onClick = onEditProfile,
            )
            ActionDivider()
            ActionRow(
                title = "Workout history",
                value = "${stats.totalWorkouts} saved",
                icon = Icons.Filled.History,
                onClick = onHistory,
            )
            ActionDivider()
            ActionRow(
                title = "Premium",
                value = "Manage",
                icon = Icons.Filled.CheckCircle,
                onClick = onPremium,
            )
            ActionDivider()
            ActionRow(
                title = "Average workout",
                value = if (stats.averageWorkoutSeconds == 0L) "--" else formatDuration(stats.averageWorkoutSeconds),
                icon = Icons.Outlined.Timer,
                onClick = onHistory,
            )
        }
    }
}

@Composable
private fun ActionRow(
    title: String,
    value: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(icon, contentDescription = null, tint = RepColors.OnVariant, modifier = Modifier.size(22.dp))
            Text(title, color = RepColors.OnSurface, style = MaterialTheme.typography.bodyMedium)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Label(value)
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = RepColors.OnVariant, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun ActionDivider() {
    Spacer(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(RepColors.Outline.copy(alpha = 0.35f)),
    )
}

@Composable
private fun StatusPill(
    text: String,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
    cyan: Boolean = false,
) {
    val color = when {
        cyan -> RepColors.Cyan
        accent -> RepColors.Volt
        else -> RepColors.OnVariant
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.28f), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(text.uppercase(Locale.US), color = color, style = MaterialTheme.typography.labelSmall)
    }
}

private fun PersonalProfile.hasBaselineData(): Boolean {
    return gender != null || age != null || height != null || weight != null
}

private fun GenderSelection?.shortLabel(): String {
    return when (this) {
        GenderSelection.Male -> "M"
        GenderSelection.Female -> "F"
        GenderSelection.NonBinary -> "NB"
        GenderSelection.PreferNotToSay -> "--"
        null -> "--"
    }
}

private fun compactNumber(value: Int): String {
    if (value < 1_000) return value.toString()
    val thousands = value / 1_000f
    return if (value % 1_000 == 0) {
        "${value / 1_000}k"
    } else {
        String.format(Locale.US, "%.1fk", thousands)
    }
}

private fun relativeActivityDate(millis: Long, nowMillis: Long): String {
    val today = dayStart(nowMillis)
    val activityDay = dayStart(millis)
    val daysAgo = ((today - activityDay) / DayMillis).coerceAtLeast(0)
    return when (daysAgo) {
        0L -> "Today"
        1L -> "Yesterday"
        in 2L..6L -> "${daysAgo}d ago"
        else -> formatShortDate(millis)
    }
}

private fun dayStart(millis: Long): Long {
    return Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private const val DayMillis = 24L * 60L * 60L * 1000L
