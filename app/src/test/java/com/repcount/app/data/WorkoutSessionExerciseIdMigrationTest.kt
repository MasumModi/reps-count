package com.repcount.app.data

import com.repcount.app.domain.workout.WorkoutExercise
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutSessionExerciseIdMigrationTest {
    @Test
    fun mapsLegacyDisplayNamesToStableExerciseIds() {
        assertEquals(WorkoutExercise.Squats.id, WorkoutSessionExerciseIdMigration.legacyValueToExerciseId("Squats"))
        assertEquals(WorkoutExercise.PushUps.id, WorkoutSessionExerciseIdMigration.legacyValueToExerciseId("Push-ups"))
        assertEquals(WorkoutExercise.SitUps.id, WorkoutSessionExerciseIdMigration.legacyValueToExerciseId("Sit-ups"))
    }

    @Test
    fun preservesExistingStableIdsAndLeavesUnknownValuesInvalid() {
        assertEquals(WorkoutExercise.ShoulderTaps.id, WorkoutSessionExerciseIdMigration.legacyValueToExerciseId("shoulder_taps"))
        assertNull(WorkoutSessionExerciseIdMigration.legacyValueToExerciseId("burpees"))
    }

    @Test
    fun generatedSqlCaseCoversDisplayNamesAndStableIds() {
        val expression = WorkoutSessionExerciseIdMigration.sqlCaseExpression("exercise")

        assertTrue(expression.contains("CASE `exercise`"))
        assertTrue(expression.contains("WHEN 'Push-ups' THEN 'push_ups'"))
        assertTrue(expression.contains("WHEN 'push_ups' THEN 'push_ups'"))
        assertTrue(expression.contains("ELSE `exercise`"))
    }
}
