package com.repcount.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.repcount.app.domain.workout.WorkoutSession
import com.repcount.app.domain.workout.WorkoutStatsCalculator
import com.repcount.app.ui.components.AppFrame
import com.repcount.app.ui.components.EmptyState
import com.repcount.app.ui.components.FireIcon
import com.repcount.app.ui.components.HudPanel
import com.repcount.app.ui.components.Label
import com.repcount.app.ui.components.MetricTile
import com.repcount.app.ui.components.NavItem
import com.repcount.app.ui.components.PrimaryActionButton
import com.repcount.app.ui.components.SectionHeader
import com.repcount.app.ui.components.StartIcon
import com.repcount.app.ui.components.TelemetryBars
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepSpacing
import com.repcount.app.ui.formatDuration
import com.repcount.app.ui.formatShortDate

@Composable
fun HomeScreen(
    sessions: List<WorkoutSession>,
    onStartWorkout: () -> Unit,
    onHistory: () -> Unit,
    onProfile: () -> Unit,
    onPremium: () -> Unit,
) {
    val stats = remember(sessions) { WorkoutStatsCalculator.dashboardStats(sessions) }
    AppFrame(
        title = "RepCount",
        trailingIcon = FireIcon,
        onTrailing = onPremium,
        activeNav = NavItem.Home,
        onHome = {},
        onHistory = onHistory,
        onWorkout = onStartWorkout,
        onProfile = onProfile,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(RepSpacing.Gutter),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            item {
                TodayLoadModule(
                    load = stats.todayLoad,
                    reps = stats.todayReps,
                    streak = stats.streakDays,
                    progress = (stats.todayLoad / 10_000f).coerceIn(0.06f, 1f),
                )
            }
            item {
                PrimaryActionButton(
                    text = "Start Workout",
                    icon = StartIcon,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp),
                    onClick = onStartWorkout,
                )
            }
            item {
                SectionHeader("Programs", action = "View All")
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ProgramCard("Strength", "Hypertrophy", Icons.Filled.FitnessCenter)
                    ProgramCard("HIIT", "Conditioning", Icons.AutoMirrored.Filled.DirectionsRun)
                    ProgramCard("Mobility", "Recovery", Icons.Filled.SelfImprovement)
                }
            }
            item {
                SectionHeader("Recent Logs", action = "History", onAction = onHistory)
                Spacer(Modifier.height(12.dp))
                if (sessions.isEmpty()) {
                    EmptyState(
                        title = "No logs yet",
                        body = "Your squat sessions will appear here after the first tracked workout.",
                        icon = Icons.AutoMirrored.Outlined.TrendingUp,
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        sessions.take(3).forEach { session ->
                            RecentSessionRow(session = session, onClick = onHistory)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayLoadModule(
    load: Int,
    reps: Int,
    streak: Int,
    progress: Float,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopEnd) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(RepColors.SurfaceHigh)
                    .border(1.dp, RepColors.Outline.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(FireIcon, contentDescription = null, tint = RepColors.Volt, modifier = Modifier.size(16.dp))
                Label("$streak Day Streak", accent = true)
            }
        }
        Box(modifier = Modifier.size(214.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxWidth().fillMaxHeight()) {
                drawCircle(RepColors.SurfaceHighest, style = Stroke(width = 11.dp.toPx()))
                drawArc(
                    color = RepColors.Volt,
                    startAngle = -90f,
                    sweepAngle = progress * 360f,
                    useCenter = false,
                    style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round),
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Label("Today's Load")
                Text(load.toString(), color = RepColors.OnSurface, style = MaterialTheme.typography.displayLarge)
                Label("LBS")
            }
        }
        Text(
            if (reps == 0) "Start your first tracked set to build today's volume."
            else "$reps clean reps logged today.",
            color = RepColors.OnVariant,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ProgramCard(
    title: String,
    category: String,
    icon: ImageVector,
) {
    Box(
        modifier = Modifier
            .width(240.dp)
            .height(132.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        RepColors.SurfaceHighest,
                        RepColors.SurfaceLow,
                        Color.Black,
                    ),
                ),
            )
            .border(1.dp, RepColors.Outline.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
            .padding(14.dp),
    ) {
        Canvas(Modifier.fillMaxWidth().height(132.dp)) {
            repeat(5) { index ->
                val x = size.width * (index + 1) / 6f
                drawLine(
                    RepColors.Volt.copy(alpha = 0.08f + index * 0.02f),
                    Offset(x, size.height * 0.18f),
                    Offset(x - 68f, size.height),
                    strokeWidth = 3f,
                )
            }
        }
        Icon(icon, contentDescription = null, tint = RepColors.OnVariant.copy(alpha = 0.42f), modifier = Modifier.align(Alignment.TopEnd).size(42.dp))
        Column(modifier = Modifier.align(Alignment.BottomStart)) {
            Label(category, accent = true)
            Text(title, color = RepColors.OnSurface, style = MaterialTheme.typography.headlineLarge)
        }
        Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, tint = RepColors.OnSurface, modifier = Modifier.align(Alignment.BottomEnd))
    }
}

@Composable
private fun RecentSessionRow(session: WorkoutSession, onClick: () -> Unit) {
    HudPanel(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(RepColors.SurfaceHighest),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.FitnessCenter, contentDescription = null, tint = RepColors.Volt)
                }
                Column {
                    Text(session.exercise, color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium)
                    Label("${formatDuration(session.durationSeconds)} - ${formatShortDate(session.startedAtMillis)}")
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${session.totalReps}", color = RepColors.Volt, style = MaterialTheme.typography.headlineLarge)
                Label("reps")
            }
        }
        Spacer(Modifier.height(12.dp))
        TelemetryBars(
            values = session.setReps.map { it / session.targetReps.toFloat().coerceAtLeast(1f) }.ifEmpty { listOf(0.2f, 0.4f, 0.3f) },
            activeIndex = session.setReps.indices.maxByOrNull { session.setReps[it] },
            height = 28.dp,
        )
    }
}
