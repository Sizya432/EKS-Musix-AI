package com.example.audio

import com.example.data.NoteEvent
import java.io.ByteArrayOutputStream

object WavExporter {
    fun exportPianoRollWav(
        notes: List<NoteEvent>,
        tempoBpm: Int,
        sampleRate: Int = PianoSynthEngine.SAMPLE_RATE
    ): ByteArray {
        val pcm = PianoSynthEngine.synthesizeToPcm(notes, tempoBpm, sampleRate)
        val dataSize = pcm.size * 2
        val byteRate = sampleRate * 2
        val out = ByteArrayOutputStream(44 + dataSize)

        // RIFF Header
        out.write("RIFF".toByteArray(Charsets.US_ASCII))
        writeLeInt32(out, 36 + dataSize)
        out.write("WAVE".toByteArray(Charsets.US_ASCII))

        // fmt subchunk
        out.write("fmt ".toByteArray(Charsets.US_ASCII))
        writeLeInt32(out, 16)
        writeLeInt16(out, 1) // PCM
        writeLeInt16(out, 1) // Mono
        writeLeInt32(out, sampleRate)
        writeLeInt32(out, byteRate)
        writeLeInt16(out, 2) // Block align
        writeLeInt16(out, 16) // Bits per sample

        // data subchunk
        out.write("data".toByteArray(Charsets.US_ASCII))
        writeLeInt32(out, dataSize)
        for (sample in pcm) {
            val s = sample.toInt()
            out.write(s and 0xFF)
            out.write((s shr 8) and 0xFF)
        }
        return out.toByteArray()
    }

    private fun writeLeInt32(out: ByteArrayOutputStream, v: Int) {
        out.write(v and 0xFF)
        out.write((v shr 8) and 0xFF)
        out.write((v shr 16) and 0xFF)
        out.write((v shr 24) and 0xFF)
    }

    private fun writeLeInt16(out: ByteArrayOutputStream, v: Int) {
        out.write(v and 0xFF)
        out.write((v shr 8) and 0xFF)
    }
}
