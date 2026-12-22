package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "AiMusicRepo"
private const val PRIMARY_TIMEOUT_MS = 60_000L
private const val FALLBACK_TIMEOUT_MS = 90_000L
private const val MAX_INLINE_BYTES = 14 * 1024 * 1024 // keep safely under 20MB inline limit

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
            "keySignature" to Schema.string(description = "Detected musical key e.g. C Major, A Minor, F# Minor"),
            "timeSignature" to Schema.string(description = "Automatic detected time signature from the piece perspective e.g. 4/4, 3/4, 6/8, 5/4, 7/8, 12/8, 2/4"),
            "tempoBpm" to Schema.integer(description = "Tempo in BPM between 45 and 220"),
            "genre" to Schema.string(description = "Musical genre"),
            "durationSeconds" to Schema.double(description = "Transcribed duration in seconds"),
            "instruments" to Schema.array(items = Schema.string(), description = "Detected instruments"),
            "chords" to Schema.array(items = Schema.string(), description = "Measure chord symbols"),
            "practiceTips" to Schema.array(items = Schema.string(), description = "Concrete musical practice & performance tips"),
            "notes" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "pitchMidi" to Schema.integer(description = "MIDI pitch 28 to 96"),
                        "startBeat" to Schema.double(description = "Beat offset starting at 0.0"),
                        "durationBeats" to Schema.double(description = "Note length in beats (0.25 to 4.0)"),
                        "velocity" to Schema.integer(description = "Velocity 50 to 120"),
                        "hand" to Schema.enumeration(listOf("RH", "LH"), description = "Treble right hand RH or bass left hand LH")
                    )
                ),
                description = "Polyphonic piano-roll notes covering the requested duration (up to 420 notes for full-length Premium songs: melody + chords + bass across all sections)"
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
        maxOutputTokens = 16384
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
            "LIMITLESS FULL-LENGTH TRANSCRIPTION (1-WEEK TRIAL / PREMIUM): $durHint Produce up to 420 expressive polyphonic notes (RH melody + LH chords/bass) spanning the complete song timeline accurately."
        }

        val supportedInlineMime = mimeType?.lowercase()?.takeIf {
            it.startsWith("audio/") || it.startsWith("video/")
        }
        val canAttachInline = mediaBytes != null &&
            mediaBytes.isNotEmpty() &&
            mediaBytes.size <= MAX_INLINE_BYTES &&
            supportedInlineMime != null

        val promptText = buildString {
            appendLine("You are an elite conservatory music transcriber, arranger, and theorist.")
            appendLine("Source: $sourceLabel ($sourceType)")
            if (userNotes.isNotBlank()) appendLine("User notes/context: $userNotes")
            appendLine("Respond with text fields (title, genre, practiceTips) in $languageName.")
            appendLine("Automatically detect the most accurate TIME SIGNATURE from this piece's rhythmic perspective (e.g., 4/4, 3/4, 6/8, 12/8, 5/4, 7/8, 2/4).")
            appendLine("Generate musically coherent, consonant, playable RH (pitchMidi 58-84) and LH (pitchMidi 36-57) notes matching the keySignature and chords.")
            appendLine(durationInstruction)
            if (canAttachInline) {
                appendLine("Listen closely to the attached media from beginning to end and transcribe its actual melody, rhythm, tempo, key, and harmony.")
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

        val obj = JSONObject(jsonText)
        val rawNotes = obj.optJSONArray("notes") ?: JSONArray()
        val bpm = obj.optLong("tempoBpm", 112L).coerceIn(40L, 240L)
        val maxBeatLimit = maxSecondsLimit?.let { (it * bpm) / 60.0 }

        val parsedNotes = mutableListOf<Map<String, Any>>()
        for (i in 0 until rawNotes.length()) {
            val n = rawNotes.getJSONObject(i)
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
                ).toMap()
            )
        }
        val sortedNotes = parsedNotes
            .sortedBy { (it["startBeat"] as? Number)?.toDouble() ?: 0.0 }
            .take(450)

        val instruments = obj.optJSONArray("instruments").toStringList(16)
            .ifEmpty { listOf("Grand Piano") }
        val chords = obj.optJSONArray("chords").toStringList(56)
            .ifEmpty { listOf("C", "G", "Am", "F") }
        val tips = obj.optJSONArray("practiceTips").toStringList(12)
            .ifEmpty { listOf("Practice hands separately at 70% tempo before combining.") }

        val inferredFromNotes = sortedNotes.maxOfOrNull {
            val sb = (it["startBeat"] as? Number)?.toDouble() ?: 0.0
            val db = (it["durationBeats"] as? Number)?.toDouble() ?: 0.5
            ((sb + db) * 60.0) / bpm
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
            timeSignature = obj.optString("timeSignature", "4/4").take(10),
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
        val obj = JSONObject(jsonText)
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

    private fun JSONArray?.toStringList(max: Int): List<String> {
        if (this == null) return emptyList()
        val out = mutableListOf<String>()
        for (i in 0 until minOf(length(), max)) {
            val s = optString(i).trim()
            if (s.isNotEmpty()) out.add(s)
        }
        return out
    }
}
