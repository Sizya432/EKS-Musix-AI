package com.example.audio

import com.example.data.NoteEvent
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

object WavExporter {
    private const val MAX_WAV_SECONDS = 180.0

    fun exportPianoRollWav(
        notes: List<NoteEvent>,
        tempoBpm: Int,
        sampleRate: Int = PianoSynthEngine.SAMPLE_RATE
    ): ByteArray {
        val pcm = PianoSynthEngine.synthesizeToPcm(
            notes = notes,
            tempoBpm = tempoBpm,
            sampleRate = sampleRate,
            maxSeconds = MAX_WAV_SECONDS
        )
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
        val pcmBuf = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
        pcmBuf.asShortBuffer().put(pcm)
        out.write(pcmBuf.array())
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
