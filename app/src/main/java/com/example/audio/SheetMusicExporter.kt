package com.example.audio

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.data.NoteEvent
import com.example.data.beamGroupIndexFor
import com.example.data.beatsPerMeasureFor
import com.example.data.measureTickFractionsFor
import com.example.data.measuresPerSystemFor
import com.example.data.meterSubdivisionLabel
import com.example.data.normalizeTimeSignature
import com.example.data.parseTimeSignature
import java.io.ByteArrayOutputStream
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Generates publication-grade Concert Engraving Standard music sheets (PDF & MusicXML 4.0)
 * strictly conforming to the detected time signature: adaptive measures per system, compound
 * and asymmetric beaming, beat ticks, key-aware accidentals, rests, dotted notes, ledger lines,
 * stems, and measure-exact two-staff MusicXML with <backup> and <chord/> support.
 */
object SheetMusicExporter {

    private val SHARP_DIATONIC_STEP = intArrayOf(0, 0, 1, 1, 2, 3, 3, 4, 4, 5, 5, 6)
    private val FLAT_DIATONIC_STEP = intArrayOf(0, 1, 1, 2, 2, 3, 4, 4, 5, 5, 6, 6)
    private val IS_BLACK_SEMITONE = booleanArrayOf(false, true, false, true, false, false, true, false, true, false, true, false)

    private val SHARP_LETTER_ORDER = intArrayOf(3, 0, 4, 1, 5, 2) // F C G D A E
    private val FLAT_LETTER_ORDER = intArrayOf(6, 2, 5, 1, 4, 0)  // B E A D G C

    private val TREBLE_SHARP_POS = intArrayOf(0, 3, -1, 2, 5, 1, 4)
    private val TREBLE_FLAT_POS = intArrayOf(4, 1, 5, 2, 6, 3, 7)

    private val SHARP_NAMES = arrayOf("C", "C", "D", "D", "E", "F", "F", "G", "G", "A", "A", "B")
    private val SHARP_ALTERS = intArrayOf(0, 1, 0, 1, 0, 0, 1, 0, 1, 0, 1, 0)
    private val FLAT_NAMES = arrayOf("C", "D", "D", "E", "E", "F", "G", "G", "A", "A", "B", "B")
    private val FLAT_ALTERS = intArrayOf(0, -1, 0, -1, 0, 0, -1, 0, -1, 0, -1, 0)

    private fun midiToDiatonic(midi: Int, useFlats: Boolean): Int {
        val octave = (midi / 12) - 1
        val semitone = ((midi % 12) + 12) % 12
        val step = if (useFlats) FLAT_DIATONIC_STEP[semitone] else SHARP_DIATONIC_STEP[semitone]
        return octave * 7 + step
    }

    private fun buildKeyAlteredMap(fifths: Int): Map<Int, Int> {
        val map = mutableMapOf<Int, Int>()
        if (fifths > 0) {
            for (i in 0 until min(fifths, 6)) map[SHARP_LETTER_ORDER[i]] = 1
        } else if (fifths < 0) {
            for (i in 0 until min(-fifths, 6)) map[FLAT_LETTER_ORDER[i]] = -1
        }
        return map
    }

    private fun keyFifths(keySig: String): Int {
        val k = keySig.trim().lowercase()
        return when {
            k.startsWith("c# major") || k.startsWith("a# m") -> 7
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
            k.startsWith("db") || k.startsWith("d♭") || k.startsWith("bb m") || k.startsWith("b♭ m") -> -5
            k.startsWith("gb") || k.startsWith("g♭") || k.startsWith("eb m") || k.startsWith("e♭ m") -> -6
            else -> 0
        }
    }

    private data class PdfNote(
        val note: NoteEvent,
        val isTreble: Boolean,
        val x: Float,
        val y: Float,
        val stepsAbove: Int,
        val beatInMeasure: Double,
        val accidental: String?,
        val isWhole: Boolean,
        val isHollow: Boolean,
        val isDotted: Boolean,
        val isSixteenth: Boolean,
        val isBeamable: Boolean
    )

    fun exportPdfBytes(
        title: String,
        subtitle: String,
        keySignature: String,
        timeSignature: String,
        tempoBpm: Int,
        chords: List<String>,
        notes: List<NoteEvent>
    ): ByteArray {
        val normalizedSig = normalizeTimeSignature(timeSignature)
        val (tsNum, tsDen) = parseTimeSignature(normalizedSig)
        val beatsPerMeasure = beatsPerMeasureFor(normalizedSig)
        val meterLabel = meterSubdivisionLabel(normalizedSig)
        val tickFractions = measureTickFractionsFor(normalizedSig)
        val measuresPerSystem = measuresPerSystemFor(normalizedSig)
        val systemsPerPage = 4

        val pageWidth = 595 // A4 points
        val pageHeight = 842
        val pdf = PdfDocument()

        val maxBeat = notes.maxOfOrNull { it.startBeat + it.durationBeats } ?: (beatsPerMeasure * 4.0)
        val totalMeasures = max(4, ceil(maxBeat / beatsPerMeasure).toInt())
        val totalSystems = ceil(totalMeasures.toDouble() / measuresPerSystem).toInt()
        val totalPages = max(1, ceil(totalSystems.toDouble() / systemsPerPage).toInt())

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(32, 34, 42)
            strokeWidth = 0.85f
            style = Paint.Style.STROKE
        }
        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(68, 80, 86, 102)
            strokeWidth = 0.65f
        }
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(22, 24, 30)
            strokeWidth = 1.25f
        }
        val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(18, 20, 26)
            style = Paint.Style.FILL
            strokeWidth = 1.15f
        }
        val hollowNotePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(18, 20, 26)
            style = Paint.Style.STROKE
            strokeWidth = 1.35f
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(16, 18, 24)
            textSize = 21f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(74, 78, 92)
            textSize = 10f
            typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            textAlign = Paint.Align.CENTER
        }
        val textLeft = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(24, 26, 32)
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }
        val textRight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(90, 96, 112)
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.RIGHT
        }
        val chordPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(138, 94, 20)
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }
        val timeSigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(16, 18, 24)
            textSize = 15.5f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val clefPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(16, 18, 24)
            textSize = 31f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
        val accPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(20, 22, 28)
            textSize = 11f
            typeface = Typeface.SERIF
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(110, 115, 130)
            textSize = 8f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        val mNumPaint = Paint(subPaint).apply {
            textSize = 7.8f
            textAlign = Paint.Align.LEFT
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        val fifths = keyFifths(keySignature)
        val useFlats = fifths < 0
        val keyAltered = buildKeyAlteredMap(fifths)
        val accCount = min(abs(fifths), 6)

        for (p in 0 until totalPages) {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, p + 1).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas
            canvas.drawColor(Color.rgb(253, 251, 245))

            val marginX = 42f
            val contentW = pageWidth - marginX * 2
            val topY = if (p == 0) {
                canvas.drawText(title, pageWidth / 2f, 52f, titlePaint)
                canvas.drawText(subtitle, pageWidth / 2f, 69f, subPaint)
                canvas.drawText("♩ = $tempoBpm BPM  •  $keySignature  •  $normalizedSig", marginX, 94f, textLeft)
                canvas.drawText("$meterLabel  •  $totalMeasures Bars", pageWidth - marginX, 94f, textRight)
                canvas.drawLine(marginX, 101f, pageWidth - marginX, 101f, tickPaint)
                126f
            } else {
                canvas.drawText("$title — $normalizedSig ($keySignature) — Page ${p + 1}", pageWidth / 2f, 40f, subPaint)
                68f
            }

            val staffSpace = 6.5f
            val trebleToBassGap = 44f
            val systemSpacing = 164f

            for (sIdx in 0 until systemsPerPage) {
                val globalSys = p * systemsPerPage + sIdx
                if (globalSys >= totalSystems) break
                val startMeasure = globalSys * measuresPerSystem
                val sysTop = topY + sIdx * systemSpacing
                val bassTop = sysTop + staffSpace * 4 + trebleToBassGap
                val grandBottom = bassTop + staffSpace * 4

                // 5 lines for treble & bass staves
                for (l in 0..4) {
                    val yt = sysTop + l * staffSpace
                    val yb = bassTop + l * staffSpace
                    canvas.drawLine(marginX, yt, marginX + contentW, yt, linePaint)
                    canvas.drawLine(marginX, yb, marginX + contentW, yb, linePaint)
                }

                // Grand staff bar + brace
                canvas.drawLine(marginX, sysTop, marginX, grandBottom, barPaint)
                drawBrace(canvas, marginX - 5f, sysTop, grandBottom, barPaint)

                // Clefs
                canvas.drawText("𝄞", marginX + 6f, sysTop + staffSpace * 3.85f, clefPaint)
                clefPaint.textSize = 25f
                canvas.drawText("𝄢", marginX + 7f, bassTop + staffSpace * 2.95f, clefPaint)
                clefPaint.textSize = 31f

                // Key signature accidentals
                val accXStart = marginX + 27f
                for (k in 0 until accCount) {
                    val sym = if (fifths > 0) "♯" else "♭"
                    val posT = if (fifths > 0) TREBLE_SHARP_POS[k] else TREBLE_FLAT_POS[k]
                    val ax = accXStart + k * 6.5f
                    canvas.drawText(sym, ax, sysTop + posT * (staffSpace / 2f) + 3.5f, accPaint)
                    canvas.drawText(sym, ax, bassTop + (posT + 2) * (staffSpace / 2f) + 3.5f, accPaint)
                }

                val sigX = accXStart + accCount * 6.5f + 13f
                // Time signature on first system of every page (or always on left)
                if (globalSys == 0) {
                    canvas.drawText(tsNum.toString(), sigX, sysTop + staffSpace * 1.95f, timeSigPaint)
                    canvas.drawText(tsDen.toString(), sigX, sysTop + staffSpace * 3.95f, timeSigPaint)
                    canvas.drawText(tsNum.toString(), sigX, bassTop + staffSpace * 1.95f, timeSigPaint)
                    canvas.drawText(tsDen.toString(), sigX, bassTop + staffSpace * 3.95f, timeSigPaint)
                } else {
                    val smallSig = Paint(timeSigPaint).apply { textSize = 12f; color = Color.rgb(110, 114, 128) }
                    canvas.drawText(tsNum.toString(), sigX, sysTop + staffSpace * 1.9f, smallSig)
                    canvas.drawText(tsDen.toString(), sigX, sysTop + staffSpace * 3.85f, smallSig)
                    canvas.drawText(tsNum.toString(), sigX, bassTop + staffSpace * 1.9f, smallSig)
                    canvas.drawText(tsDen.toString(), sigX, bassTop + staffSpace * 3.85f, smallSig)
                }

                val notesStartX = sigX + 18f
                val usableW = (marginX + contentW) - notesStartX
                val measureW = usableW / measuresPerSystem

                for (mLocal in 0 until measuresPerSystem) {
                    val mIndex = startMeasure + mLocal
                    if (mIndex >= totalMeasures) break
                    val mx = notesStartX + mLocal * measureW
                    val mEndX = mx + measureW

                    canvas.drawText("${mIndex + 1}", mx + 2f, sysTop - 16f, mNumPaint)
                    val chord = when {
                        chords.isEmpty() -> null
                        mIndex < chords.size -> chords[mIndex]
                        chords.size <= 8 -> chords[mIndex % chords.size]
                        else -> null
                    }
                    if (!chord.isNullOrBlank()) {
                        canvas.drawText(chord, mx + 12f, sysTop - 6f, chordPaint)
                    }

                    // Beat subdivision ticks matching the detected time signature
                    for (frac in tickFractions) {
                        val tx = mx + (frac.toFloat() * measureW)
                        canvas.drawLine(tx, sysTop, tx, sysTop + 4f, tickPaint)
                        canvas.drawLine(tx, bassTop, tx, bassTop + 4f, tickPaint)
                    }

                    // Barlines (final double barline at end of piece)
                    val isFinal = (mIndex == totalMeasures - 1)
                    if (isFinal) {
                        canvas.drawLine(mEndX - 3f, sysTop, mEndX - 3f, grandBottom, linePaint)
                        val thick = Paint(barPaint).apply { strokeWidth = 2.6f }
                        canvas.drawLine(mEndX, sysTop, mEndX, grandBottom, thick)
                    } else {
                        canvas.drawLine(mEndX, sysTop, mEndX, grandBottom, linePaint)
                    }

                    val mStartBeat = mIndex * beatsPerMeasure
                    val mEndBeat = mStartBeat + beatsPerMeasure
                    val mNotes = notes.filter { it.startBeat >= mStartBeat - 0.01 && it.startBeat < mEndBeat - 0.01 }

                    if (mNotes.isEmpty()) {
                        // Whole-measure rest centered cleanly inside both staves
                        val restW = 7.5f
                        val restH = 3.2f
                        val rx = mx + measureW / 2f - restW / 2f
                        canvas.drawRect(rx, sysTop + staffSpace, rx + restW, sysTop + staffSpace + restH, notePaint)
                        canvas.drawRect(rx, bassTop + staffSpace, rx + restW, bassTop + staffSpace + restH, notePaint)
                        continue
                    }

                    val pdfNotes = mNotes.map { n ->
                        val beatInM = (n.startBeat - mStartBeat).coerceAtLeast(0.0)
                        val rel = (beatInM / beatsPerMeasure).toFloat().coerceIn(0.04f, 0.90f)
                        val nx = mx + 10f + rel * (measureW - 18f)
                        val isTreble = n.pitchMidi >= 58 || n.hand == "RH"
                        val diatonic = midiToDiatonic(n.pitchMidi, useFlats)
                        val baseStep = if (isTreble) 30 else 18
                        val staffBottomY = (if (isTreble) sysTop else bassTop) + staffSpace * 4f
                        val stepsAbove = diatonic - baseStep
                        val ny = staffBottomY - stepsAbove * (staffSpace / 2f)

                        val semi = ((n.pitchMidi % 12) + 12) % 12
                        val letter = if (useFlats) FLAT_DIATONIC_STEP[semi] else SHARP_DIATONIC_STEP[semi]
                        val keyAlter = keyAltered[letter] ?: 0
                        val actualAlter = when {
                            !IS_BLACK_SEMITONE[semi] -> 0
                            useFlats -> -1
                            else -> 1
                        }
                        val acc = when {
                            actualAlter == keyAlter -> null
                            actualAlter == 1 -> "♯"
                            actualAlter == -1 -> "♭"
                            else -> "♮"
                        }
                        val dur = n.durationBeats
                        PdfNote(
                            note = n,
                            isTreble = isTreble,
                            x = nx,
                            y = ny,
                            stepsAbove = stepsAbove,
                            beatInMeasure = beatInM,
                            accidental = acc,
                            isWhole = dur >= max(3.5, beatsPerMeasure - 0.15) && beatsPerMeasure >= 3.0,
                            isHollow = dur >= 1.85,
                            isDotted = (dur in 2.75..3.3) || (dur in 1.35..1.65) || (dur in 0.68..0.84),
                            isSixteenth = dur <= 0.32,
                            isBeamable = dur <= 0.62
                        )
                    }

                    // Draw whole-measure rest on whichever staff is completely silent in this bar
                    val hasTreble = pdfNotes.any { it.isTreble }
                    val hasBass = pdfNotes.any { !it.isTreble }
                    if (!hasTreble || !hasBass) {
                        val restTop = (if (!hasTreble) sysTop else bassTop) + staffSpace
                        val rx = mx + measureW / 2f - 3.7f
                        canvas.drawRect(rx, restTop, rx + 7.5f, restTop + 3.2f, notePaint)
                    }

                    // Draw ledger lines, accidentals, noteheads, dots, and non-beamed stems
                    for (pn in pdfNotes) {
                        drawLedgerLines(canvas, pn.x, pn.y, if (pn.isTreble) sysTop else bassTop, staffSpace, linePaint)
                        if (pn.accidental != null) {
                            canvas.drawText(pn.accidental, pn.x - 9.5f, pn.y + 3.5f, accPaint)
                        }
                        val oval = RectF(pn.x - 4.0f, pn.y - 2.8f, pn.x + 4.0f, pn.y + 2.8f)
                        if (pn.isWhole) {
                            canvas.drawOval(RectF(pn.x - 4.8f, pn.y - 3.1f, pn.x + 4.8f, pn.y + 3.1f), hollowNotePaint)
                        } else {
                            canvas.save()
                            canvas.rotate(-18f, pn.x, pn.y)
                            if (pn.isHollow) canvas.drawOval(oval, hollowNotePaint)
                            else canvas.drawOval(oval, notePaint)
                            canvas.restore()
                        }
                        if (pn.isDotted) {
                            canvas.drawCircle(pn.x + 6.4f, pn.y - 1.0f, 1.25f, notePaint)
                        }
                        if (!pn.isWhole && !pn.isBeamable) {
                            val stemUp = pn.stepsAbove < 4
                            val stemX = if (stemUp) pn.x + 3.5f else pn.x - 3.5f
                            val stemEndY = if (stemUp) pn.y - 20f else pn.y + 20f
                            canvas.drawLine(stemX, pn.y, stemX, stemEndY, notePaint)
                        }
                    }

                    // Beam eighth/sixteenth notes strictly according to the detected time signature's beat groups!
                    val beamGroups = pdfNotes
                        .filter { it.isBeamable && !it.isWhole }
                        .groupBy { it.isTreble to beamGroupIndexFor(it.beatInMeasure, normalizedSig) }
                    val beamPaint = Paint(notePaint).apply { strokeWidth = 2.4f }

                    for ((_, group) in beamGroups) {
                        val sorted = group.sortedBy { it.beatInMeasure }
                        val distinctBeats = sorted.map { floor(it.beatInMeasure * 8.0).toInt() }.distinct()
                        val stemUp = sorted.map { it.stepsAbove }.average() < 4.0
                        val dir = if (stemUp) -1f else 1f
                        if (distinctBeats.size >= 2) {
                            val first = sorted.first()
                            val last = sorted.last()
                            val x1 = if (stemUp) first.x + 3.5f else first.x - 3.5f
                            val x2 = if (stemUp) last.x + 3.5f else last.x - 3.5f
                            val tipY = if (stemUp) sorted.minOf { it.y } - 20f else sorted.maxOf { it.y } + 20f
                            val slope = ((last.y - first.y) * 0.18f).coerceIn(-7f, 7f)
                            val y1 = tipY - slope * 0.3f
                            val y2 = tipY + slope * 0.3f
                            val span = max(1f, x2 - x1)
                            sorted.forEach { pn ->
                                val sx = if (stemUp) pn.x + 3.5f else pn.x - 3.5f
                                val t = ((sx - x1) / span).coerceIn(0f, 1f)
                                val ey = y1 + t * (y2 - y1)
                                canvas.drawLine(sx, pn.y, sx, ey, notePaint)
                            }
                            canvas.drawLine(x1, y1, x2, y2, beamPaint)
                            if (sorted.any { it.isSixteenth }) {
                                val shift = -dir * 3.8f
                                canvas.drawLine(x1, y1 + shift, x2, y2 + shift, Paint(beamPaint).apply { strokeWidth = 1.8f })
                            }
                        } else {
                            sorted.forEach { pn ->
                                val sx = if (stemUp) pn.x + 3.5f else pn.x - 3.5f
                                val syEnd = pn.y + dir * 20f
                                canvas.drawLine(sx, pn.y, sx, syEnd, notePaint)
                                canvas.drawLine(sx, syEnd, sx + 5.2f, syEnd - dir * 5.8f, notePaint)
                            }
                        }
                    }
                }
            }

            canvas.drawText(
                "EKS Music • Full Engraved Score ($normalizedSig • $totalMeasures Bars) • Page ${p + 1} of $totalPages",
                pageWidth / 2f,
                pageHeight - 24f,
                footerPaint
            )
            pdf.finishPage(page)
        }

        val out = ByteArrayOutputStream()
        pdf.writeTo(out)
        pdf.close()
        return out.toByteArray()
    }

    private fun drawBrace(canvas: Canvas, x: Float, top: Float, bottom: Float, paint: Paint) {
        val mid = (top + bottom) / 2f
        val path = Path().apply {
            moveTo(x + 2f, top)
            cubicTo(x - 6f, top + 12f, x + 2f, mid - 12f, x - 5f, mid)
            cubicTo(x + 2f, mid + 12f, x - 6f, bottom - 12f, x + 2f, bottom)
        }
        val p = Paint(paint).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
        }
        canvas.drawPath(path, p)
    }

    private fun drawLedgerLines(
        canvas: Canvas,
        nx: Float,
        ny: Float,
        staffTop: Float,
        staffSpace: Float,
        paint: Paint
    ) {
        val staffBottom = staffTop + staffSpace * 4f
        var ly = staffTop - staffSpace
        while (ny <= ly + 1f && ly >= staffTop - staffSpace * 4) {
            canvas.drawLine(nx - 6.5f, ly, nx + 6.5f, ly, paint)
            ly -= staffSpace
        }
        var by = staffBottom + staffSpace
        while (ny >= by - 1f && by <= staffBottom + staffSpace * 4) {
            canvas.drawLine(nx - 6.5f, by, nx + 6.5f, by, paint)
            by += staffSpace
        }
    }

    /**
     * Generates strict MusicXML 4.0 where EVERY measure on both staves totals exactly the
     * detected time signature's beat capacity using <divisions>12</divisions>, <backup>, <chord/>,
     * and measure-exact <rest/> fillers so notation software imports it cleanly without bar overflow.
     */
    fun exportMusicXml(
        title: String,
        keySignature: String,
        timeSignature: String,
        tempoBpm: Int,
        notes: List<NoteEvent>
    ): ByteArray {
        val normalizedSig = normalizeTimeSignature(timeSignature)
        val (tsNum, tsDen) = parseTimeSignature(normalizedSig)
        val fifths = keyFifths(keySignature)
        val useFlats = fifths < 0
        val divisions = 12 // exact integer representation for quarters (12), eighths (6), 16ths (3), triplets (4)
        val stepNames = if (useFlats) FLAT_NAMES else SHARP_NAMES
        val alters = if (useFlats) FLAT_ALTERS else SHARP_ALTERS
        val beatsPerMeasure = beatsPerMeasureFor(normalizedSig)
        val measureDivisions = (beatsPerMeasure * divisions).roundToInt().coerceAtLeast(1)
        val maxBeat = notes.maxOfOrNull { it.startBeat + it.durationBeats } ?: (beatsPerMeasure * 4.0)
        val measures = max(4, ceil(maxBeat / beatsPerMeasure).toInt())

        val escTitle = title.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        val sb = StringBuilder()
        sb.appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
        sb.appendLine("""<score-partwise version="4.0">""")
        sb.appendLine("  <work><work-title>$escTitle</work-title></work>")
        sb.appendLine("  <identification><encoding><software>EKS Music Concert Engraving</software></encoding></identification>")
        sb.appendLine("""  <part-list><score-part id="P1"><part-name>Piano</part-name></score-part></part-list>""")
        sb.appendLine("""  <part id="P1">""")

        for (m in 0 until measures) {
            sb.appendLine("""    <measure number="${m + 1}">""")
            if (m == 0) {
                sb.appendLine("      <attributes>")
                sb.appendLine("        <divisions>$divisions</divisions>")
                sb.appendLine("        <key><fifths>$fifths</fifths></key>")
                sb.appendLine("        <time><beats>$tsNum</beats><beat-type>$tsDen</beat-type></time>")
                sb.appendLine("        <staves>2</staves>")
                sb.appendLine("""        <clef number="1"><sign>G</sign><line>2</line></clef>""")
                sb.appendLine("""        <clef number="2"><sign>F</sign><line>4</line></clef>""")
                sb.appendLine("      </attributes>")
                sb.appendLine("""      <direction placement="above"><sound tempo="$tempoBpm"/></direction>""")
            }
            val mStart = m * beatsPerMeasure
            val mEnd = mStart + beatsPerMeasure
            val mNotes = notes.filter { it.startBeat >= mStart - 0.01 && it.startBeat < mEnd - 0.01 }
            val rhNotes = mNotes.filter { it.pitchMidi >= 58 || it.hand == "RH" }
            val lhNotes = mNotes.filterNot { it.pitchMidi >= 58 || it.hand == "RH" }

            writeXmlStaff(sb, staffNum = 1, voiceNum = 1, staffNotes = rhNotes, mStart = mStart, measureDivisions = measureDivisions, divisions = divisions, stepNames = stepNames, alters = alters)
            sb.appendLine("      <backup><duration>$measureDivisions</duration></backup>")
            writeXmlStaff(sb, staffNum = 2, voiceNum = 2, staffNotes = lhNotes, mStart = mStart, measureDivisions = measureDivisions, divisions = divisions, stepNames = stepNames, alters = alters)

            sb.appendLine("    </measure>")
        }
        sb.appendLine("  </part>")
        sb.appendLine("</score-partwise>")
        return sb.toString().toByteArray(Charsets.UTF_8)
    }

    private fun writeXmlStaff(
        sb: StringBuilder,
        staffNum: Int,
        voiceNum: Int,
        staffNotes: List<NoteEvent>,
        mStart: Double,
        measureDivisions: Int,
        divisions: Int,
        stepNames: Array<String>,
        alters: IntArray
    ) {
        if (staffNotes.isEmpty()) {
            sb.appendLine("      <note><rest measure=\"yes\"/><duration>$measureDivisions</duration><voice>$voiceNum</voice><staff>$staffNum</staff></note>")
            return
        }
        val grouped = staffNotes
            .groupBy { ((it.startBeat - mStart).coerceAtLeast(0.0) * divisions).roundToInt().coerceIn(0, measureDivisions - 1) }
            .toSortedMap()

        var cursor = 0
        for ((onsetDiv, group) in grouped) {
            if (onsetDiv > cursor) {
                emitRest(sb, onsetDiv - cursor, divisions, voiceNum, staffNum)
                cursor = onsetDiv
            }
            val remainingInMeasure = (measureDivisions - cursor).coerceAtLeast(1)
            val primaryDur = (group.maxOf { it.durationBeats } * divisions)
                .roundToInt()
                .coerceIn(1, remainingInMeasure)
            group.sortedBy { it.pitchMidi }.forEachIndexed { idx, n ->
                val semi = ((n.pitchMidi % 12) + 12) % 12
                val octave = (n.pitchMidi / 12) - 1
                val alter = alters[semi]
                val noteDur = (n.durationBeats * divisions).roundToInt().coerceIn(1, remainingInMeasure)
                val (type, dotted) = durationToXmlType(noteDur, divisions)
                sb.appendLine("      <note>")
                if (idx > 0) sb.appendLine("        <chord/>")
                sb.appendLine("        <pitch><step>${stepNames[semi]}</step>${if (alter != 0) "<alter>$alter</alter>" else ""}<octave>$octave</octave></pitch>")
                sb.appendLine("        <duration>${if (idx == 0) primaryDur else noteDur}</duration>")
                sb.appendLine("        <voice>$voiceNum</voice>")
                sb.appendLine("        <type>$type</type>")
                if (dotted) sb.appendLine("        <dot/>")
                sb.appendLine("        <staff>$staffNum</staff>")
                sb.appendLine("      </note>")
            }
            cursor += primaryDur
            if (cursor >= measureDivisions) break
        }
        if (cursor < measureDivisions) {
            emitRest(sb, measureDivisions - cursor, divisions, voiceNum, staffNum)
        }
    }

    private fun emitRest(sb: StringBuilder, dur: Int, divisions: Int, voiceNum: Int, staffNum: Int) {
        val (type, dotted) = durationToXmlType(dur, divisions)
        sb.appendLine("      <note><rest/><duration>$dur</duration><voice>$voiceNum</voice><type>$type</type>${if (dotted) "<dot/>" else ""}<staff>$staffNum</staff></note>")
    }

    private fun durationToXmlType(durDiv: Int, divisions: Int): Pair<String, Boolean> {
        val beats = durDiv.toDouble() / divisions.toDouble()
        return when {
            beats >= 3.5 -> "whole" to false
            beats >= 2.75 -> "half" to true
            beats >= 1.85 -> "half" to false
            beats >= 1.35 -> "quarter" to true
            beats >= 0.85 -> "quarter" to false
            beats >= 0.68 -> "eighth" to true
            beats >= 0.4 -> "eighth" to false
            else -> "16th" to false
        }
    }
}
