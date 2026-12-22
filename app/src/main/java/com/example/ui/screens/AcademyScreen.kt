package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.audio.LessonVideoExporter
import com.example.data.AcademyCatalog
import com.example.data.AcademyLesson
import com.example.data.LocalizedStrings
import com.example.data.QuizQuestion
import com.example.ui.EksViewModel
import com.example.ui.components.AcademyIllustration
import com.example.ui.components.EarTrainingLabView
import com.example.ui.components.ExportActionTile
import com.example.ui.components.FullSheetMusicDialog
import com.example.ui.components.HarmonyCircleLabView
import com.example.ui.components.MetronomeStudioView
import com.example.ui.components.ReharmonizationLabView
import com.example.ui.components.SheetMusicPreviewCard
import com.example.ui.components.StudyMaterialsVaultView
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

private enum class AcademyHubTab(val label: String) {
    COURSES("Courses"),
    STUDY("Study"),
    REHARM("Reharm"),
    EAR_LAB("Ear Lab"),
    METRONOME("Metronome"),
    HARMONY("Harmony")
}

@Composable
fun AcademyScreen(
    viewModel: EksViewModel,
    strings: LocalizedStrings
) {
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val activeRecord by viewModel.activeTranscription.collectAsStateWithLifecycle()
    val completedIds = profile?.completedLessonIds?.toSet() ?: emptySet()
    val completedCourseCount = remember(completedIds) {
        AcademyCatalog.courses.count { it.id in completedIds }
    }

    var activeHubTab by remember { mutableStateOf(AcademyHubTab.COURSES) }
    var selectedGenre by remember { mutableStateOf("All") }
    var selectedInstrument by remember { mutableStateOf("All") }
    var selectedLevel by remember { mutableStateOf("All") }
    var openedLesson by remember { mutableStateOf<AcademyLesson?>(null) }

    val lesson = openedLesson
    if (lesson != null) {
        BackHandler {
            viewModel.stopPlayback()
            viewModel.clearGeneratedQuiz()
            openedLesson = null
        }
        LessonDetailView(
            lesson = lesson,
            isCompleted = lesson.id in completedIds,
            viewModel = viewModel,
            strings = strings,
            onBack = {
                viewModel.stopPlayback()
                viewModel.clearGeneratedQuiz()
                openedLesson = null
            }
        )
        return
    }

    val filtered = remember(selectedGenre, selectedInstrument, selectedLevel) {
        AcademyCatalog.courses.filter { c ->
            (selectedGenre == "All" || c.genre == selectedGenre) &&
                (selectedInstrument == "All" || c.instrument == selectedInstrument) &&
                (selectedLevel == "All" || c.level == selectedLevel)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_academy_classical),
                    contentDescription = "EKS Music Conservatory Academy",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(ObsidianVoid.copy(alpha = 0.90f), ObsidianVoid.copy(alpha = 0.35f))
                            )
                        )
                        .padding(16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = strings.academyTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampagneGoldBright
                        )
                        Text(
                            text = strings.academySubtitle,
                            style = MaterialTheme.typography.headlineLarge,
                            color = IvoryText
                        )
                        Text(
                            text = "$completedCourseCount/${AcademyCatalog.courses.size} • XP: ${profile?.quizScoreTotal ?: 0}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StudioTeal
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AcademyHubTab.entries.forEach { tab ->
                    val icon = when (tab) {
                        AcademyHubTab.COURSES -> Icons.Filled.LibraryMusic
                        AcademyHubTab.STUDY -> Icons.Filled.MenuBook
                        AcademyHubTab.REHARM -> Icons.Filled.AutoAwesome
                        AcademyHubTab.EAR_LAB -> Icons.Filled.Hearing
                        AcademyHubTab.METRONOME -> Icons.Filled.Timer
                        AcademyHubTab.HARMONY -> Icons.Filled.GraphicEq
                    }
                    val tabText = when (tab) {
                        AcademyHubTab.COURSES -> strings.tabCourses
                        AcademyHubTab.STUDY -> "Study"
                        AcademyHubTab.REHARM -> "Reharm"
                        AcademyHubTab.EAR_LAB -> strings.tabEarLab
                        AcademyHubTab.METRONOME -> strings.tabMetronome
                        AcademyHubTab.HARMONY -> strings.tabHarmony
                    }
                    FilterChip(
                        selected = activeHubTab == tab,
                        onClick = { activeHubTab = tab },
                        leadingIcon = {
                            Icon(
                                icon,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = {
                            Text(
                                tabText,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (activeHubTab == tab) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChampagneGold.copy(alpha = 0.24f),
                            selectedLabelColor = ChampagneGoldBright,
                            selectedLeadingIconColor = ChampagneGoldBright
                        ),
                        modifier = Modifier.testTag("academy_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }

        when (activeHubTab) {
            AcademyHubTab.STUDY -> {
                item {
                    StudyMaterialsVaultView()
                }
            }

            AcademyHubTab.REHARM -> {
                item {
                    ReharmonizationLabView(activeRecord = activeRecord)
                }
            }

            AcademyHubTab.EAR_LAB -> {
                item {
                    EarTrainingLabView(onEarnXp = { xp -> viewModel.awardEarLabXp(xp) })
                }
            }

            AcademyHubTab.METRONOME -> {
                item {
                    MetronomeStudioView()
                }
            }

            AcademyHubTab.HARMONY -> {
                item {
                    HarmonyCircleLabView()
                }
            }

            AcademyHubTab.COURSES -> {
                item {
                    Text(strings.genreTrack, style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AcademyCatalog.allGenres.forEach { g ->
                            FilterChip(
                                selected = selectedGenre == g,
                                onClick = { selectedGenre = g },
                                label = { Text(if (g == "All") strings.allLabel else g, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ChampagneGold.copy(alpha = 0.22f),
                                    selectedLabelColor = ChampagneGoldBright
                                )
                            )
                        }
                    }
                }

                item {
                    Text(strings.instrumentTrack, style = MaterialTheme.typography.labelMedium, color = StudioTeal)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AcademyCatalog.allInstruments.forEach { inst ->
                            FilterChip(
                                selected = selectedInstrument == inst,
                                onClick = { selectedInstrument = inst },
                                label = { Text(if (inst == "All") strings.allLabel else inst, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = StudioTeal.copy(alpha = 0.22f),
                                    selectedLabelColor = StudioTeal
                                )
                            )
                        }
                    }
                }

                item {
                    Text("Level Track", style = MaterialTheme.typography.labelMedium, color = EmeraldLive)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AcademyCatalog.allLevels.forEach { lvl ->
                            FilterChip(
                                selected = selectedLevel == lvl,
                                onClick = { selectedLevel = lvl },
                                label = { Text(if (lvl == "All") strings.allLabel else lvl, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldLive.copy(alpha = 0.22f),
                                    selectedLabelColor = EmeraldLive
                                ),
                                modifier = Modifier.testTag("academy_level_${lvl.lowercase()}")
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(ObsidianSurface)
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Filled.School, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(34.dp))
                            Spacer(Modifier.height(6.dp))
                            Text(strings.noCoursesMatch, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { course ->
                        val done = course.id in completedIds
                        CourseCard(
                            lesson = course,
                            completed = done,
                            onClick = { openedLesson = course }
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun CourseCard(
    lesson: AcademyLesson,
    completed: Boolean,
    onClick: () -> Unit
) {
    val isModern = lesson.genre !in listOf("Classical", "Film Scoring")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianSurface)
            .border(1.dp, if (completed) EmeraldLive.copy(alpha = 0.5f) else ObsidianBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(12.dp)
            .testTag("course_card_${lesson.id}"),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(RoundedCornerShape(12.dp))
        ) {
            Image(
                painter = painterResource(
                    id = if (isModern) R.drawable.img_academy_modern else R.drawable.img_academy_classical
                ),
                contentDescription = lesson.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .background(ObsidianVoid.copy(alpha = 0.85f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(lesson.timeSignature, style = MaterialTheme.typography.labelMedium, color = ChampagneGoldBright, fontSize = 9.sp)
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "${lesson.genre.uppercase()} • ${lesson.instrument.uppercase()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = StudioTeal,
                    fontSize = 9.sp,
                    maxLines = 1
                )
                if (completed) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = "Completed", tint = EmeraldLive, modifier = Modifier.size(14.dp))
                }
            }
            Text(lesson.title, style = MaterialTheme.typography.titleMedium, color = IvoryText, maxLines = 2)
            Text(lesson.summary, style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted, maxLines = 2)
            Text(
                text = "${lesson.level} • ${lesson.durationMinutes} min • Key ${lesson.keySignature} • Video + PDF + Quiz",
                style = MaterialTheme.typography.labelSmall,
                color = ChampagneGold
            )
        }
    }
}

@Composable
private fun LessonDetailView(
    lesson: AcademyLesson,
    isCompleted: Boolean,
    viewModel: EksViewModel,
    strings: LocalizedStrings,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val access by viewModel.accessStatus.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val playheadBeat by viewModel.playheadBeat.collectAsStateWithLifecycle()
    val tutorAnswer by viewModel.tutorAnswer.collectAsStateWithLifecycle()
    val tutorLoading by viewModel.tutorLoading.collectAsStateWithLifecycle()
    val aiQuiz by viewModel.generatedQuiz.collectAsStateWithLifecycle()
    val quizGenerating by viewModel.quizGenerating.collectAsStateWithLifecycle()

    var tutorialActive by remember { mutableStateOf(false) }
    var activeStepIndex by remember { mutableIntStateOf(0) }
    var tutorQuestion by remember { mutableStateOf("") }
    var quizMode by remember { mutableStateOf(false) }
    var speedFactor by remember { mutableFloatStateOf(1.0f) }
    var selectedVideoSec by remember { mutableIntStateOf(120) }
    var showFullLessonSheet by remember { mutableStateOf(false) }
    val normalStudyBpm = remember(lesson) { LessonVideoExporter.normalStudyBpmFor(lesson) }
    val effectiveBpm = (lesson.tempoBpm * speedFactor).toInt().coerceIn(40, 220)

    val totalDemoBeats = remember(lesson.demoNotes) {
        lesson.demoNotes.maxOfOrNull { it.startBeat + it.durationBeats }?.coerceAtLeast(1.0) ?: 1.0
    }

    LaunchedEffect(isPlaying, playheadBeat) {
        if (isPlaying) {
            tutorialActive = true
            val ratio = (playheadBeat / totalDemoBeats).coerceIn(0.0, 0.999)
            val syncedStep = (ratio * lesson.videoSteps.size).toInt()
                .coerceIn(0, (lesson.videoSteps.size - 1).coerceAtLeast(0))
            activeStepIndex = syncedStep
        } else if (tutorialActive) {
            tutorialActive = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("lesson_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to courses", tint = IvoryText)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("${lesson.genre} • ${lesson.instrument}", style = MaterialTheme.typography.labelMedium, color = StudioTeal)
                Text(lesson.title, style = MaterialTheme.typography.headlineMedium, color = IvoryText)
            }
        }

        // Animated Interactive Video Tutorial Stage
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF1A2236), ObsidianVoid)))
                .border(1.dp, ChampagneGold.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.masteryVideoTitle, style = MaterialTheme.typography.labelMedium, color = ChampagneGoldBright)
                Text("${activeStepIndex + 1}/${lesson.videoSteps.size}", style = MaterialTheme.typography.labelMedium, color = StudioTeal)
            }
            LinearProgressIndicator(
                progress = { (activeStepIndex + 1).toFloat() / lesson.videoSteps.size.coerceAtLeast(1) },
                color = ChampagneGold,
                trackColor = ObsidianSurfaceHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
            Text(
                text = lesson.videoSteps.getOrElse(activeStepIndex) { lesson.summary },
                style = MaterialTheme.typography.titleLarge,
                color = IvoryText
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        viewModel.togglePlayback(lesson.demoNotes, effectiveBpm)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp).testTag("play_lesson_tutorial_button")
                ) {
                    Icon(if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (isPlaying) strings.stop else strings.playTutorialAudio)
                }
                OutlinedButton(
                    onClick = { activeStepIndex = (activeStepIndex + 1) % lesson.videoSteps.size },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(strings.nextStep, color = IvoryText)
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Filled.Speed, contentDescription = strings.speedLabel, tint = StudioTeal, modifier = Modifier.size(16.dp))
                Text("${strings.speedLabel} • $effectiveBpm BPM", style = MaterialTheme.typography.labelSmall, color = ParchmentMuted)
                listOf(0.5f, 0.75f, 1.0f, 1.25f).forEach { factor ->
                    val label = when (factor) {
                        0.5f -> "0.5×"
                        0.75f -> "0.75×"
                        1.0f -> "1.0×"
                        else -> "1.25×"
                    }
                    FilterChip(
                        selected = speedFactor == factor,
                        onClick = { speedFactor = factor },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StudioTeal.copy(alpha = 0.24f),
                            selectedLabelColor = StudioTeal
                        ),
                        modifier = Modifier.testTag("lesson_speed_${label.replace(".", "_").replace("×", "x")}")
                    )
                }
            }
        }

        // Theory & Practical Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(ObsidianSurface)
                .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(strings.theoryDeepDive, style = MaterialTheme.typography.titleLarge, color = ChampagneGoldBright)
            Text(lesson.theoryDeepDive, style = MaterialTheme.typography.bodyLarge, color = IvoryText)
            Text(strings.practicalExercise, style = MaterialTheme.typography.titleMedium, color = StudioTeal)
            Text(lesson.practicalExercise, style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
        }

        // Interactive Playable Illustration Diagram
        AcademyIllustration(
            type = lesson.diagramType,
            highlightKey = lesson.keySignature,
            demoNotes = lesson.demoNotes,
            tempoBpm = effectiveBpm
        )

        // Engraved Live Lesson Sheet Music
        SheetMusicPreviewCard(
            title = lesson.title,
            keySignature = lesson.keySignature,
            timeSignature = lesson.timeSignature,
            tempoBpm = effectiveBpm,
            chords = lesson.chords,
            notes = lesson.demoNotes,
            playheadBeat = playheadBeat,
            isPlaying = isPlaying,
            onPlayToggle = { viewModel.togglePlayback(lesson.demoNotes, effectiveBpm) },
            onSeekToBeat = { beat -> viewModel.seekPlaybackToBeat(beat, lesson.demoNotes, effectiveBpm) },
            onOpenFullSheet = { showFullLessonSheet = true }
        )

        // Downloadable Lesson Media (Video MP4 up to 5 min @ normal speed + sound, Music Sheet PDF, MIDI)
        val locked = !access.hasFullAccess
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Video Length:", style = MaterialTheme.typography.labelSmall, color = ParchmentMuted)
                listOf(60 to "1 min", 120 to "2 min", 180 to "3 min", 300 to "5 min").forEach { (sec, label) ->
                    FilterChip(
                        selected = selectedVideoSec == sec,
                        onClick = { selectedVideoSec = sec },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StudioTeal.copy(alpha = 0.24f),
                            selectedLabelColor = StudioTeal
                        ),
                        modifier = Modifier.testTag("lesson_video_len_$sec")
                    )
                }
            }
            ExportActionTile(
                title = "${strings.downloadLessonVideo} (${selectedVideoSec / 60} min)",
                subtitle = "Normal speed • $normalStudyBpm BPM • EKS logo + piano sound • Movies/EKS Music",
                icon = Icons.Filled.VideoFile,
                locked = locked,
                accent = StudioTeal,
                onClick = { viewModel.exportLessonVideo(context, lesson, selectedVideoSec) },
                testTag = "download_lesson_video_button"
            )
            ExportActionTile(
                title = strings.downloadSheetPdf,
                subtitle = "${strings.downloadSheetPdfSub} (${lesson.timeSignature})",
                icon = Icons.Filled.PictureAsPdf,
                locked = locked,
                accent = ChampagneGold,
                onClick = {
                    viewModel.exportSheetPdf(
                        context = context,
                        title = lesson.title,
                        subtitle = "${lesson.genre} • ${lesson.instrument}",
                        keySig = lesson.keySignature,
                        timeSig = lesson.timeSignature,
                        bpm = lesson.tempoBpm,
                        chords = lesson.chords,
                        notes = lesson.demoNotes
                    )
                },
                testTag = "download_lesson_pdf_button"
            )
            ExportActionTile(
                title = strings.downloadMidi,
                subtitle = "${strings.downloadMidiSub} (${lesson.tempoBpm} BPM)",
                icon = Icons.Filled.MusicNote,
                locked = locked,
                accent = EmeraldLive,
                onClick = {
                    viewModel.exportMidi(
                        context = context,
                        notes = lesson.demoNotes,
                        bpm = lesson.tempoBpm,
                        timeSig = lesson.timeSignature,
                        title = lesson.title
                    )
                },
                testTag = "download_lesson_midi_button"
            )
        }

        // Quiz Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(ObsidianSurfaceHigh)
                .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Quiz, contentDescription = null, tint = ChampagneGoldBright)
                    Text(strings.masteryQuiz, style = MaterialTheme.typography.titleLarge, color = IvoryText)
                }
                if (isCompleted) {
                    Text(strings.passedLabel, style = MaterialTheme.typography.labelMedium, color = EmeraldLive)
                }
            }
            if (!quizMode) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { quizMode = true },
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                        modifier = Modifier.height(48.dp).testTag("start_lesson_quiz_button")
                    ) {
                        Text(strings.startQuiz)
                    }
                    OutlinedButton(
                        onClick = {
                            viewModel.generateAiQuiz(lesson)
                            quizMode = true
                        },
                        enabled = !quizGenerating,
                        modifier = Modifier.height(48.dp).testTag("generate_ai_quiz_button")
                    ) {
                        if (quizGenerating) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                        else Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = StudioTeal, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.aiBonusQuiz, color = StudioTeal)
                    }
                }
            } else {
                val activeQuestions = aiQuiz ?: lesson.quiz
                InteractiveQuizBlock(
                    questions = activeQuestions,
                    strings = strings,
                    onComplete = { score ->
                        viewModel.recordQuizCompletion(lesson.id, score * 50L)
                        quizMode = false
                    }
                )
            }
        }

        // AI Professor Tutor
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(ObsidianSurface)
                .border(1.dp, StudioTeal.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(strings.askAiTutor, style = MaterialTheme.typography.titleLarge, color = StudioTeal)
            OutlinedTextField(
                value = tutorQuestion,
                onValueChange = { tutorQuestion = it },
                placeholder = { Text(strings.tutorHint) },
                modifier = Modifier.fillMaxWidth().testTag("ai_tutor_input")
            )
            Button(
                onClick = {
                    if (tutorQuestion.isNotBlank()) viewModel.askAiTutor(tutorQuestion, lesson)
                },
                enabled = !tutorLoading && tutorQuestion.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = StudioTeal, contentColor = ObsidianVoid),
                modifier = Modifier.height(48.dp).testTag("ask_ai_tutor_button")
            ) {
                if (tutorLoading) CircularProgressIndicator(Modifier.size(18.dp), color = ObsidianVoid, strokeWidth = 2.dp)
                else Text(strings.askProfessorBtn)
            }
            tutorAnswer?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
            }
        }

        Spacer(Modifier.height(24.dp))
    }

    if (showFullLessonSheet) {
        FullSheetMusicDialog(
            title = lesson.title,
            keySignature = lesson.keySignature,
            timeSignature = lesson.timeSignature,
            tempoBpm = effectiveBpm,
            chords = lesson.chords,
            notes = lesson.demoNotes,
            playheadBeat = playheadBeat,
            isPlaying = isPlaying,
            onPlayToggle = { viewModel.togglePlayback(lesson.demoNotes, effectiveBpm) },
            onSeekToBeat = { beat -> viewModel.seekPlaybackToBeat(beat, lesson.demoNotes, effectiveBpm) },
            onExportPdf = {
                viewModel.exportSheetPdf(
                    context = context,
                    title = lesson.title,
                    subtitle = "${lesson.genre} • ${lesson.instrument}",
                    keySig = lesson.keySignature,
                    timeSig = lesson.timeSignature,
                    bpm = lesson.tempoBpm,
                    chords = lesson.chords,
                    notes = lesson.demoNotes
                )
            },
            onExportMusicXml = {
                viewModel.exportMusicXml(
                    context = context,
                    title = lesson.title,
                    keySig = lesson.keySignature,
                    timeSig = lesson.timeSignature,
                    bpm = lesson.tempoBpm,
                    notes = lesson.demoNotes
                )
            },
            onDismiss = { showFullLessonSheet = false }
        )
    }
}

@Composable
private fun InteractiveQuizBlock(
    questions: List<QuizQuestion>,
    strings: LocalizedStrings,
    onComplete: (Int) -> Unit
) {
    var index by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(-1) }
    var revealed by remember { mutableStateOf(false) }
    var correctCount by remember { mutableIntStateOf(0) }

    val q = questions.getOrNull(index) ?: return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("${index + 1} / ${questions.size}", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
        Text(q.question, style = MaterialTheme.typography.titleMedium, color = IvoryText)
        q.options.forEachIndexed { i, opt ->
            val bg = when {
                !revealed && selected == i -> ChampagneGold.copy(alpha = 0.22f)
                revealed && i == q.correctIndex -> EmeraldLive.copy(alpha = 0.24f)
                revealed && selected == i && i != q.correctIndex -> CrimsonAlert.copy(alpha = 0.24f)
                else -> ObsidianSurface
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg)
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(10.dp))
                    .clickable(enabled = !revealed) { selected = i }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(opt, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
            }
        }
        if (revealed) {
            Text(q.explanation, style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
        }
        Button(
            onClick = {
                if (!revealed) {
                    if (selected == q.correctIndex) correctCount++
                    revealed = true
                } else {
                    if (index + 1 < questions.size) {
                        index++
                        selected = -1
                        revealed = false
                    } else {
                        onComplete(correctCount)
                    }
                }
            },
            enabled = selected >= 0 || revealed,
            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
            modifier = Modifier.height(48.dp)
        ) {
            Text(
                when {
                    !revealed -> strings.checkAnswer
                    index + 1 < questions.size -> strings.nextQuestion
                    else -> "${strings.finishQuiz} ($correctCount/${questions.size})"
                }
            )
        }
    }
}
