package com.repcount.app.ui.screens

import com.repcount.app.ui.design.RepDimens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.outlined.Search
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.repcount.app.R
import com.repcount.app.domain.workout.WorkoutSession
import com.repcount.app.ui.components.AppFrame
import com.repcount.app.ui.components.EmptyState
import com.repcount.app.ui.components.HudPanel
import com.repcount.app.ui.components.Label
import com.repcount.app.ui.components.NavItem
import com.repcount.app.ui.components.SearchIcon
import com.repcount.app.ui.components.SegmentedFilter
import com.repcount.app.ui.components.TelemetryBars
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepSpacing
import com.repcount.app.ui.formatDateTime
import com.repcount.app.ui.formatDuration

@Composable
fun HistoryScreen(
    sessions: List<WorkoutSession>,
    onBack: () -> Unit,
    onStartWorkout: () -> Unit,
    onProfile: () -> Unit,
) {
    val weekFilter = stringResource(R.string.history_filter_week)
    val monthFilter = stringResource(R.string.history_filter_month)
    val yearFilter = stringResource(R.string.history_filter_year)
    var filter by remember { mutableStateOf(weekFilter) }
    AppFrame(
        title = stringResource(R.string.app_name),
        onBack = onBack,
        trailingIcon = SearchIcon,
        activeNav = NavItem.History,
        onHome = onBack,
        onHistory = {},
        onWorkout = onStartWorkout,
        onProfile = onProfile,
    ) {
        LazyColumn(
            contentPadding = PaddingValues(RepSpacing.Gutter),
            verticalArrangement = Arrangement.spacedBy(RepDimens.Dp16),
        ) {
            item {
                SearchChrome()
            }
            item {
                SegmentedFilter(
                    values = listOf(weekFilter, monthFilter, yearFilter),
                    selected = filter,
                    onSelected = { filter = it },
                )
            }
            item {
                Label(stringResource(R.string.history_this_filter, filter))
            }
            if (sessions.isEmpty()) {
                item {
                    EmptyState(
                        title = stringResource(R.string.history_empty_title),
                        body = stringResource(R.string.history_empty_body),
                        icon = Icons.Outlined.Timeline,
                    )
                }
            } else {
                items(sessions, key = { it.id }) { session ->
                    HistoryCard(session)
                }
            }
        }
    }
}

@Composable
private fun SearchChrome() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(RepDimens.Dp52)
            .border(RepDimens.Dp1, RepColors.Outline.copy(alpha = 0.55f), RoundedCornerShape(RepDimens.Dp8))
            .padding(horizontal = RepDimens.Dp14),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp10),
    ) {
        Icon(Icons.Outlined.Search, contentDescription = null, tint = RepColors.OnVariant)
        Text(stringResource(R.string.history_search_placeholder), color = RepColors.OnVariant.copy(alpha = 0.72f), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun HistoryCard(session: WorkoutSession) {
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
                    Icon(Icons.Filled.FitnessCenter, contentDescription = null, tint = RepColors.Volt)
                }
                Column {
                    Text(stringResource(R.string.history_default_workout_title), color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Label(stringResource(R.string.history_duration_reps, formatDuration(session.durationSeconds), session.totalReps))
                }
            }
            Label(formatDateTime(session.startedAtMillis))
        }
        Spacer(Modifier.height(RepDimens.Dp14))
        TelemetryBars(
            values = session.setReps.map { it / session.targetReps.toFloat().coerceAtLeast(1f) }.ifEmpty { listOf(0.3f, 0.5f, 0.7f) },
            activeIndex = session.setReps.indices.maxByOrNull { session.setReps[it] },
            height = RepDimens.Dp34,
        )
    }
}
