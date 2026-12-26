package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface TranscriptDao {
    @Query("SELECT * FROM transcripts ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<TranscriptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TranscriptEntity): Long

    @Update
    suspend fun update(entity: TranscriptEntity)

    @Query("DELETE FROM transcripts WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface WaterLogDao {
    @Query("SELECT * FROM water_logs WHERE dayKey = :dayKey ORDER BY timestamp DESC")
    fun observeForDay(dayKey: String): Flow<List<WaterLogEntity>>

    @Query("SELECT * FROM water_logs ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<WaterLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: WaterLogEntity): Long

    @Delete
    suspend fun delete(entity: WaterLogEntity)

    @Query("DELETE FROM water_logs WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY hour ASC, minute ASC")
    fun observeAll(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE isEnabled = 1")
    suspend fun getEnabledOnce(): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ReminderEntity): Long

    @Update
    suspend fun update(entity: ReminderEntity)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface CustomToolSlotDao {
    @Query("SELECT * FROM custom_tool_slots ORDER BY createdAt ASC")
    fun observeAll(): Flow<List<CustomToolSlotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CustomToolSlotEntity): Long

    @Update
    suspend fun update(entity: CustomToolSlotEntity)

    @Query("DELETE FROM custom_tool_slots WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface SleepLogDao {
    @Query("SELECT * FROM sleep_logs ORDER BY wakeTimeMs DESC")
    fun observeAll(): Flow<List<SleepLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SleepLogEntity): Long

    @Query("DELETE FROM sleep_logs WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ChecklistDao {
    @Query("SELECT * FROM checklist_items ORDER BY isDone ASC, createdAt DESC")
    fun observeAll(): Flow<List<ChecklistItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ChecklistItemEntity): Long

    @Update
    suspend fun update(entity: ChecklistItemEntity)

    @Query("DELETE FROM checklist_items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM checklist_items WHERE isDone = 1")
    suspend fun clearCompleted()
}

@Dao
interface MoodDao {
    @Query("SELECT * FROM mood_entries ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<MoodEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: MoodEntryEntity): Long

    @Query("DELETE FROM mood_entries WHERE id = :id")
    suspend fun deleteById(id: Long)
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `sleep_logs` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `dayKey` TEXT NOT NULL,
                `bedTimeMs` INTEGER NOT NULL,
                `wakeTimeMs` INTEGER NOT NULL,
                `durationMinutes` INTEGER NOT NULL,
                `quality` INTEGER NOT NULL,
                `note` TEXT NOT NULL,
                `createdAt` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `checklist_items` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `text` TEXT NOT NULL,
                `isDone` INTEGER NOT NULL,
                `tag` TEXT NOT NULL,
                `createdAt` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `mood_entries` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `moodKey` TEXT NOT NULL,
                `gratitudeNote` TEXT NOT NULL,
                `dayKey` TEXT NOT NULL,
                `createdAt` INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }
}

@Database(
    entities = [
        TranscriptEntity::class,
        WaterLogEntity::class,
        ReminderEntity::class,
        CustomToolSlotEntity::class,
        SleepLogEntity::class,
        ChecklistItemEntity::class,
        MoodEntryEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class PetalKitDatabase : RoomDatabase() {
    abstract fun transcriptDao(): TranscriptDao
    abstract fun waterLogDao(): WaterLogDao
    abstract fun reminderDao(): ReminderDao
    abstract fun customToolSlotDao(): CustomToolSlotDao
    abstract fun sleepLogDao(): SleepLogDao
    abstract fun checklistDao(): ChecklistDao
    abstract fun moodDao(): MoodDao

    companion object {
        @Volatile
        private var INSTANCE: PetalKitDatabase? = null

        fun getInstance(context: Context): PetalKitDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PetalKitDatabase::class.java,
                    "petalkit_offline.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
