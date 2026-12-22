package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.LocationSearching
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NoteEvent
import com.example.data.beamGroupIndexFor
import com.example.data.beatsPerMeasureFor
import com.example.data.measureTickFractionsFor
import com.example.data.meterSubdivisionLabel
import com.example.data.midiToNoteName
import com.example.data.normalizeTimeSignature
import com.example.data.parseTimeSignature
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.SheetInk
import com.example.ui.theme.SheetInkMuted
import com.example.ui.theme.SheetPaper
import com.example.ui.theme.StudioTeal
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

private val SHARP_DIATONIC_MAP = intArrayOf(0, 0, 1, 1, 2, 3, 3, 4, 4, 5, 5, 6)
private val FLAT_DIATONIC_MAP = intArrayOf(0, 1, 1, 2, 2, 3, 4, 4, 5, 5, 6, 6)
private val IS_BLACK_SEMITONE = booleanArrayOf(false, true, false, true, false, false, true, false, true, false, true, false)

// Fifths positions (positive = sharps, negative = flats) for standard key signatures
private val KEY_SIGNATURE_FIFTHS = mapOf(
    "c major" to 0, "a minor" to 0,
    "g major" to 1, "e minor" to 1,
    "d major" to 2, "b minor" to 2,
    "a major" to 3, "f# minor" to 3, "f♯ minor" to 3,
    "e major" to 4, "c# minor" to 4, "c♯ minor" to 4,
    "b major" to 5, "g# minor" to 5, "g♯ minor" to 5,
    "f# major" to 6, "d# minor" to 6,
    "f major" to -1, "d minor" to -1,
    "bb major" to -2, "b♭ major" to -2, "g minor" to -2,
    "eb major" to -3, "e♭ major" to -3, "c minor" to -3,
    "ab major" to -4, "a♭ major" to -4, "f minor" to -4,
    "db major" to -5, "d♭ major" to -5, "bb minor" to -5, "b♭ minor" to -5,
    "gb major" to -6, "eb minor" to -6
)

// Diatonic step positions on treble (bottom line E4 = 30) and bass (bottom line G2 = 18) staves
private val TREBLE_SHARP_STEPS = intArrayOf(38, 35, 39, 36, 33, 37) // F5 C5 G5 D5 A4 E5
private val BASS_SHARP_STEPS = intArrayOf(24, 21, 25, 22, 19, 23)   // F3 C3 G3 D3 A2 E3
private val TREBLE_FLAT_STEPS = intArrayOf(34, 37, 33, 36, 32, 35)  // B4 E5 A4 D5 G4 C5
private val BASS_FLAT_STEPS = intArrayOf(20, 23, 19, 22, 18, 21)    // B2 E3 A2 D3 G2 C3

// Order of diatonic letters altered by sharps/flats (0=C..6=B)
private val SHARP_LETTER_ORDER = intArrayOf(3, 0, 4, 1, 5, 2) // F C G D A E
private val FLAT_LETTER_ORDER = intArrayOf(6, 2, 5, 1, 4, 0)  // B E A D G C

private val ACTIVE_RH_COLOR = Color(0xFFC97A00)
private val ACTIVE_RH_HALO = Color(0x40F59E0B)
private val ACTIVE_LH_COLOR = Color(0xFF0D9488)
private val ACTIVE_LH_HALO = Color(0x402DD4BF)
private val ACTIVE_MEASURE_TINT = Color(0xFFFFF5D9)
private val PLAYHEAD_COLOR = Color(0xFFD97706)
private val PLAYHEAD_GLOW = Color(0x2EF59E0B)
private val CHORD_INK_INT = android.graphics.Color.rgb(154, 102, 16)

private data class PositionedNote(
    val note: NoteEvent,
    val isTreble: Boolean,
    val x: Float,
    val y: Float,
    val step: Int,
    val stepsAbove: Int,
    val accidental: String?, // "♯", "♭", "♮", or null
    val isActive: Boolean,
    val isHollow: Boolean,
    val isWhole: Boolean,
    val isDotted: Boolean,
    val isSixteenth: Boolean,
    val isBeamable: Boolean
)

/**
 * High-contrast concert-engraving Grand Staff live music score rendered natively in Compose.
 * Includes automatic time signature, key signature sharps/flats, beams, flags, rests, ledger lines,
 * collision avoidance, active note glow, live playhead cursor, auto-scroll follow, and tap-to-seek.
 */
@Composable
fun SheetMusicPreviewCard(
    title: String,
    keySignature: String,
    timeSignature: String,
    tempoBpm: Int,
    chords: List<String>,
    notes: List<NoteEvent>,
    modifier: Modifier = Modifier,
    playheadBeat: Double = 0.0,
    isPlaying: Boolean = false,
    onPlayToggle: (() -> Unit)? = null,
    onSeekToBeat: ((Double) -> Unit)? = null,
    onOpenFullSheet: (() -> Unit)? = null,
    compact: Boolean = false,
    showHeader: Boolean = true
) {
    val normalizedSig = remember(timeSignature) { normalizeTimeSignature(timeSignature) }
    val (tsNum, tsDen) = remember(normalizedSig) { parseTimeSignature(normalizedSig) }
    val beatsPerMeasure = remember(normalizedSig) { beatsPerMeasureFor(normalizedSig) }
    val tickFractions = remember(normalizedSig) { measureTickFractionsFor(normalizedSig) }
    val meterLabel = remember(normalizedSig) { meterSubdivisionLabel(normalizedSig) }
    val maxBeat = remember(notes, beatsPerMeasure) {
        max(beatsPerMeasure * 4.0, (notes.maxOfOrNull { it.startBeat + it.durationBeats } ?: 0.0))
    }
    val measures = remember(maxBeat, beatsPerMeasure) {
        max(4, ceil(maxBeat / beatsPerMeasure).toInt())
    }
    val fifths = remember(keySignature) { parseKeyFifths(keySignature) }

    val measureWidthPx = if (compact) 152f else 188f
    val leftX = 24f
    val keySigCount = abs(fifths)
    val keySigWidth = if (keySigCount > 0) keySigCount * 11f + 10f else 0f
    val sigX = leftX + 52f + keySigWidth
    val notesStartPx = sigX + 26f
    val rightPaddingPx = 22f
    val totalCanvasWidthPx = max(if (compact) 540f else 620f, notesStartPx + measures * measureWidthPx + rightPaddingPx)
    val actualMeasureW = (totalCanvasWidthPx - notesStartPx - rightPaddingPx) / measures

    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    var autoFollow by remember { mutableStateOf(true) }

    val canvasWidthDp = with(density) { totalCanvasWidthPx.toDp() }
    val staffHeightDp = if (compact) 142.dp else 218.dp

    val currentMeasureIdx = (playheadBeat / beatsPerMeasure).toInt().coerceIn(0, measures - 1)
    val currentBeatInBar = (floor(playheadBeat % beatsPerMeasure).toInt() + 1).coerceIn(1, max(1, tsNum))
    val activeChord = chords.getOrNull(currentMeasureIdx % max(1, chords.size)).orEmpty()

    val activeNoteLabels = remember(notes, playheadBeat, isPlaying) {
        if (!isPlaying && playheadBeat <= 0.01) emptyList()
        else notes
            .filter { playheadBeat >= it.startBeat - 0.02 && playheadBeat <= it.startBeat + it.durationBeats + 0.02 }
            .sortedBy { it.pitchMidi }
            .map { midiToNoteName(it.pitchMidi) }
            .distinct()
            .take(5)
    }

    val playheadX = remember(playheadBeat, beatsPerMeasure, actualMeasureW, notesStartPx, totalCanvasWidthPx) {
        val raw = notesStartPx + (playheadBeat / beatsPerMeasure).toFloat() * actualMeasureW
        raw.coerceIn(notesStartPx, totalCanvasWidthPx - rightPaddingPx)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(if (compact) 0.dp else 16.dp))
            .background(SheetPaper)
            .border(if (compact) 1.dp else 1.2.dp, ObsidianBorder, RoundedCornerShape(if (compact) 0.dp else 16.dp))
            .padding(horizontal = if (compact) 10.dp else 12.dp, vertical = if (compact) 6.dp else 10.dp)
            .testTag(if (compact) "live_mini_score" else "live_sheet_music_card")
    ) {
        if (showHeader && !compact) {
            Text(
                text = title,
                fontFamily = PlayfairDisplayFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = SheetInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "♩ = $tempoBpm  •  $keySignature",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SheetInk
                )
                Text(
                    text = "Meter $normalizedSig • $measures Bars",
                    fontSize = 10.sp,
                    fontStyle = FontStyle.Italic,
                    color = SheetInkMuted
                )
            }
            Text(
                text = meterLabel,
                fontSize = 9.5.sp,
                color = ACTIVE_LH_COLOR,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 5.dp)
            )
        }

        // Live Synchronized Playback & Readout Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(if (isPlaying) Color(0xFFF6EBD0) else Color(0xFFF1EDE1))
                .border(
                    width = 1.dp,
                    color = if (isPlaying) ChampagneGold else Color(0xFFDFD7C4),
                    shape = RoundedCornerShape(10.dp)
                )
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (onPlayToggle != null) {
                    IconButton(
                        onClick = onPlayToggle,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag(if (compact) "mini_score_play_button" else "live_score_play_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(if (isPlaying) PLAYHEAD_COLOR else SheetInk),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                contentDescription = if (isPlaying) "Stop live score" else "Play live score",
                                tint = SheetPaper,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else {
                    Spacer(Modifier.width(8.dp))
                }

                Column(verticalArrangement = Arrangement.Center) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (isPlaying) EmeraldLive else SheetInkMuted)
                        )
                        Text(
                            text = "BAR ${currentMeasureIdx + 1} • BEAT $currentBeatInBar/$tsNum",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = SheetInk
                        )
                        if (activeChord.isNotBlank()) {
                            Text(
                                text = "• $activeChord",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = ACTIVE_RH_COLOR
                            )
                        }
                    }
                    Text(
                        text = if (activeNoteLabels.isNotEmpty()) {
                            "Sounding: ${activeNoteLabels.joinToString(" ")}"
                        } else if (compact) {
                            "$timeSignature • $keySignature • Tap score to seek"
                        } else {
                            "Tap any measure to seek with Piano Roll"
                        },
                        fontSize = 10.sp,
                        color = if (activeNoteLabels.isNotEmpty()) ACTIVE_LH_COLOR else SheetInkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onOpenFullSheet != null) {
                    IconButton(
                        onClick = onOpenFullSheet,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag(if (compact) "mini_score_expand_button" else "live_score_expand_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Fullscreen,
                            contentDescription = "Open full music sheet",
                            tint = ACTIVE_RH_COLOR,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                IconButton(
                    onClick = { autoFollow = !autoFollow },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag(if (compact) "mini_score_follow_button" else "live_score_follow_button")
                ) {
                    Icon(
                        imageVector = if (autoFollow) Icons.Filled.MyLocation else Icons.Outlined.LocationSearching,
                        contentDescription = if (autoFollow) "Auto-follow score ON" else "Auto-follow score OFF",
                        tint = if (autoFollow) PLAYHEAD_COLOR else SheetInkMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(if (compact) 4.dp else 6.dp))

        // Auto-scrolling Engraved Grand Staff Canvas
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val viewportWidthPx = with(density) { maxWidth.toPx() }
            LaunchedEffect(playheadX, isPlaying, autoFollow, viewportWidthPx) {
                if (autoFollow && (isPlaying || playheadBeat > 0.01)) {
                    val target = (playheadX - viewportWidthPx * 0.32f)
                        .toInt()
                        .coerceIn(0, scrollState.maxValue)
                    scrollState.scrollTo(target)
                }
            }

            Row(modifier = Modifier.horizontalScroll(scrollState)) {
                Canvas(
                    modifier = Modifier
                        .width(canvasWidthDp)
                        .height(staffHeightDp)
                        .pointerInput(onSeekToBeat, notesStartPx, actualMeasureW, beatsPerMeasure, measures) {
                            if (onSeekToBeat != null) {
                                detectTapGestures { offset ->
                                    val relPx = (offset.x - notesStartPx).coerceAtLeast(0f)
                                    val targetBeat = ((relPx / actualMeasureW) * beatsPerMeasure)
                                        .toDouble()
                                        .coerceIn(0.0, measures * beatsPerMeasure - 0.1)
                                    onSeekToBeat(targetBeat)
                                }
                            }
                        }
                        .testTag(if (compact) "live_mini_score_canvas" else "live_score_canvas")
                ) {
                    val staffSpace = if (compact) 6.6f else 10f
                    val trebleTop = if (compact) 26f else 48f
                    val bassTop = if (compact) 84f else 138f
                    val rightX = size.width - rightPaddingPx
                    val grandBottom = bassTop + staffSpace * 4f

                    val inkPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                        color = android.graphics.Color.rgb(20, 22, 28)
                        typeface = android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD)
                    }
                    val activeRhPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                        color = android.graphics.Color.rgb(201, 122, 0)
                        typeface = android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD)
                    }
                    val activeLhPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                        color = android.graphics.Color.rgb(13, 148, 136)
                        typeface = android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD)
                    }
                    val chordPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                        color = CHORD_INK_INT
                        textSize = if (compact) 13f else 17f
                        typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)
                    }
                    val numPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                        color = android.graphics.Color.rgb(95, 100, 118)
                        textSize = if (compact) 10f else 12.5f
                    }
                    val dynPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                        color = android.graphics.Color.rgb(24, 28, 36)
                        textSize = if (compact) 12f else 16f
                        typeface = android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD_ITALIC)
                    }

                    // Active measure highlight wash (shows immediately where playback cursor lives)
                    if (isPlaying || playheadBeat > 0.01) {
                        val activeMx = notesStartPx + currentMeasureIdx * actualMeasureW
                        drawRect(
                            color = ACTIVE_MEASURE_TINT,
                            topLeft = Offset(activeMx, trebleTop - staffSpace * 1.4f),
                            size = Size(actualMeasureW, grandBottom - trebleTop + staffSpace * 2.8f)
                        )
                    }

                    // Draw 5 lines for treble and bass staves
                    for (l in 0..4) {
                        val yt = trebleTop + l * staffSpace
                        val yb = bassTop + l * staffSpace
                        drawLine(SheetInk, Offset(leftX, yt), Offset(rightX, yt), strokeWidth = if (compact) 0.9f else 1.2f)
                        drawLine(SheetInk, Offset(leftX, yb), Offset(rightX, yb), strokeWidth = if (compact) 0.9f else 1.2f)
                    }

                    // Initial barline + curly Grand Staff brace
                    drawLine(SheetInk, Offset(leftX, trebleTop), Offset(leftX, grandBottom), strokeWidth = if (compact) 1.8f else 2.2f)
                    val mid = (trebleTop + grandBottom) / 2f
                    val brace = Path().apply {
                        moveTo(leftX - 2f, trebleTop)
                        cubicTo(leftX - 15f, trebleTop + 18f, leftX - 2f, mid - 16f, leftX - 13f, mid)
                        cubicTo(leftX - 2f, mid + 16f, leftX - 15f, grandBottom - 18f, leftX - 2f, grandBottom)
                    }
                    drawPath(brace, SheetInk, style = Stroke(width = if (compact) 1.8f else 2.2f))

                    // Clefs
                    val nc = drawContext.canvas.nativeCanvas
                    inkPaint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.NORMAL)
                    inkPaint.textSize = if (compact) 35f else 52f
                    nc.drawText("𝄞", leftX + 4f, trebleTop + staffSpace * 3.85f, inkPaint)
                    inkPaint.textSize = if (compact) 27f else 40f
                    nc.drawText("𝄢", leftX + 6f, bassTop + staffSpace * 3.12f, inkPaint)

                    // Key signature sharps or flats
                    if (fifths != 0) {
                        inkPaint.textSize = if (compact) 14f else 20f
                        val isSharpKey = fifths > 0
                        val symbol = if (isSharpKey) "♯" else "♭"
                        val trebleSteps = if (isSharpKey) TREBLE_SHARP_STEPS else TREBLE_FLAT_STEPS
                        val bassSteps = if (isSharpKey) BASS_SHARP_STEPS else BASS_FLAT_STEPS
                        val count = min(abs(fifths), 6)
                        for (i in 0 until count) {
                            val kx = leftX + 40f + i * 11f
                            val ty = trebleTop + staffSpace * 4f - (trebleSteps[i] - 30) * (staffSpace / 2f)
                            val by = bassTop + staffSpace * 4f - (bassSteps[i] - 18) * (staffSpace / 2f)
                            nc.drawText(symbol, kx, ty + (if (compact) 4f else 6f), inkPaint)
                            nc.drawText(symbol, kx, by + (if (compact) 4f else 6f), inkPaint)
                        }
                    }

                    // Stacked Automatic Time Signature
                    inkPaint.textSize = if (compact) 17f else 25f
                    inkPaint.textAlign = android.graphics.Paint.Align.CENTER
                    inkPaint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD)
                    nc.drawText(tsNum.toString(), sigX, trebleTop + staffSpace * 1.95f, inkPaint)
                    nc.drawText(tsDen.toString(), sigX, trebleTop + staffSpace * 3.95f, inkPaint)
                    nc.drawText(tsNum.toString(), sigX, bassTop + staffSpace * 1.95f, inkPaint)
                    nc.drawText(tsDen.toString(), sigX, bassTop + staffSpace * 3.95f, inkPaint)
                    inkPaint.textAlign = android.graphics.Paint.Align.LEFT

                    // Dynamics marking below bar 1 treble
                    nc.drawText("mf", notesStartPx + 4f, trebleTop + staffSpace * 6.0f, dynPaint)

                    // Key signature lookup for smart accidental spelling
                    val useFlatSpelling = fifths < 0
                    val keyAlteredLetters = buildKeyAlteredMap(fifths)
                    val headRx = if (compact) 4.6f else 6.6f
                    val headRy = if (compact) 3.2f else 4.6f
                    val stemLen = if (compact) 21f else 31f
                    val noteFontSize = if (compact) 11f else 16f

                    // Render each measure
                    for (m in 0 until measures) {
                        val mx = notesStartPx + m * actualMeasureW
                        val mEnd = mx + actualMeasureW
                        val isActiveMeasure = (isPlaying || playheadBeat > 0.01) && m == currentMeasureIdx

                        // Measure number & chord symbol
                        numPaint.color = if (isActiveMeasure) android.graphics.Color.rgb(180, 108, 0) else android.graphics.Color.rgb(95, 100, 118)
                        nc.drawText("${m + 1}", mx + 3f, trebleTop - (if (compact) 14f else 25f), numPaint)
                        val chord = chords.getOrNull(m % max(1, chords.size))
                        if (!chord.isNullOrBlank()) {
                            chordPaint.color = if (isActiveMeasure) android.graphics.Color.rgb(201, 122, 0) else CHORD_INK_INT
                            nc.drawText(chord, mx + (if (compact) 16f else 22f), trebleTop - (if (compact) 6f else 10f), chordPaint)
                        }

                        // Subtle beat ruler ticks strictly matching the detected time signature
                        for (frac in tickFractions) {
                            val bx = mx + frac.toFloat() * actualMeasureW
                            drawLine(
                                color = Color(0x285A5F6E),
                                start = Offset(bx, trebleTop),
                                end = Offset(bx, trebleTop + staffSpace * 0.55f),
                                strokeWidth = 0.8f
                            )
                            drawLine(
                                color = Color(0x285A5F6E),
                                start = Offset(bx, bassTop),
                                end = Offset(bx, bassTop + staffSpace * 0.55f),
                                strokeWidth = 0.8f
                            )
                        }

                        // Barline (final double barline on last measure)
                        if (m == measures - 1) {
                            drawLine(SheetInk, Offset(mEnd - 5f, trebleTop), Offset(mEnd - 5f, grandBottom), strokeWidth = 1.4f)
                            drawLine(SheetInk, Offset(mEnd, trebleTop), Offset(mEnd, grandBottom), strokeWidth = 4.0f)
                        } else {
                            drawLine(SheetInk, Offset(mEnd, trebleTop), Offset(mEnd, grandBottom), strokeWidth = 1.3f)
                        }

                        val mStartBeat = m * beatsPerMeasure
                        val mEndBeat = mStartBeat + beatsPerMeasure
                        val mNotes = notes.filter { it.startBeat >= mStartBeat - 0.01 && it.startBeat < mEndBeat - 0.01 }

                        // Empty measure whole rests
                        if (mNotes.isEmpty()) {
                            val restW = if (compact) 7f else 10f
                            val restH = if (compact) 3.2f else 4.5f
                            val rx = mx + actualMeasureW / 2f - restW / 2f
                            drawRect(SheetInk, Offset(rx, trebleTop + staffSpace), Size(restW, restH))
                            drawRect(SheetInk, Offset(rx, bassTop + staffSpace), Size(restW, restH))
                            continue
                        }

                        // Build positioned notes with accurate accidental spelling and horizontal coordinates
                        val rawPositioned = mNotes.map { n ->
                            val rel = ((n.startBeat - mStartBeat) / beatsPerMeasure).toFloat().coerceIn(0.06f, 0.90f)
                            val nx = mx + rel * actualMeasureW
                            val isTreble = n.pitchMidi >= 58 || n.hand == "RH"
                            val octave = (n.pitchMidi / 12) - 1
                            val semi = ((n.pitchMidi % 12) + 12) % 12
                            val diatonic = if (useFlatSpelling) FLAT_DIATONIC_MAP[semi] else SHARP_DIATONIC_MAP[semi]
                            val step = octave * 7 + diatonic
                            val baseStep = if (isTreble) 30 else 18
                            val bottomY = (if (isTreble) trebleTop else bassTop) + staffSpace * 4f
                            val stepsAbove = step - baseStep
                            val ny = bottomY - stepsAbove * (staffSpace / 2f)

                            val keyAlter = keyAlteredLetters[diatonic] ?: 0
                            val actualAlter = when {
                                !IS_BLACK_SEMITONE[semi] -> 0
                                useFlatSpelling -> -1
                                else -> 1
                            }
                            val accidental = when {
                                actualAlter == keyAlter -> null
                                actualAlter == 1 -> "♯"
                                actualAlter == -1 -> "♭"
                                else -> "♮"
                            }

                            val isActive = (isPlaying || playheadBeat > 0.01) &&
                                playheadBeat >= n.startBeat - 0.03 &&
                                playheadBeat <= n.startBeat + n.durationBeats + 0.02

                            val dur = n.durationBeats
                            val isWhole = dur >= 3.5
                            val isHollow = dur >= 1.85
                            val isDotted = (dur in 2.75..3.3) || (dur in 1.35..1.65) || (dur in 0.68..0.84)
                            val isSixteenth = dur <= 0.32
                            val isBeamable = dur <= 0.62

                            PositionedNote(
                                note = n,
                                isTreble = isTreble,
                                x = nx,
                                y = ny,
                                step = step,
                                stepsAbove = stepsAbove,
                                accidental = accidental,
                                isActive = isActive,
                                isHollow = isHollow,
                                isWhole = isWhole,
                                isDotted = isDotted,
                                isSixteenth = isSixteenth,
                                isBeamable = isBeamable
                            )
                        }

                        // Apply second-interval collision offset for simultaneous notes in same staff
                        val positioned = mutableListOf<PositionedNote>()
                        val byStaffOnset = rawPositioned.groupBy { it.isTreble to floor(it.note.startBeat * 8.0).toInt() }
                        for ((_, group) in byStaffOnset) {
                            val sorted = group.sortedBy { it.step }
                            var prevStep = -999
                            var shiftedLast = false
                            for (p in sorted) {
                                if (p.step - prevStep == 1 && !shiftedLast) {
                                    positioned.add(p.copy(x = p.x + headRx * 1.9f))
                                    shiftedLast = true
                                } else {
                                    positioned.add(p)
                                    shiftedLast = false
                                }
                                prevStep = p.step
                            }
                        }

                        // Group beamable notes strictly according to the detected time signature's beat groups
                        val beamGroups = positioned
                            .filter { it.isBeamable && !it.isWhole }
                            .groupBy { it.isTreble to beamGroupIndexFor((it.note.startBeat - mStartBeat).coerceAtLeast(0.0), normalizedSig) }

                        // Track accidental stagger per staff onset
                        val accOffsetMap = mutableMapOf<Pair<Boolean, Int>, Int>()

                        // Draw ledger lines, active aura rings, accidentals, noteheads, and dots
                        for (pn in positioned) {
                            val noteColor = when {
                                pn.isActive && pn.isTreble -> ACTIVE_RH_COLOR
                                pn.isActive && !pn.isTreble -> ACTIVE_LH_COLOR
                                else -> SheetInk
                            }
                            val sTop = if (pn.isTreble) trebleTop else bassTop
                            val sBot = sTop + staffSpace * 4f

                            // Ledger lines
                            var ly = sTop - staffSpace
                            while (pn.y <= ly + 1f && ly >= sTop - staffSpace * 3.5f) {
                                drawLine(
                                    color = if (pn.isActive) noteColor else SheetInk,
                                    start = Offset(pn.x - headRx * 1.6f, ly),
                                    end = Offset(pn.x + headRx * 1.6f, ly),
                                    strokeWidth = 1.0f
                                )
                                ly -= staffSpace
                            }
                            var by = sBot + staffSpace
                            while (pn.y >= by - 1f && by <= sBot + staffSpace * 3.5f) {
                                drawLine(
                                    color = if (pn.isActive) noteColor else SheetInk,
                                    start = Offset(pn.x - headRx * 1.6f, by),
                                    end = Offset(pn.x + headRx * 1.6f, by),
                                    strokeWidth = 1.0f
                                )
                                by += staffSpace
                            }

                            // Active sounding note glow halo
                            if (pn.isActive) {
                                drawCircle(
                                    color = if (pn.isTreble) ACTIVE_RH_HALO else ACTIVE_LH_HALO,
                                    radius = if (compact) 11f else 16f,
                                    center = Offset(pn.x, pn.y)
                                )
                                drawCircle(
                                    color = noteColor.copy(alpha = 0.55f),
                                    radius = if (compact) 8f else 11.5f,
                                    center = Offset(pn.x, pn.y),
                                    style = Stroke(width = 1.4f)
                                )
                            }

                            // Accidental with stagger for chords
                            if (pn.accidental != null) {
                                val onsetKey = pn.isTreble to floor(pn.note.startBeat * 8.0).toInt()
                                val accIdx = accOffsetMap[onsetKey] ?: 0
                                accOffsetMap[onsetKey] = accIdx + 1
                                val paint = when {
                                    pn.isActive && pn.isTreble -> activeRhPaint
                                    pn.isActive && !pn.isTreble -> activeLhPaint
                                    else -> inkPaint
                                }
                                paint.textSize = noteFontSize
                                val accX = pn.x - (if (compact) 11f else 15f) - accIdx * (if (compact) 7f else 9f)
                                nc.drawText(pn.accidental, accX, pn.y + (if (compact) 3.5f else 5f), paint)
                            }

                            // Notehead
                            if (pn.isWhole) {
                                drawOval(
                                    color = noteColor,
                                    topLeft = Offset(pn.x - headRx * 1.25f, pn.y - headRy * 1.05f),
                                    size = Size(headRx * 2.5f, headRy * 2.1f),
                                    style = Stroke(width = if (compact) 1.7f else 2.2f)
                                )
                            } else {
                                rotate(degrees = -18f, pivot = Offset(pn.x, pn.y)) {
                                    if (pn.isHollow) {
                                        drawOval(
                                            color = noteColor,
                                            topLeft = Offset(pn.x - headRx, pn.y - headRy),
                                            size = Size(headRx * 2f, headRy * 2f),
                                            style = Stroke(width = if (compact) 1.6f else 2.1f)
                                        )
                                    } else {
                                        drawOval(
                                            color = noteColor,
                                            topLeft = Offset(pn.x - headRx, pn.y - headRy),
                                            size = Size(headRx * 2f, headRy * 2f)
                                        )
                                    }
                                }
                            }

                            // Augmentation dot for dotted notes
                            if (pn.isDotted) {
                                drawCircle(
                                    color = noteColor,
                                    radius = if (compact) 1.5f else 2.1f,
                                    center = Offset(pn.x + headRx * 1.65f, pn.y - headRy * 0.35f)
                                )
                            }

                            // Individual stems for non-beamable notes
                            if (!pn.isWhole && !pn.isBeamable) {
                                val up = pn.stepsAbove < 4
                                val sx = if (up) pn.x + headRx - 1f else pn.x - headRx + 1f
                                val syEnd = if (up) pn.y - stemLen else pn.y + stemLen
                                drawLine(
                                    color = noteColor,
                                    start = Offset(sx, pn.y),
                                    end = Offset(sx, syEnd),
                                    strokeWidth = if (compact) 1.3f else 1.75f
                                )
                            }
                        }

                        // Draw beamed groups (stems + sloped primary & sixteenth secondary beams, or flags)
                        for ((_, group) in beamGroups) {
                            val byOnset = group.sortedBy { it.note.startBeat }
                            val distinctBeats = byOnset.map { floor(it.note.startBeat * 8.0).toInt() }.distinct()
                            val avgSteps = byOnset.map { it.stepsAbove }.average()
                            val up = avgSteps < 4.0
                            val dir = if (up) -1f else 1f
                            val stemStroke = if (compact) 1.3f else 1.75f
                            val beamStroke = if (compact) 3.0f else 4.2f

                            if (distinctBeats.size >= 2) {
                                val first = byOnset.first()
                                val last = byOnset.last()
                                val x1 = if (up) first.x + headRx - 1f else first.x - headRx + 1f
                                val x2 = if (up) last.x + headRx - 1f else last.x - headRx + 1f
                                val yTip1 = (if (up) byOnset.minOf { it.y } - stemLen else byOnset.maxOf { it.y } + stemLen)
                                val slope = ((last.y - first.y) * 0.22f).coerceIn(-12f, 12f)
                                val beamY1 = yTip1 - slope * 0.3f
                                val beamY2 = yTip1 + slope * 0.3f
                                val dxSpan = max(1f, x2 - x1)

                                byOnset.forEach { pn ->
                                    val sx = if (up) pn.x + headRx - 1f else pn.x - headRx + 1f
                                    val t = ((sx - x1) / dxSpan).coerceIn(0f, 1f)
                                    val endY = beamY1 + t * (beamY2 - beamY1)
                                    val c = when {
                                        pn.isActive && pn.isTreble -> ACTIVE_RH_COLOR
                                        pn.isActive && !pn.isTreble -> ACTIVE_LH_COLOR
                                        else -> SheetInk
                                    }
                                    drawLine(c, Offset(sx, pn.y), Offset(sx, endY), strokeWidth = stemStroke)
                                }

                                val groupActive = byOnset.any { it.isActive }
                                val beamColor = when {
                                    groupActive && first.isTreble -> ACTIVE_RH_COLOR
                                    groupActive && !first.isTreble -> ACTIVE_LH_COLOR
                                    else -> SheetInk
                                }
                                drawLine(
                                    color = beamColor,
                                    start = Offset(x1, beamY1),
                                    end = Offset(x2, beamY2),
                                    strokeWidth = beamStroke,
                                    cap = StrokeCap.Butt
                                )
                                // Secondary beam if all notes in group are 16th notes
                                if (byOnset.any { it.isSixteenth }) {
                                    val shift = -dir * (if (compact) 4.4f else 6.0f)
                                    drawLine(
                                        color = beamColor,
                                        start = Offset(x1, beamY1 + shift),
                                        end = Offset(x2, beamY2 + shift),
                                        strokeWidth = beamStroke * 0.8f,
                                        cap = StrokeCap.Butt
                                    )
                                }
                            } else {
                                // Unpaired eighth/sixteenth note with curved engraving flag
                                byOnset.forEach { pn ->
                                    val sx = if (up) pn.x + headRx - 1f else pn.x - headRx + 1f
                                    val syEnd = pn.y + dir * stemLen
                                    val c = when {
                                        pn.isActive && pn.isTreble -> ACTIVE_RH_COLOR
                                        pn.isActive && !pn.isTreble -> ACTIVE_LH_COLOR
                                        else -> SheetInk
                                    }
                                    drawLine(c, Offset(sx, pn.y), Offset(sx, syEnd), strokeWidth = stemStroke)
                                    val flag = Path().apply {
                                        moveTo(sx, syEnd)
                                        cubicTo(
                                            sx + (if (compact) 8f else 11f), syEnd - dir * (if (compact) 4f else 6f),
                                            sx + (if (compact) 11f else 14f), syEnd - dir * (if (compact) 11f else 16f),
                                            sx + (if (compact) 5f else 7f), syEnd - dir * (if (compact) 15f else 21f)
                                        )
                                    }
                                    drawPath(flag, c, style = Stroke(width = if (compact) 1.6f else 2.1f, cap = StrokeCap.Round))
                                }
                            }
                        }
                    }

                    // Live glowing vertical playhead cursor & soft beat beam sweeping across both staves
                    val showCursor = isPlaying || playheadBeat > 0.01
                    if (showCursor) {
                        val bandW = if (compact) 16f else 22f
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, PLAYHEAD_GLOW, Color.Transparent),
                                startX = playheadX - bandW,
                                endX = playheadX + bandW
                            ),
                            topLeft = Offset(playheadX - bandW, trebleTop - staffSpace * 1.4f),
                            size = Size(bandW * 2f, grandBottom - trebleTop + staffSpace * 2.8f)
                        )
                        drawLine(
                            color = PLAYHEAD_COLOR,
                            start = Offset(playheadX, trebleTop - staffSpace * 1.4f),
                            end = Offset(playheadX, grandBottom + staffSpace * 1.4f),
                            strokeWidth = if (compact) 2.2f else 2.8f,
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            color = PLAYHEAD_COLOR,
                            radius = if (compact) 4.0f else 5.2f,
                            center = Offset(playheadX, trebleTop - staffSpace * 1.4f)
                        )
                        drawCircle(
                            color = PLAYHEAD_COLOR,
                            radius = if (compact) 4.0f else 5.2f,
                            center = Offset(playheadX, grandBottom + staffSpace * 1.4f)
                        )
                    }
                }
            }
        }
    }
}

private fun parseKeyFifths(keySignature: String): Int {
    val normalized = keySignature.trim().lowercase()
    KEY_SIGNATURE_FIFTHS[normalized]?.let { return it }
    val match = KEY_SIGNATURE_FIFTHS.entries.firstOrNull { normalized.startsWith(it.key) }
    return match?.value ?: 0
}

private fun buildKeyAlteredMap(fifths: Int): Map<Int, Int> {
    val map = mutableMapOf<Int, Int>()
    if (fifths > 0) {
        for (i in 0 until min(fifths, 6)) {
            map[SHARP_LETTER_ORDER[i]] = 1
        }
    } else if (fifths < 0) {
        for (i in 0 until min(abs(fifths), 6)) {
            map[FLAT_LETTER_ORDER[i]] = -1
        }
    }
    return map
}
