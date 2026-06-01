package com.repcount.app.domain.workout

data class WorkoutRoutine(
    val id: Long = 0,
    val name: String,
    val exercises: List<RoutineExerciseConfig>,
    val audioCues: Boolean = true,
)

data class RoutineExerciseConfig(
    val exerciseId: String,
    val targetReps: Int,
    val targetSets: Int,
    val restSeconds: Int,
) {
    val exercise: WorkoutExercise?
        get() = WorkoutExercise.fromId(exerciseId)

    fun toWorkoutConfig(audioCues: Boolean): WorkoutConfig? {
        val trackedExercise = WorkoutExercise.fromId(exerciseId) ?: return null
        return WorkoutConfig(
            exerciseId = trackedExercise.id,
            targetReps = targetReps,
            targetSets = targetSets,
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
    private const val MinReps = 1
    private const val MaxReps = 50
    private const val MinSets = 1
    private const val MaxSets = 10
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
                if (config.targetReps !in MinReps..MaxReps) {
                    add(WorkoutRoutineValidationError.InvalidReps)
                }
                if (config.targetSets !in MinSets..MaxSets) {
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
