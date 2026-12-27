package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.AmbientLayer
import com.example.audio.AmbientPreset
import com.example.audio.AmbientSoundEngine
import com.example.audio.AmbientSoundState
import com.example.data.AppPreferences
import com.example.data.AppTab
import com.example.data.AppThemePreset
import com.example.data.BubbleCustomization
import com.example.data.ChecklistItemEntity
import com.example.data.CustomToolSlotEntity
import com.example.data.DaySleepTotal
import com.example.data.DayWaterTotal
import com.example.data.MoodEntryEntity
import com.example.data.OfflinePackState
import com.example.data.PetalKitRepository
import com.example.data.ReminderEntity
import com.example.data.SleepLogEntity
import com.example.data.SpeechLanguage
import com.example.data.SubScreen
import com.example.data.TranscriptEntity
import com.example.data.WaterLogEntity
import com.example.reminders.ReminderScheduler
import com.example.speech.LocalTranscriptPolisher
import com.example.speech.OfflineSpeechEngine
import com.example.speech.OfflineVoiceReader
import com.example.speech.RecognitionOutput
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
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
    val attachedAudioDurationMs: Long = 0L,
    val attachedAudioSizeLabel: String = "",
    val audioPositionMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val isPlayingAudio: Boolean = false,
    val isListening: Boolean = false,
    val isTranscribingFile: Boolean = false,
    val isSpeakingAloud: Boolean = false,
    val rmsLevel: Float = 0f,
    val errorMessage: String? = null,
    val usingOnDeviceEngine: Boolean = false,
    val activeEngineName: String = "Device voice engine",
    val packStatuses: Map<SpeechLanguage, OfflinePackState> = SpeechLanguage.entries.associateWith {
        OfflinePackState.Installed(it.code, isFallback = false)
    },
    val languageFilter: SpeechLanguage? = null,
    val searchQuery: String = "",
    val editingTranscriptId: Long? = null
)

data class PetalKitMainState(
    val activeTab: AppTab = AppTab.HOME,
    val activeSubScreen: SubScreen? = null,
    val homeSearchQuery: String = "",
    val preferences: AppPreferences = AppPreferences(),
    val transcripts: List<TranscriptEntity> = emptyList(),
    val todayWaterLogs: List<WaterLogEntity> = emptyList(),
    val todayWaterTotalMl: Int = 0,
    val weeklyWaterTotals: List<DayWaterTotal> = emptyList(),
    val sleepLogs: List<SleepLogEntity> = emptyList(),
    val weeklySleepTotals: List<DaySleepTotal> = emptyList(),
    val averageSleepMinutes: Int = 0,
    val averageSleepQuality: Float = 0f,
    val reminders: List<ReminderEntity> = emptyList(),
    val customToolSlots: List<CustomToolSlotEntity> = emptyList(),
    val checklistItems: List<ChecklistItemEntity> = emptyList(),
    val moodEntries: List<MoodEntryEntity> = emptyList(),
    val toastMessage: String? = null,
    val bubblesExpanded: Boolean = false
)

class PetalKitViewModel(
    application: Application,
    private val repository: PetalKitRepository
) : AndroidViewModel(application) {

    private val appContext: Context = application.applicationContext
    val speechEngine = OfflineSpeechEngine(appContext)
    private val voiceReader = OfflineVoiceReader(appContext)
    private val ambientSoundEngine = AmbientSoundEngine()
    val ambientState: StateFlow<AmbientSoundState> = ambientSoundEngine.state

    private val _activeTab = MutableStateFlow(AppTab.HOME)
    private val _activeSubScreen = MutableStateFlow<SubScreen?>(null)
    private val _homeSearchQuery = MutableStateFlow("")
    private val _toastMessage = MutableStateFlow<String?>(null)
    private val _bubblesExpanded = MutableStateFlow(false)
    private val _speechLocal = MutableStateFlow(SpeechUiState())

    private var mediaPlayer: MediaPlayer? = null

    val mainState: StateFlow<PetalKitMainState> = combine(
        _activeTab,
        _activeSubScreen,
        _homeSearchQuery,
        repository.preferences,
        repository.transcripts,
        repository.allWaterLogs,
        repository.reminders,
        repository.customToolSlots,
        repository.sleepLogs,
        repository.checklistItems,
        repository.moodEntries,
        _toastMessage,
        _bubblesExpanded
    ) { values: Array<Any?> ->
        val tab = values[0] as AppTab
        val sub = values[1] as SubScreen?
        val search = values[2] as String
        val prefs = values[3] as AppPreferences
        @Suppress("UNCHECKED_CAST")
        val transcripts = values[4] as List<TranscriptEntity>
        @Suppress("UNCHECKED_CAST")
        val allWaterLogs = values[5] as List<WaterLogEntity>
        @Suppress("UNCHECKED_CAST")
        val reminders = values[6] as List<ReminderEntity>
        @Suppress("UNCHECKED_CAST")
        val slots = values[7] as List<CustomToolSlotEntity>
        @Suppress("UNCHECKED_CAST")
        val sleepLogs = values[8] as List<SleepLogEntity>
        @Suppress("UNCHECKED_CAST")
        val checklist = values[9] as List<ChecklistItemEntity>
        @Suppress("UNCHECKED_CAST")
        val moods = values[10] as List<MoodEntryEntity>
        val toast = values[11] as String?
        val bubblesExpanded = values[12] as Boolean

        val todayKey = repository.todayKey()
        val todayLogs = allWaterLogs.filter { it.dayKey == todayKey }
        val todayTotal = todayLogs.sumOf { it.amountMl }
        val weeklyWater = buildWeeklyWaterTotals(allWaterLogs)
        val weeklySleep = buildWeeklySleepTotals(sleepLogs)
        val avgSleepMin = if (sleepLogs.isNotEmpty()) sleepLogs.take(7).map { it.durationMinutes }.average().toInt() else 0
        val avgQuality = if (sleepLogs.isNotEmpty()) sleepLogs.take(7).map { it.quality }.average().toFloat() else 0f

        PetalKitMainState(
            activeTab = tab,
            activeSubScreen = sub,
            homeSearchQuery = search,
            preferences = prefs,
            transcripts = transcripts,
            todayWaterLogs = todayLogs,
            todayWaterTotalMl = todayTotal,
            weeklyWaterTotals = weeklyWater,
            sleepLogs = sleepLogs,
            weeklySleepTotals = weeklySleep,
            averageSleepMinutes = avgSleepMin,
            averageSleepQuality = avgQuality,
            reminders = reminders,
            customToolSlots = slots,
            checklistItems = checklist,
            moodEntries = moods,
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
        speechEngine.usingOnDeviceEngine,
        speechEngine.activeEngineName,
        voiceReader.isSpeaking
    ) { values: Array<Any?> ->
        val local = values[0] as SpeechUiState
        val listening = values[1] as Boolean
        val rms = values[2] as Float
        val err = values[3] as String?
        @Suppress("UNCHECKED_CAST")
        val packs = values[4] as Map<SpeechLanguage, OfflinePackState>
        val onDevice = values[5] as Boolean
        val engineName = values[6] as String
        val speaking = values[7] as Boolean

        local.copy(
            isListening = listening,
            rmsLevel = rms,
            errorMessage = err,
            packStatuses = packs,
            usingOnDeviceEngine = onDevice,
            activeEngineName = engineName,
            isSpeakingAloud = speaking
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
        // Lightweight progress ticker when an uploaded audio file is playing
        viewModelScope.launch {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null && _speechLocal.value.isPlayingAudio) {
                    runCatching {
                        if (mp.isPlaying) {
                            _speechLocal.update { it.copy(audioPositionMs = mp.currentPosition.toLong()) }
                        }
                    }
                }
                delay(250L)
            }
        }
        // Sleep timer ticker for ambient sound mixer
        viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val finished = ambientSoundEngine.tickTimerSecond()
                if (finished) {
                    showToast("Ambient sound faded out softly")
                }
            }
        }
        refreshOfflinePacks()
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
        _activeSubScreen.value = null
        _bubblesExpanded.value = false
    }

    fun openSubScreen(subScreen: SubScreen?) {
        _activeSubScreen.value = subScreen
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

    fun setTheme(preset: AppThemePreset) {
        viewModelScope.launch {
            repository.preferencesStore.setTheme(preset)
        }
        showToast("Theme set to ${preset.displayName}")
    }

    fun updateBubbleCustomization(customization: BubbleCustomization) {
        viewModelScope.launch {
            repository.preferencesStore.updateBubbleCustomization(customization)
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
            if (started) "Opening built-in voice pack manager for ${language.label}…"
            else "Open Android Voice Settings to inspect ${language.label}."
        )
    }

    fun openVoiceSettings() {
        if (!speechEngine.openVoiceSettings()) {
            showToast("Could not open device Voice Settings.")
        }
    }

    fun buildSystemVoiceIntent(): Intent {
        val prefs = mainState.value.preferences
        val language = _speechLocal.value.selectedLanguage
        return speechEngine.buildSystemVoiceIntent(
            language = language,
            arabicVariantOverride = prefs.arabicVariantOverride,
            preferOffline = prefs.preferOfflineSpeech,
            lockLanguageStrictly = prefs.lockLanguageStrictly
        )
    }

    fun handleSystemVoiceResult(matches: List<String>) {
        if (matches.isEmpty()) return
        val prefs = mainState.value.preferences
        val language = _speechLocal.value.selectedLanguage
        handleRecognitionOutput(
            output = RecognitionOutput(
                primaryText = matches.first().trim(),
                alternatives = matches.drop(1).map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
                isPartial = false
            ),
            language = language,
            smartPolish = prefs.smartPunctuation
        )
    }

    fun toggleReadDraftAloud() {
        if (voiceReader.isSpeaking.value) {
            voiceReader.stop()
            return
        }
        val text = _speechLocal.value.draftText.trim()
        if (text.isEmpty()) {
            showToast("Dictate or type a note to read aloud.")
            return
        }
        voiceReader.speak(text, _speechLocal.value.selectedLanguage)
    }

    fun startOrStopListening() {
        if (speechEngine.isListening.value) {
            speechEngine.stopListening()
            _speechLocal.update { it.copy(partialText = "", isTranscribingFile = false) }
            return
        }

        val prefs = mainState.value.preferences
        val language = _speechLocal.value.selectedLanguage
        _speechLocal.update { it.copy(partialText = "", alternatives = emptyList(), isTranscribingFile = false) }

        speechEngine.startListening(
            language = language,
            arabicVariantOverride = prefs.arabicVariantOverride,
            preferOffline = prefs.preferOfflineSpeech,
            lockLanguageStrictly = prefs.lockLanguageStrictly,
            onResult = { output -> handleRecognitionOutput(output, language, prefs.smartPunctuation) },
            onEnded = { _speechLocal.update { it.copy(partialText = "", isTranscribingFile = false) } }
        )
    }

    fun transcribeUploadedAudioDirect() {
        val uriString = _speechLocal.value.attachedAudioUri ?: run {
            showToast("Upload an audio file first.")
            return
        }
        val uri = Uri.parse(uriString)
        val prefs = mainState.value.preferences
        val language = _speechLocal.value.selectedLanguage

        _speechLocal.update { it.copy(isTranscribingFile = true, partialText = "", alternatives = emptyList()) }
        val started = speechEngine.transcribeAudioFileDirect(
            uri = uri,
            language = language,
            arabicVariantOverride = prefs.arabicVariantOverride,
            preferOffline = prefs.preferOfflineSpeech,
            lockLanguageStrictly = prefs.lockLanguageStrictly,
            onResult = { output -> handleRecognitionOutput(output, language, prefs.smartPunctuation) },
            onEnded = { _speechLocal.update { it.copy(partialText = "", isTranscribingFile = false) } }
        )
        if (!started) {
            _speechLocal.update { it.copy(isTranscribingFile = false) }
        }
    }

    fun playAndListenHandsFree() {
        val uriString = _speechLocal.value.attachedAudioUri ?: return
        if (!speechEngine.isListening.value) {
            startOrStopListening()
        }
        if (!_speechLocal.value.isPlayingAudio) {
            toggleAudioPlayback(uriString)
        }
        showToast("Playing audio & listening hands-free — turn speaker up!")
    }

    private fun handleRecognitionOutput(
        output: com.example.speech.RecognitionOutput,
        language: SpeechLanguage,
        smartPolish: Boolean
    ) {
        if (output.isPartial) {
            _speechLocal.update { it.copy(partialText = output.primaryText) }
        } else {
            val polished = if (smartPolish) {
                LocalTranscriptPolisher.polish(output.primaryText, language)
            } else output.primaryText
            val altList = output.alternatives.map { alt ->
                if (smartPolish) LocalTranscriptPolisher.polish(alt, language) else alt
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
    }

    fun convertDraftArabiziToArabic() {
        val current = _speechLocal.value
        if (current.draftText.isBlank()) {
            showToast("Type or dictate some Darija Arabizi first.")
            return
        }
        val converted = LocalTranscriptPolisher.convertArabiziToArabic(current.draftText)
        _speechLocal.update { it.copy(draftText = converted, selectedLanguage = SpeechLanguage.DARIJA) }
        showToast("Converted Darija words to Arabic script")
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
                attachedAudioDurationMs = 0L,
                attachedAudioSizeLabel = "",
                audioPositionMs = 0L,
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
        stopAudioPlayback()
        try {
            appContext.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // Best-effort persistable access
        }
        val (name, sizeBytes) = queryFileNameAndSize(uri)
        val durationMs = queryAudioDurationMs(uri)
        val sizeLabel = formatBytes(sizeBytes)

        _speechLocal.update {
            it.copy(
                attachedAudioUri = uri.toString(),
                attachedAudioName = name ?: "Uploaded audio",
                attachedAudioDurationMs = durationMs,
                attachedAudioSizeLabel = sizeLabel,
                audioPositionMs = 0L,
                draftTitle = it.draftTitle.ifBlank { (name ?: "Audio Note").substringBeforeLast(".") }
            )
        }
        showToast("Uploaded \"${name ?: "audio"}\" — ready to play or transcribe.")
    }

    fun detachAudioFile() {
        stopAudioPlayback()
        _speechLocal.update {
            it.copy(
                attachedAudioUri = null,
                attachedAudioName = null,
                attachedAudioDurationMs = 0L,
                attachedAudioSizeLabel = "",
                audioPositionMs = 0L
            )
        }
    }

    fun toggleAudioPlayback(uriString: String) {
        val existing = mediaPlayer
        if (existing != null && _speechLocal.value.isPlayingAudio) {
            runCatching { existing.pause() }
            _speechLocal.update { it.copy(isPlayingAudio = false) }
            return
        }
        if (existing != null) {
            runCatching {
                applyPlaybackSpeed(existing, _speechLocal.value.playbackSpeed)
                existing.start()
            }
            _speechLocal.update { it.copy(isPlayingAudio = true) }
            return
        }

        try {
            val uri = Uri.parse(uriString)
            mediaPlayer = MediaPlayer().apply {
                setDataSource(appContext, uri)
                setOnCompletionListener {
                    _speechLocal.update { it.copy(isPlayingAudio = false, audioPositionMs = 0L) }
                }
                setOnErrorListener { _, _, _ ->
                    _speechLocal.update { it.copy(isPlayingAudio = false) }
                    showToast("Couldn't play this audio format on-device.")
                    true
                }
                prepare()
                if (_speechLocal.value.attachedAudioDurationMs <= 0L) {
                    _speechLocal.update { it.copy(attachedAudioDurationMs = duration.toLong().coerceAtLeast(0L)) }
                }
                applyPlaybackSpeed(this, _speechLocal.value.playbackSpeed)
                start()
            }
            _speechLocal.update { it.copy(isPlayingAudio = true) }
        } catch (_: Exception) {
            _speechLocal.update { it.copy(isPlayingAudio = false) }
            showToast("Audio file is unavailable or unsupported.")
        }
    }

    fun seekAudioTo(positionMs: Long) {
        val mp = mediaPlayer ?: return
        runCatching {
            val target = positionMs.coerceIn(0L, _speechLocal.value.attachedAudioDurationMs.coerceAtLeast(1L))
            mp.seekTo(target.toInt())
            _speechLocal.update { it.copy(audioPositionMs = target) }
        }
    }

    fun skipAudioBy(deltaMs: Long) {
        val target = _speechLocal.value.audioPositionMs + deltaMs
        seekAudioTo(target)
    }

    fun setPlaybackSpeed(speed: Float) {
        _speechLocal.update { it.copy(playbackSpeed = speed) }
        mediaPlayer?.let { applyPlaybackSpeed(it, speed) }
    }

    private fun applyPlaybackSpeed(mp: MediaPlayer, speed: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                mp.playbackParams = mp.playbackParams.setSpeed(speed)
            }
        }
    }

    private fun stopAudioPlayback() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
            _speechLocal.update { it.copy(isPlayingAudio = false, audioPositionMs = 0L) }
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
        val dur = transcript.audioUri?.let { runCatching { queryAudioDurationMs(Uri.parse(it)) }.getOrDefault(0L) } ?: 0L
        _speechLocal.update {
            it.copy(
                editingTranscriptId = transcript.id,
                draftTitle = transcript.title,
                draftText = transcript.text,
                selectedLanguage = SpeechLanguage.fromCode(transcript.languageCode),
                attachedAudioUri = transcript.audioUri,
                attachedAudioName = transcript.audioDisplayName,
                attachedAudioDurationMs = dur,
                alternatives = emptyList(),
                partialText = ""
            )
        }
        _activeSubScreen.value = null
        _activeTab.value = AppTab.VOICE
    }

    fun deleteTranscript(id: Long) {
        viewModelScope.launch {
            repository.deleteTranscript(id)
            if (_speechLocal.value.editingTranscriptId == id) clearDraft()
            showToast("Note removed")
        }
    }

    // ---- Water Tracker Actions ----

    fun logWater(amountMl: Int) {
        viewModelScope.launch {
            repository.addWaterLog(amountMl)
            val updated = mainState.value.todayWaterTotalMl + amountMl
            val goal = mainState.value.preferences.dailyWaterGoalMl
            showToast(
                if (updated >= goal) "+${amountMl}ml logged • Daily goal bloomed!"
                else "+${amountMl}ml logged • Keep sipping"
            )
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
        viewModelScope.launch { repository.deleteWaterLog(id) }
    }

    fun setDailyWaterGoal(goalMl: Int) {
        viewModelScope.launch { repository.preferencesStore.setDailyWaterGoal(goalMl) }
    }

    // ---- Sleep Tracker Actions ----

    fun startSleepNow() {
        viewModelScope.launch {
            repository.preferencesStore.setActiveSleepStartMs(System.currentTimeMillis())
            showToast("Sleep timer started — sweet dreams!")
        }
    }

    fun finishSleepAndLog(quality: Int, note: String) {
        val startMs = mainState.value.preferences.activeSleepStartMs
        val nowMs = System.currentTimeMillis()
        if (startMs <= 0L) return
        viewModelScope.launch {
            repository.addSleepLog(bedTimeMs = startMs, wakeTimeMs = nowMs, quality = quality, note = note)
            repository.preferencesStore.setActiveSleepStartMs(0L)
            val mins = ((nowMs - startMs) / 60_000L).toInt().coerceAtLeast(1)
            showToast("Good morning! Logged ${formatDuration(mins)} of sleep")
        }
    }

    fun cancelActiveSleep() {
        viewModelScope.launch {
            repository.preferencesStore.setActiveSleepStartMs(0L)
            showToast("Sleep timer cancelled")
        }
    }

    fun logManualSleep(bedHour: Int, bedMin: Int, wakeHour: Int, wakeMin: Int, quality: Int, note: String) {
        val wakeCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, wakeHour)
            set(Calendar.MINUTE, wakeMin)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val bedCal = wakeCal.clone() as Calendar
        bedCal.set(Calendar.HOUR_OF_DAY, bedHour)
        bedCal.set(Calendar.MINUTE, bedMin)
        if (bedCal.timeInMillis >= wakeCal.timeInMillis) {
            bedCal.add(Calendar.DAY_OF_YEAR, -1)
        }
        viewModelScope.launch {
            repository.addSleepLog(bedCal.timeInMillis, wakeCal.timeInMillis, quality, note)
            showToast("Sleep night logged offline")
        }
    }

    fun deleteSleepLog(id: Long) {
        viewModelScope.launch {
            repository.deleteSleepLog(id)
            showToast("Sleep entry removed")
        }
    }

    fun setSleepGoalHours(hours: Float) {
        viewModelScope.launch { repository.preferencesStore.setSleepGoalHours(hours) }
    }

    // ---- Demo Tools: Checklist, Mood, Timer ----

    fun addChecklistItem(text: String, tag: String) {
        if (text.isBlank()) return
        viewModelScope.launch { repository.addChecklistItem(text, tag) }
    }

    fun toggleChecklistItem(item: ChecklistItemEntity) {
        viewModelScope.launch { repository.toggleChecklistItem(item) }
    }

    fun deleteChecklistItem(id: Long) {
        viewModelScope.launch { repository.deleteChecklistItem(id) }
    }

    fun clearCompletedChecklist() {
        viewModelScope.launch {
            repository.clearCompletedChecklist()
            showToast("Cleared checked items")
        }
    }

    fun addMoodEntry(moodKey: String, note: String) {
        viewModelScope.launch {
            repository.addMoodEntry(moodKey, note)
            showToast("Check-in saved offline")
        }
    }

    fun deleteMoodEntry(id: Long) {
        viewModelScope.launch { repository.deleteMoodEntry(id) }
    }

    fun notifyTimerFinished(label: String) {
        ReminderScheduler.showNotificationNow(
            context = appContext,
            title = "$label finished!",
            body = "Take a gentle pause — your wiwi's timer is done.",
            notificationId = 7742
        )
        showToast("$label finished!")
    }

    // ---- Ambient Sounds Actions ----

    fun toggleAmbientPlayPause() {
        ambientSoundEngine.togglePlayPause()
    }

    fun toggleAmbientLayer(layer: AmbientLayer) {
        ambientSoundEngine.toggleLayer(layer)
    }

    fun setAmbientLayerVolume(layer: AmbientLayer, volume: Float) {
        ambientSoundEngine.setLayerVolume(layer, volume)
    }

    fun setAmbientMasterVolume(volume: Float) {
        ambientSoundEngine.setMasterVolume(volume)
    }

    fun applyAmbientPreset(preset: AmbientPreset) {
        ambientSoundEngine.applyPreset(preset, autoPlay = true)
        showToast("Playing ${preset.title}")
    }

    fun clearAmbientLayers() {
        ambientSoundEngine.clearAllLayers()
    }

    fun setAmbientSleepTimerMinutes(minutes: Int) {
        ambientSoundEngine.setSleepTimerMinutes(minutes)
        if (minutes > 0 && !ambientSoundEngine.state.value.isPlaying) {
            ambientSoundEngine.togglePlayPause()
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

    private fun queryFileNameAndSize(uri: Uri): Pair<String?, Long> {
        return try {
            appContext.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null, null, null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    val name = if (nameIdx >= 0) cursor.getString(nameIdx) else null
                    val size = if (sizeIdx >= 0) cursor.getLong(sizeIdx) else 0L
                    name to size
                } else null to 0L
            } ?: (null to 0L)
        } catch (_: Exception) {
            null to 0L
        }
    }

    private fun queryAudioDurationMs(uri: Uri): Long {
        val mmr = MediaMetadataRetriever()
        return try {
            mmr.setDataSource(appContext, uri)
            mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        } catch (_: Exception) {
            0L
        } finally {
            runCatching { mmr.release() }
        }
    }

    private fun formatBytes(bytes: Long): String = when {
        bytes <= 0L -> ""
        bytes < 1024L -> "$bytes B"
        bytes < 1024L * 1024L -> "${bytes / 1024L} KB"
        else -> String.format(Locale.US, "%.1f MB", bytes / (1024f * 1024f))
    }

    private fun buildWeeklyWaterTotals(allLogs: List<WaterLogEntity>): List<DayWaterTotal> {
        val cal = Calendar.getInstance()
        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val labelFmt = SimpleDateFormat("EEE", Locale.US)
        val byDay = allLogs.groupBy { it.dayKey }.mapValues { entry -> entry.value.sumOf { it.amountMl } }

        return (6 downTo 0).map { offset ->
            val d = cal.clone() as Calendar
            d.add(Calendar.DAY_OF_YEAR, -offset)
            val date = d.time
            val key = keyFmt.format(date)
            DayWaterTotal(dayKey = key, label = labelFmt.format(date), totalMl = byDay[key] ?: 0)
        }
    }

    private fun buildWeeklySleepTotals(allLogs: List<SleepLogEntity>): List<DaySleepTotal> {
        val cal = Calendar.getInstance()
        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val labelFmt = SimpleDateFormat("EEE", Locale.US)
        val byDay = allLogs.groupBy { it.dayKey }.mapValues { entry -> entry.value.sumOf { it.durationMinutes } }

        return (6 downTo 0).map { offset ->
            val d = cal.clone() as Calendar
            d.add(Calendar.DAY_OF_YEAR, -offset)
            val date = d.time
            val key = keyFmt.format(date)
            DaySleepTotal(dayKey = key, label = labelFmt.format(date), durationMinutes = byDay[key] ?: 0)
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopAudioPlayback()
        speechEngine.release()
        voiceReader.release()
        ambientSoundEngine.release()
    }

    companion object {
        fun formatInterval(minutes: Int): String = when {
            minutes < 60 -> "${minutes}m"
            minutes % 60 == 0 -> "${minutes / 60}h"
            else -> "${minutes / 60}h ${minutes % 60}m"
        }

        fun formatDuration(totalMinutes: Int): String {
            val h = totalMinutes / 60
            val m = totalMinutes % 60
            return if (h > 0) "${h}h ${m}m" else "${m}m"
        }

        fun formatMillis(ms: Long): String {
            val totalSec = (ms / 1000L).coerceAtLeast(0L)
            val min = totalSec / 60L
            val sec = totalSec % 60L
            return String.format(Locale.US, "%d:%02d", min, sec)
        }

        fun formatTime(hour: Int, minute: Int): String {
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
            }
            return SimpleDateFormat("HH:mm", Locale.getDefault()).format(cal.time)
        }

        fun formatRelativeTime(timestamp: Long): String =
            SimpleDateFormat("MMM d • HH:mm", Locale.getDefault()).format(Date(timestamp))

        fun factory(application: Application, repository: PetalKitRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PetalKitViewModel(application, repository) as T
                }
            }
    }
}
