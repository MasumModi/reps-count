package com.repcount.app.domain.workout

data class WorkoutRoutine(
    val id: Long = 0,
    val name: String,
    val exercises: List<RoutineExerciseConfig>,
    val audioCues: Boolean = true,
)

data class RoutineExerciseConfig(
    val exerciseId: String,
    val targetRepsBySet: List<Int>,
    val restSeconds: Int,
) {
    constructor(
        exerciseId: String,
        targetReps: Int,
        targetSets: Int,
        restSeconds: Int,
    ) : this(
        exerciseId = exerciseId,
        targetRepsBySet = WorkoutTargetRules.targetRepsFromUniformTarget(targetReps, targetSets),
        restSeconds = restSeconds,
    )

    val exercise: WorkoutExercise?
        get() = WorkoutExercise.fromId(exerciseId)

    val normalizedTargetRepsBySet: List<Int>
        get() = WorkoutTargetRules.normalizeTargetRepsBySet(targetRepsBySet)

    val targetReps: Int
        get() = normalizedTargetRepsBySet.first()

    val targetSets: Int
        get() = normalizedTargetRepsBySet.size

    fun toWorkoutConfig(audioCues: Boolean): WorkoutConfig? {
        val trackedExercise = WorkoutExercise.fromId(exerciseId) ?: return null
        return WorkoutConfig(
            exerciseId = trackedExercise.id,
            targetRepsBySet = normalizedTargetRepsBySet,
            restSeconds = restSeconds,
            audioCues = audioCues,
        )
    }
}

enum class WorkoutRoutineValidationError {
    BlankName,
    EmptyRoutine,
    UnsupportedExercise,
    InvalidReps,
    InvalidSets,
    InvalidRest,
}

data class WorkoutRoutineValidationResult(
    val errors: Set<WorkoutRoutineValidationError>,
) {
    val isValid: Boolean = errors.isEmpty()
}

object WorkoutRoutineValidator {
    private const val MinRestSeconds = 15
    private const val MaxRestSeconds = 180

    fun validate(routine: WorkoutRoutine): WorkoutRoutineValidationResult {
        val errors = buildSet {
            if (routine.name.isBlank()) add(WorkoutRoutineValidationError.BlankName)
            if (routine.exercises.isEmpty()) add(WorkoutRoutineValidationError.EmptyRoutine)
            routine.exercises.forEach { config ->
                val exercise = WorkoutExercise.fromId(config.exerciseId)
                if (exercise == null || !exercise.aiTrackingSupported) {
                    add(WorkoutRoutineValidationError.UnsupportedExercise)
                }
                if (config.targetRepsBySet.any { it !in WorkoutTargetRules.MinReps..WorkoutTargetRules.MaxReps }) {
                    add(WorkoutRoutineValidationError.InvalidReps)
                }
                if (config.targetRepsBySet.size !in WorkoutTargetRules.MinSets..WorkoutTargetRules.MaxSets) {
                    add(WorkoutRoutineValidationError.InvalidSets)
                }
                if (config.restSeconds !in MinRestSeconds..MaxRestSeconds) {
                    add(WorkoutRoutineValidationError.InvalidRest)
                }
            }
        }
        return WorkoutRoutineValidationResult(errors)
    }
}
