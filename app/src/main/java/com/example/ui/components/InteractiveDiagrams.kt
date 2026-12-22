package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.PianoSynthEngine
import com.example.data.DiagramType
import com.example.data.NoteEvent
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.StudioTeal
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun AcademyIllustration(
    type: DiagramType,
    highlightKey: String,
    demoNotes: List<NoteEvent> = emptyList(),
    tempoBpm: Int = 110,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ObsidianVoid)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val label = when (type) {
            DiagramType.CIRCLE_OF_FIFTHS -> "Interactive Circle of Fifths • Tap any key to hear triad"
            DiagramType.KEYBOARD_CHORDS -> "Chord Voicing Keys • Tap keys or play chord"
            DiagramType.RHYTHM_GRID -> "Interactive Groove Matrix • Tap pads & play loop"
            DiagramType.GUITAR_FRETBOARD -> "CAGED Fretboard Map • Tap strings or strum"
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = ChampagneGold,
                modifier = Modifier.weight(1f)
            )
            if (demoNotes.isNotEmpty()) {
                AssistChip(
                    onClick = {
                        val preview = demoNotes.take(12)
                        PianoSynthEngine.startPlayback(
                            notes = preview,
                            tempoBpm = tempoBpm,
                            onBeatUpdate = {},
                            onComplete = {}
                        )
                    },
                    label = { Text("Hear It", style = MaterialTheme.typography.labelSmall) },
                    leadingIcon = {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, Modifier.size(16.dp))
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = ChampagneGold.copy(alpha = 0.16f),
                        labelColor = ChampagneGoldBright,
                        leadingIconContentColor = ChampagneGoldBright
                    ),
                    modifier = Modifier.testTag("diagram_hear_it_button")
                )
            }
        }
        when (type) {
            DiagramType.CIRCLE_OF_FIFTHS -> CircleOfFifthsDiagram(highlightKey)
            DiagramType.KEYBOARD_CHORDS -> ChordKeyboardDiagram()
            DiagramType.RHYTHM_GRID -> RhythmGridDiagram()
            DiagramType.GUITAR_FRETBOARD -> GuitarFretboardDiagram()
        }
    }
}

@Composable
private fun CircleOfFifthsDiagram(highlightKey: String) {
    val majorKeys = listOf("C", "G", "D", "A", "E", "B", "F♯", "D♭", "A♭", "E♭", "B♭", "F")
    val majorRoots = listOf(60, 67, 62, 69, 64, 71, 66, 61, 68, 63, 70, 65)
    val minorKeys = listOf("Am", "Em", "Bm", "F♯m", "C♯m", "G♯m", "E♭m", "B♭m", "Fm", "Cm", "Gm", "Dm")
    val minorRoots = listOf(57, 64, 59, 66, 61, 68, 63, 58, 65, 60, 67, 62)

    var selectedLabel by remember(highlightKey) { mutableStateOf("Tap any wedge to hear Major / Minor triad") }
    var selectedIdx by remember { mutableIntStateOf(-1) }
    var selectedMinor by remember { mutableStateOf(false) }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(216.dp)
                .pointerInput(Unit) {
                    detectTapGestures { pos ->
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val outerR = minOf(cx, cy) - 10f
                        val innerR = outerR * 0.65f
                        val coreR = outerR * 0.34f
                        val dx = pos.x - cx
                        val dy = pos.y - cy
                        val dist = hypot(dx, dy)
                        if (dist in coreR..outerR) {
                            var deg = (atan2(dy, dx) * 180.0 / PI) + 90.0
                            if (deg < 0.0) deg += 360.0
                            val idx = (((deg + 15.0) % 360.0) / 30.0).toInt().coerceIn(0, 11)
                            val isMinorRing = dist < innerR
                            selectedIdx = idx
                            selectedMinor = isMinorRing
                            if (isMinorRing) {
                                val r = minorRoots[idx]
                                selectedLabel = "Playing ${minorKeys[idx]} (minor triad)"
                                PianoSynthEngine.playChord(listOf(r, r + 3, r + 7), durationBeats = 1.4)
                            } else {
                                val r = majorRoots[idx]
                                selectedLabel = "Playing ${majorKeys[idx]} Major (triad)"
                                PianoSynthEngine.playChord(listOf(r, r + 4, r + 7), durationBeats = 1.4)
                            }
                        }
                    }
                }
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val outerR = minOf(cx, cy) - 10f
            val innerR = outerR * 0.65f
            val coreR = outerR * 0.34f

            drawCircle(ObsidianSurfaceHigh, radius = outerR, center = Offset(cx, cy))
            drawCircle(ObsidianBorder, radius = outerR, center = Offset(cx, cy), style = Stroke(2f))
            drawCircle(Color(0xFF141B2D), radius = innerR, center = Offset(cx, cy))
            drawCircle(ObsidianBorder, radius = innerR, center = Offset(cx, cy), style = Stroke(1.5f))
            drawCircle(ObsidianVoid, radius = coreR, center = Offset(cx, cy))

            // Divider spokes
            for (i in 0 until 12) {
                val angle = ((i * 30.0) - 105.0) * (PI / 180.0)
                drawLine(
                    color = ObsidianBorder.copy(alpha = 0.55f),
                    start = Offset(cx + coreR * cos(angle).toFloat(), cy + coreR * sin(angle).toFloat()),
                    end = Offset(cx + outerR * cos(angle).toFloat(), cy + outerR * sin(angle).toFloat()),
                    strokeWidth = 1f
                )
            }

            val majPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 24f
                textAlign = android.graphics.Paint.Align.CENTER
                typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)
            }
            val minPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 18f
                textAlign = android.graphics.Paint.Align.CENTER
            }
            val nc = drawContext.canvas.nativeCanvas
            for (i in 0 until 12) {
                val angle = ((i * 30.0) - 90.0) * (PI / 180.0)
                val mx = cx + (outerR * 0.82f) * cos(angle).toFloat()
                val my = cy + (outerR * 0.82f) * sin(angle).toFloat()
                val isHi = highlightKey.startsWith(majorKeys[i].take(1), ignoreCase = true)
                val isSelectedMaj = selectedIdx == i && !selectedMinor
                if (isSelectedMaj) {
                    drawCircle(ChampagneGold.copy(alpha = 0.35f), radius = 24f, center = Offset(mx, my))
                }
                majPaint.color = if (isSelectedMaj || isHi) android.graphics.Color.rgb(246, 212, 131) else android.graphics.Color.rgb(245, 241, 230)
                nc.drawText(majorKeys[i], mx, my + 8f, majPaint)

                val nx = cx + (innerR * 0.77f) * cos(angle).toFloat()
                val ny = cy + (innerR * 0.77f) * sin(angle).toFloat()
                val isSelectedMin = selectedIdx == i && selectedMinor
                if (isSelectedMin) {
                    drawCircle(StudioTeal.copy(alpha = 0.35f), radius = 19f, center = Offset(nx, ny))
                }
                minPaint.color = if (isSelectedMin) android.graphics.Color.rgb(255, 255, 255) else android.graphics.Color.rgb(45, 212, 191)
                nc.drawText(minorKeys[i], nx, ny + 6f, minPaint)
            }
            majPaint.textSize = 16f
            majPaint.color = android.graphics.Color.rgb(229, 185, 92)
            nc.drawText("5THS", cx, cy + 6f, majPaint)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = selectedLabel,
            style = MaterialTheme.typography.labelSmall,
            color = ParchmentMuted
        )
    }
}

@Composable
private fun ChordKeyboardDiagram() {
    val whiteNames = listOf("C4" to 60, "D4" to 62, "E4" to 64, "F4" to 65, "G4" to 67, "A4" to 69, "B4" to 71, "C5" to 72)
    val highlighted = listOf(60, 64, 67, 71) // Cmaj7 voicing
    val highlightedSet = highlighted.toSet()
    var lastPlayed by remember { mutableStateOf("Highlighted: Cmaj7 (C–E–G–B)") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            whiteNames.forEach { (name, midi) ->
                val active = midi in highlightedSet
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(90.dp)
                        .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                        .background(if (active) ChampagneGoldBright else Color(0xFFF6F3EB))
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                        .clickable {
                            lastPlayed = "Played key $name"
                            PianoSynthEngine.playKey(midi)
                        },
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Text(
                        text = name,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) ObsidianVoid else Color(0xFF333742),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(lastPlayed, style = MaterialTheme.typography.labelSmall, color = ParchmentMuted)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AssistChip(
                    onClick = {
                        lastPlayed = "Arpeggiated Cmaj7"
                        PianoSynthEngine.playChord(highlighted, durationBeats = 1.4, strumStepBeats = 0.25)
                    },
                    label = { Text("Arpeggiate", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("diagram_arpeggiate_chord")
                )
                AssistChip(
                    onClick = {
                        lastPlayed = "Struck Cmaj7 chord"
                        PianoSynthEngine.playChord(highlighted, durationBeats = 1.6)
                    },
                    label = { Text("Play Chord", style = MaterialTheme.typography.labelSmall) },
                    leadingIcon = { Icon(Icons.Default.PlayArrow, null, Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("diagram_play_chord")
                )
            }
        }
    }
}

@Composable
private fun RhythmGridDiagram() {
    val labels = listOf("Kick", "Rim/Clave", "Shaker")
    val grid = remember {
        listOf(
            mutableStateListOf(1, 0, 0, 0, 0, 0, 1, 0, 0, 1, 0, 0),
            mutableStateListOf(1, 0, 0, 1, 0, 0, 1, 0, 1, 0, 0, 0),
            mutableStateListOf(1, 0, 1, 1, 0, 1, 1, 0, 1, 1, 0, 1)
        )
    }
    var groovePlaying by remember { mutableStateOf(false) }
    var currentStep by remember { mutableIntStateOf(-1) }

    DisposableEffect(Unit) {
        onDispose { groovePlaying = false }
    }

    LaunchedEffect(groovePlaying) {
        if (!groovePlaying) {
            currentStep = -1
            return@LaunchedEffect
        }
        var step = 0
        while (groovePlaying) {
            currentStep = step
            if (grid[0][step] == 1) PianoSynthEngine.playRhythmPulse(0)
            if (grid[1][step] == 1) PianoSynthEngine.playRhythmPulse(1)
            if (grid[2][step] == 1) PianoSynthEngine.playRhythmPulse(2)
            delay(185L)
            step = (step + 1) % 12
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        labels.forEachIndexed { laneIdx, label ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = ParchmentMuted,
                    modifier = Modifier.weight(0.24f)
                )
                Row(
                    modifier = Modifier.weight(0.76f),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    for (idx in 0 until 12) {
                        val hit = grid[laneIdx][idx]
                        val isNow = currentStep == idx
                        val color = when {
                            hit == 0 -> if (isNow) ChampagneGold.copy(alpha = 0.25f) else ObsidianSurfaceHigh
                            laneIdx == 0 -> if (isNow) ChampagneGoldBright else ChampagneGold
                            laneIdx == 1 -> if (isNow) Color(0xFF67E8F9) else StudioTeal
                            else -> if (isNow) Color(0xFF93C5FD) else Color(0xFF5D769E)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .height(26.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(color)
                                .border(
                                    width = if (isNow || idx % 3 == 0) 1.dp else 0.dp,
                                    color = if (isNow) ChampagneGoldBright else ChampagneGold.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .clickable {
                                    grid[laneIdx][idx] = if (hit == 1) 0 else 1
                                    if (grid[laneIdx][idx] == 1) PianoSynthEngine.playRhythmPulse(laneIdx)
                                }
                        )
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                if (groovePlaying) "Playing 12-step pulse…" else "Tap squares to edit • beat groups of 3",
                style = MaterialTheme.typography.labelSmall,
                color = ParchmentMuted
            )
            AssistChip(
                onClick = { groovePlaying = !groovePlaying },
                label = { Text(if (groovePlaying) "Stop" else "Play Groove", style = MaterialTheme.typography.labelSmall) },
                leadingIcon = {
                    Icon(if (groovePlaying) Icons.Default.Stop else Icons.Default.PlayArrow, null, Modifier.size(16.dp))
                },
                modifier = Modifier.testTag("diagram_play_groove")
            )
        }
    }
}

@Composable
private fun GuitarFretboardDiagram() {
    // Standard tuning from top (high E) to bottom (low E)
    val openStringMidis = listOf(64, 59, 55, 50, 45, 40)
    val gMajorChord = listOf(67, 59, 55, 50, 47, 43) // G - B - G - D - B - G (strums low->high)
    val dots = listOf(0 to 3, 1 to 2, 2 to 0, 3 to 0, 4 to 3, 5 to 3, 2 to 2, 3 to 2, 4 to 1)
    var lastText by remember { mutableStateOf("Tap any dot or string to pluck") }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
                .pointerInput(Unit) {
                    detectTapGestures { pos ->
                        val strings = 6
                        val frets = 6
                        val padX = 28f
                        val padY = 18f
                        val w = size.width - padX * 2
                        val h = size.height - padY * 2
                        val fretW = w / frets
                        val strH = h / (strings - 1)
                        val strIdx = (((pos.y - padY) / strH) + 0.5f).toInt().coerceIn(0, 5)
                        val fretIdx = if (pos.x < padX + 6f) 0 else (((pos.x - padX) / fretW) + 0.5f).toInt().coerceIn(1, 6)
                        val midi = openStringMidis[strIdx] + fretIdx
                        lastText = "Plucked string ${strIdx + 1}, fret $fretIdx (${com.example.data.midiToNoteName(midi)})"
                        PianoSynthEngine.playKey(midi, durationBeats = 1.2)
                    }
                }
        ) {
            val strings = 6
            val frets = 6
            val padX = 28f
            val padY = 18f
            val w = size.width - padX * 2
            val h = size.height - padY * 2
            val fretW = w / frets
            val strH = h / (strings - 1)

            // Fret lines
            for (f in 0..frets) {
                val x = padX + f * fretW
                drawLine(
                    color = if (f == 0) ChampagneGoldBright else Color(0xFF4A5578),
                    start = Offset(x, padY),
                    end = Offset(x, padY + h),
                    strokeWidth = if (f == 0) 5f else 1.8f
                )
            }
            // Strings
            for (s in 0 until strings) {
                val y = padY + s * strH
                drawLine(
                    color = Color(0xFFB3B9CC),
                    start = Offset(padX, y),
                    end = Offset(padX + w, y),
                    strokeWidth = 1.2f + s * 0.35f
                )
            }
            // G-Major / Pentatonic dots
            dots.forEachIndexed { idx, (str, fret) ->
                val dx = if (fret == 0) padX - 10f else padX + (fret - 0.5f) * fretW
                val dy = padY + str * strH
                drawCircle(
                    color = if (idx < 6) ChampagneGold else StudioTeal,
                    radius = 9.5f,
                    center = Offset(dx, dy)
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(lastText, style = MaterialTheme.typography.labelSmall, color = ParchmentMuted)
            AssistChip(
                onClick = {
                    lastText = "Strumming G Major chord"
                    PianoSynthEngine.playChord(gMajorChord.reversed(), durationBeats = 1.8, strumStepBeats = 0.08)
                },
                label = { Text("Strum G", style = MaterialTheme.typography.labelSmall) },
                leadingIcon = { Icon(Icons.Default.PlayArrow, null, Modifier.size(16.dp)) },
                modifier = Modifier.testTag("diagram_strum_guitar")
            )
        }
    }
}
