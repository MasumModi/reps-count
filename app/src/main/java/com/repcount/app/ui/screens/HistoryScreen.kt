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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.repcount.app.R
import com.repcount.app.domain.workout.WorkoutSession
import com.repcount.app.ui.components.AppFrame
import com.repcount.app.ui.components.EmptyState
import com.repcount.app.ui.components.HudPanel
import com.repcount.app.ui.components.Label
import com.repcount.app.ui.components.NavItem
import com.repcount.app.ui.components.SegmentedFilter
import com.repcount.app.ui.components.TelemetryBars
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepDimens
import com.repcount.app.ui.design.RepSpacing
import com.repcount.app.ui.exerciseIcon
import com.repcount.app.ui.exerciseLabel
import com.repcount.app.ui.formatDateTime
import com.repcount.app.ui.formatDuration
import java.util.Calendar

internal enum class HistoryTimeFilter {
    Week,
    Month,
    Year,
}

@Composable
fun HistoryScreen(
    sessions: List<WorkoutSession>,
    onHome: () -> Unit,
    onStartWorkout: () -> Unit,
    onProfile: () -> Unit,
) {
    val weekFilter = stringResource(R.string.history_filter_week)
    val monthFilter = stringResource(R.string.history_filter_month)
    val yearFilter = stringResource(R.string.history_filter_year)
    val filterLabels = listOf(
        HistoryTimeFilter.Week to weekFilter,
        HistoryTimeFilter.Month to monthFilter,
        HistoryTimeFilter.Year to yearFilter,
    )
    var filter by remember { mutableStateOf(HistoryTimeFilter.Week) }
    val selectedFilterLabel = filterLabels.first { it.first == filter }.second
    val filteredSessions = remember(sessions, filter) {
        filterHistorySessions(
            sessions = sessions,
            filter = filter,
            nowMillis = System.currentTimeMillis(),
        )
    }
    AppFrame(
        title = stringResource(R.string.nav_history),
        trailingIcon = null,
        activeNav = NavItem.History,
        onHome = onHome,
        onHistory = {},
        onWorkout = onStartWorkout,
        onProfile = onProfile,
    ) {
        LazyColumn(
            contentPadding = PaddingValues(RepSpacing.Gutter),
            verticalArrangement = Arrangement.spacedBy(RepDimens.Dp16),
        ) {
            item {
                SegmentedFilter(
                    values = filterLabels.map { it.second },
                    selected = selectedFilterLabel,
                    onSelected = { selected ->
                        filter = filterLabels.first { it.second == selected }.first
                    },
                )
            }
            item {
                Label(stringResource(R.string.history_this_filter, selectedFilterLabel))
            }
            if (filteredSessions.isEmpty()) {
                item {
                    EmptyState(
                        title = stringResource(R.string.history_empty_title),
                        body = stringResource(R.string.history_empty_body),
                        icon = Icons.Outlined.Timeline,
                    )
                }
            } else {
                items(filteredSessions, key = { it.id }) { session ->
                    HistoryCard(session)
                }
            }
        }
    }
}

internal fun filterHistorySessions(
    sessions: List<WorkoutSession>,
    filter: HistoryTimeFilter,
    nowMillis: Long,
): List<WorkoutSession> {
    val startMillis = historyFilterStartMillis(filter = filter, nowMillis = nowMillis)
    return sessions.filter { session ->
        session.startedAtMillis in startMillis..nowMillis
    }
}

private fun historyFilterStartMillis(filter: HistoryTimeFilter, nowMillis: Long): Long {
    val calendar = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        when (filter) {
            HistoryTimeFilter.Week -> {
                set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
            }
            HistoryTimeFilter.Month -> {
                set(Calendar.DAY_OF_MONTH, 1)
            }
            HistoryTimeFilter.Year -> {
                set(Calendar.DAY_OF_YEAR, 1)
            }
        }
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return calendar.timeInMillis
}

@Composable
private fun HistoryCard(session: WorkoutSession) {
    val exerciseName = exerciseLabel(session.exercise)

    HudPanel {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp12)) {
                Box(
                    modifier = Modifier
                        .size(RepDimens.Dp44)
                        .clip(RoundedCornerShape(RepDimens.Dp8))
                        .background(RepColors.SurfaceHighest),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(exerciseIcon(session.exercise), contentDescription = null, tint = RepColors.Volt)
                }
                Column {
                    Text(exerciseName, color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Label(
                        pluralStringResource(
                            R.plurals.history_duration_reps,
                            session.totalReps,
                            formatDuration(session.durationSeconds),
                            session.totalReps,
                        ),
                    )
                }
            }
            Label(formatDateTime(session.startedAtMillis))
        }
        Spacer(Modifier.height(RepDimens.Dp14))
        if (session.setReps.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.history_set_breakdown_missing_title),
                body = stringResource(R.string.workout_set_breakdown_missing),
                icon = Icons.Outlined.Timeline,
            )
        } else {
            TelemetryBars(
                values = session.setReps.mapIndexed { index, reps ->
                    reps / session.targetRepsForSet(index + 1).toFloat().coerceAtLeast(1f)
                },
                activeIndex = session.setReps.indices.maxByOrNull { session.setReps[it] },
                height = RepDimens.Dp34,
            )
        }
    }
}
