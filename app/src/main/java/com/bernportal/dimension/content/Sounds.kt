package com.bernportal.dimension.content

data class SoundSpec(
    val id: String,
    val name: String,
    val group: String,
    val kind: String,          // tone, binaural, isochronic, white, pink, brown, rain, ocean, wind, stream, pad, heartbeat
    val freq: Double = 0.0,
    val beat: Double = 0.0,
    val gain: Double = 1.0,
    val uses: String,
    val spiritual: String,
    val headphones: Boolean = false,
)

data class SoundSession(val id: String, val title: String, val purpose: String, val layers: List<String>, val minutes: Int, val refs: List<String>, val guidance: String)

object SoundLib {
    const val honesty = "All sounds are generated live on your phone. Many people find them calming or helpful for focus and sleep. Claims made elsewhere about frequencies healing the body or opening spiritual faculties are not supported by scientific evidence; the 'spiritual use' notes describe how Christians may use them as a backdrop for prayer, not a power in the sound itself. God, not a frequency, opens eyes and hearts (Psalm 119:18)."

    val groups = listOf("Nature & noise", "Worship pads", "Solfeggio & tuning tones", "Brainwave (binaural)", "Brainwave (isochronic)", "Body")

    val all: List<SoundSpec> = listOf(
        SoundSpec("rain", "Gentle rain", "Nature & noise", "rain", uses = "Sleep, masking noise, relaxing.", spiritual = "A reminder of showers of blessing (Ezekiel 34:26) during night prayer."),
        SoundSpec("ocean", "Ocean waves", "Nature & noise", "ocean", uses = "Relaxation, slowing your breathing to the rhythm of the waves.", spiritual = "Meditate on God who set the boundaries of the sea (Job 38:8-11)."),
        SoundSpec("wind", "Mountain wind", "Nature & noise", "wind", uses = "Background ambience, reading.", spiritual = "The wind blows where it wishes – so is everyone born of the Spirit (John 3:8)."),
        SoundSpec("stream", "Flowing stream", "Nature & noise", "stream", uses = "Focus, study, reading.", spiritual = "Like a tree planted by rivers of water (Psalm 1:3)."),
        SoundSpec("white", "White noise", "Nature & noise", "white", gain = 0.8, uses = "Masks speech and sudden sounds; babies' sleep; tinnitus relief for some.", spiritual = "A quiet room for prayer in a noisy house (Matthew 6:6)."),
        SoundSpec("pink", "Pink noise", "Nature & noise", "pink", uses = "Softer than white noise; many find it better for sleep.", spiritual = "Stillness before God (Psalm 46:10)."),
        SoundSpec("brown", "Brown noise", "Nature & noise", "brown", uses = "Deep, rumbling sound; popular for focus and calming racing thoughts.", spiritual = "Deep calls to deep (Psalm 42:7)."),
        SoundSpec("pad-c", "Worship pad – C", "Worship pads", "pad", freq = 130.81, uses = "Soft sustained ambience for prayer and worship.", spiritual = "Background for spontaneous worship, prophetic prayer and soaking."),
        SoundSpec("pad-d", "Worship pad – D", "Worship pads", "pad", freq = 146.83, uses = "Prayer ambience.", spiritual = "Soaking prayer and meditation."),
        SoundSpec("pad-e", "Worship pad – E", "Worship pads", "pad", freq = 164.81, uses = "Prayer ambience.", spiritual = "Intercession and night watch."),
        SoundSpec("pad-g", "Worship pad – G", "Worship pads", "pad", freq = 196.0, uses = "Prayer ambience.", spiritual = "Thanksgiving and praise."),
        SoundSpec("pad-a", "Worship pad – A", "Worship pads", "pad", freq = 220.0, uses = "Prayer ambience.", spiritual = "Reading Scripture aloud over music."),
        SoundSpec("f174", "174 Hz", "Solfeggio & tuning tones", "tone", 174.0, gain = 0.6, uses = "Low, grounding tone. Promoted for pain relief and security – unproven.", spiritual = "Rest in God as your foundation (Psalm 18:2)."),
        SoundSpec("f285", "285 Hz", "Solfeggio & tuning tones", "tone", 285.0, gain = 0.6, uses = "Promoted for tissue renewal – unproven. A soft calming tone.", spiritual = "Pray for healing alongside medical care (Jeremiah 30:17)."),
        SoundSpec("f396", "396 Hz", "Solfeggio & tuning tones", "tone", 396.0, gain = 0.5, uses = "Promoted for releasing fear and guilt – unproven.", spiritual = "Confession and freedom from guilt (Psalm 32:5)."),
        SoundSpec("f417", "417 Hz", "Solfeggio & tuning tones", "tone", 417.0, gain = 0.5, uses = "Promoted for 'facilitating change' – unproven.", spiritual = "Pray for transformation (2 Corinthians 5:17)."),
        SoundSpec("f432", "432 Hz", "Solfeggio & tuning tones", "tone", 432.0, gain = 0.5, uses = "An alternative tuning some find warmer than 440 Hz. Claims of special harmony with nature are unproven.", spiritual = "Worship and gentle reflection."),
        SoundSpec("f528", "528 Hz", "Solfeggio & tuning tones", "tone", 528.0, gain = 0.45, uses = "Called the 'love frequency' by proponents – unproven. Pleasant for relaxation.", spiritual = "Meditate on God's love (1 John 4:16)."),
        SoundSpec("f639", "639 Hz", "Solfeggio & tuning tones", "tone", 639.0, gain = 0.45, uses = "Promoted for relationships – unproven.", spiritual = "Pray for family unity (Psalm 133)."),
        SoundSpec("f741", "741 Hz", "Solfeggio & tuning tones", "tone", 741.0, gain = 0.4, uses = "Promoted for 'expression' – unproven. Bright tone.", spiritual = "Pray for wise words (Psalm 19:14)."),
        SoundSpec("f852", "852 Hz", "Solfeggio & tuning tones", "tone", 852.0, gain = 0.35, uses = "Promoted for 'intuition' and 'spiritual sight' – unproven.", spiritual = "Pray Ephesians 1:17-18 for the eyes of your understanding."),
        SoundSpec("f963", "963 Hz", "Solfeggio & tuning tones", "tone", 963.0, gain = 0.3, uses = "Promoted as a 'divine connection' tone – unproven. High and bright; keep volume low.", spiritual = "Connection with God comes through Jesus (John 14:6) – use as a quiet backdrop only."),
        SoundSpec("delta", "Delta 2 Hz – deep sleep", "Brainwave (binaural)", "binaural", 140.0, 2.0, uses = "Delta is the brainwave pattern of deep sleep. Some studies suggest binaural beats may help relaxation; evidence is mixed.", spiritual = "Dedicate your sleep to God (Psalm 127:2).", headphones = true),
        SoundSpec("theta", "Theta 6 Hz – meditation & dreams", "Brainwave (binaural)", "binaural", 180.0, 6.0, uses = "Theta is linked with drowsiness, deep relaxation and the edge of sleep.", spiritual = "Quiet meditation; preparing for the dream watch (Job 33:15).", headphones = true),
        SoundSpec("alpha", "Alpha 10 Hz – calm focus", "Brainwave (binaural)", "binaural", 200.0, 10.0, uses = "Alpha is linked with relaxed alertness.", spiritual = "Lectio Divina and Bible reading.", headphones = true),
        SoundSpec("beta", "Beta 18 Hz – active focus", "Brainwave (binaural)", "binaural", 220.0, 18.0, uses = "Beta is linked with active thinking and concentration.", spiritual = "Bible study and sermon preparation.", headphones = true),
        SoundSpec("gamma", "Gamma 40 Hz – alertness", "Brainwave (binaural)", "binaural", 240.0, 40.0, uses = "40 Hz is being researched for attention and memory; findings are early.", spiritual = "Scripture memorisation.", headphones = true),
        SoundSpec("iso-theta", "Isochronic theta 6 Hz", "Brainwave (isochronic)", "isochronic", 200.0, 6.0, gain = 0.6, uses = "Pulsing tone; works without headphones.", spiritual = "Contemplative prayer."),
        SoundSpec("iso-alpha", "Isochronic alpha 10 Hz", "Brainwave (isochronic)", "isochronic", 220.0, 10.0, gain = 0.6, uses = "Pulsing tone for relaxed focus.", spiritual = "Reading and reflection."),
        SoundSpec("heartbeat", "Resting heartbeat (60 bpm)", "Body", "heartbeat", beat = 1.0, uses = "A slow, steady pulse many find soothing; can help settle breathing.", spiritual = "'Be still' – match your breathing to it during prayer."),
    )

    fun byId(id: String) = all.firstOrNull { it.id == id }

    val sessions = listOf(
        SoundSession("s-sleep", "Deep sleep", "Fall asleep peacefully.", listOf("rain", "delta"), 45, listOf("Psalm 4:8", "Proverbs 3:24"), "Lie down, pray the evening prayer, and let the sound fade out on the timer."),
        SoundSession("s-read", "Reading & study", "Focus for Bible reading or study.", listOf("stream", "alpha"), 30, listOf("Psalm 119:105"), "Open the Bible tab and read while the session runs."),
        SoundSession("s-relax", "Relax & unwind", "Calm a busy mind.", listOf("ocean", "f528"), 15, listOf("Matthew 11:28-30"), "Breathe slowly with the waves: in for four, out for six."),
        SoundSession("s-soak", "Soaking prayer", "Rest in God's presence with worship ambience.", listOf("pad-d"), 30, listOf("Psalm 16:11", "Psalm 27:4"), "Lie or sit comfortably. Read a psalm, then rest and listen."),
        SoundSession("s-intercede", "Intercession", "Ambience for extended prayer.", listOf("pad-e", "wind"), 60, listOf("1 Timothy 2:1-4"), "Use the prayer list or your requests from the Journal."),
        SoundSession("s-eyes", "Spiritual sight meditation", "Pray for the eyes of your understanding to be opened.", listOf("pad-a", "f852"), 20, listOf("Ephesians 1:17-18", "Psalm 119:18", "2 Kings 6:17"), "Pray the 'Opening of the spiritual eyes' prayer, then wait quietly. Journal anything you sense and test it with Scripture."),
        SoundSession("s-dream", "Dream watch", "Prepare for restful sleep and dream journaling.", listOf("theta", "rain"), 40, listOf("Job 33:14-16", "Joel 2:28"), "Dedicate your sleep to God. Keep your journal beside you."),
        SoundSession("s-memorise", "Scripture memorisation", "Learn this month's memory verse.", listOf("gamma", "brown"), 15, listOf("Psalm 119:11"), "Repeat the verse aloud in phrases; cover and recall."),
        SoundSession("s-watch", "Night watch", "Stay alert and peaceful during a midnight watch.", listOf("pad-c", "iso-alpha"), 30, listOf("Psalm 119:62", "Habakkuk 2:1"), "Pray the watch prayers. Keep the volume low."),
    )
}
