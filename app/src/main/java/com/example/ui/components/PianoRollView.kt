package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.PianoSynthEngine
import com.example.data.LocalStrings
import com.example.data.NoteEvent
import com.example.data.isBlackKey
import com.example.data.midiToNoteName
import com.example.data.parseTimeSignature
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.StudioTeal
import kotlin.math.floor

private const val FIRST_MIDI = 21 // A0
private const val LAST_MIDI = 108 // C8
private val WHITE_MIDIS: List<Int> = (FIRST_MIDI..LAST_MIDI).filter { !isBlackKey(it) } // 52 white keys
private val BLACK_KEY_AFTER_WHITE: Map<Int, Int> = buildMap {
    for (idx in WHITE_MIDIS.indices) {
        val m = WHITE_MIDIS[idx]
        if (m < LAST_MIDI && isBlackKey(m + 1)) {
            put(idx, m + 1)
        }
    }
}

/**
 * Full 88-Key Standard Piano Roll anchored cleanly at the bottom of the Studio screen.
 * Default "All 88 Keys" mode displays every single piano key (A0–C8) simultaneously with zero hidden keys,
 * and users can toggle zoom mode to play wide keys interactively or toggle the synchronized live score dock.
 */
@Composable
fun BottomPianoRollDock(
    notes: List<NoteEvent>,
    tempoBpm: Int,
    timeSignature: String,
    playheadBeat: Double,
    isPlaying: Boolean,
    previewOnly: Boolean,
    onPlayToggle: () -> Unit,
    modifier: Modifier = Modifier,
    previewLimitSeconds: Int = 10,
    liveScoreActive: Boolean = false,
    onLiveScoreToggle: (() -> Unit)? = null,
    onExportVideoClick: (() -> Unit)? = null
) {
    val s = LocalStrings.current
    var zoomed by remember { mutableStateOf(false) }
    var lastTappedNote by remember { mutableStateOf<String?>(null) }
    val scrollState = rememberScrollState()
    val (tsNum, tsDen) = remember(timeSignature) { parseTimeSignature(timeSignature) }
    val beatsPerMeasure = tsNum.toDouble() * (4.0 / tsDen.toDouble())
    val totalBeats = remember(notes, beatsPerMeasure) {
        val maxB = notes.maxOfOrNull { it.startBeat + it.durationBeats } ?: (beatsPerMeasure * 4)
        maxOf(beatsPerMeasure * 4.0, maxB + 1.0)
    }

    val activeMidis = remember(notes, playheadBeat, isPlaying) {
        if (!isPlaying && playheadBeat <= 0.01) emptySet()
        else notes.filter { playheadBeat >= it.startBeat - 0.02 && playheadBeat <= (it.startBeat + it.durationBeats + 0.02) }
            .map { it.pitchMidi }.toSet()
    }
    val currentBar = (playheadBeat / beatsPerMeasure).toInt() + 1
    val currentBeat = (floor(playheadBeat % beatsPerMeasure).toInt() + 1).coerceIn(1, maxOf(1, tsNum))

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(ObsidianSurface, ObsidianVoid))
            )
            .border(1.dp, ObsidianBorder)
            .testTag("bottom_piano_roll_dock")
    ) {
        // Control Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(
                    onClick = onPlayToggle,
                    modifier = Modifier.testTag("piano_roll_play_button")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) s.stop else s.play,
                        tint = ChampagneGoldBright
                    )
                }
                Column {
                    Text(
                        text = if (previewOnly) String.format(s.previewPianoRollTitle, previewLimitSeconds) else s.fullPianoRollTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampagneGold,
                        fontSize = 10.sp
                    )
                    Text(
                        text = when {
                            isPlaying -> "Bar $currentBar • Beat $currentBeat/$tsNum • $tempoBpm BPM"
                            lastTappedNote != null -> "Key: $lastTappedNote"
                            else -> "$timeSignature • $tempoBpm BPM • ${notes.size} notes"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isPlaying) StudioTeal else ParchmentMuted,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(ChampagneGold.copy(alpha = 0.2f))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text("RH", style = MaterialTheme.typography.labelMedium, color = ChampagneGoldBright, fontSize = 9.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(StudioTeal.copy(alpha = 0.2f))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text("LH", style = MaterialTheme.typography.labelMedium, color = StudioTeal, fontSize = 9.sp)
                }
                if (onLiveScoreToggle != null) {
                    IconButton(
                        onClick = onLiveScoreToggle,
                        modifier = Modifier.testTag("piano_roll_live_score_toggle")
                    ) {
                        Icon(
                            imageVector = if (liveScoreActive) Icons.Filled.LibraryMusic else Icons.Outlined.LibraryMusic,
                            contentDescription = if (liveScoreActive) "Hide live score strip" else "Show live score strip",
                            tint = if (liveScoreActive) ChampagneGoldBright else ParchmentMuted
                        )
                    }
                }
                if (onExportVideoClick != null) {
                    IconButton(
                        onClick = onExportVideoClick,
                        modifier = Modifier.testTag("piano_roll_download_video_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VideoFile,
                            contentDescription = "Download piano roll video",
                            tint = StudioTeal
                        )
                    }
                }
                IconButton(
                    onClick = { zoomed = !zoomed },
                    modifier = Modifier.testTag("piano_roll_zoom_button")
                ) {
                    Icon(
                        imageVector = if (zoomed) Icons.Outlined.ZoomOut else Icons.Outlined.ZoomIn,
                        contentDescription = if (zoomed) "Show all 88 keys" else "Zoom piano roll",
                        tint = IvoryText
                    )
                }
            }
        }

        // Piano Roll Waterfall Notes + Full 88-Key Keyboard
        val surfaceModifier = if (zoomed) {
            Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .width(1200.dp)
        } else {
            Modifier.fillMaxWidth()
        }

        Column(modifier = surfaceModifier) {
            // Note waterfall / piano roll bars
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .background(Color(0xFF080B12))
            ) {
                val whiteW = size.width / WHITE_MIDIS.size
                // Horizontal beat/measure grid lines (aligned accurately to beatsPerMeasure)
                val beatCount = totalBeats.toInt().coerceAtLeast(8)
                for (b in 0..beatCount) {
                    val y = size.height - ((b / totalBeats.toFloat()) * size.height)
                    val isMeasure = kotlin.math.abs((b % beatsPerMeasure)) < 0.01 ||
                        kotlin.math.abs((b % beatsPerMeasure) - beatsPerMeasure) < 0.01
                    drawLine(
                        color = if (isMeasure) Color(0xFF334162) else Color(0xFF1A2236),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = if (isMeasure) 1.5f else 0.7f
                    )
                }

                // Vertical subtle octave lines (at every C)
                for (i in WHITE_MIDIS.indices) {
                    val m = WHITE_MIDIS[i]
                    if (m % 12 == 0) {
                        val x = i * whiteW
                        drawLine(
                            color = Color(0xFF283452),
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = 1f
                        )
                    }
                }

                // Draw scrolling notes relative to playhead (falling toward the keyboard at bottom)
                val visibleWindowBeats = 8.0
                for (n in notes) {
                    val relStart = n.startBeat - playheadBeat
                    val relEnd = relStart + n.durationBeats
                    if (relEnd < -0.2 || relStart > visibleWindowBeats) continue

                    val xCenter = midiToX(n.pitchMidi, whiteW)
                    val barW = if (isBlackKey(n.pitchMidi)) whiteW * 0.65f else whiteW * 0.88f
                    val yBottom = size.height - (relStart / visibleWindowBeats).toFloat() * size.height
                    val yTop = size.height - (relEnd / visibleWindowBeats).toFloat() * size.height
                    val clampedTop = yTop.coerceIn(0f, size.height)
                    val clampedBottom = yBottom.coerceIn(0f, size.height)
                    val h = (clampedBottom - clampedTop).coerceAtLeast(4f)

                    val isCurrent = isPlaying && n.pitchMidi in activeMidis
                    val baseColor = if (n.hand == "LH") StudioTeal else ChampagneGold
                    val fillColor = if (isCurrent) Color.White else baseColor.copy(alpha = 0.92f)
                    drawRoundRect(
                        color = fillColor,
                        topLeft = Offset(xCenter - barW / 2f, clampedTop),
                        size = Size(barW, h),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                }

                // Playhead glowing strike line just above keys
                drawLine(
                    color = ChampagneGoldBright,
                    start = Offset(0f, size.height - 1.5f),
                    end = Offset(size.width, size.height - 1.5f),
                    strokeWidth = 3f
                )
            }

            // Interactive 88-Key Keyboard (ALL keys visible at once!)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .pointerInput(zoomed) {
                        detectTapGestures { offset ->
                            val whiteW = size.width.toFloat() / WHITE_MIDIS.size
                            val blackH = size.height * 0.60f
                            val tappedMidi: Int = if (offset.y <= blackH) {
                                // Check black keys first
                                var found: Int? = null
                                for ((whiteIdx, blackMidi) in BLACK_KEY_AFTER_WHITE) {
                                    val bx = (whiteIdx + 1) * whiteW
                                    if (offset.x in (bx - whiteW * 0.36f)..(bx + whiteW * 0.36f)) {
                                        found = blackMidi
                                        break
                                    }
                                }
                                found ?: WHITE_MIDIS[(offset.x / whiteW).toInt().coerceIn(0, WHITE_MIDIS.lastIndex)]
                            } else {
                                WHITE_MIDIS[(offset.x / whiteW).toInt().coerceIn(0, WHITE_MIDIS.lastIndex)]
                            }
                            lastTappedNote = midiToNoteName(tappedMidi)
                            PianoSynthEngine.playKey(tappedMidi)
                        }
                    }
                    .testTag("full_88_key_keyboard")
            ) {
                val whiteW = size.width / WHITE_MIDIS.size
                val whiteH = size.height
                val blackW = whiteW * 0.64f
                val blackH = size.height * 0.58f

                // White keys
                for (i in WHITE_MIDIS.indices) {
                    val m = WHITE_MIDIS[i]
                    val x = i * whiteW
                    val isActive = m in activeMidis
                    val isMiddleC = m == 60
                    drawRect(
                        color = when {
                            isActive -> ChampagneGoldBright
                            isMiddleC -> Color(0xFFFFF2CF)
                            else -> Color(0xFFF6F3EB)
                        },
                        topLeft = Offset(x, 0f),
                        size = Size(whiteW, whiteH)
                    )
                    drawRect(
                        color = Color(0xFF282E42),
                        topLeft = Offset(x, 0f),
                        size = Size(whiteW, whiteH),
                        style = Stroke(width = 0.7f)
                    )
                    // Small marker dot on C4 (Middle C)
                    if (isMiddleC) {
                        drawCircle(
                            color = ChampagneGold,
                            radius = (whiteW * 0.25f).coerceIn(2f, 4f),
                            center = Offset(x + whiteW / 2f, whiteH - 8f)
                        )
                    }
                }

                // Black keys
                for ((whiteIdx, blackMidi) in BLACK_KEY_AFTER_WHITE) {
                    val x = (whiteIdx + 1) * whiteW - blackW / 2f
                    val isActive = blackMidi in activeMidis
                    drawRoundRect(
                        color = if (isActive) StudioTeal else Color(0xFF121622),
                        topLeft = Offset(x, 0f),
                        size = Size(blackW, blackH),
                        cornerRadius = CornerRadius(2f, 2f)
                    )
                }
            }
        }
    }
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
