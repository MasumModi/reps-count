package com.repcount.app.domain.workout

enum class ExerciseEquipment {
    Bodyweight,
    Dumbbell,
}

enum class ExerciseBodyArea {
    UpperBody,
    LowerBody,
    Chest,
    Triceps,
    Legs,
}

enum class WorkoutExercise(
    val id: String,
    val displayName: String,
    val equipment: ExerciseEquipment,
    val bodyAreas: Set<ExerciseBodyArea>,
    val aiTrackingSupported: Boolean,
) {
    Squats(
        id = "squats",
        displayName = "Squats",
        equipment = ExerciseEquipment.Bodyweight,
        bodyAreas = setOf(ExerciseBodyArea.LowerBody, ExerciseBodyArea.Legs),
        aiTrackingSupported = true,
    ),
    PushUps(
        id = "push_ups",
        displayName = "Push-ups",
        equipment = ExerciseEquipment.Bodyweight,
        bodyAreas = setOf(ExerciseBodyArea.UpperBody, ExerciseBodyArea.Chest, ExerciseBodyArea.Triceps),
        aiTrackingSupported = true,
    ),
    Lunges(
        id = "lunges",
        displayName = "Lunges",
        equipment = ExerciseEquipment.Bodyweight,
        bodyAreas = setOf(ExerciseBodyArea.LowerBody, ExerciseBodyArea.Legs),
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
        equipment: ExerciseEquipment? = null,
        bodyArea: ExerciseBodyArea? = null,
        aiSupportedOnly: Boolean = true,
    ): List<WorkoutExercise> {
        return exercises.filter { exercise ->
            (!aiSupportedOnly || exercise.aiTrackingSupported) &&
                (equipment == null || exercise.equipment == equipment) &&
                (bodyArea == null || bodyArea in exercise.bodyAreas)
        }
    }

    fun availableEquipmentFilters(aiSupportedOnly: Boolean = true): List<ExerciseEquipment> {
        return filterExercises(aiSupportedOnly = aiSupportedOnly)
            .map { it.equipment }
            .distinct()
    }

    fun availableBodyAreaFilters(aiSupportedOnly: Boolean = true): List<ExerciseBodyArea> {
        return filterExercises(aiSupportedOnly = aiSupportedOnly)
            .flatMap { it.bodyAreas }
            .distinct()
    }
}

private fun String.normalizedExerciseName(): String {
    return lowercase()
        .replace("_", "")
        .replace("-", "")
        .replace(" ", "")
}
