package com.example.audio

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.data.NoteEvent
import com.example.data.parseTimeSignature
import java.io.ByteArrayOutputStream
import kotlin.math.ceil
import kotlin.math.max

/**
 * Generates publication-grade Concert Engraving Standard music sheets (PDF & MusicXML)
 * with Grand Staff, clefs, key signatures, automatic time signatures, ledger lines, stems, and beams.
 */
object SheetMusicExporter {

    private val DIATONIC_STEP = intArrayOf(0, 0, 1, 1, 2, 3, 3, 4, 4, 5, 5, 6)
    private val IS_SHARP = booleanArrayOf(false, true, false, true, false, false, true, false, true, false, true, false)

    private fun midiToDiatonic(midi: Int): Int {
        val octave = (midi / 12) - 1
        val semitone = ((midi % 12) + 12) % 12
        return octave * 7 + DIATONIC_STEP[semitone]
    }

    private fun keyFifths(keySig: String): Int {
        val k = keySig.lowercase()
        return when {
            k.startsWith("c#") -> 7
            k.startsWith("f#") -> 6
            k.startsWith("b major") || k.startsWith("g# m") -> 5
            k.startsWith("e major") || k.startsWith("c# m") -> 4
            k.startsWith("a major") || k.startsWith("f# m") -> 3
            k.startsWith("d major") || k.startsWith("b m") -> 2
            k.startsWith("g major") || k.startsWith("e m") -> 1
            k.startsWith("f major") || k.startsWith("d m") -> -1
            k.startsWith("bb") || k.startsWith("g m") -> -2
            k.startsWith("eb") || k.startsWith("c m") -> -3
            k.startsWith("ab") || k.startsWith("f m") -> -4
            k.startsWith("db") || k.startsWith("bb m") -> -5
            k.startsWith("gb") || k.startsWith("eb m") -> -6
            else -> 0
        }
    }

    fun exportPdfBytes(
        title: String,
        subtitle: String,
        keySignature: String,
        timeSignature: String,
        tempoBpm: Int,
        chords: List<String>,
        notes: List<NoteEvent>
    ): ByteArray {
        val pageWidth = 595 // A4 points
        val pageHeight = 842
        val pdf = PdfDocument()
        val (tsNum, tsDen) = parseTimeSignature(timeSignature)
        val beatsPerMeasure = tsNum.toDouble() * (4.0 / tsDen.toDouble())
        val maxBeat = notes.maxOfOrNull { it.startBeat + it.durationBeats } ?: (beatsPerMeasure * 4)
        val totalMeasures = max(4, ceil(maxBeat / beatsPerMeasure).toInt())
        val measuresPerSystem = 4
        val systemsPerPage = 4
        val totalSystems = ceil(totalMeasures.toDouble() / measuresPerSystem).toInt()
        val totalPages = max(1, ceil(totalSystems.toDouble() / systemsPerPage).toInt())

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(32, 34, 42)
            strokeWidth = 0.85f
            style = Paint.Style.STROKE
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
            textSize = 22f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(74, 78, 92)
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            textAlign = Paint.Align.CENTER
        }
        val textLeft = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(24, 26, 32)
            textSize = 10f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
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
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(110, 115, 130)
            textSize = 8f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        val fifths = keyFifths(keySignature)

        for (p in 0 until totalPages) {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, p + 1).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas
            canvas.drawColor(Color.rgb(253, 251, 245))

            val marginX = 44f
            val contentW = pageWidth - marginX * 2
            var topY = if (p == 0) {
                canvas.drawText(title, pageWidth / 2f, 54f, titlePaint)
                canvas.drawText(subtitle, pageWidth / 2f, 72f, subPaint)
                canvas.drawText("♩ = $tempoBpm BPM  •  $keySignature  •  $timeSignature", marginX, 96f, textLeft)
                122f
            } else {
                canvas.drawText("$title — Page ${p + 1}", pageWidth / 2f, 40f, subPaint)
                68f
            }

            val staffSpace = 6.5f
            val trebleToBassGap = 44f
            val systemHeight = (staffSpace * 4) * 2 + trebleToBassGap
            val systemSpacing = 164f

            for (sIdx in 0 until systemsPerPage) {
                val globalSys = p * systemsPerPage + sIdx
                if (globalSys >= totalSystems) break
                val startMeasure = globalSys * measuresPerSystem
                val sysTop = topY + sIdx * systemSpacing
                val bassTop = sysTop + staffSpace * 4 + trebleToBassGap

                // Draw 5 lines for treble & bass staves
                for (l in 0..4) {
                    val yt = sysTop + l * staffSpace
                    val yb = bassTop + l * staffSpace
                    canvas.drawLine(marginX, yt, marginX + contentW, yt, linePaint)
                    canvas.drawLine(marginX, yb, marginX + contentW, yb, linePaint)
                }

                // Grand staff brace bar
                canvas.drawLine(marginX, sysTop, marginX, bassTop + staffSpace * 4, barPaint)
                drawBrace(canvas, marginX - 5f, sysTop, bassTop + staffSpace * 4, barPaint)

                // Clefs
                canvas.drawText("𝄞", marginX + 6f, sysTop + staffSpace * 3.85f, clefPaint)
                clefPaint.textSize = 25f
                canvas.drawText("𝄢", marginX + 7f, bassTop + staffSpace * 2.95f, clefPaint)
                clefPaint.textSize = 31f

                // Key signature accidentals
                val accXStart = marginX + 28f
                val sharpTreblePos = intArrayOf(0, 3, -1, 2, 5, 1, 4) // F5,C5,G5,D5,A4,E5,B4
                val flatTreblePos = intArrayOf(4, 1, 5, 2, 6, 3, 7)
                val accPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(20, 22, 28)
                    textSize = 11.5f
                    typeface = Typeface.SERIF
                }
                val accCount = kotlin.math.abs(fifths).coerceAtMost(6)
                for (k in 0 until accCount) {
                    val sym = if (fifths > 0) "♯" else "♭"
                    val posT = if (fifths > 0) sharpTreblePos[k] else flatTreblePos[k]
                    val ax = accXStart + k * 6.5f
                    canvas.drawText(sym, ax, sysTop + posT * (staffSpace / 2f) + 3.5f, accPaint)
                    canvas.drawText(sym, ax, bassTop + (posT + 2) * (staffSpace / 2f) + 3.5f, accPaint)
                }

                val sigX = accXStart + accCount * 6.5f + 13f
                // Automatic Time Signature on both staves
                canvas.drawText(tsNum.toString(), sigX, sysTop + staffSpace * 1.95f, timeSigPaint)
                canvas.drawText(tsDen.toString(), sigX, sysTop + staffSpace * 3.95f, timeSigPaint)
                canvas.drawText(tsNum.toString(), sigX, bassTop + staffSpace * 1.95f, timeSigPaint)
                canvas.drawText(tsDen.toString(), sigX, bassTop + staffSpace * 3.95f, timeSigPaint)

                val notesStartX = sigX + 18f
                val usableW = (marginX + contentW) - notesStartX
                val measureW = usableW / measuresPerSystem

                for (mLocal in 0 until measuresPerSystem) {
                    val mIndex = startMeasure + mLocal
                    if (mIndex >= totalMeasures) break
                    val mx = notesStartX + mLocal * measureW
                    val mEndX = mx + measureW

                    // Measure number & chord symbol
                    val mNumPaint = Paint(subPaint).apply {
                        textSize = 8f
                        textAlign = Paint.Align.LEFT
                        typeface = Typeface.SANS_SERIF
                    }
                    canvas.drawText("${mIndex + 1}", mx + 2f, sysTop - 16f, mNumPaint)
                    val chord = chords.getOrNull(mIndex % max(1, chords.size))
                    if (!chord.isNullOrBlank()) {
                        canvas.drawText(chord, mx + 6f, sysTop - 6f, chordPaint)
                    }

                    // Measure barlines
                    val isFinal = (mIndex == totalMeasures - 1)
                    if (isFinal) {
                        canvas.drawLine(mEndX - 3f, sysTop, mEndX - 3f, bassTop + staffSpace * 4, linePaint)
                        val thick = Paint(barPaint).apply { strokeWidth = 2.6f }
                        canvas.drawLine(mEndX, sysTop, mEndX, bassTop + staffSpace * 4, thick)
                    } else {
                        canvas.drawLine(mEndX, sysTop, mEndX, bassTop + staffSpace * 4, linePaint)
                    }

                    val mStartBeat = mIndex * beatsPerMeasure
                    val mEndBeat = mStartBeat + beatsPerMeasure
                    val mNotes = notes.filter { it.startBeat >= mStartBeat && it.startBeat < mEndBeat }

                    val eighthRh = mutableListOf<Pair<Float, Float>>()
                    for (note in mNotes) {
                        val rel = ((note.startBeat - mStartBeat) / beatsPerMeasure).toFloat().coerceIn(0f, 0.92f)
                        val nx = mx + 12f + rel * (measureW - 22f)
                        val isTreble = note.pitchMidi >= 58 || note.hand == "RH"
                        val diatonic = midiToDiatonic(note.pitchMidi)
                        // E4 = step 30 (bottom treble line), G2 = step 18 (bottom bass line)
                        val baseStep = if (isTreble) 30 else 18
                        val staffBottomY = (if (isTreble) sysTop else bassTop) + staffSpace * 4f
                        val stepsAbove = diatonic - baseStep
                        val ny = staffBottomY - stepsAbove * (staffSpace / 2f)

                        // Ledger lines
                        drawLedgerLines(canvas, nx, ny, if (isTreble) sysTop else bassTop, staffSpace, linePaint)

                        // Accidental if sharp not already implied
                        if (IS_SHARP[((note.pitchMidi % 12) + 12) % 12] && fifths == 0) {
                            canvas.drawText("♯", nx - 9.5f, ny + 3.5f, accPaint)
                        }

                        // Notehead
                        val oval = RectF(nx - 4.1f, ny - 2.9f, nx + 4.1f, ny + 2.9f)
                        val isHollow = note.durationBeats >= 1.9
                        canvas.save()
                        canvas.rotate(-18f, nx, ny)
                        if (isHollow) canvas.drawOval(oval, hollowNotePaint)
                        else canvas.drawOval(oval, notePaint)
                        canvas.restore()

                        // Stem (omit for whole notes)
                        if (note.durationBeats < 3.5) {
                            val stemUp = stepsAbove < 4
                            val stemLen = 21f
                            val stemX = if (stemUp) nx + 3.6f else nx - 3.6f
                            val stemEndY = if (stemUp) ny - stemLen else ny + stemLen
                            canvas.drawLine(stemX, ny, stemX, stemEndY, notePaint)
                            if (note.durationBeats <= 0.6) {
                                if (isTreble) eighthRh.add(stemX to stemEndY)
                                else {
                                    // Draw flag
                                    val dir = if (stemUp) 1f else -1f
                                    canvas.drawLine(stemX, stemEndY, stemX + 5.5f, stemEndY + 6f * dir, notePaint)
                                }
                            }
                        }
                    }

                    // Beam consecutive eighth notes cleanly
                    val beamPaint = Paint(notePaint).apply { strokeWidth = 2.6f }
                    var i = 0
                    while (i < eighthRh.size) {
                        if (i + 1 < eighthRh.size) {
                            val (x1, y1) = eighthRh[i]
                            val (x2, y2) = eighthRh[i + 1]
                            val by = minOf(y1, y2)
                            canvas.drawLine(x1, by, x2, by, beamPaint)
                            i += 2
                        } else {
                            val (x1, y1) = eighthRh[i]
                            canvas.drawLine(x1, y1, x1 + 5.5f, y1 + 6f, notePaint)
                            i += 1
                        }
                    }
                }
                if (systemHeight > 0f && globalSys == totalSystems - 1) {
                    // complete
                }
            }

            canvas.drawText(
                "EKS Music • Concert Engraving Edition • Page ${p + 1} of $totalPages",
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

    fun exportMusicXml(
        title: String,
        keySignature: String,
        timeSignature: String,
        tempoBpm: Int,
        notes: List<NoteEvent>
    ): ByteArray {
        val (tsNum, tsDen) = parseTimeSignature(timeSignature)
        val fifths = keyFifths(keySignature)
        val divisions = 4 // 16th-note resolution per quarter
        val stepNames = arrayOf("C", "C", "D", "D", "E", "F", "F", "G", "G", "A", "A", "B")
        val alters = intArrayOf(0, 1, 0, 1, 0, 0, 1, 0, 1, 0, 1, 0)
        val beatsPerMeasure = tsNum.toDouble() * (4.0 / tsDen.toDouble())
        val maxBeat = notes.maxOfOrNull { it.startBeat + it.durationBeats } ?: beatsPerMeasure
        val measures = max(1, ceil(maxBeat / beatsPerMeasure).toInt())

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
            val mNotes = notes.filter { it.startBeat >= mStart && it.startBeat < mEnd }
            if (mNotes.isEmpty()) {
                val dur = (beatsPerMeasure * divisions).toInt().coerceAtLeast(1)
                sb.appendLine("      <note><rest/><duration>$dur</duration><type>whole</type><staff>1</staff></note>")
            } else {
                for (n in mNotes) {
                    val semi = ((n.pitchMidi % 12) + 12) % 12
                    val octave = (n.pitchMidi / 12) - 1
                    val dur = (n.durationBeats * divisions).toInt().coerceAtLeast(1)
                    val type = when {
                        n.durationBeats >= 3.5 -> "whole"
                        n.durationBeats >= 1.8 -> "half"
                        n.durationBeats >= 0.85 -> "quarter"
                        else -> "eighth"
                    }
                    val staff = if (n.pitchMidi >= 58 || n.hand == "RH") 1 else 2
                    sb.appendLine("      <note>")
                    sb.appendLine("        <pitch><step>${stepNames[semi]}</step>${if (alters[semi] != 0) "<alter>1</alter>" else ""}<octave>$octave</octave></pitch>")
                    sb.appendLine("        <duration>$dur</duration><type>$type</type><staff>$staff</staff>")
                    sb.appendLine("      </note>")
                }
            }
            sb.appendLine("    </measure>")
        }
        sb.appendLine("  </part>")
        sb.appendLine("</score-partwise>")
        return sb.toString().toByteArray(Charsets.UTF_8)
    }
}
