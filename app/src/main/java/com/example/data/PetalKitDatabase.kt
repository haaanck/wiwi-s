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

@Database(
    entities = [
        TranscriptEntity::class,
        WaterLogEntity::class,
        ReminderEntity::class,
        CustomToolSlotEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PetalKitDatabase : RoomDatabase() {
    abstract fun transcriptDao(): TranscriptDao
    abstract fun waterLogDao(): WaterLogDao
    abstract fun reminderDao(): ReminderDao
    abstract fun customToolSlotDao(): CustomToolSlotDao

    companion object {
        @Volatile
        private var INSTANCE: PetalKitDatabase? = null

        fun getInstance(context: Context): PetalKitDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PetalKitDatabase::class.java,
                    "petalkit_offline.db"
                ).build().also { INSTANCE = it }
            }
    }
}
