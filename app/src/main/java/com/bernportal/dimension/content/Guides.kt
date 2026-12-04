package com.bernportal.dimension.content

data class Guide(val id: String, val title: String, val area: String, val steps: List<String>)
data class Article(val title: String, val area: String, val body: String)

object Guides {
    val workflows = listOf(
        Guide("wf-fast", "Starting a fasting programme", "Fasting", listOf(
            "Open Fasting from the bottom bar.", "Choose a category: Biblical, Intermittent or Lifestyle & non-food.",
            "Open a programme and read its guidance, Scriptures and who should avoid it.", "Complete the safety check (once every 90 days).",
            "Tap Start, choose start time, duration and reminders.", "Follow the live timer; use Pause or Stop at any time.",
            "Record how you feel and add notes during the fast.", "Tap End fast and read 'How to end safely'.", "Review your history and calendar.")),
        Guide("wf-pray", "Starting a prayer session", "Prayer", listOf(
            "Open Prayer.", "Choose a category or search.", "Read the Bible references (tap to read in full).", "Choose a session length (1–60 minutes).",
            "Tap Begin – the timer rings bells at intervals with Scripture prompts.", "Save notes or add a prayer request to your journal.", "Set a follow-up reminder.")),
        Guide("wf-med", "Starting Bible meditation", "Meditation", listOf(
            "Open Meditation.", "Choose a daily practice, a level, or today's 365-day journey entry.", "Read the Scripture.",
            "Choose narration (spoken) or silent mode, and a duration.", "Start the session and follow each step.", "Answer the reflection questions.", "Save to your journal.")),
        Guide("wf-food", "Creating a nutrition plan", "Nutrition", listOf(
            "Open Nutrition.", "Choose a dietary preference (e.g. Daniel, vegan, diabetes-friendly, Ghanaian).", "Tap Generate week, or set each meal yourself.",
            "Open any meal to review ingredients, allergens and preparation.", "Tap Shopping list to build a list from the plan.", "Tick items off as you shop.")),
        Guide("wf-fit", "Starting a fitness programme", "Fitness", listOf(
            "Open Fitness.", "Choose Home or Gym, and your level.", "Pick a workout or a 7–90 day programme.", "Review each exercise's instructions and modifications.",
            "Start the workout player – it counts down work and rest with bells.", "Mark complete; it's logged to My Journey.", "Review progress weekly.")),
        Guide("wf-sound", "Using Sounds", "Sounds", listOf(
            "Open Sounds.", "Tap a sound to play; tap more to layer up to three.", "Choose a sleep timer – sounds fade out gently.",
            "Use headphones for binaural beats.", "Or choose a guided session (sleep, study, soaking prayer, dream watch).")),
        Guide("wf-remind", "Setting reminders & the 3-hour prayer watches", "Reminders", listOf(
            "Open the side menu → Reminders.", "Turn on any preset (morning prayer, verse, hydration, watches) or add your own.",
            "For the 3-hourly watches (00, 03, 06 … 21) turn on 'Prayer watch'.", "Choose sound & vibration, vibration only, or silent.",
            "Allow notifications and 'Alarms & reminders' when Android asks.", "Set quiet hours in Settings (fasting and watch alerts still ring).")),
        Guide("wf-church", "Running a church fast", "Community", listOf(
            "Open Community → Create group.", "Add a corporate fasting programme with dates and theme.", "Post announcements.",
            "Tap Share to send the group code by WhatsApp, email or SMS.", "Members tap Join with code and paste it.", "Each member chooses a fast that is safe for them.")),
        Guide("wf-backup", "Backing up your data", "Settings", listOf(
            "Open Settings → Backup & restore.", "Tap Export backup and choose Google Drive or a folder on your phone.",
            "To restore, tap Import backup and choose the file.", "Your journal and prayer requests never leave your phone unless you export them.")),
    )

    val faqs = listOf(
        "Does the app need the internet?" to "No. The Bible, prayers, programmes, sounds and your records all work offline.",
        "Where is my data stored?" to "Privately on your phone. Nothing is sent to any server. You choose when to export a backup (for example to your Google Drive).",
        "Why won't the app run a dry (no water) fast?" to "Going without water is dangerous and can harm your kidneys within a day. The Bible accounts are studied in the Absolute fast page; the app offers safe alternatives.",
        "What is Angel Mode?" to "An opt-in mode for experienced, healthy adults that unlocks intense consecration programmes: round-the-clock prayer watches and water fasts up to 72 hours. It never removes water, the stop button or the safety check.",
        "Why don't I earn badges for longer fasts?" to "Fasting is between you and God (Matthew 6:16-18). Achievements celebrate consistency in prayer, Scripture and healthy habits – never extreme duration.",
        "Reminders don't ring on time" to "Allow 'Alarms & reminders' for the app in Android settings and exclude it from battery optimisation.",
        "Which Bible translation is used?" to "The King James Version (KJV), which is in the public domain. Every reference in the app is pulled from the bundled KJV text, so quotations are exact.",
        "Is the Companion an AI?" to "The Companion is an offline guide built into the app. It searches the app's content and builds schedules from it. It doesn't send anything online and never invents Scripture.",
    )

    val learning = listOf(
        Article("What is biblical fasting?", "Fasting", "Fasting in Scripture is voluntarily going without food (or something else) for a period in order to seek God. Jesus assumed His followers would fast ('when you fast', Matthew 6:16) and taught that it should be done secretly, for God and not for show. Isaiah 58 shows that God values fasting that leads to justice, generosity and humility."),
        Article("Fasting is not earning", "Fasting", "Fasting doesn't twist God's arm or earn His love. It humbles us, sharpens our hunger for Him and makes room for prayer. Answers come by grace."),
        Article("When not to fast from food", "Safety", "Children and teenagers, pregnant or breastfeeding people, people with diabetes, eating disorders, low body weight or chronic illness, those on medication that needs food, and people recovering from illness should not restrict food without medical advice. A non-food fast is a meaningful alternative."),
        Article("Prayer watches", "Prayer", "The Bible mentions night watches (Psalm 63:6, Lamentations 2:19) and set hours of prayer (Acts 3:1, Acts 10:9). Many churches pray in eight three-hour watches. Use them as a rhythm, not a rule – rest and sleep are gifts from God (Psalm 127:2)."),
        Article("Binding and loosing", "Prayer", "Jesus gave His disciples authority to bind and loose (Matthew 16:19; 18:18). Christians understand this as authority to declare God's will, resist the enemy and proclaim freedom in Jesus' name – always under God's authority, not as a technique."),
        Article("Christian meditation vs. emptying the mind", "Meditation", "Biblical meditation (Hebrew hagah) means to murmur, ponder and chew on God's Word (Joshua 1:8; Psalm 1:2). The goal isn't an empty mind but a mind filled with Scripture and fixed on God."),
        Article("Dreams and visions: testing", "Meditation", "God can speak through dreams (Genesis 37, Matthew 1-2, Acts 16:9), but most dreams are ordinary. Test everything (1 Thessalonians 5:21): does it agree with Scripture, glorify Jesus, produce peace and love, and is it confirmed by mature believers?"),
        Article("Opening the spiritual eye – what Scripture means", "Meditation", "Ephesians 1:18 prays that 'the eyes of your understanding' be enlightened – spiritual insight into God's hope, inheritance and power. 2 Kings 6:17 shows God opening a servant's eyes to see His protection. The Bible presents this as God's gift in answer to prayer, grounded in His Word."),
        Article("Eating well while fasting", "Nutrition", "Outside fasting hours, eat balanced meals: half your plate vegetables, a quarter protein (beans, fish, eggs, chicken), a quarter whole grains or starchy foods (brown rice, yam, plantain, oats). Drink plenty of water."),
        Article("Refeeding after long fasts", "Nutrition", "After several days without food, eating large amounts suddenly can cause dangerous shifts in salts and fluids (refeeding syndrome). This is rare in healthy people after short fasts, but anyone who has fasted for many days, is underweight or unwell should get medical advice before eating normally again."),
        Article("Exercise and fasting", "Fitness", "Light activity like walking and stretching is usually fine during a fast. Save intense exercise for eating days. Stop if you feel dizzy, faint or weak."),
        Article("Body as a temple", "Fitness", "'Your body is the temple of the Holy Ghost' (1 Corinthians 6:19). Caring for our bodies through movement, rest and good food is an act of stewardship – not vanity, and not a measure of holiness."),
    )

    private val versesOfDay = listOf(
        "Lamentations 3:22-23", "Psalm 118:24", "Isaiah 41:10", "Philippians 4:13", "Proverbs 3:5-6", "Jeremiah 29:11", "Psalm 46:1",
        "Joshua 1:9", "Romans 8:28", "Matthew 6:33", "Isaiah 40:31", "Psalm 23:1", "2 Corinthians 5:17", "John 14:27",
        "Psalm 37:4", "Philippians 4:6-7", "Romans 15:13", "Psalm 91:1-2", "Hebrews 11:6", "Isaiah 26:3", "Galatians 6:9",
        "James 1:5", "Psalm 121:1-2", "1 Peter 5:7", "Psalm 34:8", "Micah 6:8", "John 15:5", "Ephesians 3:20",
        "Psalm 27:1", "Deuteronomy 31:6", "2 Timothy 1:7", "Proverbs 16:3", "Psalm 16:11", "Romans 12:2", "Matthew 11:28",
        "Isaiah 43:19", "Psalm 139:14", "1 John 4:19", "Zephaniah 3:17", "Psalm 5:12", "Philippians 4:19", "Colossians 3:23",
        "Psalm 119:105", "Ephesians 1:18", "Psalm 62:1", "Hebrews 4:16", "Psalm 100:4", "Nahum 1:7", "John 10:10",
        "1 Corinthians 16:13", "Psalm 145:18", "Isaiah 54:17", "Exodus 14:14", "Psalm 32:8", "Romans 8:37", "Habakkuk 3:19",
        "Psalm 103:2", "Matthew 5:16", "John 8:36", "Psalm 84:11", "Numbers 6:24-26", "Isaiah 58:11", "Psalm 147:3",
        "Mark 11:24", "Proverbs 18:10", "Psalm 55:22", "Jeremiah 33:3", "Luke 1:37", "Psalm 31:24", "Romans 5:8",
    )

    private val dayTheme = mapOf(
        1 to "Sunday – a day of worship and rest", 2 to "Monday – God goes before you this week", 3 to "Tuesday – God provides",
        4 to "Wednesday – wisdom for the middle of the week", 5 to "Thursday – His love never fails", 6 to "Friday – remember the cross",
        7 to "Saturday – rest and restoration",
    )

    fun verseOfDay(dayOfYear: Int) = versesOfDay[(dayOfYear - 1).mod(versesOfDay.size)]
    fun themeOfDay(dayOfWeek: Int) = dayTheme[dayOfWeek] ?: ""

    val disclaimer = "Bernportal Dimension Companion offers general spiritual and wellness guidance. It is not a substitute for professional medical, nutritional, fitness or mental-health advice. Always consult a qualified professional about your health. In an emergency call 999 (UK) or your local emergency number."
}
