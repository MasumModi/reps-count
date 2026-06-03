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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.repcount.app.R
import com.repcount.app.domain.workout.ExerciseRepTotal
import com.repcount.app.domain.workout.WorkoutProgram
import com.repcount.app.domain.workout.WorkoutProgramId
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
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepDimens
import com.repcount.app.ui.design.RepSpacing
import com.repcount.app.ui.exerciseIcon
import com.repcount.app.ui.exerciseLabel
import com.repcount.app.ui.programIcon
import com.repcount.app.ui.programSubtitle
import com.repcount.app.ui.programTitle

@Composable
fun HomeScreen(
    sessions: List<WorkoutSession>,
    programs: List<WorkoutProgram>,
    onStartWorkout: () -> Unit,
    onProgramSelected: (WorkoutProgramId) -> Unit,
    onHistory: () -> Unit,
    onProfile: () -> Unit,
) {
    val stats = remember(sessions) { WorkoutStatsCalculator.dashboardStats(sessions) }
    val exerciseTotals = remember(sessions) { WorkoutStatsCalculator.exerciseRepTotals(sessions) }
    AppFrame(
        title = stringResource(R.string.app_name),
        trailingIcon = null,
        activeNav = NavItem.Home,
        onHome = {},
        onHistory = onHistory,
        onWorkout = onStartWorkout,
        onProfile = onProfile,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(RepSpacing.Gutter),
            verticalArrangement = Arrangement.spacedBy(RepDimens.Dp22),
        ) {
            item {
                TodayRepsModule(
                    reps = stats.todayReps,
                    streak = stats.streakDays,
                    progress = (stats.todayReps / 100f).coerceIn(0.06f, 1f),
                )
            }
            item {
                PrimaryActionButton(
                    text = stringResource(R.string.action_start_workout),
                    icon = StartIcon,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = RepDimens.Dp28),
                    onClick = onStartWorkout,
                )
            }
            item {
                SectionHeader(stringResource(R.string.home_programs))
                Spacer(Modifier.height(RepDimens.Dp12))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp12),
                ) {
                    programs.forEach { program ->
                        ProgramCard(
                            program = program,
                            onClick = { onProgramSelected(program.id) },
                        )
                    }
                }
            }
            item {
                SectionHeader(stringResource(R.string.home_exercise_totals))
                Spacer(Modifier.height(RepDimens.Dp12))
                if (exerciseTotals.isEmpty()) {
                    EmptyState(
                        title = stringResource(R.string.home_no_totals_title),
                        body = stringResource(R.string.home_no_totals_body),
                        icon = Icons.AutoMirrored.Outlined.TrendingUp,
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(RepDimens.Dp10)) {
                        exerciseTotals.forEach { total ->
                            ExerciseTotalRow(total = total)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayRepsModule(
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
                    .clip(RoundedCornerShape(RepDimens.Dp4))
                    .background(RepColors.SurfaceHigh)
                    .border(RepDimens.Dp1, RepColors.Outline.copy(alpha = 0.5f), RoundedCornerShape(RepDimens.Dp4))
                    .padding(horizontal = RepDimens.Dp10, vertical = RepDimens.Dp6),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp5),
            ) {
                Icon(FireIcon, contentDescription = null, tint = RepColors.Volt, modifier = Modifier.size(RepDimens.Dp16))
                Label(pluralStringResource(R.plurals.home_day_streak, streak, streak), accent = true)
            }
        }
        Box(modifier = Modifier.size(RepDimens.Dp214), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxWidth().fillMaxHeight()) {
                drawCircle(RepColors.SurfaceHighest, style = Stroke(width = RepDimens.Dp11.toPx()))
                drawArc(
                    color = RepColors.Volt,
                    startAngle = -90f,
                    sweepAngle = progress * 360f,
                    useCenter = false,
                    style = Stroke(width = RepDimens.Dp16.toPx(), cap = StrokeCap.Round),
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Label(stringResource(R.string.home_todays_reps))
                Text(reps.toString(), color = RepColors.OnSurface, style = MaterialTheme.typography.displayLarge)
                Label(stringResource(R.string.label_reps))
            }
        }
        Text(
            if (reps == 0) {
                stringResource(R.string.home_start_first_set)
            } else {
                pluralStringResource(R.plurals.home_clean_reps_logged, reps, reps)
            },
            color = RepColors.OnVariant,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ProgramCard(
    program: WorkoutProgram,
    onClick: () -> Unit,
) {
    val templateCount = pluralStringResource(
        R.plurals.program_template_count,
        program.templates.size,
        program.templates.size,
    )
    val meta = stringResource(
        R.string.program_card_meta,
        templateCount,
        stringResource(R.string.program_ai_tracked),
    )

    Box(
        modifier = Modifier
            .width(RepDimens.Dp240)
            .height(RepDimens.Dp150)
            .clip(RoundedCornerShape(RepDimens.Dp8))
            .background(
                Brush.linearGradient(
                    listOf(
                        RepColors.SurfaceHighest,
                        RepColors.SurfaceLow,
                        Color.Black,
                    ),
                ),
            )
            .border(RepDimens.Dp1, RepColors.Outline.copy(alpha = 0.55f), RoundedCornerShape(RepDimens.Dp8))
            .clickable(onClick = onClick)
            .padding(RepDimens.Dp14),
    ) {
        Canvas(Modifier.fillMaxWidth().height(RepDimens.Dp150)) {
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
        Icon(program.id.programIcon(), contentDescription = null, tint = RepColors.OnVariant.copy(alpha = 0.42f), modifier = Modifier.align(Alignment.TopEnd).size(RepDimens.Dp42))
        Column(modifier = Modifier.align(Alignment.BottomStart)) {
            Label(program.id.programSubtitle(), accent = true)
            Text(
                program.id.programTitle(),
                color = RepColors.OnSurface,
                style = MaterialTheme.typography.headlineMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(RepDimens.Dp6))
            Label(meta)
        }
        Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, tint = RepColors.OnSurface, modifier = Modifier.align(Alignment.BottomEnd))
    }
}

@Composable
private fun ExerciseTotalRow(total: ExerciseRepTotal) {
    val exerciseName = exerciseLabel(total.exercise)

    HudPanel(modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp12)) {
                Box(
                    Modifier
                        .size(RepDimens.Dp46)
                        .clip(RoundedCornerShape(RepDimens.Dp8))
                        .background(RepColors.SurfaceHighest),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(exerciseIcon(total.exercise), contentDescription = null, tint = RepColors.Volt)
                }
                Column {
                    Text(exerciseName, color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium)
                    Label(pluralStringResource(R.plurals.home_total_workouts, total.workoutCount, total.workoutCount))
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(total.totalReps.toString(), color = RepColors.Volt, style = MaterialTheme.typography.headlineLarge)
                Label(stringResource(R.string.label_reps))
            }
        }
    }
}
