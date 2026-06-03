package com.repcount.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.repcount.app.R
import com.repcount.app.domain.workout.RoutineExerciseConfig
import com.repcount.app.domain.workout.WorkoutProgram
import com.repcount.app.domain.workout.WorkoutRoutine
import com.repcount.app.domain.workout.WorkoutRoutineTemplate
import com.repcount.app.ui.components.AppFrame
import com.repcount.app.ui.components.EmptyState
import com.repcount.app.ui.components.HudPanel
import com.repcount.app.ui.components.Label
import com.repcount.app.ui.components.NavItem
import com.repcount.app.ui.components.PrimaryActionButton
import com.repcount.app.ui.components.SectionHeader
import com.repcount.app.ui.components.StartIcon
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepDimens
import com.repcount.app.ui.design.RepSpacing
import com.repcount.app.ui.exerciseIcon
import com.repcount.app.ui.exerciseLabel
import com.repcount.app.ui.programDescription
import com.repcount.app.ui.programIcon
import com.repcount.app.ui.programSubtitle
import com.repcount.app.ui.programTitle
import com.repcount.app.ui.targetSummaryLabel
import com.repcount.app.ui.templateDescription
import com.repcount.app.ui.templateTitle

@Composable
fun ProgramDetailScreen(
    program: WorkoutProgram?,
    onStartRoutine: (WorkoutRoutine) -> Unit,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onHistory: () -> Unit,
    onWorkout: () -> Unit,
    onProfile: () -> Unit,
) {
    val title = program?.id?.programTitle() ?: stringResource(R.string.home_programs)
    AppFrame(
        title = title,
        onBack = onBack,
        trailingIcon = null,
        activeNav = NavItem.Home,
        onHome = onHome,
        onHistory = onHistory,
        onWorkout = onWorkout,
        onProfile = onProfile,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(RepSpacing.Gutter),
            verticalArrangement = Arrangement.spacedBy(RepDimens.Dp20),
        ) {
            if (program == null) {
                item {
                    EmptyState(
                        title = stringResource(R.string.program_unavailable_title),
                        body = stringResource(R.string.program_unavailable_body),
                        icon = Icons.Outlined.Category,
                    )
                }
            } else {
                item {
                    ProgramHeader(program = program)
                }
                item {
                    SectionHeader(stringResource(R.string.program_templates))
                }
                items(
                    items = program.templates,
                    key = { it.id.name },
                ) { template ->
                    val templateTitle = template.id.templateTitle()
                    RoutineTemplateCard(
                        template = template,
                        title = templateTitle,
                        onStart = { onStartRoutine(template.toRoutine(name = templateTitle)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgramHeader(program: WorkoutProgram) {
    val templateCount = pluralStringResource(
        R.plurals.program_template_count,
        program.templates.size,
        program.templates.size,
    )

    HudPanel {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp14),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(RepDimens.Dp56)
                    .clip(RoundedCornerShape(RepDimens.Dp8))
                    .background(RepColors.SurfaceHighest),
                contentAlignment = Alignment.Center,
            ) {
                Icon(program.id.programIcon(), contentDescription = null, tint = RepColors.Volt)
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(RepDimens.Dp4),
            ) {
                Label(program.id.programSubtitle(), accent = true)
                Text(program.id.programTitle(), color = RepColors.OnSurface, style = MaterialTheme.typography.headlineSmall)
                Text(program.id.programDescription(), color = RepColors.OnVariant, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Spacer(Modifier.height(RepDimens.Dp16))
        Column(verticalArrangement = Arrangement.spacedBy(RepDimens.Dp6)) {
            Label(templateCount)
            Label(stringResource(R.string.program_all_ai_tracked), accent = true)
        }
    }
}

@Composable
private fun RoutineTemplateCard(
    template: WorkoutRoutineTemplate,
    title: String,
    onStart: () -> Unit,
) {
    HudPanel {
        Column(verticalArrangement = Arrangement.spacedBy(RepDimens.Dp10)) {
            Column(verticalArrangement = Arrangement.spacedBy(RepDimens.Dp4)) {
                Text(title, color = RepColors.OnSurface, style = MaterialTheme.typography.titleLarge)
                Text(template.id.templateDescription(), color = RepColors.OnVariant, style = MaterialTheme.typography.bodyMedium)
                Label(
                    stringResource(
                        R.string.program_template_summary,
                        template.exerciseCount,
                        template.totalSetCount,
                    ),
                    accent = true,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(RepDimens.Dp8)) {
                template.exercises.forEachIndexed { index, config ->
                    TemplateExerciseRow(
                        index = index,
                        config = config,
                    )
                }
            }
            PrimaryActionButton(
                text = stringResource(R.string.action_start_routine),
                icon = StartIcon,
                modifier = Modifier.fillMaxWidth(),
                onClick = onStart,
            )
        }
    }
}

@Composable
private fun TemplateExerciseRow(
    index: Int,
    config: RoutineExerciseConfig,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp10),
        ) {
            Label((index + 1).toString(), accent = true)
            Icon(exerciseIcon(config.exercise), contentDescription = null, tint = RepColors.Volt, modifier = Modifier.size(RepDimens.Dp20))
            Text(
                exerciseLabel(config.exercise),
                color = RepColors.OnSurface,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
        Label(config.targetSummaryLabel())
    }
}
