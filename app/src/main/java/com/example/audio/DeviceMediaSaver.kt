package com.example.audio

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.util.Locale

/**
 * Reliable zero-permission device storage saver using MediaStore on Android 10+
 * (Downloads/EKS Music for audio/MIDI/PDF/XML and Movies/EKS Music for MP4 videos),
 * plus MIME-type inference for local media uploads whose ContentResolver returns
 * null or application/octet-stream.
 */
object DeviceMediaSaver {

    fun saveBytesToDownloads(
        context: Context,
        displayFileName: String,
        mimeType: String,
        bytes: ByteArray
    ): Result<String?> {
        if (bytes.isEmpty()) {
            return Result.failure(IllegalStateException("Generated file is empty."))
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return Result.success(null)
        }
        val resolver = context.contentResolver
        var insertedUri: Uri? = null
        return try {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, displayFileName)
                put(MediaStore.Downloads.MIME_TYPE, mimeType)
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/EKS Music")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: return Result.success(null)
            insertedUri = uri
            val outStream = resolver.openOutputStream(uri)
                ?: return Result.failure(IllegalStateException("Could not open Downloads storage."))
            outStream.use { out ->
                out.write(bytes)
                out.flush()
            }
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            Result.success("Download/EKS Music/$displayFileName")
        } catch (e: Exception) {
            insertedUri?.let { runCatching { resolver.delete(it, null, null) } }
            Result.failure(e)
        }
    }

    fun saveFileToMovies(
        context: Context,
        sourceFile: File,
        displayFileName: String
    ): Result<String?> {
        if (!sourceFile.exists() || sourceFile.length() == 0L) {
            return Result.failure(IllegalStateException("Generated video file is empty."))
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return Result.success(null)
        }
        val resolver = context.contentResolver
        var insertedUri: Uri? = null
        return try {
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, displayFileName)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/EKS Music")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                ?: return Result.success(null)
            insertedUri = uri
            val outStream = resolver.openOutputStream(uri)
                ?: return Result.failure(IllegalStateException("Could not open Movies storage."))
            outStream.use { out ->
                sourceFile.inputStream().use { input ->
                    input.copyTo(out)
                }
                out.flush()
            }
            values.clear()
            values.put(MediaStore.Video.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            Result.success("Movies/EKS Music/$displayFileName")
        } catch (e: Exception) {
            insertedUri?.let { runCatching { resolver.delete(it, null, null) } }
            Result.failure(e)
        }
    }

    fun inferMediaMimeType(displayName: String, rawMimeType: String?): String? {
        val cleaned = rawMimeType?.trim()?.lowercase(Locale.ROOT)?.substringBefore(';')?.trim()
        val fromRaw = cleaned
            ?.takeIf { it.isNotEmpty() && it != "application/octet-stream" && it != "*/*" }
            ?.let { canonicalizeGeminiMimeType(it) }
        if (fromRaw != null) return fromRaw

        val ext = displayName.substringAfterLast('.', "").lowercase(Locale.ROOT)
        return when (ext) {
            "mp3" -> "audio/mpeg"
            "m4a", "mp4a", "aac" -> if (ext == "aac") "audio/aac" else "audio/mp4"
            "wav", "wave" -> "audio/wav"
            "flac" -> "audio/flac"
            "ogg", "oga" -> "audio/ogg"
            "opus" -> "audio/opus"
            "amr" -> "audio/amr"
            "wma" -> "audio/x-ms-wma"
            "aiff", "aif" -> "audio/aiff"
            "mp4", "m4v" -> "video/mp4"
            "mov" -> "video/mov"
            "mkv" -> "video/x-matroska"
            "webm" -> "video/webm"
            "3gp", "3gpp" -> "video/3gpp"
            "avi" -> "video/avi"
            "wmv" -> "video/wmv"
            "flv" -> "video/x-flv"
            "mpeg", "mpg" -> "video/mpeg"
            else -> cleaned?.takeIf { it.isNotEmpty() && it != "*/*" }
        }
    }

    /**
     * Maps non-canonical Android ContentResolver MIME aliases (e.g., audio/x-m4a, audio/x-wav)
     * to canonical MIME strings accepted by Gemini inlineData, returning null for unsupported containers.
     */
    fun canonicalizeGeminiMimeType(rawMime: String): String? {
        val base = rawMime.trim().lowercase(Locale.ROOT).substringBefore(';').trim()
        return when (base) {
            "audio/mpeg", "audio/mpeg3", "audio/x-mpeg-3", "audio/x-mpeg", "audio/mp3" -> "audio/mpeg"
            "audio/mp4", "audio/x-m4a", "audio/m4a", "audio/mp4a-latm", "audio/x-mp4" -> "audio/mp4"
            "audio/wav", "audio/wave", "audio/x-wav", "audio/x-pn-wav" -> "audio/wav"
            "audio/aac", "audio/x-aac", "audio/aacp" -> "audio/aac"
            "audio/flac", "audio/x-flac" -> "audio/flac"
            "audio/ogg", "application/ogg", "audio/x-ogg" -> "audio/ogg"
            "audio/opus", "audio/x-opus" -> "audio/opus"
            "audio/aiff", "audio/x-aiff", "audio/aif" -> "audio/aiff"
            "audio/webm" -> "audio/webm"
            "audio/l16", "audio/alaw", "audio/mulaw" -> base
            "video/mp4", "video/x-m4v", "video/m4v", "video/mp4v-es" -> "video/mp4"
            "video/quicktime", "video/mov", "video/x-quicktime" -> "video/mov"
            "video/mpeg", "video/mpg" -> "video/mpeg"
            "video/avi", "video/x-msvideo", "video/msvideo" -> "video/avi"
            "video/x-flv" -> "video/x-flv"
            "video/webm" -> "video/webm"
            "video/wmv", "video/x-ms-wmv" -> "video/wmv"
            "video/3gpp", "video/3gpp2", "video/3gp" -> "video/3gpp"
            else -> null
        }
    }
}
