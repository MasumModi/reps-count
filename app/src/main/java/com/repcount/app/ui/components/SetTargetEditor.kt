package com.repcount.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.repcount.app.R
import com.repcount.app.domain.workout.WorkoutTargetRules
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepDimens

@Composable
fun SetTargetEditor(
    targetRepsBySet: List<Int>,
    onTargetRepsBySetChanged: (List<Int>) -> Unit,
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.workout_set_targets),
) {
    val targets = WorkoutTargetRules.normalizeTargetRepsBySet(targetRepsBySet)

    HudPanel(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Label(title)
            Label(
                pluralStringResource(R.plurals.workout_set_count, targets.size, targets.size),
                accent = true,
            )
        }
        Spacer(Modifier.height(RepDimens.Dp14))
        Column(verticalArrangement = Arrangement.spacedBy(RepDimens.Dp10)) {
            targets.forEachIndexed { index, reps ->
                SetTargetRow(
                    setNumber = index + 1,
                    reps = reps,
                    canRemove = targets.size > WorkoutTargetRules.MinSets,
                    onDecrease = {
                        onTargetRepsBySetChanged(
                            targets.updated(index, (reps - 1).coerceAtLeast(WorkoutTargetRules.MinReps)),
                        )
                    },
                    onIncrease = {
                        onTargetRepsBySetChanged(
                            targets.updated(index, (reps + 1).coerceAtMost(WorkoutTargetRules.MaxReps)),
                        )
                    },
                    onRemove = {
                        if (targets.size > WorkoutTargetRules.MinSets) {
                            onTargetRepsBySetChanged(targets.filterIndexed { itemIndex, _ -> itemIndex != index })
                        }
                    },
                )
            }
        }
        Spacer(Modifier.height(RepDimens.Dp14))
        GhostActionButton(
            text = stringResource(R.string.action_add_set),
            icon = AddIcon,
            modifier = Modifier.fillMaxWidth(),
            enabled = targets.size < WorkoutTargetRules.MaxSets,
            onClick = {
                onTargetRepsBySetChanged(
                    targets + (targets.lastOrNull() ?: WorkoutTargetRules.DefaultTargetReps),
                )
            },
        )
    }
}

@Composable
private fun SetTargetRow(
    setNumber: Int,
    reps: Int,
    canRemove: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onRemove: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp10),
        ) {
            IconTileButton(
                icon = CloseIcon,
                contentDescription = stringResource(R.string.cd_remove_set, setNumber),
                modifier = Modifier.size(RepDimens.Dp42),
                enabled = canRemove,
                danger = true,
                onClick = onRemove,
            )
            Text(
                text = stringResource(R.string.workout_set_number, setNumber),
                color = RepColors.OnSurface,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp8),
        ) {
            IconTileButton(
                icon = RemoveIcon,
                contentDescription = stringResource(R.string.cd_decrease_set_reps, setNumber),
                modifier = Modifier.size(RepDimens.Dp42),
                enabled = reps > WorkoutTargetRules.MinReps,
                onClick = onDecrease,
            )
            Text(
                text = reps.toString(),
                modifier = Modifier.width(RepDimens.Dp44),
                color = RepColors.OnSurface,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            IconTileButton(
                icon = AddIcon,
                contentDescription = stringResource(R.string.cd_increase_set_reps, setNumber),
                modifier = Modifier.size(RepDimens.Dp42),
                enabled = reps < WorkoutTargetRules.MaxReps,
                onClick = onIncrease,
            )
        }
    }
}

private fun List<Int>.updated(index: Int, value: Int): List<Int> {
    return mapIndexed { itemIndex, item ->
        if (itemIndex == index) value else item
    }
}
