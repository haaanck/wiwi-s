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
    val sleepLogs: Flow<List<SleepLogEntity>> = db.sleepLogDao().observeAll()
    val checklistItems: Flow<List<ChecklistItemEntity>> = db.checklistDao().observeAll()
    val moodEntries: Flow<List<MoodEntryEntity>> = db.moodDao().observeAll()
    val preferences: Flow<AppPreferences> = preferencesStore.preferences

    fun todayKey(): String = dayKeyFor(System.currentTimeMillis())

    fun dayKeyFor(timestamp: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timestamp))

    suspend fun ensureStarterToolkitSlots() {
        val prefs = preferencesStore.preferences.first()
        if (!prefs.hasSeededToolSlots) {
            val starterSlots = listOf(
                CustomToolSlotEntity(
                    title = "Daily Reading",
                    description = "Future tool slot • book tracker idea",
                    tintKey = "green",
                    quickNote = "Idea: log 15 pages each evening before sleep."
                ),
                CustomToolSlotEntity(
                    title = "Expense Note",
                    description = "Future tool slot • quick pocket budget",
                    tintKey = "marigold",
                    quickNote = "Reserve this bubble for quick offline coffee/errand logs."
                )
            )
            starterSlots.forEach { db.customToolSlotDao().insert(it) }
            preferencesStore.markToolSlotsSeeded()
        }
        if (!prefs.hasSeededDemoItems) {
            db.checklistDao().insert(
                ChecklistItemEntity(text = "Mint tea leaves", tag = "Groceries")
            )
            db.checklistDao().insert(
                ChecklistItemEntity(text = "Drink a morning glass of water", tag = "Routine")
            )
            preferencesStore.markDemoItemsSeeded()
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

    suspend fun addSleepLog(
        bedTimeMs: Long,
        wakeTimeMs: Long,
        quality: Int,
        note: String
    ): Long {
        val durationMin = (((wakeTimeMs - bedTimeMs) / 60_000L).toInt()).coerceIn(15, 16 * 60)
        return db.sleepLogDao().insert(
            SleepLogEntity(
                dayKey = dayKeyFor(wakeTimeMs),
                bedTimeMs = bedTimeMs,
                wakeTimeMs = wakeTimeMs,
                durationMinutes = durationMin,
                quality = quality.coerceIn(1, 5),
                note = note.trim()
            )
        )
    }

    suspend fun deleteSleepLog(id: Long) = db.sleepLogDao().deleteById(id)

    suspend fun addChecklistItem(text: String, tag: String): Long =
        db.checklistDao().insert(ChecklistItemEntity(text = text.trim(), tag = tag.trim().ifBlank { "General" }))

    suspend fun toggleChecklistItem(item: ChecklistItemEntity) =
        db.checklistDao().update(item.copy(isDone = !item.isDone))

    suspend fun deleteChecklistItem(id: Long) = db.checklistDao().deleteById(id)
    suspend fun clearCompletedChecklist() = db.checklistDao().clearCompleted()

    suspend fun addMoodEntry(moodKey: String, gratitudeNote: String): Long =
        db.moodDao().insert(
            MoodEntryEntity(
                moodKey = moodKey,
                gratitudeNote = gratitudeNote.trim(),
                dayKey = todayKey()
            )
        )

    suspend fun deleteMoodEntry(id: Long) = db.moodDao().deleteById(id)
}
