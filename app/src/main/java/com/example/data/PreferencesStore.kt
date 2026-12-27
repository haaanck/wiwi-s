package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.petalKitDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "petalkit_preferences"
)

data class AppPreferences(
    val dailyWaterGoalMl: Int = 2000,
    val waterReminderEnabled: Boolean = false,
    val waterReminderIntervalMinutes: Int = 90,
    val selectedLanguageCode: String = SpeechLanguage.ENGLISH.code,
    val arabicVariantOverride: String = "ar-MA",
    val preferOfflineSpeech: Boolean = true,
    val lockLanguageStrictly: Boolean = true,
    val smartPunctuation: Boolean = true,
    val showMiniBubbles: Boolean = true,
    val hasSeededToolSlots: Boolean = false,
    val themeId: String = AppThemePreset.FLORAL_RUG.id,
    val bubbleSizeDp: Int = 68,
    val bubbleOpacity: Float = 0.96f,
    val bubblePaletteId: String = BubblePalette.PETAL.id,
    val bubbleIconStyleId: String = BubbleIconStyle.PETAL.id,
    val bubbleBobAnimation: Boolean = true,
    val bubbleEdgeSnap: Boolean = true,
    val bubbleEnabledToolIds: List<String> = BubbleTool.defaultIds,
    val sleepGoalHours: Float = 8f,
    val activeSleepStartMs: Long = 0L,
    val hasSeededDemoItems: Boolean = false
) {
    val themePreset: AppThemePreset get() = AppThemePreset.fromId(themeId)
    val bubbleCustomization: BubbleCustomization
        get() = BubbleCustomization(
            sizeDp = bubbleSizeDp,
            opacity = bubbleOpacity,
            paletteId = bubblePaletteId,
            iconStyleId = bubbleIconStyleId,
            bobAnimation = bubbleBobAnimation,
            edgeSnap = bubbleEdgeSnap,
            enabledToolIds = bubbleEnabledToolIds
        )
}

class PreferencesStore(private val context: Context) {
    private object Keys {
        val DAILY_WATER_GOAL = intPreferencesKey("daily_water_goal_ml")
        val WATER_REMINDER_ENABLED = booleanPreferencesKey("water_reminder_enabled")
        val WATER_REMINDER_INTERVAL = intPreferencesKey("water_reminder_interval_min")
        val SELECTED_LANGUAGE = stringPreferencesKey("selected_language_code")
        val ARABIC_VARIANT = stringPreferencesKey("arabic_variant_override")
        val PREFER_OFFLINE = booleanPreferencesKey("prefer_offline_speech")
        val LOCK_LANGUAGE = booleanPreferencesKey("lock_language_strictly")
        val SMART_PUNCTUATION = booleanPreferencesKey("smart_punctuation")
        val SHOW_BUBBLES = booleanPreferencesKey("show_mini_bubbles")
        val SEEDED_SLOTS = booleanPreferencesKey("seeded_tool_slots")
        val THEME_ID = stringPreferencesKey("app_theme_id")
        val BUBBLE_SIZE = intPreferencesKey("bubble_size_dp")
        val BUBBLE_OPACITY = floatPreferencesKey("bubble_opacity")
        val BUBBLE_PALETTE = stringPreferencesKey("bubble_palette_id")
        val BUBBLE_ICON = stringPreferencesKey("bubble_icon_style_id")
        val BUBBLE_BOB = booleanPreferencesKey("bubble_bob_anim")
        val BUBBLE_SNAP = booleanPreferencesKey("bubble_edge_snap")
        val BUBBLE_TOOLS = stringPreferencesKey("bubble_enabled_tools")
        val SLEEP_GOAL = floatPreferencesKey("sleep_goal_hours")
        val ACTIVE_SLEEP_START = longPreferencesKey("active_sleep_start_ms")
        val SEEDED_DEMO = booleanPreferencesKey("seeded_demo_items")
    }

    val preferences: Flow<AppPreferences> = context.petalKitDataStore.data.map { prefs ->
        AppPreferences(
            dailyWaterGoalMl = prefs[Keys.DAILY_WATER_GOAL] ?: 2000,
            waterReminderEnabled = prefs[Keys.WATER_REMINDER_ENABLED] ?: false,
            waterReminderIntervalMinutes = prefs[Keys.WATER_REMINDER_INTERVAL] ?: 90,
            selectedLanguageCode = prefs[Keys.SELECTED_LANGUAGE] ?: SpeechLanguage.ENGLISH.code,
            arabicVariantOverride = prefs[Keys.ARABIC_VARIANT] ?: "ar-MA",
            preferOfflineSpeech = prefs[Keys.PREFER_OFFLINE] ?: true,
            lockLanguageStrictly = prefs[Keys.LOCK_LANGUAGE] ?: true,
            smartPunctuation = prefs[Keys.SMART_PUNCTUATION] ?: true,
            showMiniBubbles = prefs[Keys.SHOW_BUBBLES] ?: true,
            hasSeededToolSlots = prefs[Keys.SEEDED_SLOTS] ?: false,
            themeId = prefs[Keys.THEME_ID] ?: AppThemePreset.FLORAL_RUG.id,
            bubbleSizeDp = prefs[Keys.BUBBLE_SIZE] ?: 68,
            bubbleOpacity = prefs[Keys.BUBBLE_OPACITY] ?: 0.96f,
            bubblePaletteId = prefs[Keys.BUBBLE_PALETTE] ?: BubblePalette.PETAL.id,
            bubbleIconStyleId = prefs[Keys.BUBBLE_ICON] ?: BubbleIconStyle.PETAL.id,
            bubbleBobAnimation = prefs[Keys.BUBBLE_BOB] ?: true,
            bubbleEdgeSnap = prefs[Keys.BUBBLE_SNAP] ?: true,
            bubbleEnabledToolIds = prefs[Keys.BUBBLE_TOOLS]
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { BubbleTool.fromId(it) != null }
                ?.takeIf { it.isNotEmpty() }
                ?: BubbleTool.defaultIds,
            sleepGoalHours = prefs[Keys.SLEEP_GOAL] ?: 8f,
            activeSleepStartMs = prefs[Keys.ACTIVE_SLEEP_START] ?: 0L,
            hasSeededDemoItems = prefs[Keys.SEEDED_DEMO] ?: false
        )
    }

    suspend fun setDailyWaterGoal(goalMl: Int) {
        context.petalKitDataStore.edit { it[Keys.DAILY_WATER_GOAL] = goalMl.coerceIn(500, 6000) }
    }

    suspend fun setWaterReminder(enabled: Boolean, intervalMinutes: Int) {
        context.petalKitDataStore.edit {
            it[Keys.WATER_REMINDER_ENABLED] = enabled
            it[Keys.WATER_REMINDER_INTERVAL] = intervalMinutes.coerceIn(30, 360)
        }
    }

    suspend fun setSelectedLanguage(code: String) {
        context.petalKitDataStore.edit { it[Keys.SELECTED_LANGUAGE] = code }
    }

    suspend fun setArabicVariantOverride(code: String) {
        context.petalKitDataStore.edit { it[Keys.ARABIC_VARIANT] = code }
    }

    suspend fun setPreferOfflineSpeech(preferOffline: Boolean) {
        context.petalKitDataStore.edit { it[Keys.PREFER_OFFLINE] = preferOffline }
    }

    suspend fun setLockLanguageStrictly(lock: Boolean) {
        context.petalKitDataStore.edit { it[Keys.LOCK_LANGUAGE] = lock }
    }

    suspend fun setSmartPunctuation(enabled: Boolean) {
        context.petalKitDataStore.edit { it[Keys.SMART_PUNCTUATION] = enabled }
    }

    suspend fun setShowMiniBubbles(show: Boolean) {
        context.petalKitDataStore.edit { it[Keys.SHOW_BUBBLES] = show }
    }

    suspend fun markToolSlotsSeeded() {
        context.petalKitDataStore.edit { it[Keys.SEEDED_SLOTS] = true }
    }

    suspend fun setTheme(theme: AppThemePreset) {
        context.petalKitDataStore.edit { it[Keys.THEME_ID] = theme.id }
    }

    suspend fun updateBubbleCustomization(customization: BubbleCustomization) {
        context.petalKitDataStore.edit {
            it[Keys.BUBBLE_SIZE] = customization.sizeDp.coerceIn(48, 92)
            it[Keys.BUBBLE_OPACITY] = customization.opacity.coerceIn(0.55f, 1.0f)
            it[Keys.BUBBLE_PALETTE] = customization.paletteId
            it[Keys.BUBBLE_ICON] = customization.iconStyleId
            it[Keys.BUBBLE_BOB] = customization.bobAnimation
            it[Keys.BUBBLE_SNAP] = customization.edgeSnap
            it[Keys.BUBBLE_TOOLS] = customization.enabledToolIds
                .filter { id -> BubbleTool.fromId(id) != null }
                .ifEmpty { listOf(BubbleTool.WATER.id) }
                .joinToString(",")
        }
    }

    suspend fun setSleepGoalHours(hours: Float) {
        context.petalKitDataStore.edit { it[Keys.SLEEP_GOAL] = hours.coerceIn(4f, 12f) }
    }

    suspend fun setActiveSleepStartMs(startMs: Long) {
        context.petalKitDataStore.edit { it[Keys.ACTIVE_SLEEP_START] = startMs }
    }

    suspend fun markDemoItemsSeeded() {
        context.petalKitDataStore.edit { it[Keys.SEEDED_DEMO] = true }
    }
}
