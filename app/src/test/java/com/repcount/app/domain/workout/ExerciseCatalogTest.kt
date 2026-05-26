package com.repcount.app.domain.workout

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseCatalogTest {
    @Test
    fun supportedCatalogExcludesExercisesThatNeedTrackingValidation() {
        val exercises = ExerciseCatalog.aiSupportedExercises()

        assertTrue(WorkoutExercise.Squats in exercises)
        assertTrue(WorkoutExercise.PushUps in exercises)
        assertFalse(WorkoutExercise.Lunges in exercises)
    }

    @Test
    fun availableFiltersOnlyComeFromSupportedExercises() {
        assertEquals(listOf(ExerciseEquipment.Bodyweight), ExerciseCatalog.availableEquipmentFilters())
        assertFalse(ExerciseEquipment.Dumbbell in ExerciseCatalog.availableEquipmentFilters())

        val bodyAreas = ExerciseCatalog.availableBodyAreaFilters()
        assertTrue(ExerciseBodyArea.Legs in bodyAreas)
        assertTrue(ExerciseBodyArea.Chest in bodyAreas)
        assertTrue(ExerciseBodyArea.Triceps in bodyAreas)
    }

    @Test
    fun filtersCatalogByBodyAreaAndSupportStatus() {
        val chestExercises = ExerciseCatalog.filterExercises(bodyArea = ExerciseBodyArea.Chest)
        val lowerBodyExercises = ExerciseCatalog.filterExercises(bodyArea = ExerciseBodyArea.LowerBody)

        assertEquals(listOf(WorkoutExercise.PushUps), chestExercises)
        assertEquals(listOf(WorkoutExercise.Squats), lowerBodyExercises)
    }
}
