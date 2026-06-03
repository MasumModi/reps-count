package com.repcount.app.domain.workout

enum class WorkoutProgramId {
    StrengthHypertrophy,
    ConditioningHealth,
    RecoveryMobility,
}

enum class WorkoutRoutineTemplateId {
    LowerBodyStrength,
    PushStrength,
    ArmsBuilder,
    FullBodyConditioning,
    CoreConditioning,
    LowEquipmentConditioning,
    BackCoreReset,
    ShoulderControl,
    LowImpactCore,
}

data class WorkoutProgram(
    val id: WorkoutProgramId,
    val templates: List<WorkoutRoutineTemplate>,
)

data class WorkoutRoutineTemplate(
    val id: WorkoutRoutineTemplateId,
    val programId: WorkoutProgramId,
    val exercises: List<RoutineExerciseConfig>,
    val audioCues: Boolean = true,
) {
    val exerciseCount: Int = exercises.size
    val totalSetCount: Int = exercises.sumOf { it.targetSets }

    fun toRoutine(name: String): WorkoutRoutine {
        return WorkoutRoutine(
            name = name,
            exercises = exercises,
            audioCues = audioCues,
        )
    }
}

object WorkoutProgramCatalog {
    val programs: List<WorkoutProgram> = listOf(
        program(
            id = WorkoutProgramId.StrengthHypertrophy,
            templates = listOf(
                WorkoutRoutineTemplate(
                    id = WorkoutRoutineTemplateId.LowerBodyStrength,
                    programId = WorkoutProgramId.StrengthHypertrophy,
                    exercises = listOf(
                        routineExercise(
                            WorkoutExercise.Squats,
                            targetRepsBySet = listOf(12, 12, 10),
                            restSeconds = 75,
                        ),
                        routineExercise(
                            WorkoutExercise.Lunges,
                            targetRepsBySet = listOf(10, 10, 8),
                            restSeconds = 75,
                        ),
                        routineExercise(
                            WorkoutExercise.SplitSquats,
                            targetRepsBySet = listOf(8, 8, 8),
                            restSeconds = 90,
                        ),
                    ),
                ),
                WorkoutRoutineTemplate(
                    id = WorkoutRoutineTemplateId.PushStrength,
                    programId = WorkoutProgramId.StrengthHypertrophy,
                    exercises = listOf(
                        routineExercise(
                            WorkoutExercise.PushUps,
                            targetRepsBySet = listOf(12, 12, 10),
                            restSeconds = 75,
                        ),
                        routineExercise(
                            WorkoutExercise.WidePushUps,
                            targetRepsBySet = listOf(10, 10, 8),
                            restSeconds = 75,
                        ),
                        routineExercise(
                            WorkoutExercise.PikePushUps,
                            targetRepsBySet = listOf(8, 8, 6),
                            restSeconds = 90,
                        ),
                    ),
                ),
                WorkoutRoutineTemplate(
                    id = WorkoutRoutineTemplateId.ArmsBuilder,
                    programId = WorkoutProgramId.StrengthHypertrophy,
                    exercises = listOf(
                        routineExercise(
                            WorkoutExercise.TricepsDips,
                            targetRepsBySet = listOf(10, 10, 8),
                            restSeconds = 75,
                        ),
                        routineExercise(
                            WorkoutExercise.BicepCurls,
                            targetRepsBySet = listOf(12, 12, 10),
                            restSeconds = 60,
                        ),
                        routineExercise(
                            WorkoutExercise.DiamondPushUps,
                            targetRepsBySet = listOf(8, 8, 6),
                            restSeconds = 90,
                        ),
                    ),
                ),
            ),
        ),
        program(
            id = WorkoutProgramId.ConditioningHealth,
            templates = listOf(
                WorkoutRoutineTemplate(
                    id = WorkoutRoutineTemplateId.FullBodyConditioning,
                    programId = WorkoutProgramId.ConditioningHealth,
                    exercises = listOf(
                        routineExercise(
                            WorkoutExercise.Squats,
                            targetRepsBySet = listOf(15, 15),
                            restSeconds = 45,
                        ),
                        routineExercise(
                            WorkoutExercise.PushUps,
                            targetRepsBySet = listOf(10, 10),
                            restSeconds = 45,
                        ),
                        routineExercise(
                            WorkoutExercise.MountainClimbers,
                            targetRepsBySet = listOf(20, 20),
                            restSeconds = 45,
                        ),
                        routineExercise(
                            WorkoutExercise.PlankUpDowns,
                            targetRepsBySet = listOf(12, 12),
                            restSeconds = 45,
                        ),
                    ),
                ),
                WorkoutRoutineTemplate(
                    id = WorkoutRoutineTemplateId.CoreConditioning,
                    programId = WorkoutProgramId.ConditioningHealth,
                    exercises = listOf(
                        routineExercise(
                            WorkoutExercise.Crunches,
                            targetRepsBySet = listOf(15, 15, 12),
                            restSeconds = 45,
                        ),
                        routineExercise(
                            WorkoutExercise.LegRaises,
                            targetRepsBySet = listOf(12, 12, 10),
                            restSeconds = 45,
                        ),
                        routineExercise(
                            WorkoutExercise.MountainClimbers,
                            targetRepsBySet = listOf(20, 20, 16),
                            restSeconds = 45,
                        ),
                    ),
                ),
                WorkoutRoutineTemplate(
                    id = WorkoutRoutineTemplateId.LowEquipmentConditioning,
                    programId = WorkoutProgramId.ConditioningHealth,
                    exercises = listOf(
                        routineExercise(
                            WorkoutExercise.Lunges,
                            targetRepsBySet = listOf(12, 12),
                            restSeconds = 45,
                        ),
                        routineExercise(
                            WorkoutExercise.InclinePushUps,
                            targetRepsBySet = listOf(12, 12),
                            restSeconds = 45,
                        ),
                        routineExercise(
                            WorkoutExercise.ShoulderTaps,
                            targetRepsBySet = listOf(16, 16),
                            restSeconds = 45,
                        ),
                    ),
                ),
            ),
        ),
        program(
            id = WorkoutProgramId.RecoveryMobility,
            templates = listOf(
                WorkoutRoutineTemplate(
                    id = WorkoutRoutineTemplateId.BackCoreReset,
                    programId = WorkoutProgramId.RecoveryMobility,
                    exercises = listOf(
                        routineExercise(
                            WorkoutExercise.SupermanRaises,
                            targetRepsBySet = listOf(8, 8),
                            restSeconds = 60,
                        ),
                        routineExercise(
                            WorkoutExercise.BackExtensions,
                            targetRepsBySet = listOf(8, 8),
                            restSeconds = 60,
                        ),
                        routineExercise(
                            WorkoutExercise.SitUps,
                            targetRepsBySet = listOf(10, 10),
                            restSeconds = 60,
                        ),
                    ),
                ),
                WorkoutRoutineTemplate(
                    id = WorkoutRoutineTemplateId.ShoulderControl,
                    programId = WorkoutProgramId.RecoveryMobility,
                    exercises = listOf(
                        routineExercise(
                            WorkoutExercise.WallShoulderTaps,
                            targetRepsBySet = listOf(10, 10),
                            restSeconds = 45,
                        ),
                        routineExercise(
                            WorkoutExercise.ShoulderTaps,
                            targetRepsBySet = listOf(10, 10),
                            restSeconds = 45,
                        ),
                        routineExercise(
                            WorkoutExercise.InclinePushUps,
                            targetRepsBySet = listOf(8, 8),
                            restSeconds = 60,
                        ),
                    ),
                ),
                WorkoutRoutineTemplate(
                    id = WorkoutRoutineTemplateId.LowImpactCore,
                    programId = WorkoutProgramId.RecoveryMobility,
                    exercises = listOf(
                        routineExercise(
                            WorkoutExercise.Crunches,
                            targetRepsBySet = listOf(10, 10),
                            restSeconds = 45,
                        ),
                        routineExercise(
                            WorkoutExercise.LegRaises,
                            targetRepsBySet = listOf(8, 8),
                            restSeconds = 60,
                        ),
                        routineExercise(
                            WorkoutExercise.SupermanRaises,
                            targetRepsBySet = listOf(8, 8),
                            restSeconds = 60,
                        ),
                    ),
                ),
            ),
        ),
    )

    fun programForId(id: WorkoutProgramId): WorkoutProgram? {
        return programs.firstOrNull { it.id == id }
    }

    fun templateForId(id: WorkoutRoutineTemplateId): WorkoutRoutineTemplate? {
        return programs
            .asSequence()
            .flatMap { it.templates.asSequence() }
            .firstOrNull { it.id == id }
    }

    private fun program(
        id: WorkoutProgramId,
        templates: List<WorkoutRoutineTemplate>,
    ): WorkoutProgram {
        require(templates.all { it.programId == id }) {
            "Program $id contains a template assigned to another program."
        }
        return WorkoutProgram(id = id, templates = templates)
    }

    private fun routineExercise(
        exercise: WorkoutExercise,
        targetRepsBySet: List<Int>,
        restSeconds: Int,
    ): RoutineExerciseConfig {
        return RoutineExerciseConfig(
            exerciseId = exercise.id,
            targetRepsBySet = targetRepsBySet,
            restSeconds = restSeconds,
        )
    }
}
