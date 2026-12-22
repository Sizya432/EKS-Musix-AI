package com.example.data

/**
 * Essential conservatory Study Materials Vault (Beginner / Intermediate / Advanced across all
 * instruments, deeply tailored to Piano & Keys) + Complete Reharmonization Guide & Live Playback
 * Engine for approaching any analysed transcription.
 */
data class StudyMaterial(
    val id: String,
    val title: String,
    val level: String, // "Beginner", "Intermediate", "Advanced"
    val instrument: String,
    val dailyMinutes: Int,
    val focusTag: String,
    val summary: String,
    val checklist: List<String>,
    val referenceNotes: List<Int>,
    val playSequential: Boolean = false
)

data class ReharmTechnique(
    val id: String,
    val name: String,
    val tag: String,
    val ruleSummary: String,
    val originalProgressionLabel: String,
    val reharmProgressionLabel: String,
    val originalChordsMidi: List<List<Int>>,
    val reharmChordsMidi: List<List<Int>>,
    val instrumentTip: String
)

data class InstrumentReharmGuide(
    val instrument: String,
    val role: String,
    val approachRules: List<String>,
    val recommendedRegisters: String,
    val watchOut: String
)

data class AnalysedReharmSuggestion(
    val originalChord: String,
    val substituteChord: String,
    val technique: String,
    val midiVoicing: List<Int>,
    val howToPlay: String
)

object StudyAndReharmCatalog {

    val studyLevels = listOf("All", "Beginner", "Intermediate", "Advanced")

    val studyMaterials: List<StudyMaterial> = listOf(
        // --- PIANO & KEYS: BEGINNER ---
        StudyMaterial(
            id = "study_piano_beg_1",
            title = "Piano Posture, Weight & 5-Finger Warm-Ups",
            level = "Beginner",
            instrument = "Piano & Keys",
            dailyMinutes = 15,
            focusTag = "Technique",
            summary = "Build injury-free tone using relaxed arm weight, arched knuckles, and singing legato touch across C, G, and F Major.",
            checklist = listOf(
                "Sit tall at bench distance where elbows angle gently (~95°)",
                "Play 5-finger legato patterns (C–D–E–F–G) hands separately at 68 BPM",
                "Practice staccato vs. legato articulation on the same notes",
                "Close every session with slow rounded wrists and zero shoulder lift"
            ),
            referenceNotes = listOf(60, 62, 64, 65, 67, 65, 64, 62, 60),
            playSequential = true
        ),
        StudyMaterial(
            id = "study_piano_beg_2",
            title = "All 12 Major & Minor Triads + Inversions",
            level = "Beginner",
            instrument = "Piano & Keys",
            dailyMinutes = 20,
            focusTag = "Harmony",
            summary = "Memorize root, 1st inversion, and 2nd inversion shapes for every primary chord so smooth song accompaniment becomes automatic.",
            checklist = listOf(
                "Master white-key triads first: C, F, G, Dm, Em, Am",
                "Practice blocked + broken inversions (C/E, C/G) up and down two octaves",
                "Voice-lead I – IV – V – I with minimal hand jumping",
                "Name every root, 3rd, and 5th aloud while playing"
            ),
            referenceNotes = listOf(48, 55, 60, 64, 67),
            playSequential = false
        ),
        StudyMaterial(
            id = "study_piano_beg_3",
            title = "Grand Staff Sight-Reading & Rhythm Basics",
            level = "Beginner",
            instrument = "Piano & Keys",
            dailyMinutes = 15,
            focusTag = "Sight-Reading",
            summary = "Read treble and bass intervals by shape (steps vs. skips) instead of guessing letters one note at a time.",
            checklist = listOf(
                "Memorize landmark lines: Middle C, Treble G (G4), Bass F (F3)",
                "Spot intervals visually: 2nd (line-to-space), 3rd (line-to-line), 5th",
                "Clap rhythms aloud (quarter, half, dotted half, eighth pairs) before playing",
                "Keep eyes on the score and trust keyboard spacing feel"
            ),
            referenceNotes = listOf(48, 55, 60, 67, 72),
            playSequential = true
        ),

        // --- PIANO & KEYS: INTERMEDIATE ---
        StudyMaterial(
            id = "study_piano_int_1",
            title = "Two-Octave Scales, Arpeggios & Hanon Control",
            level = "Intermediate",
            instrument = "Piano & Keys",
            dailyMinutes = 25,
            focusTag = "Fluency",
            summary = "Develop velvet evenness, effortless thumb crossings, and balanced dynamic control across C, G, D, F, Bb, and Eb Major + relative minors.",
            checklist = listOf(
                "Play 2 keys per week hands together (quarter → eighth → triplet)",
                "Eliminate thumb-under volume bumps with early quiet prep",
                "Practice contrary-motion scales for symmetrical finger balance",
                "Pair each major scale with its 2-octave tonic arpeggio"
            ),
            referenceNotes = listOf(60, 64, 67, 72, 76, 79, 72),
            playSequential = true
        ),
        StudyMaterial(
            id = "study_piano_int_2",
            title = "7th Chords, Guide-Tone Shells & Pedaling",
            level = "Intermediate",
            instrument = "Piano & Keys",
            dailyMinutes = 20,
            focusTag = "Voicings",
            summary = "Bridge beginner triads into pro Pop, Gospel, Jazz, and R&B harmony using maj7, m7, dom7, m7b5, and syncopated damper pedaling.",
            checklist = listOf(
                "Learn LH root+7th or root+3rd guide-tone shells across Cycle of 4ths",
                "Practice smooth ii7 → V7 → Imaj7 half-step 7th-to-3rd resolutions",
                "Master clean syncopated damper pedal changes (lift slightly after beat 1)",
                "Add sus4, add9, and slash-chord basslines to your favourite songs"
            ),
            referenceNotes = listOf(50, 57, 60, 64, 69),
            playSequential = false
        ),
        StudyMaterial(
            id = "study_piano_int_3",
            title = "Two-Hand Independence & Syncopated Comping",
            level = "Intermediate",
            instrument = "Piano & Keys",
            dailyMinutes = 20,
            focusTag = "Rhythm",
            summary = "Lock left-hand ostinatos, Alberti/ballad patterns, and walking roots while right-hand dances freely in syncopation.",
            checklist = listOf(
                "Loop steady LH 1–5–8 broken chords while RH plays Charleston rhythms",
                "Play Bach Two-Part Invention phrases cleanly without pedal",
                "Practice playing soft LH (p) underneath singing RH melody (mf)",
                "Test tempo mastery at 0.5×, 0.75×, and 1.0× with the Studio Metronome"
            ),
            referenceNotes = listOf(48, 55, 64, 67, 72),
            playSequential = false
        ),

        // --- PIANO & KEYS: ADVANCED ---
        StudyMaterial(
            id = "study_piano_adv_1",
            title = "Rootless Voicings, Upper Structures & Drop-2",
            level = "Advanced",
            instrument = "Piano & Keys",
            dailyMinutes = 30,
            focusTag = "Master Harmony",
            summary = "Command Bill Evans A/B rootless shapes, upper-structure triads over tritone shells (e.g., E/C7, Ab/C7), and Drop-2 solo piano harmonization.",
            checklist = listOf(
                "Master Type-A (3–5–7–9) and Type-B (7–9–3–5) voicings in all 12 keys",
                "Memorize upper structures: bII/V7, II/V7, bVI/V7, and VI/V7",
                "Harmonize a melody note on top using Drop-2 four-way close motion",
                "Blend rootless LH comping with lyrical RH melodic improvisation"
            ),
            referenceNotes = listOf(52, 57, 62, 67, 71),
            playSequential = false
        ),
        StudyMaterial(
            id = "study_piano_adv_2",
            title = "Polyphony, Half-Pedaling & Concert Voicing",
            level = "Advanced",
            instrument = "Piano & Keys",
            dailyMinutes = 30,
            focusTag = "Concert Artistry",
            summary = "Project soprano lines cleanly through 4-voice fugues and Romantic chord textures using surgical finger weight and half-damper control.",
            checklist = listOf(
                "Play soprano line solo while ghosting alto/tenor silently on keys",
                "Practice 3-against-2 and 4-against-3 polyrhythms cleanly across bars",
                "Master flutter/half-pedal shimmer for impressionist & gospel swells",
                "Record and self-critique dynamic arc across full 16-bar phrases"
            ),
            referenceNotes = listOf(48, 55, 62, 67, 74, 79),
            playSequential = false
        ),
        StudyMaterial(
            id = "study_piano_adv_3",
            title = "12-Key Gospel/Jazz Reharmonization Mastery",
            level = "Advanced",
            instrument = "Piano & Keys",
            dailyMinutes = 25,
            focusTag = "Reharm",
            summary = "Instantly transform simple hymns, pop choruses, and analysed studio tracks into rich chromatic masterworks in any key.",
            checklist = listOf(
                "Apply 7–3–6–2–5–1 turnarounds heading into any minor or major chord",
                "Practice passing diminished 7ths between every whole step",
                "Substitute dominants using tritone subs sharing exact guide tones",
                "Reharmonize one melody 3 ways: Gospel, Jazz Ballad, and Neo-Soul"
            ),
            referenceNotes = listOf(49, 58, 63, 66, 70),
            playSequential = false
        ),

        // --- OTHER INSTRUMENTS (ALL LEVELS) ---
        StudyMaterial(
            id = "study_guitar_all_1",
            title = "Guitar CAGED System, Triads & Voice Leading",
            level = "Intermediate",
            instrument = "Guitar",
            dailyMinutes = 20,
            focusTag = "Fretboard",
            summary = "Connect all five chord shapes across the neck so comping, shell voicings, and solos unlock in every key.",
            checklist = listOf(
                "Map G, C, D, Em, and Am triads on strings 1–3 up to fret 12",
                "Learn compact 3-note jazz/neo-soul shell chords (R–3–7)",
                "Slide gracefully into target 3rds and 9ths using hammer-ons",
                "Leave low-E bass space when playing alongside piano or bass"
            ),
            referenceNotes = listOf(43, 55, 59, 62, 67),
            playSequential = true
        ),
        StudyMaterial(
            id = "study_bass_all_1",
            title = "Bass Foundation: Tone, Lock & Chromatic Approaches",
            level = "Intermediate",
            instrument = "Bass",
            dailyMinutes = 20,
            focusTag = "Groove",
            summary = "Anchor the band's entire harmonic color—every chord reharmonization hinges on which root note the bass chooses.",
            checklist = listOf(
                "Lock beat 1 squarely with the kick drum at 70–100 BPM",
                "Practice root–5th–octave patterns cleanly with muted ringing strings",
                "Use half-step approach notes on beat 4 anticipating chord shifts",
                "Re-color a static C chord simply by shifting bass to E, A, or F"
            ),
            referenceNotes = listOf(36, 43, 48, 47, 45),
            playSequential = true
        ),
        StudyMaterial(
            id = "study_strings_all_1",
            title = "Violin & Strings: Intonation, Bowing & Sustains",
            level = "Beginner",
            instrument = "Violin & Strings",
            dailyMinutes = 20,
            focusTag = "Bowing",
            summary = "Build luminous open-string resonance, even bow weight, and pure singing chord-guide tones supporting analysed harmonies.",
            checklist = listOf(
                "Draw slow 8-beat open bows parallel to the bridge for rich tone",
                "Tune every 3rd and 7th slightly expressively against piano drones",
                "Sustain lush guide-tone pads (9ths & 7ths) during chorus lifts",
                "Release dynamics softly between phrases without cutting sound"
            ),
            referenceNotes = listOf(55, 62, 69, 76),
            playSequential = true
        ),
        StudyMaterial(
            id = "study_drums_all_1",
            title = "Drums & Rhythm: Subdivision, Dynamics & Space",
            level = "Beginner",
            instrument = "Drums & Rhythm",
            dailyMinutes = 20,
            focusTag = "Timing",
            summary = "Master quarter/8th/16th/triplet subdivisions, balanced limb dynamics, and subtle accents supporting harmonic turnarounds.",
            checklist = listOf(
                "Practice metronome clicks on beats 2 & 4 only for inner pulse",
                "Keep hi-hat accents musical (loud-soft-loud-soft)",
                "Cushion chord changes using warm ride bell or gentle crash swells",
                "Transition cleanly from verse tightness to chorus openness"
            ),
            referenceNotes = listOf(48, 48, 55, 48),
            playSequential = true
        ),
        StudyMaterial(
            id = "study_vocals_all_1",
            title = "Vocals: Range Building, Harmony & Ear Locking",
            level = "Intermediate",
            instrument = "Vocals",
            dailyMinutes = 20,
            focusTag = "Vocal Craft",
            summary = "Strengthen effortless chest-to-head blend, pitch accuracy over complex reharmonized chords, and lush 3-part vocal stacks.",
            checklist = listOf(
                "Warm up 5 min with soft humming and lip trills",
                "Practice singing melody notes steadily while piano swaps chords beneath",
                "Harmonize a simple melody a 3rd above and 6th below cleanly",
                "Keep vowels tall and jaw relaxed on top chorus notes"
            ),
            referenceNotes = listOf(60, 64, 67, 72, 67, 64, 60),
            playSequential = true
        ),
        StudyMaterial(
            id = "study_brass_all_1",
            title = "Saxophone, Brass & Woodwinds: Bebop & Voice-Leading",
            level = "Advanced",
            instrument = "Saxophone & Brass",
            dailyMinutes = 25,
            focusTag = "Phrasing",
            summary = "Weave expressive guide-tone target notes, rhythmic enclosures, and warm dynamic horn stabs around rich chord substitutions.",
            checklist = listOf(
                "Target the 3rd or 7th on beat 1 of every new substituted chord",
                "Practice chromatic enclosure licks approaching chord tones",
                "Play lush long-tone swell pads in horn stacks (e.g., 3rds & 9ths)",
                "Leave rhythmic breathing space between answering call-and-response lines"
            ),
            referenceNotes = listOf(58, 62, 65, 69, 67, 64),
            playSequential = true
        )
    )

    val reharmTechniques: List<ReharmTechnique> = listOf(
        ReharmTechnique(
            id = "reharm_diatonic_sub",
            name = "Diatonic Function Substitution",
            tag = "Beginner • Safe",
            ruleSummary = "Replace a chord with another sharing 2+ notes in the same key: I ↔ iii or vi, IV ↔ ii, V ↔ vii°.",
            originalProgressionLabel = "C  →  F  →  G7  →  C",
            reharmProgressionLabel = "Em7  →  Dm9  →  G13  →  Am9",
            originalChordsMidi = listOf(
                listOf(48, 55, 60, 64, 67),
                listOf(53, 60, 65, 69),
                listOf(43, 55, 59, 65),
                listOf(48, 55, 60, 64, 67)
            ),
            reharmChordsMidi = listOf(
                listOf(52, 59, 62, 67, 71),
                listOf(50, 57, 60, 64, 69),
                listOf(43, 59, 64, 65, 69),
                listOf(45, 55, 59, 60, 64)
            ),
            instrumentTip = "Piano/Guitar hold shared upper notes; Bass smoothly shifts C→E, F→D, C→A for bittersweet emotion."
        ),
        ReharmTechnique(
            id = "reharm_tritone_sub",
            name = "Tritone Substitution",
            tag = "Intermediate • Jazz",
            ruleSummary = "Swap any dominant 7th chord with the dominant 7th a tritone (6 semitones) away—they share identical 3rd & 7th guide tones!",
            originalProgressionLabel = "Dm7  →  G7  →  Cmaj7",
            reharmProgressionLabel = "Dm9  →  Db13(#11)  →  Cmaj9",
            originalChordsMidi = listOf(
                listOf(50, 57, 60, 65),
                listOf(43, 55, 59, 65),
                listOf(48, 55, 59, 64)
            ),
            reharmChordsMidi = listOf(
                listOf(50, 57, 60, 64, 65),
                listOf(49, 59, 65, 67, 70),
                listOf(48, 55, 59, 62, 64)
            ),
            instrumentTip = "Bass glides D → Db → C chromatically while horns & vocals keep the exact same F and B melody resolution."
        ),
        ReharmTechnique(
            id = "reharm_dim_passing",
            name = "Passing Diminished & 7–3–6 Walk",
            tag = "Intermediate • Gospel",
            ruleSummary = "Insert a diminished 7th chord a half-step below any destination chord, or precede minor vi with its minor ii–V (7–3–6).",
            originalProgressionLabel = "C  →  Dm7  →  Am7",
            reharmProgressionLabel = "Cmaj9  →  C#°7  →  Dm9  →  Bm7b5 → E7alt  →  Am9",
            originalChordsMidi = listOf(
                listOf(48, 55, 60, 64),
                listOf(50, 57, 60, 65),
                listOf(45, 52, 60, 64)
            ),
            reharmChordsMidi = listOf(
                listOf(48, 55, 59, 62, 64),
                listOf(49, 55, 58, 64),
                listOf(50, 57, 60, 64, 69),
                listOf(47, 57, 62, 65),
                listOf(40, 56, 62, 68),
                listOf(45, 55, 59, 60, 64)
            ),
            instrumentTip = "Classic gospel choir & piano move—strings swell quietly across C#°7 while vocals soar straight to E."
        ),
        ReharmTechnique(
            id = "reharm_secondary_dom",
            name = "Secondary Dominants (V7 of Anything)",
            tag = "Intermediate • Pop/Soul",
            ruleSummary = "Place a strong dominant 7th chord a fifth above the next target chord (e.g., A7 before Dm, D7 before G, E7 before Am).",
            originalProgressionLabel = "C  →  Am  →  Dm  →  G7",
            reharmProgressionLabel = "Cmaj9  →  E7b9  →  Am9  →  A7alt  →  Dm9  →  G13",
            originalChordsMidi = listOf(
                listOf(48, 55, 60, 64),
                listOf(45, 52, 60, 64),
                listOf(50, 57, 60, 65),
                listOf(43, 55, 59, 65)
            ),
            reharmChordsMidi = listOf(
                listOf(48, 55, 59, 62, 64),
                listOf(40, 56, 59, 62, 65),
                listOf(45, 55, 59, 60, 64),
                listOf(45, 55, 61, 65),
                listOf(50, 57, 60, 64, 69),
                listOf(43, 59, 64, 65, 69)
            ),
            instrumentTip = "Sax/Guitar highlight the fresh chromatic leading tone (G# on E7, C# on A7) to pull the listener strongly."
        ),
        ReharmTechnique(
            id = "reharm_modal_interchange",
            name = "Modal Interchange (Borrowed Minor)",
            tag = "Intermediate • Emotional",
            ruleSummary = "Borrow dark, cinematic chords from the parallel minor key: iv (Fm), bVI (Ab), bVII (Bb), or ii° (Dm7b5) inside C Major.",
            originalProgressionLabel = "C  →  F  →  G  →  C",
            reharmProgressionLabel = "Cmaj9  →  Fm(maj7)  →  Abmaj7  →  Bb9  →  Cmaj9",
            originalChordsMidi = listOf(
                listOf(48, 55, 60, 64),
                listOf(53, 60, 65, 69),
                listOf(43, 55, 59, 62),
                listOf(48, 55, 60, 64)
            ),
            reharmChordsMidi = listOf(
                listOf(48, 55, 59, 62, 64),
                listOf(41, 56, 60, 64),
                listOf(44, 55, 60, 63),
                listOf(46, 56, 62, 65),
                listOf(48, 55, 59, 62, 64)
            ),
            instrumentTip = "Pop & Film Scoring gold—swap major IV for minor iv on the final chorus phrase for instant goosebumps."
        ),
        ReharmTechnique(
            id = "reharm_quartal",
            name = "Quartal & Modal Voicings (Stacked 4ths)",
            tag = "Advanced • Modern",
            ruleSummary = "Replace traditional stacked 3rds with airy stacked 4ths (e.g., D–G–C–F–A). Sounds open, spacious, and effortlessly modern.",
            originalProgressionLabel = "Dm7  →  G7  →  Cmaj7",
            reharmProgressionLabel = "Dm11(4ths)  →  G13sus4  →  Cmaj9(#11)",
            originalChordsMidi = listOf(
                listOf(50, 57, 60, 65),
                listOf(43, 55, 59, 65),
                listOf(48, 55, 59, 64)
            ),
            reharmChordsMidi = listOf(
                listOf(50, 55, 60, 65, 69),
                listOf(43, 53, 59, 64, 69),
                listOf(48, 54, 59, 64, 67)
            ),
            instrumentTip = "Piano/Synth love quartal stacks for meditative intros; Guitar builds sleek shapes across strings 2–5."
        ),
        ReharmTechnique(
            id = "reharm_pedal_point",
            name = "Pedal Point & Slash Basslines",
            tag = "All Levels • Cinematic",
            ruleSummary = "Anchor one hypnotic bass note (tonic C or dominant G) underneath shifting upper chords (C → Dm/C → F/C → G/C).",
            originalProgressionLabel = "C  →  Dm  →  F  →  G",
            reharmProgressionLabel = "C  →  Dm/C  →  F/C  →  G7sus4/C",
            originalChordsMidi = listOf(
                listOf(48, 55, 60, 64),
                listOf(50, 57, 62, 65),
                listOf(53, 60, 65, 69),
                listOf(43, 55, 59, 62)
            ),
            reharmChordsMidi = listOf(
                listOf(48, 55, 60, 64),
                listOf(48, 57, 62, 65),
                listOf(48, 57, 60, 65),
                listOf(48, 55, 60, 65)
            ),
            instrumentTip = "Bass & Cello sustain one rock-steady note while keys, guitar, and strings paint rich moving color overhead."
        ),
        ReharmTechnique(
            id = "reharm_chromatic_mediant",
            name = "Chromatic Mediant & Backdoor bVII7",
            tag = "Advanced • Neo-Soul / Film",
            ruleSummary = "Move boldly a major or minor 3rd away (Cmaj7 → Ebmaj7 → Abmaj7) or resolve home via bVII9 → Imaj9 (Bb9 → Cmaj9).",
            originalProgressionLabel = "F  →  G7  →  C",
            reharmProgressionLabel = "Fmaj9  →  Bb13  →  Abmaj9  →  Cmaj9",
            originalChordsMidi = listOf(
                listOf(53, 60, 65, 69),
                listOf(43, 55, 59, 65),
                listOf(48, 55, 60, 64)
            ),
            reharmChordsMidi = listOf(
                listOf(53, 60, 64, 67, 69),
                listOf(46, 56, 62, 67),
                listOf(44, 55, 60, 63, 67),
                listOf(48, 55, 59, 62, 64)
            ),
            instrumentTip = "Keep one shared melody note on top (e.g., G or E) so dramatic key leaps sound breathtaking rather than jarring."
        )
    )

    val instrumentGuides: List<InstrumentReharmGuide> = listOf(
        InstrumentReharmGuide(
            instrument = "Piano & Keys",
            role = "Primary Reharm Architect",
            approachRules = listOf(
                "Drop the root when playing with a bassist—voice smooth 3–7–9–13 guide-tone shells.",
                "Always check the analysed song's melody note FIRST; keep your top chord note at or below the melody.",
                "Try tritone subs on V7 chords and passing diminished chords before every diatonic minor."
            ),
            recommendedRegisters = "LH shells: F2–E4 • RH color/melody: C4–C6",
            watchOut = "Avoid thick low triads below C3—keep bass clean so analysed playback stays transparent."
        ),
        InstrumentReharmGuide(
            instrument = "Guitar",
            role = "Color & Rhythmic Texture",
            approachRules = listOf(
                "Use compact 3- and 4-note voicings (skipping roots & 5ths) so you never clash with keys.",
                "Slide up a half-step into diminished passing chords and dominant extensions.",
                "Highlight lush upper notes (9th, 11th, 13th) on top two strings."
            ),
            recommendedRegisters = "Strings 1–4, frets 5–12 for shimmering clarity",
            watchOut = "Avoid heavy full 6-string barre chords over dense reharmonized jazz/gospel piano."
        ),
        InstrumentReharmGuide(
            instrument = "Bass",
            role = "Harmonic Director",
            approachRules = listOf(
                "Reharmonization starts with you: playing E under C makes C/E; playing A makes Am7!",
                "Bridge tritone subs with smooth chromatic walks (D → Db → C).",
                "Anchor beat 1 firmly so adventurous upper chords still feel grounded and danceable."
            ),
            recommendedRegisters = "E1–G3 warm fundamental anchor",
            watchOut = "Don't fight the pianist's low notes—agree who owns the root on passing chords."
        ),
        InstrumentReharmGuide(
            instrument = "Violin & Strings",
            role = "Emotional Glue & Counter-Lines",
            approachRules = listOf(
                "Sustain common tones (the 'bridge note') silently across bold chromatic mediant shifts.",
                "Float 7th-to-3rd voice-leading counter-melodies slowly beneath the vocal hook.",
                "Swell dynamics softly through suspended and borrowed minor iv chords."
            ),
            recommendedRegisters = "G3–E6 (split cello low, viola inner, violins soaring)",
            watchOut = "Avoid loud fast vibrato on tight b9/b13 tensions—keep pure gentle intonation."
        ),
        InstrumentReharmGuide(
            instrument = "Saxophone & Brass",
            role = "Leading-Tone Highlight & Swells",
            approachRules = listOf(
                "Emphasize the fresh altered note on every substituted chord (e.g., G# on E7, b9/b13 on V7alt).",
                "Play crisp unison or harmonized 3rd/6th horn stabs answering the vocal phrase.",
                "Target chord tones cleanly on beat 1 after tritone substitution walks."
            ),
            recommendedRegisters = "Mid-sweet register avoiding shrill extremes over ballads",
            watchOut = "Leave rhythmic silence between punches so chords breathe clearly."
        ),
        InstrumentReharmGuide(
            instrument = "Woodwinds & Flute",
            role = "Airy Upper-Extension Sparkle",
            approachRules = listOf(
                "Float lyrical 9th, #11th, and 13th motifs gently above piano voicings.",
                "Echo the analysed melody softly a bar later with modal passing tones.",
                "Highlight Dorian major 6th and Lydian #4th colors for cinematic shimmer."
            ),
            recommendedRegisters = "C4–A6 luminous airy register",
            watchOut = "Don't overcrowd busy lead vocal lines—play counter-answers in pauses."
        ),
        InstrumentReharmGuide(
            instrument = "Vocals",
            role = "Harmonic Anchor & Stacks",
            approachRules = listOf(
                "Sing the original melody confidently while hearing darker or brighter chords move underneath!",
                "Build 3-part backing stacks on 3rds, 7ths, and 9ths during chorus reharms.",
                "Slide gently into borrowed minor iv resolution notes for soulful payoff."
            ),
            recommendedRegisters = "Comfort tessitura • pure relaxed vowels",
            watchOut = "Listen carefully so new chromatic bass notes don't pull your pitch center off key."
        ),
        InstrumentReharmGuide(
            instrument = "Drums & Rhythm",
            role = "Dynamic Signposting",
            approachRules = listOf(
                "Cue big reharmonization surprises (like borrowed iv or key change) with a warm cymbal swell.",
                "Thin out hi-hats during intimate quartal/pedal sections so harmony glows.",
                "Hit tight syncopated kicks locked directly with gospel/jazz bass walks."
            ),
            recommendedRegisters = "Kick/Bass pocket locked • airy overheads",
            watchOut = "Avoid busy loud fills directly over subtle chromatic passing chords."
        )
    )

    /**
     * Generates concrete, playable reharmonization suggestions directly from the user's
     * currently analysed Studio transcription chords.
     */
    fun buildSuggestionsForAnalysedChords(chords: List<String>): List<AnalysedReharmSuggestion> {
        val unique = chords.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(6)
        if (unique.isEmpty()) return emptyList()
        return unique.mapNotNull { chord ->
            val rootSemi = parseRootSemitone(chord) ?: return@mapNotNull null
            val rootName = ROOT_NAMES[rootSemi]
            val lower = chord.lowercase()
            val isMinor = (lower.contains("m") && !lower.contains("maj")) || lower.contains("min")
            val isDom7 = lower.contains("7") && !lower.contains("maj7") && !isMinor
            when {
                isDom7 -> {
                    val tritoneSemi = (rootSemi + 6) % 12
                    val triName = ROOT_NAMES[tritoneSemi]
                    AnalysedReharmSuggestion(
                        originalChord = chord,
                        substituteChord = "${triName}13(#11)",
                        technique = "Tritone Substitution",
                        midiVoicing = listOf(36 + tritoneSemi, 48 + ((tritoneSemi + 10) % 12), 60 + ((tritoneSemi + 4) % 12), 60 + ((tritoneSemi + 9) % 12)),
                        howToPlay = "Swap $chord for ${triName}13(#11): keeps the exact same 3rd/7th tension while giving the bass a sleek half-step slide down."
                    )
                }
                isMinor -> {
                    val relMajSemi = (rootSemi + 3) % 12
                    val dimLeadSemi = (rootSemi + 11) % 12
                    val vSemi = (rootSemi + 7) % 12
                    AnalysedReharmSuggestion(
                        originalChord = chord,
                        substituteChord = "${ROOT_NAMES[dimLeadSemi]}m7b5 → ${ROOT_NAMES[vSemi]}7alt → ${rootName}m9",
                        technique = "Gospel 7–3–6 Minor Lift",
                        midiVoicing = listOf(36 + rootSemi, 48 + ((rootSemi + 10) % 12), 60 + ((rootSemi + 2) % 12), 60 + ((rootSemi + 3) % 12), 60 + ((rootSemi + 7) % 12)),
                        howToPlay = "Approach $chord with a brief ii–V into minor, then land on rich ${rootName}m9 (or borrow ${ROOT_NAMES[relMajSemi]}maj9 color)."
                    )
                }
                else -> {
                    val viSemi = (rootSemi + 9) % 12
                    val ivMinorSemi = (rootSemi + 5) % 12
                    AnalysedReharmSuggestion(
                        originalChord = chord,
                        substituteChord = "${rootName}maj9  (or ${ROOT_NAMES[viSemi]}m9 / ${ROOT_NAMES[ivMinorSemi]}m6)",
                        technique = "Lush Maj9 + Relative Minor / Borrowed iv",
                        midiVoicing = listOf(36 + rootSemi, 48 + ((rootSemi + 7) % 12), 60 + ((rootSemi + 11) % 12), 60 + ((rootSemi + 2) % 12), 60 + ((rootSemi + 4) % 12)),
                        howToPlay = "Upgrade plain $chord to ${rootName}maj9, swap for ${ROOT_NAMES[viSemi]}m9 in verses, or borrow ${ROOT_NAMES[ivMinorSemi]}m6 for emotional chorus endings."
                    )
                }
            }
        }
    }

    private val ROOT_NAMES = arrayOf("C", "Db", "D", "Eb", "E", "F", "Gb", "G", "Ab", "A", "Bb", "B")

    private fun parseRootSemitone(chord: String): Int? {
        if (chord.isEmpty()) return null
        val base = when (chord[0].uppercaseChar()) {
            'C' -> 0
            'D' -> 2
            'E' -> 4
            'F' -> 5
            'G' -> 7
            'A' -> 9
            'B' -> 11
            else -> return null
        }
        val accidental = chord.getOrNull(1)
        return when (accidental) {
            '#', '♯' -> (base + 1) % 12
            'b', '♭' -> (base + 11) % 12
            else -> base
        }
    }
}
