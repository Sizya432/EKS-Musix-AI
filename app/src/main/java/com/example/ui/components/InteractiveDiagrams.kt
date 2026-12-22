package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.PianoSynthEngine
import com.example.data.DiagramType
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.StudioTeal
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AcademyIllustration(
    type: DiagramType,
    highlightKey: String,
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
            DiagramType.CIRCLE_OF_FIFTHS -> "Interactive Circle of Fifths • Key: $highlightKey"
            DiagramType.KEYBOARD_CHORDS -> "Chord Voicing Diagram • Tap to Preview"
            DiagramType.RHYTHM_GRID -> "Polyrhythm & Subdivision Matrix (12/8 & 5/4)"
            DiagramType.GUITAR_FRETBOARD -> "CAGED Guitar Fretboard Map • $highlightKey"
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = ChampagneGold,
            modifier = Modifier
                .align(Alignment.Start)
                .padding(bottom = 8.dp)
        )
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
    val minorKeys = listOf("Am", "Em", "Bm", "F♯m", "C♯m", "G♯m", "E♭m", "B♭m", "Fm", "Cm", "Gm", "Dm")

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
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
            majPaint.color = if (isHi) android.graphics.Color.rgb(246, 212, 131) else android.graphics.Color.rgb(245, 241, 230)
            nc.drawText(majorKeys[i], mx, my + 8f, majPaint)

            val nx = cx + (innerR * 0.77f) * cos(angle).toFloat()
            val ny = cy + (innerR * 0.77f) * sin(angle).toFloat()
            minPaint.color = android.graphics.Color.rgb(45, 212, 191)
            nc.drawText(minorKeys[i], nx, ny + 6f, minPaint)
        }
        majPaint.textSize = 17f
        majPaint.color = android.graphics.Color.rgb(229, 185, 92)
        nc.drawText("5THS", cx, cy + 6f, majPaint)
    }
}

@Composable
private fun ChordKeyboardDiagram() {
    val whiteNames = listOf("C4" to 60, "D4" to 62, "E4" to 64, "F4" to 65, "G4" to 67, "A4" to 69, "B4" to 71, "C5" to 72)
    val highlighted = setOf(60, 64, 67, 71) // Cmaj7 voicing
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        whiteNames.forEach { (name, midi) ->
            val active = midi in highlighted
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(90.dp)
                    .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                    .background(if (active) ChampagneGoldBright else Color(0xFFF6F3EB))
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                    .clickable { PianoSynthEngine.playKey(midi) },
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
}

@Composable
private fun RhythmGridDiagram() {
    val lanes = listOf(
        "Kick" to listOf(1, 0, 0, 0, 0, 0, 1, 0, 0, 1, 0, 0),
        "Rim/Clave" to listOf(1, 0, 0, 1, 0, 0, 1, 0, 1, 0, 0, 0),
        "Shaker" to listOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1)
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        lanes.forEachIndexed { laneIdx, (label, pattern) ->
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
                    pattern.forEachIndexed { idx, hit ->
                        val color = when {
                            hit == 0 -> ObsidianSurfaceHigh
                            laneIdx == 0 -> ChampagneGold
                            laneIdx == 1 -> StudioTeal
                            else -> Color(0xFF5D769E)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(22.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(color)
                                .border(
                                    width = if (idx % 3 == 0) 1.dp else 0.dp,
                                    color = ChampagneGold.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(4.dp)
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GuitarFretboardDiagram() {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(126.dp)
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
        // Sample G-Major / Pentatonic dots
        val dots = listOf(0 to 3, 1 to 2, 2 to 0, 3 to 0, 4 to 3, 5 to 3, 2 to 2, 3 to 2, 4 to 1)
        dots.forEachIndexed { idx, (str, fret) ->
            val dx = if (fret == 0) padX - 10f else padX + (fret - 0.5f) * fretW
            val dy = padY + str * strH
            drawCircle(
                color = if (idx < 6) ChampagneGold else StudioTeal,
                radius = 9f,
                center = Offset(dx, dy)
            )
        }
    }
}
