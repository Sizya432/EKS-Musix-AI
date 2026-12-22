package com.example.audio

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import com.example.R
import com.example.data.AcademyLesson
import java.io.File

/**
 * Generates a real downloadable H.264 MP4 video tutorial file for an Academy Masterclass lesson
 * using Android's native MediaCodec + MediaMuxer APIs.
 */
object LessonVideoExporter {

    fun exportLessonMp4(context: Context, lesson: AcademyLesson): Result<File> {
        val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = lesson.id.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val outputFile = File(outDir, "EKS_${safeName}_tutorial.mp4")

        val width = 640
        val height = 360
        val fps = 12
        val totalFrames = fps * 8 // 8-second crisp animated visual lesson recap
        val bitRate = 1_200_000

        var encoder: MediaCodec? = null
        var muxer: MediaMuxer? = null
        var muxerStarted = false
        var logoBitmap: Bitmap? = null

        return try {
            logoBitmap = try {
                BitmapFactory.decodeResource(context.resources, R.drawable.eks_logo_official)
            } catch (_: Exception) {
                null
            }
            val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, bitRate)
                setInteger(MediaFormat.KEY_FRAME_RATE, fps)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2)
            }
            encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            val inputSurface = encoder.createInputSurface()
            encoder.start()

            muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            var trackIndex = -1
            val bufferInfo = MediaCodec.BufferInfo()

            fun drain(endOfStream: Boolean) {
                if (endOfStream) encoder?.signalEndOfInputStream()
                while (true) {
                    val idx = encoder?.dequeueOutputBuffer(bufferInfo, 10_000L) ?: break
                    when {
                        idx == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                            if (!endOfStream) break
                        }
                        idx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            val newFormat = encoder?.outputFormat ?: break
                            trackIndex = muxer?.addTrack(newFormat) ?: -1
                            muxer?.start()
                            muxerStarted = true
                        }
                        idx >= 0 -> {
                            val data = encoder?.getOutputBuffer(idx)
                            if (data != null && muxerStarted && (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && bufferInfo.size > 0) {
                                data.position(bufferInfo.offset)
                                data.limit(bufferInfo.offset + bufferInfo.size)
                                muxer?.writeSampleData(trackIndex, data, bufferInfo)
                            }
                            encoder?.releaseOutputBuffer(idx, false)
                            if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break
                        }
                    }
                }
            }

            for (frame in 0 until totalFrames) {
                val canvas = inputSurface.lockCanvas(null)
                drawLessonFrame(canvas, width, height, lesson, frame.toFloat() / totalFrames, logoBitmap)
                inputSurface.unlockCanvasAndPost(canvas)
                drain(false)
            }
            drain(true)

            Result.success(outputFile)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            try {
                encoder?.stop()
                encoder?.release()
            } catch (_: Exception) {
            }
            try {
                if (muxerStarted) muxer?.stop()
                muxer?.release()
            } catch (_: Exception) {
            }
            try {
                logoBitmap?.recycle()
            } catch (_: Exception) {
            }
        }
    }

    private fun drawLessonFrame(
        canvas: Canvas,
        w: Int,
        h: Int,
        lesson: AcademyLesson,
        progress: Float,
        logoBitmap: Bitmap?
    ) {
        // Pure deep black base matching the official EKS logo background
        canvas.drawColor(Color.rgb(1, 1, 1))

        // Draw the official EKS logo full-frame in the background (fit-centered so zero cropping)
        if (logoBitmap != null && !logoBitmap.isRecycled) {
            val scale = minOf(w.toFloat() / logoBitmap.width.toFloat(), h.toFloat() / logoBitmap.height.toFloat()) * 0.96f
            val drawW = logoBitmap.width * scale
            val drawH = logoBitmap.height * scale
            val left = (w - drawW) / 2f
            val top = (h - drawH) / 2f
            val logoPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                alpha = 215
            }
            canvas.drawBitmap(logoBitmap, null, RectF(left, top, left + drawW, top + drawH), logoPaint)
        }

        // Subtle atmospheric dark veil so text & keyboard remain crisp while logo glows clearly behind them
        val scrimPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                intArrayOf(
                    Color.argb(175, 4, 6, 12),
                    Color.argb(95, 4, 6, 12),
                    Color.argb(165, 4, 6, 12)
                ),
                floatArrayOf(0f, 0.45f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), scrimPaint)

        // Subtle translucent panel behind lesson metadata header
        val headerPanelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(145, 8, 10, 18)
        }
        canvas.drawRoundRect(RectF(18f, 16f, w - 18f, 152f), 14f, 14f, headerPanelPaint)
        val headerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(95, 229, 185, 92)
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        canvas.drawRoundRect(RectF(18f, 16f, w - 18f, 152f), 14f, 14f, headerBorderPaint)

        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(245, 204, 107)
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            setShadowLayer(4f, 0f, 1f, Color.argb(200, 0, 0, 0))
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(250, 246, 236)
            textSize = 24f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            setShadowLayer(5f, 0f, 2f, Color.argb(220, 0, 0, 0))
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(220, 226, 240)
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            setShadowLayer(4f, 0f, 1f, Color.argb(220, 0, 0, 0))
        }
        val tealPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(45, 212, 191)
            style = Paint.Style.FILL
        }

        canvas.drawText("EKS MUSIC ACADEMY • ${lesson.genre.uppercase()} • ${lesson.instrument.uppercase()}", 30f, 40f, goldPaint)
        canvas.drawText(lesson.title.take(38), 30f, 74f, titlePaint)

        val slideIdx = (progress * lesson.videoSteps.size).toInt().coerceIn(0, (lesson.videoSteps.size - 1).coerceAtLeast(0))
        val stepText = lesson.videoSteps.getOrElse(slideIdx) { lesson.summary }
        canvas.drawText("Step ${slideIdx + 1}/${lesson.videoSteps.size}: ${stepText.take(66)}", 30f, 108f, bodyPaint)
        canvas.drawText("Key: ${lesson.keySignature}  •  Time Signature: ${lesson.timeSignature}  •  Tempo: ${lesson.tempoBpm} BPM", 30f, 134f, goldPaint)

        // Draw animated mini keyboard & active chord highlights slightly translucent so logo remains visible
        val kbTop = 216f
        val kbH = 98f
        val whiteCount = 14
        val keyW = (w - 56f) / whiteCount
        val activePitch = lesson.demoNotes.getOrNull((progress * lesson.demoNotes.size).toInt().coerceIn(0, (lesson.demoNotes.size - 1).coerceAtLeast(0)))?.pitchMidi ?: 60

        for (i in 0 until whiteCount) {
            val left = 28f + i * keyW
            val midiApprox = 60 + listOf(0, 2, 4, 5, 7, 9, 11)[i % 7] + (i / 7) * 12
            val isActive = midiApprox == activePitch || (midiApprox % 12) == (activePitch % 12)
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isActive) Color.argb(235, 229, 185, 92) else Color.argb(215, 248, 245, 236)
            }
            canvas.drawRoundRect(RectF(left + 1f, kbTop, left + keyW - 1f, kbTop + kbH), 4f, 4f, p)
        }
        val blackOffsets = setOf(0, 1, 3, 4, 5, 7, 8, 10, 11, 12)
        for (i in 0 until whiteCount - 1) {
            if (i in blackOffsets) {
                val left = 28f + (i + 0.68f) * keyW
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(235, 16, 20, 32)
                }
                canvas.drawRoundRect(RectF(left, kbTop, left + keyW * 0.62f, kbTop + kbH * 0.62f), 3f, 3f, p)
            }
        }

        // Progress bar
        val barRect = RectF(28f, h - 28f, w - 28f, h - 18f)
        canvas.drawRoundRect(barRect, 5f, 5f, Paint().apply { color = Color.argb(180, 42, 48, 70) })
        canvas.drawRoundRect(
            RectF(28f, h - 28f, 28f + (w - 56f) * progress, h - 18f),
            5f, 5f, tealPaint
        )
    }
}
