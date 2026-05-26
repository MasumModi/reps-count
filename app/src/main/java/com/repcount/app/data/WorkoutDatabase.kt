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
    val exercise: String,
    val startedAtMillis: Long,
    val endedAtMillis: Long,
    val targetReps: Int,
    val targetSets: Int,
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
    val restSeconds: Int,
)

data class WorkoutRoutineWithExercises(
    @Embedded val routine: WorkoutRoutineEntity,
    @Relation(parentColumn = "id", entityColumn = "routineId")
    val exercises: List<RoutineExerciseEntity>,
)

@Dao
interface WorkoutDao {
    @Insert
    suspend fun insert(session: WorkoutSessionEntity): Long

    @Query("SELECT * FROM workout_sessions ORDER BY startedAtMillis DESC")
    fun observeSessions(): Flow<List<WorkoutSessionEntity>>

    @Insert
    suspend fun insertRoutine(routine: WorkoutRoutineEntity): Long

    @Insert
    suspend fun insertRoutineExercises(exercises: List<RoutineExerciseEntity>)

    @Transaction
    @Query("SELECT * FROM workout_routines ORDER BY createdAtMillis DESC")
    fun observeRoutines(): Flow<List<WorkoutRoutineWithExercises>>

    @Query("DELETE FROM workout_routines WHERE id = :routineId")
    suspend fun deleteRoutine(routineId: Long): Int
}

@Database(
    entities = [WorkoutSessionEntity::class, WorkoutRoutineEntity::class, RoutineExerciseEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class RepCountDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao

    companion object {
        fun create(context: Context): RepCountDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                RepCountDatabase::class.java,
                "repcount.db",
            )
                .addMigrations(MIGRATION_1_2)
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
    }
}
