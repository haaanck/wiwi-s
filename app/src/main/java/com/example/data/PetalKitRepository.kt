package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PetalKitRepository(
    private val db: PetalKitDatabase,
    val preferencesStore: PreferencesStore
) {
    val transcripts: Flow<List<TranscriptEntity>> = db.transcriptDao().observeAll()
    val allWaterLogs: Flow<List<WaterLogEntity>> = db.waterLogDao().observeAll()
    val reminders: Flow<List<ReminderEntity>> = db.reminderDao().observeAll()
    val customToolSlots: Flow<List<CustomToolSlotEntity>> = db.customToolSlotDao().observeAll()
    val preferences: Flow<AppPreferences> = preferencesStore.preferences

    fun todayKey(): String = dayKeyFor(System.currentTimeMillis())

    fun dayKeyFor(timestamp: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timestamp))

    suspend fun ensureStarterToolkitSlots() {
        val prefs = preferencesStore.preferences.first()
        if (!prefs.hasSeededToolSlots) {
            val starterSlots = listOf(
                CustomToolSlotEntity(
                    title = "Tea & Pause",
                    description = "Future tool slot • quick break timer idea",
                    tintKey = "green",
                    quickNote = "Idea: add a 5-minute mint tea timer bubble here later."
                ),
                CustomToolSlotEntity(
                    title = "Grocery List",
                    description = "Future tool slot • voice-to-list scratchpad",
                    tintKey = "marigold",
                    quickNote = "Tap Speech Studio to dictate items in Darija, French, or English."
                )
            )
            starterSlots.forEach { db.customToolSlotDao().insert(it) }
            preferencesStore.markToolSlotsSeeded()
        }
    }

    suspend fun saveTranscript(entity: TranscriptEntity): Long = db.transcriptDao().insert(entity)
    suspend fun updateTranscript(entity: TranscriptEntity) = db.transcriptDao().update(entity)
    suspend fun deleteTranscript(id: Long) = db.transcriptDao().deleteById(id)

    suspend fun addWaterLog(amountMl: Int): Long =
        db.waterLogDao().insert(
            WaterLogEntity(
                amountMl = amountMl,
                dayKey = todayKey(),
                timestamp = System.currentTimeMillis()
            )
        )

    suspend fun deleteWaterLog(id: Long) = db.waterLogDao().deleteById(id)

    suspend fun saveReminder(entity: ReminderEntity): Long = db.reminderDao().insert(entity)
    suspend fun updateReminder(entity: ReminderEntity) = db.reminderDao().update(entity)
    suspend fun deleteReminder(id: Long) = db.reminderDao().deleteById(id)
    suspend fun getEnabledRemindersOnce(): List<ReminderEntity> = db.reminderDao().getEnabledOnce()

    suspend fun addCustomToolSlot(entity: CustomToolSlotEntity): Long =
        db.customToolSlotDao().insert(entity)

    suspend fun updateCustomToolSlot(entity: CustomToolSlotEntity) =
        db.customToolSlotDao().update(entity)

    suspend fun deleteCustomToolSlot(id: Long) = db.customToolSlotDao().deleteById(id)
}
