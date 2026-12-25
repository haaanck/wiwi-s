package com.example.speech

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognitionListener
import android.speech.RecognitionSupport
import android.speech.RecognitionSupportCallback
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.example.data.OfflinePackState
import com.example.data.SpeechLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.Executors

data class RecognitionOutput(
    val primaryText: String,
    val alternatives: List<String> = emptyList(),
    val isPartial: Boolean = false
)

class OfflineSpeechEngine(private val context: Context) {

    private val appContext = context.applicationContext
    private val mainExecutor by lazy { Executors.newSingleThreadExecutor() }

    private var recognizer: SpeechRecognizer? = null
    private var usingOnDeviceRecognizer: Boolean = false

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _rmsLevel = MutableStateFlow(0f)
    val rmsLevel: StateFlow<Float> = _rmsLevel.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _packStatuses = MutableStateFlow<Map<SpeechLanguage, OfflinePackState>>(
        SpeechLanguage.entries.associateWith { OfflinePackState.Checking }
    )
    val packStatuses: StateFlow<Map<SpeechLanguage, OfflinePackState>> = _packStatuses.asStateFlow()

    private val _usingOnDeviceEngine = MutableStateFlow(false)
    val usingOnDeviceEngine: StateFlow<Boolean> = _usingOnDeviceEngine.asStateFlow()

    private val _lastResolvedLocale = MutableStateFlow<String?>(null)
    val lastResolvedLocale: StateFlow<String?> = _lastResolvedLocale.asStateFlow()

    fun isRecognizerAvailable(): Boolean {
        val standard = SpeechRecognizer.isRecognitionAvailable(appContext)
        val onDevice = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            SpeechRecognizer.isOnDeviceRecognitionAvailable(appContext)
        } else {
            false
        }
        return standard || onDevice
    }

    fun checkAllLanguagePacks(arabicPreferredVariant: String = "ar-MA") {
        if (!isRecognizerAvailable()) {
            _packStatuses.value = SpeechLanguage.entries.associateWith {
                OfflinePackState.Unavailable("No speech recognition service found on this device.")
            }
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val useOnDevice = SpeechRecognizer.isOnDeviceRecognitionAvailable(appContext)
            _usingOnDeviceEngine.value = useOnDevice

            SpeechLanguage.entries.forEach { lang ->
                val targetLocale = if (lang == SpeechLanguage.DARIJA) arabicPreferredVariant else lang.code
                val candidateLocales = buildList {
                    add(targetLocale)
                    add(lang.code)
                    addAll(lang.fallbackCodes)
                }.distinct()

                try {
                    val checker = if (useOnDevice) {
                        SpeechRecognizer.createOnDeviceSpeechRecognizer(appContext)
                    } else {
                        SpeechRecognizer.createSpeechRecognizer(appContext)
                    }
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(
                            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                        )
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, targetLocale)
                    }
                    checker.checkRecognitionSupport(
                        intent,
                        mainExecutor,
                        object : RecognitionSupportCallback {
                            override fun onSupportResult(support: RecognitionSupport) {
                                val installed = support.installedOnDeviceLanguages
                                val pending = support.pendingOnDeviceLanguages
                                val supported = support.supportedOnDeviceLanguages

                                val exactInstalled = installed.firstOrNull {
                                    it.equals(targetLocale, ignoreCase = true)
                                }
                                val fallbackInstalled = installed.firstOrNull { inst ->
                                    candidateLocales.any { it.equals(inst, ignoreCase = true) } ||
                                        inst.startsWith(lang.code.substringBefore("-"), ignoreCase = true)
                                }
                                val isPending = pending.any { p ->
                                    candidateLocales.any { it.equals(p, ignoreCase = true) }
                                }
                                val downloadable = supported.firstOrNull { sup ->
                                    candidateLocales.any { it.equals(sup, ignoreCase = true) }
                                } ?: supported.firstOrNull {
                                    it.startsWith(lang.code.substringBefore("-"), ignoreCase = true)
                                }

                                val resolvedState = when {
                                    exactInstalled != null -> OfflinePackState.Installed(
                                        activeLocale = exactInstalled,
                                        isFallback = false
                                    )
                                    fallbackInstalled != null -> OfflinePackState.Installed(
                                        activeLocale = fallbackInstalled,
                                        isFallback = true
                                    )
                                    isPending -> OfflinePackState.PendingDownload
                                    downloadable != null -> OfflinePackState.Downloadable(downloadable)
                                    else -> OfflinePackState.Unavailable(
                                        "Offline pack not listed by your speech engine."
                                    )
                                }
                                updatePackState(lang, resolvedState)
                                checker.destroy()
                            }

                            override fun onError(error: Int) {
                                updatePackState(
                                    lang,
                                    OfflinePackState.Unavailable("Couldn't inspect pack status (code $error).")
                                )
                                checker.destroy()
                            }
                        }
                    )
                } catch (e: Exception) {
                    updatePackState(
                        lang,
                        OfflinePackState.Unavailable("Device speech service busy or unsupported.")
                    )
                }
            }
        } else {
            val message = "Android 13+ checks packs automatically; verify downloaded languages in Voice Settings."
            _usingOnDeviceEngine.value = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                SpeechRecognizer.isOnDeviceRecognitionAvailable(appContext)
            _packStatuses.value = SpeechLanguage.entries.associateWith {
                OfflinePackState.Unavailable(message)
            }
        }
    }

    fun triggerPackDownload(language: SpeechLanguage, arabicPreferredVariant: String = "ar-MA"): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return openVoiceSettings()
        }
        val localeToGet = when (val state = _packStatuses.value[language]) {
            is OfflinePackState.Downloadable -> state.targetLocale
            else -> if (language == SpeechLanguage.DARIJA) arabicPreferredVariant else language.code
        }
        return try {
            val downloader = if (SpeechRecognizer.isOnDeviceRecognitionAvailable(appContext)) {
                SpeechRecognizer.createOnDeviceSpeechRecognizer(appContext)
            } else {
                SpeechRecognizer.createSpeechRecognizer(appContext)
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeToGet)
            }
            updatePackState(language, OfflinePackState.PendingDownload)
            downloader.triggerModelDownload(intent)
            true
        } catch (_: Exception) {
            openVoiceSettings()
        }
    }

    fun openVoiceSettings(): Boolean {
        val candidates = listOf(
            Intent("com.android.settings.VOICE_INPUT_SETTINGS"),
            Intent(Settings.ACTION_LOCALE_SETTINGS),
            Intent(Settings.ACTION_SETTINGS)
        )
        for (intent in candidates) {
            try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                appContext.startActivity(intent)
                return true
            } catch (_: Exception) {
                // try next
            }
        }
        return false
    }

    fun startListening(
        language: SpeechLanguage,
        arabicVariantOverride: String,
        preferOffline: Boolean,
        lockLanguageStrictly: Boolean,
        onResult: (RecognitionOutput) -> Unit,
        onEnded: () -> Unit
    ) {
        stopListening()
        _errorMessage.value = null

        val packState = _packStatuses.value[language]
        val requestedLocale = when {
            language == SpeechLanguage.DARIJA && packState is OfflinePackState.Installed ->
                packState.activeLocale
            language == SpeechLanguage.DARIJA -> arabicVariantOverride
            packState is OfflinePackState.Installed -> packState.activeLocale
            else -> language.code
        }
        _lastResolvedLocale.value = requestedLocale

        val canUseOnDevice = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            SpeechRecognizer.isOnDeviceRecognitionAvailable(appContext)

        try {
            recognizer = if (preferOffline && canUseOnDevice) {
                usingOnDeviceRecognizer = true
                SpeechRecognizer.createOnDeviceSpeechRecognizer(appContext)
            } else {
                usingOnDeviceRecognizer = false
                SpeechRecognizer.createSpeechRecognizer(appContext)
            }
            _usingOnDeviceEngine.value = usingOnDeviceRecognizer
        } catch (e: Exception) {
            _errorMessage.value = "Speech recognizer could not start: ${e.localizedMessage ?: "unknown error"}"
            onEnded()
            return
        }

        recognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _isListening.value = true
                _errorMessage.value = null
            }

            override fun onBeginningOfSpeech() {
                _isListening.value = true
            }

            override fun onRmsChanged(rmsdB: Float) {
                val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                _rmsLevel.value = normalized
            }

            override fun onBufferReceived(buffer: ByteArray?) = Unit

            override fun onEndOfSpeech() {
                _rmsLevel.value = 0f
            }

            override fun onError(error: Int) {
                _isListening.value = false
                _rmsLevel.value = 0f
                if (error != SpeechRecognizer.ERROR_NO_MATCH || usingOnDeviceRecognizer) {
                    _errorMessage.value = mapSpeechError(error, language, requestedLocale)
                }
                onEnded()
            }

            override fun onResults(results: Bundle?) {
                _isListening.value = false
                _rmsLevel.value = 0f
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                if (matches.isNotEmpty()) {
                    onResult(
                        RecognitionOutput(
                            primaryText = matches.first().trim(),
                            alternatives = matches.drop(1).map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
                            isPartial = false
                        )
                    )
                }
                onEnded()
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                val text = matches.firstOrNull()?.trim().orEmpty()
                if (text.isNotEmpty()) {
                    onResult(
                        RecognitionOutput(
                            primaryText = text,
                            alternatives = emptyList(),
                            isPartial = true
                        )
                    )
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, requestedLocale)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, requestedLocale)
            if (lockLanguageStrictly) {
                putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, requestedLocale)
            }
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, preferOffline)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2200L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1600L)
        }

        try {
            _isListening.value = true
            recognizer?.startListening(intent)
        } catch (e: Exception) {
            _isListening.value = false
            _errorMessage.value = "Could not open microphone: ${e.localizedMessage ?: "try again"}"
            onEnded()
        }
    }

    fun stopListening() {
        try {
            recognizer?.stopListening()
            recognizer?.cancel()
            recognizer?.destroy()
        } catch (_: Exception) {
        } finally {
            recognizer = null
            _isListening.value = false
            _rmsLevel.value = 0f
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun release() {
        stopListening()
    }

    private fun updatePackState(language: SpeechLanguage, state: OfflinePackState) {
        _packStatuses.value = _packStatuses.value.toMutableMap().apply {
            put(language, state)
        }
    }

    private fun mapSpeechError(error: Int, language: SpeechLanguage, locale: String): String =
        when (error) {
            SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED ->
                "${language.label} ($locale) isn't supported offline yet. Try downloading its pack or switching Arabic variant."
            SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ->
                "${language.label} ($locale) offline pack isn't downloaded yet. Tap Language Packs to fetch it."
            SpeechRecognizer.ERROR_NO_MATCH ->
                "Didn't catch that clearly. Speak a bit closer to the mic and try again."
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                "No speech heard. Tap the mic when you're ready to talk."
            SpeechRecognizer.ERROR_AUDIO ->
                "Audio capture hiccup. Make sure no other app is using the microphone."
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                "Microphone permission is required for speech-to-text."
            SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                "Offline pack missing for $locale. Download it in Language Packs to stay 100% offline."
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
                "Speech engine is busy right now. Wait a moment and tap again."
            else ->
                "Speech recognizer paused (code $error). Try again or check Language Packs."
        }
}

/**
 * Pure local (offline) transcript formatter for cleaner English, French, and Moroccan Darija text.
 */
object LocalTranscriptPolisher {
    fun polish(raw: String, language: SpeechLanguage): String {
        val cleaned = raw
            .replace(Regex("\\s+"), " ")
            .trim()
        if (cleaned.isEmpty()) return ""

        return when (language) {
            SpeechLanguage.DARIJA -> {
                cleaned
                    .replace(" ,", "،")
                    .replace(",", "،")
                    .replace(" ?", "؟")
                    .replace("?", "؟")
                    .replace(Regex("\\s+([،؟.!:])"), "$1")
            }
            SpeechLanguage.FRENCH -> {
                val capped = cleaned.replaceFirstChar { it.uppercaseChar() }
                capped
                    .replace(Regex("\\s+([,.])"), "$1")
                    .replace(Regex("(?<!\\s)([?!:;])"), " $1")
            }
            SpeechLanguage.ENGLISH -> {
                val capped = cleaned.replaceFirstChar { it.uppercaseChar() }
                capped.replace(Regex("\\s+([,.?!:;])"), "$1")
            }
        }
    }
}
