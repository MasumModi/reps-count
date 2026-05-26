package com.repcount.app.ui.screens

import com.repcount.app.ui.design.RepDimens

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.repcount.app.R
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
import com.repcount.app.ui.exerciseIcon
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
        title = stringResource(R.string.nav_profile),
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
            verticalArrangement = Arrangement.spacedBy(RepDimens.Dp18),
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
        horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp14),
    ) {
        Box(
            modifier = Modifier
                .size(RepDimens.Dp68)
                .clip(CircleShape)
                .background(RepColors.SurfaceHighest)
                .border(RepDimens.Dp1, RepColors.Volt.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(ProfileIcon, contentDescription = null, tint = RepColors.Volt, modifier = Modifier.size(RepDimens.Dp34))
        }
        Column(verticalArrangement = Arrangement.spacedBy(RepDimens.Dp6)) {
            Text(stringResource(R.string.profile_athlete_name), color = RepColors.OnSurface, style = MaterialTheme.typography.headlineMedium)
            StatusPill(
                text = if (profile.hasBaselineData()) stringResource(R.string.profile_baseline_set) else stringResource(R.string.profile_baseline_needed),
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
            Label(stringResource(R.string.profile_personal_baseline), accent = profile.hasBaselineData())
            IconButton(onClick = onEditProfile, modifier = Modifier.size(RepDimens.Dp36)) {
                Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.cd_edit_profile), tint = RepColors.OnVariant, modifier = Modifier.size(RepDimens.Dp20))
            }
        }
        Spacer(Modifier.height(RepDimens.Dp8))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp8)) {
            BaselineMetric(stringResource(R.string.profile_gender), profile.gender.shortLabel(), Modifier.weight(1f))
            BaselineMetric(stringResource(R.string.profile_age), profile.age?.toString() ?: stringResource(R.string.placeholder_empty), Modifier.weight(1f))
            BaselineMetric(stringResource(R.string.profile_height), profile.height?.display(HeightUnit.Metric) ?: stringResource(R.string.placeholder_empty), Modifier.weight(1f))
            BaselineMetric(stringResource(R.string.profile_weight), profile.weight?.display(WeightUnit.Kilograms) ?: stringResource(R.string.placeholder_empty), Modifier.weight(1f))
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
            .height(RepDimens.Dp72)
            .clip(RoundedCornerShape(RepDimens.Dp6))
            .background(RepColors.SurfaceHighest.copy(alpha = 0.54f))
            .padding(horizontal = RepDimens.Dp8, vertical = RepDimens.Dp10),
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
    Column(verticalArrangement = Arrangement.spacedBy(RepDimens.Dp12)) {
        SectionHeader(stringResource(R.string.profile_fitness_snapshot))
        Row(horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp12), modifier = Modifier.fillMaxWidth()) {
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
                    label = stringResource(R.string.profile_top_exercise),
                    value = stats.topExercise ?: stringResource(R.string.profile_no_data),
                    icon = Icons.Filled.FitnessCenter,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .width(RepDimens.Dp1)
                        .height(RepDimens.Dp44)
                        .background(RepColors.Outline.copy(alpha = 0.35f)),
                )
                FocusMetric(
                    label = stringResource(R.string.profile_focus_area),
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
        Label(stringResource(R.string.profile_momentum))
        Spacer(Modifier.height(RepDimens.Dp10))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            CircularScore(
                score = stats.momentumScore,
                modifier = Modifier.size(RepDimens.Dp110),
                color = if (stats.momentumScore >= 70) RepColors.Cyan else RepColors.Volt,
            )
        }
        Spacer(Modifier.height(RepDimens.Dp10))
        StatusPill(
            text = when {
                stats.totalWorkouts == 0 -> stringResource(R.string.profile_no_data)
                stats.momentumScore >= 75 -> stringResource(R.string.profile_status_strong)
                stats.momentumScore >= 45 -> stringResource(R.string.profile_status_building)
                else -> stringResource(R.string.profile_status_restart)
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
        Canvas(Modifier.size(RepDimens.Dp110)) {
            drawCircle(RepColors.SurfaceHighest, style = Stroke(width = RepDimens.Dp9.toPx()))
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = score.coerceIn(0, 100) / 100f * 360f,
                useCenter = false,
                style = Stroke(width = RepDimens.Dp12.toPx(), cap = StrokeCap.Round),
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
        ProgressLine(stringResource(R.string.profile_volume), stats.volumeScore, RepColors.Volt)
        Spacer(Modifier.height(RepDimens.Dp14))
        ProgressLine(stringResource(R.string.profile_consistency), stats.consistencyScore, RepColors.Volt)
        Spacer(Modifier.height(RepDimens.Dp14))
        ProgressLine(stringResource(R.string.profile_recency), stats.recencyScore, RepColors.Cyan)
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
            Label(stringResource(R.string.profile_percent, value.coerceIn(0, 100)), accent = color == RepColors.Volt)
        }
        Spacer(Modifier.height(RepDimens.Dp6))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(RepDimens.Dp6)
                .clip(RoundedCornerShape(RepDimens.Dp3))
                .background(RepColors.SurfaceHighest),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(value.coerceIn(0, 100) / 100f)
                    .height(RepDimens.Dp6)
                    .background(color, RoundedCornerShape(RepDimens.Dp3)),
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
        horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp10),
    ) {
        Box(
            modifier = Modifier
                .size(RepDimens.Dp36)
                .clip(RoundedCornerShape(RepDimens.Dp6))
                .background(if (accent) RepColors.Volt.copy(alpha = 0.14f) else RepColors.SurfaceHighest),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = if (accent) RepColors.Volt else RepColors.OnVariant, modifier = Modifier.size(RepDimens.Dp20))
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
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp10)) {
            SummaryStat(stringResource(R.string.profile_workouts), stats.totalWorkouts.toString(), Modifier.weight(1f))
            SummaryStat(stringResource(R.string.label_reps), compactNumber(stats.totalReps), Modifier.weight(1f), accent = true)
            SummaryStat(stringResource(R.string.profile_streak), stats.currentStreakDays.toString(), Modifier.weight(1f), icon = Icons.Filled.LocalFireDepartment)
        }
        Spacer(Modifier.height(RepDimens.Dp18))
        SectionHeader(stringResource(R.string.profile_recent_activity), action = if (stats.recentSessions.isEmpty()) null else stringResource(R.string.nav_history), onAction = onHistory)
        Spacer(Modifier.height(RepDimens.Dp10))
        if (stats.recentSessions.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.profile_empty_workouts_title),
                body = stringResource(R.string.profile_empty_workouts_body),
                icon = Icons.Filled.History,
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(RepDimens.Dp12)) {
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
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(RepDimens.Dp4)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp4)) {
            Text(
                value,
                color = if (accent) RepColors.Volt else RepColors.OnSurface,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = RepColors.Volt, modifier = Modifier.size(RepDimens.Dp18))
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
            .clip(RoundedCornerShape(RepDimens.Dp8))
            .clickable(onClick = onClick)
            .background(RepColors.SurfaceHighest.copy(alpha = 0.45f))
            .padding(RepDimens.Dp12),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp10)) {
            Box(
                modifier = Modifier
                    .size(RepDimens.Dp36)
                    .clip(CircleShape)
                    .background(RepColors.SurfaceHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(exerciseIcon(session.exercise), contentDescription = null, tint = RepColors.OnSurface, modifier = Modifier.size(RepDimens.Dp18))
            }
            Column {
                Text(session.exercise, color = RepColors.OnSurface, style = MaterialTheme.typography.bodyMedium)
                Label(stringResource(R.string.profile_activity_summary, session.totalReps, formatDuration(session.durationSeconds)))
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
    Column(verticalArrangement = Arrangement.spacedBy(RepDimens.Dp12)) {
        SectionHeader(stringResource(R.string.profile_account))
        HudPanel {
            ActionRow(
                title = stringResource(R.string.profile_personal_setup),
                value = stringResource(R.string.action_edit),
                icon = ProfileIcon,
                onClick = onEditProfile,
            )
            ActionDivider()
            ActionRow(
                title = stringResource(R.string.profile_workout_history),
                value = stringResource(R.string.profile_saved_count, stats.totalWorkouts),
                icon = Icons.Filled.History,
                onClick = onHistory,
            )
            ActionDivider()
            ActionRow(
                title = stringResource(R.string.premium_title),
                value = stringResource(R.string.action_manage),
                icon = Icons.Filled.CheckCircle,
                onClick = onPremium,
            )
            ActionDivider()
            ActionRow(
                title = stringResource(R.string.profile_average_workout),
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
            .clip(RoundedCornerShape(RepDimens.Dp6))
            .clickable(onClick = onClick)
            .padding(vertical = RepDimens.Dp12),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp12)) {
            Icon(icon, contentDescription = null, tint = RepColors.OnVariant, modifier = Modifier.size(RepDimens.Dp22))
            Text(title, color = RepColors.OnSurface, style = MaterialTheme.typography.bodyMedium)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp6)) {
            Label(value)
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = RepColors.OnVariant, modifier = Modifier.size(RepDimens.Dp18))
        }
    }
}

@Composable
private fun ActionDivider() {
    Spacer(
        Modifier
            .fillMaxWidth()
            .height(RepDimens.Dp1)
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
            .clip(RoundedCornerShape(RepDimens.Dp4))
            .background(color.copy(alpha = 0.12f))
            .border(RepDimens.Dp1, color.copy(alpha = 0.28f), RoundedCornerShape(RepDimens.Dp4))
            .padding(horizontal = RepDimens.Dp8, vertical = RepDimens.Dp4),
    ) {
        Text(text.uppercase(Locale.US), color = color, style = MaterialTheme.typography.labelSmall)
    }
}

private fun PersonalProfile.hasBaselineData(): Boolean {
    return gender != null || age != null || height != null || weight != null
}

@Composable
private fun GenderSelection?.shortLabel(): String {
    return when (this) {
        GenderSelection.Male -> stringResource(R.string.profile_gender_m)
        GenderSelection.Female -> stringResource(R.string.profile_gender_f)
        GenderSelection.NonBinary -> stringResource(R.string.profile_gender_nb)
        GenderSelection.PreferNotToSay -> stringResource(R.string.placeholder_empty)
        null -> stringResource(R.string.placeholder_empty)
    }
}

@Composable
private fun compactNumber(value: Int): String {
    if (value < 1_000) return value.toString()
    val thousands = value / 1_000f
    return if (value % 1_000 == 0) {
        stringResource(R.string.compact_thousands_int, value / 1_000)
    } else {
        stringResource(R.string.compact_thousands_decimal, thousands)
    }
}

@Composable
private fun relativeActivityDate(millis: Long, nowMillis: Long): String {
    val today = dayStart(nowMillis)
    val activityDay = dayStart(millis)
    val daysAgo = ((today - activityDay) / DayMillis).coerceAtLeast(0)
    return when (daysAgo) {
        0L -> stringResource(R.string.profile_today)
        1L -> stringResource(R.string.profile_yesterday)
        in 2L..6L -> stringResource(R.string.profile_days_ago, daysAgo)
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
