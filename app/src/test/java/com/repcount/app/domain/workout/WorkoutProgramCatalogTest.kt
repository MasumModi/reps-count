package com.repcount.app.domain.workout

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutProgramCatalogTest {
    @Test
    fun providesThreeHomeProgramsWithTemplates() {
        val programs = WorkoutProgramCatalog.programs

        assertEquals(WorkoutProgramId.entries.toSet(), programs.map { it.id }.toSet())
        assertTrue(programs.all { it.templates.isNotEmpty() })
        assertTrue(programs.all { program -> program.templates.all { it.programId == program.id } })
    }

    @Test
    fun templateIdsAreUniqueAndResolvable() {
        val templates = WorkoutProgramCatalog.programs.flatMap { it.templates }

        assertEquals(WorkoutRoutineTemplateId.entries.toSet(), templates.map { it.id }.toSet())
        assertEquals(templates.size, templates.map { it.id }.distinct().size)
        templates.forEach { template ->
            assertEquals(template, WorkoutProgramCatalog.templateForId(template.id))
        }
    }

    @Test
    fun allTemplatesConvertToValidAiTrackableRoutines() {
        val templates = WorkoutProgramCatalog.programs.flatMap { it.templates }

        templates.forEach { template ->
            val routine = template.toRoutine(name = template.id.name)
            val validation = WorkoutRoutineValidator.validate(routine)

            assertTrue("Template ${template.id} must be valid: ${validation.errors}", validation.isValid)
            assertTrue("Template ${template.id} must include at least one exercise", routine.exercises.isNotEmpty())
            assertEquals(template.exerciseCount, routine.exercises.size)
            assertEquals(template.totalSetCount, routine.exercises.sumOf { it.targetSets })
            assertTrue(
                "Template ${template.id} must only use AI-trackable exercises",
                routine.exercises.all { config ->
                    val exercise = WorkoutExercise.fromId(config.exerciseId)
                    exercise != null && exercise.aiTrackingSupported
                },
            )
        }
    }

    @Test
    fun programIdsAreResolvable() {
        WorkoutProgramId.entries.forEach { id ->
            assertNotNull(WorkoutProgramCatalog.programForId(id))
        }
    }
}
