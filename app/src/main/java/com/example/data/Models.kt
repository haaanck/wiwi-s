package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SpeechLanguage(
    val code: String,
    val fallbackCodes: List<String>,
    val label: String,
    val nativeLabel: String,
    val shortBadge: String,
    val isRtl: Boolean,
    val hintText: String
) {
    ENGLISH(
        code = "en-US",
        fallbackCodes = listOf("en-GB", "en"),
        label = "English",
        nativeLabel = "English",
        shortBadge = "EN",
        isRtl = false,
        hintText = "Tap the blooming mic and speak naturally…"
    ),
    FRENCH(
        code = "fr-FR",
        fallbackCodes = listOf("fr-CA", "fr-BE", "fr"),
        label = "French",
        nativeLabel = "Français",
        shortBadge = "FR",
        isRtl = false,
        hintText = "Appuyez sur le micro et parlez calmement…"
    ),
    DARIJA(
        code = "ar-MA",
        fallbackCodes = listOf("ar-DZ", "ar-TN", "ar-SA", "ar-EG", "ar"),
        label = "Darija",
        nativeLabel = "الدارجة المغربية",
        shortBadge = "AR-MA",
        isRtl = true,
        hintText = "برك على الميكرو وهضر بالدارجة بشوية…"
    );

    companion object {
        fun fromCode(code: String): SpeechLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}

sealed interface OfflinePackState {
    data object Checking : OfflinePackState
    data class Installed(val activeLocale: String, val isFallback: Boolean = false) : OfflinePackState
    data class Downloadable(val targetLocale: String) : OfflinePackState
    data object PendingDownload : OfflinePackState
    data class Unavailable(val reason: String) : OfflinePackState
}

@Entity(tableName = "transcripts")
data class TranscriptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val text: String,
    val languageCode: String,
    val audioUri: String? = null,
    val audioDisplayName: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val isOfflineCaptured: Boolean = true
)

@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amountMl: Int,
    val dayKey: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val note: String = "",
    val hour: Int,
    val minute: Int,
    val isEnabled: Boolean = true,
    val isDaily: Boolean = true,
    val category: String = "toolkit", // "water", "voice", "toolkit"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_tool_slots")
data class CustomToolSlotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val tintKey: String = "pink", // "pink", "green", "blue", "marigold"
    val quickNote: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class DayWaterTotal(
    val dayKey: String,
    val label: String,
    val totalMl: Int
)

enum class AppTab(val label: String) {
    HOME("Toolkit"),
    VOICE("Speech"),
    WATER("Water"),
    REMINDERS("Chimes")
}
