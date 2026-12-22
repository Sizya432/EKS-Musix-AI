package com.example.data

import android.util.Log
import com.example.audio.DeviceMediaSaver
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseStoppedException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.UnknownException
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException

private const val TAG = "AiMusicRepo"
private const val PRIMARY_TIMEOUT_MS = 45_000L
private const val FALLBACK_TIMEOUT_MS = 45_000L
const val MAX_INLINE_AUDIO_BYTES = 8 * 1024 * 1024 // ~10.6 MB base64, safely under 20 MB HTTP ceiling

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

class AiMusicRepository {

    private val transcriptionSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Song or transcription title"),
            "keySignature" to Schema.string(description = "Detected musical key e.g. C Major, A Minor, F# Minor, Eb Major"),
            "timeSignature" to Schema.string(description = "Detected time signature from strong/weak accents, pulse, and harmonic rhythm. Must be one of: 2/4, 3/4, 4/4, 5/4, 6/4, 2/2, 3/8, 5/8, 6/8, 7/8, 9/8, 12/8"),
            "tempoBpm" to Schema.integer(description = "Quarter-note tempo in BPM between 45 and 220"),
            "genre" to Schema.string(description = "Musical genre"),
            "durationSeconds" to Schema.double(description = "Transcribed duration in seconds"),
            "instruments" to Schema.array(items = Schema.string(), description = "Detected instruments"),
            "chords" to Schema.array(items = Schema.string(), description = "Chord symbol for EACH measure in exact order (one chord per measure matching the detected timeSignature barlines)"),
            "practiceTips" to Schema.array(items = Schema.string(), description = "Concrete musical practice & performance tips including how to count the detected time signature"),
            "notes" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "pitchMidi" to Schema.integer(description = "MIDI pitch 28 to 96"),
                        "startBeat" to Schema.double(description = "Quarter-note beat offset starting at 0.0, strictly aligned to measure boundaries of the detected timeSignature (e.g., 3/4 bars at 0,3,6; 6/8 bars at 0,3,6; 4/4 bars at 0,4,8; 5/4 bars at 0,5,10; 12/8 bars at 0,6,12)"),
                        "durationBeats" to Schema.double(description = "Note length in quarter-note beats (0.25 to 4.0; eighth=0.5, dotted-quarter=1.5, half=2.0, dotted-half=3.0)"),
                        "velocity" to Schema.integer(description = "Velocity 50 to 120"),
                        "hand" to Schema.enumeration(listOf("RH", "LH"), description = "Treble right hand RH or bass left hand LH")
                    )
                ),
                description = "Polyphonic Grand Staff piano-roll notes covering the requested duration (up to 200 concise notes across intro, verse, chorus, bridge, and outro: RH melody + LH chords/bass aligned to every measure)"
            )
        )
    )

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "question" to Schema.string(),
                        "options" to Schema.array(items = Schema.string()),
                        "correctIndex" to Schema.integer(description = "0-based index of the correct option"),
                        "explanation" to Schema.string()
                    )
                )
            )
        )
    )

    private fun transcriptionConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = transcriptionSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private fun quizConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = quizSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private fun textConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 2048
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private val primaryTranscribeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = transcriptionConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackTranscribeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = transcriptionConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val primaryQuizModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = quizConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackQuizModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = quizConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val primaryTutorModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = textConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackTutorModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = textConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        if (e is UnknownException) {
            val cause = e.cause
            val combined = "${e.message.orEmpty()} ${cause?.message.orEmpty()}".lowercase()
            if ("app check" in combined || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(combined)) return false
            return cause is IOException ||
                TRANSIENT_PHRASES.any { it in combined } ||
                "timeout" in combined || "eof" in combined || "reset" in combined || "connection" in combined
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient failure; failing over to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun transcribeMedia(
        userId: String,
        sourceLabel: String,
        sourceType: String,
        mediaBytes: ByteArray?,
        mimeType: String?,
        userNotes: String,
        languageName: String,
        maxSecondsLimit: Int?,
        mediaDurationSeconds: Double? = null
    ): TranscriptionRecord {
        val durationInstruction = if (maxSecondsLimit != null) {
            "IMPORTANT: This user's 1-week free trial has ended without an active Premium plan. Transcribe STRICTLY the first $maxSecondsLimit seconds ONLY and cap durationSeconds to <= $maxSecondsLimit.0. Ignore everything after ${maxSecondsLimit}.0s. Return 16 to 36 accurate notes strictly within 0.0s..${maxSecondsLimit}.0s."
        } else {
            val durHint = if (mediaDurationSeconds != null && mediaDurationSeconds > 2.0) {
                val secs = String.format(java.util.Locale.US, "%.1f", mediaDurationSeconds)
                "The uploaded media is approximately $secs seconds long. Transcribe the ENTIRE recording from 0.0s all the way to ${secs}s without cutting it short — cover intro, verse, chorus, bridge, and outro with accurate timing and set durationSeconds close to $secs."
            } else {
                "Transcribe the ENTIRE piece from start to finish with NO artificial time limit (all sections — intro, verse, chorus, bridge, and ending) without truncating early."
            }
            "LIMITLESS FULL-LENGTH TRANSCRIPTION (1-WEEK TRIAL / PREMIUM): $durHint Produce up to 200 expressive polyphonic notes (RH melody + LH chords/bass) distributed across the complete song timeline so the entire arrangement is represented cleanly without truncation."
        }

        val supportedInlineMime = mimeType?.let { DeviceMediaSaver.canonicalizeGeminiMimeType(it) }
        val canAttachInline = mediaBytes != null &&
            mediaBytes.isNotEmpty() &&
            mediaBytes.size <= MAX_INLINE_AUDIO_BYTES &&
            supportedInlineMime != null

        val promptText = buildString {
            appendLine("You are an elite conservatory music transcriber, arranger, and theorist.")
            appendLine("Source: $sourceLabel ($sourceType)")
            if (userNotes.isNotBlank()) appendLine("User notes/context: $userNotes")
            appendLine("Respond with text fields (title, genre, practiceTips) in $languageName.")
            appendLine("CRITICAL METER DETECTION: Carefully detect the piece's exact TIME SIGNATURE from downbeat accents, bass groove, snare/kick cycle, and chord-change periodicity (e.g., 4/4, 3/4 waltz, 6/8 swaying compound duple, 12/8 slow blues/gospel/afrobeat, 5/4 asymmetric 3+2, 7/8 asymmetric 2+2+3, 2/4 march, 9/8 compound triple).")
            appendLine("STRICT MEASURE ALIGNMENT FOR FULL SHEET MUSIC: Express every note's startBeat and durationBeats in quarter-note beats aligned cleanly to the detected timeSignature measures:")
            appendLine("- 4/4 = 4.0 beats/bar (bars start at 0, 4, 8, 12...)")
            appendLine("- 3/4 = 3.0 beats/bar (bars start at 0, 3, 6, 9...)")
            appendLine("- 6/8 = 3.0 quarter-beats/bar (6 eighth notes = 0.5 each; emphasize beats 0.0 and 1.5)")
            appendLine("- 12/8 = 6.0 quarter-beats/bar (12 eighth notes; emphasize beats 0.0, 1.5, 3.0, 4.5)")
            appendLine("- 5/4 = 5.0 beats/bar (grouped 3+2); 7/8 = 3.5 quarter-beats/bar (grouped 2+2+3); 2/4 = 2.0 beats/bar")
            appendLine("Return one chord symbol per measure in `chords`, and explain in `practiceTips` how the player should feel/count the detected time signature.")
            appendLine("Generate musically coherent, consonant, playable RH (pitchMidi 58-84) and LH (pitchMidi 36-57) notes matching the keySignature, chords, and barlines.")
            appendLine(durationInstruction)
            if (canAttachInline) {
                appendLine("Listen closely to the attached media from beginning to end and transcribe its actual melody, rhythm, time signature, tempo, key, and harmony.")
            } else {
                appendLine("Because raw audio bytes were not attached (remote social URL or large/unsupported container), produce a realistic, stylistically authentic full-structure transcription inferred from the title/link/description and note that in practiceTips.")
            }
        }

        val inputContent = content {
            if (canAttachInline && mediaBytes != null && supportedInlineMime != null) {
                inlineData(mediaBytes, supportedInlineMime)
            }
            text(promptText)
        }

        val jsonText = runWithFallback(primaryTranscribeModel, fallbackTranscribeModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(inputContent).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }

        if (jsonText.isBlank()) throw IllegalStateException("AI returned an empty transcription.")

        val obj = try {
            JSONObject(stripJsonFences(jsonText))
        } catch (je: JSONException) {
            throw IllegalStateException("Transcription response was cut off before finishing. Please try a shorter clip or retry.", je)
        }
        val rawNotes = obj.optJSONArray("notes") ?: JSONArray()
        val bpm = obj.optLong("tempoBpm", 112L).coerceIn(40L, 240L)
        val maxBeatLimit = maxSecondsLimit?.let { (it * bpm) / 60.0 }

        val parsedNotes = mutableListOf<NoteEvent>()
        for (i in 0 until rawNotes.length()) {
            val n = rawNotes.optJSONObject(i) ?: continue
            val startBeat = n.optDouble("startBeat", 0.0).coerceAtLeast(0.0)
            if (maxBeatLimit != null && startBeat > maxBeatLimit) continue
            val durationBeats = n.optDouble("durationBeats", 0.5).coerceIn(0.25, 8.0)
            parsedNotes.add(
                NoteEvent(
                    pitchMidi = n.optInt("pitchMidi", 60).coerceIn(24, 100),
                    startBeat = startBeat,
                    durationBeats = durationBeats,
                    velocity = n.optInt("velocity", 92).coerceIn(40, 127),
                    hand = if (n.optString("hand") == "LH") "LH" else "RH"
                )
            )
        }
        val sortedNoteEvents = parsedNotes
            .sortedBy { it.startBeat }
            .take(450)
        val sortedNotes = sortedNoteEvents.map { it.toMap() }

        val rawTimeSig = obj.optString("timeSignature", "").trim()
        val detectedTimeSig = if (rawTimeSig.isNotBlank() && Regex("^\\s*(\\d{1,2}/\\d{1,2}|[Cc]|cut|¢)\\s*$").matches(rawTimeSig)) {
            normalizeTimeSignature(rawTimeSig)
        } else {
            inferTimeSignatureFromNotes(sortedNoteEvents)
        }

        val instruments = obj.optJSONArray("instruments").toStringList(16)
            .ifEmpty { listOf("Grand Piano") }
        val chords = obj.optJSONArray("chords").toStringList(64)
            .ifEmpty { listOf("C", "G", "Am", "F") }
        val tips = obj.optJSONArray("practiceTips").toStringList(12)
            .ifEmpty { listOf("Count carefully in $detectedTimeSig (${meterSubdivisionLabel(detectedTimeSig)}) hands separately before combining.") }

        val inferredFromNotes = sortedNoteEvents.maxOfOrNull {
            ((it.startBeat + it.durationBeats) * 60.0) / bpm
        } ?: 16.0
        val rawDur = obj.optDouble("durationSeconds", inferredFromNotes)
            .let { d -> maxOf(d, inferredFromNotes, mediaDurationSeconds ?: 0.0) }
            .coerceIn(4.0, 14400.0)
        val finalDur = if (maxSecondsLimit != null) minOf(rawDur, maxSecondsLimit.toDouble()) else rawDur

        return TranscriptionRecord(
            userId = userId,
            title = obj.optString("title", "Transcribed Arrangement").take(120),
            sourceLabel = sourceLabel.take(260),
            sourceType = if (sourceType in listOf("local", "social", "demo")) sourceType else "demo",
            keySignature = obj.optString("keySignature", "C Major").take(28),
            timeSignature = detectedTimeSig,
            tempoBpm = bpm,
            genre = obj.optString("genre", "Contemporary").take(50),
            durationSeconds = finalDur,
            previewOnly = maxSecondsLimit != null,
            instruments = instruments,
            chords = chords,
            practiceTips = tips,
            notes = sortedNotes
        )
    }

    suspend fun askAcademyTutor(
        question: String,
        courseContext: String,
        languageName: String
    ): String {
        val prompt = """
            You are a world-class conservatory music professor and multi-instrumentalist.
            Course context: $courseContext
            Respond clearly and encouragingly in $languageName.
            Give actionable theory, harmony, fingerings, rhythm counting, and a short practice drill.
            Student question: $question
        """.trimIndent()
        return runWithFallback(primaryTutorModel, fallbackTutorModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val d = chunk.text
                if (!d.isNullOrEmpty()) sb.append(d)
            }
            sb.toString()
        }.ifBlank { throw IllegalStateException("AI professor returned an empty answer.") }
    }

    suspend fun generateBonusQuiz(
        topic: String,
        genre: String,
        languageName: String
    ): List<QuizQuestion> {
        val prompt = """
            Create 4 conservatory-level multiple-choice music theory & practical ear/rhythm quiz questions on "$topic" ($genre).
            Write strictly in $languageName. Each question must have exactly 4 distinct options and a clear explanation.
        """.trimIndent()
        val jsonText = runWithFallback(primaryQuizModel, fallbackQuizModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }
        val obj = JSONObject(stripJsonFences(jsonText))
        val arr = obj.optJSONArray("questions") ?: return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            val q = arr.optJSONObject(i) ?: return@mapNotNull null
            val opts = q.optJSONArray("options").toStringList(4)
            if (opts.size < 2) return@mapNotNull null
            QuizQuestion(
                question = q.optString("question"),
                options = opts,
                correctIndex = q.optInt("correctIndex", 0).coerceIn(0, opts.lastIndex),
                explanation = q.optString("explanation")
            )
        }
    }

    private fun stripJsonFences(raw: String): String {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("```")) return trimmed
        return trimmed
            .removePrefix("```json")
            .removePrefix("```JSON")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
    }

    private fun JSONArray?.toStringList(max: Int): List<String> {
        if (this == null) return emptyList()
        val out = mutableListOf<String>()
        for (i in 0 until minOf(length(), max)) {
            val s = optString(i).trim()
            if (s.isNotEmpty()) out.add(s)
        }
        return out
    }

    companion object {
        fun describeAiFailure(e: Throwable): String {
            val msg = e.message.orEmpty()
            val cause = e.cause
            val causeMsg = cause?.message.orEmpty()
            val combined = "$msg $causeMsg".lowercase()

            return when {
                e is TimeoutCancellationException || e is RequestTimeoutException || "timeout" in combined ->
                    "Upload timed out. Check your connection or try a shorter audio clip (under 8 MB)."
                e is QuotaExceededException || "quota" in combined || "429" in combined ->
                    "AI service is temporarily busy (rate limit). Please wait a moment and try again."
                e is ResponseStoppedException ->
                    "The song was too dense for one pass. Please try a shorter clip or retry."
                "app check" in combined || "403" in combined || "attestation" in combined ->
                    "Security verification (App Check) failed (${causeMsg.ifBlank { "HTTP 403" }}). Ensure you are on the latest installed build."
                "413" in combined || "payload too large" in combined || "request entity too large" in combined ->
                    "Uploaded media is too large for inline analysis. Try a compressed MP3/M4A file under 8 MB."
                "mime" in combined || "unsupported" in combined && "format" in combined ->
                    "Unsupported media format. Convert to MP3, M4A, WAV, or MP4 and try again."
                cause is IOException || "eof" in combined || "connection reset" in combined || "unable to resolve host" in combined ->
                    "Network dropped during media upload (${cause?.javaClass?.simpleName ?: "IO"}). Check your internet and retry."
                e is UnknownException && cause != null -> {
                    val detail = causeMsg.take(110).ifBlank { cause.javaClass.simpleName }
                    "Upload analysis failed: $detail"
                }
                msg.isNotBlank() && !msg.equals("Something unexpected happened.", ignoreCase = true) -> msg.take(160)
                causeMsg.isNotBlank() -> "Upload analysis failed: ${causeMsg.take(120)}"
                else -> "Upload analysis failed (${e.javaClass.simpleName}). Try a smaller MP3/M4A clip and check your connection."
            }
        }
    }
}
