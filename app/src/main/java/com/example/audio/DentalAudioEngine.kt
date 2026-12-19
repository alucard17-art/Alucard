package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.data.DentalTool
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Real-time procedural dental sound synthesizer using native AudioTrack.
 * Produces distinct acoustic profiles for dental turbines, ultrasonic scalers,
 * air/water sprays, LED curing chimes, extraction pops, and monitor alerts.
 */
class DentalAudioEngine {

    @Volatile var enabled: Boolean = true
    @Volatile private var running = false
    @Volatile private var activeToolSound: DentalTool? = null
    @Volatile private var activeUntilMs: Long = 0L

    @Volatile private var oneShotFreq1 = 0f
    @Volatile private var oneShotFreq2 = 0f
    @Volatile private var oneShotEndMs = 0L
    @Volatile private var oneShotStartMs = 0L

    private var audioThread: Thread? = null
    private var audioTrack: AudioTrack? = null

    private val sampleRate = 22050
    private val chunkSamples = 512

    fun start() {
        if (running) return
        running = true
        audioThread = thread(start = true, isDaemon = true, name = "DentalAudioThread") {
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(chunkSamples * 4)

                val track = AudioTrack.Builder()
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
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                audioTrack = track
                track.play()

                val buffer = ShortArray(chunkSamples)
                var phase1 = 0.0
                var phase2 = 0.0
                var lastNoise = 0f

                while (running) {
                    val now = System.currentTimeMillis()
                    val tool = if (now < activeUntilMs) activeToolSound else null
                    val hasOneShot = now < oneShotEndMs

                    if (!enabled || (tool == null && !hasOneShot)) {
                        buffer.fill(0)
                        track.write(buffer, 0, buffer.size)
                        continue
                    }

                    for (i in buffer.indices) {
                        var sample = 0.0f

                        if (tool != null) {
                            val rawNoise = Random.nextFloat() * 2f - 1f
                            val smoothNoise = lastNoise * 0.6f + rawNoise * 0.4f
                            lastNoise = smoothNoise

                            when (tool) {
                                DentalTool.HIGH_SPEED_DRILL -> {
                                    // Dental air-turbine whistle + harmonic + air hiss
                                    phase1 += 2.0 * PI * 3550.0 / sampleRate
                                    phase2 += 2.0 * PI * 7100.0 / sampleRate
                                    sample += (sin(phase1) * 0.16 + sin(phase2) * 0.05).toFloat() + smoothNoise * 0.08f
                                }
                                DentalTool.ULTRASONIC_SCALER -> {
                                    // Piezo ultrasonic vibration + cavitation water spray
                                    phase1 += 2.0 * PI * 2780.0 / sampleRate
                                    phase2 += 2.0 * PI * 140.0 / sampleRate
                                    val mod = 0.65 + 0.35 * sin(phase2)
                                    sample += (sin(phase1) * 0.14 * mod).toFloat() + smoothNoise * 0.11f
                                }
                                DentalTool.AIR_WATER_SYRINGE, DentalTool.ANTISEPTIC_IRRIGATION -> {
                                    // Pressurized water/air mist
                                    sample += rawNoise * 0.16f + smoothNoise * 0.10f
                                }
                                DentalTool.POLISHING_CUP, DentalTool.SURGICAL_CURETTE -> {
                                    // Low-speed prophy motor hum
                                    phase1 += 2.0 * PI * 210.0 / sampleRate
                                    phase2 += 2.0 * PI * 420.0 / sampleRate
                                    sample += (sin(phase1) * 0.12 + sin(phase2) * 0.04).toFloat() + smoothNoise * 0.03f
                                }
                                DentalTool.CURING_LIGHT -> {
                                    // Clean electronic LED timer hum
                                    phase1 += 2.0 * PI * 880.0 / sampleRate
                                    sample += (sin(phase1) * 0.08).toFloat()
                                }
                                DentalTool.SCALPEL_LANCET, DentalTool.STRAIGHT_ELEVATOR,
                                DentalTool.EXTRACTION_FORCEPS, DentalTool.SYNDESMOTOME -> {
                                    // Subtle tactile friction sound
                                    phase1 += 2.0 * PI * 145.0 / sampleRate
                                    sample += (sin(phase1) * 0.06).toFloat() + smoothNoise * 0.04f
                                }
                                DentalTool.BONDING_APPLICATOR -> {
                                    // Gentle microbrush scrubbing sound
                                    phase1 += 2.0 * PI * 260.0 / sampleRate
                                    sample += (sin(phase1) * 0.045).toFloat() + smoothNoise * 0.025f
                                }
                                else -> {
                                    phase1 += 2.0 * PI * 320.0 / sampleRate
                                    sample += (sin(phase1) * 0.04).toFloat()
                                }
                            }
                        }

                        if (hasOneShot) {
                            val totalMs = (oneShotEndMs - oneShotStartMs).coerceAtLeast(1L)
                            val frac = ((now - oneShotStartMs).toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
                            val freq = if (frac < 0.5f) oneShotFreq1 else oneShotFreq2
                            val env = (1f - frac) * 0.24f
                            phase2 += 2.0 * PI * freq / sampleRate
                            sample += (sin(phase2) * env).toFloat()
                        }

                        if (phase1 > 2.0 * PI) phase1 -= 2.0 * PI
                        if (phase2 > 2.0 * PI) phase2 -= 2.0 * PI
                        buffer[i] = (sample.coerceIn(-0.9f, 0.9f) * Short.MAX_VALUE).toInt().toShort()
                    }
                    track.write(buffer, 0, buffer.size)
                }
            } catch (_: Throwable) {
                // Gracefully degrade if audio hardware is unavailable (e.g., unit test JVM)
            }
        }
    }

    fun triggerToolSound(tool: DentalTool, holdMs: Long = 130L) {
        if (!enabled) return
        activeToolSound = tool
        activeUntilMs = System.currentTimeMillis() + holdMs
    }

    fun playWarningBeep() {
        if (!enabled) return
        val now = System.currentTimeMillis()
        if (now < oneShotEndMs + 120L) return
        oneShotFreq1 = 580f
        oneShotFreq2 = 420f
        oneShotStartMs = now
        oneShotEndMs = now + 170L
    }

    fun playStepChime() {
        if (!enabled) return
        val now = System.currentTimeMillis()
        oneShotFreq1 = 880f
        oneShotFreq2 = 1318f
        oneShotStartMs = now
        oneShotEndMs = now + 220L
    }

    fun playExtractionPop() {
        if (!enabled) return
        val now = System.currentTimeMillis()
        oneShotFreq1 = 240f
        oneShotFreq2 = 120f
        oneShotStartMs = now
        oneShotEndMs = now + 140L
    }

    fun stop() {
        running = false
        try {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.release()
        } catch (_: Throwable) {
        }
        audioTrack = null
        audioThread = null
    }
}
