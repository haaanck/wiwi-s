package com.example.speech

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.provider.Settings
import android.speech.RecognitionListener
import android.speech.RecognitionService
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
    private var activePfd: ParcelFileDescriptor? = null
    private var usingOnDeviceRecognizer: Boolean = false

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _rmsLevel = MutableStateFlow(0f)
    val rmsLevel: StateFlow<Float> = _rmsLevel.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _packStatuses = MutableStateFlow<Map<SpeechLanguage, OfflinePackState>>(
        SpeechLanguage.entries.associateWith { OfflinePackState.Installed(it.code, isFallback = false) }
    )
    val packStatuses: StateFlow<Map<SpeechLanguage, OfflinePackState>> = _packStatuses.asStateFlow()

    private val _usingOnDeviceEngine = MutableStateFlow(false)
    val usingOnDeviceEngine: StateFlow<Boolean> = _usingOnDeviceEngine.asStateFlow()

    private val _lastResolvedLocale = MutableStateFlow<String?>(null)
    val lastResolvedLocale: StateFlow<String?> = _lastResolvedLocale.asStateFlow()

    private val _activeEngineName = MutableStateFlow("Device voice engine")
    val activeEngineName: StateFlow<String> = _activeEngineName.asStateFlow()

    private var didFallbackThisSession = false

    init {
        refreshDetectedEngineName()
    }

    private fun refreshDetectedEngineName() {
        val label = runCatching {
            val pm = appContext.packageManager
            val query = Intent(RecognitionService.SERVICE_INTERFACE)
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentServices(query, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentServices(query, 0)
            }
            resolved.firstOrNull()?.loadLabel(pm)?.toString()
        }.getOrNull()
        if (!label.isNullOrBlank()) {
            _activeEngineName.value = label
        }
    }

    fun buildSystemVoiceIntent(
        language: SpeechLanguage,
        arabicVariantOverride: String,
        preferOffline: Boolean,
        lockLanguageStrictly: Boolean
    ): Intent {
        val requestedLocale = if (language == SpeechLanguage.DARIJA) arabicVariantOverride else language.code
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, requestedLocale)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, requestedLocale)
            if (lockLanguageStrictly) {
                putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, requestedLocale)
            }
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, preferOffline)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "Speak in ${language.nativeLabel}…"
            )
        }
    }

    fun isRecognizerAvailable(): Boolean {
        val standard = SpeechRecognizer.isRecognitionAvailable(appContext)
        val onDevice = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            SpeechRecognizer.isOnDeviceRecognitionAvailable(appContext)
        } else {
            false
        }
        return standard || onDevice
    }

    /**
     * Checks which languages are already built in on the device without forcing downloads.
     */
    fun checkAllLanguagePacks(arabicPreferredVariant: String = "ar-MA") {
        refreshDetectedEngineName()
        if (!isRecognizerAvailable()) {
            _packStatuses.value = SpeechLanguage.entries.associateWith {
                OfflinePackState.Unavailable("No built-in speech service found on this device.")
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
                                    exactInstalled != null -> OfflinePackState.Installed(exactInstalled, false)
                                    fallbackInstalled != null -> OfflinePackState.Installed(fallbackInstalled, true)
                                    isPending -> OfflinePackState.PendingDownload
                                    downloadable != null -> OfflinePackState.Installed(
                                        activeLocale = targetLocale,
                                        isFallback = true
                                    )
                                    else -> OfflinePackState.Installed(
                                        activeLocale = targetLocale,
                                        isFallback = true
                                    )
                                }
                                updatePackState(lang, resolvedState)
                                checker.destroy()
                            }

                            override fun onError(error: Int) {
                                updatePackState(
                                    lang,
                                    OfflinePackState.Installed(targetLocale, isFallback = true)
                                )
                                checker.destroy()
                            }
                        }
                    )
                } catch (_: Exception) {
                    updatePackState(lang, OfflinePackState.Installed(targetLocale, isFallback = true))
                }
            }
        } else {
            _usingOnDeviceEngine.value = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                SpeechRecognizer.isOnDeviceRecognitionAvailable(appContext)
            _packStatuses.value = SpeechLanguage.entries.associateWith { lang ->
                val target = if (lang == SpeechLanguage.DARIJA) arabicPreferredVariant else lang.code
                OfflinePackState.Installed(activeLocale = target, isFallback = false)
            }
        }
    }

    fun triggerPackDownload(language: SpeechLanguage, arabicPreferredVariant: String = "ar-MA"): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return openVoiceSettings()
        }
        val localeToGet = if (language == SpeechLanguage.DARIJA) arabicPreferredVariant else language.code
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
        didFallbackThisSession = false
        startRecognitionInternal(
            language = language,
            arabicVariantOverride = arabicVariantOverride,
            preferOffline = preferOffline,
            lockLanguageStrictly = lockLanguageStrictly,
            audioFileUri = null,
            forceSystemEngine = false,
            onResult = onResult,
            onEnded = onEnded
        )
    }

    /**
     * Attempts direct built-in file transcription on Android 13+ using EXTRA_AUDIO_SOURCE.
     * Falls back cleanly with a helpful error if the device recognizer doesn't support the format.
     */
    fun transcribeAudioFileDirect(
        uri: Uri,
        language: SpeechLanguage,
        arabicVariantOverride: String,
        preferOffline: Boolean,
        lockLanguageStrictly: Boolean,
        onResult: (RecognitionOutput) -> Unit,
        onEnded: () -> Unit
    ): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            _errorMessage.value =
                "Direct file parsing needs Android 13+. Tap Play & Listen to transcribe this audio live through your mic."
            return false
        }
        return startRecognitionInternal(
            language = language,
            arabicVariantOverride = arabicVariantOverride,
            preferOffline = preferOffline,
            lockLanguageStrictly = lockLanguageStrictly,
            audioFileUri = uri,
            forceSystemEngine = false,
            onResult = onResult,
            onEnded = onEnded
        )
    }

    private fun startRecognitionInternal(
        language: SpeechLanguage,
        arabicVariantOverride: String,
        preferOffline: Boolean,
        lockLanguageStrictly: Boolean,
        audioFileUri: Uri?,
        forceSystemEngine: Boolean,
        onResult: (RecognitionOutput) -> Unit,
        onEnded: () -> Unit
    ): Boolean {
        stopListening()
        _errorMessage.value = null

        val packState = _packStatuses.value[language]
        val requestedLocale = when {
            language == SpeechLanguage.DARIJA -> arabicVariantOverride
            packState is OfflinePackState.Installed -> packState.activeLocale
            else -> language.code
        }
        _lastResolvedLocale.value = requestedLocale

        val canUseOnDevice = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            SpeechRecognizer.isOnDeviceRecognitionAvailable(appContext)

        try {
            recognizer = if (!forceSystemEngine && preferOffline && canUseOnDevice) {
                usingOnDeviceRecognizer = true
                SpeechRecognizer.createOnDeviceSpeechRecognizer(appContext)
            } else {
                usingOnDeviceRecognizer = false
                SpeechRecognizer.createSpeechRecognizer(appContext)
            }
            _usingOnDeviceEngine.value = usingOnDeviceRecognizer
        } catch (e: Exception) {
            if (!forceSystemEngine && SpeechRecognizer.isRecognitionAvailable(appContext)) {
                didFallbackThisSession = true
                return startRecognitionInternal(
                    language = language,
                    arabicVariantOverride = arabicVariantOverride,
                    preferOffline = preferOffline,
                    lockLanguageStrictly = lockLanguageStrictly,
                    audioFileUri = audioFileUri,
                    forceSystemEngine = true,
                    onResult = onResult,
                    onEnded = onEnded
                )
            }
            _errorMessage.value = "Built-in speech recognizer could not start. Tap \"Device Voice\" below to launch Android's voice engine directly."
            onEnded()
            return false
        }

        val pfd: ParcelFileDescriptor? = if (audioFileUri != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                appContext.contentResolver.openFileDescriptor(audioFileUri, "r")
            } catch (_: Exception) {
                _errorMessage.value = "Could not read audio file directly. Try Play & Listen instead."
                stopListening()
                onEnded()
                return false
            }
        } else null
        activePfd = pfd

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
                closeActivePfd()
                val isFileMode = audioFileUri != null

                // Automatically fall back to the device's built-in system SpeechRecognizer
                // if the strict on-device instance isn't initialized for this locale yet.
                val shouldFallbackToSystem = !isFileMode &&
                    usingOnDeviceRecognizer &&
                    !didFallbackThisSession &&
                    SpeechRecognizer.isRecognitionAvailable(appContext) &&
                    (error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ||
                        error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED ||
                        error == SpeechRecognizer.ERROR_CLIENT ||
                        error == SpeechRecognizer.ERROR_SERVER)

                if (shouldFallbackToSystem) {
                    didFallbackThisSession = true
                    startRecognitionInternal(
                        language = language,
                        arabicVariantOverride = arabicVariantOverride,
                        preferOffline = preferOffline,
                        lockLanguageStrictly = false,
                        audioFileUri = null,
                        forceSystemEngine = true,
                        onResult = onResult,
                        onEnded = onEnded
                    )
                    return
                }

                _errorMessage.value = if (isFileMode) {
                    "This device's built-in engine couldn't decode that file directly (code $error). Use Play & Listen to transcribe it hands-free as it plays."
                } else {
                    mapSpeechError(error, language, requestedLocale)
                }
                onEnded()
            }

            override fun onResults(results: Bundle?) {
                _isListening.value = false
                _rmsLevel.value = 0f
                closeActivePfd()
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
            if (pfd != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE, pfd)
                putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_CHANNEL_COUNT, 1)
                putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_SAMPLING_RATE, 16000)
            }
        }

        return try {
            _isListening.value = true
            recognizer?.startListening(intent)
            true
        } catch (e: Exception) {
            closeActivePfd()
            _isListening.value = false
            _errorMessage.value = "Could not start recognizer: ${e.localizedMessage ?: "try again"}"
            onEnded()
            false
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
            closeActivePfd()
            _isListening.value = false
            _rmsLevel.value = 0f
        }
    }

    private fun closeActivePfd() {
        try {
            activePfd?.close()
        } catch (_: Exception) {
        } finally {
            activePfd = null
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
                "${language.label} ($locale) isn't built into your device's voice engine yet. Try switching Arabic variant or using Voice Input Settings."
            SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ->
                "${language.label} ($locale) needs your device's built-in voice pack enabled once."
            SpeechRecognizer.ERROR_NO_MATCH ->
                "Didn't catch that clearly. Speak a bit closer to the mic and try again."
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                "No speech heard. Tap the mic when you're ready to talk."
            SpeechRecognizer.ERROR_AUDIO ->
                "Audio capture hiccup. Make sure no other app is using the microphone."
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                "Microphone permission is required for speech-to-text."
            SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                "Built-in voice engine needed for $locale when offline. Try another variant in Settings."
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
                "Speech engine is busy right now. Wait a moment and tap again."
            else ->
                "Speech recognizer paused (code $error). Try again."
        }
}

/**
 * Pure local (offline) transcript formatter and built-in Moroccan Darija Arabizi -> Arabic helper.
 */
object LocalTranscriptPolisher {

    private val darijaDictionary = mapOf(
        "salam" to "سلام",
        "slm" to "سلام",
        "labas" to "لاباس",
        "lbas" to "لاباس",
        "3lik" to "عليك",
        "alik" to "عليك",
        "kifach" to "كيفاش",
        "bghit" to "بغيت",
        "brit" to "بغيت",
        "bghina" to "بغينا",
        "chokran" to "شكراً",
        "shokran" to "شكراً",
        "bzaf" to "بزاف",
        "bezzaf" to "بزاف",
        "mzyan" to "مزيان",
        "mezian" to "مزيان",
        "wakha" to "واخا",
        "wa5a" to "واخا",
        "inchaallah" to "إن شاء الله",
        "inshallah" to "إن شاء الله",
        "hamdoulillah" to "الحمد لله",
        "hamdullah" to "الحمد لله",
        "fin" to "فين",
        "feen" to "فين",
        "chno" to "شنو",
        "achno" to "أشنو",
        "daba" to "دابا",
        "ghda" to "غدا",
        "lyoum" to "اليوم",
        "lbarah" to "البارح",
        "dar" to "الدار",
        "lmaa" to "الما",
        "lma" to "الما",
        "atay" to "أتاي",
        "khobz" to "الخبز",
        "safar" to "السفر",
        "allah" to "الله",
        "y3tik" to "يعطيك",
        "saha" to "الصحة",
        "bsaha" to "بالصحة",
        "merhba" to "مرحبا",
        "marhba" to "مرحبا",
        "bsslama" to "بالسلامة",
        "bslama" to "بالسلامة",
        "ana" to "أنا",
        "nta" to "نتا",
        "nti" to "نتي",
        "homa" to "هوما",
        "hna" to "حنا",
        "machi" to "ماشي",
        "ma3lich" to "ماعليش",
        "smahli" to "سمحلي",
        "afak" to "عافاك",
        "3afak" to "عافاك",
        "zwin" to "زوين",
        "zwina" to "زوينة",
        "kbir" to "كبير",
        "sghir" to "صغير",
        "kidayr" to "كيداير",
        "kidayra" to "كيدايرة",
        "wash" to "واش",
        "wach" to "واش",
        "blati" to "بلاتي",
        "sbah" to "صباح",
        "lkhir" to "الخير",
        "masa" to "مساء",
        "tsbah" to "تصبح",
        "koulchi" to "كلشي",
        "kolchi" to "كلشي",
        "haja" to "حاجة",
        "dima" to "ديما",
        "chwiya" to "شوية",
        "shwiya" to "شوية",
        "bzzaf" to "بزاف",
        "n3as" to "نعاس",
        "naas" to "نعاس",
        "fayq" to "فايق",
        "fayqa" to "فايقة",
        "ghzal" to "غزال",
        "ghzala" to "غزالة"
    )

    fun convertArabiziToArabic(input: String): String {
        if (input.isBlank()) return ""
        return input.split(Regex("(\\s+)")).joinToString(" ") { token ->
            val stripped = token.lowercase().trim(',', '.', '?', '!', ':', ';')
            darijaDictionary[stripped] ?: token
        }
    }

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
            else -> {
                val capped = cleaned.replaceFirstChar { it.uppercaseChar() }
                capped.replace(Regex("\\s+([,.?!:;])"), "$1")
            }
        }
    }
}
