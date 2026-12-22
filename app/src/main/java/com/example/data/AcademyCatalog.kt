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

    val courses: List<AcademyLesson> = listOf(
        AcademyLesson(
            id = "classical_harmony_01",
            title = "Grand Staff, Counterpoint & Voice Leading",
            genre = "Classical",
            instrument = "Piano & Keys",
            level = "Conservatory",
            durationMinutes = 42,
            keySignature = "C Major",
            timeSignature = "4/4",
            tempoBpm = 104,
            summary = "Master four-part SATB harmony, contrary motion, suspensions, and Bach-style tonal resolution beyond standard university syllabi.",
            theoryDeepDive = "True musicality emerges when independent melodic lines move gracefully against each other. Avoid parallel fifths and octaves between outer voices. Resolve the leading tone (B) up a half-step to C, and resolve dominant 7ths (F) downward to E.",
            practicalExercise = "Play I - IV - V7 - I slowly in C, G, and F Major using three inversions in the right hand while keeping the bass anchored in contrary motion.",
            videoSteps = listOf(
                "Identify tonic, subdominant, and dominant harmonic functions",
                "Build balanced root-position and inverted SATB triads",
                "Apply contrary motion between soprano melody and bass",
                "Resolve 4–3 and 7–6 suspensions smoothly on strong beats",
                "Perform the engraved cadence study with singing legato"
            ),
            diagramType = DiagramType.CIRCLE_OF_FIFTHS,
            chords = listOf("C", "F", "G7", "C"),
            demoNotes = listOf(
                NoteEvent(48, 0.0, 2.0, 88, "LH"), NoteEvent(64, 0.0, 1.0, 92, "RH"), NoteEvent(67, 1.0, 1.0, 86, "RH"),
                NoteEvent(53, 2.0, 2.0, 86, "LH"), NoteEvent(69, 2.0, 1.0, 94, "RH"), NoteEvent(65, 3.0, 1.0, 86, "RH"),
                NoteEvent(55, 4.0, 2.0, 90, "LH"), NoteEvent(65, 4.0, 1.0, 96, "RH"), NoteEvent(62, 5.0, 1.0, 88, "RH"),
                NoteEvent(48, 6.0, 2.0, 92, "LH"), NoteEvent(64, 6.0, 2.0, 96, "RH"), NoteEvent(60, 6.0, 2.0, 82, "RH")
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
                )
            )
        ),
        AcademyLesson(
            id = "jazz_voicings_02",
            title = "Shell Voicings, ii–V–I & Upper Extensions",
            genre = "Jazz",
            instrument = "Piano & Keys",
            level = "Advanced",
            durationMinutes = 38,
            keySignature = "F Major",
            timeSignature = "4/4",
            tempoBpm = 128,
            summary = "Unlock lush Bill Evans rootless voicings, tritone substitutions, altereds, and swinging comping patterns.",
            theoryDeepDive = "The 3rd and 7th (guide tones) define chord quality. By dropping the root to the bassist and stacking 9ths, 11ths, and 13ths on top, a single ii7–V7–Imaj9 progression sounds immediately orchestral and modern.",
            practicalExercise = "Loop Gm9 → C13 → Fmaj9 with a light swung Charleston rhythm (beat 1 and the 'and' of 2).",
            videoSteps = listOf(
                "Isolate guide tones (3rd and 7th) across the ii–V–I",
                "Add colorful 9ths and 13ths with zero muddy bass overlap",
                "Swap C7 for Gb7 (tritone substitution) sharing E and Bb",
                "Apply syncopated swing comping behind a solo line"
            ),
            diagramType = DiagramType.KEYBOARD_CHORDS,
            chords = listOf("Gm9", "C13", "Fmaj9", "Dm7"),
            demoNotes = listOf(
                NoteEvent(43, 0.0, 2.0, 80, "LH"), NoteEvent(58, 0.0, 1.5, 86, "RH"), NoteEvent(62, 0.0, 1.5, 86, "RH"), NoteEvent(65, 0.0, 1.5, 90, "RH"),
                NoteEvent(48, 2.0, 2.0, 84, "LH"), NoteEvent(58, 2.0, 1.5, 88, "RH"), NoteEvent(64, 2.0, 1.5, 92, "RH"), NoteEvent(69, 2.0, 1.5, 96, "RH"),
                NoteEvent(41, 4.0, 2.0, 86, "LH"), NoteEvent(57, 4.0, 2.0, 88, "RH"), NoteEvent(60, 4.0, 2.0, 88, "RH"), NoteEvent(64, 4.0, 2.0, 92, "RH"),
                NoteEvent(50, 6.0, 2.0, 82, "LH"), NoteEvent(62, 6.0, 1.0, 88, "RH"), NoteEvent(65, 7.0, 1.0, 92, "RH")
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
                )
            )
        ),
        AcademyLesson(
            id = "pop_songwriting_03",
            title = "Hit Pop Progressions, Hooks & Modal Interchange",
            genre = "Pop",
            instrument = "Guitar",
            level = "Intermediate",
            durationMinutes = 30,
            keySignature = "G Major",
            timeSignature = "4/4",
            tempoBpm = 118,
            summary = "Write unforgettable choruses using CAGED guitar shapes, borrowed iv minor chords, and vocal-friendly melody leaps.",
            theoryDeepDive = "Modern hits blend diatonic warmth (I–V–vi–IV) with emotional surprise via borrowed parallel-minor chords like iv (Cm in G Major) or bVI (Eb).",
            practicalExercise = "Play G – D/F# – Em7 – Cm/Eb on acoustic guitar, arpeggiating beats 1-2-3-4 and strumming the upbeat accent.",
            videoSteps = listOf(
                "Map G Major CAGED shapes across frets 1–12",
                "Create smooth descending basslines (G → F# → E → Eb)",
                "Craft a memorable pentatonic chorus hook",
                "Dynamic lift between intimate verse and wide chorus"
            ),
            diagramType = DiagramType.GUITAR_FRETBOARD,
            chords = listOf("G", "D/F#", "Em7", "C"),
            demoNotes = listOf(
                NoteEvent(43, 0.0, 2.0, 88, "LH"), NoteEvent(67, 0.0, 1.0, 92, "RH"), NoteEvent(71, 1.0, 1.0, 96, "RH"),
                NoteEvent(42, 2.0, 2.0, 86, "LH"), NoteEvent(69, 2.0, 1.0, 90, "RH"), NoteEvent(74, 3.0, 1.0, 96, "RH"),
                NoteEvent(40, 4.0, 2.0, 86, "LH"), NoteEvent(67, 4.0, 1.0, 92, "RH"), NoteEvent(71, 5.0, 1.0, 90, "RH"),
                NoteEvent(48, 6.0, 2.0, 90, "LH"), NoteEvent(64, 6.0, 2.0, 94, "RH")
            ),
            quiz = listOf(
                QuizQuestion(
                    "Borrowing the minor iv chord (Cm) in G Major is an example of:",
                    listOf("Modal interchange", "Whole-tone modulation", "Serialism", "Augmentation"),
                    0,
                    "Modal interchange borrows chords from the parallel minor key (G minor) to add poignant color."
                )
            )
        ),
        AcademyLesson(
            id = "afrobeat_groove_04",
            title = "Polyrhythms, Syncopation & East/West African Grooves",
            genre = "Afrobeat",
            instrument = "Drums & Rhythm",
            level = "Intermediate",
            durationMinutes = 34,
            keySignature = "A Minor",
            timeSignature = "12/8",
            tempoBpm = 108,
            summary = "Master the classic 3-against-2 cross-rhythm, Bongo Flava bounce, log-drum pockets, and interlocking percussion.",
            theoryDeepDive = "Compound meters like 12/8 and syncopated 16th-note grids (3-3-2 clave) create infectious forward motion where kick, rimshot, shaker, and bass occupy distinct rhythmic pockets.",
            practicalExercise = "Tap steady triplets in your left hand while clapping dotted-eighth syncopation in your right hand at 90 BPM.",
            videoSteps = listOf(
                "Feel the 12/8 compound pulse as 4 dotted-quarter beats",
                "Layer the 3-3-2 Afro-groove rimshot pattern",
                "Lock bassline syncopation to the offbeat of beat 2",
                "Build tension fills leading smoothly into the chorus drop"
            ),
            diagramType = DiagramType.RHYTHM_GRID,
            chords = listOf("Am7", "Dm7", "Fmaj7", "E7"),
            demoNotes = listOf(
                NoteEvent(45, 0.0, 1.5, 96, "LH"), NoteEvent(64, 0.0, 0.5, 90, "RH"), NoteEvent(67, 0.5, 0.5, 86, "RH"), NoteEvent(69, 1.5, 0.5, 98, "RH"),
                NoteEvent(50, 2.0, 1.5, 94, "LH"), NoteEvent(65, 2.0, 0.5, 90, "RH"), NoteEvent(69, 3.0, 0.5, 96, "RH"),
                NoteEvent(41, 4.0, 1.5, 92, "LH"), NoteEvent(64, 4.5, 0.5, 94, "RH"), NoteEvent(60, 5.0, 1.0, 90, "RH"),
                NoteEvent(40, 6.0, 2.0, 96, "LH"), NoteEvent(64, 6.0, 1.0, 92, "RH"), NoteEvent(68, 7.0, 1.0, 96, "RH")
            ),
            quiz = listOf(
                QuizQuestion(
                    "In 12/8 time signature, how many eighth-note subdivisions are grouped into one main beat?",
                    listOf("Two", "Three", "Four", "Five"),
                    1,
                    "12/8 is a compound quadruple meter: four main dotted-quarter beats, each divided into 3 eighth notes."
                )
            )
        ),
        AcademyLesson(
            id = "bongo_flava_keys_05",
            title = "Bongo Flava & Gospel Passing Chords",
            genre = "Bongo Flava",
            instrument = "Piano & Keys",
            level = "Advanced",
            durationMinutes = 36,
            keySignature = "Eb Major",
            timeSignature = "4/4",
            tempoBpm = 96,
            summary = "Blend warm East African melodic phrasing with soulful Gospel 7-3-6 turnarounds, diminished passing chords, and grace notes.",
            theoryDeepDive = "Move smoothly from any diatonic chord using a chromatic diminished 7th approach chord a half-step below the target (e.g., G#°7 → Am or B°7 → Cm).",
            practicalExercise = "Practice the classic 7–3–6 (Dm7b5 → G7#5#9 → Cm9) turnaround in Eb Major with graceful right-hand slides.",
            videoSteps = listOf(
                "Learn the Eb Major soulful melody hook",
                "Insert chromatic diminished passing chords cleanly",
                "Voice the 7–3–6 Gospel turnaround in three registers",
                "Add subtle rhythmic push ahead of bar 1"
            ),
            diagramType = DiagramType.KEYBOARD_CHORDS,
            chords = listOf("Ebmaj9", "Dø7", "G7alt", "Cm9"),
            demoNotes = listOf(
                NoteEvent(51, 0.0, 2.0, 88, "LH"), NoteEvent(62, 0.0, 1.0, 92, "RH"), NoteEvent(67, 1.0, 1.0, 96, "RH"),
                NoteEvent(50, 2.0, 1.0, 86, "LH"), NoteEvent(65, 2.0, 1.0, 90, "RH"),
                NoteEvent(43, 3.0, 1.0, 90, "LH"), NoteEvent(63, 3.0, 1.0, 96, "RH"),
                NoteEvent(48, 4.0, 4.0, 94, "LH"), NoteEvent(62, 4.0, 2.0, 94, "RH"), NoteEvent(67, 6.0, 2.0, 98, "RH")
            ),
            quiz = listOf(
                QuizQuestion(
                    "What is the root movement of a Gospel 7–3–6 turnaround in C Minor?",
                    listOf("D → G → C", "C → F → G", "E → A → D", "F → Bb → Eb"),
                    0,
                    "In the relative major Eb, 7 is Dø7, 3 is G7alt, and 6 is Cm9—creating a minor ii–V–i."
                )
            )
        ),
        AcademyLesson(
            id = "rock_soloing_06",
            title = "Rock Guitar Modes, Power Chords & Phrasing",
            genre = "Rock",
            instrument = "Guitar",
            level = "Intermediate",
            durationMinutes = 32,
            keySignature = "E Minor",
            timeSignature = "4/4",
            tempoBpm = 136,
            summary = "Command Dorian, Mixolydian, palm-muted eighth riffs, string bending intonation, and expressive rock solos.",
            theoryDeepDive = "Rock derives its grit from modal riffs and pentatonic bends targeting chord tones. Raise the 6th degree in E minor (C#) to unlock bright, heroic E Dorian solos.",
            practicalExercise = "Alternate palm-muted low-E eighth notes with sharp Em–D–C–D power-chord accents.",
            videoSteps = listOf(
                "Lock palm-muted picking with strict alternate strokes",
                "Contrast minor pentatonic vs. Dorian bright color",
                "Bend accurately a whole step to match target pitch",
                "Build solo climax using motifs and rhythmic space"
            ),
            diagramType = DiagramType.GUITAR_FRETBOARD,
            chords = listOf("E5", "D5", "C5", "B5"),
            demoNotes = listOf(
                NoteEvent(40, 0.0, 1.0, 108, "LH"), NoteEvent(47, 0.0, 1.0, 102, "LH"), NoteEvent(64, 0.0, 0.5, 106, "RH"), NoteEvent(67, 0.5, 0.5, 104, "RH"),
                NoteEvent(50, 2.0, 2.0, 104, "LH"), NoteEvent(69, 2.0, 1.0, 108, "RH"), NoteEvent(71, 3.0, 1.0, 110, "RH"),
                NoteEvent(48, 4.0, 2.0, 104, "LH"), NoteEvent(67, 4.0, 1.0, 104, "RH"), NoteEvent(64, 5.0, 1.0, 100, "RH"),
                NoteEvent(47, 6.0, 2.0, 106, "LH"), NoteEvent(66, 6.0, 2.0, 104, "RH")
            ),
            quiz = listOf(
                QuizQuestion(
                    "Which altered scale degree distinguishes Dorian from Natural Minor?",
                    listOf("Flat 2nd", "Raised 6th", "Flat 5th", "Raised 7th"),
                    1,
                    "Dorian keeps the minor 3rd and flat 7th but raises the 6th degree, giving it a soulful rock/funk sheen."
                )
            )
        ),
        AcademyLesson(
            id = "strings_film_07",
            title = "Orchestral Strings, Violin Bowing & Film Scoring",
            genre = "Film Scoring",
            instrument = "Violin & Strings",
            level = "Master",
            durationMinutes = 48,
            keySignature = "D Minor",
            timeSignature = "3/4",
            tempoBpm = 88,
            summary = "Orchestrate emotional string pads, spiccato ostinatos, cello counter-melodies, and sweeping waltz themes.",
            theoryDeepDive = "Spread low strings widely (octaves and fifths) and pack upper harmonies tightly in violins/violas. Pair legato cantabile melodies with subtle brass swells for cinema-scale depth.",
            practicalExercise = "Compose an 8-measure theme in 3/4 D Minor moving Dm → Bbmaj7 → Gm7 → A7sus4.",
            videoSteps = listOf(
                "Balance string section registers: Bass, Cello, Viola, Violins",
                "Write expressive spiccato eighth-note ostinatos",
                "Shape dramatic crescendos with dynamic arcs (pp → ff)",
                "Apply chromatic mediant modulation (Dm → Fm) for wonder"
            ),
            diagramType = DiagramType.CIRCLE_OF_FIFTHS,
            chords = listOf("Dm", "Bbmaj7", "Gm7", "A7"),
            demoNotes = listOf(
                NoteEvent(38, 0.0, 3.0, 90, "LH"), NoteEvent(62, 0.0, 1.5, 92, "RH"), NoteEvent(65, 1.5, 1.5, 96, "RH"),
                NoteEvent(46, 3.0, 3.0, 88, "LH"), NoteEvent(69, 3.0, 2.0, 100, "RH"), NoteEvent(67, 5.0, 1.0, 92, "RH"),
                NoteEvent(43, 6.0, 3.0, 88, "LH"), NoteEvent(65, 6.0, 1.5, 94, "RH"), NoteEvent(62, 7.5, 1.5, 88, "RH"),
                NoteEvent(45, 9.0, 3.0, 94, "LH"), NoteEvent(64, 9.0, 3.0, 98, "RH")
            ),
            quiz = listOf(
                QuizQuestion(
                    "In orchestral string writing, how should intervals generally be spaced in the low bass register?",
                    listOf("Tight minor seconds", "Wide octaves and fifths", "Cluster chords", "Unpitched only"),
                    1,
                    "Low harmonics clash tightly; wide spacing keeps bass resonant and clean."
                )
            )
        ),
        AcademyLesson(
            id = "sax_woodwinds_08",
            title = "Saxophone Bebop, Trumpet Brass & Woodwind Breath",
            genre = "Jazz",
            instrument = "Saxophone & Brass",
            level = "Advanced",
            durationMinutes = 35,
            keySignature = "Bb Major",
            timeSignature = "4/4",
            tempoBpm = 144,
            summary = "Build diaphragmatic tone support, transposing instrument mastery (Eb/Bb), and nimble bebop phrasing.",
            theoryDeepDive = "Concert Bb sounds as C on Tenor Sax/Trumpet (Bb instruments) and G on Alto Sax (Eb instrument). Add chromatic passing tones on offbeats so chord tones land squarely on strong beats.",
            practicalExercise = "Play the Bb bebop dominant scale (adding natural A) across two octaves with tongued offbeats.",
            videoSteps = listOf(
                "Anchor warm tone with firm corners and relaxed throat",
                "Transpose effortlessly between Concert, Bb, and Eb parts",
                "Connect arpeggios with chromatic bebop enclosures",
                "Practice call-and-response phrasing with piano comping"
            ),
            diagramType = DiagramType.RHYTHM_GRID,
            chords = listOf("Bb6", "G7", "Cm7", "F7"),
            demoNotes = listOf(
                NoteEvent(46, 0.0, 2.0, 88, "LH"), NoteEvent(70, 0.0, 0.5, 94, "RH"), NoteEvent(72, 0.5, 0.5, 96, "RH"), NoteEvent(74, 1.0, 0.5, 100, "RH"), NoteEvent(75, 1.5, 0.5, 92, "RH"),
                NoteEvent(43, 2.0, 2.0, 88, "LH"), NoteEvent(74, 2.0, 0.5, 98, "RH"), NoteEvent(71, 2.5, 0.5, 94, "RH"), NoteEvent(67, 3.0, 1.0, 96, "RH"),
                NoteEvent(48, 4.0, 2.0, 88, "LH"), NoteEvent(67, 4.0, 1.0, 94, "RH"), NoteEvent(70, 5.0, 1.0, 98, "RH"),
                NoteEvent(41, 6.0, 2.0, 90, "LH"), NoteEvent(69, 6.0, 2.0, 98, "RH")
            ),
            quiz = listOf(
                QuizQuestion(
                    "To play a Concert Bb pitch on a Bb Tenor Saxophone or Trumpet, which written note do you read?",
                    listOf("Written C", "Written G", "Written Eb", "Written Ab"),
                    0,
                    "Bb instruments sound a major second lower than written, so written C sounds as Concert Bb."
                )
            )
        ),
        AcademyLesson(
            id = "vocals_bass_09",
            title = "Vocal Control, Harmony Stacks & Bass Pocket",
            genre = "R&B / Soul",
            instrument = "Vocals",
            level = "Intermediate",
            durationMinutes = 29,
            keySignature = "Ab Major",
            timeSignature = "6/8",
            tempoBpm = 76,
            summary = "Train pitch accuracy, vibrato, mixed-voice belt, 3-part vocal harmonies, and silky R&B bass interplay.",
            theoryDeepDive = "Great soul arrangements float warm vocal thirds and sixths above a buoyant 6/8 bass pocket. Relax the jaw and support high phrases with steady lower-rib expansion.",
            practicalExercise = "Sing a slow 6/8 melody on 'ah' in Ab Major while holding sustained guide-tone chords on piano.",
            videoSteps = listOf(
                "Warm up with lip trills and octave sirens",
                "Blend chest and head registers smoothly across the passagio",
                "Stack lush 3-part harmony vocals in parallel thirds",
                "Syncopate vocal melismas around the snare backbeat"
            ),
            diagramType = DiagramType.KEYBOARD_CHORDS,
            chords = listOf("Abmaj7", "Fm9", "Dbmaj7", "Eb11"),
            demoNotes = listOf(
                NoteEvent(44, 0.0, 3.0, 86, "LH"), NoteEvent(68, 0.0, 1.5, 92, "RH"), NoteEvent(72, 1.5, 1.5, 96, "RH"),
                NoteEvent(41, 3.0, 3.0, 86, "LH"), NoteEvent(70, 3.0, 1.5, 94, "RH"), NoteEvent(68, 4.5, 1.5, 90, "RH"),
                NoteEvent(49, 6.0, 3.0, 88, "LH"), NoteEvent(65, 6.0, 1.5, 92, "RH"), NoteEvent(68, 7.5, 1.5, 94, "RH"),
                NoteEvent(51, 9.0, 3.0, 90, "LH"), NoteEvent(67, 9.0, 3.0, 96, "RH")
            ),
            quiz = listOf(
                QuizQuestion(
                    "Which interval is most commonly used above a lead vocal to create warm pop/R&B harmony?",
                    listOf("Major/Minor 3rd", "Minor 2nd", "Tritone", "Minor 9th"),
                    0,
                    "Parallel diatonic thirds track the lead melody smoothly and lock consonant emotional warmth."
                )
            )
        ),
        AcademyLesson(
            id = "production_latin_10",
            title = "Odd Meters, Mixing & Latin Montuno Production",
            genre = "Latin",
            instrument = "Production & DAW",
            level = "Master",
            durationMinutes = 40,
            keySignature = "C Minor",
            timeSignature = "5/4",
            tempoBpm = 116,
            summary = "Conquer 5/4 & 7/8 time signatures, EQ carving, compression glue, and fiery piano montunos in modern DAWs.",
            theoryDeepDive = "Count 5/4 clearly as 3+2 or 2+3 subdivisions. In production, carve mud around 250–400 Hz on pads so lead vocals, percussion transients, and acoustic bass breathe transparently.",
            practicalExercise = "Program a 3+2 groove in 5/4 inside the piano roll, layering tumbao bass with crisp hi-hat velocity accents.",
            videoSteps = listOf(
                "Internalize asymmetrical 3+2 and 2+3 groupings",
                "Layer piano montuno arpeggios locked to clave",
                "Balance low-end kick vs. bass with sidechain & EQ",
                "Export clean MIDI stems and engraved lead sheets"
            ),
            diagramType = DiagramType.RHYTHM_GRID,
            chords = listOf("Cm6", "Fm7", "G7b9", "Cm"),
            demoNotes = listOf(
                NoteEvent(48, 0.0, 1.5, 96, "LH"), NoteEvent(60, 0.0, 0.5, 94, "RH"), NoteEvent(63, 0.5, 0.5, 92, "RH"), NoteEvent(67, 1.0, 0.5, 98, "RH"),
                NoteEvent(55, 1.5, 1.0, 92, "LH"), NoteEvent(69, 2.0, 0.5, 94, "RH"), NoteEvent(67, 2.5, 0.5, 90, "RH"),
                NoteEvent(53, 3.0, 1.0, 96, "LH"), NoteEvent(65, 3.0, 0.5, 94, "RH"), NoteEvent(68, 3.5, 0.5, 98, "RH"),
                NoteEvent(43, 4.0, 1.0, 98, "LH"), NoteEvent(62, 4.0, 1.0, 96, "RH")
            ),
            quiz = listOf(
                QuizQuestion(
                    "Which two-number beat grouping is standard for counting 5/4 time smoothly?",
                    listOf("3+2 or 2+3", "4+4", "3+3", "2+2"),
                    0,
                    "Grouping 5 beats into 3+2 or 2+3 gives asymmetrical meters an effortless, danceable pulse."
                )
            )
        )
    )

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
