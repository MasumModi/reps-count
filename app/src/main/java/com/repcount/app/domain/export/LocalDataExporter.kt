package com.repcount.app.domain.export

import com.repcount.app.domain.profile.PersonalProfile
import com.repcount.app.domain.workout.WorkoutRoutine
import com.repcount.app.domain.workout.WorkoutSession

data class LocalDataSnapshot(
    val exportedAtMillis: Long,
    val profile: PersonalProfile,
    val sessions: List<WorkoutSession>,
    val routines: List<WorkoutRoutine>,
)

object LocalDataExporter {
    fun export(snapshot: LocalDataSnapshot): String {
        return buildString {
            appendLine("{")
            appendLine("  \"schemaVersion\": 1,")
            appendLine("  \"exportedAtMillis\": ${snapshot.exportedAtMillis},")
            appendLine("  \"profile\": ${snapshot.profile.toJson(indent = 2)},")
            appendLine("  \"workoutSessions\": ${snapshot.sessions.toJsonArray(indent = 2) { it.toJson(indent = 4) }},")
            appendLine("  \"workoutRoutines\": ${snapshot.routines.toJsonArray(indent = 2) { it.toJson(indent = 4) }}")
            append("}")
        }
    }
}

private fun PersonalProfile.toJson(indent: Int): String {
    return jsonObject(
        indent = indent,
        "gender" to gender?.name.jsonValue(),
        "age" to age.jsonValue(),
        "heightCentimeters" to height?.centimeters.jsonValue(),
        "weightGrams" to weight?.grams.jsonValue(),
    )
}

private fun WorkoutSession.toJson(indent: Int): String {
    return jsonObject(
        indent = indent,
        "id" to id.jsonValue(),
        "exerciseId" to exerciseId.jsonValue(),
        "exerciseName" to exerciseName.jsonValue(),
        "startedAtMillis" to startedAtMillis.jsonValue(),
        "endedAtMillis" to endedAtMillis.jsonValue(),
        "targetReps" to targetReps.jsonValue(),
        "targetSets" to targetSets.jsonValue(),
        "targetRepsBySet" to normalizedTargetRepsBySet.toJsonArray(),
        "restSeconds" to restSeconds.jsonValue(),
        "setReps" to setReps.toJsonArray(),
        "audioCues" to audioCues.jsonValue(),
        "estimatedCalories" to calories.jsonValue(),
    )
}

private fun WorkoutRoutine.toJson(indent: Int): String {
    return jsonObject(
        indent = indent,
        "id" to id.jsonValue(),
        "name" to name.jsonValue(),
        "audioCues" to audioCues.jsonValue(),
        "exercises" to exercises.toJsonArray(indent = indent) { exercise ->
            jsonObject(
                indent = indent + 2,
                "exerciseId" to exercise.exerciseId.jsonValue(),
                "targetReps" to exercise.targetReps.jsonValue(),
                "targetSets" to exercise.targetSets.jsonValue(),
                "targetRepsBySet" to exercise.normalizedTargetRepsBySet.toJsonArray(),
                "restSeconds" to exercise.restSeconds.jsonValue(),
            )
        },
    )
}

private fun jsonObject(indent: Int, vararg fields: Pair<String, String>): String {
    val prefix = " ".repeat(indent)
    val fieldPrefix = " ".repeat(indent + 2)
    return fields.joinToString(
        separator = ",\n",
        prefix = "{\n",
        postfix = "\n$prefix}",
    ) { (name, value) ->
        "$fieldPrefix${name.jsonValue()}: $value"
    }
}

private fun <T> List<T>.toJsonArray(indent: Int, itemToJson: (T) -> String): String {
    if (isEmpty()) return "[]"
    val prefix = " ".repeat(indent)
    val itemPrefix = " ".repeat(indent + 2)
    return joinToString(
        separator = ",\n",
        prefix = "[\n",
        postfix = "\n$prefix]",
    ) { item ->
        itemToJson(item).prependIndent(itemPrefix)
    }
}

private fun List<Int>.toJsonArray(): String {
    return joinToString(separator = ", ", prefix = "[", postfix = "]")
}

private fun String?.jsonValue(): String {
    return this?.let { value ->
        buildString {
            append('"')
            value.forEach { char ->
                when (char) {
                    '\\' -> append("\\\\")
                    '"' -> append("\\\"")
                    '\b' -> append("\\b")
                    '\u000C' -> append("\\f")
                    '\n' -> append("\\n")
                    '\r' -> append("\\r")
                    '\t' -> append("\\t")
                    else -> {
                        if (char.code < 0x20) {
                            append("\\u")
                            append(char.code.toString(16).padStart(4, '0'))
                        } else {
                            append(char)
                        }
                    }
                }
            }
            append('"')
        }
    } ?: "null"
}

private fun Int?.jsonValue(): String = this?.toString() ?: "null"

private fun Long.jsonValue(): String = toString()

private fun Boolean.jsonValue(): String = toString()
