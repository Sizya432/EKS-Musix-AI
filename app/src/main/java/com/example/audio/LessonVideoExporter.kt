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
import com.example.data.NoteEvent
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.min

/**
 * Generates downloadable H.264 + AAC MP4 Academy video lessons (up to 5 minutes / 300s)
 * paced at a relaxed normal learning speed, with synchronized 44.1 kHz grand-piano sound
 * and the official EKS logo in the background of every frame.
 */
object LessonVideoExporter {

    const val MAX_LESSON_VIDEO_SECONDS = 300
    const val MIN_LESSON_VIDEO_SECONDS = 30
    private const val WIDTH = 640
    private const val HEIGHT = 360
    private const val FPS = 10
    private const val VIDEO_BITRATE = 1_100_000
    private const val AUDIO_BITRATE = 96_000

    private data class EncodedSample(val data: ByteArray, val ptsUs: Long, val flags: Int)
    private data class EncodedAudioLoop(
        val format: MediaFormat,
        val samples: List<EncodedSample>,
        val loopDurationUs: Long
    )

    fun normalStudyBpmFor(lesson: AcademyLesson): Int = lesson.tempoBpm.coerceIn(58, 96)

    fun exportLessonMp4(
        context: Context,
        lesson: AcademyLesson,
        durationSeconds: Int = 120
    ): Result<File> {
        val clampedSeconds = durationSeconds.coerceIn(MIN_LESSON_VIDEO_SECONDS, MAX_LESSON_VIDEO_SECONDS)
        val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = lesson.id.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val minsLabel = if (clampedSeconds % 60 == 0) "${clampedSeconds / 60}m" else "${clampedSeconds}s"
        val outputFile = File(outDir, "EKS_${safeName}_${minsLabel}_lesson.mp4")
        if (outputFile.exists()) outputFile.delete()

        val studyBpm = normalStudyBpmFor(lesson)
        val secPerBeat = 60.0 / studyBpm
        val notes = lesson.demoNotes
        val rawEndBeat = notes.maxOfOrNull { it.startBeat + it.durationBeats } ?: 8.0
        // Add a calm 2-beat breathing rest between musical demonstrations so students can follow along
        val cycleBeats = rawEndBeat + 2.0
        val cycleSeconds = (cycleBeats * secPerBeat).coerceIn(4.0, 45.0)
        val totalFrames = clampedSeconds * FPS
        val frameDurationUs = 1_000_000L / FPS
        val totalDurationUs = clampedSeconds * 1_000_000L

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

            // Synthesize ONE calm, high-quality 44.1 kHz piano loop cycle (uses < 4 MB RAM even for a 5-minute video!)
            val pcm = PianoSynthEngine.synthesizeToPcm(
                notes = notes,
                tempoBpm = studyBpm,
                sampleRate = PianoSynthEngine.SAMPLE_RATE,
                maxSeconds = cycleSeconds
            )
            val audioLoop = encodePcmToAac(pcm, PianoSynthEngine.SAMPLE_RATE, (cycleSeconds * 1_000_000.0).toLong())

            val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, WIDTH, HEIGHT).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, VIDEO_BITRATE)
                setInteger(MediaFormat.KEY_FRAME_RATE, FPS)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2)
            }
            encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            val inputSurface = encoder.createInputSurface()
            encoder.start()

            muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            var videoTrackIndex = -1
            var audioTrackIndex = -1
            var emittedFrames = 0L
            val bufferInfo = MediaCodec.BufferInfo()
            val pendingVideo = mutableListOf<Pair<ByteArray, MediaCodec.BufferInfo>>()
            var outputVideoFormat: MediaFormat? = null

            // Looping audio cursor across the entire 1..5 minute lesson video
            var audioCycle = 0L
            var audioSampleIdx = 0

            fun flushAudioUpTo(maxPtsUs: Long) {
                if (!muxerStarted || audioLoop == null || audioTrackIndex < 0 || audioLoop.samples.isEmpty()) return
                while (true) {
                    val sample = audioLoop.samples[audioSampleIdx]
                    val targetPts = audioCycle * audioLoop.loopDurationUs + sample.ptsUs
                    if (targetPts > maxPtsUs || targetPts > totalDurationUs) break
                    val info = MediaCodec.BufferInfo().apply {
                        set(0, sample.data.size, targetPts, sample.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM.inv())
                    }
                    muxer?.writeSampleData(audioTrackIndex, ByteBuffer.wrap(sample.data), info)
                    audioSampleIdx++
                    if (audioSampleIdx >= audioLoop.samples.size) {
                        audioSampleIdx = 0
                        audioCycle++
                    }
                }
            }

            fun tryStartMuxer() {
                if (muxerStarted) return
                val vf = outputVideoFormat ?: return
                videoTrackIndex = muxer!!.addTrack(vf)
                if (audioLoop != null) {
                    audioTrackIndex = muxer!!.addTrack(audioLoop.format)
                }
                muxer!!.start()
                muxerStarted = true
                for ((bytes, info) in pendingVideo) {
                    flushAudioUpTo(info.presentationTimeUs)
                    muxer!!.writeSampleData(videoTrackIndex, ByteBuffer.wrap(bytes), info)
                }
                pendingVideo.clear()
            }

            fun drain(endOfStream: Boolean) {
                if (endOfStream) encoder?.signalEndOfInputStream()
                var emptyRetries = 0
                while (true) {
                    val idx = encoder?.dequeueOutputBuffer(bufferInfo, 10_000L) ?: break
                    when {
                        idx == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                            if (!endOfStream) break
                            emptyRetries++
                            if (emptyRetries > 300) break
                        }
                        idx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            emptyRetries = 0
                            outputVideoFormat = encoder?.outputFormat
                            tryStartMuxer()
                        }
                        idx >= 0 -> {
                            emptyRetries = 0
                            val data = encoder?.getOutputBuffer(idx)
                            if (data != null && (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && bufferInfo.size > 0) {
                                data.position(bufferInfo.offset)
                                data.limit(bufferInfo.offset + bufferInfo.size)
                                val ptsUs = emittedFrames * frameDurationUs
                                emittedFrames++
                                if (muxerStarted) {
                                    flushAudioUpTo(ptsUs)
                                    val fixedInfo = MediaCodec.BufferInfo().apply {
                                        set(bufferInfo.offset, bufferInfo.size, ptsUs, bufferInfo.flags)
                                    }
                                    muxer?.writeSampleData(videoTrackIndex, data, fixedInfo)
                                } else {
                                    val copy = ByteArray(bufferInfo.size)
                                    data.get(copy)
                                    val infoCopy = MediaCodec.BufferInfo().apply {
                                        set(0, copy.size, ptsUs, bufferInfo.flags)
                                    }
                                    pendingVideo.add(copy to infoCopy)
                                }
                            }
                            encoder?.releaseOutputBuffer(idx, false)
                            if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break
                        }
                    }
                }
            }

            for (frame in 0 until totalFrames) {
                val tSec = frame.toDouble() / FPS.toDouble()
                val progress = (tSec / clampedSeconds.toDouble()).toFloat().coerceIn(0f, 1f)
                val cycleSec = tSec % cycleSeconds
                val cycleBeat = cycleSec / secPerBeat
                val canvas = inputSurface.lockCanvas(null)
                drawLessonFrame(
                    canvas = canvas,
                    w = WIDTH,
                    h = HEIGHT,
                    lesson = lesson,
                    studyBpm = studyBpm,
                    elapsedSec = tSec.toInt(),
                    totalSec = clampedSeconds,
                    cycleBeat = cycleBeat,
                    progress = progress,
                    logoBitmap = logoBitmap
                )
                inputSurface.unlockCanvasAndPost(canvas)
                drain(false)
            }
            drain(true)
            flushAudioUpTo(totalDurationUs)

            encoder.stop()
            encoder.release()
            encoder = null
            if (muxerStarted) {
                muxer.stop()
                muxerStarted = false
            }
            muxer.release()
            muxer = null

            if (!outputFile.exists() || outputFile.length() < 1024L) {
                return Result.failure(IllegalStateException("Video encoder produced an empty MP4 file."))
            }
            Result.success(outputFile)
        } catch (e: Exception) {
            runCatching { if (outputFile.exists()) outputFile.delete() }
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

    private fun encodePcmToAac(pcm: ShortArray, sampleRate: Int, loopDurationUs: Long): EncodedAudioLoop? {
        var codec: MediaCodec? = null
        return try {
            val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, sampleRate, 1).apply {
                setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                setInteger(MediaFormat.KEY_BIT_RATE, AUDIO_BITRATE)
                setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384)
            }
            codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            codec.start()

            val samples = mutableListOf<EncodedSample>()
            var outputFormat: MediaFormat? = null
            val info = MediaCodec.BufferInfo()
            var sampleOffset = 0
            var inputDone = false
            var outputDone = false
            var emptyRetries = 0
            val bytesPerSample = 2

            while (!outputDone) {
                if (!inputDone) {
                    val inIdx = codec.dequeueInputBuffer(10_000L)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)!!
                        inBuf.clear()
                        val maxShorts = inBuf.remaining() / bytesPerSample
                        val remaining = pcm.size - sampleOffset
                        val ptsUs = (sampleOffset.toLong() * 1_000_000L) / sampleRate
                        if (remaining <= 0) {
                            codec.queueInputBuffer(inIdx, 0, 0, ptsUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            val count = min(maxShorts, remaining)
                            inBuf.order(ByteOrder.LITTLE_ENDIAN)
                            inBuf.asShortBuffer().put(pcm, sampleOffset, count)
                            codec.queueInputBuffer(inIdx, 0, count * bytesPerSample, ptsUs, 0)
                            sampleOffset += count
                        }
                    }
                }

                val outIdx = codec.dequeueOutputBuffer(info, 10_000L)
                when {
                    outIdx == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                        if (inputDone) {
                            emptyRetries++
                            if (emptyRetries > 200) outputDone = true
                        }
                    }
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        emptyRetries = 0
                        outputFormat = codec.outputFormat
                    }
                    outIdx >= 0 -> {
                        emptyRetries = 0
                        val outBuf = codec.getOutputBuffer(outIdx)
                        if (outBuf != null && (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && info.size > 0) {
                            outBuf.position(info.offset)
                            outBuf.limit(info.offset + info.size)
                            val copy = ByteArray(info.size)
                            outBuf.get(copy)
                            samples.add(EncodedSample(copy, info.presentationTimeUs, info.flags))
                        }
                        codec.releaseOutputBuffer(outIdx, false)
                        if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) outputDone = true
                    }
                }
            }

            if (outputFormat != null && samples.isNotEmpty()) {
                val computedDuration = maxOf(loopDurationUs, (pcm.size.toLong() * 1_000_000L) / sampleRate)
                EncodedAudioLoop(outputFormat, samples, computedDuration)
            } else null
        } catch (_: Exception) {
            null
        } finally {
            try {
                codec?.stop()
                codec?.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun drawLessonFrame(
        canvas: Canvas,
        w: Int,
        h: Int,
        lesson: AcademyLesson,
        studyBpm: Int,
        elapsedSec: Int,
        totalSec: Int,
        cycleBeat: Double,
        progress: Float,
        logoBitmap: Bitmap?
    ) {
        // Pure black base matching official EKS logo
        canvas.drawColor(Color.rgb(1, 1, 1))

        // Full-frame official EKS logo in the background (fit-centered)
        if (logoBitmap != null && !logoBitmap.isRecycled) {
            val scale = minOf(w.toFloat() / logoBitmap.width.toFloat(), h.toFloat() / logoBitmap.height.toFloat()) * 0.96f
            val drawW = logoBitmap.width * scale
            val drawH = logoBitmap.height * scale
            val left = (w - drawW) / 2f
            val top = (h - drawH) / 2f
            val logoPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                alpha = 205
            }
            canvas.drawBitmap(logoBitmap, null, RectF(left, top, left + drawW, top + drawH), logoPaint)
        }

        val scrimPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                intArrayOf(
                    Color.argb(185, 4, 6, 12),
                    Color.argb(105, 4, 6, 12),
                    Color.argb(180, 4, 6, 12)
                ),
                floatArrayOf(0f, 0.48f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), scrimPaint)

        // Header glass panel
        val headerRect = RectF(18f, 14f, w - 18f, 168f)
        canvas.drawRoundRect(headerRect, 14f, 14f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(165, 8, 10, 18)
        })
        canvas.drawRoundRect(headerRect, 14f, 14f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(115, 229, 185, 92)
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        })

        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(245, 204, 107)
            textSize = 11.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            setShadowLayer(4f, 0f, 1f, Color.argb(210, 0, 0, 0))
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(250, 246, 236)
            textSize = 21f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            setShadowLayer(5f, 0f, 2f, Color.argb(220, 0, 0, 0))
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(228, 232, 244)
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            setShadowLayer(4f, 0f, 1f, Color.argb(220, 0, 0, 0))
        }
        val tealPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(45, 212, 191)
            style = Paint.Style.FILL
        }

        val mmssNow = formatMmSs(elapsedSec)
        val mmssTotal = formatMmSs(totalSec)
        canvas.drawText(
            "EKS ACADEMY • ${lesson.genre.uppercase()} • ${lesson.level.uppercase()}",
            30f, 36f, goldPaint
        )
        val timerPaint = Paint(goldPaint).apply {
            textAlign = Paint.Align.RIGHT
            color = Color.rgb(45, 212, 191)
        }
        canvas.drawText("$mmssNow / $mmssTotal", w - 30f, 36f, timerPaint)

        canvas.drawText(lesson.title.take(44), 30f, 66f, titlePaint)

        val steps = lesson.videoSteps.ifEmpty { listOf(lesson.summary) }
        val slideIdx = (progress * steps.size).toInt().coerceIn(0, steps.lastIndex)
        val stepLines = wrapText("Chapter ${slideIdx + 1}/${steps.size}: ${steps[slideIdx]}", 64).take(3)
        stepLines.forEachIndexed { lineIdx, line ->
            canvas.drawText(line, 30f, 92f + lineIdx * 17f, bodyPaint)
        }

        canvas.drawText(
            "Key: ${lesson.keySignature}  •  Meter: ${lesson.timeSignature}  •  Normal Speed: $studyBpm BPM  •  Audio ON",
            30f, 156f, goldPaint
        )

        // Chord strip showing current chord in sync with audio
        val activeChord = if (lesson.chords.isNotEmpty()) {
            val chordIdx = ((cycleBeat / 2.0).toInt()) % lesson.chords.size
            lesson.chords[chordIdx]
        } else ""
        if (activeChord.isNotBlank()) {
            val pillRect = RectF(28f, 178f, 186f, 206f)
            canvas.drawRoundRect(pillRect, 8f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(190, 229, 185, 92)
            })
            canvas.drawText("NOW: $activeChord", 40f, 197f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(10, 12, 20)
                textSize = 13f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            })
        }

        // Animated 2-octave keyboard synced directly to live audio cycleBeat (RH gold, LH teal)
        val activeNotes = lesson.demoNotes.filter {
            cycleBeat >= it.startBeat - 0.05 && cycleBeat <= it.startBeat + it.durationBeats + 0.05
        }
        val activeRhMod = activeNotes.filter { it.hand != "LH" }.map { it.pitchMidi % 12 }.toSet()
        val activeLhMod = activeNotes.filter { it.hand == "LH" }.map { it.pitchMidi % 12 }.toSet()

        val kbTop = 216f
        val kbH = 98f
        val whiteCount = 14
        val keyW = (w - 56f) / whiteCount
        val whiteSemis = intArrayOf(0, 2, 4, 5, 7, 9, 11)
        for (i in 0 until whiteCount) {
            val left = 28f + i * keyW
            val semi = whiteSemis[i % 7]
            val isRh = semi in activeRhMod
            val isLh = semi in activeLhMod
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = when {
                    isRh -> Color.argb(245, 229, 185, 92)
                    isLh -> Color.argb(245, 45, 212, 191)
                    else -> Color.argb(218, 248, 245, 236)
                }
            }
            canvas.drawRoundRect(RectF(left + 1f, kbTop, left + keyW - 1f, kbTop + kbH), 4f, 4f, p)
        }
        val blackOffsets = mapOf(0 to 1, 1 to 3, 3 to 6, 4 to 8, 5 to 10, 7 to 1, 8 to 3, 10 to 6, 11 to 8, 12 to 10)
        for (i in 0 until whiteCount - 1) {
            val blackSemi = blackOffsets[i] ?: continue
            val left = 28f + (i + 0.68f) * keyW
            val isRh = blackSemi in activeRhMod
            val isLh = blackSemi in activeLhMod
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = when {
                    isRh -> Color.argb(245, 245, 204, 107)
                    isLh -> Color.argb(245, 45, 212, 191)
                    else -> Color.argb(240, 16, 20, 32)
                }
            }
            canvas.drawRoundRect(RectF(left, kbTop, left + keyW * 0.62f, kbTop + kbH * 0.62f), 3f, 3f, p)
        }

        // Bottom timeline progress bar with chapter dividers
        val barLeft = 28f
        val barRight = w - 28f
        val barW = barRight - barLeft
        canvas.drawRoundRect(RectF(barLeft, h - 26f, barRight, h - 16f), 5f, 5f, Paint().apply {
            color = Color.argb(185, 42, 48, 70)
        })
        canvas.drawRoundRect(RectF(barLeft, h - 26f, barLeft + barW * progress, h - 16f), 5f, 5f, tealPaint)
        for (c in 1 until steps.size) {
            val tx = barLeft + barW * (c.toFloat() / steps.size.toFloat())
            canvas.drawLine(tx, h - 28f, tx, h - 14f, Paint().apply {
                color = Color.argb(200, 250, 246, 236)
                strokeWidth = 1.4f
            })
        }
    }

    private fun formatMmSs(totalSec: Int): String {
        val m = totalSec / 60
        val s = totalSec % 60
        return String.format(java.util.Locale.US, "%d:%02d", m, s)
    }

    private fun wrapText(text: String, maxCharsPerLine: Int): List<String> {
        val words = text.split(Regex("\\s+"))
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (w in words) {
            if (current.isEmpty()) {
                current.append(w)
            } else if (current.length + 1 + w.length <= maxCharsPerLine) {
                current.append(' ').append(w)
            } else {
                lines.add(current.toString())
                current = StringBuilder(w)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }
}
