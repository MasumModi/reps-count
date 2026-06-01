package com.repcount.app.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.repcount.app.domain.workout.WorkoutExercise
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RepCountDatabaseMigrationTest {
    private val context: Context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @After
    fun cleanup() {
        context.deleteDatabase(TestDatabaseName)
    }

    @Test
    fun migratesVersion1SessionsToCurrentSchema() {
        createVersion1Database()

        val database = RepCountDatabase.create(context, TestDatabaseName)
        try {
            val sessions = runBlocking { database.workoutDao().observeSessions().first() }.map { it.toDomain() }

            assertEquals(listOf(2L, 1L), sessions.map { it.id })
            assertEquals(WorkoutExercise.PushUps.id, sessions.first { it.id == 1L }.exerciseId)
            assertEquals(listOf(12), sessions.first { it.id == 1L }.normalizedTargetRepsBySet)
            assertEquals("Burpees", sessions.first { it.id == 2L }.exerciseId)
            assertNull(sessions.first { it.id == 2L }.exercise)
            assertEquals(emptyList<WorkoutRoutineWithExercises>(), runBlocking { database.workoutDao().observeRoutines().first() })
        } finally {
            database.close()
        }
    }

    @Test
    fun migratesVersion2SessionsAndPreservesRoutinesToCurrentSchema() {
        createVersion2Database()

        val database = RepCountDatabase.create(context, TestDatabaseName)
        try {
            val sessions = runBlocking { database.workoutDao().observeSessions().first() }.map { it.toDomain() }
            val routines = runBlocking { database.workoutDao().observeRoutines().first() }

            assertEquals(WorkoutExercise.Squats.id, sessions.single().exerciseId)
            assertEquals(listOf(12), sessions.single().normalizedTargetRepsBySet)
            assertEquals("Starter", routines.single().routine.name)
            assertEquals(
                listOf(WorkoutExercise.Squats.id, WorkoutExercise.PushUps.id),
                routines.single().exercises.sortedBy { it.sortIndex }.map { it.exerciseId },
            )
            assertEquals(
                listOf(listOf(12, 12), listOf(10)),
                routines.single().exercises.sortedBy { it.sortIndex }.map { it.toDomainTargets() },
            )
        } finally {
            database.close()
        }
    }

    private fun createVersion1Database() {
        context.deleteDatabase(TestDatabaseName)
        val database = context.openOrCreateDatabase(TestDatabaseName, Context.MODE_PRIVATE, null)
        try {
            createVersion1SessionTable(database)
            insertLegacySession(database, id = 1L, exercise = "Push-ups", startedAtMillis = 1_000L)
            insertLegacySession(database, id = 2L, exercise = "Burpees", startedAtMillis = 2_000L)
            database.version = 1
        } finally {
            database.close()
        }
    }

    private fun createVersion2Database() {
        context.deleteDatabase(TestDatabaseName)
        val database = context.openOrCreateDatabase(TestDatabaseName, Context.MODE_PRIVATE, null)
        try {
            createVersion1SessionTable(database)
            createVersion2RoutineTables(database)
            insertLegacySession(database, id = 1L, exercise = "Squats", startedAtMillis = 1_000L)
            database.execSQL(
                """
                INSERT INTO `workout_routines` (`id`, `name`, `audioCues`, `createdAtMillis`)
                VALUES (1, 'Starter', 1, 1000)
                """.trimIndent(),
            )
            database.execSQL(
                """
                INSERT INTO `routine_exercises` (
                    `id`,
                    `routineId`,
                    `sortIndex`,
                    `exerciseId`,
                    `targetReps`,
                    `targetSets`,
                    `restSeconds`
                )
                VALUES
                    (1, 1, 0, 'squats', 12, 2, 60),
                    (2, 1, 1, 'push_ups', 10, 1, 45)
                """.trimIndent(),
            )
            database.version = 2
        } finally {
            database.close()
        }
    }

    private fun createVersion1SessionTable(database: SQLiteDatabase) {
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `workout_sessions` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `exercise` TEXT NOT NULL,
                `startedAtMillis` INTEGER NOT NULL,
                `endedAtMillis` INTEGER NOT NULL,
                `targetReps` INTEGER NOT NULL,
                `targetSets` INTEGER NOT NULL,
                `restSeconds` INTEGER NOT NULL,
                `setRepsCsv` TEXT NOT NULL,
                `audioCues` INTEGER NOT NULL,
                `calories` INTEGER NOT NULL
            )
            """.trimIndent(),
        )
    }

    private fun createVersion2RoutineTables(database: SQLiteDatabase) {
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `workout_routines` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `name` TEXT NOT NULL,
                `audioCues` INTEGER NOT NULL,
                `createdAtMillis` INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `routine_exercises` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `routineId` INTEGER NOT NULL,
                `sortIndex` INTEGER NOT NULL,
                `exerciseId` TEXT NOT NULL,
                `targetReps` INTEGER NOT NULL,
                `targetSets` INTEGER NOT NULL,
                `restSeconds` INTEGER NOT NULL,
                FOREIGN KEY(`routineId`) REFERENCES `workout_routines`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent(),
        )
        database.execSQL("CREATE INDEX IF NOT EXISTS `index_routine_exercises_routineId` ON `routine_exercises` (`routineId`)")
    }

    private fun insertLegacySession(
        database: SQLiteDatabase,
        id: Long,
        exercise: String,
        startedAtMillis: Long,
    ) {
        database.execSQL(
            """
            INSERT INTO `workout_sessions` (
                `id`,
                `exercise`,
                `startedAtMillis`,
                `endedAtMillis`,
                `targetReps`,
                `targetSets`,
                `restSeconds`,
                `setRepsCsv`,
                `audioCues`,
                `calories`
            )
            VALUES ($id, '$exercise', $startedAtMillis, ${startedAtMillis + 60_000L}, 12, 1, 60, '12', 1, 25)
            """.trimIndent(),
        )
    }

    private companion object {
        const val TestDatabaseName = "repcount-migration-test.db"
    }
}

private fun RoutineExerciseEntity.toDomainTargets(): List<Int> {
    return toDomainForMigrationTest().normalizedTargetRepsBySet
}

private fun RoutineExerciseEntity.toDomainForMigrationTest() =
    com.repcount.app.domain.workout.RoutineExerciseConfig(
        exerciseId = exerciseId,
        targetRepsBySet = targetRepsBySetCsv.split(",").mapNotNull { it.toIntOrNull() },
        restSeconds = restSeconds,
    )
