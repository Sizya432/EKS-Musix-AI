package com.example.data

import android.util.Log
import com.example.audio.DeviceMediaSaver
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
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
private const val UNARY_RETRY_TIMEOUT_MS = 45_000L
const val MAX_INLINE_AUDIO_BYTES = 8 * 1024 * 1024 // ~10.6 MB base64, safely under 20 MB HTTP ceiling

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val AUTH_OR_APPCHECK_HTTP_REGEX = Regex("\\b(?:401|403)\\b")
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

    // Kept flat and free of Schema.enumeration so structured JSON works reliably across Gemini models
    private val transcriptionSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Song or transcription title"),
            "keySignature" to Schema.string(description = "Detected musical key e.g. C Major, A Minor, F# Minor, Eb Major"),
            "timeSignature" to Schema.string(description = "Detected time signature. One of: 2/4, 3/4, 4/4, 5/4, 6/4, 2/2, 3/8, 5/8, 6/8, 7/8, 9/8, 12/8"),
            "tempoBpm" to Schema.integer(description = "Quarter-note tempo in BPM between 45 and 220"),
            "genre" to Schema.string(description = "Musical genre"),
            "durationSeconds" to Schema.double(description = "Transcribed duration in seconds"),
            "instruments" to Schema.array(items = Schema.string(), description = "Detected instruments"),
            "chords" to Schema.array(items = Schema.string(), description = "Chord symbol for EACH measure in exact order matching the detected timeSignature"),
            "practiceTips" to Schema.array(items = Schema.string(), description = "Practice tips including how to count the detected time signature"),
            "notes" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "pitchMidi" to Schema.integer(description = "MIDI pitch 28 to 96"),
                        "startBeat" to Schema.double(description = "Quarter-note beat offset starting at 0.0 aligned to measure boundaries"),
                        "durationBeats" to Schema.double(description = "Note length in quarter-note beats (0.25 to 4.0)"),
                        "velocity" to Schema.integer(description = "Velocity 50 to 120"),
                        "hand" to Schema.string(description = "Must be RH (treble right hand) or LH (bass left hand)")
                    )
                ),
                description = "Up to 180 concise polyphonic Grand Staff notes covering intro, verse, chorus, bridge, and outro"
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

    private fun plainJsonTranscriptionConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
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

    private val fallbackPlainJsonModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = plainJsonTranscriptionConfig(ThinkingLevel.MINIMAL)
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

    private fun fullErrorText(e: Throwable): String {
        val sb = StringBuilder()
        var cur: Throwable? = e
        var depth = 0
        while (cur != null && depth < 5) {
            if (sb.isNotEmpty()) sb.append(" | ")
            sb.append(cur.javaClass.simpleName)
            val m = cur.message?.trim()
            if (!m.isNullOrEmpty()) sb.append(": ").append(m)
            cur = cur.cause
            depth++
        }
        return sb.toString()
    }

    private fun isAuthOrAppCheckError(e: Throwable): Boolean {
        val text = fullErrorText(e).lowercase()
        return "app check" in text ||
            "attestation" in text ||
            "api key not valid" in text ||
            AUTH_OR_APPCHECK_HTTP_REGEX.containsMatchIn(text)
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (isAuthOrAppCheckError(e)) return false
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = fullErrorText(e).lowercase()
            if (Regex("\\b400\\b").containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        if (e is UnknownException) {
            val msg = fullErrorText(e).lowercase()
            if (Regex("\\b400\\b").containsMatchIn(msg)) return false
            return true
        }
        return false
    }

    private fun shouldTryUnaryOrPlainJson(e: Throwable): Boolean {
        if (isAuthOrAppCheckError(e) || e is CancellationException) return false
        val msg = fullErrorText(e).lowercase()
        if (Regex("\\b400\\b").containsMatchIn(msg) && "schema" !in msg && "mime" !in msg && "thinking" !in msg) {
            return false
        }
        return e is UnknownException ||
            e is ResponseStoppedException ||
            e is JSONException ||
            e is IOException ||
            "serialization" in msg ||
            "unexpected" in msg ||
            "eof" in msg ||
            "schema" in msg ||
            "empty" in msg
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
            Log.w(TAG, "Primary model failed (${fullErrorText(e)}); failing over to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private suspend fun generateJsonResilient(
        inputContent: Content,
        plainJsonContent: Content
    ): String {
        // Tier 1 & 2: streaming structured JSON (gemini-4-hydrogen -> gemini-3.5-flash-lite)
        val firstFailure: Exception? = try {
            val streamed = runWithFallback(primaryTranscribeModel, fallbackTranscribeModel) { model ->
                val sb = StringBuilder()
                model.generateContentStream(inputContent).collect { chunk ->
                    sb.append(chunk.text.orEmpty())
                }
                sb.toString()
            }
            if (streamed.isNotBlank()) return streamed
            IllegalStateException("AI returned an empty transcription stream.")
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                e
            } else {
                throw e
            }
        } catch (e: Exception) {
            Log.w(TAG, "Streaming structured transcription failed: ${fullErrorText(e)}", e)
            e
        }

        val err = firstFailure ?: IllegalStateException("Empty transcription response.")
        if (isAuthOrAppCheckError(err)) throw err

        // Tier 3: unary non-streaming call on flash-lite (bypasses SSE chunk-parsing UnknownException)
        if (shouldTryUnaryOrPlainJson(err) || err is TimeoutCancellationException) {
            val unaryFailure: Exception? = try {
                val resp = withTimeout(UNARY_RETRY_TIMEOUT_MS) {
                    fallbackTranscribeModel.generateContent(inputContent)
                }
                val txt = resp.text.orEmpty()
                if (txt.isNotBlank()) return txt
                IllegalStateException("AI returned an empty unary transcription.")
            } catch (e: CancellationException) {
                if (e is TimeoutCancellationException) {
                    currentCoroutineContext().ensureActive()
                    e
                } else {
                    throw e
                }
            } catch (e: Exception) {
                Log.w(TAG, "Unary schema transcription failed: ${fullErrorText(e)}", e)
                e
            }

            if (unaryFailure != null && isAuthOrAppCheckError(unaryFailure)) throw unaryFailure

            // Tier 4: unary JSON mode WITHOUT responseSchema (in case model/SDK rejected nested schema)
            if (unaryFailure == null || shouldTryUnaryOrPlainJson(unaryFailure)) {
                val resp = withTimeout(UNARY_RETRY_TIMEOUT_MS) {
                    fallbackPlainJsonModel.generateContent(plainJsonContent)
                }
                val txt = resp.text.orEmpty()
                if (txt.isNotBlank()) return txt
            }
            throw unaryFailure ?: err
        }

        throw err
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
            "LIMITLESS FULL-LENGTH TRANSCRIPTION (1-WEEK TRIAL / PREMIUM): $durHint Produce up to 180 expressive polyphonic notes (RH melody + LH chords/bass) distributed across the complete song timeline so the entire arrangement is represented cleanly without truncation."
        }

        val supportedInlineMime = mimeType?.let { DeviceMediaSaver.canonicalizeGeminiMimeType(it) }
        val canAttachInline = mediaBytes != null &&
            mediaBytes.isNotEmpty() &&
            mediaBytes.size <= MAX_INLINE_AUDIO_BYTES &&
            supportedInlineMime != null

        val basePromptText = buildString {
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

        val plainJsonPromptText = buildString {
            appendLine(basePromptText)
            appendLine("Return ONLY valid raw JSON with keys:")
            appendLine("""{"title":"string","keySignature":"C Major","timeSignature":"4/4","tempoBpm":112,"genre":"string","durationSeconds":60.0,"instruments":["Grand Piano"],"chords":["C","G"],"practiceTips":["string"],"notes":[{"pitchMidi":60,"startBeat":0.0,"durationBeats":1.0,"velocity":90,"hand":"RH"}]}""")
        }

        val inputContent = content {
            if (canAttachInline && mediaBytes != null && supportedInlineMime != null) {
                inlineData(mediaBytes, supportedInlineMime)
            }
            text(basePromptText)
        }

        val plainJsonContent = content {
            if (canAttachInline && mediaBytes != null && supportedInlineMime != null) {
                inlineData(mediaBytes, supportedInlineMime)
            }
            text(plainJsonPromptText)
        }

        val jsonText = generateJsonResilient(inputContent, plainJsonContent)
        if (jsonText.isBlank()) throw IllegalStateException("AI returned an empty transcription.")

        val obj = try {
            JSONObject(extractJsonObject(jsonText))
        } catch (je: JSONException) {
            throw IllegalStateException("Transcription response was incomplete. Please try a shorter clip or retry.", je)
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
                    hand = if (n.optString("hand").equals("LH", ignoreCase = true)) "LH" else "RH"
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
        return try {
            runWithFallback(primaryTutorModel, fallbackTutorModel) { model ->
                val sb = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val d = chunk.text
                    if (!d.isNullOrEmpty()) sb.append(d)
                }
                sb.toString()
            }.ifBlank { throw IllegalStateException("AI professor returned an empty answer.") }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (isAuthOrAppCheckError(e)) throw e
            val resp = withTimeout(UNARY_RETRY_TIMEOUT_MS) { fallbackTutorModel.generateContent(prompt) }
            resp.text?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("AI professor returned an empty answer.", e)
        }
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
        val jsonText = try {
            runWithFallback(primaryQuizModel, fallbackQuizModel) { model ->
                val sb = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    sb.append(chunk.text.orEmpty())
                }
                sb.toString()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (isAuthOrAppCheckError(e)) throw e
            val resp = withTimeout(UNARY_RETRY_TIMEOUT_MS) { fallbackQuizModel.generateContent(prompt) }
            resp.text.orEmpty()
        }
        val obj = JSONObject(extractJsonObject(jsonText))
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

    private fun extractJsonObject(raw: String): String {
        val cleaned = raw.trim()
            .removePrefix("```json")
            .removePrefix("```JSON")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        if (cleaned.startsWith("{")) return cleaned
        val start = cleaned.indexOf('{')
        val end = cleaned.lastIndexOf('}')
        return if (start >= 0 && end > start) cleaned.substring(start, end + 1) else cleaned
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
            val chain = mutableListOf<String>()
            var cur: Throwable? = e
            var depth = 0
            while (cur != null && depth < 5) {
                val msg = cur.message?.trim().orEmpty()
                val cls = cur.javaClass.simpleName
                val entry = if (msg.isNotBlank() && !msg.equals("Something unexpected happened.", ignoreCase = true)) {
                    msg
                } else {
                    cls
                }
                if (chain.none { it.equals(entry, ignoreCase = true) }) {
                    chain.add(entry)
                }
                cur = cur.cause
                depth++
            }
            val combined = chain.joinToString(" • ").lowercase()

            return when {
                e is TimeoutCancellationException || e is RequestTimeoutException || "timeout" in combined ->
                    "Transcription timed out. Check your internet connection or try a shorter clip."
                e is QuotaExceededException || "quota" in combined || "429" in combined ->
                    "AI service is temporarily busy (rate limit). Please wait a moment and try again."
                e is ResponseStoppedException ->
                    "The song was too dense for one pass. Please try a shorter clip or retry."
                "app check" in combined || "403" in combined || "attestation" in combined || "api key" in combined ->
                    "Security verification (App Check) failed: ${chain.firstOrNull { !it.equals("UnknownException", true) }.orEmpty().take(120)}"
                "413" in combined || "payload too large" in combined || "request entity too large" in combined ->
                    "Uploaded media is too large for inline analysis. Try a compressed MP3/M4A file under 8 MB."
                "mime" in combined || ("unsupported" in combined && "format" in combined) ->
                    "Unsupported media format. Convert to MP3, M4A, WAV, or MP4 and try again."
                "ioexception" in combined || "eof" in combined || "connection reset" in combined || "unable to resolve host" in combined ->
                    "Network dropped during transcription (${chain.joinToString(" → ").take(100)}). Check your internet and retry."
                chain.isNotEmpty() -> {
                    val useful = chain.filterNot { it.equals("UnknownException", true) }.ifEmpty { chain }
                    "Transcription error: ${useful.joinToString(" → ").take(160)}"
                }
                else -> "Transcription failed. Check your connection and retry."
            }
        }
    }
}
