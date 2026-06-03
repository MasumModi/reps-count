package com.repcount.app.domain.workout

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseCatalogTest {
    @Test
    fun supportedCatalogOnlyIncludesExercisesWithRegisteredCounters() {
        val exercises = ExerciseCatalog.aiSupportedExercises()

        assertEquals(WorkoutExercise.entries, exercises)
        assertTrue(WorkoutExercise.entries.all { it.aiTrackingSupported })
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
        assertEquals(chestExercises, supportedChestExercises)
    }

    @Test
    fun resolvesStableIdsAndLegacyDisplayNamesWithoutUnknownFallback() {
        assertEquals(WorkoutExercise.PushUps, WorkoutExercise.fromId("push_ups"))
        assertEquals(WorkoutExercise.PushUps, WorkoutExercise.fromDisplayName("Push-ups"))
        assertEquals(WorkoutExercise.PushUps, WorkoutExercise.fromIdOrDisplayName("Push-ups"))
        assertEquals(null, WorkoutExercise.fromId("unknown"))
        assertEquals(null, WorkoutExercise.fromDisplayName("unknown"))
        assertEquals(null, WorkoutExercise.fromIdOrDisplayName("unknown"))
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
        assertEquals(backExercises, supportedBackExercises)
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
        assertEquals(shoulderExercises, supportedShoulderExercises)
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
                WorkoutExercise.BicepCurls,
                WorkoutExercise.DiamondPushUps,
                WorkoutExercise.PlankUpDowns,
            ),
            armsExercises,
        )
        assertEquals(armsExercises, supportedArmsExercises)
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
        assertEquals(coreExercises, supportedCoreExercises)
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
