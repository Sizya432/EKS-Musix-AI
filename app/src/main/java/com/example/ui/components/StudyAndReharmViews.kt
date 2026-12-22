package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.PianoSynthEngine
import com.example.data.NoteEvent
import com.example.data.ReharmTechnique
import com.example.data.StudyAndReharmCatalog
import com.example.data.StudyMaterial
import com.example.data.TranscriptionRecord
import com.example.data.meterSubdivisionLabel
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.StudioTeal

/**
 * Essential Conservatory Study Materials Vault covering Beginner, Intermediate, and Advanced
 * levels across all instruments, with deep dedicated tracks for Piano & Keys.
 */
@Composable
fun StudyMaterialsVaultView() {
    var selectedLevel by remember { mutableStateOf("All") }
    var selectedInstrument by remember { mutableStateOf("Piano & Keys") }

    val availableInstruments = remember {
        listOf("All", "Piano & Keys", "Guitar", "Bass", "Violin & Strings", "Drums & Rhythm", "Vocals", "Saxophone & Brass")
    }

    val filtered = remember(selectedLevel, selectedInstrument) {
        StudyAndReharmCatalog.studyMaterials.filter { mat ->
            (selectedLevel == "All" || mat.level == selectedLevel) &&
                (selectedInstrument == "All" || mat.instrument == selectedInstrument)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Vault Header Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(ObsidianSurfaceHigh)
                .border(1.dp, ChampagneGold.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.MenuBook, contentDescription = null, tint = ChampagneGoldBright)
                Text("Essential Study Materials Vault", style = MaterialTheme.typography.titleLarge, color = IvoryText)
            }
            Text(
                "Structured daily practice guides for Beginner, Intermediate, and Advanced musicians across every instrument — with an intensive 9-module Piano Conservatory curriculum.",
                style = MaterialTheme.typography.bodyMedium,
                color = ParchmentMuted
            )
        }

        // Level Filter Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StudyAndReharmCatalog.studyLevels.forEach { lvl ->
                FilterChip(
                    selected = selectedLevel == lvl,
                    onClick = { selectedLevel = lvl },
                    label = { Text(lvl, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChampagneGold.copy(alpha = 0.24f),
                        selectedLabelColor = ChampagneGoldBright
                    ),
                    modifier = Modifier.testTag("study_level_${lvl.lowercase()}")
                )
            }
        }

        // Instrument Filter Row (Piano & Keys selected first!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            availableInstruments.forEach { inst ->
                FilterChip(
                    selected = selectedInstrument == inst,
                    onClick = { selectedInstrument = inst },
                    label = { Text(inst, style = MaterialTheme.typography.labelSmall) },
                    leadingIcon = if (inst == "Piano & Keys") {
                        { Icon(Icons.Filled.Piano, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StudioTeal.copy(alpha = 0.22f),
                        selectedLabelColor = StudioTeal,
                        selectedLeadingIconColor = StudioTeal
                    ),
                    modifier = Modifier.testTag("study_inst_${inst.lowercase().replace(" ", "_").replace("&", "and")}")
                )
            }
        }

        if (filtered.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(ObsidianSurface)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Filled.MusicNote, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(28.dp))
                Text("No study pack matches this exact filter.", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                OutlinedButton(
                    onClick = {
                        selectedLevel = "All"
                        selectedInstrument = "All"
                    },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Show All Materials", color = StudioTeal)
                }
            }
        } else {
            filtered.forEach { mat ->
                StudyMaterialCard(material = mat)
            }
        }
    }
}

@Composable
private fun StudyMaterialCard(material: StudyMaterial) {
    val levelColor = when (material.level) {
        "Beginner" -> EmeraldLive
        "Intermediate" -> StudioTeal
        else -> ChampagneGoldBright
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ObsidianSurface)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
            .testTag("study_card_${material.id}"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(levelColor.copy(alpha = 0.16f))
                        .border(1.dp, levelColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(material.level.uppercase(), style = MaterialTheme.typography.labelSmall, color = levelColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
                Text(material.instrument, style = MaterialTheme.typography.labelSmall, color = ParchmentMuted)
            }
            Text("${material.dailyMinutes} min/day • ${material.focusTag}", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
        }

        Text(material.title, style = MaterialTheme.typography.titleMedium, color = IvoryText)
        Text(material.summary, style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)

        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            material.checklist.forEach { step ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = StudioTeal,
                        modifier = Modifier.padding(top = 2.dp).size(15.dp)
                    )
                    Text(step, style = MaterialTheme.typography.bodySmall, color = IvoryText)
                }
            }
        }

        Button(
            onClick = {
                if (material.playSequential) {
                    val seq = material.referenceNotes.mapIndexed { idx, midi ->
                        NoteEvent(
                            pitchMidi = midi,
                            startBeat = idx * 0.65,
                            durationBeats = 0.62,
                            velocity = 96,
                            hand = if (midi < 56) "LH" else "RH"
                        )
                    }
                    PianoSynthEngine.startPlayback(
                        notes = seq,
                        tempoBpm = 80,
                        onBeatUpdate = {},
                        onComplete = {}
                    )
                } else {
                    PianoSynthEngine.playChord(
                        midis = material.referenceNotes,
                        durationBeats = 2.2,
                        velocity = 94,
                        strumStepBeats = 0.04
                    )
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.height(48.dp).testTag("study_listen_${material.id}")
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Listen Drill (${if (material.playSequential) "Pattern" else "Voicing"})", style = MaterialTheme.typography.labelLarge)
        }
    }
}

/**
 * Complete Reharmonization Lab connected directly to the user's analysed Studio playback.
 * Shows live chord substitution voicings, instrument-by-instrument approach guides, and 8
 * playable A/B reharmonization techniques.
 */
@Composable
fun ReharmonizationLabView(
    activeRecord: TranscriptionRecord
) {
    val liveSuggestions = remember(activeRecord.chords) {
        StudyAndReharmCatalog.buildSuggestionsForAnalysedChords(activeRecord.chords)
    }
    var selectedGuideIdx by remember { mutableStateOf(0) }
    val selectedGuide = StudyAndReharmCatalog.instrumentGuides.getOrElse(selectedGuideIdx) {
        StudyAndReharmCatalog.instrumentGuides.first()
    }
    var playingTechKey by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Analysed Playback Companion Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(ObsidianSurfaceHigh)
                .border(1.dp, StudioTeal.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = StudioTeal)
                Text("Reharmonization Lab", style = MaterialTheme.typography.titleLarge, color = IvoryText)
            }
            Text(
                "Connected to analysed playback: \"${activeRecord.title}\"",
                style = MaterialTheme.typography.bodyMedium,
                color = ChampagneGoldBright
            )
            Text(
                "${activeRecord.keySignature} • Meter ${activeRecord.timeSignature} (${meterSubdivisionLabel(activeRecord.timeSignature)}) • ${activeRecord.tempoBpm} BPM",
                style = MaterialTheme.typography.labelSmall,
                color = ParchmentMuted
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                activeRecord.chords.forEach { ch ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ChampagneGold.copy(alpha = 0.16f))
                            .border(1.dp, ChampagneGold.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(ch, style = MaterialTheme.typography.labelMedium, color = ChampagneGoldBright)
                    }
                }
            }
        }

        // Live Chord Substitutions for Analysed Song
        if (liveSuggestions.isNotEmpty()) {
            Text(
                "Live Substitutes for Your Analysed Chords",
                style = MaterialTheme.typography.titleMedium,
                color = ChampagneGoldBright
            )
            liveSuggestions.forEachIndexed { idx, sug ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianSurface)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${sug.originalChord}  →  ${sug.substituteChord}",
                            style = MaterialTheme.typography.titleSmall,
                            color = StudioTeal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(sug.technique, style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                    Text(sug.howToPlay, style = MaterialTheme.typography.bodySmall, color = ParchmentMuted)
                    OutlinedButton(
                        onClick = {
                            PianoSynthEngine.playChord(
                                midis = sug.midiVoicing,
                                durationBeats = 2.4,
                                velocity = 95,
                                strumStepBeats = 0.05
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp).testTag("reharm_play_sug_$idx")
                    ) {
                        Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = ChampagneGoldBright, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Play Voicing", color = ChampagneGoldBright)
                    }
                }
            }
        }

        // Instrument-by-Instrument Approach Guide
        Text(
            "How Each Instrument Approaches Reharmonization",
            style = MaterialTheme.typography.titleMedium,
            color = StudioTeal
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StudyAndReharmCatalog.instrumentGuides.forEachIndexed { idx, g ->
                FilterChip(
                    selected = selectedGuideIdx == idx,
                    onClick = { selectedGuideIdx = idx },
                    label = { Text(g.instrument, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StudioTeal.copy(alpha = 0.24f),
                        selectedLabelColor = StudioTeal
                    ),
                    modifier = Modifier.testTag("reharm_guide_${idx}")
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(ObsidianSurface)
                .border(1.dp, StudioTeal.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("${selectedGuide.instrument} — ${selectedGuide.role}", style = MaterialTheme.typography.titleMedium, color = IvoryText)
            Text("Register: ${selectedGuide.recommendedRegisters}", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
            selectedGuide.approachRules.forEach { rule ->
                Text("• $rule", style = MaterialTheme.typography.bodyMedium, color = IvoryText)
            }
            Text("Watch out: ${selectedGuide.watchOut}", style = MaterialTheme.typography.bodySmall, color = ParchmentMuted)
        }

        // 8 Master Reharmonization Techniques with A/B Playback Comparison
        Text(
            "8 Master Techniques (Compare Original vs. Reharm)",
            style = MaterialTheme.typography.titleMedium,
            color = ChampagneGoldBright
        )
        StudyAndReharmCatalog.reharmTechniques.forEach { tech ->
            ReharmTechniqueCard(
                tech = tech,
                playingKey = playingTechKey,
                onPlayProgression = { key, chords ->
                    if (playingTechKey == key) {
                        PianoSynthEngine.stop()
                        playingTechKey = null
                    } else {
                        val events = buildSequentialChordEvents(chords)
                        playingTechKey = key
                        PianoSynthEngine.startPlayback(
                            notes = events,
                            tempoBpm = 76,
                            onBeatUpdate = {},
                            onComplete = { if (playingTechKey == key) playingTechKey = null }
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun ReharmTechniqueCard(
    tech: ReharmTechnique,
    playingKey: String?,
    onPlayProgression: (String, List<List<Int>>) -> Unit
) {
    val origKey = "${tech.id}_orig"
    val reharmKey = "${tech.id}_reharm"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ObsidianSurface)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(tech.name, style = MaterialTheme.typography.titleMedium, color = IvoryText, modifier = Modifier.weight(1f))
            Text(tech.tag, style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
        }
        Text(tech.ruleSummary, style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
        Text("Original: ${tech.originalProgressionLabel}", style = MaterialTheme.typography.labelSmall, color = IvoryText)
        Text("Reharm: ${tech.reharmProgressionLabel}", style = MaterialTheme.typography.labelSmall, color = StudioTeal, fontWeight = FontWeight.SemiBold)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { onPlayProgression(origKey, tech.originalChordsMidi) },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("reharm_orig_${tech.id}")
            ) {
                Icon(
                    if (playingKey == origKey) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = IvoryText,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(if (playingKey == origKey) "Stop" else "Original", color = IvoryText, style = MaterialTheme.typography.labelMedium)
            }
            Button(
                onClick = { onPlayProgression(reharmKey, tech.reharmChordsMidi) },
                colors = ButtonDefaults.buttonColors(containerColor = StudioTeal, contentColor = ObsidianVoid),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("reharm_play_${tech.id}")
            ) {
                Icon(
                    if (playingKey == reharmKey) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(if (playingKey == reharmKey) "Stop" else "Reharm", style = MaterialTheme.typography.labelMedium)
            }
        }
        Text("Ensemble Tip: ${tech.instrumentTip}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
    }
}

private fun buildSequentialChordEvents(chords: List<List<Int>>): List<NoteEvent> {
    val events = mutableListOf<NoteEvent>()
    chords.forEachIndexed { chordIdx, midis ->
        val start = chordIdx * 2.5
        midis.forEach { midi ->
            events.add(
                NoteEvent(
                    pitchMidi = midi,
                    startBeat = start,
                    durationBeats = 2.35,
                    velocity = if (midi < 54) 94 else 88,
                    hand = if (midi < 56) "LH" else "RH"
                )
            )
        }
    }
    return events
}
