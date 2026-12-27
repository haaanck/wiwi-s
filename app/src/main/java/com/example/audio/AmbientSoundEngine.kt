package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Process
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Random
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh

enum class AmbientLayer(
    val id: String,
    val title: String,
    val subtitle: String
) {
    RAIN("rain", "Gentle Rain", "Warm shower & soft drops"),
    WIND("wind", "Forest Wind", "Soft canopy breeze"),
    STREAM("stream", "Warm Stream", "Quiet rippling brook"),
    FIRE("fire", "Cozy Hearth", "Low rumble & ember crackle"),
    CRICKETS("crickets", "Night Crickets", "Calm twilight chorus"),
    BROWN("brown", "Brown Noise", "Deep velvet focus blanket")
}

data class AmbientPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val levels: Map<AmbientLayer, Float>
) {
    companion object {
        val ALL = listOf(
            AmbientPreset(
                id = "rainy_tea",
                title = "Rainy Tea",
                subtitle = "Rain & hearth",
                levels = mapOf(
                    AmbientLayer.RAIN to 0.68f,
                    AmbientLayer.FIRE to 0.34f
                )
            ),
            AmbientPreset(
                id = "forest_walk",
                title = "Forest Walk",
                subtitle = "Wind & brook",
                levels = mapOf(
                    AmbientLayer.WIND to 0.62f,
                    AmbientLayer.STREAM to 0.44f
                )
            ),
            AmbientPreset(
                id = "deep_focus",
                title = "Deep Focus",
                subtitle = "Velvet & rain",
                levels = mapOf(
                    AmbientLayer.BROWN to 0.56f,
                    AmbientLayer.RAIN to 0.28f
                )
            ),
            AmbientPreset(
                id = "quiet_night",
                title = "Quiet Night",
                subtitle = "Crickets & breeze",
                levels = mapOf(
                    AmbientLayer.CRICKETS to 0.42f,
                    AmbientLayer.WIND to 0.26f
                )
            )
        )
    }
}

data class AmbientSoundState(
    val isPlaying: Boolean = false,
    val masterVolume: Float = 0.78f,
    val levels: Map<AmbientLayer, Float> = mapOf(
        AmbientLayer.RAIN to 0.65f,
        AmbientLayer.WIND to 0.0f,
        AmbientLayer.STREAM to 0.0f,
        AmbientLayer.FIRE to 0.0f,
        AmbientLayer.CRICKETS to 0.0f,
        AmbientLayer.BROWN to 0.0f
    ),
    val activePresetId: String? = null,
    val timerMinutesTotal: Int = 0, // 0 = continuous
    val timerSecondsRemaining: Int = 0
) {
    val activeCount: Int get() = levels.values.count { it > 0.01f }
    val activeSummary: String
        get() {
            val activeNames = AmbientLayer.entries
                .filter { (levels[it] ?: 0f) > 0.01f }
                .map { it.title }
            return when {
                activeNames.isEmpty() -> "Pick a sound layer"
                activeNames.size <= 2 -> activeNames.joinToString(" + ")
                else -> "${activeNames.first()} + ${activeNames.size - 1} more"
            }
        }
}

/**
 * 100% offline real-time procedural ambient sound mixer using Android AudioTrack.
 * Generates rain, forest wind, stream, cozy hearth, night crickets, and brown noise
 * directly in memory with zero audio asset downloads, network calls, or permissions.
 */
class AmbientSoundEngine {

    companion object {
        private const val SAMPLE_RATE = 22050
        private const val CHUNK_SAMPLES = 1024
    }

    private val _state = MutableStateFlow(AmbientSoundState())
    val state: StateFlow<AmbientSoundState> = _state.asStateFlow()

    @Volatile private var running = false
    @Volatile private var fadeTarget = 0f
    @Volatile private var masterGain = 0.78f
    @Volatile private var rainGain = 0.65f
    @Volatile private var windGain = 0f
    @Volatile private var streamGain = 0f
    @Volatile private var fireGain = 0f
    @Volatile private var cricketsGain = 0f
    @Volatile private var brownGain = 0f
    @Volatile private var externalFadeMultiplier = 1f

    private var workerThread: Thread? = null

    fun setLayerVolume(layer: AmbientLayer, volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        setVolatileGain(layer, clamped)
        _state.update { current ->
            val nextLevels = current.levels.toMutableMap().apply { put(layer, clamped) }
            current.copy(levels = nextLevels, activePresetId = null)
        }
    }

    fun toggleLayer(layer: AmbientLayer) {
        val currentVol = _state.value.levels[layer] ?: 0f
        if (currentVol > 0.01f) {
            setLayerVolume(layer, 0f)
        } else {
            val defaultVol = when (layer) {
                AmbientLayer.RAIN -> 0.62f
                AmbientLayer.WIND -> 0.56f
                AmbientLayer.STREAM -> 0.50f
                AmbientLayer.FIRE -> 0.48f
                AmbientLayer.CRICKETS -> 0.36f
                AmbientLayer.BROWN -> 0.52f
            }
            setLayerVolume(layer, defaultVol)
            if (!_state.value.isPlaying) start()
        }
    }

    fun setMasterVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        masterGain = clamped
        _state.update { it.copy(masterVolume = clamped) }
    }

    fun applyPreset(preset: AmbientPreset, autoPlay: Boolean = true) {
        val next = AmbientLayer.entries.associateWith { preset.levels[it] ?: 0f }
        next.forEach { (layer, vol) -> setVolatileGain(layer, vol) }
        _state.update { it.copy(levels = next, activePresetId = preset.id) }
        if (autoPlay && !_state.value.isPlaying) {
            start()
        }
    }

    fun clearAllLayers() {
        AmbientLayer.entries.forEach { setVolatileGain(it, 0f) }
        _state.update { current ->
            current.copy(
                levels = AmbientLayer.entries.associateWith { 0f },
                activePresetId = null
            )
        }
        stop()
    }

    fun togglePlayPause() {
        if (_state.value.isPlaying) {
            stop()
        } else {
            if (_state.value.activeCount == 0) {
                // Default gracefully to gentle rain if nothing is selected
                setLayerVolume(AmbientLayer.RAIN, 0.65f)
            }
            start()
        }
    }

    fun setSleepTimerMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(0, 180)
        _state.update {
            it.copy(
                timerMinutesTotal = clamped,
                timerSecondsRemaining = clamped * 60
            )
        }
        externalFadeMultiplier = 1f
    }

    /** Called every second by ViewModel when a sleep timer is active. Returns true if finished. */
    fun tickTimerSecond(): Boolean {
        val cur = _state.value
        if (!cur.isPlaying || cur.timerMinutesTotal <= 0) return false
        val next = (cur.timerSecondsRemaining - 1).coerceAtLeast(0)
        if (next <= 8) {
            externalFadeMultiplier = (next / 8f).coerceIn(0f, 1f)
        } else {
            externalFadeMultiplier = 1f
        }
        _state.update { it.copy(timerSecondsRemaining = next) }
        if (next == 0) {
            stop()
            _state.update {
                it.copy(
                    timerMinutesTotal = 0,
                    timerSecondsRemaining = 0
                )
            }
            externalFadeMultiplier = 1f
            return true
        }
        return false
    }

    fun start() {
        if (running) {
            fadeTarget = 1f
            externalFadeMultiplier = 1f
            _state.update { it.copy(isPlaying = true) }
            return
        }
        running = true
        fadeTarget = 1f
        externalFadeMultiplier = 1f
        _state.update { it.copy(isPlaying = true) }

        workerThread = Thread({
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
            runSynthesisLoop()
        }, "wiwi_ambient_synth").apply {
            isDaemon = true
            start()
        }
    }

    fun stop() {
        fadeTarget = 0f
        _state.update { it.copy(isPlaying = false) }
        // Let the synthesis loop ramp down smoothly, then exit
    }

    fun release() {
        fadeTarget = 0f
        running = false
        workerThread?.interrupt()
        workerThread = null
        _state.update { it.copy(isPlaying = false) }
    }

    private fun setVolatileGain(layer: AmbientLayer, value: Float) {
        when (layer) {
            AmbientLayer.RAIN -> rainGain = value
            AmbientLayer.WIND -> windGain = value
            AmbientLayer.STREAM -> streamGain = value
            AmbientLayer.FIRE -> fireGain = value
            AmbientLayer.CRICKETS -> cricketsGain = value
            AmbientLayer.BROWN -> brownGain = value
        }
    }

    private fun runSynthesisLoop() {
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(CHUNK_SAMPLES * 4)

        val track = try {
            AudioTrack(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build(),
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
                minBuf,
                AudioTrack.MODE_STREAM,
                AudioManager.AUDIO_SESSION_ID_GENERATE
            )
        } catch (_: Exception) {
            running = false
            _state.update { it.copy(isPlaying = false) }
            return
        }

        val rng = Random()
        val pcm = ShortArray(CHUNK_SAMPLES)

        // Filter state variables for organic noise shaping
        // Rain pink noise (Paul Kellet approximation)
        var rB0 = 0.0; var rB1 = 0.0; var rB2 = 0.0; var rLp = 0.0
        var dropAmp = 0.0; var dropPhase = 0.0; var dropFreq = 1800.0

        // Forest wind (dual LFO sweeping 2-pole resonant-like lowpass/bandpass)
        var wLp1 = 0.0; var wLp2 = 0.0; var wHp = 0.0
        var wPhaseA = 0.0; var wPhaseB = 1.4

        // Stream brook (pink-ish + bubbling modulation)
        var sLp1 = 0.0; var sLp2 = 0.0; var sBubbleLp = 0.0
        var sPhaseA = 0.0; var sPhaseB = 0.8

        // Cozy hearth (deep brown rumble + wood crackle pops)
        var fBrown = 0.0; var fPop = 0.0; var fPopFreq = 0.0; var fPopPhase = 0.0
        var fRumblePhase = 0.0

        // Night crickets (soft periodic twin-pulse chirps)
        var cPhaseMain = 0.0; var cCycle = 0.0; var cAirLp = 0.0
        var cChirping = false; var cChirpTimer = 0.0; var cChirpCooldown = 1.2
        var cBaseFreq = 4150.0

        // Pure brown noise
        var pureBrown = 0.0; var pureBrownLp = 0.0

        // Smooth envelope gain
        var currentFade = 0.0
        var sRain = rainGain.toDouble()
        var sWind = windGain.toDouble()
        var sStream = streamGain.toDouble()
        var sFire = fireGain.toDouble()
        var sCrickets = cricketsGain.toDouble()
        var sBrown = brownGain.toDouble()
        var sMaster = masterGain.toDouble()

        val twoPi = 2.0 * PI
        val invSr = 1.0 / SAMPLE_RATE

        try {
            track.play()
            while (running) {
                val targetFade = fadeTarget.toDouble() * externalFadeMultiplier.toDouble()
                val fadeRate = if (targetFade > currentFade) 0.00045 else 0.00065

                for (i in 0 until CHUNK_SAMPLES) {
                    // Smooth all gains sample-by-sample so slider moves never zipper/click
                    currentFade += (targetFade - currentFade) * fadeRate
                    sRain += (rainGain - sRain) * 0.001
                    sWind += (windGain - sWind) * 0.001
                    sStream += (streamGain - sStream) * 0.001
                    sFire += (fireGain - sFire) * 0.001
                    sCrickets += (cricketsGain - sCrickets) * 0.001
                    sBrown += (brownGain - sBrown) * 0.001
                    sMaster += (masterGain - sMaster) * 0.001

                    var mix = 0.0

                    // 1. GENTLE RAIN
                    if (sRain > 0.002) {
                        val white = rng.nextDouble() * 2.0 - 1.0
                        rB0 = 0.99765 * rB0 + white * 0.0990460
                        rB1 = 0.96300 * rB1 + white * 0.2965164
                        rB2 = 0.57000 * rB2 + white * 1.0526913
                        val pink = (rB0 + rB1 + rB2 + white * 0.1848) * 0.18
                        rLp += (pink - rLp) * 0.32
                        val rainSwell = 0.86 + 0.14 * sin(wPhaseA * 0.7)

                        // Occasional delicate raindrop plink
                        if (dropAmp < 0.001 && rng.nextDouble() < 0.00085) {
                            dropAmp = 0.12 + rng.nextDouble() * 0.14
                            dropFreq = 1100.0 + rng.nextDouble() * 1700.0
                            dropPhase = 0.0
                        }
                        var drop = 0.0
                        if (dropAmp > 0.001) {
                            dropPhase += twoPi * dropFreq * invSr
                            drop = sin(dropPhase) * dropAmp
                            dropAmp *= 0.991
                        }
                        mix += (rLp * rainSwell * 0.72 + drop * 0.38) * sRain
                    }

                    // 2. FOREST WIND
                    if (sWind > 0.002) {
                        wPhaseA += twoPi * 0.075 * invSr
                        wPhaseB += twoPi * 0.031 * invSr
                        val lfo = 0.5 + 0.32 * sin(wPhaseA) + 0.18 * sin(wPhaseB)
                        val white = rng.nextDouble() * 2.0 - 1.0
                        val cutoff = 0.015 + lfo * 0.068
                        wLp1 += (white - wLp1) * cutoff
                        wLp2 += (wLp1 - wLp2) * (cutoff * 1.15)
                        wHp += (wLp2 - wHp) * 0.004
                        val breeze = (wLp2 - wHp) * (1.2 + lfo * 1.35)
                        mix += breeze * 0.62 * sWind
                    }

                    // 3. WARM STREAM
                    if (sStream > 0.002) {
                        sPhaseA += twoPi * 0.38 * invSr
                        sPhaseB += twoPi * 1.15 * invSr
                        val white = rng.nextDouble() * 2.0 - 1.0
                        val babble = 0.68 + 0.22 * sin(sPhaseA) + 0.10 * cos(sPhaseB)
                        sLp1 += (white - sLp1) * (0.08 + 0.05 * babble)
                        sLp2 += (sLp1 - sLp2) * 0.26
                        sBubbleLp += (sLp2 - sBubbleLp) * 0.018
                        val ripple = (sLp2 - sBubbleLp * 0.65) * babble
                        mix += ripple * 0.85 * sStream
                    }

                    // 4. COZY HEARTH / FIREPLACE
                    if (sFire > 0.002) {
                        fRumblePhase += twoPi * 0.19 * invSr
                        val white = rng.nextDouble() * 2.0 - 1.0
                        fBrown = (fBrown + white * 0.035) * 0.992
                        val rumble = fBrown * (2.6 + 0.6 * sin(fRumblePhase))

                        if (fPop < 0.001 && rng.nextDouble() < 0.00055) {
                            fPop = 0.25 + rng.nextDouble() * 0.45
                            fPopFreq = 900.0 + rng.nextDouble() * 2200.0
                            fPopPhase = 0.0
                        }
                        var crackle = 0.0
                        if (fPop > 0.001) {
                            fPopPhase += twoPi * fPopFreq * invSr
                            crackle = (sin(fPopPhase) + white * 0.35) * fPop
                            fPop *= 0.968
                        }
                        mix += (rumble * 0.68 + crackle * 0.28) * sFire
                    }

                    // 5. NIGHT CRICKETS
                    if (sCrickets > 0.002) {
                        val white = rng.nextDouble() * 2.0 - 1.0
                        cAirLp += (white - cAirLp) * 0.03
                        var chirpSample = 0.0
                        if (!cChirping) {
                            cChirpCooldown -= invSr
                            if (cChirpCooldown <= 0.0) {
                                cChirping = true
                                cChirpTimer = 0.42 + rng.nextDouble() * 0.22
                                cBaseFreq = 3950.0 + rng.nextDouble() * 380.0
                                cCycle = 0.0
                            }
                        } else {
                            cChirpTimer -= invSr
                            cCycle += invSr
                            // 3 soft pulses inside each chirp
                            val pulseEnv = ((sin(twoPi * 11.5 * cCycle) + 1.0) * 0.5)
                            val win = sin(PI * (cCycle / 0.55).coerceIn(0.0, 1.0))
                            val env = exp(-0.0) * pulseEnv * pulseEnv * win
                            cPhaseMain += twoPi * cBaseFreq * invSr
                            chirpSample = (sin(cPhaseMain) * 0.72 + sin(cPhaseMain * 1.12) * 0.28) * env * 0.11
                            if (cChirpTimer <= 0.0) {
                                cChirping = false
                                cChirpCooldown = 0.75 + rng.nextDouble() * 1.45
                            }
                        }
                        mix += (cAirLp * 0.18 + chirpSample) * sCrickets
                    }

                    // 6. SOFT BROWN NOISE
                    if (sBrown > 0.002) {
                        val white = rng.nextDouble() * 2.0 - 1.0
                        pureBrown = (pureBrown + white * 0.032) * 0.996
                        pureBrownLp += (pureBrown - pureBrownLp) * 0.20
                        mix += pureBrownLp * 2.9 * sBrown
                    }

                    // Soft warm saturation to prevent clipping when multiple layers play loudly
                    val out = tanh(mix * 0.85) * sMaster * currentFade
                    val sample = (out * 30000.0).toInt().coerceIn(-32767, 32767)
                    pcm[i] = sample.toShort()
                }

                track.write(pcm, 0, CHUNK_SAMPLES)

                if (fadeTarget == 0f && currentFade < 0.002) {
                    running = false
                }
            }
        } catch (_: InterruptedException) {
            // Normal stop on release
        } catch (_: Exception) {
            _state.update { it.copy(isPlaying = false) }
        } finally {
            running = false
            runCatching { track.pause() }
            runCatching { track.flush() }
            runCatching { track.release() }
        }
    }
}
