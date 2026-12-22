package com.example.data

/**
 * Extended conservatory curriculum covering every genre, every instrument,
 * and progressive Beginner → Intermediate → Advanced tracks (with deep Piano coverage).
 */
internal val extendedAcademyCourses: List<AcademyLesson> = listOf(
    // --- PIANO CLASSICAL (BEGINNER → INTERMEDIATE → ADVANCED) ---
    AcademyLesson(
        id = "piano_classical_beginner_11",
        title = "Piano Foundations: Posture, Hand Arch & Triads",
        genre = "Classical",
        instrument = "Piano & Keys",
        level = "Beginner",
        durationMinutes = 35,
        keySignature = "C Major",
        timeSignature = "4/4",
        tempoBpm = 72,
        summary = "Build tension-free posture, curved five-finger technique, note reading on both staves, and clean C/F/G primary triads.",
        theoryDeepDive = """
            1. Relaxed Weight & Curved Hand Frame
            Imagine holding a soft tennis ball inside your palm—knuckles gently rounded, wrist level with your forearm, and shoulders dropped. Sound comes from arm weight releasing naturally into the keybed, never stiff finger poking.

            2. Five-Finger Landmarks & Primary Triads
            Start with thumb (1) on Middle C (C4), playing C–D–E–F–G with fingers 1–2–3–4–5. Build your first three essential chords—C (I), F (IV), and G (V)—using root–3rd–5th.

            3. Smooth Switching via Inversions
            Instead of jumping across the keyboard from C to F, keep C on the bottom and move E→F and G→A (C – F/C – G/B – C). Minimal motion creates singing phrasing and zero missed notes.
        """.trimIndent(),
        practicalExercise = "Play C–D–E–F–G–F–E–D–C hands separately at 68 BPM with legato warmth, then practice C → F/C → G/B → C chord inversions 8 times smoothly.",
        videoSteps = listOf(
            "Check bench height, relaxed shoulders, and balanced rounded hand frame",
            "Find Middle C (C4) and master 5-finger legato patterns hands separately",
            "Map treble and bass clef landmarks: Middle C, Treble G, Bass F",
            "Play root-position C, F, and G triads with clean even tone",
            "Voice-lead smoothly using C → F/C → G/B → C inversions",
            "Combine both hands slowly at 72 BPM with gentle phrase taper"
        ),
        diagramType = DiagramType.KEYBOARD_CHORDS,
        chords = listOf("C", "F/C", "G/B", "C"),
        demoNotes = listOf(
            NoteEvent(48, 0.0, 2.0, 82, "LH"), NoteEvent(60, 0.0, 1.0, 86, "RH"), NoteEvent(64, 1.0, 1.0, 88, "RH"),
            NoteEvent(48, 2.0, 2.0, 82, "LH"), NoteEvent(65, 2.0, 1.0, 90, "RH"), NoteEvent(69, 3.0, 1.0, 88, "RH"),
            NoteEvent(47, 4.0, 2.0, 84, "LH"), NoteEvent(62, 4.0, 1.0, 88, "RH"), NoteEvent(67, 5.0, 1.0, 90, "RH"),
            NoteEvent(48, 6.0, 2.0, 88, "LH"), NoteEvent(60, 6.0, 2.0, 90, "RH"), NoteEvent(64, 6.0, 2.0, 84, "RH")
        ),
        quiz = listOf(
            QuizQuestion(
                "Which fingers play C–D–E–F–G in a right-hand C Major five-finger position?",
                listOf("1–2–3–4–5", "5–4–3–2–1", "1–1–2–3–4", "2–3–4–5–1"),
                0,
                "Right hand thumb (1) anchors on C up to pinky (5) on G for balanced control."
            ),
            QuizQuestion(
                "Where should piano power primarily come from?",
                listOf("Stiff locked wrists", "Natural arm weight transferred through curved fingers", "Raised tense shoulders", "Hitting only black keys"),
                1,
                "Relaxed arm weight yields a warm, full concert tone without fatigue or injury."
            )
        )
    ),
    AcademyLesson(
        id = "piano_classical_inter_12",
        title = "Piano Scales, Arpeggios & Hanon Fluency",
        genre = "Classical",
        instrument = "Piano & Keys",
        level = "Intermediate",
        durationMinutes = 42,
        keySignature = "G Major",
        timeSignature = "4/4",
        tempoBpm = 84,
        summary = "Achieve silky thumb-under crossings, two-octave major/minor scales, flowing arpeggios, and balanced two-hand independence.",
        theoryDeepDive = """
            1. Seamless Thumb-Under Crossings
            Prepare your thumb early while finger 3 plays—glide it quietly beneath the palm without twisting the elbow outward. Listen for zero volume bumps at every crossing point.

            2. Standard Fingering Families
            C, G, D, A, and E Major all share the classic 1–2–3–1–2–3–4–5 right-hand pattern. Grouping scales by fingering family cuts memorization time in half across all 12 keys.

            3. Arpeggio Rotation & Wrist Circles
            Shape flowing forearm circles across 1–2–3–5 arpeggios so every octave connects effortlessly like water.
        """.trimIndent(),
        practicalExercise = "Play G Major and E Harmonic Minor two octaves slowly at 80 BPM: quarter notes, then eighth notes, then broken arpeggios with soft pedal lift on each chord.",
        videoSteps = listOf(
            "Warm up wrists and fingers with gentle five-note legato slurs",
            "Practice silent thumb-under prep across C–D–E–F crossings",
            "Master two-octave G Major scale hands separately then together",
            "Add E Harmonic Minor noting the raised leading tone D#",
            "Shape flowing forearm circles for smooth two-octave arpeggios",
            "Play dynamic crescendos ascending and calm decrescendos descending"
        ),
        diagramType = DiagramType.KEYBOARD_CHORDS,
        chords = listOf("G", "Em", "C", "D7", "G"),
        demoNotes = listOf(
            NoteEvent(43, 0.0, 2.0, 82, "LH"), NoteEvent(67, 0.0, 0.5, 86, "RH"), NoteEvent(69, 0.5, 0.5, 86, "RH"), NoteEvent(71, 1.0, 0.5, 88, "RH"), NoteEvent(72, 1.5, 0.5, 90, "RH"),
            NoteEvent(40, 2.0, 2.0, 84, "LH"), NoteEvent(74, 2.0, 0.5, 90, "RH"), NoteEvent(76, 2.5, 0.5, 92, "RH"), NoteEvent(78, 3.0, 0.5, 92, "RH"), NoteEvent(79, 3.5, 0.5, 96, "RH"),
            NoteEvent(48, 4.0, 2.0, 86, "LH"), NoteEvent(76, 4.0, 0.5, 90, "RH"), NoteEvent(72, 4.5, 0.5, 88, "RH"), NoteEvent(67, 5.0, 0.5, 86, "RH"), NoteEvent(64, 5.5, 0.5, 86, "RH"),
            NoteEvent(50, 6.0, 2.0, 88, "LH"), NoteEvent(66, 6.0, 0.5, 88, "RH"), NoteEvent(69, 6.5, 0.5, 90, "RH"), NoteEvent(72, 7.0, 0.5, 92, "RH"), NoteEvent(71, 7.5, 0.5, 88, "RH"),
            NoteEvent(43, 8.0, 4.0, 90, "LH"), NoteEvent(67, 8.0, 4.0, 92, "RH"), NoteEvent(71, 8.0, 4.0, 86, "RH")
        ),
        quiz = listOf(
            QuizQuestion(
                "Which key signature matches G Major?",
                listOf("One sharp (F#)", "Two flats (Bb, Eb)", "Three sharps", "No sharps or flats"),
                0,
                "G Major raises only F to F# so the leading tone sits a half-step below G."
            )
        )
    ),
    AcademyLesson(
        id = "piano_classical_adv_13",
        title = "Romantic Rubato, Voicing & Half-Pedaling",
        genre = "Classical",
        instrument = "Piano & Keys",
        level = "Advanced",
        durationMinutes = 46,
        keySignature = "C# Minor",
        timeSignature = "3/4",
        tempoBpm = 70,
        summary = "Bring melodies to life with Chopin-inspired rubato, singing pinky voicing over whispered accompaniments, and half-damper pedaling.",
        theoryDeepDive = """
            1. Two Layers Inside One Hand
            When your right hand plays both a melody note and inner harmony notes, release inner weight softly while allowing arm weight to sink cleanly into the melody finger.

            2. Musical Rubato (Stolen Time)
            Keep your left-hand waltz pulse breathing steadily while the right-hand melody leans forward slightly into emotional peaks and relaxes gently at cadences.

            3. Half-Pedal & Syncopated Pedaling
            Change damper pedal just AFTER pressing the new bass note so harmonies never blur together. Use shallow half-pedaling during chromatic inner lines.
        """.trimIndent(),
        practicalExercise = "Play a slow 3/4 nocturne phrase in C# Minor holding the bass softly (p) while projecting the upper melody (mf) with singing syncopated pedal changes on beat 1.",
        videoSteps = listOf(
            "Balance melody finger (mf) against soft inner harmony (pp)",
            "Anchor steady left-hand 3/4 waltz pulse before adding rubato",
            "Practice clean syncopated damper pedal changes on every harmony shift",
            "Apply expressive half-pedaling through chromatic passing lines",
            "Shape long 4-bar phrases toward one golden emotional apex",
            "Perform complete nocturne excerpt with lingering tonic resolution"
        ),
        diagramType = DiagramType.CIRCLE_OF_FIFTHS,
        chords = listOf("C#m", "A", "F#m7", "G#7", "C#m"),
        demoNotes = listOf(
            NoteEvent(49, 0.0, 3.0, 74, "LH"), NoteEvent(56, 1.0, 1.0, 62, "LH"), NoteEvent(61, 2.0, 1.0, 60, "LH"), NoteEvent(71, 0.0, 1.5, 96, "RH"), NoteEvent(68, 1.5, 1.5, 90, "RH"),
            NoteEvent(45, 3.0, 3.0, 72, "LH"), NoteEvent(52, 4.0, 1.0, 62, "LH"), NoteEvent(61, 5.0, 1.0, 60, "LH"), NoteEvent(73, 3.0, 2.0, 98, "RH"), NoteEvent(71, 5.0, 1.0, 88, "RH"),
            NoteEvent(42, 6.0, 3.0, 74, "LH"), NoteEvent(57, 7.0, 1.0, 62, "LH"), NoteEvent(64, 8.0, 1.0, 60, "LH"), NoteEvent(69, 6.0, 1.5, 94, "RH"), NoteEvent(68, 7.5, 1.5, 88, "RH"),
            NoteEvent(44, 9.0, 3.0, 78, "LH"), NoteEvent(56, 10.0, 1.0, 64, "LH"), NoteEvent(63, 11.0, 1.0, 62, "LH"), NoteEvent(68, 9.0, 2.0, 96, "RH"), NoteEvent(66, 11.0, 1.0, 88, "RH"),
            NoteEvent(49, 12.0, 3.0, 80, "LH"), NoteEvent(61, 12.0, 3.0, 68, "LH"), NoteEvent(68, 12.0, 3.0, 94, "RH"), NoteEvent(73, 12.0, 3.0, 98, "RH")
        ),
        quiz = listOf(
            QuizQuestion(
                "When should your foot change the damper pedal in syncopated pedaling?",
                listOf("Before lifting the previous bar", "Just after striking the new bass note", "Only at the end of the song", "Never during 3/4 time"),
                1,
                "Pressing the pedal slightly after the new harmony sounds catches the fresh bass while clearing the previous chord."
            )
        )
    ),

    // --- GOSPEL PIANO (BEGINNER & ADVANCED) ---
    AcademyLesson(
        id = "gospel_piano_beginner_14",
        title = "Gospel Piano Foundations: Warm 7ths & Talk Music",
        genre = "Gospel",
        instrument = "Piano & Keys",
        level = "Beginner",
        durationMinutes = 36,
        keySignature = "Ab Major",
        timeSignature = "4/4",
        tempoBpm = 70,
        summary = "Learn soulful Ab Major talk-music voicings, soft sus2 swells, grace-note slides, and warm church chord transitions.",
        theoryDeepDive = """
            1. The Soul of Gospel Talk Music
            Keep left-hand open 5ths (root–5th) rich and unhurried while right-hand adds gentle 9ths, sus2, and major 7ths above. Breathe between chords—silence creates reverence and emotional depth.

            2. Essential Beginner Gospel Moves
            Move softly through Abmaj9 → Fm9 → Dbmaj9 → Eb11. Sliding a half-step grace note from B→C on top of Abmaj9 instantly unlocks authentic gospel phrasing.
        """.trimIndent(),
        practicalExercise = "Loop Abmaj9 → Fm9 → Dbmaj9 → Eb11 at 68 BPM using soft broken arpeggios and gentle swells before every chord resolution.",
        videoSteps = listOf(
            "Build open left-hand root + 5th foundations in Ab Major",
            "Layer glowing maj9 and add2 right-hand colors",
            "Add delicate grace-note slides (B→C, Eb→F) on melody tops",
            "Practice smooth I → vi → IV → V11 worship progressions",
            "Control velvet soft dynamics suitable for spoken reflection",
            "Play complete 4-bar gospel talk-music meditation loop"
        ),
        diagramType = DiagramType.KEYBOARD_CHORDS,
        chords = listOf("Abmaj9", "Fm9", "Dbmaj9", "Eb11"),
        demoNotes = listOf(
            NoteEvent(44, 0.0, 4.0, 78, "LH"), NoteEvent(51, 0.0, 4.0, 70, "LH"), NoteEvent(60, 0.0, 3.0, 86, "RH"), NoteEvent(67, 0.5, 3.0, 88, "RH"), NoteEvent(70, 1.0, 2.5, 84, "RH"),
            NoteEvent(41, 4.0, 4.0, 78, "LH"), NoteEvent(48, 4.0, 4.0, 70, "LH"), NoteEvent(60, 4.0, 3.0, 84, "RH"), NoteEvent(63, 4.5, 3.0, 86, "RH"), NoteEvent(67, 5.0, 2.5, 88, "RH"),
            NoteEvent(49, 8.0, 4.0, 80, "LH"), NoteEvent(56, 8.0, 4.0, 70, "LH"), NoteEvent(60, 8.0, 3.0, 86, "RH"), NoteEvent(65, 8.5, 3.0, 88, "RH"), NoteEvent(68, 9.0, 2.5, 86, "RH"),
            NoteEvent(51, 12.0, 4.0, 82, "LH"), NoteEvent(58, 12.0, 4.0, 72, "LH"), NoteEvent(61, 12.0, 3.0, 84, "RH"), NoteEvent(65, 12.5, 3.0, 86, "RH"), NoteEvent(68, 13.0, 2.5, 88, "RH")
        ),
        quiz = listOf(
            QuizQuestion(
                "What makes Eb11 sound lush and unresolved in gospel progressions?",
                listOf("It stacks the IV triad (Db) over the V bass (Eb)", "It removes all chord tones", "It uses only one note", "It omits the bass note"),
                0,
                "Playing a Db major triad over an Eb bass creates the warm suspended 11th sound beloved in modern gospel."
            )
        )
    ),
    AcademyLesson(
        id = "gospel_piano_adv_15",
        title = "Gospel 7–3–6, Diminished Passing & Shout Runs",
        genre = "Gospel",
        instrument = "Piano & Keys",
        level = "Advanced",
        durationMinutes = 48,
        keySignature = "Db Major",
        timeSignature = "4/4",
        tempoBpm = 80,
        summary = "Command iconic 7–3–6–2–5–1 gospel reharmonizations, chromatic diminished walks, altered dominants, and silky pentatonic runs.",
        theoryDeepDive = """
            1. The Iconic 7–3–6 Movement
            To reach the vi chord (Bbm9) with breathtaking emotion, precede it with its own minor ii–V: Cm7b5 (7) → F7alt (3) → Bbm9 (6).

            2. Diminished Passing Bridges
            Connect any whole-step upward bass movement using a diminished 7th passing chord a half-step below the destination (e.g., Db → D°7 → Ebm9 → E°7 → Fm11).

            3. Right-Hand Sparkling Runs
            Weave Ab major pentatonic clusters down into soft maj9 landings for classic Hammond/piano fills.
        """.trimIndent(),
        practicalExercise = "Loop Dbmaj9 → D°7 → Ebm9 → E°7 → Fm11 → Cm7b5 → F7#9b13 → Bbm9 → Eb13 → Ab11 → Dbmaj9 slowly at 76 BPM in Db Major, then transpose up a half-step to D Major.",
        videoSteps = listOf(
            "Build lush Db Major two-handed quartal and maj9 chords",
            "Insert Cm7b5 → F7alt leading strongly into Bbm9 (7–3–6)",
            "Bridge diatonic steps with chromatic D°7 and E°7 passing chords",
            "Resolve cleanly through Eb13 → Ab11 → Dbmaj9 turnaround",
            "Add crisp pentatonic grace fills between held vocal phrases",
            "Practice full gospel progression smoothly at relaxed 80 BPM"
        ),
        diagramType = DiagramType.KEYBOARD_CHORDS,
        chords = listOf("Dbmaj9", "Cm7b5", "F7alt", "Bbm9", "Eb13", "Ab11", "Dbmaj9"),
        demoNotes = listOf(
            NoteEvent(49, 0.0, 2.0, 82, "LH"), NoteEvent(60, 0.0, 2.0, 86, "RH"), NoteEvent(63, 0.0, 2.0, 88, "RH"), NoteEvent(68, 0.0, 2.0, 90, "RH"),
            NoteEvent(48, 2.0, 2.0, 84, "LH"), NoteEvent(58, 2.0, 2.0, 86, "RH"), NoteEvent(63, 2.0, 2.0, 88, "RH"), NoteEvent(66, 2.0, 2.0, 90, "RH"),
            NoteEvent(41, 4.0, 2.0, 86, "LH"), NoteEvent(59, 4.0, 2.0, 88, "RH"), NoteEvent(63, 4.0, 2.0, 90, "RH"), NoteEvent(68, 4.0, 2.0, 92, "RH"),
            NoteEvent(46, 6.0, 2.0, 84, "LH"), NoteEvent(56, 6.0, 2.0, 86, "RH"), NoteEvent(60, 6.0, 2.0, 88, "RH"), NoteEvent(65, 6.0, 2.0, 90, "RH"),
            NoteEvent(51, 8.0, 2.0, 86, "LH"), NoteEvent(59, 8.0, 2.0, 86, "RH"), NoteEvent(63, 8.0, 2.0, 90, "RH"), NoteEvent(67, 8.0, 2.0, 92, "RH"),
            NoteEvent(44, 10.0, 2.0, 86, "LH"), NoteEvent(58, 10.0, 2.0, 86, "RH"), NoteEvent(61, 10.0, 2.0, 88, "RH"), NoteEvent(66, 10.0, 2.0, 90, "RH"),
            NoteEvent(49, 12.0, 4.0, 90, "LH"), NoteEvent(60, 12.0, 4.0, 88, "RH"), NoteEvent(65, 12.0, 4.0, 92, "RH"), NoteEvent(68, 12.0, 4.0, 90, "RH")
        ),
        quiz = listOf(
            QuizQuestion(
                "In a 7–3–6 gospel progression in Db Major, which chord functions as the '3'?",
                listOf("F7alt (altered dominant)", "Gmaj7", "Cmaj7", "Bb7"),
                0,
                "F7alt resolves powerfully up a fourth to the relative minor chord Bbm9 (the '6')."
            )
        )
    ),

    // --- BLUES (PIANO BEGINNER & GUITAR INTERMEDIATE) ---
    AcademyLesson(
        id = "blues_piano_beginner_16",
        title = "12-Bar Blues Piano: Shuffle, Shells & Crushed 3rds",
        genre = "Blues",
        instrument = "Piano & Keys",
        level = "Beginner",
        durationMinutes = 34,
        keySignature = "Bb Major",
        timeSignature = "12/8",
        tempoBpm = 78,
        summary = "Groove through authentic 12-bar blues using left-hand shuffle boogie patterns, crushed blue-note slides, and dominant 7th voicings.",
        theoryDeepDive = """
            1. The Blues Tension Secret
            Unlike classical harmony, blues places dominant 7th chords on I, IV, AND V (Bb7, Eb7, F7). That soulful friction between minor pentatonic melodies and major 3rds creates the unmistakable blues cry.

            2. Crushing the Minor 3rd into Major 3rd
            Slide finger 2 off Db directly onto D natural while holding F and Ab above—instant smoky piano tone.
        """.trimIndent(),
        practicalExercise = "Loop 4 bars of Bb7 → 2 bars Eb7 → 2 bars Bb7 → F7 → Eb7 → Bb7 → F7 with a relaxed triplet shuffle feel at 76 BPM.",
        videoSteps = listOf(
            "Count relaxed 12/8 triplet swing pulse (ONE-and-a TWO-and-a)",
            "Master steady left-hand root-5th/root-6th blues shuffle ostinato",
            "Play compact Bb7, Eb7, and F7 right-hand guide-tone shapes",
            "Add soulful crushed blue-note slides (Db→D and Gb→G)",
            "Call-and-response solo using Bb minor pentatonic + blue note (E)",
            "Nail the classic V–IV–I–V7 turnaround cleanly"
        ),
        diagramType = DiagramType.KEYBOARD_CHORDS,
        chords = listOf("Bb7", "Eb7", "Bb7", "F7", "Eb7", "Bb7"),
        demoNotes = listOf(
            NoteEvent(46, 0.0, 2.0, 86, "LH"), NoteEvent(56, 0.0, 1.5, 86, "RH"), NoteEvent(62, 0.0, 1.5, 90, "RH"), NoteEvent(65, 1.0, 1.0, 92, "RH"),
            NoteEvent(51, 2.0, 2.0, 88, "LH"), NoteEvent(61, 2.0, 1.5, 86, "RH"), NoteEvent(67, 2.0, 1.5, 92, "RH"), NoteEvent(70, 3.0, 1.0, 90, "RH"),
            NoteEvent(46, 4.0, 2.0, 86, "LH"), NoteEvent(56, 4.0, 1.5, 86, "RH"), NoteEvent(61, 4.0, 0.4, 84, "RH"), NoteEvent(62, 4.4, 1.6, 94, "RH"),
            NoteEvent(53, 6.0, 2.0, 90, "LH"), NoteEvent(63, 6.0, 1.5, 88, "RH"), NoteEvent(69, 6.0, 1.5, 94, "RH"),
            NoteEvent(51, 8.0, 2.0, 88, "LH"), NoteEvent(61, 8.0, 1.5, 88, "RH"), NoteEvent(67, 8.0, 1.5, 92, "RH"),
            NoteEvent(46, 10.0, 2.0, 92, "LH"), NoteEvent(62, 10.0, 2.0, 92, "RH"), NoteEvent(65, 10.0, 2.0, 90, "RH")
        ),
        quiz = listOf(
            QuizQuestion(
                "Which chord quality typically sits on I, IV, and V in a standard 12-bar blues?",
                listOf("Dominant 7th", "Diminished triad", "Augmented triad", "Major 7th"),
                0,
                "Dominant 7th chords on all three primary degrees create the classic gritty blues harmony."
            )
        )
    ),
    AcademyLesson(
        id = "blues_guitar_inter_17",
        title = "Blues Guitar Bends, Double-Stops & Turnarounds",
        genre = "Blues",
        instrument = "Guitar",
        level = "Intermediate",
        durationMinutes = 38,
        keySignature = "A Major",
        timeSignature = "12/8",
        tempoBpm = 80,
        summary = "Master expressive whole-step string bends, vibrato control, major/minor pentatonic blending, and classic chromatic turnarounds.",
        theoryDeepDive = """
            1. Mixing Minor & Major Pentatonic
            Over A7, play A minor pentatonic for grit and slide into the major 3rd (C#) or major 6th (F#) right on chord hits for B.B. King sweetness.

            2. Clean Pitch-Accurate Bends
            Always reinforce your ring finger bend with middle and index fingers behind it, listening closely until the bent note matches the target fret cleanly.
        """.trimIndent(),
        practicalExercise = "Practice A7–D7–E7 slow blues phrases targeting exact chord tones on beat 1 of every bar change, ending with the descending chromatic turnaround on strings 1 and 3.",
        videoSteps = listOf(
            "Lock Box 1 A minor pentatonic across frets 5–8",
            "Practice reinforced whole-step bends with relaxed wrist vibrato",
            "Blend sweet major 3rd (C#) over the I chord hit",
            "Play soulful double-stop thirds moving up toward D7",
            "Add space and vocal phrasing between licks",
            "Nail the descending A7 turnaround into bar 1"
        ),
        diagramType = DiagramType.GUITAR_FRETBOARD,
        chords = listOf("A7", "D7", "A7", "E7", "D7", "A7"),
        demoNotes = listOf(
            NoteEvent(45, 0.0, 2.0, 86, "LH"), NoteEvent(64, 0.0, 1.0, 92, "RH"), NoteEvent(67, 1.0, 1.0, 94, "RH"),
            NoteEvent(50, 2.0, 2.0, 88, "LH"), NoteEvent(66, 2.0, 1.0, 92, "RH"), NoteEvent(69, 3.0, 1.0, 94, "RH"),
            NoteEvent(45, 4.0, 2.0, 86, "LH"), NoteEvent(61, 4.0, 1.0, 90, "RH"), NoteEvent(64, 5.0, 1.0, 92, "RH"),
            NoteEvent(52, 6.0, 2.0, 90, "LH"), NoteEvent(68, 6.0, 1.0, 96, "RH"), NoteEvent(71, 7.0, 1.0, 94, "RH"),
            NoteEvent(45, 8.0, 4.0, 92, "LH"), NoteEvent(61, 8.0, 4.0, 90, "RH"), NoteEvent(64, 8.0, 4.0, 92, "RH")
        ),
        quiz = listOf(
            QuizQuestion(
                "What note should you blend into A minor pentatonic over A7 for a brighter vocal sweetness?",
                listOf("C# (major 3rd)", "Bb", "D#", "G#"),
                0,
                "Sliding briefly from C to C# resolves into the major 3rd of A7 with classic blues warmth."
            )
        )
    ),

    // --- HIP-HOP & NEO-SOUL KEYS ---
    AcademyLesson(
        id = "hiphop_neosoul_inter_18",
        title = "Hip-Hop Boom-Bap, Minor 9th Loops & Pocket",
        genre = "Hip-Hop",
        instrument = "Piano & Keys",
        level = "Intermediate",
        durationMinutes = 36,
        keySignature = "Eb Minor",
        timeSignature = "4/4",
        tempoBpm = 88,
        summary = "Craft golden-era dusty keys, Rhodes minor 11th voicings, J Dilla-style unquantized pocket, and hypnotic 4-bar sampling loops.",
        theoryDeepDive = """
            1. Minor 9th & Minor 11th Nostalgia
            Stack root–b3–5–b7–9–11 across two hands softly. Dropping the velocity on middle voices makes chords sound velvety like vintage vinyl Rhodes records.

            2. Living Slightly Behind the Grid
            Push snares and warm chord stabs 10–25ms behind exact downbeats while keeping the kick grounded—instant head-nodding groove.
        """.trimIndent(),
        practicalExercise = "Loop Ebm9 → Bmaj7#11 → Abm9 → Bb7alt at 86 BPM. Accent offbeat 'and' of beat 2 with gentle velocity variation.",
        videoSteps = listOf(
            "Build velvety Ebm9 and Abm9 two-handed Rhodes voicings",
            "Introduce floating Bmaj7#11 modal color on bar 2",
            "Apply relaxed velocity tapering across top chord extensions",
            "Layer syncopated laid-back bass hits behind the snare",
            "Carve gentle low-mid space for drums and lead vocals",
            "Repeat hypnotic 4-bar boom-bap loop at 88 BPM"
        ),
        diagramType = DiagramType.KEYBOARD_CHORDS,
        chords = listOf("Ebm9", "Bmaj7", "Abm9", "Bb7alt"),
        demoNotes = listOf(
            NoteEvent(39, 0.0, 2.0, 82, "LH"), NoteEvent(54, 0.0, 2.0, 84, "RH"), NoteEvent(58, 0.0, 2.0, 86, "RH"), NoteEvent(61, 0.0, 2.0, 86, "RH"), NoteEvent(65, 0.5, 1.5, 90, "RH"),
            NoteEvent(47, 2.0, 2.0, 84, "LH"), NoteEvent(54, 2.0, 2.0, 84, "RH"), NoteEvent(59, 2.0, 2.0, 86, "RH"), NoteEvent(63, 2.0, 2.0, 88, "RH"), NoteEvent(66, 2.5, 1.5, 90, "RH"),
            NoteEvent(44, 4.0, 2.0, 82, "LH"), NoteEvent(51, 4.0, 2.0, 82, "RH"), NoteEvent(58, 4.0, 2.0, 86, "RH"), NoteEvent(61, 4.0, 2.0, 88, "RH"), NoteEvent(63, 4.5, 1.5, 90, "RH"),
            NoteEvent(46, 6.0, 2.0, 86, "LH"), NoteEvent(56, 6.0, 2.0, 86, "RH"), NoteEvent(62, 6.0, 2.0, 88, "RH"), NoteEvent(65, 6.0, 2.0, 92, "RH")
        ),
        quiz = listOf(
            QuizQuestion(
                "Why do hip-hop producers deliberately nudge snares or chords slightly behind the exact grid?",
                listOf("To create relaxed human pocket and swing", "To break tempo completely", "To lower volume to zero", "To remove bass notes"),
                0,
                "Micro-timing offsets create the warm, head-nodding groove popularized by classic beatmakers."
            )
        )
    ),

    // --- ELECTRONIC (BEGINNER & ADVANCED) ---
    AcademyLesson(
        id = "electronic_beginner_19",
        title = "Electronic Synthesis, Supersaws & Chord Drops",
        genre = "Electronic",
        instrument = "Production & DAW",
        level = "Beginner",
        durationMinutes = 32,
        keySignature = "F Minor",
        timeSignature = "4/4",
        tempoBpm = 94,
        summary = "Understand oscillators, low-pass filter sweeps, sidechain pumping, and euphoric minor chord progressions for electronic tracks.",
        theoryDeepDive = """
            1. The Four Synth Building Blocks
            Oscillator (tone shape: saw, square, sine), Filter (brightness control), Envelope (ADSR shape), and LFO (rhythmic movement). Start every sound from a clean init patch and sculpt purposefully.

            2. Wide Anthemic Chords
            Play Fm7 → Dbmaj7 → Ab → Eb/G spreading bass low, middle muted, and bright upper 3rds/7ths soaring above the kick.
        """.trimIndent(),
        practicalExercise = "Program Fm7 → Dbmaj7 → Ab → Eb/G with a warm filter sweep opening across 4 bars while gently ducking the pad on every kick hit.",
        videoSteps = listOf(
            "Compare sine, triangle, square, and saw oscillator harmonics",
            "Sculpt pluck vs. pad sounds using Attack, Decay, Sustain, Release",
            "Build soaring Fm7 → Dbmaj7 → Ab → Eb/G chord voicings",
            "Sweep a low-pass filter gradually to create dramatic build tension",
            "Apply subtle sidechain pumping locked to kick drum beats",
            "Balance sub-bass mono center with wide stereo synth layers"
        ),
        diagramType = DiagramType.RHYTHM_GRID,
        chords = listOf("Fm7", "Dbmaj7", "Ab", "Eb/G"),
        demoNotes = listOf(
            NoteEvent(41, 0.0, 2.0, 88, "LH"), NoteEvent(60, 0.0, 2.0, 86, "RH"), NoteEvent(63, 0.0, 2.0, 90, "RH"), NoteEvent(68, 0.0, 2.0, 92, "RH"),
            NoteEvent(49, 2.0, 2.0, 88, "LH"), NoteEvent(60, 2.0, 2.0, 86, "RH"), NoteEvent(65, 2.0, 2.0, 90, "RH"), NoteEvent(68, 2.0, 2.0, 92, "RH"),
            NoteEvent(44, 4.0, 2.0, 88, "LH"), NoteEvent(60, 4.0, 2.0, 88, "RH"), NoteEvent(63, 4.0, 2.0, 90, "RH"), NoteEvent(68, 4.0, 2.0, 94, "RH"),
            NoteEvent(43, 6.0, 2.0, 90, "LH"), NoteEvent(58, 6.0, 2.0, 86, "RH"), NoteEvent(63, 6.0, 2.0, 90, "RH"), NoteEvent(67, 6.0, 2.0, 92, "RH")
        ),
        quiz = listOf(
            QuizQuestion(
                "Which ADSR parameter shapes how quickly a sound swells in after you press a key?",
                listOf("Attack", "Sustain", "Release", "Detune"),
                0,
                "Short attack yields punchy plucks; slow attack creates smooth ambient synth pads."
            )
        )
    ),
    AcademyLesson(
        id = "electronic_adv_20",
        title = "Progressive Electronic Harmony & Polyrhythmic Arps",
        genre = "Electronic",
        instrument = "Production & DAW",
        level = "Advanced",
        durationMinutes = 42,
        keySignature = "D Minor",
        timeSignature = "4/4",
        tempoBpm = 96,
        summary = "Design hypnotic 3-against-4 arpeggiators, modal suspended tension, stereo ping-pong delays, and filmic drop transitions.",
        theoryDeepDive = """
            1. 3-Step Arps Over 4/4 Time
            A repeating 3-note melodic motif over a steady 4/4 kick shifts accents across every bar, naturally creating mesmerizing motion without adding extra instruments.

            2. Dorian Lift
            Raise the 6th degree of D Minor (B natural instead of Bb) for uplifting house/melodic techno euphoria.
        """.trimIndent(),
        practicalExercise = "Loop Dm9 → G13/D → Bbmaj7#11 → A7sus4 while running a 3-note arpeggiator over a steady four-on-the-floor pulse.",
        videoSteps = listOf(
            "Build lush D Dorian progressions using raised major 6th (B natural)",
            "Layer repeating 3-note arpeggio figures against 4/4 groove",
            "Anchor sub-bass pedal tone on D underneath shifting upper chords",
            "Create evolving tension with resonance automation before drop",
            "Apply stereo ping-pong delay tuned cleanly to dotted eighths",
            "Contrast stripped breakdown chords with full energized chorus"
        ),
        diagramType = DiagramType.RHYTHM_GRID,
        chords = listOf("Dm9", "G13/D", "Bbmaj7", "A7sus4"),
        demoNotes = listOf(
            NoteEvent(38, 0.0, 2.0, 88, "LH"), NoteEvent(60, 0.0, 0.5, 86, "RH"), NoteEvent(64, 0.5, 0.5, 88, "RH"), NoteEvent(69, 1.0, 0.5, 92, "RH"), NoteEvent(64, 1.5, 0.5, 86, "RH"),
            NoteEvent(38, 2.0, 2.0, 88, "LH"), NoteEvent(59, 2.0, 0.5, 86, "RH"), NoteEvent(64, 2.5, 0.5, 90, "RH"), NoteEvent(67, 3.0, 0.5, 92, "RH"), NoteEvent(64, 3.5, 0.5, 88, "RH"),
            NoteEvent(46, 4.0, 2.0, 88, "LH"), NoteEvent(62, 4.0, 0.5, 88, "RH"), NoteEvent(65, 4.5, 0.5, 90, "RH"), NoteEvent(69, 5.0, 0.5, 94, "RH"), NoteEvent(65, 5.5, 0.5, 88, "RH"),
            NoteEvent(45, 6.0, 2.0, 90, "LH"), NoteEvent(62, 6.0, 1.0, 90, "RH"), NoteEvent(64, 7.0, 1.0, 92, "RH")
        ),
        quiz = listOf(
            QuizQuestion(
                "Which note turns D Natural Minor into uplifting D Dorian?",
                listOf("B natural (major 6th)", "F# (major 3rd)", "Eb (b2)", "Ab (b5)"),
                0,
                "Dorian keeps the minor 3rd (F) while lifting the 6th degree to B natural."
            )
        )
    ),

    // --- R&B / SOUL KEYS (ADVANCED) ---
    AcademyLesson(
        id = "rnb_keys_adv_21",
        title = "Neo-Soul Piano: Upper-Structure 9/11/13 Voicings",
        genre = "R&B / Soul",
        instrument = "Piano & Keys",
        level = "Advanced",
        durationMinutes = 44,
        keySignature = "E Major",
        timeSignature = "4/4",
        tempoBpm = 76,
        summary = "Unlock silky D'Angelo and H.E.R.-style chord stacks, chromatic parallel minor 9ths, hammer-on grace chords, and velvet pocket.",
        theoryDeepDive = """
            1. Planing Parallel Minor 9ths
            Sliding one rich minor 9th grip up or down chromatically (e.g., G#m9 → Gm9 → F#m9) gives neo-soul its dreamy floating harmony.

            2. Polychord Shortcut
            Play a G# minor triad in your right hand above an E major root+7th in your left hand—you immediately have a glowing Emaj9!
        """.trimIndent(),
        practicalExercise = "Glide smoothly across Emaj9 → C#m11 → F#m9 → Gm9 → G#m9 → B13sus4 at 74 BPM, rolling each right-hand chord gently upward.",
        videoSteps = listOf(
            "Build radiant Emaj9 using a G# minor triad over E+D#",
            "Drop cleanly into stacked C#m11 quartal harmony",
            "Glide chromatically through F#m9 → Gm9 → G#m9",
            "Softly roll top notes upward like classic electric piano phrasing",
            "Anchor airy B13sus4 before looping back softly to tonic",
            "Practice gentle behind-the-beat harmonic comping"
        ),
        diagramType = DiagramType.KEYBOARD_CHORDS,
        chords = listOf("Emaj9", "C#m11", "F#m9", "B13sus4"),
        demoNotes = listOf(
            NoteEvent(40, 0.0, 2.0, 82, "LH"), NoteEvent(59, 0.0, 2.0, 82, "RH"), NoteEvent(63, 0.2, 1.8, 86, "RH"), NoteEvent(66, 0.4, 1.6, 88, "RH"), NoteEvent(68, 0.6, 1.4, 92, "RH"),
            NoteEvent(49, 2.0, 2.0, 82, "LH"), NoteEvent(59, 2.0, 2.0, 82, "RH"), NoteEvent(64, 2.2, 1.8, 86, "RH"), NoteEvent(66, 2.4, 1.6, 88, "RH"), NoteEvent(71, 2.6, 1.4, 90, "RH"),
            NoteEvent(42, 4.0, 2.0, 84, "LH"), NoteEvent(56, 4.0, 2.0, 84, "RH"), NoteEvent(61, 4.2, 1.8, 88, "RH"), NoteEvent(64, 4.4, 1.6, 88, "RH"), NoteEvent(68, 4.6, 1.4, 92, "RH"),
            NoteEvent(47, 6.0, 2.0, 86, "LH"), NoteEvent(57, 6.0, 2.0, 84, "RH"), NoteEvent(61, 6.2, 1.8, 86, "RH"), NoteEvent(64, 6.4, 1.6, 88, "RH"), NoteEvent(68, 6.6, 1.4, 92, "RH")
        ),
        quiz = listOf(
            QuizQuestion(
                "Which right-hand triad over E and D# creates a lush Emaj9 voicing?",
                listOf("G# minor", "C major", "F diminished", "Bb minor"),
                0,
                "G#–B–D# above E supplies the 3rd, 5th, and 7th—and adding F# completes Emaj9."
            )
        )
    ),

    // --- JAZZ BASS (INTERMEDIATE) ---
    AcademyLesson(
        id = "jazz_bass_inter_22",
        title = "Walking Basslines, Approach Tones & Pocket",
        genre = "Jazz",
        instrument = "Bass",
        level = "Intermediate",
        durationMinutes = 38,
        keySignature = "Bb Major",
        timeSignature = "4/4",
        tempoBpm = 90,
        summary = "Outline chord changes with rock-solid quarter-note walking lines, chromatic approach tones, and deep rhythmic lock with ride cymbal.",
        theoryDeepDive = """
            1. The 4-Beat Walking Formula
            Beat 1: Root of current chord. Beats 2 & 3: Scale or chord tones moving toward your target. Beat 4: Half-step above or below the NEXT chord's root (chromatic approach tone).

            2. Strong Time Before Flash
            Lock beat 1 & 3 solidly with the bassist's inner pulse; listeners dance to quarter-note steadiness far more than fast fills.
        """.trimIndent(),
        practicalExercise = "Walk smooth quarter notes across Cm7 → F7 → Bbmaj7 → G7 in Bb Major using chromatic half-step approach notes on every beat 4.",
        videoSteps = listOf(
            "Anchor beat 1 cleanly on every chord root (C, F, Bb, G)",
            "Fill beats 2 and 3 smoothly using chord tones (3rd, 5th)",
            "Place chromatic leading notes on beat 4 anticipating the next root",
            "Connect Cm7 → F7 → Bbmaj7 → G7 turnaround seamlessly",
            "Keep plucking tone warm, even, and deeply relaxed in the pocket",
            "Listen how piano chords glide effortlessly above your bass line"
        ),
        diagramType = DiagramType.CIRCLE_OF_FIFTHS,
        chords = listOf("Cm7", "F7", "Bbmaj7", "G7"),
        demoNotes = listOf(
            NoteEvent(36, 0.0, 1.0, 96, "LH"), NoteEvent(39, 1.0, 1.0, 88, "LH"), NoteEvent(43, 2.0, 1.0, 90, "LH"), NoteEvent(42, 3.0, 1.0, 92, "LH"),
            NoteEvent(41, 4.0, 1.0, 96, "LH"), NoteEvent(45, 5.0, 1.0, 88, "LH"), NoteEvent(48, 6.0, 1.0, 90, "LH"), NoteEvent(47, 7.0, 1.0, 92, "LH"),
            NoteEvent(46, 8.0, 1.0, 96, "LH"), NoteEvent(50, 9.0, 1.0, 90, "LH"), NoteEvent(53, 10.0, 1.0, 90, "LH"), NoteEvent(44, 11.0, 1.0, 92, "LH"),
            NoteEvent(43, 12.0, 1.0, 96, "LH"), NoteEvent(47, 13.0, 1.0, 90, "LH"), NoteEvent(41, 14.0, 1.0, 92, "LH"), NoteEvent(37, 15.0, 1.0, 92, "LH"),
            NoteEvent(63, 0.0, 2.0, 74, "RH"), NoteEvent(62, 4.0, 2.0, 74, "RH"), NoteEvent(62, 8.0, 2.0, 76, "RH"), NoteEvent(59, 12.0, 2.0, 76, "RH")
        ),
        quiz = listOf(
            QuizQuestion(
                "Which beat in a 4/4 walking bassline best hosts a chromatic approach note?",
                listOf("Beat 4 leading into the next bar's root", "Beat 1", "Only bar 16", "Never"),
                0,
                "Approaching the incoming root by half-step on beat 4 pulls every harmony change forward smoothly."
            )
        )
    ),

    // --- AFROBEAT PIANO & KEYS (INTERMEDIATE) ---
    AcademyLesson(
        id = "afrobeat_keys_inter_23",
        title = "Afrobeat Piano Comping, Clave & Seben Licks",
        genre = "Afrobeat",
        instrument = "Piano & Keys",
        level = "Intermediate",
        durationMinutes = 40,
        keySignature = "A Major",
        timeSignature = "4/4",
        tempoBpm = 96,
        summary = "Lock percussive piano stabs, East & West African rhythmic interlocking, crisp I–IV–V–IV loops, and joyful seben melodies.",
        theoryDeepDive = """
            1. Piano as a Percussion Instrument
            In Afrobeat and African pop, chords act like talking drums—tight staccato comping on offbeats (the 'and' of 1, beat 3, 'and' of 4) leaves huge breathing space for shakers and guitars.

            2. Bright Major Pentatonic Interlocking
            Right-hand crisp sixths and thirds dance atop A → D → E → D cycles creating unmistakable celebratory energy.
        """.trimIndent(),
        practicalExercise = "Loop A – D – E – D with crisp staccato left-hand octaves and syncopated right-hand thirds at 94 BPM.",
        videoSteps = listOf(
            "Lock steady 3–2 Afrobeat pulse with crisp palm/key bounce",
            "Place bright staccato A–D–E–D triad stabs on offbeats",
            "Weave sparkling right-hand sixths and seben melodic lines",
            "Leave intentional silence so percussion and bass shine through",
            "Contrast tight verse comping against open dancing chorus licks",
            "Maintain steady relaxed tempo across the full groove"
        ),
        diagramType = DiagramType.RHYTHM_GRID,
        chords = listOf("A", "D", "E", "D"),
        demoNotes = listOf(
            NoteEvent(45, 0.0, 0.5, 92, "LH"), NoteEvent(61, 0.5, 0.4, 92, "RH"), NoteEvent(64, 0.5, 0.4, 94, "RH"), NoteEvent(69, 1.5, 0.4, 96, "RH"),
            NoteEvent(50, 2.0, 0.5, 92, "LH"), NoteEvent(62, 2.5, 0.4, 92, "RH"), NoteEvent(66, 2.5, 0.4, 94, "RH"), NoteEvent(69, 3.5, 0.4, 96, "RH"),
            NoteEvent(52, 4.0, 0.5, 94, "LH"), NoteEvent(64, 4.5, 0.4, 94, "RH"), NoteEvent(68, 4.5, 0.4, 96, "RH"), NoteEvent(71, 5.5, 0.4, 98, "RH"),
            NoteEvent(50, 6.0, 0.5, 92, "LH"), NoteEvent(62, 6.5, 0.4, 92, "RH"), NoteEvent(66, 6.5, 0.4, 94, "RH"), NoteEvent(64, 7.5, 0.4, 94, "RH")
        ),
        quiz = listOf(
            QuizQuestion(
                "How do keyboardists keep Afrobeat arrangements bouncy instead of muddy?",
                listOf("Short syncopated stabs with space for drums & guitars", "Holding thick pedal constantly", "Playing only very low clusters", "Stopping on beat 1"),
                0,
                "Syncopated rhythmic clarity lets bass, guitars, and percussion interlock joyfully."
            )
        )
    ),

    // --- BONGO FLAVA GUITAR (BEGINNER) ---
    AcademyLesson(
        id = "bongo_guitar_beginner_24",
        title = "Bongo Flava Acoustic Guitar Arpeggios & Groove",
        genre = "Bongo Flava",
        instrument = "Guitar",
        level = "Beginner",
        durationMinutes = 34,
        keySignature = "D Major",
        timeSignature = "4/4",
        tempoBpm = 90,
        summary = "Play warm East African acoustic fingerpicking loops, gentle palm-muted accents, and romantic D–A–Bm–G vocal backdrops.",
        theoryDeepDive = """
            1. Romantic Fingerpicking Patterns
            Alternate thumb bass (beats 1 & 3) with gentle index-middle-ring plucks on treble strings so the guitar sparkles underneath vocal melodies without crowding lyrics.

            2. Signature East African Progression
            D → A/C# → Bm7 → Gadd9 sounds bright, heartfelt, and universally recognizable across Bongo Flava hits.
        """.trimIndent(),
        practicalExercise = "Fingerpick D – A/C# – Bm7 – Gadd9 cleanly at 88 BPM with a light mute slap on beats 2 and 4.",
        videoSteps = listOf(
            "Anchor thumb smoothly on root notes D, C#, B, and G",
            "Practice even index-middle-ring treble string arpeggio rolls",
            "Add soft rhythmic percussive tap on beats 2 and 4",
            "Shape warm dynamic space to support lead vocals",
            "Connect chorus lift with open ringing Gadd9 voicing",
            "Complete smooth romantic 4-bar Bongo Flava loop"
        ),
        diagramType = DiagramType.GUITAR_FRETBOARD,
        chords = listOf("D", "A/C#", "Bm7", "Gadd9"),
        demoNotes = listOf(
            NoteEvent(50, 0.0, 2.0, 86, "LH"), NoteEvent(62, 0.5, 0.8, 86, "RH"), NoteEvent(66, 1.0, 0.8, 88, "RH"), NoteEvent(69, 1.5, 0.8, 90, "RH"),
            NoteEvent(49, 2.0, 2.0, 86, "LH"), NoteEvent(61, 2.5, 0.8, 86, "RH"), NoteEvent(64, 3.0, 0.8, 88, "RH"), NoteEvent(69, 3.5, 0.8, 90, "RH"),
            NoteEvent(47, 4.0, 2.0, 86, "LH"), NoteEvent(62, 4.5, 0.8, 86, "RH"), NoteEvent(66, 5.0, 0.8, 88, "RH"), NoteEvent(69, 5.5, 0.8, 90, "RH"),
            NoteEvent(43, 6.0, 2.0, 88, "LH"), NoteEvent(62, 6.5, 0.8, 88, "RH"), NoteEvent(66, 7.0, 0.8, 90, "RH"), NoteEvent(67, 7.5, 0.8, 92, "RH")
        ),
        quiz = listOf(
            QuizQuestion(
                "Which slash chord creates a smooth stepwise bass from D down to Bm7?",
                listOf("A/C#", "F# major", "Ebm7", "C diminished"),
                0,
                "Putting C# in the bass creates the warm descending line D → C# → B."
            )
        )
    ),

    // --- POP VOCALS (BEGINNER) ---
    AcademyLesson(
        id = "pop_vocals_beginner_25",
        title = "Pop Vocals: Breath Support, Pitch & Intonation",
        genre = "Pop",
        instrument = "Vocals",
        level = "Beginner",
        durationMinutes = 30,
        keySignature = "C Major",
        timeSignature = "4/4",
        tempoBpm = 76,
        summary = "Build steady diaphragmatic breath support, effortless chest-to-head transitions, pure vowels, and laser-accurate pitch center.",
        theoryDeepDive = """
            1. Low Relaxed Breathing
            Expand gently around your ribs and lower back—never lift your shoulders when inhaling. Steady gentle airflow frees your throat to ring warmly with zero strain.

            2. Pitch Matching With Piano Reference
            Play one note softly, hear it inside your mind first, then enter cleanly right on center without scooping sharply from below.
        """.trimIndent(),
        practicalExercise = "Sing soft 5-tone lip trills and 'oo-ah' sirens up and down C–D–E–F–G at 74 BPM, matching every pitch against the piano playback cleanly.",
        videoSteps = listOf(
            "Relax jaw, neck, and shoulders with tall balanced posture",
            "Practice low silent rib-expansion breath for 4 beats, hiss out for 8",
            "Match C–D–E–F–G pure pitches gently against piano reference",
            "Use lip trills to glide smoothly across chest and head register",
            "Shape rounded vowels to improve warm vocal resonance",
            "Deliver a lyrical 4-bar pop phrase with natural breath phrasing"
        ),
        diagramType = DiagramType.KEYBOARD_CHORDS,
        chords = listOf("C", "G", "Am", "F"),
        demoNotes = listOf(
            NoteEvent(48, 0.0, 2.0, 74, "LH"), NoteEvent(60, 0.0, 1.0, 90, "RH"), NoteEvent(62, 1.0, 1.0, 90, "RH"),
            NoteEvent(43, 2.0, 2.0, 74, "LH"), NoteEvent(64, 2.0, 1.0, 92, "RH"), NoteEvent(67, 3.0, 1.0, 94, "RH"),
            NoteEvent(45, 4.0, 2.0, 74, "LH"), NoteEvent(64, 4.0, 1.0, 90, "RH"), NoteEvent(60, 5.0, 1.0, 88, "RH"),
            NoteEvent(41, 6.0, 2.0, 76, "LH"), NoteEvent(62, 6.0, 1.0, 90, "RH"), NoteEvent(60, 7.0, 1.0, 88, "RH")
        ),
        quiz = listOf(
            QuizQuestion(
                "Which physical habit helps singers maintain steady pitch without throat tension?",
                listOf("Lifting shoulders sharply on every breath", "Low relaxed rib-expansion diaphragmatic breathing", "Locking the jaw closed", "Shouting above the piano"),
                1,
                "Balanced low breath support keeps airflow steady and protects vocal cords."
            )
        )
    ),

    // --- ROCK DRUMS (INTERMEDIATE) ---
    AcademyLesson(
        id = "rock_drums_inter_26",
        title = "Rock Drumming: Pocket, Ghost Notes & Half-Time",
        genre = "Rock",
        instrument = "Drums & Rhythm",
        level = "Intermediate",
        durationMinutes = 35,
        keySignature = "E Minor",
        timeSignature = "4/4",
        tempoBpm = 88,
        summary = "Command rock-solid backbeats, feathered snare ghost notes, dynamic verse-to-chorus builds, and massive half-time breakdowns.",
        theoryDeepDive = """
            1. Internal Clock & Backbeat Weight
            Big rock grooves feel HUGE when snare hits land consistently on beats 2 & 4 while hi-hat 8th notes pulse evenly.

            2. Half-Time Feel Shift
            Drop the snare from beats 2 & 4 onto beat 3 only—instantly doubling perceived weight and emotion without changing BPM.
        """.trimIndent(),
        practicalExercise = "Play 4 bars of standard 4/4 rock groove, insert soft snare ghost notes on 'e' and 'a', then switch smoothly into 4 bars of half-time feel.",
        videoSteps = listOf(
            "Lock steady hi-hat 8th-note motion with relaxed wrists",
            "Place booming consistent kick (1, 3) and snare backbeat (2, 4)",
            "Add whispered snare ghost notes (20% stick height) for texture",
            "Build dramatic verse→chorus energy using open hi-hat wash",
            "Drop cleanly into monumental half-time snare on beat 3",
            "Practice smooth 1-bar snare/tom fill landing right on beat 1"
        ),
        diagramType = DiagramType.RHYTHM_GRID,
        chords = listOf("Em", "C", "G", "D"),
        demoNotes = listOf(
            NoteEvent(40, 0.0, 2.0, 96, "LH"), NoteEvent(52, 0.0, 1.0, 88, "RH"), NoteEvent(55, 1.0, 1.0, 86, "RH"),
            NoteEvent(48, 2.0, 2.0, 96, "LH"), NoteEvent(55, 2.0, 1.0, 88, "RH"), NoteEvent(60, 3.0, 1.0, 90, "RH"),
            NoteEvent(43, 4.0, 2.0, 96, "LH"), NoteEvent(59, 4.0, 1.0, 88, "RH"), NoteEvent(62, 5.0, 1.0, 92, "RH"),
            NoteEvent(50, 6.0, 2.0, 96, "LH"), NoteEvent(57, 6.0, 1.0, 90, "RH"), NoteEvent(62, 7.0, 1.0, 92, "RH")
        ),
        quiz = listOf(
            QuizQuestion(
                "In a 4/4 half-time rock breakdown, which beat carries the main heavy snare hit?",
                listOf("Beat 3", "Every 16th note", "Beat 1 only", "Never"),
                0,
                "Shifting the snare accent to beat 3 opens dramatic space and heavy perceived weight."
            )
        )
    ),

    // --- WOODWINDS & FLUTE (INTERMEDIATE) ---
    AcademyLesson(
        id = "woodwinds_flute_inter_27",
        title = "Woodwinds & Flute: Embouchure, Tone & Vibrato",
        genre = "Classical",
        instrument = "Woodwinds & Flute",
        level = "Intermediate",
        durationMinutes = 36,
        keySignature = "F Major",
        timeSignature = "3/4",
        tempoBpm = 74,
        summary = "Shape luminous flute tone, seamless octave slurs, expressive warm vibrato, and graceful orchestral phrasing.",
        theoryDeepDive = """
            1. Focused Air Speed Over Raw Force
            Clear singing tone in the high register requires faster, narrower air aimed gently forward—not blasting more volume.

            2. Pulsing Vibrato Naturally
            Introduce gentle rhythmic air pulses (3 or 4 per beat) once a sustained note settles pure and centered in pitch.
        """.trimIndent(),
        practicalExercise = "Practice sustained long tones across F4–A4–C5–F5 holding each note for 8 calm beats with steady intonation and blooming vibrato.",
        videoSteps = listOf(
            "Relax lower lip and center air stream softly across the embouchure hole",
            "Practice pure sustained long tones across F Major pentachord",
            "Smoothly connect low and middle octaves with focused air speed",
            "Introduce measured gentle vibrato pulses (3 per beat)",
            "Shape graceful 4-bar lyrical phrasing with clean breath marks",
            "Listen how piano harmony supports soaring upper woodwind tone"
        ),
        diagramType = DiagramType.CIRCLE_OF_FIFTHS,
        chords = listOf("F", "Dm", "Bb", "C7", "F"),
        demoNotes = listOf(
            NoteEvent(41, 0.0, 3.0, 74, "LH"), NoteEvent(72, 0.0, 2.0, 92, "RH"), NoteEvent(74, 2.0, 1.0, 88, "RH"),
            NoteEvent(50, 3.0, 3.0, 74, "LH"), NoteEvent(77, 3.0, 2.0, 96, "RH"), NoteEvent(76, 5.0, 1.0, 88, "RH"),
            NoteEvent(46, 6.0, 3.0, 76, "LH"), NoteEvent(74, 6.0, 2.0, 92, "RH"), NoteEvent(72, 8.0, 1.0, 88, "RH"),
            NoteEvent(48, 9.0, 3.0, 78, "LH"), NoteEvent(70, 9.0, 2.0, 90, "RH"), NoteEvent(69, 11.0, 1.0, 92, "RH")
        ),
        quiz = listOf(
            QuizQuestion(
                "How do flute players reach higher octaves cleanly without sounding sharp or harsh?",
                listOf("Focused, slightly faster air direction", "Biting down tightly", "Dropping air speed to zero", "Ignoring posture"),
                0,
                "Supporting the air stream smoothly produces luminous upper harmonics while protecting pitch."
            )
        )
    ),

    // --- FILM SCORING BRASS & PIANO (ADVANCED) ---
    AcademyLesson(
        id = "film_brass_adv_28",
        title = "Film Scoring: Leitmotifs, Chromatic Mediants & Brass",
        genre = "Film Scoring",
        instrument = "Saxophone & Brass",
        level = "Advanced",
        durationMinutes = 46,
        keySignature = "C Minor",
        timeSignature = "6/8",
        tempoBpm = 72,
        summary = "Compose awe-inspiring cinema themes using chromatic mediant leaps (Cm → Abm / Em), noble brass fifths, and emotional piano motifs.",
        theoryDeepDive = """
            1. The Wonder of Chromatic Mediants
            Jumping between two major or minor chords whose roots sit a third apart (e.g., C Minor → E Minor or C Minor → A Major) creates instant Hollywood magic because one shared note bridges two distant worlds.

            2. Noble Brass Spacing
            Keep low horns/trombones in spacious open fifths so upper themes soar majestically with zero low-mid muddiness.
        """.trimIndent(),
        practicalExercise = "Write a 4-bar 6/8 heroic motif over Cm → Abmaj7 → Em(add9) → Gsus4 → G using spacious open piano fifths to sketch brass swells.",
        videoSteps = listOf(
            "Craft a memorable 5-note piano leitmotif inside C Minor",
            "Anchor heroic open-fifth low brass harmony underneath",
            "Lift into cosmic wonder using chromatic mediant Cm → Ebm/Ab",
            "Build dramatic swelling crescendos over 6/8 compound pulse",
            "Resolve softly on suspended Gsus4 preparing emotional payoff",
            "Perform complete cinematic theme at majestic 72 BPM"
        ),
        diagramType = DiagramType.CIRCLE_OF_FIFTHS,
        chords = listOf("Cm", "Abmaj7", "Em", "Gsus4", "G"),
        demoNotes = listOf(
            NoteEvent(36, 0.0, 3.0, 92, "LH"), NoteEvent(43, 0.0, 3.0, 84, "LH"), NoteEvent(67, 0.0, 2.0, 96, "RH"), NoteEvent(63, 2.0, 1.0, 90, "RH"),
            NoteEvent(44, 3.0, 3.0, 90, "LH"), NoteEvent(51, 3.0, 3.0, 82, "LH"), NoteEvent(72, 3.0, 2.0, 98, "RH"), NoteEvent(71, 5.0, 1.0, 92, "RH"),
            NoteEvent(40, 6.0, 3.0, 90, "LH"), NoteEvent(47, 6.0, 3.0, 82, "LH"), NoteEvent(67, 6.0, 2.0, 94, "RH"), NoteEvent(71, 8.0, 1.0, 96, "RH"),
            NoteEvent(43, 9.0, 3.0, 94, "LH"), NoteEvent(50, 9.0, 3.0, 86, "LH"), NoteEvent(72, 9.0, 1.5, 96, "RH"), NoteEvent(71, 10.5, 1.5, 98, "RH")
        ),
        quiz = listOf(
            QuizQuestion(
                "Why do film composers use chromatic mediant chord changes (like Cm → Em or C → E)?",
                listOf("They evoke sudden cinematic awe while sharing a pivot tone", "They remove all melody", "They force tempo to double", "They only work in 2/4"),
                0,
                "Third-related chords sharing one common tone shift harmonic color dramatically and smoothly."
            )
        )
    )
)
