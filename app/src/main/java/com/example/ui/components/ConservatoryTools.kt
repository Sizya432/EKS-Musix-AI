package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.PianoSynthEngine
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.StudioTeal
import kotlinx.coroutines.delay
import kotlin.random.Random

private data class EarPrompt(
    val name: String,
    val semitones: List<Int>,
    val hint: String,
    val rootMidi: Int,
    val playSequential: Boolean
)

private val EAR_INTERVALS = listOf(
    "Minor 2nd" to (listOf(0, 1) to "Tense half-step (Jaws theme opening)"),
    "Major 2nd" to (listOf(0, 2) to "Whole step (Happy Birthday first two notes)"),
    "Minor 3rd" to (listOf(0, 3) to "Sad/bluesy minor color (Greensleeves)"),
    "Major 3rd" to (listOf(0, 4) to "Warm bright major triad bottom"),
    "Perfect 4th" to (listOf(0, 5) to "Anthemic leap (Here Comes the Bride)"),
    "Perfect 5th" to (listOf(0, 7) to "Open heroic leap (Star Wars opening)"),
    "Minor 6th" to (listOf(0, 8) to "Emotional dramatic leap"),
    "Major 6th" to (listOf(0, 9) to "Sweet romantic leap (My Bonnie)"),
    "Octave" to (listOf(0, 12) to "Pure unison across 12 semitones")
)

private val EAR_CHORDS = listOf(
    "Major Triad" to (listOf(0, 4, 7) to "Bright, stable 1–3–5 harmony"),
    "Minor Triad" to (listOf(0, 3, 7) to "Reflective, dark 1–♭3–5 harmony"),
    "Diminished" to (listOf(0, 3, 6) to "Tense, unstable 1–♭3–♭5"),
    "Augmented" to (listOf(0, 4, 8) to "Dreamy, floating 1–3–♯5"),
    "Dominant 7th" to (listOf(0, 4, 7, 10) to "Bluesy pull wanting to resolve"),
    "Major 7th" to (listOf(0, 4, 7, 11) to "Lush jazz/gospel 1–3–5–7"),
    "Minor 7th" to (listOf(0, 3, 7, 10) to "Smooth neo-soul/lo-fi color")
)

private val EAR_SCALES = listOf(
    "Major (Ionian)" to (listOf(0, 2, 4, 5, 7, 9, 11, 12) to "Bright W-W-H-W-W-W-H pattern"),
    "Natural Minor" to (listOf(0, 2, 3, 5, 7, 8, 10, 12) to "W-H-W-W-H-W-W Aeolian mode"),
    "Harmonic Minor" to (listOf(0, 2, 3, 5, 7, 8, 11, 12) to "Exotic raised 7th leading tone"),
    "Dorian Mode" to (listOf(0, 2, 3, 5, 7, 9, 10, 12) to "Minor scale with bright natural 6th"),
    "Major Pentatonic" to (listOf(0, 2, 4, 7, 9, 12) to "5-note joyful folk & gospel scale"),
    "Blues Scale" to (listOf(0, 3, 5, 6, 7, 10, 12) to "Minor pentatonic + gritty ♭5 blue note")
)

@Composable
fun EarTrainingLabView(
    onEarnXp: (Long) -> Unit
) {
    var mode by remember { mutableStateOf("Intervals") }
    var correct by remember { mutableIntStateOf(0) }
    var total by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var answeredChoice by remember { mutableStateOf<String?>(null) }

    fun generatePrompt(selectedMode: String): Pair<EarPrompt, List<String>> {
        val bank = when (selectedMode) {
            "Chords" -> EAR_CHORDS
            "Scales" -> EAR_SCALES
            else -> EAR_INTERVALS
        }
        val target = bank.random()
        val distractors = bank.filter { it.first != target.first }.shuffled().take(3)
        val options = (distractors.map { it.first } + target.first).shuffled()
        val root = 55 + Random.nextInt(14) // G3..A4 comfortable concert register
        return EarPrompt(
            name = target.first,
            semitones = target.second.first,
            hint = target.second.second,
            rootMidi = root,
            playSequential = selectedMode != "Chords"
        ) to options
    }

    var currentPair by remember { mutableStateOf(generatePrompt(mode)) }
    val prompt = currentPair.first
    val options = currentPair.second

    fun playPromptAudio() {
        val midis = prompt.semitones.map { prompt.rootMidi + it }
        if (prompt.playSequential) {
            PianoSynthEngine.playChord(midis, durationBeats = 0.65, velocity = 104, strumStepBeats = 0.45)
        } else {
            PianoSynthEngine.playChord(midis, durationBeats = 1.6, velocity = 98, strumStepBeats = 0.08)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianSurface)
            .border(1.dp, ChampagneGold.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.Hearing, contentDescription = null, tint = ChampagneGoldBright)
            Column(modifier = Modifier.weight(1f)) {
                Text("Conservatory Ear Training Lab", style = MaterialTheme.typography.titleLarge, color = IvoryText)
                Text("Train relative pitch, chord color & modal recognition live on grand piano.", style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
            }
        }

        // Mode switcher
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Intervals", "Chords", "Scales").forEach { m ->
                FilterChip(
                    selected = mode == m,
                    onClick = {
                        mode = m
                        answeredChoice = null
                        currentPair = generatePrompt(m)
                    },
                    label = { Text(m) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChampagneGold.copy(alpha = 0.22f),
                        selectedLabelColor = ChampagneGoldBright
                    )
                )
            }
        }

        // Live stats bar
        val accuracy = if (total == 0) 0 else ((correct * 100) / total)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LabStatBox("SCORE", "$correct/$total", EmeraldLive, Modifier.weight(1f))
            LabStatBox("ACCURACY", "$accuracy%", StudioTeal, Modifier.weight(1f))
            LabStatBox("STREAK", "$streak 🔥", ChampagneGoldBright, Modifier.weight(1f))
        }

        Button(
            onClick = { playPromptAudio() },
            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("ear_lab_play_button")
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(if (answeredChoice == null) "Play Sound (Listen Carefully)" else "Replay Sound")
        }

        // Answer grid
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            options.chunked(2).forEach { rowItems ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowItems.forEach { choice ->
                        val isPicked = answeredChoice == choice
                        val isCorrect = choice == prompt.name
                        val borderColor = when {
                            answeredChoice == null -> ObsidianBorder
                            isCorrect -> EmeraldLive
                            isPicked -> CrimsonAlert
                            else -> ObsidianBorder
                        }
                        val bg = when {
                            answeredChoice != null && isCorrect -> EmeraldLive.copy(alpha = 0.16f)
                            isPicked && !isCorrect -> CrimsonAlert.copy(alpha = 0.16f)
                            else -> ObsidianSurfaceHigh
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(bg)
                                .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                                .clickable(enabled = answeredChoice == null) {
                                    answeredChoice = choice
                                    total += 1
                                    if (choice == prompt.name) {
                                        correct += 1
                                        streak += 1
                                        onEarnXp(15L)
                                    } else {
                                        streak = 0
                                    }
                                }
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(choice, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        }
                    }
                }
            }
        }

        if (answeredChoice != null) {
            val hit = answeredChoice == prompt.name
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background((if (hit) EmeraldLive else CrimsonAlert).copy(alpha = 0.12f))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    if (hit) "Correct! +15 XP — ${prompt.name}" else "Answer: ${prompt.name}",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (hit) EmeraldLive else CrimsonAlert
                )
                Text("Ear clue: ${prompt.hint}", style = MaterialTheme.typography.bodyMedium, color = IvoryText)
            }
            OutlinedButton(
                onClick = {
                    answeredChoice = null
                    currentPair = generatePrompt(mode)
                    playPromptAudio()
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Next Challenge & Play", color = ChampagneGoldBright)
            }
        }
    }
}

@Composable
fun MetronomeStudioView() {
    val meters = listOf("2/4" to 2, "3/4" to 3, "4/4" to 4, "5/4" to 5, "6/8" to 6, "7/8" to 7, "12/8" to 12)
    var selectedMeter by remember { mutableStateOf("4/4") }
    val beatsInBar = meters.firstOrNull { it.first == selectedMeter }?.second ?: 4
    var bpm by remember { mutableIntStateOf(108) }
    var running by remember { mutableStateOf(false) }
    var activeBeat by remember { mutableIntStateOf(0) }
    var lastTapMs by remember { mutableLongStateOf(0L) }

    // Practice Session Timer
    var timerSecondsLeft by remember { mutableIntStateOf(15 * 60) }
    var timerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(running, bpm, beatsInBar) {
        if (!running) {
            activeBeat = 0
            return@LaunchedEffect
        }
        var beat = 0
        while (running) {
            activeBeat = (beat % beatsInBar) + 1
            // Accent beat 1 distinctly with kick pulse; subdivisions with rim/hat click
            PianoSynthEngine.playRhythmPulse(if (activeBeat == 1) 0 else 2)
            beat += 1
            val intervalMs = (60_000L / bpm.coerceIn(40, 220)).coerceAtLeast(180L)
            delay(intervalMs)
        }
    }

    LaunchedEffect(timerRunning) {
        while (timerRunning && timerSecondsLeft > 0) {
            delay(1_000L)
            timerSecondsLeft -= 1
            if (timerSecondsLeft == 0) timerRunning = false
        }
    }

    DisposableEffect(Unit) {
        onDispose { running = false; timerRunning = false }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Metronome Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(ObsidianSurface)
                .border(1.dp, StudioTeal.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = StudioTeal)
                Column {
                    Text("Studio Metronome & Meter Trainer", style = MaterialTheme.typography.titleLarge, color = IvoryText)
                    Text("Practice simple, compound & odd meters with accented Beat 1.", style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
                }
            }

            // Time signature selector
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                meters.forEach { (label, _) ->
                    FilterChip(
                        selected = selectedMeter == label,
                        onClick = { selectedMeter = label; activeBeat = 0 },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StudioTeal.copy(alpha = 0.22f),
                            selectedLabelColor = StudioTeal
                        )
                    )
                }
            }

            // Glowing Beat Indicator Dots
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (b in 1..beatsInBar) {
                    val isNow = running && activeBeat == b
                    val dotColor = when {
                        isNow && b == 1 -> ChampagneGoldBright
                        isNow -> StudioTeal
                        b == 1 -> ChampagneGold.copy(alpha = 0.35f)
                        else -> ObsidianSurfaceHigh
                    }
                    Box(
                        modifier = Modifier
                            .size(if (beatsInBar > 7) 22.dp else 30.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                            .border(1.dp, if (b == 1) ChampagneGold else ObsidianBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "$b",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isNow) ObsidianVoid else ParchmentMuted,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            // BPM readout + +/- buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { bpm = (bpm - 2).coerceAtLeast(40) }) {
                    Icon(Icons.Filled.Remove, contentDescription = "Decrease BPM", tint = IvoryText)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$bpm BPM", style = MaterialTheme.typography.displayMedium, color = ChampagneGoldBright)
                    Text(
                        when {
                            bpm < 60 -> "Largo / Adagio"
                            bpm < 90 -> "Andante"
                            bpm < 120 -> "Moderato"
                            bpm < 152 -> "Allegro"
                            else -> "Presto"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioTeal
                    )
                }
                IconButton(onClick = { bpm = (bpm + 2).coerceAtMost(220) }) {
                    Icon(Icons.Filled.Add, contentDescription = "Increase BPM", tint = IvoryText)
                }
            }

            Slider(
                value = bpm.toFloat(),
                onValueChange = { bpm = it.toInt().coerceIn(40, 220) },
                valueRange = 40f..220f,
                colors = SliderDefaults.colors(thumbColor = ChampagneGoldBright, activeTrackColor = StudioTeal)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { running = !running },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (running) CrimsonAlert else ChampagneGold,
                        contentColor = ObsidianVoid
                    ),
                    modifier = Modifier.weight(1f).height(50.dp).testTag("metronome_toggle_button")
                ) {
                    Icon(if (running) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (running) "Stop Click" else "Start Metronome")
                }
                OutlinedButton(
                    onClick = {
                        val now = System.currentTimeMillis()
                        if (lastTapMs > 0L && now - lastTapMs in 250L..2000L) {
                            bpm = (60_000L / (now - lastTapMs)).toInt().coerceIn(40, 220)
                        }
                        lastTapMs = now
                        PianoSynthEngine.playRhythmPulse(2)
                    },
                    modifier = Modifier.height(50.dp)
                ) {
                    Icon(Icons.Filled.TouchApp, contentDescription = null, tint = StudioTeal)
                    Spacer(Modifier.width(4.dp))
                    Text("Tap", color = StudioTeal)
                }
            }
        }

        // Focused Practice Session Timer Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(ObsidianSurfaceHigh)
                .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Timer, contentDescription = null, tint = ChampagneGoldBright)
                Text("Focused Practice Timer", style = MaterialTheme.typography.titleLarge, color = IvoryText)
            }
            val mm = timerSecondsLeft / 60
            val ss = timerSecondsLeft % 60
            Text(
                String.format(java.util.Locale.US, "%02d:%02d", mm, ss),
                style = MaterialTheme.typography.displayMedium,
                color = if (timerRunning) EmeraldLive else ChampagneGoldBright
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(5, 15, 30, 45).forEach { mins ->
                    FilterChip(
                        selected = timerSecondsLeft == mins * 60 && !timerRunning,
                        onClick = { timerRunning = false; timerSecondsLeft = mins * 60 },
                        label = { Text("${mins}m") }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { timerRunning = !timerRunning },
                    colors = ButtonDefaults.buttonColors(containerColor = StudioTeal, contentColor = ObsidianVoid),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(if (timerRunning) "Pause Session" else "Start Session")
                }
                OutlinedButton(
                    onClick = { timerRunning = false; timerSecondsLeft = 15 * 60 },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Reset", color = IvoryText)
                }
            }
        }
    }
}

private data class KeyInfo(val name: String, val rootMidi: Int, val relativeMinor: String, val sharpsFlats: String)

private val CIRCLE_OF_FIFTHS_KEYS = listOf(
    KeyInfo("C", 60, "Am", "0♯ / 0♭"),
    KeyInfo("G", 55, "Em", "1♯ (F♯)"),
    KeyInfo("D", 62, "Bm", "2♯ (F♯ C♯)"),
    KeyInfo("A", 57, "F♯m", "3♯"),
    KeyInfo("E", 64, "C♯m", "4♯"),
    KeyInfo("B", 59, "G♯m", "5♯"),
    KeyInfo("F♯", 54, "D♯m", "6♯"),
    KeyInfo("D♭", 61, "B♭m", "5♭"),
    KeyInfo("A♭", 56, "Fm", "4♭"),
    KeyInfo("E♭", 63, "Cm", "3♭ (B♭ E♭ A♭)"),
    KeyInfo("B♭", 58, "Gm", "2♭ (B♭ E♭)"),
    KeyInfo("F", 53, "Dm", "1♭ (B♭)")
)

private val NOTE_NAMES_SHARP = arrayOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")

@Composable
fun HarmonyCircleLabView() {
    var selectedKeyIdx by remember { mutableIntStateOf(0) }
    val key = CIRCLE_OF_FIFTHS_KEYS[selectedKeyIdx]
    val scaleSteps = listOf(0, 2, 4, 5, 7, 9, 11)
    val romans = listOf("I", "ii", "iii", "IV", "V", "vi", "vii°")
    val qualities = listOf("", "m", "m", "", "", "m", "°")

    val diatonicChords = remember(key) {
        romans.indices.map { i ->
            val rootMidi = key.rootMidi + scaleSteps[i]
            val chordName = NOTE_NAMES_SHARP[rootMidi % 12] + qualities[i]
            val third = key.rootMidi + scaleSteps[(i + 2) % 7] + if (i + 2 >= 7) 12 else 0
            val fifth = key.rootMidi + scaleSteps[(i + 4) % 7] + if (i + 4 >= 7) 12 else 0
            Triple(romans[i], chordName, listOf(rootMidi, third, fifth))
        }
    }

    var progressionLabel by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(progressionLabel) {
        val label = progressionLabel ?: return@LaunchedEffect
        val indices = when (label) {
            "Pop (I–V–vi–IV)" -> listOf(0, 4, 5, 3)
            "Jazz (ii–V–I)" -> listOf(1, 4, 0)
            "Gospel (I–IV–V–I)" -> listOf(0, 3, 4, 0)
            else -> listOf(5, 3, 0, 4)
        }
        for (idx in indices) {
            val chord = diatonicChords[idx]
            PianoSynthEngine.playChord(listOf(chord.third[0] - 12) + chord.third, durationBeats = 1.6, velocity = 98, strumStepBeats = 0.06)
            delay(1100L)
        }
        progressionLabel = null
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.verticalGradient(listOf(ObsidianSurface, ObsidianVoid)))
            .border(1.dp, ChampagneGold.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.MusicNote, contentDescription = null, tint = ChampagneGoldBright)
            Column {
                Text("Circle of Fifths & Harmony Lab", style = MaterialTheme.typography.titleLarge, color = IvoryText)
                Text("Explore all 12 keys, tap any diatonic chord to hear it, or play classic progressions.", style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
            }
        }

        // All 12 keys scrollable chip strip
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CIRCLE_OF_FIFTHS_KEYS.forEachIndexed { idx, k ->
                FilterChip(
                    selected = selectedKeyIdx == idx,
                    onClick = {
                        selectedKeyIdx = idx
                        PianoSynthEngine.playChord(listOf(k.rootMidi, k.rootMidi + 4, k.rootMidi + 7), durationBeats = 1.2)
                    },
                    label = { Text("${k.name} Maj") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChampagneGold.copy(alpha = 0.25f),
                        selectedLabelColor = ChampagneGoldBright
                    )
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LabStatBox("KEY", "${key.name} Major", ChampagneGoldBright, Modifier.weight(1f))
            LabStatBox("RELATIVE", key.relativeMinor, StudioTeal, Modifier.weight(1f))
            LabStatBox("SIGNATURE", key.sharpsFlats, EmeraldLive, Modifier.weight(1f))
        }

        Text("Tap Any Diatonic Chord to Play", style = MaterialTheme.typography.labelMedium, color = StudioTeal)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            diatonicChords.forEach { (roman, name, midis) ->
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianSurfaceHigh)
                        .border(1.dp, ChampagneGold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .clickable {
                            PianoSynthEngine.playChord(listOf(midis[0] - 12) + midis, durationBeats = 1.4, strumStepBeats = 0.05)
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(roman, style = MaterialTheme.typography.labelSmall, color = ChampagneGoldBright)
                    Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = IvoryText)
                }
            }
        }

        Text("Play Classic Chord Progressions", style = MaterialTheme.typography.labelMedium, color = ChampagneGoldBright)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Pop (I–V–vi–IV)", "Jazz (ii–V–I)", "Gospel (I–IV–V–I)", "Emotional (vi–IV–I–V)").chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { prog ->
                        OutlinedButton(
                            onClick = { progressionLabel = prog },
                            enabled = progressionLabel == null,
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text(
                                if (progressionLabel == prog) "Playing…" else prog,
                                color = if (progressionLabel == prog) EmeraldLive else IvoryText,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LabStatBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianVoid.copy(alpha = 0.72f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = ParchmentMuted, fontSize = 9.sp)
        Text(value, style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}
