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

enum class AppThemePreset(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val isDark: Boolean
) {
    FLORAL_RUG("floral_rug", "Floral Rug", "Warm cream & petal pink", false),
    MINT_TEA("mint_tea", "Mint Tea", "Sage linen & warm brass", false),
    LAVENDER_DUSK("lavender_dusk", "Lavender", "Soft lilac & dusty mist", false),
    SUNSET_PEACH("sunset_peach", "Tangier Peach", "Apricot & terracotta", false),
    COCOA_NIGHT("cocoa_night", "Cocoa Night", "Cozy dark espresso", true);

    companion object {
        fun fromId(id: String): AppThemePreset =
            entries.firstOrNull { it.id == id } ?: FLORAL_RUG
    }
}

enum class BubblePalette(
    val id: String,
    val label: String,
    val mainHex: Long,
    val secondaryHex: Long,
    val rimHex: Long
) {
    PETAL("petal", "Petal", 0xFFEEA6B9, 0xFF9AC3D9, 0xFF93B652),
    SKY("sky", "Sky Glass", 0xFF9AC3D9, 0xFFD9EEF8, 0xFFEEA6B9),
    MINT("mint", "Mint Dew", 0xFF93B652, 0xFFD7EBCC, 0xFF9AC3D9),
    HONEY("honey", "Honey", 0xFFF1AE5D, 0xFFFDE5C2, 0xFFEEA6B9),
    LAVENDER("lavender", "Lilac", 0xFFC5A8E0, 0xFFE9DEF6, 0xFF9AC3D9),
    ESPRESSO("espresso", "Pearl Dark", 0xFF6B5F54, 0xFFC9B8AA, 0xFFEEA6B9);

    companion object {
        fun fromId(id: String): BubblePalette =
            entries.firstOrNull { it.id == id } ?: PETAL
    }
}

enum class BubbleIconStyle(val id: String, val label: String) {
    PETAL("petal", "Petal"),
    DROP("drop", "Drop"),
    MIC("mic", "Mic"),
    HEART("heart", "Heart"),
    STAR("star", "Star"),
    MOON("moon", "Moon");

    companion object {
        fun fromId(id: String): BubbleIconStyle =
            entries.firstOrNull { it.id == id } ?: PETAL
    }
}

enum class BubbleTool(val id: String, val label: String, val shortLabel: String) {
    WATER("water", "+250ml Water", "Water"),
    VOICE("voice", "Speech Studio", "Speech"),
    SLEEP("sleep", "Sleep Garden", "Sleep"),
    REMINDERS("reminders", "Reminders", "Chimes"),
    TIMER("timer", "Tea Timer", "Timer"),
    CHECKLIST("checklist", "Checklist", "List"),
    MOOD("mood", "Mood Check-In", "Mood"),
    BREATHE("breathe", "Box Breathe", "Breathe"),
    SPLIT_CALC("split_calc", "Split & Tip", "Split"),
    UNITS("units", "Unit Converter", "Units"),
    SOUNDS("sounds", "Ambient Sounds", "Sounds"),
    THEMES("themes", "Themes & Bubble", "Themes"),
    ADD_SLOT("add_slot", "Add Tool Slot", "Add Slot");

    companion object {
        val defaultTools: List<BubbleTool> = listOf(WATER, VOICE, SLEEP, SOUNDS, REMINDERS, TIMER)
        val defaultIds: List<String> = defaultTools.map { it.id }
        fun fromId(id: String): BubbleTool? = entries.firstOrNull { it.id == id }
    }
}

data class BubbleCustomization(
    val sizeDp: Int = 68,
    val opacity: Float = 0.96f,
    val paletteId: String = BubblePalette.PETAL.id,
    val iconStyleId: String = BubbleIconStyle.PETAL.id,
    val bobAnimation: Boolean = true,
    val edgeSnap: Boolean = true,
    val enabledToolIds: List<String> = BubbleTool.defaultIds
) {
    val palette: BubblePalette get() = BubblePalette.fromId(paletteId)
    val iconStyle: BubbleIconStyle get() = BubbleIconStyle.fromId(iconStyleId)
    val enabledTools: List<BubbleTool>
        get() = enabledToolIds.mapNotNull { BubbleTool.fromId(it) }.ifEmpty { listOf(BubbleTool.WATER) }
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
    val category: String = "toolkit", // "water", "voice", "toolkit", "sleep"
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

@Entity(tableName = "sleep_logs")
data class SleepLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayKey: String,
    val bedTimeMs: Long,
    val wakeTimeMs: Long,
    val durationMinutes: Int,
    val quality: Int = 4, // 1..5
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "checklist_items")
data class ChecklistItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val isDone: Boolean = false,
    val tag: String = "General",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "mood_entries")
data class MoodEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val moodKey: String, // "happy", "calm", "sleepy", "focused", "cozy", "stressed"
    val gratitudeNote: String = "",
    val dayKey: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class DayWaterTotal(
    val dayKey: String,
    val label: String,
    val totalMl: Int
)

data class DaySleepTotal(
    val dayKey: String,
    val label: String,
    val durationMinutes: Int
)

enum class AppTab(val label: String) {
    HOME("Toolkit"),
    VOICE("Speech"),
    WATER("Water"),
    REMINDERS("Chimes")
}

enum class SubScreen(val title: String) {
    SLEEP("Sleep Garden"),
    THEMES("Themes & Bubble"),
    TIMER("Tea & Focus Timer"),
    CHECKLIST("Quick Checklist"),
    MOOD("Mood & Gratitude"),
    BREATHE("Box Breathe"),
    SPLIT_CALC("Split & Tip"),
    UNITS("Unit Converter"),
    SOUNDS("Ambient Sounds")
}
