package com.example.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.SpeechLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * Activates the device's built-in Text-to-Speech (TTS) engine for offline read-aloud
 * in English, French, and Arabic (Moroccan Darija with Arabic fallback).
 */
class OfflineVoiceReader(context: Context) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var initialized = false
    private var pendingText: String? = null
    private var pendingLanguage: SpeechLanguage = SpeechLanguage.ENGLISH

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            initialized = true
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                }

                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    _isSpeaking.value = false
                }
            })
            pendingText?.let { text ->
                pendingText = null
                speakNow(text, pendingLanguage)
            }
        } else {
            initialized = false
            _isSpeaking.value = false
        }
    }

    fun speak(text: String, language: SpeechLanguage) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        if (tts == null) {
            pendingText = trimmed
            pendingLanguage = language
            tts = TextToSpeech(appContext, this)
            return
        }
        if (!initialized) {
            pendingText = trimmed
            pendingLanguage = language
            return
        }
        speakNow(trimmed, language)
    }

    private fun speakNow(text: String, language: SpeechLanguage) {
        val engine = tts ?: return
        val candidates = when (language) {
            SpeechLanguage.ENGLISH -> listOf(Locale.US, Locale.UK, Locale.ENGLISH)
            SpeechLanguage.FRENCH -> listOf(Locale.FRANCE, Locale.CANADA_FRENCH, Locale.FRENCH)
            SpeechLanguage.DARIJA -> listOf(Locale("ar", "MA"), Locale("ar", "SA"), Locale("ar"))
        }
        for (locale in candidates) {
            val res = engine.isLanguageAvailable(locale)
            if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.language = locale
                break
            }
        }
        engine.setSpeechRate(0.95f)
        _isSpeaking.value = true
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "wiwi_tts_${System.currentTimeMillis()}")
    }

    fun stop() {
        runCatching { tts?.stop() }
        _isSpeaking.value = false
    }

    fun release() {
        stop()
        runCatching { tts?.shutdown() }
        tts = null
        initialized = false
    }
}
