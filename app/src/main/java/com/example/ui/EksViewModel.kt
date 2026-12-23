package com.example.ui

import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.DeviceMediaSaver
import com.example.audio.LessonVideoExporter
import com.example.audio.MediaAudioExtractor
import com.example.audio.MidiExporter
import com.example.audio.PianoRollVideoExporter
import com.example.audio.PianoSynthEngine
import com.example.audio.SheetMusicExporter
import com.example.audio.WavExporter
import com.example.data.AcademyCatalog
import com.example.data.AcademyLesson
import com.example.data.AccessStatus
import com.example.data.AdminPasswordHasher
import com.example.data.AdminSecurityLock
import com.example.data.AiMusicRepository
import com.example.data.AiTaskState
import com.example.data.AppSettings
import com.example.data.MAX_INLINE_AUDIO_BYTES
import com.example.data.BOOTSTRAPPED_ADMIN_EMAIL
import com.example.data.BonusCode
import com.example.data.EksRepository
import com.example.data.LocalizationManager
import com.example.data.MusicTab
import com.example.data.NoteEvent
import com.example.data.PaymentMethodConfig
import com.example.data.PaymentSubmission
import com.example.data.QuizQuestion
import com.example.data.TranscriptionRecord
import com.example.data.UserProfile
import com.example.data.computeAccessStatus
import com.example.data.discountedPrice
import com.example.data.formatCurrencyAmount
import com.example.data.lifetimePriceFor
import com.example.data.meterSubdivisionLabel
import com.example.data.normalizeTimeSignature
import com.example.data.parseSafeHttpUrl
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "EksViewModel"

private const val MAX_ADMIN_ATTEMPTS = 5
private const val ADMIN_LOCKOUT_MS = 60_000L

sealed interface AdminLockState {
    data object Checking : AdminLockState
    data object NeedsSetup : AdminLockState
    data class Locked(
        val failedAttempts: Int = 0,
        val lockedUntilMs: Long = 0L,
        val errorMessage: String? = null
    ) : AdminLockState
    data object Unlocked : AdminLockState
}

data class PendingExport(
    val fileName: String,
    val mimeType: String,
    val bytes: ByteArray
)

private data class PreparedMedia(
    val bytes: ByteArray?,
    val mime: String?,
    val dur: Double?,
    val oversized: Boolean
)

class EksViewModel(
    private val repository: EksRepository,
    private val aiRepository: AiMusicRepository,
    val currentUserId: String,
    val userEmail: String?,
    val appInstallTimeMs: Long = System.currentTimeMillis(),
    initialLanguageCode: String = "en",
    private val onLanguagePersisted: (String) -> Unit = {}
) : ViewModel() {

    val isAdmin: Boolean = userEmail.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)

    private val _activeTab = MutableStateFlow(MusicTab.STUDIO)
    val activeTab: StateFlow<MusicTab> = _activeTab.asStateFlow()

    private val _selectedLanguageCode = MutableStateFlow(initialLanguageCode.ifBlank { "en" })
    val selectedLanguageCode: StateFlow<String> = _selectedLanguageCode.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _pendingExport = MutableSharedFlow<PendingExport>(extraBufferCapacity = 1)
    val pendingExport = _pendingExport.asSharedFlow()

    private val _aiState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val aiState: StateFlow<AiTaskState> = _aiState.asStateFlow()

    private val _tutorAnswer = MutableStateFlow<String?>(null)
    val tutorAnswer: StateFlow<String?> = _tutorAnswer.asStateFlow()

    private val _tutorLoading = MutableStateFlow(false)
    val tutorLoading: StateFlow<Boolean> = _tutorLoading.asStateFlow()

    private val _generatedQuiz = MutableStateFlow<List<QuizQuestion>?>(null)
    val generatedQuiz: StateFlow<List<QuizQuestion>?> = _generatedQuiz.asStateFlow()

    private val _quizGenerating = MutableStateFlow(false)
    val quizGenerating: StateFlow<Boolean> = _quizGenerating.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _playheadBeat = MutableStateFlow(0.0)
    val playheadBeat: StateFlow<Double> = _playheadBeat.asStateFlow()

    private val _activeTranscription = MutableStateFlow(
        TranscriptionRecord(
            userId = currentUserId,
            title = "Nocturne in C — Studio Preview",
            sourceLabel = "Built-in Conservatory Demo",
            sourceType = "demo",
            keySignature = "C Major",
            timeSignature = "4/4",
            tempoBpm = 112L,
            genre = "Classical",
            durationSeconds = 10.5,
            previewOnly = false,
            instruments = listOf("Grand Piano", "Chamber Strings"),
            chords = listOf("C", "Am", "F", "G7"),
            practiceTips = listOf(
                "Upload any local audio/video file or paste a social link to transcribe with AI.",
                "Every score automatically detects time signature, key, tempo, and chord symbols.",
                "Tap any of the 88 piano keys at the bottom to preview pitches interactively."
            ),
            notes = AcademyCatalog.starterTranscriptionNotes.map { it.toMap() }
        )
    )
    val activeTranscription: StateFlow<TranscriptionRecord> = _activeTranscription.asStateFlow()

    val userProfile: StateFlow<UserProfile?> = repository.observeUserProfile(currentUserId)
        .catch { e ->
            if (e is CancellationException && e.cause == null) throw e
            Log.w(TAG, "Profile stream error", e)
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val appSettings: StateFlow<AppSettings> = repository.observeAppSettings()
        .catch { e ->
            if (e is CancellationException && e.cause == null) throw e
            emit(AppSettings())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppSettings())

    private val liveClockMs: StateFlow<Long> = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1_000L)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), System.currentTimeMillis())

    val accessStatus: StateFlow<AccessStatus> = combine(userProfile, appSettings, liveClockMs) { prof, settings, nowMs ->
        computeAccessStatus(prof, settings, userEmail, nowMs, appInstallTimeMs)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        computeAccessStatus(null, AppSettings(), userEmail, System.currentTimeMillis(), appInstallTimeMs)
    )

    val savedTranscriptions: StateFlow<List<TranscriptionRecord>> = repository.observeTranscriptions(currentUserId)
        .catch { e ->
            if (e is CancellationException && e.cause == null) throw e
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val myPayments: StateFlow<List<PaymentSubmission>> = repository.observeMyPayments(currentUserId)
        .catch { e ->
            if (e is CancellationException && e.cause == null) throw e
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminPayments: StateFlow<List<PaymentSubmission>> = if (isAdmin) {
        repository.observeAllPaymentsForAdmin()
            .catch { e ->
                if (e is CancellationException && e.cause == null) throw e
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
    } else {
        MutableStateFlow(emptyList())
    }

    val adminBonusCodes: StateFlow<List<BonusCode>> = if (isAdmin) {
        repository.observeBonusCodesForAdmin()
            .catch { e ->
                if (e is CancellationException && e.cause == null) throw e
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
    } else {
        MutableStateFlow(emptyList())
    }

    private val _lastCreatedCode = MutableStateFlow<String?>(null)
    val lastCreatedCode: StateFlow<String?> = _lastCreatedCode.asStateFlow()

    private val _adminLockState = MutableStateFlow<AdminLockState>(AdminLockState.Checking)
    val adminLockState: StateFlow<AdminLockState> = _adminLockState.asStateFlow()

    private val _adminLockBusy = MutableStateFlow(false)
    val adminLockBusy: StateFlow<Boolean> = _adminLockBusy.asStateFlow()

    private var cachedAdminLock: AdminSecurityLock? = null
    private var adminLockLoaded = false

    private var userExplicitlyPickedLanguage = initialLanguageCode.isNotBlank() && initialLanguageCode != "en"

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(installTimeMs = appInstallTimeMs)
                .onSuccess { prof ->
                    if (userExplicitlyPickedLanguage && prof.preferredLanguageCode != _selectedLanguageCode.value) {
                        repository.updatePreferredLanguage(_selectedLanguageCode.value)
                    } else if (!userExplicitlyPickedLanguage && prof.preferredLanguageCode.isNotBlank()) {
                        _selectedLanguageCode.value = prof.preferredLanguageCode
                        onLanguagePersisted(prof.preferredLanguageCode)
                    }
                }
                .onFailure { e ->
                    Log.w(TAG, "Failed to initialize user profile: ${e.message}")
                }
        }
        viewModelScope.launch {
            userProfile.collect { prof ->
                if (!userExplicitlyPickedLanguage && prof != null && prof.preferredLanguageCode.isNotBlank()) {
                    _selectedLanguageCode.value = prof.preferredLanguageCode
                    onLanguagePersisted(prof.preferredLanguageCode)
                }
            }
        }
    }

    fun selectTab(tab: MusicTab) {
        if (tab == MusicTab.ADMIN && !isAdmin) {
            showToast("Admin console is restricted to the app owner.")
            return
        }
        _activeTab.value = tab
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun setLanguage(code: String) {
        userExplicitlyPickedLanguage = true
        _selectedLanguageCode.value = code
        onLanguagePersisted(code)
        val strings = LocalizationManager.stringsFor(code)
        val lang = LocalizationManager.languageByCode(code)
        showToast(String.format(strings.languageUpdatedToast, lang.nativeName))
        viewModelScope.launch {
            repository.updatePreferredLanguage(code)
        }
    }

    fun loadTranscription(record: TranscriptionRecord) {
        stopPlayback()
        _activeTranscription.value = record
        _activeTab.value = MusicTab.STUDIO
        showToast("Loaded \"${record.title}\"")
    }

    fun updateActiveTimeSignature(rawMeter: String) {
        val normalized = normalizeTimeSignature(rawMeter)
        val current = _activeTranscription.value
        if (current.timeSignature == normalized) return
        _activeTranscription.value = current.copy(timeSignature = normalized)
        showToast("Score re-barred to $normalized • ${meterSubdivisionLabel(normalized)}")
    }

    fun togglePlayback(notes: List<NoteEvent>? = null, bpm: Int? = null, startBeat: Double? = null) {
        if (_isPlaying.value) {
            stopPlayback()
            return
        }
        val targetNotes = notes ?: _activeTranscription.value.noteEvents()
        val targetBpm = bpm ?: _activeTranscription.value.tempoBpm.toInt()
        val maxBeat = targetNotes.maxOfOrNull { it.startBeat + it.durationBeats } ?: 0.0
        val requestedBeat = (startBeat ?: _playheadBeat.value).coerceAtLeast(0.0)
        val safeStartBeat = if (requestedBeat >= maxBeat - 0.1) 0.0 else requestedBeat
        val access = accessStatus.value
        val maxSec = if (!access.hasFullAccess) access.previewLimitSeconds.toDouble() else null
        _playheadBeat.value = safeStartBeat
        _isPlaying.value = true
        PianoSynthEngine.startPlayback(
            notes = targetNotes,
            tempoBpm = targetBpm,
            startBeatOffset = safeStartBeat,
            maxSeconds = maxSec,
            onBeatUpdate = { beat -> _playheadBeat.value = beat },
            onComplete = { _isPlaying.value = false }
        )
    }

    fun seekPlaybackToBeat(beat: Double, notes: List<NoteEvent>? = null, bpm: Int? = null) {
        val targetNotes = notes ?: _activeTranscription.value.noteEvents()
        val targetBpm = bpm ?: _activeTranscription.value.tempoBpm.toInt()
        val maxBeat = targetNotes.maxOfOrNull { it.startBeat + it.durationBeats } ?: 0.0
        val clamped = beat.coerceIn(0.0, maxOf(0.0, maxBeat - 0.05))
        _playheadBeat.value = clamped
        if (_isPlaying.value) {
            val access = accessStatus.value
            val maxSec = if (!access.hasFullAccess) access.previewLimitSeconds.toDouble() else null
            PianoSynthEngine.startPlayback(
                notes = targetNotes,
                tempoBpm = targetBpm,
                startBeatOffset = clamped,
                maxSeconds = maxSec,
                onBeatUpdate = { updated -> _playheadBeat.value = updated },
                onComplete = { _isPlaying.value = false }
            )
        }
    }

    fun stopPlayback() {
        PianoSynthEngine.stop()
        _isPlaying.value = false
        _playheadBeat.value = 0.0
    }

    fun transcribeLocalUri(context: Context, uri: Uri, displayName: String, mimeType: String?, userNotes: String) {
        viewModelScope.launch {
            _aiState.value = AiTaskState.Loading("Reading media & preparing AI analysis…")
            try {
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: SecurityException) {
                    // Not all pickers offer persistable URI grants; ignore safely
                }
                val access = accessStatus.value
                val limitSec = if (access.hasFullAccess) null else access.previewLimitSeconds
                val rawResolvedMime = DeviceMediaSaver.inferMediaMimeType(displayName, mimeType)
                val isVideoInput = rawResolvedMime?.startsWith("video/") == true ||
                    mimeType?.lowercase()?.startsWith("video/") == true

                val (bytes, effectiveMime, durationSec, oversized) = withContext(Dispatchers.IO) {
                    val probedDuration = try {
                        val retriever = MediaMetadataRetriever()
                        try {
                            try {
                                retriever.setDataSource(context, uri)
                            } catch (_: Exception) {
                                val pfd = context.contentResolver.openFileDescriptor(uri, "r")
                                pfd?.use { retriever.setDataSource(it.fileDescriptor) }
                            }
                            val rawMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
                            rawMs?.takeIf { it > 0L }?.let { it / 1000.0 }
                        } finally {
                            retriever.release()
                        }
                    } catch (_: Exception) {
                        null
                    }

                    // For videos or oversized audio files, losslessly extract the AAC audio track first
                    // so huge phone recordings shrink down to a crisp ~1-4 MB audio/mp4 payload.
                    var finalBytes: ByteArray? = null
                    var finalMime: String? = rawResolvedMime
                    var tooLarge = false

                    if (isVideoInput) {
                        val extracted = MediaAudioExtractor.extractAacAudioTrack(
                            context = context,
                            uri = uri,
                            maxBytes = MAX_INLINE_AUDIO_BYTES,
                            maxDurationSeconds = limitSec
                        )
                        if (extracted != null) {
                            finalBytes = extracted.bytes
                            finalMime = extracted.mimeType
                        }
                    }

                    if (finalBytes == null) {
                        val stream = context.contentResolver.openInputStream(uri)
                            ?: throw IllegalStateException("Could not open the selected file. Please pick a local audio or video file.")
                        finalBytes = stream.use { input ->
                            val out = java.io.ByteArrayOutputStream()
                            val buf = ByteArray(16 * 1024)
                            var total = 0
                            while (true) {
                                val r = input.read(buf)
                                if (r <= 0) break
                                total += r
                                if (total > MAX_INLINE_AUDIO_BYTES) {
                                    tooLarge = true
                                    break
                                }
                                out.write(buf, 0, r)
                            }
                            if (!tooLarge) out.toByteArray() else null
                        }
                        if (tooLarge) {
                            val extracted = MediaAudioExtractor.extractAacAudioTrack(
                                context = context,
                                uri = uri,
                                maxBytes = MAX_INLINE_AUDIO_BYTES,
                                maxDurationSeconds = limitSec
                            )
                            if (extracted != null) {
                                finalBytes = extracted.bytes
                                finalMime = extracted.mimeType
                                tooLarge = false
                            }
                        }
                    }

                    PreparedMedia(finalBytes, finalMime, probedDuration, tooLarge)
                }

                if (!oversized && (bytes == null || bytes.isEmpty())) {
                    _aiState.value = AiTaskState.Error("The selected file appears to be empty or unreadable.")
                    return@launch
                }
                val langName = LocalizationManager.languageByCode(_selectedLanguageCode.value).name
                val mbSize = bytes?.let { String.format(java.util.Locale.US, "%.1f MB", it.size / (1024.0 * 1024.0)) }.orEmpty()
                _aiState.value = AiTaskState.Loading(
                    if (oversized) "Large file (>8 MB) — analyzing metadata & full song structure…"
                    else if (limitSec != null) "Transcribing first ${limitSec}s preview (trial ended — upgrade for limitless)…"
                    else {
                        val durLabel = durationSec?.let { " • ${it.toInt()}s" }.orEmpty()
                        val sizeLabel = if (mbSize.isNotEmpty()) " ($mbSize$durLabel)" else ""
                        "Limitless full-length transcription$sizeLabel in progress…"
                    }
                )
                val record = aiRepository.transcribeMedia(
                    userId = currentUserId,
                    sourceLabel = displayName,
                    sourceType = "local",
                    mediaBytes = bytes,
                    mimeType = effectiveMime,
                    userNotes = userNotes,
                    languageName = langName,
                    maxSecondsLimit = limitSec,
                    mediaDurationSeconds = durationSec
                )
                stopPlayback()
                _activeTranscription.value = record
                _aiState.value = AiTaskState.Success(
                    if (record.previewOnly) {
                        "Preview ready (first ${limitSec}s): \"${record.title}\" • Upgrade to Premium for entire upload"
                    } else {
                        "Full transcription ready: \"${record.title}\" (${record.notes.size} notes • ${record.timeSignature} • ${record.keySignature})"
                    }
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI transcription timed out", e)
                _aiState.value = AiTaskState.Error(AiMusicRepository.describeAiFailure(e))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Local media transcription failed: ${e.javaClass.name}: ${e.message}", e)
                _aiState.value = AiTaskState.Error(AiMusicRepository.describeAiFailure(e))
            }
        }
    }

    fun transcribeSocialLink(rawUrl: String, userNotes: String) {
        val urlRegex = Regex("""https?://[^\s<>"']+""", RegexOption.IGNORE_CASE)
        val matchedUrl = urlRegex.find(rawUrl)?.value?.trimEnd('.', ',', ')', ']', ';')
        val candidateUrl = matchedUrl ?: rawUrl.trim()
        val safeUrl = parseSafeHttpUrl(candidateUrl)
        if (safeUrl == null) {
            _aiState.value = AiTaskState.Error("Enter a valid http(s) link from YouTube, TikTok, Instagram, SoundCloud, etc.")
            return
        }
        val extraCaption = if (matchedUrl != null) {
            rawUrl.replace(matchedUrl, " ").replace(Regex("\\s+"), " ").trim()
        } else {
            ""
        }
        val combinedNotes = listOf(userNotes.trim(), extraCaption)
            .filter { it.isNotBlank() }
            .joinToString(" • ")

        viewModelScope.launch {
            val access = accessStatus.value
            val limitSec = if (access.hasFullAccess) null else access.previewLimitSeconds
            val langName = LocalizationManager.languageByCode(_selectedLanguageCode.value).name
            _aiState.value = AiTaskState.Loading("Analyzing social link & generating piano roll…")
            try {
                val record = aiRepository.transcribeMedia(
                    userId = currentUserId,
                    sourceLabel = safeUrl,
                    sourceType = "social",
                    mediaBytes = null,
                    mimeType = null,
                    userNotes = combinedNotes,
                    languageName = langName,
                    maxSecondsLimit = limitSec
                )
                stopPlayback()
                _activeTranscription.value = record
                _aiState.value = AiTaskState.Success(
                    "Generated arrangement for link (${record.timeSignature} • ${record.keySignature} • ${record.tempoBpm} BPM)"
                )
            } catch (e: TimeoutCancellationException) {
                _aiState.value = AiTaskState.Error(AiMusicRepository.describeAiFailure(e))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Social transcription failed: ${e.javaClass.name}: ${e.message}", e)
                _aiState.value = AiTaskState.Error(AiMusicRepository.describeAiFailure(e))
            }
        }
    }

    fun saveCurrentTranscription() {
        viewModelScope.launch {
            val rec = _activeTranscription.value
            repository.saveTranscription(rec)
                .onSuccess { showToast("Saved \"${rec.title}\" to your cloud library!") }
                .onFailure { showToast(it.localizedMessage ?: "Failed to save project.") }
        }
    }

    fun deleteTranscription(id: String) {
        viewModelScope.launch {
            repository.deleteTranscription(id)
                .onSuccess { showToast("Removed from library.") }
                .onFailure { showToast(it.localizedMessage ?: "Failed to delete.") }
        }
    }

    private fun requireDownloadAccess(): Boolean {
        return if (accessStatus.value.hasFullAccess) {
            true
        } else {
            showToast("Trial ended. Activate Premium (${appSettings.value.priceTzs} ${appSettings.value.currency} / ${appSettings.value.telebirrPriceBirr} Birr) to download.")
            _activeTab.value = MusicTab.PREMIUM
            false
        }
    }

    private suspend fun saveOrEmitExport(
        context: Context?,
        fileName: String,
        mimeType: String,
        bytes: ByteArray
    ) {
        if (bytes.isEmpty()) {
            showToast("Export failed: generated file was empty.")
            return
        }
        if (context != null) {
            val saveRes = withContext(Dispatchers.IO) {
                DeviceMediaSaver.saveBytesToDownloads(context, fileName, mimeType, bytes)
            }
            val savedPath = saveRes.getOrNull()
            if (savedPath != null) {
                showToast("Saved to device: $savedPath")
                return
            }
            saveRes.exceptionOrNull()?.let { err ->
                Log.w(TAG, "Direct Downloads save failed for $fileName, falling back to document picker", err)
            }
        }
        _pendingExport.emit(PendingExport(fileName, mimeType, bytes))
    }

    fun exportWav(
        context: Context? = null,
        notes: List<NoteEvent>? = null,
        bpm: Int? = null,
        title: String? = null
    ) {
        if (!requireDownloadAccess()) return
        val rec = _activeTranscription.value
        val targetNotes = notes ?: rec.noteEvents()
        if (targetNotes.isEmpty()) {
            showToast("No notes available to export.")
            return
        }
        val safeTitle = (title ?: rec.title).replace(Regex("[^a-zA-Z0-9_-]"), "_").take(36).ifBlank { "EKS_Audio" }
        viewModelScope.launch {
            showToast("Synthesizing piano-roll WAV audio…")
            try {
                val bytes = withContext(Dispatchers.Default) {
                    WavExporter.exportPianoRollWav(targetNotes, bpm ?: rec.tempoBpm.toInt())
                }
                saveOrEmitExport(context, "${safeTitle}_piano_only.wav", "audio/wav", bytes)
            } catch (e: Exception) {
                Log.e(TAG, "WAV export failed", e)
                showToast("WAV export failed: ${e.localizedMessage ?: "Try again"}")
            }
        }
    }

    fun exportMidi(
        context: Context? = null,
        notes: List<NoteEvent>? = null,
        bpm: Int? = null,
        timeSig: String? = null,
        title: String? = null
    ) {
        if (!requireDownloadAccess()) return
        val rec = _activeTranscription.value
        val targetNotes = notes ?: rec.noteEvents()
        if (targetNotes.isEmpty()) {
            showToast("No notes available to export.")
            return
        }
        val t = title ?: rec.title
        val safeTitle = t.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(36).ifBlank { "EKS_Midi" }
        viewModelScope.launch {
            try {
                val bytes = withContext(Dispatchers.Default) {
                    MidiExporter.exportToBytes(
                        notes = targetNotes,
                        tempoBpm = bpm ?: rec.tempoBpm.toInt(),
                        timeSignature = timeSig ?: rec.timeSignature,
                        title = t
                    )
                }
                saveOrEmitExport(context, "${safeTitle}.mid", "audio/midi", bytes)
            } catch (e: Exception) {
                Log.e(TAG, "MIDI export failed", e)
                showToast("MIDI export failed: ${e.localizedMessage ?: "Try again"}")
            }
        }
    }

    fun exportSheetPdf(
        context: Context? = null,
        title: String? = null,
        subtitle: String? = null,
        keySig: String? = null,
        timeSig: String? = null,
        bpm: Int? = null,
        chords: List<String>? = null,
        notes: List<NoteEvent>? = null
    ) {
        if (!requireDownloadAccess()) return
        val rec = _activeTranscription.value
        val targetNotes = notes ?: rec.noteEvents()
        val t = title ?: rec.title
        val safeTitle = t.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(36).ifBlank { "EKS_Score" }
        viewModelScope.launch {
            showToast("Engraving Concert Standard PDF sheet…")
            try {
                val bytes = withContext(Dispatchers.Default) {
                    SheetMusicExporter.exportPdfBytes(
                        title = t,
                        subtitle = subtitle ?: "EKS Music • ${rec.genre}",
                        keySignature = keySig ?: rec.keySignature,
                        timeSignature = timeSig ?: rec.timeSignature,
                        tempoBpm = bpm ?: rec.tempoBpm.toInt(),
                        chords = chords ?: rec.chords,
                        notes = targetNotes
                    )
                }
                saveOrEmitExport(context, "${safeTitle}_score.pdf", "application/pdf", bytes)
            } catch (e: Exception) {
                Log.e(TAG, "PDF export failed", e)
                showToast("PDF export failed: ${e.localizedMessage ?: "Try again"}")
            }
        }
    }

    fun exportMusicXml(
        context: Context? = null,
        title: String? = null,
        keySig: String? = null,
        timeSig: String? = null,
        bpm: Int? = null,
        notes: List<NoteEvent>? = null
    ) {
        if (!requireDownloadAccess()) return
        val rec = _activeTranscription.value
        val targetNotes = notes ?: rec.noteEvents()
        val t = title ?: rec.title
        val safeTitle = t.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(36).ifBlank { "EKS_Score" }
        viewModelScope.launch {
            try {
                val bytes = withContext(Dispatchers.Default) {
                    SheetMusicExporter.exportMusicXml(
                        title = t,
                        keySignature = keySig ?: rec.keySignature,
                        timeSignature = timeSig ?: rec.timeSignature,
                        tempoBpm = bpm ?: rec.tempoBpm.toInt(),
                        notes = targetNotes
                    )
                }
                saveOrEmitExport(context, "${safeTitle}.musicxml", "application/xml", bytes)
            } catch (e: Exception) {
                Log.e(TAG, "MusicXML export failed", e)
                showToast("MusicXML export failed: ${e.localizedMessage ?: "Try again"}")
            }
        }
    }

    fun exportPianoRollVideo(context: Context) {
        if (!requireDownloadAccess()) return
        val rec = _activeTranscription.value
        val notes = rec.noteEvents()
        if (notes.isEmpty()) {
            showToast("No piano roll notes to export yet.")
            return
        }
        viewModelScope.launch {
            showToast("Rendering Piano Roll MP4 with EKS logo & piano sound…")
            val result = withContext(Dispatchers.Default) {
                PianoRollVideoExporter.exportPianoRollMp4(
                    context = context,
                    title = rec.title,
                    keySignature = rec.keySignature,
                    timeSignature = rec.timeSignature,
                    tempoBpm = rec.tempoBpm.toInt(),
                    notes = notes
                )
            }
            result.onSuccess { file ->
                val saveRes = withContext(Dispatchers.IO) {
                    PianoRollVideoExporter.saveMp4ToMoviesIfSupported(context, file, file.name)
                }
                saveRes.onSuccess { savedPath ->
                    if (savedPath != null) {
                        showToast("Piano Roll video saved to device: $savedPath")
                    } else {
                        val bytes = withContext(Dispatchers.IO) { file.readBytes() }
                        _pendingExport.emit(PendingExport(file.name, "video/mp4", bytes))
                    }
                }.onFailure { err ->
                    Log.w(TAG, "Direct Movies save failed, falling back to document picker", err)
                    val bytes = withContext(Dispatchers.IO) { file.readBytes() }
                    _pendingExport.emit(PendingExport(file.name, "video/mp4", bytes))
                }
            }.onFailure { err ->
                Log.w(TAG, "Piano Roll MP4 export failed", err)
                showToast("Video export failed: ${err.localizedMessage ?: "Try again"}")
            }
        }
    }

    fun exportLessonVideo(context: Context, lesson: AcademyLesson, durationSeconds: Int = 120) {
        if (!requireDownloadAccess()) return
        val clampedSec = durationSeconds.coerceIn(LessonVideoExporter.MIN_LESSON_VIDEO_SECONDS, LessonVideoExporter.MAX_LESSON_VIDEO_SECONDS)
        val minsLabel = if (clampedSec % 60 == 0) "${clampedSec / 60} min" else "${clampedSec}s"
        val normalBpm = LessonVideoExporter.normalStudyBpmFor(lesson)
        viewModelScope.launch {
            showToast("Rendering $minsLabel lesson video (normal speed $normalBpm BPM + piano sound)…")
            val result = withContext(Dispatchers.Default) {
                LessonVideoExporter.exportLessonMp4(context, lesson, clampedSec)
            }
            result.onSuccess { file ->
                val saveRes = withContext(Dispatchers.IO) {
                    PianoRollVideoExporter.saveMp4ToMoviesIfSupported(context, file, file.name)
                }
                saveRes.onSuccess { savedPath ->
                    if (savedPath != null) {
                        showToast("Lesson video saved to device: $savedPath")
                    } else {
                        val bytes = withContext(Dispatchers.IO) { file.readBytes() }
                        _pendingExport.emit(PendingExport(file.name, "video/mp4", bytes))
                    }
                }.onFailure {
                    try {
                        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "video/mp4"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(share, "Save or Share Video Tutorial").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        showToast("Lesson video tutorial ready!")
                    } catch (e: Exception) {
                        showToast("Video saved to cache, share failed: ${e.localizedMessage}")
                    }
                }
            }.onFailure { err ->
                Log.w(TAG, "MP4 export unavailable on this device encoder; exporting score PDF fallback", err)
                showToast("Device encoder unavailable — exporting engraved Lesson Sheet PDF instead.")
                exportSheetPdf(
                    context = context,
                    title = lesson.title,
                    subtitle = "Academy Lesson • ${lesson.genre} • ${lesson.instrument}",
                    keySig = lesson.keySignature,
                    timeSig = lesson.timeSignature,
                    bpm = lesson.tempoBpm,
                    chords = lesson.chords,
                    notes = lesson.demoNotes
                )
            }
        }
    }

    fun askAiTutor(question: String, lesson: AcademyLesson) {
        viewModelScope.launch {
            _tutorLoading.value = true
            _tutorAnswer.value = null
            try {
                val langName = LocalizationManager.languageByCode(_selectedLanguageCode.value).name
                val ans = aiRepository.askAcademyTutor(
                    question = question,
                    courseContext = "${lesson.title} (${lesson.genre}, ${lesson.instrument}, Key ${lesson.keySignature}, ${lesson.timeSignature})",
                    languageName = langName
                )
                _tutorAnswer.value = ans
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _tutorAnswer.value = "AI Tutor error: ${e.localizedMessage ?: "Please retry."}"
            } finally {
                _tutorLoading.value = false
            }
        }
    }

    fun generateAiQuiz(lesson: AcademyLesson) {
        viewModelScope.launch {
            _quizGenerating.value = true
            try {
                val langName = LocalizationManager.languageByCode(_selectedLanguageCode.value).name
                val qs = aiRepository.generateBonusQuiz(lesson.title, lesson.genre, langName)
                if (qs.isNotEmpty()) {
                    _generatedQuiz.value = qs
                    showToast("AI generated ${qs.size} new quiz questions!")
                } else {
                    showToast("Could not generate quiz questions. Please retry.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showToast("AI quiz error: ${e.localizedMessage ?: "Please retry."}")
            } finally {
                _quizGenerating.value = false
            }
        }
    }

    fun clearGeneratedQuiz() {
        _generatedQuiz.value = null
    }

    fun recordQuizCompletion(lessonId: String, scoreEarned: Long) {
        viewModelScope.launch {
            repository.recordLessonAndQuizProgress(lessonId, scoreEarned)
                .onSuccess { showToast("Lesson complete! +$scoreEarned XP saved.") }
                .onFailure { showToast("Progress sync failed: ${it.localizedMessage}") }
        }
    }

    fun awardEarLabXp(xp: Long) {
        if (xp <= 0L) return
        viewModelScope.launch {
            repository.recordLessonAndQuizProgress("ear_lab", xp)
                .onSuccess { showToast("+$xp XP saved!") }
                .onFailure { Log.w(TAG, "Ear lab XP sync failed", it) }
        }
    }

    fun redeemBonusCode(code: String) {
        viewModelScope.launch {
            repository.redeemBonusCode(code)
                .onSuccess { showToast(it) }
                .onFailure { showToast(it.localizedMessage ?: "Could not redeem bonus code.") }
        }
    }

    fun submitPayment(
        method: PaymentMethodConfig,
        phone: String,
        reference: String,
        isLifetime: Boolean = false
    ) {
        viewModelScope.launch {
            val basePrice = if (isLifetime) lifetimePriceFor(method) else method.price
            val amount = discountedPrice(basePrice, userProfile.value)
            val currency = method.currency.ifBlank { "TZS" }
            val providerLabel = if (isLifetime) "${method.name} (Lifetime)" else method.name
            repository.submitPayment(providerLabel, phone, reference, amount, currency)
                .onSuccess {
                    val planWord = if (isLifetime) "Lifetime" else "Monthly"
                    showToast("$planWord payment reference submitted (${formatCurrencyAmount(amount)} $currency via ${method.name})! Admin will verify shortly.")
                }
                .onFailure { showToast(it.localizedMessage ?: "Submission failed.") }
        }
    }

    // --- ADMIN SECURITY LOCK (OWNER + PASSWORD) ---
    fun loadAdminLockState(forceRefresh: Boolean = false) {
        if (!isAdmin) return
        if (_adminLockState.value is AdminLockState.Unlocked && !forceRefresh) return
        if (adminLockLoaded && !forceRefresh && _adminLockState.value !is AdminLockState.Checking) return
        viewModelScope.launch {
            if (_adminLockState.value !is AdminLockState.Unlocked) {
                _adminLockState.value = AdminLockState.Checking
            }
            repository.fetchAdminSecurityLock()
                .onSuccess { lock ->
                    cachedAdminLock = lock
                    adminLockLoaded = true
                    if (_adminLockState.value !is AdminLockState.Unlocked) {
                        _adminLockState.value = if (lock == null) {
                            AdminLockState.NeedsSetup
                        } else {
                            AdminLockState.Locked()
                        }
                    }
                }
                .onFailure { err ->
                    adminLockLoaded = false
                    _adminLockState.value = AdminLockState.Locked(
                        errorMessage = err.localizedMessage ?: "Unable to check admin password lock. Retry."
                    )
                }
        }
    }

    fun setupAdminPassword(password: String, confirmPassword: String) {
        if (!isAdmin) return
        if (cachedAdminLock != null) {
            _adminLockState.value = AdminLockState.Locked(errorMessage = "Admin password already exists. Enter it to unlock.")
            return
        }
        val minLen = AdminPasswordHasher.MIN_ADMIN_PASSWORD_LENGTH
        if (password.length < minLen) {
            showToast("Password must be at least $minLen characters.")
            return
        }
        if (password != confirmPassword) {
            showToast("Passwords do not match.")
            return
        }
        viewModelScope.launch {
            _adminLockBusy.value = true
            try {
                val hashed = withContext(Dispatchers.Default) {
                    AdminPasswordHasher.createHash(password)
                }
                repository.saveAdminPassword(hashed)
                    .onSuccess { saved ->
                        cachedAdminLock = saved
                        adminLockLoaded = true
                        _adminLockState.value = AdminLockState.Unlocked
                        showToast("Admin password created & console unlocked!")
                    }
                    .onFailure { err ->
                        showToast(err.localizedMessage ?: "Failed to save admin password.")
                    }
            } finally {
                _adminLockBusy.value = false
            }
        }
    }

    fun unlockAdminConsole(password: String) {
        if (!isAdmin) return
        val lock = cachedAdminLock
        if (lock == null) {
            loadAdminLockState(forceRefresh = true)
            return
        }
        val current = _adminLockState.value as? AdminLockState.Locked ?: AdminLockState.Locked()
        val now = System.currentTimeMillis()
        if (current.lockedUntilMs > now) {
            val secs = ((current.lockedUntilMs - now) / 1000L) + 1L
            _adminLockState.value = current.copy(errorMessage = "Too many wrong attempts. Try again in ${secs}s.")
            return
        }
        if (password.isEmpty()) {
            _adminLockState.value = current.copy(errorMessage = "Enter your admin password.")
            return
        }
        viewModelScope.launch {
            _adminLockBusy.value = true
            try {
                val valid = withContext(Dispatchers.Default) {
                    AdminPasswordHasher.verify(password, lock)
                }
                if (valid) {
                    _adminLockState.value = AdminLockState.Unlocked
                    showToast("Admin console unlocked.")
                } else {
                    val attempts = current.failedAttempts + 1
                    if (attempts >= MAX_ADMIN_ATTEMPTS) {
                        _adminLockState.value = AdminLockState.Locked(
                            failedAttempts = 0,
                            lockedUntilMs = System.currentTimeMillis() + ADMIN_LOCKOUT_MS,
                            errorMessage = "Too many wrong attempts. Locked for 60 seconds."
                        )
                    } else {
                        val remaining = MAX_ADMIN_ATTEMPTS - attempts
                        _adminLockState.value = AdminLockState.Locked(
                            failedAttempts = attempts,
                            lockedUntilMs = 0L,
                            errorMessage = "Incorrect password. $remaining attempt(s) left before cooldown."
                        )
                    }
                }
            } finally {
                _adminLockBusy.value = false
            }
        }
    }

    fun changeAdminPassword(
        currentPassword: String,
        newPassword: String,
        confirmNewPassword: String,
        onComplete: (Boolean) -> Unit = {}
    ) {
        if (!requireAdminUnlocked()) {
            onComplete(false)
            return
        }
        val lock = cachedAdminLock ?: run {
            showToast("Reload Admin Console first.")
            onComplete(false)
            return
        }
        val minLen = AdminPasswordHasher.MIN_ADMIN_PASSWORD_LENGTH
        if (newPassword.length < minLen) {
            showToast("New password must be at least $minLen characters.")
            onComplete(false)
            return
        }
        if (newPassword != confirmNewPassword) {
            showToast("New passwords do not match.")
            onComplete(false)
            return
        }
        viewModelScope.launch {
            _adminLockBusy.value = true
            try {
                val validCurrent = withContext(Dispatchers.Default) {
                    AdminPasswordHasher.verify(currentPassword, lock)
                }
                if (!validCurrent) {
                    showToast("Current password is incorrect.")
                    onComplete(false)
                    return@launch
                }
                val newHashed = withContext(Dispatchers.Default) {
                    AdminPasswordHasher.createHash(newPassword)
                }
                repository.saveAdminPassword(newHashed)
                    .onSuccess { saved ->
                        cachedAdminLock = saved
                        showToast("Admin password updated securely!")
                        onComplete(true)
                    }
                    .onFailure { err ->
                        showToast(err.localizedMessage ?: "Failed to update password.")
                        onComplete(false)
                    }
            } finally {
                _adminLockBusy.value = false
            }
        }
    }

    fun lockAdminConsole() {
        if (!isAdmin) return
        _adminLockState.value = if (cachedAdminLock != null) AdminLockState.Locked() else AdminLockState.NeedsSetup
        showToast("Admin console locked.")
    }

    private fun requireAdminUnlocked(): Boolean {
        if (!isAdmin) return false
        if (_adminLockState.value !is AdminLockState.Unlocked) {
            showToast("Unlock Admin Console with your password first.")
            return false
        }
        return true
    }

    // --- ADMIN OPERATIONS (OWNER + PASSWORD REQUIRED) ---
    fun adminSaveSettings(updated: AppSettings) {
        if (!requireAdminUnlocked()) return
        viewModelScope.launch {
            repository.saveAppSettings(updated)
                .onSuccess { showToast("Subscription settings & payment terms updated live!") }
                .onFailure { showToast(it.localizedMessage ?: "Failed to update settings.") }
        }
    }

    fun adminAddPaymentMethod(method: PaymentMethodConfig) {
        if (!requireAdminUnlocked()) return
        val name = method.name.trim()
        val number = method.number.trim()
        if (name.length < 2 || number.length < 4) {
            showToast("Enter a valid payment method name and phone/account number.")
            return
        }
        val current = appSettings.value
        val existing = current.resolvedPaymentMethods().toMutableList()
        if (existing.size >= 15) {
            showToast("Maximum 15 payment methods supported.")
            return
        }
        val uniqueId = PaymentMethodConfig.slugify(name) + "_" + (System.currentTimeMillis() % 10000L)
        existing.add(method.copy(id = uniqueId, name = name, number = number, enabled = true))
        adminSaveSettings(current.copy(paymentMethods = existing.map { it.toMap() }))
    }

    fun adminRemovePaymentMethod(methodId: String) {
        if (!requireAdminUnlocked()) return
        val current = appSettings.value
        val updatedList = current.resolvedPaymentMethods().filterNot { it.id == methodId }
        if (updatedList.isEmpty()) {
            showToast("Keep at least one active payment method.")
            return
        }
        adminSaveSettings(current.copy(paymentMethods = updatedList.map { it.toMap() }))
    }

    fun adminGenerateCode(
        prefix: String,
        benefitType: String,
        discountPercent: Long,
        grantLifetime: Boolean,
        grantDays: Long,
        offerSpanHours: Long,
        label: String
    ) {
        if (!requireAdminUnlocked()) return
        viewModelScope.launch {
            repository.createBonusCode(
                prefix = prefix,
                benefitType = benefitType,
                discountPercent = discountPercent,
                grantLifetime = grantLifetime,
                grantDays = grantDays,
                offerSpanHours = offerSpanHours,
                maxUses = if (grantLifetime && benefitType == "free") 5L else 500L,
                label = label
            ).onSuccess { code ->
                _lastCreatedCode.value = code
                showToast(
                    when {
                        benefitType == "discount" -> "Discount Code created (${discountPercent}% OFF): $code"
                        grantLifetime -> "Lifetime Free Code created: $code"
                        else -> "Free Bonus Code created (+${grantDays}d): $code"
                    }
                )
            }.onFailure { showToast(it.localizedMessage ?: "Failed to generate code.") }
        }
    }

    fun adminToggleAutoBonus(
        enabled: Boolean,
        benefitType: String,
        discountPercent: Long,
        grantDays: Long,
        spanHours: Long,
        message: String
    ) {
        if (!requireAdminUnlocked()) return
        viewModelScope.launch {
            repository.toggleAutoBonusCampaign(
                currentSettings = appSettings.value,
                enabled = enabled,
                benefitType = benefitType,
                discountPercent = discountPercent,
                grantDays = grantDays,
                offerSpanHours = spanHours,
                message = message
            ).onSuccess { showToast(it) }
                .onFailure { showToast(it.localizedMessage ?: "Failed to toggle auto bonus.") }
        }
    }

    fun adminToggleCodeActive(code: String, active: Boolean) {
        if (!requireAdminUnlocked()) return
        viewModelScope.launch {
            repository.setBonusCodeActive(code, active)
                .onSuccess { showToast(if (active) "$code enabled" else "$code disabled") }
                .onFailure { showToast(it.localizedMessage ?: "Failed to update code.") }
        }
    }

    fun adminReviewPayment(submission: PaymentSubmission, approve: Boolean) {
        if (!requireAdminUnlocked()) return
        viewModelScope.launch {
            repository.reviewPaymentSubmission(submission, approve, appSettings.value.planDurationDays)
                .onSuccess {
                    showToast(if (approve) "Approved & activated Premium for ${submission.userName}!" else "Payment rejected.")
                }
                .onFailure { showToast(it.localizedMessage ?: "Failed to review payment.") }
        }
    }

    override fun onCleared() {
        super.onCleared()
        _adminLockState.value = AdminLockState.Locked()
        cachedAdminLock = null
        PianoSynthEngine.stop()
    }
}
