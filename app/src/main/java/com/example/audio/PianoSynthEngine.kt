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
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import java.util.concurrent.atomic.AtomicLong

object PianoSynthEngine {
    const val SAMPLE_RATE = 44100

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playbackJob: Job? = null
    private var activeTrack: AudioTrack? = null
    private val sessionCounter = AtomicLong(0L)

    fun midiToFrequency(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    /**
     * Synthesizes a polyphonic piano PCM buffer (16-bit signed LE mono) containing playback sound only.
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
        val totalSeconds = (rawEndBeat * secPerBeat + 1.2).let {
            if (maxSeconds != null) minOf(it, maxSeconds) else it
        }.coerceIn(0.6, 240.0)
        val totalSamples = (totalSeconds * sampleRate).toInt()
        val mix = FloatArray(totalSamples)

        for (note in notes) {
            val startSec = note.startBeat * secPerBeat
            if (maxSeconds != null && startSec >= maxSeconds) continue
            val noteDurSec = (note.durationBeats * secPerBeat).coerceAtLeast(0.12)
            val tailSec = 0.45
            val startSample = (startSec * sampleRate).toInt().coerceAtLeast(0)
            val endSample = ((startSec + noteDurSec + tailSec) * sampleRate).toInt().coerceAtMost(totalSamples)
            if (endSample <= startSample) continue

            val freq = midiToFrequency(note.pitchMidi)
            val amp = (note.velocity / 127.0f) * 0.28f
            // Brighter decay for higher octaves, warmer sustain for bass
            val decayRate = 1.6 + ((note.pitchMidi - 36).coerceAtLeast(0) / 48.0) * 2.8
            val twoPiF = 2.0 * PI * freq

            for (i in startSample until endSample) {
                val t = (i - startSample).toDouble() / sampleRate
                val attack = if (t < 0.008) t / 0.008 else 1.0
                val release = if (t > noteDurSec) {
                    exp(-(t - noteDurSec) * 6.5)
                } else {
                    1.0
                }
                val env = attack * exp(-t * decayRate * 0.42) * release
                val phase = twoPiF * t
                val sample = (
                    sin(phase) * 0.68 +
                        sin(phase * 2.0) * 0.20 * exp(-t * 2.5) +
                        sin(phase * 3.0) * 0.08 * exp(-t * 4.0) +
                        sin(phase * 4.0) * 0.04 * exp(-t * 6.0)
                    ) * env * amp
                mix[i] += sample.toFloat()
            }
        }

        // Soft limiter to prevent clipping
        val pcm = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val v = mix[i]
            val limited = when {
                v > 0.95f -> 0.95f + (v - 0.95f) * 0.08f
                v < -0.95f -> -0.95f + (v + 0.95f) * 0.08f
                else -> v
            }.coerceIn(-1.0f, 1.0f)
            pcm[i] = (limited * 32767f).toInt().toShort()
        }
        return pcm
    }

    fun playKey(midi: Int) {
        scope.launch {
            try {
                val pcm = synthesizeToPcm(
                    notes = listOf(NoteEvent(pitchMidi = midi, startBeat = 0.0, durationBeats = 0.85, velocity = 104)),
                    tempoBpm = 110,
                    sampleRate = 22050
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
                            .setSampleRate(22050)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(pcm.size * 2, AudioTrack.getMinBufferSize(22050, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                kotlinx.coroutines.delay(950L)
                track.release()
            } catch (_: Exception) {
                // Ignore transient audio device unavailability in headless previews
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
                val rate = 22050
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
                    .setBufferSizeInBytes(maxOf(minBuf * 2, 4096))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                localTrack = track
                if (sessionCounter.get() != mySession) {
                    track.release()
                    return@launch
                }
                activeTrack = track
                track.play()

                // Small 512-sample chunks (~23ms at 22.05kHz) for silky-smooth score & piano roll sync
                val chunkSize = 512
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
