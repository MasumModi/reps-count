package com.repcount.app.domain.workout

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseCatalogTest {
    @Test
    fun supportedCatalogOnlyIncludesExercisesWithRegisteredCounters() {
        val exercises = ExerciseCatalog.aiSupportedExercises()

        assertEquals(
            listOf(
                WorkoutExercise.Squats,
                WorkoutExercise.PushUps,
                WorkoutExercise.SupermanRaises,
                WorkoutExercise.ShoulderTaps,
                WorkoutExercise.TricepsDips,
                WorkoutExercise.SitUps,
            ),
            exercises,
        )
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
            listOf(
                ExerciseCategory.Legs,
                ExerciseCategory.Chest,
                ExerciseCategory.Back,
                ExerciseCategory.Shoulders,
                ExerciseCategory.Arms,
                ExerciseCategory.Core,
            ),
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
    fun filtersBackCatalogBySupportStatus() {
        val backExercises = ExerciseCatalog.filterExercises(category = ExerciseCategory.Back)
        val supportedBackExercises = ExerciseCatalog.filterExercises(
            category = ExerciseCategory.Back,
            aiSupportedOnly = true,
        )

        assertEquals(
            listOf(
                WorkoutExercise.PullUps,
                WorkoutExercise.SupermanRaises,
                WorkoutExercise.BackExtensions,
            ),
            backExercises,
        )
        assertEquals(listOf(WorkoutExercise.SupermanRaises), supportedBackExercises)
    }

    @Test
    fun filtersShouldersCatalogBySupportStatus() {
        val shoulderExercises = ExerciseCatalog.filterExercises(category = ExerciseCategory.Shoulders)
        val supportedShoulderExercises = ExerciseCatalog.filterExercises(
            category = ExerciseCategory.Shoulders,
            aiSupportedOnly = true,
        )

        assertEquals(
            listOf(
                WorkoutExercise.PikePushUps,
                WorkoutExercise.ShoulderTaps,
                WorkoutExercise.WallShoulderTaps,
            ),
            shoulderExercises,
        )
        assertEquals(listOf(WorkoutExercise.ShoulderTaps), supportedShoulderExercises)
    }

    @Test
    fun filtersArmsCatalogBySupportStatus() {
        val armsExercises = ExerciseCatalog.filterExercises(category = ExerciseCategory.Arms)
        val supportedArmsExercises = ExerciseCatalog.filterExercises(
            category = ExerciseCategory.Arms,
            aiSupportedOnly = true,
        )

        assertEquals(
            listOf(
                WorkoutExercise.TricepsDips,
                WorkoutExercise.DiamondPushUps,
                WorkoutExercise.PlankUpDowns,
            ),
            armsExercises,
        )
        assertEquals(listOf(WorkoutExercise.TricepsDips), supportedArmsExercises)
    }

    @Test
    fun filtersCoreCatalogBySupportStatus() {
        val coreExercises = ExerciseCatalog.filterExercises(category = ExerciseCategory.Core)
        val supportedCoreExercises = ExerciseCatalog.filterExercises(
            category = ExerciseCategory.Core,
            aiSupportedOnly = true,
        )

        assertEquals(
            listOf(
                WorkoutExercise.SitUps,
                WorkoutExercise.Crunches,
                WorkoutExercise.LegRaises,
                WorkoutExercise.MountainClimbers,
            ),
            coreExercises,
        )
        assertEquals(listOf(WorkoutExercise.SitUps), supportedCoreExercises)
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
