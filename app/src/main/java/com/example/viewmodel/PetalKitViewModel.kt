package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferences
import com.example.data.AppTab
import com.example.data.CustomToolSlotEntity
import com.example.data.DayWaterTotal
import com.example.data.OfflinePackState
import com.example.data.PetalKitRepository
import com.example.data.ReminderEntity
import com.example.data.SpeechLanguage
import com.example.data.TranscriptEntity
import com.example.data.WaterLogEntity
import com.example.reminders.ReminderScheduler
import com.example.speech.LocalTranscriptPolisher
import com.example.speech.OfflineSpeechEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class SpeechUiState(
    val selectedLanguage: SpeechLanguage = SpeechLanguage.ENGLISH,
    val arabicVariantOverride: String = "ar-MA",
    val draftTitle: String = "",
    val draftText: String = "",
    val partialText: String = "",
    val alternatives: List<String> = emptyList(),
    val lastCapturedSegment: String = "",
    val attachedAudioUri: String? = null,
    val attachedAudioName: String? = null,
    val isPlayingAudio: Boolean = false,
    val isListening: Boolean = false,
    val rmsLevel: Float = 0f,
    val errorMessage: String? = null,
    val usingOnDeviceEngine: Boolean = false,
    val packStatuses: Map<SpeechLanguage, OfflinePackState> = SpeechLanguage.entries.associateWith {
        OfflinePackState.Checking
    },
    val languageFilter: SpeechLanguage? = null,
    val searchQuery: String = "",
    val editingTranscriptId: Long? = null
)

data class PetalKitMainState(
    val activeTab: AppTab = AppTab.HOME,
    val homeSearchQuery: String = "",
    val preferences: AppPreferences = AppPreferences(),
    val transcripts: List<TranscriptEntity> = emptyList(),
    val todayWaterLogs: List<WaterLogEntity> = emptyList(),
    val todayWaterTotalMl: Int = 0,
    val weeklyWaterTotals: List<DayWaterTotal> = emptyList(),
    val reminders: List<ReminderEntity> = emptyList(),
    val customToolSlots: List<CustomToolSlotEntity> = emptyList(),
    val toastMessage: String? = null,
    val bubblesExpanded: Boolean = false
)

class PetalKitViewModel(
    application: Application,
    private val repository: PetalKitRepository
) : AndroidViewModel(application) {

    private val appContext: Context = application.applicationContext
    val speechEngine = OfflineSpeechEngine(appContext)

    private val _activeTab = MutableStateFlow(AppTab.HOME)
    private val _homeSearchQuery = MutableStateFlow("")
    private val _toastMessage = MutableStateFlow<String?>(null)
    private val _bubblesExpanded = MutableStateFlow(false)

    private val _speechLocal = MutableStateFlow(SpeechUiState())

    private var mediaPlayer: MediaPlayer? = null

    val mainState: StateFlow<PetalKitMainState> = combine(
        _activeTab,
        _homeSearchQuery,
        repository.preferences,
        repository.transcripts,
        repository.allWaterLogs,
        repository.reminders,
        repository.customToolSlots,
        _toastMessage,
        _bubblesExpanded
    ) { values: Array<Any?> ->
        val tab = values[0] as AppTab
        val search = values[1] as String
        val prefs = values[2] as AppPreferences
        @Suppress("UNCHECKED_CAST")
        val transcripts = values[3] as List<TranscriptEntity>
        @Suppress("UNCHECKED_CAST")
        val allWaterLogs = values[4] as List<WaterLogEntity>
        @Suppress("UNCHECKED_CAST")
        val reminders = values[5] as List<ReminderEntity>
        @Suppress("UNCHECKED_CAST")
        val slots = values[6] as List<CustomToolSlotEntity>
        val toast = values[7] as String?
        val bubblesExpanded = values[8] as Boolean

        val todayKey = repository.todayKey()
        val todayLogs = allWaterLogs.filter { it.dayKey == todayKey }
        val todayTotal = todayLogs.sumOf { it.amountMl }
        val weeklyTotals = buildWeeklyTotals(allWaterLogs)

        PetalKitMainState(
            activeTab = tab,
            homeSearchQuery = search,
            preferences = prefs,
            transcripts = transcripts,
            todayWaterLogs = todayLogs,
            todayWaterTotalMl = todayTotal,
            weeklyWaterTotals = weeklyTotals,
            reminders = reminders,
            customToolSlots = slots,
            toastMessage = toast,
            bubblesExpanded = bubblesExpanded
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PetalKitMainState()
    )

    val speechState: StateFlow<SpeechUiState> = combine(
        _speechLocal,
        speechEngine.isListening,
        speechEngine.rmsLevel,
        speechEngine.errorMessage,
        speechEngine.packStatuses,
        speechEngine.usingOnDeviceEngine
    ) { values: Array<Any?> ->
        val local = values[0] as SpeechUiState
        val listening = values[1] as Boolean
        val rms = values[2] as Float
        val err = values[3] as String?
        @Suppress("UNCHECKED_CAST")
        val packs = values[4] as Map<SpeechLanguage, OfflinePackState>
        val onDevice = values[5] as Boolean

        local.copy(
            isListening = listening,
            rmsLevel = rms,
            errorMessage = err,
            packStatuses = packs,
            usingOnDeviceEngine = onDevice
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SpeechUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureStarterToolkitSlots()
        }
        viewModelScope.launch {
            repository.preferences.collect { prefs ->
                _speechLocal.update {
                    it.copy(
                        selectedLanguage = SpeechLanguage.fromCode(prefs.selectedLanguageCode),
                        arabicVariantOverride = prefs.arabicVariantOverride
                    )
                }
            }
        }
        refreshOfflinePacks()
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
        _bubblesExpanded.value = false
    }

    fun setHomeSearchQuery(query: String) {
        _homeSearchQuery.value = query
    }

    fun toggleBubblesExpanded() {
        _bubblesExpanded.update { !it }
    }

    fun collapseBubbles() {
        _bubblesExpanded.value = false
    }

    fun setShowMiniBubbles(show: Boolean) {
        viewModelScope.launch {
            repository.preferencesStore.setShowMiniBubbles(show)
            if (!show) _bubblesExpanded.value = false
        }
    }

    fun consumeToast() {
        _toastMessage.value = null
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    // ---- Speech-to-Text Actions ----

    fun refreshOfflinePacks() {
        val variant = mainState.value.preferences.arabicVariantOverride
        speechEngine.checkAllLanguagePacks(variant)
    }

    fun selectSpeechLanguage(language: SpeechLanguage) {
        if (speechState.value.isListening) {
            speechEngine.stopListening()
        }
        _speechLocal.update {
            it.copy(selectedLanguage = language, alternatives = emptyList(), partialText = "")
        }
        viewModelScope.launch {
            repository.preferencesStore.setSelectedLanguage(language.code)
        }
    }

    fun setArabicVariant(variantCode: String) {
        viewModelScope.launch {
            repository.preferencesStore.setArabicVariantOverride(variantCode)
            speechEngine.checkAllLanguagePacks(variantCode)
        }
        showToast("Arabic target set to $variantCode")
    }

    fun setPreferOfflineSpeech(preferOffline: Boolean) {
        viewModelScope.launch {
            repository.preferencesStore.setPreferOfflineSpeech(preferOffline)
        }
    }

    fun setLockLanguageStrictly(lock: Boolean) {
        viewModelScope.launch {
            repository.preferencesStore.setLockLanguageStrictly(lock)
        }
    }

    fun setSmartPunctuation(enabled: Boolean) {
        viewModelScope.launch {
            repository.preferencesStore.setSmartPunctuation(enabled)
        }
    }

    fun downloadOfflinePack(language: SpeechLanguage) {
        val started = speechEngine.triggerPackDownload(
            language = language,
            arabicPreferredVariant = mainState.value.preferences.arabicVariantOverride
        )
        showToast(
            if (started) "Opening offline pack download for ${language.label}…"
            else "Open Android Voice Settings to download ${language.label} offline."
        )
    }

    fun openVoiceSettings() {
        if (!speechEngine.openVoiceSettings()) {
            showToast("Could not open device Voice Settings.")
        }
    }

    fun startOrStopListening() {
        if (speechEngine.isListening.value) {
            speechEngine.stopListening()
            _speechLocal.update { it.copy(partialText = "") }
            return
        }

        val prefs = mainState.value.preferences
        val language = _speechLocal.value.selectedLanguage
        _speechLocal.update { it.copy(partialText = "", alternatives = emptyList()) }

        speechEngine.startListening(
            language = language,
            arabicVariantOverride = prefs.arabicVariantOverride,
            preferOffline = prefs.preferOfflineSpeech,
            lockLanguageStrictly = prefs.lockLanguageStrictly,
            onResult = { output ->
                if (output.isPartial) {
                    _speechLocal.update { it.copy(partialText = output.primaryText) }
                } else {
                    val polished = if (prefs.smartPunctuation) {
                        LocalTranscriptPolisher.polish(output.primaryText, language)
                    } else {
                        output.primaryText
                    }
                    val altList = output.alternatives.map { alt ->
                        if (prefs.smartPunctuation) LocalTranscriptPolisher.polish(alt, language) else alt
                    }.filter { it != polished }

                    _speechLocal.update { current ->
                        val combined = if (current.draftText.isBlank()) {
                            polished
                        } else {
                            "${current.draftText.trimEnd()} $polished"
                        }
                        current.copy(
                            draftText = combined,
                            partialText = "",
                            lastCapturedSegment = polished,
                            alternatives = altList
                        )
                    }
                }
            },
            onEnded = {
                _speechLocal.update { it.copy(partialText = "") }
            }
        )
    }

    fun applyAlternative(alternative: String) {
        _speechLocal.update { current ->
            val last = current.lastCapturedSegment
            val updated = if (last.isNotBlank() && current.draftText.endsWith(last)) {
                current.draftText.dropLast(last.length) + alternative
            } else {
                alternative
            }
            val newAlts = (current.alternatives - alternative) + listOfNotNull(last.takeIf { it.isNotBlank() })
            current.copy(
                draftText = updated,
                lastCapturedSegment = alternative,
                alternatives = newAlts.distinct()
            )
        }
    }

    fun updateDraftText(text: String) {
        _speechLocal.update { it.copy(draftText = text) }
    }

    fun updateDraftTitle(title: String) {
        _speechLocal.update { it.copy(draftTitle = title) }
    }

    fun polishDraftNow() {
        val current = _speechLocal.value
        val polished = LocalTranscriptPolisher.polish(current.draftText, current.selectedLanguage)
        _speechLocal.update { it.copy(draftText = polished) }
        showToast("Transcript tidied offline")
    }

    fun clearDraft() {
        stopAudioPlayback()
        _speechLocal.update {
            it.copy(
                draftTitle = "",
                draftText = "",
                partialText = "",
                alternatives = emptyList(),
                lastCapturedSegment = "",
                attachedAudioUri = null,
                attachedAudioName = null,
                editingTranscriptId = null
            )
        }
    }

    fun setSpeechSearchQuery(query: String) {
        _speechLocal.update { it.copy(searchQuery = query) }
    }

    fun setSpeechLanguageFilter(language: SpeechLanguage?) {
        _speechLocal.update { it.copy(languageFilter = language) }
    }

    fun clearSpeechError() {
        speechEngine.clearError()
    }

    fun attachAudioFile(uri: Uri) {
        try {
            appContext.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // Best-effort persistable read access
        }
        val name = queryDisplayName(uri) ?: "Audio memo"
        _speechLocal.update {
            it.copy(attachedAudioUri = uri.toString(), attachedAudioName = name)
        }
        showToast("Attached \"$name\" — play & dictate or save with your note.")
    }

    fun detachAudioFile() {
        stopAudioPlayback()
        _speechLocal.update { it.copy(attachedAudioUri = null, attachedAudioName = null) }
    }

    fun toggleAudioPlayback(uriString: String) {
        if (mediaPlayer?.isPlaying == true) {
            stopAudioPlayback()
            return
        }
        stopAudioPlayback()
        try {
            val uri = Uri.parse(uriString)
            mediaPlayer = MediaPlayer().apply {
                setDataSource(appContext, uri)
                setOnCompletionListener {
                    _speechLocal.update { it.copy(isPlayingAudio = false) }
                }
                setOnErrorListener { _, _, _ ->
                    _speechLocal.update { it.copy(isPlayingAudio = false) }
                    showToast("Couldn't play this audio format on-device.")
                    true
                }
                prepare()
                start()
            }
            _speechLocal.update { it.copy(isPlayingAudio = true) }
        } catch (_: Exception) {
            _speechLocal.update { it.copy(isPlayingAudio = false) }
            showToast("Audio file is unavailable or moved.")
        }
    }

    private fun stopAudioPlayback() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
            _speechLocal.update { it.copy(isPlayingAudio = false) }
        }
    }

    fun saveCurrentTranscript() {
        val current = _speechLocal.value
        val body = current.draftText.trim()
        if (body.isEmpty()) {
            showToast("Record or type a note before saving.")
            return
        }
        val title = current.draftTitle.trim().ifBlank {
            val preview = body.split(" ").take(5).joinToString(" ")
            if (preview.length > 32) preview.take(32) + "…" else preview
        }

        viewModelScope.launch {
            val editingId = current.editingTranscriptId
            if (editingId != null) {
                repository.updateTranscript(
                    TranscriptEntity(
                        id = editingId,
                        title = title,
                        text = body,
                        languageCode = current.selectedLanguage.code,
                        audioUri = current.attachedAudioUri,
                        audioDisplayName = current.attachedAudioName
                    )
                )
                showToast("Note updated offline")
            } else {
                repository.saveTranscript(
                    TranscriptEntity(
                        title = title,
                        text = body,
                        languageCode = current.selectedLanguage.code,
                        audioUri = current.attachedAudioUri,
                        audioDisplayName = current.attachedAudioName,
                        isOfflineCaptured = mainState.value.preferences.preferOfflineSpeech
                    )
                )
                showToast("Saved offline to wiwi's")
            }
            clearDraft()
        }
    }

    fun loadTranscriptIntoEditor(transcript: TranscriptEntity) {
        stopAudioPlayback()
        _speechLocal.update {
            it.copy(
                editingTranscriptId = transcript.id,
                draftTitle = transcript.title,
                draftText = transcript.text,
                selectedLanguage = SpeechLanguage.fromCode(transcript.languageCode),
                attachedAudioUri = transcript.audioUri,
                attachedAudioName = transcript.audioDisplayName,
                alternatives = emptyList(),
                partialText = ""
            )
        }
        _activeTab.value = AppTab.VOICE
    }

    fun deleteTranscript(id: Long) {
        viewModelScope.launch {
            repository.deleteTranscript(id)
            if (_speechLocal.value.editingTranscriptId == id) {
                clearDraft()
            }
            showToast("Note removed")
        }
    }

    // ---- Water Tracker Actions ----

    fun logWater(amountMl: Int) {
        viewModelScope.launch {
            repository.addWaterLog(amountMl)
            val updated = mainState.value.todayWaterTotalMl + amountMl
            val goal = mainState.value.preferences.dailyWaterGoalMl
            val msg = if (updated >= goal) {
                "+${amountMl}ml logged • Daily goal bloomed!"
            } else {
                "+${amountMl}ml logged • Keep sipping"
            }
            showToast(msg)
        }
    }

    fun undoLastWaterLog() {
        val latest = mainState.value.todayWaterLogs.firstOrNull() ?: return
        viewModelScope.launch {
            repository.deleteWaterLog(latest.id)
            showToast("Undid ${latest.amountMl}ml")
        }
    }

    fun deleteWaterLog(id: Long) {
        viewModelScope.launch {
            repository.deleteWaterLog(id)
        }
    }

    fun setDailyWaterGoal(goalMl: Int) {
        viewModelScope.launch {
            repository.preferencesStore.setDailyWaterGoal(goalMl)
        }
    }

    // ---- Reminders Actions ----

    fun setWaterReminderConfig(enabled: Boolean, intervalMinutes: Int) {
        viewModelScope.launch {
            repository.preferencesStore.setWaterReminder(enabled, intervalMinutes)
            ReminderScheduler.scheduleWaterInterval(appContext, enabled, intervalMinutes)
            showToast(
                if (enabled) "Gentle water chime every ${formatInterval(intervalMinutes)}"
                else "Water reminders paused"
            )
        }
    }

    fun addCustomReminder(title: String, note: String, hour: Int, minute: Int, isDaily: Boolean, category: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val entity = ReminderEntity(
                title = title.trim(),
                note = note.trim(),
                hour = hour,
                minute = minute,
                isEnabled = true,
                isDaily = isDaily,
                category = category
            )
            val id = repository.saveReminder(entity)
            ReminderScheduler.scheduleCustomReminder(appContext, entity.copy(id = id))
            showToast("Reminder scheduled offline")
        }
    }

    fun toggleReminder(reminder: ReminderEntity) {
        val updated = reminder.copy(isEnabled = !reminder.isEnabled)
        viewModelScope.launch {
            repository.updateReminder(updated)
            ReminderScheduler.scheduleCustomReminder(appContext, updated)
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            ReminderScheduler.cancelCustomReminder(appContext, reminder.id)
            repository.deleteReminder(reminder.id)
            showToast("Reminder deleted")
        }
    }

    fun sendTestReminder() {
        if (!ReminderScheduler.canPostNotifications(appContext)) {
            showToast("Please grant notification permission first.")
            return
        }
        ReminderScheduler.showNotificationNow(
            context = appContext,
            title = "wiwi's gentle chime",
            body = "Time for a sip of water or a quick voice note — working 100% offline.",
            notificationId = 8808
        )
        showToast("Test reminder sent")
    }

    // ---- Modular Custom Toolkit Slots ----

    fun addCustomToolSlot(title: String, description: String, tintKey: String, quickNote: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addCustomToolSlot(
                CustomToolSlotEntity(
                    title = title.trim(),
                    description = description.trim().ifBlank { "Custom toolkit slot" },
                    tintKey = tintKey,
                    quickNote = quickNote.trim()
                )
            )
            showToast("Added \"$title\" slot to your toolkit")
        }
    }

    fun updateCustomToolSlot(slot: CustomToolSlotEntity) {
        viewModelScope.launch {
            repository.updateCustomToolSlot(slot)
            showToast("Updated \"${slot.title}\"")
        }
    }

    fun deleteCustomToolSlot(id: Long) {
        viewModelScope.launch {
            repository.deleteCustomToolSlot(id)
            showToast("Tool slot removed")
        }
    }

    private fun queryDisplayName(uri: Uri): String? {
        return try {
            appContext.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }
        } catch (_: Exception) {
            null
        }
    }

    private fun buildWeeklyTotals(allLogs: List<WaterLogEntity>): List<DayWaterTotal> {
        val cal = Calendar.getInstance()
        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val labelFmt = SimpleDateFormat("EEE", Locale.US)
        val byDay = allLogs.groupBy { it.dayKey }.mapValues { entry -> entry.value.sumOf { it.amountMl } }

        val days = mutableListOf<DayWaterTotal>()
        for (offset in 6 downTo 0) {
            val d = cal.clone() as Calendar
            d.add(Calendar.DAY_OF_YEAR, -offset)
            val date = d.time
            val key = keyFmt.format(date)
            days.add(
                DayWaterTotal(
                    dayKey = key,
                    label = labelFmt.format(date),
                    totalMl = byDay[key] ?: 0
                )
            )
        }
        return days
    }

    override fun onCleared() {
        super.onCleared()
        stopAudioPlayback()
        speechEngine.release()
    }

    companion object {
        fun formatInterval(minutes: Int): String = when {
            minutes < 60 -> "${minutes}m"
            minutes % 60 == 0 -> "${minutes / 60}h"
            else -> "${minutes / 60}h ${minutes % 60}m"
        }

        fun formatTime(hour: Int, minute: Int): String {
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
            }
            return SimpleDateFormat("HH:mm", Locale.getDefault()).format(cal.time)
        }

        fun formatRelativeTime(timestamp: Long): String {
            return SimpleDateFormat("MMM d • HH:mm", Locale.getDefault()).format(Date(timestamp))
        }

        fun factory(application: Application, repository: PetalKitRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PetalKitViewModel(application, repository) as T
                }
            }
    }
}
