package com.example.audio

import com.example.data.NoteEvent
import com.example.data.parseTimeSignature
import java.io.ByteArrayOutputStream
import kotlin.math.roundToInt

object MidiExporter {
    private const val TPQ = 480

    private data class MidiEvent(
        val tick: Long,
        val priority: Int,
        val bytes: ByteArray
    )

    fun exportToBytes(
        notes: List<NoteEvent>,
        tempoBpm: Int,
        timeSignature: String,
        title: String = "EKS Music Transcription"
    ): ByteArray {
        val (tsNum, tsDen) = parseTimeSignature(timeSignature)
        val denPower = when (tsDen) {
            2 -> 1
            4 -> 2
            8 -> 3
            16 -> 4
            else -> 2
        }
        val mpqn = (60_000_000L / tempoBpm.coerceIn(40, 240)).toInt()

        val events = mutableListOf<MidiEvent>()
        // Track Name Meta
        val nameBytes = title.take(60).toByteArray(Charsets.UTF_8)
        events.add(
            MidiEvent(
                0, 0,
                byteArrayOf(0xFF.toByte(), 0x03, nameBytes.size.toByte()) + nameBytes
            )
        )
        // Tempo Meta
        events.add(
            MidiEvent(
                0, 1,
                byteArrayOf(
                    0xFF.toByte(), 0x51, 0x03,
                    ((mpqn shr 16) and 0xFF).toByte(),
                    ((mpqn shr 8) and 0xFF).toByte(),
                    (mpqn and 0xFF).toByte()
                )
            )
        )
        // Time Signature Meta
        events.add(
            MidiEvent(
                0, 2,
                byteArrayOf(0xFF.toByte(), 0x58, 0x04, tsNum.toByte(), denPower.toByte(), 24, 8)
            )
        )
        // Program Change: Acoustic Grand Piano
        events.add(MidiEvent(0, 3, byteArrayOf(0xC0.toByte(), 0x00)))

        for (note in notes) {
            val pitch = note.pitchMidi.coerceIn(21, 108)
            val vel = note.velocity.coerceIn(20, 127)
            val startTick = (note.startBeat * TPQ).roundToInt().toLong().coerceAtLeast(0L)
            val endTick = ((note.startBeat + note.durationBeats.coerceAtLeast(0.125)) * TPQ).roundToInt().toLong()
                .coerceAtLeast(startTick + 60L)
            events.add(MidiEvent(startTick, 10, byteArrayOf(0x90.toByte(), pitch.toByte(), vel.toByte())))
            events.add(MidiEvent(endTick, 5, byteArrayOf(0x80.toByte(), pitch.toByte(), 0x00)))
        }

        val sorted = events.sortedWith(compareBy<MidiEvent> { it.tick }.thenBy { it.priority })
        val track = ByteArrayOutputStream()
        var lastTick = 0L
        for (ev in sorted) {
            val delta = (ev.tick - lastTick).coerceAtLeast(0L)
            writeVlq(track, delta)
            track.write(ev.bytes)
            lastTick = ev.tick
        }
        // End of Track Meta
        writeVlq(track, 0L)
        track.write(byteArrayOf(0xFF.toByte(), 0x2F, 0x00))

        val trackBytes = track.toByteArray()
        val out = ByteArrayOutputStream()
        // MThd header (Format 0, 1 track, 480 TPQ)
        out.write("MThd".toByteArray(Charsets.US_ASCII))
        writeInt32(out, 6)
        writeInt16(out, 0)
        writeInt16(out, 1)
        writeInt16(out, TPQ)
        // MTrk chunk
        out.write("MTrk".toByteArray(Charsets.US_ASCII))
        writeInt32(out, trackBytes.size)
        out.write(trackBytes)
        return out.toByteArray()
    }

    private fun writeVlq(out: ByteArrayOutputStream, value: Long) {
        var v = value
        var buffer = (v and 0x7F).toInt()
        v = v shr 7
        while (v > 0L) {
            buffer = buffer shl 8
            buffer = buffer or ((v and 0x7F).toInt() or 0x80)
            v = v shr 7
        }
        while (true) {
            out.write(buffer and 0xFF)
            if ((buffer and 0x80) != 0) buffer = buffer shr 8 else break
        }
    }

    private fun writeInt32(out: ByteArrayOutputStream, v: Int) {
        out.write((v shr 24) and 0xFF)
        out.write((v shr 16) and 0xFF)
        out.write((v shr 8) and 0xFF)
        out.write(v and 0xFF)
    }

    private fun writeInt16(out: ByteArrayOutputStream, v: Int) {
        out.write((v shr 8) and 0xFF)
        out.write(v and 0xFF)
    }
}
