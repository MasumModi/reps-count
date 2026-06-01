package com.repcount.app.domain.export

import com.repcount.app.domain.profile.GenderSelection
import com.repcount.app.domain.profile.PersonalProfile
import com.repcount.app.domain.profile.PersonalProfileRules
import com.repcount.app.domain.workout.RoutineExerciseConfig
import com.repcount.app.domain.workout.WorkoutExercise
import com.repcount.app.domain.workout.WorkoutRoutine
import com.repcount.app.domain.workout.WorkoutSession
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalDataExporterTest {
    @Test
    fun exportsProfileWorkoutsAndRoutinesAsJson() {
        val export = LocalDataExporter.export(
            LocalDataSnapshot(
                exportedAtMillis = 2_000L,
                profile = PersonalProfile(
                    gender = GenderSelection.Female,
                    age = 32,
                    height = PersonalProfileRules.normalizeHeightCentimeters(170),
                    weight = PersonalProfileRules.normalizeWeightKilograms(65),
                ),
                sessions = listOf(
                    WorkoutSession(
                        id = 1L,
                        exerciseId = WorkoutExercise.Squats.id,
                        startedAtMillis = 1_000L,
                        endedAtMillis = 61_000L,
                        targetReps = 12,
                        targetSets = 1,
                        restSeconds = 60,
                        setReps = listOf(12),
                        audioCues = true,
                        calories = 25,
                    ),
                ),
                routines = listOf(
                    WorkoutRoutine(
                        id = 3L,
                        name = "Morning \"A\"",
                        audioCues = false,
                        exercises = listOf(
                            RoutineExerciseConfig(
                                exerciseId = WorkoutExercise.PushUps.id,
                                targetReps = 8,
                                targetSets = 2,
                                restSeconds = 45,
                            ),
                        ),
                    ),
                ),
            ),
        )

        assertTrue(export.contains("\"schemaVersion\": 1"))
        assertTrue(export.contains("\"exportedAtMillis\": 2000"))
        assertTrue(export.contains("\"gender\": \"Female\""))
        assertTrue(export.contains("\"heightCentimeters\": 170"))
        assertTrue(export.contains("\"exerciseName\": \"Squats\""))
        assertTrue(export.contains("\"setReps\": [12]"))
        assertTrue(export.contains("\"estimatedCalories\": 25"))
        assertTrue(export.contains("\"name\": \"Morning \\\"A\\\"\""))
        assertTrue(export.contains("\"exerciseId\": \"push_ups\""))
    }
}
