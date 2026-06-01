package com.repcount.app.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseId: String,
    val startedAtMillis: Long,
    val endedAtMillis: Long,
    val targetReps: Int,
    val targetSets: Int,
    val targetRepsBySetCsv: String,
    val restSeconds: Int,
    val setRepsCsv: String,
    val audioCues: Boolean,
    val calories: Int,
)

@Entity(tableName = "workout_routines")
data class WorkoutRoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val audioCues: Boolean,
    val createdAtMillis: Long,
)

@Entity(
    tableName = "routine_exercises",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutRoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("routineId")],
)
data class RoutineExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineId: Long,
    val sortIndex: Int,
    val exerciseId: String,
    val targetReps: Int,
    val targetSets: Int,
    val targetRepsBySetCsv: String,
    val restSeconds: Int,
)

data class WorkoutRoutineWithExercises(
    @Embedded val routine: WorkoutRoutineEntity,
    @Relation(parentColumn = "id", entityColumn = "routineId")
    val exercises: List<RoutineExerciseEntity>,
)

@Dao
abstract class WorkoutDao {
    @Insert
    abstract suspend fun insert(session: WorkoutSessionEntity): Long

    @Query("SELECT * FROM workout_sessions ORDER BY startedAtMillis DESC")
    abstract fun observeSessions(): Flow<List<WorkoutSessionEntity>>

    @Insert
    abstract suspend fun insertRoutine(routine: WorkoutRoutineEntity): Long

    @Insert
    abstract suspend fun insertRoutineExercises(exercises: List<RoutineExerciseEntity>)

    @Transaction
    open suspend fun insertRoutineWithExercises(
        routine: WorkoutRoutineEntity,
        exercises: List<RoutineExerciseEntity>,
    ): Long {
        val routineId = insertRoutine(routine)
        insertRoutineExercises(exercises.map { it.copy(routineId = routineId) })
        return routineId
    }

    @Transaction
    @Query("SELECT * FROM workout_routines ORDER BY createdAtMillis DESC")
    abstract fun observeRoutines(): Flow<List<WorkoutRoutineWithExercises>>

    @Query("DELETE FROM workout_routines WHERE id = :routineId")
    abstract suspend fun deleteRoutineById(routineId: Long): Int

    @Transaction
    open suspend fun deleteRoutineWithExercises(routineId: Long): Boolean {
        return deleteRoutineById(routineId) > 0
    }

    @Query("DELETE FROM workout_sessions")
    abstract suspend fun deleteAllSessions(): Int

    @Query("DELETE FROM workout_routines")
    abstract suspend fun deleteAllRoutines(): Int

    @Transaction
    open suspend fun deleteAllWorkoutData(): WorkoutDataDeleteResult {
        val deletedRoutines = deleteAllRoutines()
        val deletedSessions = deleteAllSessions()
        return WorkoutDataDeleteResult(
            deletedSessions = deletedSessions,
            deletedRoutines = deletedRoutines,
        )
    }
}

data class WorkoutDataDeleteResult(
    val deletedSessions: Int,
    val deletedRoutines: Int,
)

@Database(
    entities = [WorkoutSessionEntity::class, WorkoutRoutineEntity::class, RoutineExerciseEntity::class],
    version = 4,
    exportSchema = true,
)
abstract class RepCountDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao

    companion object {
        private const val DatabaseName = "repcount.db"

        fun create(
            context: Context,
            databaseName: String = DatabaseName,
        ): RepCountDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                RepCountDatabase::class.java,
                databaseName,
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .addMigrations(MIGRATION_3_4)
                .build()
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `workout_routines` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `audioCues` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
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
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_routine_exercises_routineId` ON `routine_exercises` (`routineId`)")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `workout_sessions` RENAME TO `workout_sessions_legacy`")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `workout_sessions` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `exerciseId` TEXT NOT NULL,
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
                db.execSQL(
                    """
                    INSERT INTO `workout_sessions` (
                        `id`,
                        `exerciseId`,
                        `startedAtMillis`,
                        `endedAtMillis`,
                        `targetReps`,
                        `targetSets`,
                        `restSeconds`,
                        `setRepsCsv`,
                        `audioCues`,
                        `calories`
                    )
                    SELECT
                        `id`,
                        ${WorkoutSessionExerciseIdMigration.sqlCaseExpression("exercise")},
                        `startedAtMillis`,
                        `endedAtMillis`,
                        `targetReps`,
                        `targetSets`,
                        `restSeconds`,
                        `setRepsCsv`,
                        `audioCues`,
                        `calories`
                    FROM `workout_sessions_legacy`
                    """.trimIndent(),
                )
                db.execSQL("DROP TABLE `workout_sessions_legacy`")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `workout_sessions` ADD COLUMN `targetRepsBySetCsv` TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    UPDATE `workout_sessions`
                    SET `targetRepsBySetCsv` = ${repeatedTargetRepsSqlExpression("`targetReps`", "`targetSets`")}
                    """.trimIndent(),
                )
                db.execSQL("ALTER TABLE `routine_exercises` ADD COLUMN `targetRepsBySetCsv` TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    UPDATE `routine_exercises`
                    SET `targetRepsBySetCsv` = ${repeatedTargetRepsSqlExpression("`targetReps`", "`targetSets`")}
                    """.trimIndent(),
                )
            }
        }

        private fun repeatedTargetRepsSqlExpression(
            targetRepsColumn: String,
            targetSetsColumn: String,
        ): String {
            val targetRepsText = "CAST($targetRepsColumn AS TEXT)"
            return buildString {
                append("CASE ")
                append("WHEN $targetSetsColumn <= 0 THEN '' ")
                for (setCount in 1..10) {
                    val repeatedTargets = List(setCount) { targetRepsText }.joinToString(" || ',' || ")
                    append("WHEN $targetSetsColumn = $setCount THEN $repeatedTargets ")
                }
                val maxTargets = List(10) { targetRepsText }.joinToString(" || ',' || ")
                append("ELSE $maxTargets END")
            }
        }
    }
}
