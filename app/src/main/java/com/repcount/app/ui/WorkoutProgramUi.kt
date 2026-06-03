package com.repcount.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.repcount.app.R
import com.repcount.app.domain.workout.WorkoutProgramId
import com.repcount.app.domain.workout.WorkoutRoutineTemplateId

@Composable
internal fun WorkoutProgramId.programTitle(): String {
    return when (this) {
        WorkoutProgramId.StrengthHypertrophy -> stringResource(R.string.program_strength_hypertrophy_title)
        WorkoutProgramId.ConditioningHealth -> stringResource(R.string.program_conditioning_health_title)
        WorkoutProgramId.RecoveryMobility -> stringResource(R.string.program_recovery_mobility_title)
    }
}

@Composable
internal fun WorkoutProgramId.programSubtitle(): String {
    return when (this) {
        WorkoutProgramId.StrengthHypertrophy -> stringResource(R.string.program_strength_hypertrophy_subtitle)
        WorkoutProgramId.ConditioningHealth -> stringResource(R.string.program_conditioning_health_subtitle)
        WorkoutProgramId.RecoveryMobility -> stringResource(R.string.program_recovery_mobility_subtitle)
    }
}

@Composable
internal fun WorkoutProgramId.programDescription(): String {
    return when (this) {
        WorkoutProgramId.StrengthHypertrophy -> stringResource(R.string.program_strength_hypertrophy_description)
        WorkoutProgramId.ConditioningHealth -> stringResource(R.string.program_conditioning_health_description)
        WorkoutProgramId.RecoveryMobility -> stringResource(R.string.program_recovery_mobility_description)
    }
}

internal fun WorkoutProgramId.programIcon(): ImageVector {
    return when (this) {
        WorkoutProgramId.StrengthHypertrophy -> Icons.Filled.FitnessCenter
        WorkoutProgramId.ConditioningHealth -> Icons.AutoMirrored.Filled.DirectionsRun
        WorkoutProgramId.RecoveryMobility -> Icons.Filled.SelfImprovement
    }
}

@Composable
internal fun WorkoutRoutineTemplateId.templateTitle(): String {
    return when (this) {
        WorkoutRoutineTemplateId.LowerBodyStrength -> stringResource(R.string.program_template_lower_body_strength_title)
        WorkoutRoutineTemplateId.PushStrength -> stringResource(R.string.program_template_push_strength_title)
        WorkoutRoutineTemplateId.ArmsBuilder -> stringResource(R.string.program_template_arms_builder_title)
        WorkoutRoutineTemplateId.FullBodyConditioning -> stringResource(R.string.program_template_full_body_conditioning_title)
        WorkoutRoutineTemplateId.CoreConditioning -> stringResource(R.string.program_template_core_conditioning_title)
        WorkoutRoutineTemplateId.LowEquipmentConditioning -> stringResource(R.string.program_template_low_equipment_conditioning_title)
        WorkoutRoutineTemplateId.BackCoreReset -> stringResource(R.string.program_template_back_core_reset_title)
        WorkoutRoutineTemplateId.ShoulderControl -> stringResource(R.string.program_template_shoulder_control_title)
        WorkoutRoutineTemplateId.LowImpactCore -> stringResource(R.string.program_template_low_impact_core_title)
    }
}

@Composable
internal fun WorkoutRoutineTemplateId.templateDescription(): String {
    return when (this) {
        WorkoutRoutineTemplateId.LowerBodyStrength -> stringResource(R.string.program_template_lower_body_strength_body)
        WorkoutRoutineTemplateId.PushStrength -> stringResource(R.string.program_template_push_strength_body)
        WorkoutRoutineTemplateId.ArmsBuilder -> stringResource(R.string.program_template_arms_builder_body)
        WorkoutRoutineTemplateId.FullBodyConditioning -> stringResource(R.string.program_template_full_body_conditioning_body)
        WorkoutRoutineTemplateId.CoreConditioning -> stringResource(R.string.program_template_core_conditioning_body)
        WorkoutRoutineTemplateId.LowEquipmentConditioning -> stringResource(R.string.program_template_low_equipment_conditioning_body)
        WorkoutRoutineTemplateId.BackCoreReset -> stringResource(R.string.program_template_back_core_reset_body)
        WorkoutRoutineTemplateId.ShoulderControl -> stringResource(R.string.program_template_shoulder_control_body)
        WorkoutRoutineTemplateId.LowImpactCore -> stringResource(R.string.program_template_low_impact_core_body)
    }
}
