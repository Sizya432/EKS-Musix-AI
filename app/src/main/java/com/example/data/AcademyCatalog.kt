package com.example.data

enum class DiagramType {
    CIRCLE_OF_FIFTHS,
    KEYBOARD_CHORDS,
    RHYTHM_GRID,
    GUITAR_FRETBOARD
}

data class AcademyLesson(
    val id: String,
    val title: String,
    val genre: String,
    val instrument: String,
    val level: String,
    val durationMinutes: Int,
    val keySignature: String,
    val timeSignature: String,
    val tempoBpm: Int,
    val summary: String,
    val theoryDeepDive: String,
    val practicalExercise: String,
    val videoSteps: List<String>,
    val diagramType: DiagramType,
    val chords: List<String>,
    val demoNotes: List<NoteEvent>,
    val quiz: List<QuizQuestion>
)

object AcademyCatalog {
    val allGenres = listOf(
        "All", "Classical", "Jazz", "Pop", "Rock", "Gospel", "Afrobeat",
        "Bongo Flava", "R&B / Soul", "Hip-Hop", "Electronic", "Latin", "Blues", "Film Scoring"
    )

    val allInstruments = listOf(
        "All", "Piano & Keys", "Guitar", "Bass", "Violin & Strings",
        "Drums & Rhythm", "Vocals", "Saxophone & Brass", "Woodwinds & Flute", "Production & DAW"
    )

    val allLevels = listOf("All", "Beginner", "Intermediate", "Advanced", "Master", "Conservatory")

    val courses: List<AcademyLesson> = listOf(
        AcademyLesson(
            id = "classical_harmony_01",
            title = "Grand Staff, Counterpoint & Voice Leading",
            genre = "Classical",
            instrument = "Piano & Keys",
            level = "Conservatory",
            durationMinutes = 48,
            keySignature = "C Major",
            timeSignature = "4/4",
            tempoBpm = 104,
            summary = "Master four-part SATB harmony, contrary motion, suspensions, and Bach-style tonal resolution with full sound demonstrations.",
            theoryDeepDive = """
                1. Independence of Voices
                Great tonal music breathes because every line—Soprano, Alto, Tenor, and Bass—reads like a singable melody. Always favor contrary motion between the outer voices (when bass steps up, soprano steps down) so neither line disappears inside the other.

                2. Tendency Tones & Resolutions
                In C Major, the leading tone (B) pulls upward a half-step to tonic (C), while the chordal seventh of G7 (F) pulls downward a half-step to the third of C (E). Leaving those tendency tones unresolved creates awkward harmonic gaps.

                3. Avoiding Parallel Fifths & Octaves
                Parallel perfect fifths and octaves fuse two independent voices into one acoustic beam. Swap one voice's direction, insert a passing tone, or use first/second inversions (I6, IV6, V6/5) to maintain transparent texture.

                4. Listening Cue
                Tap the Circle of Fifths diagram below to hear how tonic (C), subdominant (F), and dominant (G) sit immediately beside each other around the harmonic clock.
            """.trimIndent(),
            practicalExercise = "Play I – vi – IV – ii6 – V7 – I slowly in C, G, and F Major. Keep the soprano melody descending stepwise while the bass anchors in contrary motion. Repeat hands separately, then add pedal changes on every chord root.",
            videoSteps = listOf(
                "Identify tonic (I), predominant (IV/ii), and dominant (V7) harmonic functions",
                "Build balanced root-position and inverted SATB triads across the grand staff",
                "Apply contrary motion between outer soprano melody and bassline",
                "Introduce expressive 4–3 and 7–6 suspensions on strong downbeats",
                "Shape dynamic phrasing from piano (p) through mezzo-forte (mf) cadence apex",
                "Audit inner voices for parallel fifths/octaves before resolving to tonic",
                "Perform the complete 4-bar cadence study with singing legato touch"
            ),
            diagramType = DiagramType.CIRCLE_OF_FIFTHS,
            chords = listOf("C", "Am", "F", "Dm7", "G7", "C"),
            demoNotes = listOf(
                NoteEvent(48, 0.0, 2.0, 88, "LH"), NoteEvent(55, 0.0, 2.0, 72, "LH"),
                NoteEvent(64, 0.0, 1.0, 92, "RH"), NoteEvent(67, 1.0, 1.0, 88, "RH"),
                NoteEvent(45, 2.0, 2.0, 86, "LH"), NoteEvent(52, 2.0, 2.0, 72, "LH"),
                NoteEvent(69, 2.0, 1.0, 94, "RH"), NoteEvent(64, 3.0, 1.0, 86, "RH"),
                NoteEvent(53, 4.0, 2.0, 86, "LH"), NoteEvent(60, 4.0, 2.0, 74, "LH"),
                NoteEvent(69, 4.0, 1.0, 96, "RH"), NoteEvent(65, 5.0, 1.0, 88, "RH"),
                NoteEvent(50, 6.0, 2.0, 86, "LH"), NoteEvent(57, 6.0, 2.0, 74, "LH"),
                NoteEvent(65, 6.0, 1.0, 92, "RH"), NoteEvent(62, 7.0, 1.0, 86, "RH"),
                NoteEvent(55, 8.0, 2.0, 92, "LH"), NoteEvent(59, 8.0, 2.0, 76, "LH"),
                NoteEvent(65, 8.0, 1.0, 96, "RH"), NoteEvent(62, 9.0, 1.0, 90, "RH"),
                NoteEvent(43, 10.0, 2.0, 90, "LH"), NoteEvent(55, 10.0, 2.0, 76, "LH"),
                NoteEvent(71, 10.0, 1.0, 98, "RH"), NoteEvent(67, 11.0, 1.0, 90, "RH"),
                NoteEvent(48, 12.0, 4.0, 94, "LH"), NoteEvent(55, 12.0, 4.0, 78, "LH"),
                NoteEvent(72, 12.0, 4.0, 100, "RH"), NoteEvent(64, 12.0, 4.0, 84, "RH")
            ),
            quiz = listOf(
                QuizQuestion(
                    "In classical voice leading, how does the 7th of a G7 chord (F) typically resolve?",
                    listOf("Down a step to E", "Up a fourth to B", "Up a whole step to G", "Stays on F#"),
                    0,
                    "The chordal seventh (F) creates tension against the leading tone and resolves downward by step to the third (E) of C Major."
                ),
                QuizQuestion(
                    "Which motion between bass and soprano creates the strongest contrapuntal independence?",
                    listOf("Parallel octaves", "Contrary motion", "Static unison", "Double parallel fifths"),
                    1,
                    "Contrary motion—where the two outer voices move in opposite directions—gives each line maximum clarity and independence."
                ),
                QuizQuestion(
                    "Why are adjacent keys on the Circle of Fifths closely related harmonically?",
                    listOf("They share zero notes", "They differ by only one sharp or flat", "They always use 5/4 time", "They share no triads"),
                    1,
                    "Moving one step clockwise or counter-clockwise changes only a single accidental, making modulations and cadences effortless."
                )
            )
        ),
        AcademyLesson(
            id = "jazz_voicings_02",
            title = "Shell Voicings, ii–V–I & Upper Extensions",
            genre = "Jazz",
            instrument = "Piano & Keys",
            level = "Advanced",
            durationMinutes = 44,
            keySignature = "F Major",
            timeSignature = "4/4",
            tempoBpm = 124,
            summary = "Unlock lush Bill Evans rootless voicings, tritone substitutions, upper extensions, and swinging comping rhythms.",
            theoryDeepDive = """
                1. Guide Tones Are the Engine
                Every seventh chord owes its identity to two notes: the 3rd (major vs. minor color) and the 7th (stability vs. tension). When moving through ii7 → V7 → Imaj7, notice how the 7th of one chord resolves gently down a half-step to become the 3rd of the next.

                2. Rootless Voicings & Extensions
                When a bassist covers the root, pianists can drop the root completely and build airy shapes using 3–5–7–9 or 7–9–3–5. Replacing the 5th of C7 with A creates a warm C13 voicing immediately recognizable from classic jazz records.

                3. Tritone Substitution
                Any dominant 7th chord can be replaced by the dominant 7th a tritone away (C7 ↔ Gb7) because both share the exact same guide tones (E and Bb/Fb) swapped in role. This creates sleek chromatic basslines (G → Gb → F).

                4. Listening Cue
                Tap individual keys or press 'Play Chord' on the keyboard illustration below to compare each tension tone against the root.
            """.trimIndent(),
            practicalExercise = "Loop Gm9 → C13 → Fmaj9 → Dm7b5 in 4/4 using the Charleston swing rhythm (beat 1 and the 'and' of 2). Then swap C13 for Gb13 to hear the chromatic bass glide.",
            videoSteps = listOf(
                "Isolate guide tones (3rd and 7th) across Gm7 → C7 → Fmaj7",
                "Voice-lead inner notes with minimal half-step motion",
                "Add colorful 9ths and 13ths while keeping bass uncrowded",
                "Substitute C13 with Gb13 (tritone substitution) sharing E and Bb",
                "Practice syncopated swing Charleston comping behind melodies",
                "Extend into a turnaround: Fmaj9 → D7alt → Gm9 → C13"
            ),
            diagramType = DiagramType.KEYBOARD_CHORDS,
            chords = listOf("Gm9", "C13", "Fmaj9", "D7b9", "Gm9", "C7alt", "Fmaj9"),
            demoNotes = listOf(
                NoteEvent(43, 0.0, 2.0, 82, "LH"), NoteEvent(58, 0.0, 1.5, 86, "RH"), NoteEvent(62, 0.0, 1.5, 86, "RH"), NoteEvent(65, 0.0, 1.5, 90, "RH"), NoteEvent(69, 0.5, 1.0, 92, "RH"),
                NoteEvent(48, 2.0, 2.0, 86, "LH"), NoteEvent(58, 2.0, 1.5, 88, "RH"), NoteEvent(64, 2.0, 1.5, 92, "RH"), NoteEvent(69, 2.0, 1.5, 96, "RH"),
                NoteEvent(41, 4.0, 2.0, 88, "LH"), NoteEvent(57, 4.0, 2.0, 88, "RH"), NoteEvent(60, 4.0, 2.0, 88, "RH"), NoteEvent(64, 4.0, 2.0, 94, "RH"), NoteEvent(67, 4.5, 1.5, 90, "RH"),
                NoteEvent(50, 6.0, 2.0, 84, "LH"), NoteEvent(57, 6.0, 1.5, 84, "RH"), NoteEvent(60, 6.0, 1.5, 86, "RH"), NoteEvent(63, 6.0, 1.5, 92, "RH"), NoteEvent(66, 6.5, 1.5, 94, "RH"),
                NoteEvent(43, 8.0, 2.0, 84, "LH"), NoteEvent(58, 8.0, 1.5, 88, "RH"), NoteEvent(65, 8.0, 1.5, 92, "RH"), NoteEvent(69, 8.5, 1.0, 92, "RH"),
                NoteEvent(42, 10.0, 2.0, 86, "LH"), NoteEvent(58, 10.0, 1.5, 88, "RH"), NoteEvent(64, 10.0, 1.5, 94, "RH"), NoteEvent(68, 10.0, 1.5, 92, "RH"),
                NoteEvent(41, 12.0, 4.0, 92, "LH"), NoteEvent(57, 12.0, 4.0, 90, "RH"), NoteEvent(64, 12.0, 4.0, 96, "RH"), NoteEvent(67, 12.0, 4.0, 92, "RH")
            ),
            quiz = listOf(
                QuizQuestion(
                    "Which two tones form the core 'guide tone shell' of any seventh chord?",
                    listOf("Root and 5th", "3rd and 7th", "2nd and 6th", "Root and octave"),
                    1,
                    "The 3rd determines major/minor quality and the 7th determines chord function/tension."
                ),
                QuizQuestion(
                    "What is the tritone substitution for C7?",
                    listOf("F#7 / Gb7", "A7", "D7", "Eb7"),
                    0,
                    "Gb7 sits a tritone away from C7 and contains the exact same guide tones (E and Bb) flipped."
                ),
                QuizQuestion(
                    "Which upper extension gives Fmaj9 its sparkling lift?",
                    listOf("G (the 9th)", "Ab (b3)", "B natural (#4)", "F# (b2)"),
                    0,
                    "Adding the major 9th (G) above the major 7th (E) creates the signature lush modern jazz resonance."
                )
            )
        ),
        AcademyLesson(
            id = "pop_songwriting_03",
            title = "Hit Pop Progressions, Hooks & Modal Interchange",
            genre = "Pop",
            instrument = "Guitar",
            level = "Intermediate",
            durationMinutes = 36,
            keySignature = "G Major",
            timeSignature = "4/4",
            tempoBpm = 118,
            summary = "Write unforgettable choruses using CAGED guitar shapes, borrowed minor iv chords, and vocal-friendly melodic leaps.",
            theoryDeepDive = """
                1. Why Simple Progressions Hit Hard
                Four-chord progressions like G – D/F# – Em7 – Cadd9 resonate universally because their bass moves smoothly stepwise (G → F# → E) before opening upward to C. Simplicity frees listeners to lock onto your melody and lyric.

                2. Emotional Color via Modal Interchange
                When you want a chorus to pull at the heartstrings, borrow one chord from the parallel minor key (G Minor): Cm (iv) or Eb (bVI). The falling chromatic line B → Bb → G is timeless in ballads and pop anthems.

                3. Verse vs. Chorus Contrast
                Keep verse melodies tighter and lower in pitch with sparser strumming. Launch the chorus on a higher chord tone (often the 3rd or 5th) and widen rhythm with crisp accented upbeats.

                4. Listening Cue
                Tap individual strings on the fretboard illustration or press 'Strum Chord' to hear how open G Major rings across all six strings.
            """.trimIndent(),
            practicalExercise = "Play G – D/F# – Em7 – Cm/Eb – Dsus4 – G on guitar. Arpeggiate beats 1–2–3–4 in the verse, then strum open ringing chords with a palm-muted buildup into the chorus.",
            videoSteps = listOf(
                "Map G Major CAGED shapes across frets 0–12",
                "Build descending stepwise slash-chord basslines (G → F# → E)",
                "Insert borrowed parallel minor iv chord (Cm) for emotional pull",
                "Design a singable pentatonic chorus hook with rhythmic space",
                "Contrast intimate verse arpeggios against wide chorus strumming",
                "Practice smooth Dsus4 → D resolution returning into bar 1"
            ),
            diagramType = DiagramType.GUITAR_FRETBOARD,
            chords = listOf("G", "D/F#", "Em7", "Cadd9", "Cm", "G"),
            demoNotes = listOf(
                NoteEvent(43, 0.0, 2.0, 88, "LH"), NoteEvent(55, 0.0, 2.0, 74, "LH"),
                NoteEvent(67, 0.0, 1.0, 92, "RH"), NoteEvent(71, 1.0, 1.0, 96, "RH"),
                NoteEvent(42, 2.0, 2.0, 86, "LH"), NoteEvent(57, 2.0, 2.0, 74, "LH"),
                NoteEvent(69, 2.0, 1.0, 90, "RH"), NoteEvent(74, 3.0, 1.0, 98, "RH"),
                NoteEvent(40, 4.0, 2.0, 86, "LH"), NoteEvent(55, 4.0, 2.0, 76, "LH"),
                NoteEvent(67, 4.0, 1.0, 92, "RH"), NoteEvent(71, 5.0, 1.0, 90, "RH"),
                NoteEvent(48, 6.0, 2.0, 90, "LH"), NoteEvent(55, 6.0, 2.0, 74, "LH"),
                NoteEvent(64, 6.0, 1.0, 94, "RH"), NoteEvent(67, 7.0, 1.0, 96, "RH"),
                NoteEvent(48, 8.0, 2.0, 88, "LH"), NoteEvent(63, 8.0, 1.0, 96, "RH"), NoteEvent(67, 9.0, 1.0, 92, "RH"),
                NoteEvent(50, 10.0, 2.0, 88, "LH"), NoteEvent(67, 10.0, 1.0, 92, "RH"), NoteEvent(66, 11.0, 1.0, 96, "RH"),
                NoteEvent(43, 12.0, 4.0, 92, "LH"), NoteEvent(59, 12.0, 4.0, 78, "LH"),
                NoteEvent(67, 12.0, 4.0, 98, "RH"), NoteEvent(71, 12.0, 4.0, 92, "RH")
            ),
            quiz = listOf(
                QuizQuestion(
                    "Borrowing the minor iv chord (Cm) in G Major is an example of:",
                    listOf("Modal interchange", "Whole-tone modulation", "Serialism", "Augmentation"),
                    0,
                    "Modal interchange borrows chords from the parallel minor key (G minor) to add poignant color."
                ),
                QuizQuestion(
                    "What makes a slash-chord bassline like G → D/F# → Em7 feel so connected?",
                    listOf("Random leaps", "Stepwise bass movement", "No chord roots", "Silent beat 1"),
                    1,
                    "Moving the bass smoothly down by step (G → F# → E) glues chords together seamlessly."
                )
            )
        ),
        AcademyLesson(
            id = "afrobeat_groove_04",
            title = "Polyrhythms, Syncopation & African Grooves",
            genre = "Afrobeat",
            instrument = "Drums & Rhythm",
            level = "Intermediate",
            durationMinutes = 40,
            keySignature = "A Minor",
            timeSignature = "12/8",
            tempoBpm = 108,
            summary = "Command 3-against-2 cross-rhythms, Bongo Flava bounce, log-drum pockets, and interlocking percussion with live audio.",
            theoryDeepDive = """
                1. Compound Pulse vs. Cross-Rhythm
                In 12/8 time, four strong dotted-quarter beats subdivide naturally into groups of three eighth notes (1-2-3, 4-5-6, 7-8-9, 10-11-12). Layering accents every two eighth notes creates the hypnotic 3-against-2 hemiola found across West and East African music.

                2. The Interlocking Pocket
                Instead of having every instrument strike beat 1 loudly, assign each voice its own lane: deep kick anchors sparse downbeats, rim/clave traces the 3-3-2 syncopation, shaker sustains crisp air, and bass responds in the open gaps.

                3. Micro-Timing & Dynamics
                Velocity contrast separates amateur loops from live grooves. Accent every downbeat lightly and ghost interior hits so the rhythm breathes and dances.

                4. Listening Cue
                Tap any square in the interactive Rhythm Grid below to customize the pattern and hear each hit, then press 'Play Groove' to hear the full 12-step loop!
            """.trimIndent(),
            practicalExercise = "Count aloud in steady triplets while clapping the 1 – 4 – 7 – 9 rim/clave pattern. Then alternate tapping your foot on dotted-quarter pulses while playing the melody below.",
            videoSteps = listOf(
                "Internalize 12/8 compound pulse as 4 groups of 3 eighth notes",
                "Program the 3-3-2 Afro-groove rimshot/clave pattern",
                "Carve space between kick hits and syncopated bassline bounces",
                "Add dynamic shaker ghost notes to lift energy subtly",
                "Layer a melodic call-and-response keyboard hook over the pocket",
                "Build 1-bar tension fills leading cleanly into chorus downbeats"
            ),
            diagramType = DiagramType.RHYTHM_GRID,
            chords = listOf("Am7", "Dm7", "Fmaj7", "E7", "Am7"),
            demoNotes = listOf(
                NoteEvent(45, 0.0, 1.5, 96, "LH"), NoteEvent(64, 0.0, 0.5, 90, "RH"), NoteEvent(67, 0.5, 0.5, 86, "RH"), NoteEvent(69, 1.5, 0.5, 98, "RH"),
                NoteEvent(50, 2.0, 1.5, 94, "LH"), NoteEvent(65, 2.0, 0.5, 90, "RH"), NoteEvent(69, 3.0, 0.5, 96, "RH"),
                NoteEvent(41, 4.0, 1.5, 92, "LH"), NoteEvent(64, 4.5, 0.5, 94, "RH"), NoteEvent(60, 5.0, 1.0, 90, "RH"),
                NoteEvent(40, 6.0, 2.0, 96, "LH"), NoteEvent(64, 6.0, 1.0, 92, "RH"), NoteEvent(68, 7.0, 1.0, 96, "RH"),
                NoteEvent(45, 8.0, 1.5, 98, "LH"), NoteEvent(72, 8.0, 0.5, 96, "RH"), NoteEvent(69, 9.0, 1.0, 94, "RH"),
                NoteEvent(50, 10.0, 2.0, 94, "LH"), NoteEvent(67, 10.0, 0.5, 90, "RH"), NoteEvent(65, 10.5, 0.5, 88, "RH"), NoteEvent(64, 11.0, 1.0, 92, "RH"),
                NoteEvent(45, 12.0, 4.0, 100, "LH"), NoteEvent(64, 12.0, 4.0, 94, "RH"), NoteEvent(69, 12.0, 4.0, 98, "RH")
            ),
            quiz = listOf(
                QuizQuestion(
                    "In 12/8 time signature, how many eighth-note subdivisions are grouped into one main beat?",
                    listOf("Two", "Three", "Four", "Five"),
                    1,
                    "12/8 is a compound quadruple meter: four main dotted-quarter beats, each divided into 3 eighth notes."
                ),
                QuizQuestion(
                    "What creates the signature 'rolling bounce' of Afrobeat & Bongo Flava percussion?",
                    listOf("All instruments hitting only beat 1", "Interlocking syncopation with ghosted subdivisions", "Removing all bass notes", "Using strictly 1/4 notes"),
                    1,
                    "Interlocking lanes and varied velocities give every percussion voice its own breathing space in the groove."
                )
            )
        ),
        AcademyLesson(
            id = "bongo_flava_keys_05",
            title = "Bongo Flava & Gospel Passing Chords",
            genre = "Bongo Flava",
            instrument = "Piano & Keys",
            level = "Advanced",
            durationMinutes = 42,
            keySignature = "Eb Major",
            timeSignature = "4/4",
            tempoBpm = 94,
            summary = "Blend warm East African melodic phrasing with soulful Gospel 7-3-6 turnarounds, diminished passing chords, and grace notes.",
            theoryDeepDive = """
                1. The Secret of Gospel Warmth
                East African Bongo Flava and contemporary Gospel keys share silky seventh/ninth harmonies combined with singing pentatonic melodies. Keep your chords close and warm in the middle register (E3–G4) while letting melody shine above.

                2. Diminished Passing Chords
                Bridge any two diatonic chords a whole step apart using a diminished 7th chord on the chromatic half-step between them (e.g., F → F#°7 → Gm or D → D#°7 → Em). Notice how three voices slide upward smoothly in parallel.

                3. The Classic 7–3–6 Turnaround
                In Eb Major, 7 is Dm7b5 (Dø7), 3 is G7alt, and 6 is Cm9. Together they act like a minor ii–V–i pulling irresistibly toward the relative minor, giving choruses dramatic emotional lift.

                4. Listening Cue
                Tap the keyboard diagram below to hear upper-structure notes, then press 'Play Tutorial + Audio' to hear the full Eb Major progression.
            """.trimIndent(),
            practicalExercise = "Loop Ebmaj9 → Dø7 → G7alt → Cm9 → Fm9 → Bb13 → Ebmaj9. Add soft grace-note slides into the 3rd or 5th of each target chord.",
            videoSteps = listOf(
                "Establish the warm Eb Major groove & singing melody hook",
                "Voice Ebmaj9 cleanly using left-hand shell + right-hand 9th color",
                "Insert chromatic diminished 7th passing chords between scale steps",
                "Execute the 7–3–6 Gospel turnaround (Dø7 → G7alt → Cm9)",
                "Resolve with silky Fm9 → Bb13 → Ebmaj9 cadence",
                "Layer delicate pentatonic grace notes and rhythmic anticipations"
            ),
            diagramType = DiagramType.KEYBOARD_CHORDS,
            chords = listOf("Ebmaj9", "Dø7", "G7alt", "Cm9", "Fm9", "Bb13", "Ebmaj9"),
            demoNotes = listOf(
                NoteEvent(51, 0.0, 2.0, 88, "LH"), NoteEvent(62, 0.0, 1.0, 92, "RH"), NoteEvent(65, 0.0, 1.0, 86, "RH"), NoteEvent(67, 1.0, 1.0, 96, "RH"),
                NoteEvent(50, 2.0, 1.0, 86, "LH"), NoteEvent(60, 2.0, 1.0, 84, "RH"), NoteEvent(65, 2.0, 1.0, 90, "RH"),
                NoteEvent(43, 3.0, 1.0, 90, "LH"), NoteEvent(59, 3.0, 1.0, 84, "RH"), NoteEvent(63, 3.0, 1.0, 96, "RH"),
                NoteEvent(48, 4.0, 4.0, 94, "LH"), NoteEvent(58, 4.0, 2.0, 84, "RH"), NoteEvent(62, 4.0, 2.0, 94, "RH"), NoteEvent(67, 6.0, 2.0, 98, "RH"),
                NoteEvent(41, 8.0, 2.0, 88, "LH"), NoteEvent(60, 8.0, 1.0, 88, "RH"), NoteEvent(63, 9.0, 1.0, 92, "RH"),
                NoteEvent(46, 10.0, 2.0, 90, "LH"), NoteEvent(62, 10.0, 1.0, 90, "RH"), NoteEvent(67, 11.0, 1.0, 96, "RH"),
                NoteEvent(51, 12.0, 4.0, 94, "LH"), NoteEvent(62, 12.0, 4.0, 86, "RH"), NoteEvent(67, 12.0, 4.0, 98, "RH")
            ),
            quiz = listOf(
                QuizQuestion(
                    "What is the root movement of a Gospel 7–3–6 turnaround in C Minor (relative to Eb Major)?",
                    listOf("D → G → C", "C → F → G", "E → A → D", "F → Bb → Eb"),
                    0,
                    "In the relative major Eb, 7 is Dø7, 3 is G7alt, and 6 is Cm9—creating a soulful minor ii–V–i."
                ),
                QuizQuestion(
                    "How do you usually place a diminished 7th passing chord between two whole-step chords?",
                    listOf("A fifth below", "A chromatic half-step between them", "An octave above", "Two octaves lower"),
                    1,
                    "Placing a diminished 7th chord on the chromatic half-step creates buttery ascending voice leading."
                )
            )
        ),
        AcademyLesson(
            id = "rock_soloing_06",
            title = "Rock Guitar Modes, Power Chords & Phrasing",
            genre = "Rock",
            instrument = "Guitar",
            level = "Intermediate",
            durationMinutes = 38,
            keySignature = "E Minor",
            timeSignature = "4/4",
            tempoBpm = 132,
            summary = "Command Dorian, Mixolydian, palm-muted eighth riffs, expressive bends, and memorable rock solo phrasing.",
            theoryDeepDive = """
                1. Power Chords & Clarity Under Gain
                Overdriven guitars amplify upper harmonics intensely, so omitting the 3rd (leaving just Root + 5th) keeps riffs tight, punchy, and unmistakably powerful.

                2. Natural Minor vs. Dorian Brightness
                In E Minor, Natural Minor uses C (b6) for darker gravity, while E Dorian raises that degree to C# (natural 6) for soaring, energetic rock solos. Alternate between minor pentatonic and Dorian color tones for instant phrasing depth.

                3. Bend Intonation & Space
                Always listen for the target pitch two frets higher before pushing a whole-step bend. Great solos breathe—short punchy phrases with rest space sound far more commanding than nonstop scales.

                4. Listening Cue
                Use the interactive fretboard below to pluck strings directly or strum the full voicing.
            """.trimIndent(),
            practicalExercise = "Chug palm-muted low-E eighth notes on beats 1–2, then explode into accented E5 – D5 – C5 – B5 power chords and improvise 4-bar call-and-response motifs.",
            videoSteps = listOf(
                "Anchor tight alternate picking with muted bridge palm control",
                "Contrast punchy E5/D5/C5 power chords against open ringing notes",
                "Identify the bright raised 6th (C#) separating E Dorian from Aeolian",
                "Execute controlled whole-step bends matching target pitches in tune",
                "Structure solos using 3-part motifs: Statement → Variation → Climax",
                "Add tasteful vibrato on long sustained chord-tone endings"
            ),
            diagramType = DiagramType.GUITAR_FRETBOARD,
            chords = listOf("E5", "D5", "C5", "B5", "E5"),
            demoNotes = listOf(
                NoteEvent(40, 0.0, 1.0, 108, "LH"), NoteEvent(47, 0.0, 1.0, 100, "LH"),
                NoteEvent(64, 0.0, 0.5, 106, "RH"), NoteEvent(67, 0.5, 0.5, 104, "RH"), NoteEvent(71, 1.0, 1.0, 108, "RH"),
                NoteEvent(50, 2.0, 2.0, 104, "LH"), NoteEvent(57, 2.0, 2.0, 96, "LH"),
                NoteEvent(69, 2.0, 1.0, 108, "RH"), NoteEvent(74, 3.0, 1.0, 110, "RH"),
                NoteEvent(48, 4.0, 2.0, 104, "LH"), NoteEvent(55, 4.0, 2.0, 96, "LH"),
                NoteEvent(67, 4.0, 1.0, 104, "RH"), NoteEvent(64, 5.0, 1.0, 100, "RH"),
                NoteEvent(47, 6.0, 2.0, 106, "LH"), NoteEvent(54, 6.0, 2.0, 98, "LH"),
                NoteEvent(66, 6.0, 1.0, 104, "RH"), NoteEvent(71, 7.0, 1.0, 106, "RH"),
                NoteEvent(40, 8.0, 4.0, 112, "LH"), NoteEvent(47, 8.0, 4.0, 102, "LH"),
                NoteEvent(64, 8.0, 2.0, 110, "RH"), NoteEvent(76, 10.0, 2.0, 112, "RH")
            ),
            quiz = listOf(
                QuizQuestion(
                    "Which altered scale degree distinguishes Dorian from Natural Minor?",
                    listOf("Flat 2nd", "Raised 6th", "Flat 5th", "Raised 7th"),
                    1,
                    "Dorian keeps the minor 3rd and flat 7th but raises the 6th degree, giving it a soulful rock/funk sheen."
                ),
                QuizQuestion(
                    "Why do distorted guitars favor power chords (Root + 5th)?",
                    listOf("They sound quieter", "They prevent harsh harmonic muddiness", "They have no pitch", "They use only open strings"),
                    1,
                    "Distortion multiplies harmonics; dropping the 3rd keeps power chords razor-sharp and forceful."
                )
            )
        ),
        AcademyLesson(
            id = "strings_film_07",
            title = "Orchestral Strings, Bowing & Film Scoring",
            genre = "Film Scoring",
            instrument = "Violin & Strings",
            level = "Master",
            durationMinutes = 52,
            keySignature = "D Minor",
            timeSignature = "3/4",
            tempoBpm = 88,
            summary = "Orchestrate emotional string pads, spiccato ostinatos, cello counter-melodies, and sweeping waltz themes.",
            theoryDeepDive = """
                1. Acoustic Spacing Like the Great Masters
                Low registers carry dense overtones. Space double-basses and cellos in wide octaves and fifths, while clustering thirds and sixths higher up in violas and violins. That rule instantly makes string arrangements sound cinematic and transparent.

                2. Emotional Arcs in 3/4 Waltz Meter
                A sweeping D Minor waltz relies on gentle weight on beat 1 followed by buoyant lift on beats 2 and 3. Shape long legato arcs from pp (whisper) to ff (climax) using dynamic swells.

                3. Chromatic Mediants for Awe & Wonder
                Jump unexpectedly from Dm to Bbm or Fm (chords sharing a single common tone a major/minor third apart) to trigger unmistakable movie-score emotion.

                4. Listening Cue
                Explore minor and major key relationships on the interactive Circle of Fifths below.
            """.trimIndent(),
            practicalExercise = "Compose an 8-measure theme in 3/4 D Minor: Dm → Bbmaj7 → Gm7 → A7sus4 → Dm → F → C → Dm. Let cellos carry the bass melody on repeat.",
            videoSteps = listOf(
                "Balance orchestra registers cleanly: Contrabass, Cello, Viola, Violins",
                "Place wide intervals low and warm thirds/sixths high",
                "Layer steady spiccato eighth-note rhythmic ostinatos",
                "Shape dramatic dynamic swells across 4-bar phrases",
                "Apply chromatic mediant shifts for instant wonder or suspense",
                "Resolve the dominant A7 suspension into a poignant final Dm chord"
            ),
            diagramType = DiagramType.CIRCLE_OF_FIFTHS,
            chords = listOf("Dm", "Bbmaj7", "Gm7", "A7sus4", "A7", "Dm"),
            demoNotes = listOf(
                NoteEvent(38, 0.0, 3.0, 90, "LH"), NoteEvent(50, 0.0, 3.0, 74, "LH"),
                NoteEvent(62, 0.0, 1.5, 92, "RH"), NoteEvent(65, 1.5, 1.5, 96, "RH"),
                NoteEvent(46, 3.0, 3.0, 88, "LH"), NoteEvent(53, 3.0, 3.0, 74, "LH"),
                NoteEvent(69, 3.0, 2.0, 100, "RH"), NoteEvent(67, 5.0, 1.0, 92, "RH"),
                NoteEvent(43, 6.0, 3.0, 88, "LH"), NoteEvent(50, 6.0, 3.0, 74, "LH"),
                NoteEvent(65, 6.0, 1.5, 94, "RH"), NoteEvent(62, 7.5, 1.5, 88, "RH"),
                NoteEvent(45, 9.0, 3.0, 94, "LH"), NoteEvent(52, 9.0, 3.0, 78, "LH"),
                NoteEvent(64, 9.0, 1.5, 96, "RH"), NoteEvent(61, 10.5, 1.5, 98, "RH"),
                NoteEvent(38, 12.0, 3.0, 96, "LH"), NoteEvent(50, 12.0, 3.0, 82, "LH"),
                NoteEvent(62, 12.0, 3.0, 102, "RH"), NoteEvent(69, 12.0, 3.0, 90, "RH")
            ),
            quiz = listOf(
                QuizQuestion(
                    "In orchestral string writing, how should intervals generally be spaced in the low bass register?",
                    listOf("Tight minor seconds", "Wide octaves and fifths", "Cluster chords", "Unpitched only"),
                    1,
                    "Low harmonics clash tightly; wide spacing keeps bass resonant and clean."
                ),
                QuizQuestion(
                    "What is a chromatic mediant modulation in film scoring?",
                    listOf("Moving from C to C", "Shifting between chords a 3rd apart sharing 1 tone", "Stopping all strings", "Playing strictly mono"),
                    1,
                    "Chromatic mediants (like Dm → Fm or C → E) create sudden dramatic wonder and cinematic lift."
                )
            )
        ),
        AcademyLesson(
            id = "sax_woodwinds_08",
            title = "Saxophone Bebop, Trumpet Brass & Woodwinds",
            genre = "Jazz",
            instrument = "Saxophone & Brass",
            level = "Advanced",
            durationMinutes = 40,
            keySignature = "Bb Major",
            timeSignature = "4/4",
            tempoBpm = 140,
            summary = "Build diaphragmatic tone support, seamless Bb/Eb transposition, and nimble chromatic bebop phrasing.",
            theoryDeepDive = """
                1. Mastering Transposition Effortlessly
                Concert Bb reads as Written C on Bb Tenor Saxophone & Trumpet (sound a whole step lower than written), and Written G on Eb Alto Saxophone (sound a major sixth lower than written). Internalizing intervals eliminates transposition panic.

                2. The Bebop Dominant Scale Magic
                Adding a single chromatic passing tone (natural A between G and Bb) to the Bb Mixolydian scale aligns every chord tone (Bb, D, F, Ab) squarely onto strong downbeats—the hallmark of Charlie Parker & Dizzy Gillespie lines.

                3. Breath Support & Articulation
                Support long legato lines from the lower ribs, keeping throat relaxed and tongue feather-light on offbeat accents ('doo-bah, doo-bah').

                4. Listening Cue
                Toggle beats and press 'Play Groove' in the rhythm illustration below to practice locking bebop accents against syncopated time.
            """.trimIndent(),
            practicalExercise = "Play the Bb bebop dominant scale (Bb–C–D–Eb–F–G–Ab–A–Bb) up and down in swung eighth notes at 120 BPM, accenting the offbeat 'and' of each beat.",
            videoSteps = listOf(
                "Anchor warm core tone with balanced embouchure and relaxed throat",
                "Convert quickly between Concert, Bb Tenor/Trumpet, and Eb Alto parts",
                "Place chord tones cleanly on beats 1, 2, 3, and 4 using bebop passing notes",
                "Execute crisp offbeat tonguing to generate authentic swing propulsion",
                "Outline ii–V–I turnarounds using chromatic enclosures",
                "Trade 2-bar call-and-response phrases with the playback backing track"
            ),
            diagramType = DiagramType.RHYTHM_GRID,
            chords = listOf("Bb6", "G7", "Cm7", "F7", "Bb6"),
            demoNotes = listOf(
                NoteEvent(46, 0.0, 2.0, 88, "LH"), NoteEvent(70, 0.0, 0.5, 94, "RH"), NoteEvent(72, 0.5, 0.5, 96, "RH"), NoteEvent(74, 1.0, 0.5, 100, "RH"), NoteEvent(75, 1.5, 0.5, 92, "RH"),
                NoteEvent(43, 2.0, 2.0, 88, "LH"), NoteEvent(74, 2.0, 0.5, 98, "RH"), NoteEvent(71, 2.5, 0.5, 94, "RH"), NoteEvent(67, 3.0, 1.0, 96, "RH"),
                NoteEvent(48, 4.0, 2.0, 88, "LH"), NoteEvent(67, 4.0, 1.0, 94, "RH"), NoteEvent(70, 5.0, 1.0, 98, "RH"),
                NoteEvent(41, 6.0, 2.0, 90, "LH"), NoteEvent(69, 6.0, 1.0, 98, "RH"), NoteEvent(65, 7.0, 1.0, 92, "RH"),
                NoteEvent(46, 8.0, 4.0, 94, "LH"), NoteEvent(70, 8.0, 2.0, 100, "RH"), NoteEvent(74, 10.0, 2.0, 102, "RH")
            ),
            quiz = listOf(
                QuizQuestion(
                    "To play a Concert Bb pitch on a Bb Tenor Saxophone or Trumpet, which written note do you read?",
                    listOf("Written C", "Written G", "Written Eb", "Written Ab"),
                    0,
                    "Bb instruments sound a major second lower than written, so written C sounds as Concert Bb."
                ),
                QuizQuestion(
                    "Why does the bebop dominant scale add an extra passing tone?",
                    listOf("To slow down tempo", "To land chord tones squarely on strong beats", "To avoid all sharps", "To silence the bass"),
                    1,
                    "Having 8 scale tones instead of 7 keeps chord tones aligned cleanly on beats 1, 2, 3, and 4 in eighth-note runs."
                )
            )
        ),
        AcademyLesson(
            id = "vocals_bass_09",
            title = "Vocal Control, Harmony Stacks & Bass Pocket",
            genre = "R&B / Soul",
            instrument = "Vocals",
            level = "Intermediate",
            durationMinutes = 34,
            keySignature = "Ab Major",
            timeSignature = "6/8",
            tempoBpm = 76,
            summary = "Train pitch precision, mixed-voice blend, lush 3-part vocal harmony stacks, and silky 6/8 soul bass interplay.",
            theoryDeepDive = """
                1. Effortless Mixed-Voice Transition
                Smooth vocals bridge warm chest resonance and light head voice without abrupt breaks. Keep vowel placement forward and lower-rib breath expansion steady across every rising phrase.

                2. Lush 3-Part Harmony Stacks
                Place a supporting harmony voice a diatonic 3rd above or below the lead vocal. For huge soulful choruses, stack Root (lead) + 3rd (warm inner glow) + 5th or 7th (shimmering top halo).

                3. Locking into 6/8 Soul Gravity
                6/8 sways like a pendulum: strong anchor on beat 1, warm sigh on beat 4. Leave crisp space before beat 4 so vocal runs and ad-libs glide effortlessly right over the bass.

                4. Listening Cue
                Tap the piano keys below to pitch-match every note accurately before singing your harmony layer.
            """.trimIndent(),
            practicalExercise = "Play Abmaj7 → Fm9 → Dbmaj7 → Eb11 slowly on piano. Sing the root melody first, then harmonize a diatonic third above on the second pass using pure 'ah' and 'oo' vowels.",
            videoSteps = listOf(
                "Loosen jaw and breath support with lip trills and gentle sirens",
                "Match exact pitch centers against sustained piano chord tones",
                "Blend chest and head voice smoothly across register transitions",
                "Build balanced 3-part harmony stacks in parallel thirds",
                "Time tasteful vocal melismas around the 6/8 beat-4 snare",
                "Record a soft doubled harmony take panned subtly left/right"
            ),
            diagramType = DiagramType.KEYBOARD_CHORDS,
            chords = listOf("Abmaj7", "Fm9", "Dbmaj7", "Eb11", "Abmaj7"),
            demoNotes = listOf(
                NoteEvent(44, 0.0, 3.0, 86, "LH"), NoteEvent(68, 0.0, 1.5, 92, "RH"), NoteEvent(72, 1.5, 1.5, 96, "RH"),
                NoteEvent(41, 3.0, 3.0, 86, "LH"), NoteEvent(70, 3.0, 1.5, 94, "RH"), NoteEvent(68, 4.5, 1.5, 90, "RH"),
                NoteEvent(49, 6.0, 3.0, 88, "LH"), NoteEvent(65, 6.0, 1.5, 92, "RH"), NoteEvent(68, 7.5, 1.5, 94, "RH"),
                NoteEvent(51, 9.0, 3.0, 90, "LH"), NoteEvent(67, 9.0, 1.5, 94, "RH"), NoteEvent(70, 10.5, 1.5, 98, "RH"),
                NoteEvent(44, 12.0, 3.0, 94, "LH"), NoteEvent(68, 12.0, 3.0, 96, "RH"), NoteEvent(72, 12.0, 3.0, 100, "RH")
            ),
            quiz = listOf(
                QuizQuestion(
                    "Which interval is most commonly used above a lead vocal to create warm pop/R&B harmony?",
                    listOf("Major/Minor 3rd", "Minor 2nd", "Tritone", "Minor 9th"),
                    0,
                    "Parallel diatonic thirds track the lead melody smoothly and lock consonant emotional warmth."
                ),
                QuizQuestion(
                    "Where do the two main swaying accents sit in 6/8 soul ballads?",
                    listOf("Beats 1 and 4", "Beats 2 and 3", "Beats 5 and 6", "Beat 6 only"),
                    0,
                    "6/8 divides cleanly into two groups of three eighth notes, anchoring warm motion on beats 1 and 4."
                )
            )
        ),
        AcademyLesson(
            id = "production_latin_10",
            title = "Odd Meters, Mixing & Latin Montuno Production",
            genre = "Latin",
            instrument = "Production & DAW",
            level = "Master",
            durationMinutes = 46,
            keySignature = "C Minor",
            timeSignature = "5/4",
            tempoBpm = 116,
            summary = "Conquer 5/4 & 7/8 meters, clean EQ carving, compression glue, and fiery Latin montuno arrangements inside any DAW.",
            theoryDeepDive = """
                1. Making Odd Meters Groove Naturally
                Don't count 1-2-3-4-5 mechanically. Group 5/4 internally as 3+2 (like Dave Brubeck's classic swing feel) or 2+3. That instantly turns math into irresistible forward bounce.

                2. Latin Montuno & Tumbao Synergy
                The montuno piano pattern weaves sparkling arpeggiated octaves and 6ths across the offbeats while the tumbao bass anticipates the next bar on the 'and' of beat 4—creating perpetual momentum.

                3. Clean Studio Mixing Foundations
                Roll off unnecessary lows below 120 Hz on pads and piano chords so kick drum and bass occupy clear room. Subtle compression glue (2:1, gentle attack) brings rhythmic punch forward without squashing dynamics.

                4. Listening Cue
                Customize the interactive Rhythm Grid below and press 'Play Groove' to audition tight percussion timing.
            """.trimIndent(),
            practicalExercise = "Program a 3+2 groove in 5/4 inside the piano roll, layering Cm6 → Fm7 → G7b9 → Cm chords with syncopated bass anticipations and velocity-accented montuno high notes.",
            videoSteps = listOf(
                "Feel and clap asymmetrical 3+2 and 2+3 subdivisions in 5/4",
                "Build sparkling syncopated piano montuno patterns",
                "Layer tumbao bass hits locked cleanly to rhythmic anticipations",
                "Carve mud around 250–400 Hz with high-pass and bell EQ",
                "Apply gentle bus compression to glue drums and keys cohesively",
                "Export studio-ready 44.1 kHz WAV playback and MIDI stems"
            ),
            diagramType = DiagramType.RHYTHM_GRID,
            chords = listOf("Cm6", "Fm7", "G7b9", "Cm6"),
            demoNotes = listOf(
                NoteEvent(48, 0.0, 1.5, 96, "LH"), NoteEvent(60, 0.0, 0.5, 94, "RH"), NoteEvent(63, 0.5, 0.5, 92, "RH"), NoteEvent(67, 1.0, 0.5, 98, "RH"),
                NoteEvent(55, 1.5, 1.0, 92, "LH"), NoteEvent(69, 2.0, 0.5, 94, "RH"), NoteEvent(67, 2.5, 0.5, 90, "RH"),
                NoteEvent(53, 3.0, 1.0, 96, "LH"), NoteEvent(65, 3.0, 0.5, 94, "RH"), NoteEvent(68, 3.5, 0.5, 98, "RH"),
                NoteEvent(43, 4.0, 1.0, 98, "LH"), NoteEvent(62, 4.0, 1.0, 96, "RH"),
                NoteEvent(48, 5.0, 1.5, 98, "LH"), NoteEvent(60, 5.0, 0.5, 94, "RH"), NoteEvent(63, 5.5, 0.5, 94, "RH"), NoteEvent(69, 6.0, 0.5, 100, "RH"),
                NoteEvent(53, 6.5, 1.5, 94, "LH"), NoteEvent(68, 7.0, 0.5, 96, "RH"), NoteEvent(65, 7.5, 0.5, 92, "RH"),
                NoteEvent(43, 8.0, 2.0, 98, "LH"), NoteEvent(62, 8.0, 1.0, 98, "RH"), NoteEvent(65, 9.0, 1.0, 96, "RH"),
                NoteEvent(48, 10.0, 4.0, 102, "LH"), NoteEvent(63, 10.0, 4.0, 96, "RH"), NoteEvent(67, 10.0, 4.0, 100, "RH")
            ),
            quiz = listOf(
                QuizQuestion(
                    "Which two-number beat grouping is standard for counting 5/4 time smoothly?",
                    listOf("3+2 or 2+3", "4+4", "3+3", "2+2"),
                    0,
                    "Grouping 5 beats into 3+2 or 2+3 gives asymmetrical meters an effortless, danceable pulse."
                ),
                QuizQuestion(
                    "Why do producers roll off low frequencies below ~120 Hz on chord pads?",
                    listOf("To make them louder than drums", "To keep kick drum and bass clear and punchy", "To delete melody notes", "To double the BPM"),
                    1,
                    "High-passing pads clears low-end mud so kick and bass sit powerfully without clashing."
                )
            )
        )
    ) + extendedAcademyCourses

    val starterTranscriptionNotes: List<NoteEvent> = listOf(
        NoteEvent(48, 0.0, 2.0, 88, "LH"), NoteEvent(55, 0.0, 2.0, 74, "LH"),
        NoteEvent(64, 0.0, 1.0, 96, "RH"), NoteEvent(67, 1.0, 0.5, 92, "RH"), NoteEvent(72, 1.5, 0.5, 98, "RH"),
        NoteEvent(45, 2.0, 2.0, 88, "LH"), NoteEvent(52, 2.0, 2.0, 74, "LH"),
        NoteEvent(71, 2.0, 1.0, 96, "RH"), NoteEvent(69, 3.0, 1.0, 92, "RH"),
        NoteEvent(41, 4.0, 2.0, 90, "LH"), NoteEvent(48, 4.0, 2.0, 76, "LH"),
        NoteEvent(69, 4.0, 1.0, 98, "RH"), NoteEvent(65, 5.0, 0.5, 90, "RH"), NoteEvent(64, 5.5, 0.5, 88, "RH"),
        NoteEvent(43, 6.0, 2.0, 92, "LH"), NoteEvent(50, 6.0, 2.0, 76, "LH"),
        NoteEvent(62, 6.0, 1.0, 94, "RH"), NoteEvent(67, 7.0, 1.0, 96, "RH"),
        NoteEvent(48, 8.0, 2.0, 88, "LH"), NoteEvent(64, 8.0, 1.0, 94, "RH"), NoteEvent(67, 9.0, 1.0, 98, "RH"),
        NoteEvent(45, 10.0, 2.0, 88, "LH"), NoteEvent(72, 10.0, 1.0, 102, "RH"), NoteEvent(76, 11.0, 1.0, 106, "RH"),
        NoteEvent(41, 12.0, 2.0, 90, "LH"), NoteEvent(74, 12.0, 1.0, 100, "RH"), NoteEvent(72, 13.0, 1.0, 96, "RH"),
        NoteEvent(43, 14.0, 2.0, 94, "LH"), NoteEvent(71, 14.0, 1.0, 98, "RH"), NoteEvent(67, 15.0, 1.0, 94, "RH")
    )
}
