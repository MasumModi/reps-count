package com.repcount.app.domain.workout

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseCatalogTest {
    @Test
    fun supportedCatalogOnlyIncludesExercisesWithRegisteredCounters() {
        val exercises = ExerciseCatalog.aiSupportedExercises()

        assertEquals(listOf(WorkoutExercise.Squats, WorkoutExercise.PushUps), exercises)
        assertFalse(WorkoutExercise.KneePushUps in exercises)
        assertFalse(WorkoutExercise.Lunges in exercises)
    }

    @Test
    fun availableCategoriesComeFromFullExerciseCatalog() {
        assertEquals(
            listOf(
                ExerciseCategory.Legs,
                ExerciseCategory.Chest,
                ExerciseCategory.Back,
                ExerciseCategory.Shoulders,
                ExerciseCategory.Arms,
                ExerciseCategory.Core,
            ),
            ExerciseCatalog.availableCategories(),
        )
    }

    @Test
    fun supportedCategoriesOnlyComeFromReadyExercises() {
        assertEquals(
            listOf(ExerciseCategory.Legs, ExerciseCategory.Chest),
            ExerciseCatalog.availableCategories(aiSupportedOnly = true),
        )
    }

    @Test
    fun filtersCatalogByBodyPartAndSupportStatus() {
        val chestExercises = ExerciseCatalog.filterExercises(category = ExerciseCategory.Chest)
        val supportedChestExercises = ExerciseCatalog.filterExercises(
            category = ExerciseCategory.Chest,
            aiSupportedOnly = true,
        )

        assertEquals(
            listOf(
                WorkoutExercise.PushUps,
                WorkoutExercise.KneePushUps,
                WorkoutExercise.InclinePushUps,
                WorkoutExercise.WidePushUps,
            ),
            chestExercises,
        )
        assertEquals(listOf(WorkoutExercise.PushUps), supportedChestExercises)
    }

    @Test
    fun catalogIncludesPlannedExercisesForEveryBodyPart() {
        ExerciseCategory.entries.forEach { category ->
            assertTrue(
                "Expected exercises for $category",
                ExerciseCatalog.filterExercises(category = category).isNotEmpty(),
            )
        }
    }
}
