package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.NoteEvent
import com.example.data.beamGroupIndexFor
import com.example.data.beatsPerMeasureFor
import com.example.data.measureTickFractionsFor
import com.example.data.measuresPerSystemFor
import com.example.data.meterSubdivisionLabel
import com.example.data.normalizeTimeSignature
import com.example.data.parseTimeSignature
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ParchmentMuted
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

private val SUPPORTED_METERS = listOf("4/4", "3/4", "6/8", "12/8", "5/4", "7/8", "2/4", "9/8")
private val FULL_SHARP_DIATONIC = intArrayOf(0, 0, 1, 1, 2, 3, 3, 4, 4, 5, 5, 6)
private val FULL_FLAT_DIATONIC = intArrayOf(0, 1, 1, 2, 2, 3, 4, 4, 5, 5, 6, 6)
private val FULL_IS_BLACK = booleanArrayOf(false, true, false, true, false, false, true, false, true, false, true, false)
private val FULL_TREBLE_SHARP = intArrayOf(38, 35, 39, 36, 33, 37)
private val FULL_BASS_SHARP = intArrayOf(24, 21, 25, 22, 19, 23)
private val FULL_TREBLE_FLAT = intArrayOf(34, 37, 33, 36, 32, 35)
private val FULL_BASS_FLAT = intArrayOf(20, 23, 19, 22, 18, 21)
private val FULL_SHARP_ORDER = intArrayOf(3, 0, 4, 1, 5, 2)
private val FULL_FLAT_ORDER = intArrayOf(6, 2, 5, 1, 4, 0)

/**
 * Full-screen vertical engraved Grand Staff sheet music dialog displaying EVERY measure from bar 1
 * to the final double barline strictly formatted to the detected time signature, with live playback,
 * tap-to-seek, meter override chips, and PDF/MusicXML export buttons.
 */
@Composable
fun FullSheetMusicDialog(
    title: String,
    keySignature: String,
    timeSignature: String,
    tempoBpm: Int,
    chords: List<String>,
    notes: List<NoteEvent>,
    playheadBeat: Double,
    isPlaying: Boolean,
    onPlayToggle: () -> Unit,
    onSeekToBeat: (Double) -> Unit,
    onTimeSignatureSelected: ((String) -> Unit)? = null,
    onExportPdf: () -> Unit,
    onExportMusicXml: () -> Unit,
    onDismiss: () -> Unit
) {
    val normalizedSig = remember(timeSignature) { normalizeTimeSignature(timeSignature) }
    val (tsNum, tsDen) = remember(normalizedSig) { parseTimeSignature(normalizedSig) }
    val beatsPerMeasure = remember(normalizedSig) { beatsPerMeasureFor(normalizedSig) }
    val tickFractions = remember(normalizedSig) { measureTickFractionsFor(normalizedSig) }
    val meterLabel = remember(normalizedSig) { meterSubdivisionLabel(normalizedSig) }
    val measuresPerSystem = remember(normalizedSig) { measuresPerSystemFor(normalizedSig) }

    val maxBeat = remember(notes, beatsPerMeasure) {
        max(beatsPerMeasure * 4.0, notes.maxOfOrNull { it.startBeat + it.durationBeats } ?: 0.0)
    }
    val totalMeasures = remember(maxBeat, beatsPerMeasure) {
        max(4, ceil(maxBeat / beatsPerMeasure).toInt())
    }
    val totalSystems = remember(totalMeasures, measuresPerSystem) {
        max(1, ceil(totalMeasures.toDouble() / measuresPerSystem).toInt())
    }
    val fifths = remember(keySignature) { fullKeyFifths(keySignature) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = ObsidianVoid) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Control Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianSurface)
                        .border(1.dp, ObsidianBorder)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "FULL ENGRAVED SCORE • $normalizedSig",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGoldBright
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onPlayToggle,
                        modifier = Modifier.size(48.dp).testTag("full_sheet_play_button")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Stop score" else "Play score",
                            tint = if (isPlaying) ChampagneGoldBright else EmeraldLive
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp).testTag("full_sheet_close_button")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close full sheet", tint = IvoryText)
                    }
                }

                // Quick Time Signature Re-Bar Strip (lets musicians inspect or switch meter cleanly)
                if (onTimeSignatureSelected != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ObsidianSurface)
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Meter:", style = MaterialTheme.typography.labelSmall, color = ParchmentMuted)
                        SUPPORTED_METERS.forEach { meter ->
                            FilterChip(
                                selected = normalizedSig == meter,
                                onClick = { onTimeSignatureSelected(meter) },
                                label = { Text(meter, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = StudioTeal.copy(alpha = 0.24f),
                                    selectedLabelColor = StudioTeal
                                ),
                                modifier = Modifier.testTag("full_sheet_meter_${meter.replace("/", "_")}")
                            )
                        }
                    }
                }

                // Full Scrollable Multi-System Paper Sheet
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SheetPaper)
                            .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 14.dp)
                    ) {
                        // Score Title Header
                        Text(
                            text = title,
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = SheetInk,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                        Text(
                            text = "♩ = $tempoBpm BPM  •  $keySignature  •  $normalizedSig  •  $totalMeasures Measures",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SheetInk,
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(top = 4.dp)
                        )
                        Text(
                            text = "$meterLabel  •  $measuresPerSystem bars per system",
                            fontSize = 10.sp,
                            fontStyle = FontStyle.Italic,
                            color = SheetInkMuted,
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(bottom = 12.dp)
                        )

                        // Every Grand Staff System from Bar 1 to final double barline
                        for (sysIdx in 0 until totalSystems) {
                            val startMeasure = sysIdx * measuresPerSystem
                            val barsInSys = min(measuresPerSystem, totalMeasures - startMeasure)
                            GrandStaffSystemRow(
                                sysIndex = sysIdx,
                                startMeasure = startMeasure,
                                measuresPerSystem = measuresPerSystem,
                                totalMeasures = totalMeasures,
                                barsInSys = barsInSys,
                                normalizedSig = normalizedSig,
                                tsNum = tsNum,
                                tsDen = tsDen,
                                beatsPerMeasure = beatsPerMeasure,
                                tickFractions = tickFractions,
                                fifths = fifths,
                                chords = chords,
                                notes = notes,
                                playheadBeat = playheadBeat,
                                isPlaying = isPlaying,
                                onSeekToBeat = onSeekToBeat
                            )
                            Spacer(Modifier.height(14.dp))
                        }
                    }
                }

                // Bottom Export Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianSurface)
                        .border(1.dp, ObsidianBorder)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onExportPdf,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("full_sheet_export_pdf")
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save PDF ($normalizedSig)", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onExportMusicXml,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("full_sheet_export_xml")
                    ) {
                        Icon(Icons.Filled.Code, contentDescription = null, tint = StudioTeal, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("MusicXML", color = StudioTeal, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun GrandStaffSystemRow(
    sysIndex: Int,
    startMeasure: Int,
    measuresPerSystem: Int,
    totalMeasures: Int,
    barsInSys: Int,
    normalizedSig: String,
    tsNum: Int,
    tsDen: Int,
    beatsPerMeasure: Double,
    tickFractions: List<Double>,
    fifths: Int,
    chords: List<String>,
    notes: List<NoteEvent>,
    playheadBeat: Double,
    isPlaying: Boolean,
    onSeekToBeat: (Double) -> Unit
) {
    val activeRhColor = Color(0xFFC97A00)
    val activeLhColor = Color(0xFF0D9488)
    val playheadColor = Color(0xFFD97706)
    val sysStartBeat = startMeasure * beatsPerMeasure
    val sysEndBeat = (startMeasure + measuresPerSystem) * beatsPerMeasure
    val leftBase = 16f
    val accCount = min(abs(fifths), 6)
    val sigX = leftBase + 40f + accCount * 8f
    val notesStartX = sigX + 18f

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .pointerInput(startMeasure, beatsPerMeasure, measuresPerSystem) {
                detectTapGestures { offset ->
                    val usable = (size.width - notesStartX - 8f).coerceAtLeast(1f)
                    val rel = ((offset.x - notesStartX) / usable).coerceIn(0f, 0.99f)
                    val target = sysStartBeat + rel * (measuresPerSystem * beatsPerMeasure)
                    onSeekToBeat(target.coerceIn(0.0, totalMeasures * beatsPerMeasure - 0.1))
                }
            }
    ) {
        val staffSpace = 7.2f
        val trebleTop = 30f
        val bassTop = 94f
        val grandBottom = bassTop + staffSpace * 4f
        val rightX = size.width - 6f
        val usableW = (rightX - notesStartX).coerceAtLeast(1f)
        val measureW = usableW / measuresPerSystem.toFloat()
        val useFlats = fifths < 0
        val keyAltered = buildFullKeyAlteredMap(fifths)

        val nc = drawContext.canvas.nativeCanvas
        val inkPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(20, 22, 28)
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.NORMAL)
        }
        val chordPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(154, 102, 16)
            textSize = 13f
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)
        }
        val mNumPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(95, 100, 118)
            textSize = 10f
        }

        // Staff lines
        for (l in 0..4) {
            val yt = trebleTop + l * staffSpace
            val yb = bassTop + l * staffSpace
            drawLine(SheetInk, Offset(leftBase, yt), Offset(rightX, yt), strokeWidth = 0.9f)
            drawLine(SheetInk, Offset(leftBase, yb), Offset(rightX, yb), strokeWidth = 0.9f)
        }

        // Brace & initial barline
        drawLine(SheetInk, Offset(leftBase, trebleTop), Offset(leftBase, grandBottom), strokeWidth = 1.6f)
        val mid = (trebleTop + grandBottom) / 2f
        val brace = Path().apply {
            moveTo(leftBase - 2f, trebleTop)
            cubicTo(leftBase - 12f, trebleTop + 14f, leftBase - 2f, mid - 12f, leftBase - 10f, mid)
            cubicTo(leftBase - 2f, mid + 12f, leftBase - 12f, grandBottom - 14f, leftBase - 2f, grandBottom)
        }
        drawPath(brace, SheetInk, style = Stroke(width = 1.5f))

        // Clefs
        inkPaint.textSize = 35f
        nc.drawText("𝄞", leftBase + 3f, trebleTop + staffSpace * 3.85f, inkPaint)
        inkPaint.textSize = 27f
        nc.drawText("𝄢", leftBase + 4f, bassTop + staffSpace * 3.05f, inkPaint)

        // Key signature
        if (fifths != 0) {
            inkPaint.textSize = 13f
            val sym = if (fifths > 0) "♯" else "♭"
            val tArr = if (fifths > 0) FULL_TREBLE_SHARP else FULL_TREBLE_FLAT
            val bArr = if (fifths > 0) FULL_BASS_SHARP else FULL_BASS_FLAT
            for (i in 0 until accCount) {
                val kx = leftBase + 30f + i * 8f
                val ty = trebleTop + staffSpace * 4f - (tArr[i] - 30) * (staffSpace / 2f)
                val by = bassTop + staffSpace * 4f - (bArr[i] - 18) * (staffSpace / 2f)
                nc.drawText(sym, kx, ty + 4f, inkPaint)
                nc.drawText(sym, kx, by + 4f, inkPaint)
            }
        }

        // Stacked time signature
        inkPaint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD)
        inkPaint.textAlign = android.graphics.Paint.Align.CENTER
        inkPaint.textSize = if (sysIndex == 0) 17f else 13f
        inkPaint.color = if (sysIndex == 0) android.graphics.Color.rgb(20, 22, 28) else android.graphics.Color.rgb(110, 114, 128)
        nc.drawText(tsNum.toString(), sigX, trebleTop + staffSpace * 1.95f, inkPaint)
        nc.drawText(tsDen.toString(), sigX, trebleTop + staffSpace * 3.95f, inkPaint)
        nc.drawText(tsNum.toString(), sigX, bassTop + staffSpace * 1.95f, inkPaint)
        nc.drawText(tsDen.toString(), sigX, bassTop + staffSpace * 3.95f, inkPaint)
        inkPaint.textAlign = android.graphics.Paint.Align.LEFT
        inkPaint.color = android.graphics.Color.rgb(20, 22, 28)

        val headRx = 4.6f
        val headRy = 3.2f
        val stemLen = 21f

        for (mLocal in 0 until barsInSys) {
            val mIndex = startMeasure + mLocal
            val mx = notesStartX + mLocal * measureW
            val mEnd = mx + measureW
            val mStartBeat = mIndex * beatsPerMeasure
            val mEndBeat = mStartBeat + beatsPerMeasure

            // Measure number + chord symbol
            nc.drawText("${mIndex + 1}", mx + 2f, trebleTop - 16f, mNumPaint)
            val chord = when {
                chords.isEmpty() -> null
                mIndex < chords.size -> chords[mIndex]
                chords.size <= 8 -> chords[mIndex % chords.size]
                else -> null
            }
            if (!chord.isNullOrBlank()) {
                nc.drawText(chord, mx + 14f, trebleTop - 6f, chordPaint)
            }

            // Beat subdivision ticks matching detected meter
            for (frac in tickFractions) {
                val tx = mx + frac.toFloat() * measureW
                drawLine(Color(0x305A5F6E), Offset(tx, trebleTop), Offset(tx, trebleTop + 4.5f), strokeWidth = 0.8f)
                drawLine(Color(0x305A5F6E), Offset(tx, bassTop), Offset(tx, bassTop + 4.5f), strokeWidth = 0.8f)
            }

            // Barline / Final Double Barline
            if (mIndex == totalMeasures - 1) {
                drawLine(SheetInk, Offset(mEnd - 4.5f, trebleTop), Offset(mEnd - 4.5f, grandBottom), strokeWidth = 1.2f)
                drawLine(SheetInk, Offset(mEnd, trebleTop), Offset(mEnd, grandBottom), strokeWidth = 3.4f)
            } else {
                drawLine(SheetInk, Offset(mEnd, trebleTop), Offset(mEnd, grandBottom), strokeWidth = 1.2f)
            }

            val mNotes = notes.filter { it.startBeat >= mStartBeat - 0.01 && it.startBeat < mEndBeat - 0.01 }
            if (mNotes.isEmpty()) {
                val rx = mx + measureW / 2f - 4f
                drawRect(SheetInk, Offset(rx, trebleTop + staffSpace), Size(8f, 3.5f))
                drawRect(SheetInk, Offset(rx, bassTop + staffSpace), Size(8f, 3.5f))
                continue
            }

            data class SNote(
                val n: NoteEvent,
                val treble: Boolean,
                val x: Float,
                val y: Float,
                val stepsAbove: Int,
                val beatInM: Double,
                val acc: String?,
                val active: Boolean,
                val whole: Boolean,
                val hollow: Boolean,
                val dotted: Boolean,
                val beamable: Boolean
            )

            val built = mNotes.map { n ->
                val beatInM = (n.startBeat - mStartBeat).coerceAtLeast(0.0)
                val rel = (beatInM / beatsPerMeasure).toFloat().coerceIn(0.06f, 0.90f)
                val nx = mx + rel * measureW
                val treble = n.pitchMidi >= 58 || n.hand == "RH"
                val octave = (n.pitchMidi / 12) - 1
                val semi = ((n.pitchMidi % 12) + 12) % 12
                val dia = if (useFlats) FULL_FLAT_DIATONIC[semi] else FULL_SHARP_DIATONIC[semi]
                val step = octave * 7 + dia
                val baseStep = if (treble) 30 else 18
                val bottomY = (if (treble) trebleTop else bassTop) + staffSpace * 4f
                val stepsAbove = step - baseStep
                val ny = bottomY - stepsAbove * (staffSpace / 2f)
                val keyAlter = keyAltered[dia] ?: 0
                val actAlter = when {
                    !FULL_IS_BLACK[semi] -> 0
                    useFlats -> -1
                    else -> 1
                }
                val acc = when {
                    actAlter == keyAlter -> null
                    actAlter == 1 -> "♯"
                    actAlter == -1 -> "♭"
                    else -> "♮"
                }
                val active = (isPlaying || playheadBeat > 0.01) &&
                    playheadBeat >= n.startBeat - 0.03 &&
                    playheadBeat <= n.startBeat + n.durationBeats + 0.02
                val dur = n.durationBeats
                SNote(
                    n = n, treble = treble, x = nx, y = ny, stepsAbove = stepsAbove, beatInM = beatInM,
                    acc = acc, active = active,
                    whole = dur >= max(3.5, beatsPerMeasure - 0.15) && beatsPerMeasure >= 3.0,
                    hollow = dur >= 1.85,
                    dotted = (dur in 2.75..3.3) || (dur in 1.35..1.65) || (dur in 0.68..0.84),
                    beamable = dur <= 0.62
                )
            }

            // Whole rests on silent staff
            if (built.none { it.treble }) {
                drawRect(SheetInk, Offset(mx + measureW / 2f - 4f, trebleTop + staffSpace), Size(8f, 3.5f))
            }
            if (built.none { !it.treble }) {
                drawRect(SheetInk, Offset(mx + measureW / 2f - 4f, bassTop + staffSpace), Size(8f, 3.5f))
            }

            for (sn in built) {
                val c = when {
                    sn.active && sn.treble -> activeRhColor
                    sn.active && !sn.treble -> activeLhColor
                    else -> SheetInk
                }
                val sTop = if (sn.treble) trebleTop else bassTop
                val sBot = sTop + staffSpace * 4f
                var ly = sTop - staffSpace
                while (sn.y <= ly + 1f && ly >= sTop - staffSpace * 3f) {
                    drawLine(c, Offset(sn.x - headRx * 1.5f, ly), Offset(sn.x + headRx * 1.5f, ly), strokeWidth = 0.9f)
                    ly -= staffSpace
                }
                var by = sBot + staffSpace
                while (sn.y >= by - 1f && by <= sBot + staffSpace * 3f) {
                    drawLine(c, Offset(sn.x - headRx * 1.5f, by), Offset(sn.x + headRx * 1.5f, by), strokeWidth = 0.9f)
                    by += staffSpace
                }
                if (sn.acc != null) {
                    inkPaint.textSize = 11f
                    nc.drawText(sn.acc, sn.x - 10f, sn.y + 3.5f, inkPaint)
                }
                if (sn.whole) {
                    drawOval(c, Offset(sn.x - headRx * 1.2f, sn.y - headRy), Size(headRx * 2.4f, headRy * 2f), style = Stroke(width = 1.6f))
                } else {
                    rotate(-18f, pivot = Offset(sn.x, sn.y)) {
                        if (sn.hollow) {
                            drawOval(c, Offset(sn.x - headRx, sn.y - headRy), Size(headRx * 2f, headRy * 2f), style = Stroke(width = 1.5f))
                        } else {
                            drawOval(c, Offset(sn.x - headRx, sn.y - headRy), Size(headRx * 2f, headRy * 2f))
                        }
                    }
                }
                if (sn.dotted) {
                    drawCircle(c, radius = 1.5f, center = Offset(sn.x + headRx * 1.6f, sn.y - 1f))
                }
                if (!sn.whole && !sn.beamable) {
                    val up = sn.stepsAbove < 4
                    val sx = if (up) sn.x + headRx - 1f else sn.x - headRx + 1f
                    val ey = if (up) sn.y - stemLen else sn.y + stemLen
                    drawLine(c, Offset(sx, sn.y), Offset(sx, ey), strokeWidth = 1.2f)
                }
            }

            // Time-signature-aligned beams
            val bGroups = built.filter { it.beamable && !it.whole }
                .groupBy { it.treble to beamGroupIndexFor(it.beatInM, normalizedSig) }
            for ((_, grp) in bGroups) {
                val sorted = grp.sortedBy { it.beatInM }
                val distinct = sorted.map { floor(it.beatInM * 8.0).toInt() }.distinct()
                val up = sorted.map { it.stepsAbove }.average() < 4.0
                val dir = if (up) -1f else 1f
                if (distinct.size >= 2) {
                    val f = sorted.first()
                    val l = sorted.last()
                    val x1 = if (up) f.x + headRx - 1f else f.x - headRx + 1f
                    val x2 = if (up) l.x + headRx - 1f else l.x - headRx + 1f
                    val yTip = if (up) sorted.minOf { it.y } - stemLen else sorted.maxOf { it.y } + stemLen
                    val span = max(1f, x2 - x1)
                    val slope = ((l.y - f.y) * 0.18f).coerceIn(-8f, 8f)
                    val y1 = yTip - slope * 0.3f
                    val y2 = yTip + slope * 0.3f
                    sorted.forEach { sn ->
                        val sx = if (up) sn.x + headRx - 1f else sn.x - headRx + 1f
                        val t = ((sx - x1) / span).coerceIn(0f, 1f)
                        val c = if (sn.active) (if (sn.treble) activeRhColor else activeLhColor) else SheetInk
                        drawLine(c, Offset(sx, sn.y), Offset(sx, y1 + t * (y2 - y1)), strokeWidth = 1.2f)
                    }
                    drawLine(SheetInk, Offset(x1, y1), Offset(x2, y2), strokeWidth = 2.8f, cap = StrokeCap.Butt)
                } else {
                    sorted.forEach { sn ->
                        val sx = if (up) sn.x + headRx - 1f else sn.x - headRx + 1f
                        val syEnd = sn.y + dir * stemLen
                        val c = if (sn.active) (if (sn.treble) activeRhColor else activeLhColor) else SheetInk
                        drawLine(c, Offset(sx, sn.y), Offset(sx, syEnd), strokeWidth = 1.2f)
                        drawLine(c, Offset(sx, syEnd), Offset(sx + 5.5f, syEnd - dir * 6f), strokeWidth = 1.4f)
                    }
                }
            }
        }

        // Playhead cursor if playback is inside this system
        if ((isPlaying || playheadBeat > 0.01) && playheadBeat >= sysStartBeat && playheadBeat < sysEndBeat) {
            val rel = ((playheadBeat - sysStartBeat) / (measuresPerSystem * beatsPerMeasure)).toFloat()
            val px = notesStartX + rel * usableW
            drawLine(playheadColor, Offset(px, trebleTop - 8f), Offset(px, grandBottom + 8f), strokeWidth = 2.2f)
        }
    }
}

private fun fullKeyFifths(keySignature: String): Int {
    val k = keySignature.trim().lowercase()
    return when {
        k.startsWith("c# major") -> 7
        k.startsWith("f# major") || k.startsWith("d# m") -> 6
        k.startsWith("b major") || k.startsWith("g# m") -> 5
        k.startsWith("e major") || k.startsWith("c# m") -> 4
        k.startsWith("a major") || k.startsWith("f# m") -> 3
        k.startsWith("d major") || k.startsWith("b m") -> 2
        k.startsWith("g major") || k.startsWith("e m") -> 1
        k.startsWith("f major") || k.startsWith("d m") -> -1
        k.startsWith("bb") || k.startsWith("b♭") || k.startsWith("g m") -> -2
        k.startsWith("eb") || k.startsWith("e♭") || k.startsWith("c m") -> -3
        k.startsWith("ab") || k.startsWith("a♭") || k.startsWith("f m") -> -4
        k.startsWith("db") || k.startsWith("d♭") || k.startsWith("bb m") -> -5
        k.startsWith("gb") || k.startsWith("g♭") || k.startsWith("eb m") -> -6
        else -> 0
    }
}

private fun buildFullKeyAlteredMap(fifths: Int): Map<Int, Int> {
    val map = mutableMapOf<Int, Int>()
    if (fifths > 0) for (i in 0 until min(fifths, 6)) map[FULL_SHARP_ORDER[i]] = 1
    else if (fifths < 0) for (i in 0 until min(-fifths, 6)) map[FULL_FLAT_ORDER[i]] = -1
    return map
}
