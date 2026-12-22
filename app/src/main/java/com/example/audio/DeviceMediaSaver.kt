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
        val cleaned = rawMimeType?.trim()?.lowercase(Locale.ROOT)
        if (!cleaned.isNullOrEmpty() && cleaned != "application/octet-stream" && cleaned != "*/*") {
            return cleaned
        }
        val ext = displayName.substringAfterLast('.', "").lowercase(Locale.ROOT)
        return when (ext) {
            "mp3" -> "audio/mpeg"
            "m4a", "mp4a" -> "audio/mp4"
            "aac" -> "audio/aac"
            "wav", "wave" -> "audio/wav"
            "flac" -> "audio/flac"
            "ogg", "oga" -> "audio/ogg"
            "opus" -> "audio/opus"
            "amr" -> "audio/amr"
            "wma" -> "audio/x-ms-wma"
            "aiff", "aif" -> "audio/aiff"
            "mp4", "m4v" -> "video/mp4"
            "mov" -> "video/quicktime"
            "mkv" -> "video/x-matroska"
            "webm" -> "video/webm"
            "3gp" -> "video/3gpp"
            "avi" -> "video/x-msvideo"
            else -> cleaned?.takeIf { it.isNotEmpty() && it != "*/*" }
        }
    }
}
