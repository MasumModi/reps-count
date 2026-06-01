package com.repcount.app.data

import com.repcount.app.domain.workout.WorkoutExercise

internal object WorkoutSessionExerciseIdMigration {
    fun legacyValueToExerciseId(value: String): String? {
        return WorkoutExercise.fromIdOrDisplayName(value)?.id
    }

    fun sqlCaseExpression(columnName: String): String {
        val cases = WorkoutExercise.entries.flatMap { exercise ->
            listOf(exercise.id, exercise.displayName).distinct().map { legacyValue ->
                "WHEN '${legacyValue.sqlStringLiteral()}' THEN '${exercise.id.sqlStringLiteral()}'"
            }
        }.joinToString(separator = "\n")
        return """
            CASE `$columnName`
            $cases
            ELSE `$columnName`
            END
        """.trimIndent()
    }

    private fun String.sqlStringLiteral(): String {
        return replace("'", "''")
    }
}
