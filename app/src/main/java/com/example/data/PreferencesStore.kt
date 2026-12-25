package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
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
    val hasSeededToolSlots: Boolean = false
)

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
            hasSeededToolSlots = prefs[Keys.SEEDED_SLOTS] ?: false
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
}
