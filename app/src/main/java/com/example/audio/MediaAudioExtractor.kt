package com.example.audio

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.util.Log
import java.io.File
import java.nio.ByteBuffer

private const val TAG = "MediaAudioExtractor"

data class ExtractedAudioResult(
    val bytes: ByteArray,
    val mimeType: String
)

/**
 * Losslessly extracts an AAC audio track from local video or large MP4/M4A containers
 * using pure Android SDK MediaExtractor + MediaMuxer (no re-encoding, API 24+).
 * Shrinks 50+ MB phone videos down to compact ~1-4 MB audio/mp4 clips suitable for
 * inline Gemini multimodal transcription.
 */
object MediaAudioExtractor {

    fun extractAacAudioTrack(
        context: Context,
        uri: Uri,
        maxBytes: Int,
        maxDurationSeconds: Int? = null
    ): ExtractedAudioResult? {
        val tempFile = File.createTempFile("eks_extract_", ".m4a", context.cacheDir)
        val extractor = MediaExtractor()
        var muxer: MediaMuxer? = null
        var muxerStarted = false
        try {
            try {
                extractor.setDataSource(context, uri, null)
            } catch (_: Exception) {
                val pfd = context.contentResolver.openFileDescriptor(uri, "r") ?: return null
                pfd.use { fd ->
                    extractor.setDataSource(fd.fileDescriptor)
                }
            }

            var audioTrackIndex = -1
            var audioFormat: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(i)
                val mime = format.getString(MediaFormat.KEY_MIME)?.lowercase() ?: continue
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    audioFormat = format
                    break
                }
            }

            if (audioTrackIndex < 0 || audioFormat == null) return null
            val trackMime = audioFormat.getString(MediaFormat.KEY_MIME)?.lowercase().orEmpty()
            // MediaMuxer MPEG_4 output reliably supports AAC (audio/mp4a-latm) on API 24+.
            if (trackMime != MediaFormat.MIMETYPE_AUDIO_AAC) {
                return null
            }

            extractor.selectTrack(audioTrackIndex)
            val bufferSize = if (audioFormat.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
                audioFormat.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE).coerceIn(64 * 1024, 2 * 1024 * 1024)
            } else {
                256 * 1024
            }
            val buffer = ByteBuffer.allocate(bufferSize)
            val bufferInfo = MediaCodec.BufferInfo()

            muxer = MediaMuxer(tempFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            val outputTrack = muxer.addTrack(audioFormat)
            muxer.start()
            muxerStarted = true

            val maxTimeUs = maxDurationSeconds?.let { (it + 1L) * 1_000_000L }
            var approxBytes = 0L

            while (true) {
                buffer.clear()
                val sampleSize = extractor.readSampleData(buffer, 0)
                if (sampleSize < 0) break
                val sampleTimeUs = extractor.sampleTime
                if (maxTimeUs != null && sampleTimeUs > maxTimeUs) break

                approxBytes += sampleSize
                if (approxBytes > maxBytes) {
                    // Exceeds safe inline payload limit; caller handles cleanly.
                    return null
                }

                bufferInfo.offset = 0
                bufferInfo.size = sampleSize
                bufferInfo.presentationTimeUs = sampleTimeUs.coerceAtLeast(0L)
                bufferInfo.flags = extractor.sampleFlags
                muxer.writeSampleData(outputTrack, buffer, bufferInfo)
                extractor.advance()
            }

            if (approxBytes == 0L) return null

            muxer.stop()
            muxerStarted = false
            muxer.release()
            muxer = null

            val outLen = tempFile.length()
            if (outLen <= 0L || outLen > maxBytes) return null
            return ExtractedAudioResult(
                bytes = tempFile.readBytes(),
                mimeType = "audio/mp4"
            )
        } catch (e: Exception) {
            Log.w(TAG, "Audio track extraction skipped: ${e.message}")
            return null
        } finally {
            try {
                if (muxerStarted) muxer?.stop()
            } catch (_: Exception) {}
            try {
                muxer?.release()
            } catch (_: Exception) {}
            try {
                extractor.release()
            } catch (_: Exception) {}
            tempFile.delete()
        }
    }
}
