package com.repcount.app.ui.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
    var filter by remember { mutableStateOf("Week") }
    AppFrame(
        title = "RepCount",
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                SearchChrome()
            }
            item {
                SegmentedFilter(
                    values = listOf("Week", "Month", "Year"),
                    selected = filter,
                    onSelected = { filter = it },
                )
            }
            item {
                Label("This $filter")
            }
            if (sessions.isEmpty()) {
                item {
                    EmptyState(
                        title = "No workout history",
                        body = "Finish a tracked squat workout and it will show up here with set telemetry.",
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
            .height(52.dp)
            .border(1.dp, RepColors.Outline.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(Icons.Outlined.Search, contentDescription = null, tint = RepColors.OnVariant)
        Text("Search workout history...", color = RepColors.OnVariant.copy(alpha = 0.72f), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun HistoryCard(session: WorkoutSession) {
    HudPanel {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(RepColors.SurfaceHighest),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.FitnessCenter, contentDescription = null, tint = RepColors.Volt)
                }
                Column {
                    Text("Leg Day", color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Label("${formatDuration(session.durationSeconds)} - ${session.totalReps} reps")
                }
            }
            Label(formatDateTime(session.startedAtMillis))
        }
        Spacer(Modifier.height(14.dp))
        TelemetryBars(
            values = session.setReps.map { it / session.targetReps.toFloat().coerceAtLeast(1f) }.ifEmpty { listOf(0.3f, 0.5f, 0.7f) },
            activeIndex = session.setReps.indices.maxByOrNull { session.setReps[it] },
            height = 34.dp,
        )
    }
}
