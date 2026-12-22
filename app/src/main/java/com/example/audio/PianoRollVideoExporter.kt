package com.example.audio

import android.content.ContentValues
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
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.R
import com.example.data.NoteEvent
import com.example.data.isBlackKey
import com.example.data.parseTimeSignature
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.floor

private const val FIRST_MIDI = 21 // A0
private const val LAST_MIDI = 108 // C8
private val WHITE_MIDIS: List<Int> = (FIRST_MIDI..LAST_MIDI).filter { !isBlackKey(it) }
private val BLACK_KEY_AFTER_WHITE: Map<Int, Int> = buildMap {
    for (idx in WHITE_MIDIS.indices) {
        val m = WHITE_MIDIS[idx]
        if (m < LAST_MIDI && isBlackKey(m + 1)) {
            put(idx, m + 1)
        }
    }
}

/**
 * Renders a downloadable H.264 MP4 video of the full 88-key Piano Roll
 * with the official EKS logo in the background and synchronized 44.1 kHz
 * AAC grand-piano playback sound.
 */
object PianoRollVideoExporter {

    private const val WIDTH = 640
    private const val HEIGHT = 360
    private const val FPS = 15
    private const val VIDEO_BITRATE = 1_400_000
    private const val AUDIO_BITRATE = 96_000
    private const val MAX_VIDEO_SECONDS = 180.0

    fun exportPianoRollMp4(
        context: Context,
        title: String,
        keySignature: String,
        timeSignature: String,
        tempoBpm: Int,
        notes: List<NoteEvent>
    ): Result<File> {
        val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeTitle = title.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(32).ifBlank { "piano_roll" }
        val outputFile = File(outDir, "EKS_${safeTitle}_piano_roll.mp4")
        if (outputFile.exists()) outputFile.delete()

        val safeBpm = tempoBpm.coerceIn(40, 240)
        val beatsPerSec = safeBpm / 60.0
        val maxBeat = notes.maxOfOrNull { it.startBeat + it.durationBeats } ?: 8.0
        val totalSeconds = ((maxBeat / beatsPerSec) + 1.4).coerceIn(4.0, MAX_VIDEO_SECONDS)
        val totalFrames = (totalSeconds * FPS).toInt().coerceAtLeast(FPS * 4)
        val (tsNum, tsDen) = parseTimeSignature(timeSignature)
        val beatsPerMeasure = tsNum.toDouble() * (4.0 / tsDen.toDouble())

        var logoBitmap: Bitmap? = null
        var videoEncoder: MediaCodec? = null
        var muxer: MediaMuxer? = null
        var muxerStarted = false

        return try {
            logoBitmap = try {
                BitmapFactory.decodeResource(context.resources, R.drawable.eks_logo_official)
            } catch (_: Exception) {
                null
            }

            // 1. Pre-synthesize exact 44.1 kHz piano-roll audio matching the visual timeline
            val pcm = PianoSynthEngine.synthesizeToPcm(
                notes = notes,
                tempoBpm = safeBpm,
                sampleRate = PianoSynthEngine.SAMPLE_RATE,
                maxSeconds = totalSeconds
            )

            // 2. Encode audio to AAC buffer chunks (best-effort; falls back cleanly to video-only if unsupported)
            val encodedAudio = encodePcmToAac(pcm, PianoSynthEngine.SAMPLE_RATE)

            // 3. Configure H.264 video encoder
            val videoFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, WIDTH, HEIGHT).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, VIDEO_BITRATE)
                setInteger(MediaFormat.KEY_FRAME_RATE, FPS)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2)
            }
            videoEncoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            videoEncoder.configure(videoFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            val inputSurface = videoEncoder.createInputSurface()
            videoEncoder.start()

            muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            var videoTrackIndex = -1
            var audioTrackIndex = -1
            val frameDurationUs = 1_000_000L / FPS
            var emittedVideoFrames = 0L
            var nextAudioIdx = 0
            val bufferInfo = MediaCodec.BufferInfo()
            val pendingVideoSamples = mutableListOf<Pair<ByteArray, MediaCodec.BufferInfo>>()
            var outputVideoFormat: MediaFormat? = null

            fun flushAudioUpTo(maxPtsUs: Long) {
                if (!muxerStarted || encodedAudio == null || audioTrackIndex < 0) return
                while (nextAudioIdx < encodedAudio.samples.size) {
                    val chunk = encodedAudio.samples[nextAudioIdx]
                    if (chunk.info.presentationTimeUs > maxPtsUs) break
                    muxer?.writeSampleData(audioTrackIndex, ByteBuffer.wrap(chunk.data), chunk.info)
                    nextAudioIdx++
                }
            }

            fun tryStartMuxer() {
                if (muxerStarted) return
                val vf = outputVideoFormat ?: return
                videoTrackIndex = muxer!!.addTrack(vf)
                if (encodedAudio != null) {
                    audioTrackIndex = muxer!!.addTrack(encodedAudio.format)
                }
                muxer!!.start()
                muxerStarted = true
                // Flush any early video samples buffered while waiting for format, interleaved with audio
                for ((bytes, info) in pendingVideoSamples) {
                    flushAudioUpTo(info.presentationTimeUs)
                    muxer!!.writeSampleData(videoTrackIndex, ByteBuffer.wrap(bytes), info)
                }
                pendingVideoSamples.clear()
            }

            fun drainVideo(endOfStream: Boolean) {
                if (endOfStream) videoEncoder?.signalEndOfInputStream()
                var emptyRetries = 0
                while (true) {
                    val idx = videoEncoder?.dequeueOutputBuffer(bufferInfo, 10_000L) ?: break
                    when {
                        idx == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                            if (!endOfStream) break
                            emptyRetries++
                            if (emptyRetries > 300) break
                        }
                        idx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            emptyRetries = 0
                            outputVideoFormat = videoEncoder?.outputFormat
                            tryStartMuxer()
                        }
                        idx >= 0 -> {
                            emptyRetries = 0
                            val data = videoEncoder?.getOutputBuffer(idx)
                            if (data != null && (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && bufferInfo.size > 0) {
                                data.position(bufferInfo.offset)
                                data.limit(bufferInfo.offset + bufferInfo.size)
                                val normalizedPtsUs = emittedVideoFrames * frameDurationUs
                                emittedVideoFrames++
                                if (muxerStarted) {
                                    flushAudioUpTo(normalizedPtsUs)
                                    val fixedInfo = MediaCodec.BufferInfo().apply {
                                        set(bufferInfo.offset, bufferInfo.size, normalizedPtsUs, bufferInfo.flags)
                                    }
                                    muxer?.writeSampleData(videoTrackIndex, data, fixedInfo)
                                } else {
                                    val copy = ByteArray(bufferInfo.size)
                                    data.get(copy)
                                    val infoCopy = MediaCodec.BufferInfo().apply {
                                        set(0, copy.size, normalizedPtsUs, bufferInfo.flags)
                                    }
                                    pendingVideoSamples.add(copy to infoCopy)
                                }
                            }
                            videoEncoder?.releaseOutputBuffer(idx, false)
                            if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break
                        }
                    }
                }
            }

            for (frame in 0 until totalFrames) {
                val tSec = frame.toDouble() / FPS.toDouble()
                val beat = tSec * beatsPerSec
                val canvas = inputSurface.lockCanvas(null)
                drawPianoRollFrame(
                    canvas = canvas,
                    w = WIDTH,
                    h = HEIGHT,
                    title = title,
                    keySignature = keySignature,
                    timeSignature = timeSignature,
                    tempoBpm = safeBpm,
                    tsNum = tsNum,
                    beatsPerMeasure = beatsPerMeasure,
                    notes = notes,
                    playheadBeat = beat,
                    progress = (frame.toFloat() / (totalFrames - 1).coerceAtLeast(1)).coerceIn(0f, 1f),
                    logoBitmap = logoBitmap
                )
                inputSurface.unlockCanvasAndPost(canvas)
                drainVideo(false)
            }
            drainVideo(true)

            // Flush any remaining encoded AAC audio chunks cleanly
            flushAudioUpTo(Long.MAX_VALUE)

            videoEncoder.stop()
            videoEncoder.release()
            videoEncoder = null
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
                videoEncoder?.stop()
                videoEncoder?.release()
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

    /**
     * Saves an MP4 file directly into the device Gallery/Movies folder (`Movies/EKS Music`)
     * on Android 10+ with zero storage permissions required.
     */
    fun saveMp4ToMoviesIfSupported(context: Context, sourceFile: File, displayFileName: String): Result<String?> =
        DeviceMediaSaver.saveFileToMovies(context, sourceFile, displayFileName)

    private data class EncodedSample(val data: ByteArray, val info: MediaCodec.BufferInfo)
    private data class EncodedAudioTrack(val format: MediaFormat, val samples: List<EncodedSample>)

    private fun encodePcmToAac(pcm: ShortArray, sampleRate: Int): EncodedAudioTrack? {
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
            val bytesPerSample = 2

            while (!outputDone) {
                if (!inputDone) {
                    val inIdx = codec.dequeueInputBuffer(10_000L)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)!!
                        inBuf.clear()
                        val maxShorts = inBuf.remaining() / bytesPerSample
                        val remainingShorts = pcm.size - sampleOffset
                        if (remainingShorts <= 0) {
                            val ptsUs = (sampleOffset.toLong() * 1_000_000L) / sampleRate
                            codec.queueInputBuffer(inIdx, 0, 0, ptsUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            val count = minOf(maxShorts, remainingShorts)
                            inBuf.order(ByteOrder.LITTLE_ENDIAN)
                            val shortBuf = inBuf.asShortBuffer()
                            shortBuf.put(pcm, sampleOffset, count)
                            val ptsUs = (sampleOffset.toLong() * 1_000_000L) / sampleRate
                            codec.queueInputBuffer(inIdx, 0, count * bytesPerSample, ptsUs, 0)
                            sampleOffset += count
                        }
                    }
                }

                val outIdx = codec.dequeueOutputBuffer(info, 10_000L)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        outputFormat = codec.outputFormat
                    }
                    outIdx >= 0 -> {
                        val outBuf = codec.getOutputBuffer(outIdx)
                        if (outBuf != null && (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && info.size > 0) {
                            outBuf.position(info.offset)
                            outBuf.limit(info.offset + info.size)
                            val copy = ByteArray(info.size)
                            outBuf.get(copy)
                            val infoCopy = MediaCodec.BufferInfo().apply {
                                set(0, copy.size, info.presentationTimeUs, info.flags)
                            }
                            samples.add(EncodedSample(copy, infoCopy))
                        }
                        codec.releaseOutputBuffer(outIdx, false)
                        if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            outputDone = true
                        }
                    }
                }
            }

            if (outputFormat != null && samples.isNotEmpty()) {
                EncodedAudioTrack(outputFormat, samples)
            } else {
                null
            }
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

    private fun drawPianoRollFrame(
        canvas: Canvas,
        w: Int,
        h: Int,
        title: String,
        keySignature: String,
        timeSignature: String,
        tempoBpm: Int,
        tsNum: Int,
        beatsPerMeasure: Double,
        notes: List<NoteEvent>,
        playheadBeat: Double,
        progress: Float,
        logoBitmap: Bitmap?
    ) {
        // 1. Deep black base matching official EKS logo
        canvas.drawColor(Color.rgb(1, 1, 1))

        // 2. Full-frame official EKS logo in the background (fitCenter, zero cropping)
        if (logoBitmap != null && !logoBitmap.isRecycled) {
            val scale = minOf(w.toFloat() / logoBitmap.width.toFloat(), (h - 70f) / logoBitmap.height.toFloat()) * 0.94f
            val drawW = logoBitmap.width * scale
            val drawH = logoBitmap.height * scale
            val left = (w - drawW) / 2f
            val top = ((h - 78f) - drawH) / 2f + 16f
            val logoPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                alpha = 180
            }
            canvas.drawBitmap(logoBitmap, null, RectF(left, top, left + drawW, top + drawH), logoPaint)
        }

        // Subtle dark veil so falling note bars pop cleanly above the glowing logo
        val scrimPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                intArrayOf(
                    Color.argb(175, 4, 6, 12),
                    Color.argb(85, 4, 6, 12),
                    Color.argb(145, 4, 6, 12)
                ),
                floatArrayOf(0f, 0.45f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), scrimPaint)

        // 3. HUD Header Strip
        val hudPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(165, 8, 11, 20) }
        canvas.drawRect(0f, 0f, w.toFloat(), 48f, hudPaint)
        val goldText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(245, 204, 107)
            textSize = 11f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val titleText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(248, 245, 236)
            textSize = 16f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val metaText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(45, 212, 191)
            textSize = 11f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val currentBar = (playheadBeat / beatsPerMeasure).toInt() + 1
        val currentBeat = (floor(playheadBeat % beatsPerMeasure).toInt() + 1).coerceIn(1, maxOf(1, tsNum))
        canvas.drawText(title.take(36), 16f, 24f, titleText)
        canvas.drawText("$keySignature • $timeSignature • $tempoBpm BPM • Bar $currentBar Beat $currentBeat/$tsNum", 16f, 40f, metaText)
        canvas.drawText("EKS 88-KEY ROLL", w - 118f, 24f, goldText)

        // 4. Scrolling Note Waterfall (y = 48..272)
        val rollTop = 48f
        val rollBottom = h - 84f
        val rollH = rollBottom - rollTop
        val whiteW = w.toFloat() / WHITE_MIDIS.size
        val visibleWindowBeats = 8.0

        val activeRh = mutableSetOf<Int>()
        val activeLh = mutableSetOf<Int>()
        for (n in notes) {
            if (playheadBeat >= n.startBeat - 0.03 && playheadBeat <= (n.startBeat + n.durationBeats + 0.03)) {
                if (n.hand == "LH") activeLh.add(n.pitchMidi) else activeRh.add(n.pitchMidi)
            }
        }

        // Subtle octave guide lines
        val gridPaint = Paint().apply {
            color = Color.argb(65, 90, 110, 150)
            strokeWidth = 0.8f
        }
        for (i in WHITE_MIDIS.indices) {
            if (WHITE_MIDIS[i] % 12 == 0) {
                val x = i * whiteW
                canvas.drawLine(x, rollTop, x, rollBottom, gridPaint)
            }
        }

        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (n in notes) {
            val relStart = n.startBeat - playheadBeat
            val relEnd = relStart + n.durationBeats
            if (relEnd < -0.15 || relStart > visibleWindowBeats) continue
            val xCenter = midiToX(n.pitchMidi, whiteW)
            val barW = if (isBlackKey(n.pitchMidi)) whiteW * 0.68f else whiteW * 0.90f
            val yBottom = rollBottom - ((relStart / visibleWindowBeats).toFloat() * rollH)
            val yTop = rollBottom - ((relEnd / visibleWindowBeats).toFloat() * rollH)
            val clampedTop = yTop.coerceIn(rollTop, rollBottom)
            val clampedBottom = yBottom.coerceIn(rollTop, rollBottom)
            val barH = (clampedBottom - clampedTop).coerceAtLeast(4f)
            val active = (n.pitchMidi in activeRh || n.pitchMidi in activeLh) && relStart <= 0.05
            barPaint.color = when {
                active -> Color.rgb(255, 255, 255)
                n.hand == "LH" -> Color.argb(235, 45, 212, 191)
                else -> Color.argb(235, 229, 185, 92)
            }
            canvas.drawRoundRect(
                RectF(xCenter - barW / 2f, clampedTop, xCenter + barW / 2f, clampedTop + barH),
                3f, 3f, barPaint
            )
        }

        // Golden strike line
        canvas.drawLine(0f, rollBottom, w.toFloat(), rollBottom, Paint().apply {
            color = Color.rgb(245, 204, 107)
            strokeWidth = 3f
        })

        // 5. Full 88-Key Piano Keyboard (y = rollBottom..h - 10)
        val kbH = 74f
        val blackW = whiteW * 0.64f
        val blackH = kbH * 0.58f
        val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val keyBorder = Paint().apply {
            color = Color.rgb(40, 46, 66)
            style = Paint.Style.STROKE
            strokeWidth = 0.7f
        }
        for (i in WHITE_MIDIS.indices) {
            val m = WHITE_MIDIS[i]
            val x = i * whiteW
            keyPaint.color = when {
                m in activeRh -> Color.rgb(245, 204, 107)
                m in activeLh -> Color.rgb(45, 212, 191)
                m == 60 -> Color.rgb(255, 240, 204)
                else -> Color.rgb(246, 243, 235)
            }
            canvas.drawRect(x, rollBottom, x + whiteW, rollBottom + kbH, keyPaint)
            canvas.drawRect(x, rollBottom, x + whiteW, rollBottom + kbH, keyBorder)
        }
        for ((whiteIdx, blackMidi) in BLACK_KEY_AFTER_WHITE) {
            val x = (whiteIdx + 1) * whiteW - blackW / 2f
            keyPaint.color = when {
                blackMidi in activeRh -> Color.rgb(245, 204, 107)
                blackMidi in activeLh -> Color.rgb(45, 212, 191)
                else -> Color.rgb(18, 22, 34)
            }
            canvas.drawRoundRect(RectF(x, rollBottom, x + blackW, rollBottom + blackH), 2f, 2f, keyPaint)
        }

        // 6. Progress bar at very bottom
        val barTop = h - 8f
        canvas.drawRect(0f, barTop, w.toFloat(), h.toFloat(), Paint().apply { color = Color.rgb(24, 30, 46) })
        canvas.drawRect(0f, barTop, w.toFloat() * progress, h.toFloat(), Paint().apply { color = Color.rgb(45, 212, 191) })
    }

    private fun midiToX(midi: Int, whiteW: Float): Float {
        val clamped = midi.coerceIn(FIRST_MIDI, LAST_MIDI)
        if (!isBlackKey(clamped)) {
            val idx = WHITE_MIDIS.indexOf(clamped).coerceAtLeast(0)
            return (idx + 0.5f) * whiteW
        }
        val lowerIdx = WHITE_MIDIS.indexOf(clamped - 1).coerceAtLeast(0)
        return (lowerIdx + 1f) * whiteW
    }
}
