package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight real-time procedural audio synthesizer for the MK-IV Emergency Radio.
 * Generates tuning static, heterodyne carrier whistle, Morse beacon pulses, crank clicks,
 * and low acoustic heartbeat tension safely via AudioTrack.
 */
class RadioAudioEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var audioTrack: AudioTrack? = null
    private var synthJob: Job? = null

    @Volatile
    private var enabled = true

    @Volatile
    private var activePlayback = false

    @Volatile
    private var muted = false

    @Volatile
    private var signalStrength = 0f

    @Volatile
    private var isMorseBeacon = false

    @Volatile
    private var isThreatActive = false

    @Volatile
    private var crankBurst = 0f

    @Volatile
    private var clickBurst = 0f

    fun start() {
        if (synthJob != null) return
        activePlayback = true
        synthJob = scope.launch {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                    .also { it.play() }
            }.getOrNull() ?: return@launch

            audioTrack = track
            val chunk = ShortArray(1024)
            var lastNoise = 0f
            var carrierPhase = 0.0
            var morsePhase = 0.0
            var crankPhase = 0.0
            var threatPhase = 0.0
            var sampleCounter = 0L

            while (isActive && activePlayback) {
                if (!enabled || muted) {
                    delay(40)
                    continue
                }
                val sig = signalStrength
                val crank = crankBurst
                val click = clickBurst
                val beacon = isMorseBeacon
                val threat = isThreatActive

                for (i in chunk.indices) {
                    sampleCounter++
                    // Soft pink-ish filtered radio static
                    val white = Random.nextFloat() * 2f - 1f
                    lastNoise = lastNoise * 0.72f + white * 0.28f
                    val staticGain = (1f - sig * 0.80f).coerceIn(0.05f, 1f) * 0.14f
                    var sample = lastNoise * staticGain

                    // Heterodyne whistle when approaching a live frequency
                    if (sig in 0.25f..0.92f) {
                        val beatFreq = 320.0 + (1f - sig) * 950.0
                        carrierPhase += 2.0 * PI * beatFreq / sampleRate
                        val whistleGain = (0.5f - kotlin.math.abs(sig - 0.6f)).coerceAtLeast(0f) * 0.10f
                        sample += sin(carrierPhase).toFloat() * whistleGain
                    }

                    // Rhythmic Morse tone on Beacon 04 when tuned
                    if (beacon && sig > 0.72f) {
                        val tSec = (sampleCounter % (sampleRate * 4)) / sampleRate.toFloat()
                        val on = tSec < 0.14f ||
                            (tSec in 0.24f..0.38f) ||
                            (tSec in 0.50f..0.88f) ||
                            (tSec in 1.00f..1.38f) ||
                            (tSec in 1.52f..1.90f)
                        if (on) {
                            morsePhase += 2.0 * PI * 740.0 / sampleRate
                            sample += sin(morsePhase).toFloat() * 0.16f * sig
                        }
                    }

                    // Hand-crank dynamo hum
                    if (crank > 0.01f) {
                        crankPhase += 2.0 * PI * (125.0 + crank * 190.0) / sampleRate
                        sample += sin(crankPhase).toFloat() * 0.14f * crank
                    }

                    // Low ominous heartbeat pulse during acoustic threat
                    if (threat) {
                        val beatPos = (sampleCounter % (sampleRate * 0.95).toLong()) / sampleRate.toFloat()
                        val env = when {
                            beatPos < 0.08f -> sin(beatPos / 0.08f * PI).toFloat()
                            beatPos in 0.14f..0.21f -> sin((beatPos - 0.14f) / 0.07f * PI).toFloat() * 0.7f
                            else -> 0f
                        }
                        if (env > 0f) {
                            threatPhase += 2.0 * PI * 54.0 / sampleRate
                            sample += sin(threatPhase).toFloat() * env * 0.22f
                        }
                    }

                    // Crisp relay click transient
                    if (click > 0.02f) {
                        sample += white * 0.24f * click
                    }

                    val clamped = (sample.coerceIn(-1f, 1f) * 32767f).toInt().toShort()
                    chunk[i] = clamped
                }

                crankBurst = (crankBurst - 0.18f).coerceAtLeast(0f)
                clickBurst = (clickBurst - 0.35f).coerceAtLeast(0f)

                runCatching {
                    track.write(chunk, 0, chunk.size, AudioTrack.WRITE_BLOCKING)
                }
            }
        }
    }

    fun updateState(
        enabled: Boolean,
        muted: Boolean,
        signalStrength: Float,
        isMorseBeacon: Boolean,
        isThreatActive: Boolean
    ) {
        this.enabled = enabled
        this.muted = muted
        this.signalStrength = signalStrength
        this.isMorseBeacon = isMorseBeacon
        this.isThreatActive = isThreatActive
    }

    fun triggerCrank() {
        crankBurst = 1.0f
    }

    fun triggerClick() {
        clickBurst = 0.8f
    }

    fun stop() {
        activePlayback = false
        synthJob?.cancel()
        synthJob = null
        runCatching {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.release()
        }
        audioTrack = null
    }

    fun release() {
        stop()
        scope.cancel()
    }
}
