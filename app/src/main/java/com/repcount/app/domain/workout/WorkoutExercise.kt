package com.repcount.app.domain.workout

enum class ExerciseCategory {
    Legs,
    Chest,
    Back,
    Shoulders,
    Arms,
    Core,
}

enum class WorkoutExercise(
    val id: String,
    val displayName: String,
    val category: ExerciseCategory,
    val aiTrackingSupported: Boolean,
) {
    Squats(
        id = "squats",
        displayName = "Squats",
        category = ExerciseCategory.Legs,
        aiTrackingSupported = true,
    ),
    Lunges(
        id = "lunges",
        displayName = "Lunges",
        category = ExerciseCategory.Legs,
        aiTrackingSupported = true,
    ),
    ReverseLunges(
        id = "reverse_lunges",
        displayName = "Reverse Lunges",
        category = ExerciseCategory.Legs,
        aiTrackingSupported = true,
    ),
    SplitSquats(
        id = "split_squats",
        displayName = "Split Squats",
        category = ExerciseCategory.Legs,
        aiTrackingSupported = true,
    ),
    PushUps(
        id = "push_ups",
        displayName = "Push-ups",
        category = ExerciseCategory.Chest,
        aiTrackingSupported = true,
    ),
    KneePushUps(
        id = "knee_push_ups",
        displayName = "Knee Push-ups",
        category = ExerciseCategory.Chest,
        aiTrackingSupported = true,
    ),
    InclinePushUps(
        id = "incline_push_ups",
        displayName = "Incline Push-ups",
        category = ExerciseCategory.Chest,
        aiTrackingSupported = true,
    ),
    WidePushUps(
        id = "wide_push_ups",
        displayName = "Wide Push-ups",
        category = ExerciseCategory.Chest,
        aiTrackingSupported = true,
    ),
    PullUps(
        id = "pull_ups",
        displayName = "Pull-ups",
        category = ExerciseCategory.Back,
        aiTrackingSupported = true,
    ),
    SupermanRaises(
        id = "superman_raises",
        displayName = "Superman Raises",
        category = ExerciseCategory.Back,
        aiTrackingSupported = true,
    ),
    BackExtensions(
        id = "back_extensions",
        displayName = "Back Extensions",
        category = ExerciseCategory.Back,
        aiTrackingSupported = true,
    ),
    PikePushUps(
        id = "pike_push_ups",
        displayName = "Pike Push-ups",
        category = ExerciseCategory.Shoulders,
        aiTrackingSupported = true,
    ),
    ShoulderTaps(
        id = "shoulder_taps",
        displayName = "Shoulder Taps",
        category = ExerciseCategory.Shoulders,
        aiTrackingSupported = true,
    ),
    WallShoulderTaps(
        id = "wall_shoulder_taps",
        displayName = "Wall Shoulder Taps",
        category = ExerciseCategory.Shoulders,
        aiTrackingSupported = true,
    ),
    TricepsDips(
        id = "triceps_dips",
        displayName = "Triceps Dips",
        category = ExerciseCategory.Arms,
        aiTrackingSupported = true,
    ),
    BicepCurls(
        id = "bicep_curls",
        displayName = "Bicep Curls",
        category = ExerciseCategory.Arms,
        aiTrackingSupported = true,
    ),
    DiamondPushUps(
        id = "diamond_push_ups",
        displayName = "Diamond Push-ups",
        category = ExerciseCategory.Arms,
        aiTrackingSupported = true,
    ),
    PlankUpDowns(
        id = "plank_up_downs",
        displayName = "Plank Up-Downs",
        category = ExerciseCategory.Arms,
        aiTrackingSupported = true,
    ),
    SitUps(
        id = "sit_ups",
        displayName = "Sit-ups",
        category = ExerciseCategory.Core,
        aiTrackingSupported = true,
    ),
    Crunches(
        id = "crunches",
        displayName = "Crunches",
        category = ExerciseCategory.Core,
        aiTrackingSupported = true,
    ),
    LegRaises(
        id = "leg_raises",
        displayName = "Leg Raises",
        category = ExerciseCategory.Core,
        aiTrackingSupported = true,
    ),
    MountainClimbers(
        id = "mountain_climbers",
        displayName = "Mountain Climbers",
        category = ExerciseCategory.Core,
        aiTrackingSupported = true,
    ),
    ;

    companion object {
        fun fromId(value: String): WorkoutExercise? {
            val normalized = value.normalizedExerciseName()
            return entries.firstOrNull { it.id.normalizedExerciseName() == normalized }
        }

        fun fromDisplayName(value: String): WorkoutExercise? {
            val normalized = value.normalizedExerciseName()
            return entries.firstOrNull {
                it.displayName.normalizedExerciseName() == normalized
            }
        }

        fun fromIdOrDisplayName(value: String): WorkoutExercise? {
            return fromId(value) ?: fromDisplayName(value)
        }
    }
}

object ExerciseCatalog {
    val exercises: List<WorkoutExercise> = WorkoutExercise.entries

    fun aiSupportedExercises(): List<WorkoutExercise> {
        return exercises.filter { it.aiTrackingSupported }
    }

    fun filterExercises(
        category: ExerciseCategory? = null,
        aiSupportedOnly: Boolean = false,
    ): List<WorkoutExercise> {
        return exercises.filter { exercise ->
            (!aiSupportedOnly || exercise.aiTrackingSupported) &&
                (category == null || exercise.category == category)
        }
    }

    fun availableCategories(aiSupportedOnly: Boolean = false): List<ExerciseCategory> {
        return filterExercises(aiSupportedOnly = aiSupportedOnly)
            .map { it.category }
            .distinct()
    }
}

private fun String.normalizedExerciseName(): String {
    return lowercase()
        .replace("_", "")
        .replace("-", "")
        .replace(" ", "")
}
