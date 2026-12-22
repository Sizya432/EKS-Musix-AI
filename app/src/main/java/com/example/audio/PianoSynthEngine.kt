package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.data.NoteEvent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

object PianoSynthEngine {
    const val SAMPLE_RATE = 44100

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playbackJob: Job? = null
    private var activeTrack: AudioTrack? = null
    private val sessionCounter = AtomicLong(0L)

    fun midiToFrequency(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    /**
     * Synthesizes a rich, warm acoustic-inspired concert grand piano PCM buffer
     * (16-bit signed LE mono at 44.1 kHz by default) containing playback sound only.
     * Used identically by both live Piano Roll playback and downloadable WAV export.
     */
    fun synthesizeToPcm(
        notes: List<NoteEvent>,
        tempoBpm: Int,
        sampleRate: Int = SAMPLE_RATE,
        maxSeconds: Double? = null
    ): ShortArray {
        if (notes.isEmpty()) return ShortArray(sampleRate / 2)
        val safeBpm = tempoBpm.coerceIn(40, 240)
        val secPerBeat = 60.0 / safeBpm
        val rawEndBeat = notes.maxOf { it.startBeat + it.durationBeats }
        val totalSeconds = (rawEndBeat * secPerBeat + 1.35).let {
            if (maxSeconds != null) minOf(it, maxSeconds) else it
        }.coerceIn(0.6, 420.0)
        val totalSamples = (totalSeconds * sampleRate).toInt()
        val mix = FloatArray(totalSamples)

        // Subtle polyphony-aware headroom scaling so thick chords stay punchy and undistorted
        val polyphonyScale = when {
            notes.size > 180 -> 0.24f
            notes.size > 80 -> 0.27f
            else -> 0.30f
        }

        for (note in notes) {
            val startSec = note.startBeat * secPerBeat
            if (maxSeconds != null && startSec >= maxSeconds) continue
            val noteDurSec = (note.durationBeats * secPerBeat).coerceAtLeast(0.10)
            // Sustain damper release tail based on register (bass lingers longer)
            val isBass = note.pitchMidi < 55
            val tailSec = if (isBass) 0.72 else 0.48
            val startSample = (startSec * sampleRate).toInt().coerceAtLeast(0)
            val endSample = ((startSec + noteDurSec + tailSec) * sampleRate).toInt().coerceAtMost(totalSamples)
            if (endSample <= startSample) continue

            val freq = midiToFrequency(note.pitchMidi)
            val velNorm = (note.velocity.coerceIn(12, 127) / 127.0f)
            // Velocity curve gives soft notes warmth and loud notes presence
            val amp = velNorm.pow(1.18f) * polyphonyScale
            val registerRatio = ((note.pitchMidi - 28).coerceIn(0, 72)) / 72.0
            val decayRate = 1.15 + registerRatio * 2.9
            val twoPiF = 2.0 * PI * freq
            // Slight piano string inharmonicity for realistic upper shimmer
            val detuneRatio = 1.00055
            val hammerBrightness = (0.35 + velNorm * 0.65).toDouble()
            // Avoid aliasing harmonics above ~40% of Nyquist
            val maxHarmonic = (sampleRate * 0.42) / freq

            for (i in startSample until endSample) {
                val t = (i - startSample).toDouble() / sampleRate
                val attack = if (t < 0.0045) t / 0.0045 else 1.0
                val release = if (t > noteDurSec) {
                    exp(-(t - noteDurSec) * (if (isBass) 4.8 else 6.8))
                } else {
                    1.0
                }
                val env = attack * exp(-t * decayRate * 0.36) * release
                val phase = twoPiF * t

                var sample = sin(phase) * 0.62 + sin(phase * detuneRatio) * 0.14
                if (maxHarmonic >= 2.0) {
                    sample += sin(phase * 2.0) * 0.19 * exp(-t * (2.0 + registerRatio)) * hammerBrightness
                }
                if (maxHarmonic >= 3.0) {
                    sample += sin(phase * 3.0) * 0.09 * exp(-t * (3.6 + registerRatio * 1.4)) * hammerBrightness
                }
                if (maxHarmonic >= 4.0) {
                    sample += sin(phase * 4.0) * 0.045 * exp(-t * 5.2) * hammerBrightness
                }
                if (maxHarmonic >= 5.0) {
                    sample += sin(phase * 5.0) * 0.022 * exp(-t * 7.8) * hammerBrightness
                }
                // Brief soft felt-hammer transient
                if (t < 0.022 && maxHarmonic >= 6.0) {
                    sample += sin(phase * 6.02) * 0.04 * exp(-t * 140.0) * velNorm
                }

                mix[i] += (sample * env * amp).toFloat()
            }
        }

        // Gentle concert-hall early reflection tail (lightweight feedback delays, zero blur)
        val delay1 = (sampleRate * 0.037).toInt()
        val delay2 = (sampleRate * 0.089).toInt()
        if (totalSamples > delay2) {
            for (i in delay1 until totalSamples) {
                mix[i] += mix[i - delay1] * 0.10f
            }
            for (i in delay2 until totalSamples) {
                mix[i] += mix[i - delay2] * 0.06f
            }
        }

        // Smooth analog-style soft limiter (tanh) & peak normalization guard
        var peak = 0.001f
        for (v in mix) {
            val av = if (v < 0f) -v else v
            if (av > peak) peak = av
        }
        val gain = if (peak > 0.92f) 0.92f / peak else if (peak < 0.42f) (0.78f / peak).coerceAtMost(1.8f) else 1.0f

        val pcm = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val normalized = tanh((mix[i] * gain).toDouble()).toFloat().coerceIn(-1.0f, 1.0f)
            pcm[i] = (normalized * 32767f).toInt().toShort()
        }
        return pcm
    }

    fun playKey(midi: Int, durationBeats: Double = 0.9, velocity: Int = 104) {
        playChord(listOf(midi), durationBeats = durationBeats, velocity = velocity)
    }

    fun playChord(midis: List<Int>, durationBeats: Double = 1.25, velocity: Int = 98, strumStepBeats: Double = 0.0) {
        if (midis.isEmpty()) return
        scope.launch {
            try {
                val notes = midis.mapIndexed { idx, midi ->
                    NoteEvent(
                        pitchMidi = midi.coerceIn(21, 108),
                        startBeat = idx * strumStepBeats,
                        durationBeats = durationBeats,
                        velocity = velocity.coerceIn(25, 127),
                        hand = if (midi < 60) "LH" else "RH"
                    )
                }
                val pcm = synthesizeToPcm(
                    notes = notes,
                    tempoBpm = 110,
                    sampleRate = SAMPLE_RATE
                )
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(
                        maxOf(
                            pcm.size * 2,
                            AudioTrack.getMinBufferSize(
                                SAMPLE_RATE,
                                AudioFormat.CHANNEL_OUT_MONO,
                                AudioFormat.ENCODING_PCM_16BIT
                            )
                        )
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                val waitMs = ((pcm.size.toDouble() / SAMPLE_RATE) * 1000.0).toLong().coerceIn(450L, 4000L)
                kotlinx.coroutines.delay(waitMs + 120L)
                track.release()
            } catch (_: Exception) {
                // Ignore transient audio device unavailability in headless previews
            }
        }
    }

    /**
     * Plays a concise percussive synthesis burst for Academy rhythm grid diagrams.
     * kind: 0 = kick, 1 = snare/rim, 2 = hi-hat/shaker
     */
    fun playRhythmPulse(kind: Int) {
        scope.launch {
            try {
                val durSec = when (kind) {
                    0 -> 0.16
                    1 -> 0.11
                    else -> 0.06
                }
                val samples = (SAMPLE_RATE * durSec).toInt()
                val pcm = ShortArray(samples)
                var seed = 0x5A3C19EL + kind * 997L
                for (i in 0 until samples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    seed = (seed * 1103515245L + 12345L) and 0x7FFFFFFFL
                    val noise = (seed.toDouble() / 0x3FFFFFFF.toDouble()) - 1.0
                    val s = when (kind) {
                        0 -> {
                            val freq = 145.0 * exp(-t * 22.0) + 48.0
                            sin(2.0 * PI * freq * t) * exp(-t * 18.0) * 0.85
                        }
                        1 -> {
                            (sin(2.0 * PI * 210.0 * t) * 0.45 + noise * 0.55) * exp(-t * 32.0) * 0.65
                        }
                        else -> noise * exp(-t * 68.0) * 0.38
                    }
                    pcm[i] = (s.coerceIn(-1.0, 1.0) * 32767.0).toInt().toShort()
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(
                        maxOf(
                            pcm.size * 2,
                            AudioTrack.getMinBufferSize(
                                SAMPLE_RATE,
                                AudioFormat.CHANNEL_OUT_MONO,
                                AudioFormat.ENCODING_PCM_16BIT
                            )
                        )
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                kotlinx.coroutines.delay(220L)
                track.release()
            } catch (_: Exception) {
            }
        }
    }

    fun startPlayback(
        notes: List<NoteEvent>,
        tempoBpm: Int,
        startBeatOffset: Double = 0.0,
        maxSeconds: Double? = null,
        onBeatUpdate: (Double) -> Unit,
        onComplete: () -> Unit
    ) {
        stop()
        if (notes.isEmpty()) {
            onComplete()
            return
        }
        val safeOffset = startBeatOffset.coerceAtLeast(0.0)
        val shiftedNotes = notes.mapNotNull { n ->
            val noteEnd = n.startBeat + n.durationBeats
            if (noteEnd <= safeOffset + 0.02) return@mapNotNull null
            val shiftedStart = (n.startBeat - safeOffset).coerceAtLeast(0.0)
            val shiftedDur = (noteEnd - maxOf(n.startBeat, safeOffset)).coerceAtLeast(0.12)
            n.copy(startBeat = shiftedStart, durationBeats = shiftedDur)
        }
        if (shiftedNotes.isEmpty()) {
            onBeatUpdate(0.0)
            onComplete()
            return
        }

        val safeBpm = tempoBpm.coerceIn(40, 240)
        val beatsPerSec = safeBpm / 60.0
        val remainingMaxSeconds = maxSeconds?.let { limit ->
            (limit - (safeOffset / beatsPerSec)).coerceAtLeast(0.0)
        }
        if (remainingMaxSeconds != null && remainingMaxSeconds <= 0.05) {
            onBeatUpdate(0.0)
            onComplete()
            return
        }

        val mySession = sessionCounter.incrementAndGet()
        playbackJob = scope.launch {
            var localTrack: AudioTrack? = null
            var finishedNaturally = false
            try {
                val rate = SAMPLE_RATE
                val pcm = synthesizeToPcm(
                    notes = shiftedNotes,
                    tempoBpm = safeBpm,
                    sampleRate = rate,
                    maxSeconds = remainingMaxSeconds
                )
                val minBuf = AudioTrack.getMinBufferSize(rate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(rate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(minBuf * 2, 8192))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                localTrack = track
                if (sessionCounter.get() != mySession) {
                    track.release()
                    return@launch
                }
                activeTrack = track
                track.play()

                // 1024-sample chunks (~23ms at 44.1 kHz) for smooth playhead & grand staff sync
                val chunkSize = 1024
                var offset = 0
                var lastReportedBeat = safeOffset
                onBeatUpdate(safeOffset)
                while (isActive && sessionCounter.get() == mySession && offset < pcm.size) {
                    val count = minOf(chunkSize, pcm.size - offset)
                    val written = track.write(pcm, offset, count)
                    if (written <= 0) break
                    offset += written
                    val hwFrames = track.playbackHeadPosition.toLong() and 0xFFFFFFFFL
                    val effectiveSamples = if (hwFrames in 1L..pcm.size.toLong()) hwFrames else offset.toLong()
                    val currentBeat = safeOffset + (effectiveSamples.toDouble() / rate) * beatsPerSec
                    if (currentBeat >= lastReportedBeat) {
                        lastReportedBeat = currentBeat
                        onBeatUpdate(currentBeat)
                    }
                }
                finishedNaturally = isActive && sessionCounter.get() == mySession
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Keep UI responsive even if audio device fails
            } finally {
                try {
                    localTrack?.stop()
                    localTrack?.release()
                } catch (_: Exception) {
                }
                if (activeTrack === localTrack) {
                    activeTrack = null
                }
                if (sessionCounter.get() == mySession) {
                    if (finishedNaturally) {
                        onBeatUpdate(0.0)
                    }
                    onComplete()
                }
            }
        }
    }

    fun stop() {
        sessionCounter.incrementAndGet()
        playbackJob?.cancel()
        playbackJob = null
        try {
            activeTrack?.pause()
            activeTrack?.flush()
            activeTrack?.release()
        } catch (_: Exception) {
        }
        activeTrack = null
    }
}
