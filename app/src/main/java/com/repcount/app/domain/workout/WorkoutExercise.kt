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
        aiTrackingSupported = false,
    ),
    ReverseLunges(
        id = "reverse_lunges",
        displayName = "Reverse Lunges",
        category = ExerciseCategory.Legs,
        aiTrackingSupported = false,
    ),
    SplitSquats(
        id = "split_squats",
        displayName = "Split Squats",
        category = ExerciseCategory.Legs,
        aiTrackingSupported = false,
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
        aiTrackingSupported = false,
    ),
    InclinePushUps(
        id = "incline_push_ups",
        displayName = "Incline Push-ups",
        category = ExerciseCategory.Chest,
        aiTrackingSupported = false,
    ),
    WidePushUps(
        id = "wide_push_ups",
        displayName = "Wide Push-ups",
        category = ExerciseCategory.Chest,
        aiTrackingSupported = false,
    ),
    PullUps(
        id = "pull_ups",
        displayName = "Pull-ups",
        category = ExerciseCategory.Back,
        aiTrackingSupported = false,
    ),
    SupermanRaises(
        id = "superman_raises",
        displayName = "Superman Raises",
        category = ExerciseCategory.Back,
        aiTrackingSupported = false,
    ),
    BackExtensions(
        id = "back_extensions",
        displayName = "Back Extensions",
        category = ExerciseCategory.Back,
        aiTrackingSupported = false,
    ),
    PikePushUps(
        id = "pike_push_ups",
        displayName = "Pike Push-ups",
        category = ExerciseCategory.Shoulders,
        aiTrackingSupported = false,
    ),
    ShoulderTaps(
        id = "shoulder_taps",
        displayName = "Shoulder Taps",
        category = ExerciseCategory.Shoulders,
        aiTrackingSupported = false,
    ),
    WallShoulderTaps(
        id = "wall_shoulder_taps",
        displayName = "Wall Shoulder Taps",
        category = ExerciseCategory.Shoulders,
        aiTrackingSupported = false,
    ),
    TricepsDips(
        id = "triceps_dips",
        displayName = "Triceps Dips",
        category = ExerciseCategory.Arms,
        aiTrackingSupported = false,
    ),
    DiamondPushUps(
        id = "diamond_push_ups",
        displayName = "Diamond Push-ups",
        category = ExerciseCategory.Arms,
        aiTrackingSupported = false,
    ),
    PlankUpDowns(
        id = "plank_up_downs",
        displayName = "Plank Up-Downs",
        category = ExerciseCategory.Arms,
        aiTrackingSupported = false,
    ),
    SitUps(
        id = "sit_ups",
        displayName = "Sit-ups",
        category = ExerciseCategory.Core,
        aiTrackingSupported = false,
    ),
    Crunches(
        id = "crunches",
        displayName = "Crunches",
        category = ExerciseCategory.Core,
        aiTrackingSupported = false,
    ),
    LegRaises(
        id = "leg_raises",
        displayName = "Leg Raises",
        category = ExerciseCategory.Core,
        aiTrackingSupported = false,
    ),
    MountainClimbers(
        id = "mountain_climbers",
        displayName = "Mountain Climbers",
        category = ExerciseCategory.Core,
        aiTrackingSupported = false,
    ),
    ;

    companion object {
        fun fromId(value: String): WorkoutExercise? {
            val normalized = value.normalizedExerciseName()
            return entries.firstOrNull { it.id.normalizedExerciseName() == normalized }
        }

        fun fromDisplayName(value: String): WorkoutExercise {
            val normalized = value.normalizedExerciseName()
            return entries.firstOrNull {
                it.id.normalizedExerciseName() == normalized ||
                    it.displayName.normalizedExerciseName() == normalized
            } ?: Squats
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
