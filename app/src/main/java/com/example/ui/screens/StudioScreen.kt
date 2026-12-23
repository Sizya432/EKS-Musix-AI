package com.example.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AiTaskState
import com.example.data.LocalizedStrings
import com.example.data.MusicTab
import com.example.data.meterSubdivisionLabel
import com.example.ui.EksViewModel
import com.example.ui.components.AutoBonusOfferBanner
import com.example.ui.components.BottomPianoRollDock
import com.example.ui.components.ExportActionTile
import com.example.ui.components.FullSheetMusicDialog
import com.example.ui.components.SheetMusicPreviewCard
import com.example.ui.components.TrialCountdownBanner
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.StudioTeal

private enum class StudioSubTab { SHEET, ANALYSIS, EXPORTS, LIBRARY }

@Composable
fun StudioScreen(
    viewModel: EksViewModel,
    strings: LocalizedStrings
) {
    val context = LocalContext.current
    val record by viewModel.activeTranscription.collectAsStateWithLifecycle()
    val savedList by viewModel.savedTranscriptions.collectAsStateWithLifecycle()
    val access by viewModel.accessStatus.collectAsStateWithLifecycle()
    val settings by viewModel.appSettings.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val playheadBeat by viewModel.playheadBeat.collectAsStateWithLifecycle()

    var socialUrl by remember { mutableStateOf("") }
    var userNotes by remember { mutableStateOf("") }
    var subTab by remember { mutableStateOf(StudioSubTab.SHEET) }
    var pinLiveScore by remember { mutableStateOf(true) }
    var showFullSheet by remember { mutableStateOf(false) }
    val notes = remember(record) { record.noteEvents() }

    // Zero-permission SAF picker supporting ANY media format from device
    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri)
            val name = queryDisplayName(context, uri) ?: "device_media"
            viewModel.transcribeLocalUri(context, uri, name, mime, userNotes)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Scrollable top workspace
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Auto-Bonus live offer banner when enabled by Admin
            AutoBonusOfferBanner(
                settings = settings,
                onClaimCode = { viewModel.redeemBonusCode(it) }
            )

            // Live 7-Day Free Trial Countdown (ticks automatically every second from install date)
            if (access.isTrialActive) {
                TrialCountdownBanner(
                    days = access.trialDaysRemaining,
                    hours = access.trialHoursRemaining,
                    minutes = access.trialMinutesRemaining,
                    seconds = access.trialSecondsRemaining,
                    startedAtMs = access.trialStartedAtMs,
                    onUpgradeClick = { viewModel.selectTab(MusicTab.PREMIUM) }
                )
            }

            // Expired Trial Warning Banner
            if (!access.hasFullAccess) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CrimsonContainer)
                        .border(1.dp, CrimsonAlert.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(18.dp))
                    Text(
                        text = strings.expiredLockNotice,
                        style = MaterialTheme.typography.bodyMedium,
                        color = IvoryText,
                        modifier = Modifier.weight(1f)
                    )
                    MetaBadge("${access.previewLimitSeconds}s MAX", CrimsonAlert)
                }
            }

            // Studio Upload Hero Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_studio_hero),
                    contentDescription = "AI transcription studio backdrop",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(ObsidianVoid.copy(alpha = 0.80f), ObsidianVoid.copy(alpha = 0.94f))
                            )
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.studioHeading,
                                style = MaterialTheme.typography.labelMedium,
                                color = ChampagneGoldBright
                            )
                            Text(
                                text = record.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = IvoryText,
                                maxLines = 1
                            )
                        }
                        IconButton(
                            onClick = { viewModel.saveCurrentTranscription() },
                            modifier = Modifier.testTag("save_transcription_button")
                        ) {
                            Icon(Icons.Filled.BookmarkAdd, contentDescription = strings.saveProject, tint = ChampagneGoldBright)
                        }
                    }

                    // Key / Automatic Time Signature / BPM Metadata Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MetaBadge("METER ${record.timeSignature}", StudioTeal)
                        MetaBadge(record.keySignature, ChampagneGoldBright)
                        MetaBadge("${record.tempoBpm} BPM", EmeraldLive)
                    }

                    // Upload any local format button
                    Button(
                        onClick = {
                            mediaPicker.launch(arrayOf("audio/*", "video/*", "*/*"))
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampagneGold,
                            contentColor = ObsidianVoid
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("upload_local_media_button")
                    ) {
                        Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (access.hasFullAccess) "${strings.uploadMedia} • ${strings.uploadLimitlessTag}"
                            else "${strings.uploadMedia} • ${String.format(strings.uploadPreviewTag, access.previewLimitSeconds)}",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 2
                        )
                    }

                    // Social media link input + AI analyze button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = socialUrl,
                            onValueChange = { socialUrl = it },
                            placeholder = { Text(strings.pasteSocialLink, maxLines = 1, fontSize = 12.sp) },
                            leadingIcon = { Icon(Icons.Filled.Link, contentDescription = null, tint = StudioTeal) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("social_link_input")
                        )
                        Button(
                            onClick = { viewModel.transcribeSocialLink(socialUrl, userNotes) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StudioTeal,
                                contentColor = ObsidianVoid
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("transcribe_link_button")
                        ) {
                            Text(
                                text = strings.analyseButton,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    OutlinedTextField(
                        value = userNotes,
                        onValueChange = { userNotes = it },
                        placeholder = { Text(strings.optionalNotesHint, fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("transcription_notes_input")
                    )

                    AnimatedVisibility(visible = aiState !is AiTaskState.Idle) {
                        when (val st = aiState) {
                            is AiTaskState.Loading -> Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ObsidianSurfaceHigh)
                                    .padding(10.dp)
                            ) {
                                CircularProgressIndicator(Modifier.size(18.dp), color = ChampagneGold, strokeWidth = 2.dp)
                                Text(st.statusMessage, style = MaterialTheme.typography.bodyMedium, color = ChampagneGoldBright)
                            }
                            is AiTaskState.Success -> Text(
                                text = st.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = EmeraldLive
                            )
                            is AiTaskState.Error -> Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CrimsonContainer)
                                    .border(1.dp, CrimsonAlert.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                    .padding(10.dp)
                            ) {
                                SelectionContainer {
                                    Text(
                                        text = st.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = IvoryText
                                    )
                                }
                            }
                            AiTaskState.Idle -> Unit
                        }
                    }
                }
            }

            // Studio Sub-navigation Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    StudioSubTab.SHEET to strings.musicSheet,
                    StudioSubTab.ANALYSIS to strings.analysis,
                    StudioSubTab.EXPORTS to strings.exports,
                    StudioSubTab.LIBRARY to strings.library
                ).forEach { (tab, label) ->
                    FilterChip(
                        selected = subTab == tab,
                        onClick = { subTab = tab },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChampagneGold.copy(alpha = 0.22f),
                            selectedLabelColor = ChampagneGoldBright
                        ),
                        modifier = Modifier.testTag("studio_subtab_${tab.name.lowercase()}")
                    )
                }
            }

            when (subTab) {
                StudioSubTab.SHEET -> {
                    SheetMusicPreviewCard(
                        title = record.title,
                        keySignature = record.keySignature,
                        timeSignature = record.timeSignature,
                        tempoBpm = record.tempoBpm.toInt(),
                        chords = record.chords,
                        notes = notes,
                        playheadBeat = playheadBeat,
                        isPlaying = isPlaying,
                        onPlayToggle = { viewModel.togglePlayback() },
                        onSeekToBeat = { beat -> viewModel.seekPlaybackToBeat(beat) },
                        onOpenFullSheet = { showFullSheet = true }
                    )
                    OutlinedButton(
                        onClick = { showFullSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_full_sheet_button")
                    ) {
                        Icon(Icons.Filled.Fullscreen, contentDescription = null, tint = ChampagneGoldBright, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Open Full Music Sheet (${record.timeSignature})",
                            color = ChampagneGoldBright,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Text(
                        text = strings.sheetSyncTip,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ParchmentMuted
                    )
                }

                StudioSubTab.ANALYSIS -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(ObsidianSurface)
                            .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(strings.detectedPerspective, style = MaterialTheme.typography.titleLarge, color = IvoryText)
                        Text(
                            "${record.genre}  •  ${"%.1f".format(record.durationSeconds)}s  •  Meter ${record.timeSignature}",
                            color = StudioTeal,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            meterSubdivisionLabel(record.timeSignature),
                            color = ParchmentMuted,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(strings.chordProgression, style = MaterialTheme.typography.titleMedium, color = ChampagneGoldBright)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            record.chords.take(8).forEach { chord ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ChampagneGold.copy(alpha = 0.16f))
                                        .border(1.dp, ChampagneGold.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(chord, style = MaterialTheme.typography.labelMedium, color = ChampagneGoldBright)
                                }
                            }
                        }
                        Text(strings.detectedInstruments, style = MaterialTheme.typography.titleMedium, color = StudioTeal)
                        Text(record.instruments.joinToString(" • "), color = IvoryText, style = MaterialTheme.typography.bodyMedium)
                        Text(strings.coachingNotes, style = MaterialTheme.typography.titleMedium, color = EmeraldLive)
                        record.practiceTips.forEach { tip ->
                            Text("• $tip", color = ParchmentMuted, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                StudioSubTab.EXPORTS -> {
                    val locked = !access.hasFullAccess
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ExportActionTile(
                            title = strings.downloadPianoRollVideo,
                            subtitle = strings.downloadPianoRollVideoSub,
                            icon = Icons.Filled.VideoFile,
                            locked = locked,
                            accent = StudioTeal,
                            onClick = { viewModel.exportPianoRollVideo(context) },
                            testTag = "export_piano_roll_video_button"
                        )
                        ExportActionTile(
                            title = strings.downloadAudioOnly,
                            subtitle = strings.downloadAudioOnlySub,
                            icon = Icons.Filled.GraphicEq,
                            locked = locked,
                            accent = ChampagneGold,
                            onClick = { viewModel.exportWav(context = context) },
                            testTag = "export_wav_button"
                        )
                        ExportActionTile(
                            title = strings.downloadMidi,
                            subtitle = "${strings.downloadMidiSub} (${record.timeSignature})",
                            icon = Icons.Filled.MusicNote,
                            locked = locked,
                            accent = StudioTeal,
                            onClick = { viewModel.exportMidi(context = context) },
                            testTag = "export_midi_button"
                        )
                        ExportActionTile(
                            title = strings.downloadSheetPdf,
                            subtitle = strings.downloadSheetPdfSub,
                            icon = Icons.Filled.PictureAsPdf,
                            locked = locked,
                            accent = ChampagneGoldBright,
                            onClick = { viewModel.exportSheetPdf(context = context) },
                            testTag = "export_pdf_button"
                        )
                        ExportActionTile(
                            title = strings.downloadMusicXml,
                            subtitle = strings.downloadMusicXmlSub,
                            icon = Icons.Filled.Code,
                            locked = locked,
                            accent = EmeraldLive,
                            onClick = { viewModel.exportMusicXml(context = context) },
                            testTag = "export_xml_button"
                        )
                    }
                }

                StudioSubTab.LIBRARY -> {
                    if (savedList.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(ObsidianSurface)
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.AudioFile, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(32.dp))
                            Text(strings.emptyLibraryTitle, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                            Text(strings.emptyLibrarySubtitle, style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            savedList.forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(ObsidianSurfaceHigh)
                                        .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
                                        .clickable { viewModel.loadTranscription(item) }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.title, style = MaterialTheme.typography.titleMedium, color = IvoryText, maxLines = 1)
                                        Text(
                                            "${item.timeSignature} • ${item.keySignature} • ${item.tempoBpm} BPM • ${item.genre}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = ParchmentMuted
                                        )
                                    }
                                    IconButton(onClick = { viewModel.deleteTranscription(item.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete transcription", tint = CrimsonAlert)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        // Compact Live Concert Score synced directly above the Piano Roll (shows automatically on non-SHEET tabs or when pinned)
        val showDockedLiveScore = pinLiveScore && subTab != StudioSubTab.SHEET
        AnimatedVisibility(visible = showDockedLiveScore) {
            SheetMusicPreviewCard(
                title = record.title,
                keySignature = record.keySignature,
                timeSignature = record.timeSignature,
                tempoBpm = record.tempoBpm.toInt(),
                chords = record.chords,
                notes = notes,
                playheadBeat = playheadBeat,
                isPlaying = isPlaying,
                onPlayToggle = { viewModel.togglePlayback() },
                onSeekToBeat = { beat -> viewModel.seekPlaybackToBeat(beat) },
                onOpenFullSheet = { showFullSheet = true },
                compact = true,
                showHeader = false
            )
        }

        // PERMANENTLY ANCHORED BOTTOM 88-KEY STANDARD PIANO ROLL (ALL KEYS VISIBLE!)
        BottomPianoRollDock(
            notes = notes,
            tempoBpm = record.tempoBpm.toInt(),
            timeSignature = record.timeSignature,
            playheadBeat = playheadBeat,
            isPlaying = isPlaying,
            previewOnly = !access.hasFullAccess || record.previewOnly,
            onPlayToggle = { viewModel.togglePlayback() },
            previewLimitSeconds = if (access.hasFullAccess) 10 else access.previewLimitSeconds,
            liveScoreActive = if (subTab == StudioSubTab.SHEET) true else pinLiveScore,
            onLiveScoreToggle = {
                if (subTab != StudioSubTab.SHEET) {
                    pinLiveScore = !pinLiveScore
                } else {
                    viewModel.showToast("Live Concert Score is active above the Piano Roll!")
                }
            },
            onExportVideoClick = { viewModel.exportPianoRollVideo(context) }
        )
    }

    if (showFullSheet) {
        FullSheetMusicDialog(
            title = record.title,
            keySignature = record.keySignature,
            timeSignature = record.timeSignature,
            tempoBpm = record.tempoBpm.toInt(),
            chords = record.chords,
            notes = notes,
            playheadBeat = playheadBeat,
            isPlaying = isPlaying,
            onPlayToggle = { viewModel.togglePlayback() },
            onSeekToBeat = { beat -> viewModel.seekPlaybackToBeat(beat) },
            onTimeSignatureSelected = { newMeter -> viewModel.updateActiveTimeSignature(newMeter) },
            onExportPdf = { viewModel.exportSheetPdf(context = context) },
            onExportMusicXml = { viewModel.exportMusicXml(context = context) },
            onDismiss = { showFullSheet = false }
        )
    }
}

@Composable
private fun MetaBadge(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelMedium, color = color, fontSize = 10.sp)
    }
}

private fun queryDisplayName(context: android.content.Context, uri: Uri): String? {
    return try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    } catch (_: Exception) {
        null
    }
}
