package com.bernportal.dimension.content

data class JourneyDay(
    val day: Int,
    val theme: String,
    val ref: String,
    val reflection: String,
    val prayerFocus: String,
    val gratitude: String,
    val action: String,
)

/** 365-day spiritual transformation journey: one Scripture each day, grouped into twelve monthly themes. */
object Journey {
    private val months: List<List<String>> = listOf(
        // January – New beginnings
        listOf("Genesis 1:1-5", "Isaiah 43:18-19", "2 Corinthians 5:17", "Lamentations 3:22-24", "Ezekiel 36:26", "Psalm 90:12", "Proverbs 16:3", "Jeremiah 29:11-13", "Philippians 3:12-14", "Isaiah 40:28-31", "John 3:1-8", "Psalm 37:3-5", "Habakkuk 2:2-3", "Joshua 1:6-9", "Romans 12:1-2", "Psalm 1", "Matthew 6:33", "Ecclesiastes 3:1-8", "Revelation 21:1-5", "Psalm 51:10-12", "Colossians 3:1-4", "Isaiah 58:11", "Proverbs 3:5-10", "Psalm 16:11", "Ephesians 4:22-24", "Micah 6:8", "Luke 5:1-11", "Psalm 32:8", "Isaiah 30:21", "James 4:13-15", "Psalm 121"),
        // February – Love
        listOf("1 John 4:7-12", "John 3:16-17", "Romans 5:6-8", "1 Corinthians 13:1-7", "1 Corinthians 13:8-13", "Jeremiah 31:3", "Zephaniah 3:17", "Song of Solomon 8:6-7", "John 15:9-13", "Romans 8:35-39", "Ephesians 3:14-19", "1 John 3:16-18", "Luke 10:25-37", "Matthew 5:43-48", "John 13:34-35", "Colossians 3:12-14", "1 Peter 4:8", "Hosea 11:1-4", "Luke 15:11-24", "Psalm 136:1-9", "Deuteronomy 7:7-9", "Ruth 1:16-17", "Proverbs 17:17", "Galatians 5:13-14", "Romans 12:9-13", "1 John 4:16-19", "Psalm 103:8-13", "Isaiah 49:15-16", "Philippians 1:9-11"),
        // March – Repentance & renewal
        listOf("Psalm 51:1-9", "Joel 2:12-13", "Isaiah 1:18", "Acts 3:19-20", "2 Chronicles 7:14", "1 John 1:5-9", "Luke 15:1-7", "Psalm 32:1-5", "Isaiah 55:6-7", "Hosea 6:1-3", "Luke 19:1-10", "Romans 2:4", "2 Corinthians 7:10", "Psalm 139:23-24", "Jonah 3:1-10", "Nehemiah 9:1-3", "Isaiah 57:15", "Matthew 3:1-8", "Ezekiel 18:30-32", "James 4:7-10", "Psalm 103:10-12", "Micah 7:18-19", "Hebrews 12:1-2", "Romans 6:1-11", "Galatians 2:20", "Titus 3:3-7", "Lamentations 3:40-41", "Psalm 85:4-7", "Isaiah 44:22", "Revelation 3:19-20", "Zechariah 1:3"),
        // April – The cross & resurrection
        listOf("Isaiah 53:1-6", "Isaiah 53:7-12", "Psalm 22:1-18", "Matthew 26:36-46", "Luke 22:39-46", "John 18:1-11", "Mark 15:1-20", "Luke 23:26-43", "John 19:16-30", "Matthew 27:45-54", "Hebrews 9:11-14", "1 Peter 2:21-25", "Colossians 2:13-15", "Romans 3:21-26", "John 20:1-18", "Luke 24:1-12", "Luke 24:13-35", "John 20:19-29", "1 Corinthians 15:1-8", "1 Corinthians 15:50-58", "Romans 6:4-11", "Philippians 2:5-11", "Philippians 3:7-11", "1 Peter 1:3-9", "Revelation 1:17-18", "John 11:21-27", "Romans 8:31-34", "Hebrews 12:2-3", "Galatians 6:14", "John 21:15-19"),
        // May – The Holy Spirit
        listOf("John 14:15-18", "John 14:25-27", "John 16:7-15", "Acts 1:4-8", "Acts 2:1-13", "Acts 2:14-21", "Acts 2:37-47", "Ezekiel 37:1-14", "Joel 2:28-29", "Romans 8:9-17", "Romans 8:26-27", "Galatians 5:16-25", "1 Corinthians 12:4-11", "1 Corinthians 2:9-16", "Ephesians 5:15-20", "Ephesians 1:13-14", "Zechariah 4:6", "Isaiah 11:1-3", "Isaiah 61:1-3", "Luke 4:16-21", "Acts 4:23-31", "Acts 10:44-48", "Luke 11:9-13", "John 7:37-39", "2 Corinthians 3:17-18", "1 Thessalonians 5:19-22", "Titus 3:4-6", "Ephesians 4:30-32", "Micah 3:8", "Acts 13:1-3", "Romans 15:13"),
        // June – Faith
        listOf("Hebrews 11:1-6", "Hebrews 11:7-12", "Hebrews 11:17-27", "Hebrews 11:32-40", "Romans 4:16-22", "Romans 10:8-17", "Mark 11:20-25", "Matthew 17:14-20", "Mark 5:25-34", "Matthew 8:5-13", "Mark 9:17-24", "Luke 7:36-50", "Genesis 12:1-4", "Genesis 22:1-14", "Daniel 3:13-18", "Daniel 3:19-30", "1 Samuel 17:32-37", "1 Samuel 17:41-50", "2 Corinthians 5:7", "James 2:14-26", "James 1:2-8", "1 Peter 1:6-9", "Habakkuk 3:17-19", "Psalm 27:13-14", "Matthew 14:22-33", "Joshua 6:1-5", "Romans 1:16-17", "Galatians 3:6-9", "Ephesians 2:8-10", "1 John 5:4-5"),
        // July – Prayer
        listOf("Matthew 6:5-13", "Luke 11:1-10", "Luke 18:1-8", "Philippians 4:4-7", "1 Thessalonians 5:16-18", "James 5:13-18", "Psalm 145:17-19", "Jeremiah 33:3", "Matthew 7:7-11", "John 15:7-8", "John 16:23-24", "1 John 5:14-15", "Daniel 6:10-11", "Daniel 9:1-19", "Nehemiah 1:1-11", "1 Samuel 1:9-20", "1 Kings 18:41-46", "2 Kings 19:14-19", "Psalm 5:1-3", "Psalm 86:1-7", "Mark 1:35", "Luke 6:12-13", "John 17:1-11", "John 17:20-26", "Ephesians 6:18-20", "Colossians 4:2-4", "1 Timothy 2:1-4", "Acts 12:5-17", "Hebrews 4:14-16", "Romans 12:12", "Psalm 141:1-2"),
        // August – Wisdom
        listOf("Proverbs 1:1-7", "Proverbs 2:1-11", "Proverbs 3:13-18", "Proverbs 4:5-13", "Proverbs 8:10-21", "Proverbs 9:10-12", "James 1:5-6", "James 3:13-18", "1 Kings 3:5-14", "Ecclesiastes 12:9-14", "Colossians 2:2-3", "1 Corinthians 1:18-25", "1 Corinthians 2:6-10", "Psalm 111:10", "Psalm 119:97-105", "Proverbs 11:2", "Proverbs 12:15", "Proverbs 15:1-4", "Proverbs 16:16-24", "Proverbs 18:13-15", "Proverbs 19:20-21", "Proverbs 22:1-6", "Proverbs 24:3-6", "Proverbs 27:1-6", "Proverbs 31:10-31", "Ephesians 5:15-17", "Matthew 7:24-27", "Daniel 2:20-23", "Isaiah 11:2", "Job 28:20-28", "Luke 2:40-52"),
        // September – Fruitfulness & harvest
        listOf("John 15:1-8", "Psalm 1:1-3", "Jeremiah 17:7-8", "Galatians 6:7-10", "2 Corinthians 9:6-11", "Matthew 13:1-9", "Matthew 13:18-23", "Mark 4:26-29", "Matthew 9:35-38", "John 4:34-38", "Luke 13:6-9", "Colossians 1:9-12", "Philippians 1:9-11", "Galatians 5:22-23", "Isaiah 61:3", "Psalm 92:12-15", "Hosea 10:12", "Genesis 26:12-14", "Malachi 3:10-12", "Deuteronomy 28:1-8", "Proverbs 3:9-10", "Luke 6:38", "Matthew 25:14-30", "Ecclesiastes 11:1-6", "2 Peter 1:5-8", "Psalm 126", "Isaiah 55:10-13", "Haggai 1:5-9", "Joel 2:21-26", "Amos 9:13-15"),
        // October – Spiritual warfare & standing firm
        listOf("Ephesians 6:10-13", "Ephesians 6:14-18", "2 Corinthians 10:3-5", "James 4:7-8", "1 Peter 5:8-11", "Luke 10:17-20", "Colossians 2:13-15", "1 John 4:1-4", "Matthew 4:1-11", "Psalm 91:1-8", "Psalm 91:9-16", "Isaiah 54:14-17", "Romans 8:31-39", "Revelation 12:10-11", "2 Kings 6:13-17", "Exodus 14:13-14", "2 Chronicles 20:14-22", "Psalm 18:1-6", "Psalm 18:28-36", "Psalm 144:1-2", "Isaiah 59:19", "Zechariah 4:6-7", "Daniel 10:10-14", "Matthew 16:18-19", "Mark 16:15-18", "Acts 16:16-18", "Acts 19:11-20", "1 Corinthians 16:13", "2 Timothy 1:7", "Hebrews 2:14-15", "Romans 16:20"),
        // November – Thanksgiving
        listOf("Psalm 100", "Psalm 103:1-5", "Psalm 107:1-9", "Psalm 136:1-9", "Psalm 136:10-26", "1 Chronicles 16:8-13", "1 Chronicles 16:23-36", "Luke 17:11-19", "Philippians 4:10-13", "Colossians 3:15-17", "1 Thessalonians 5:16-18", "Ephesians 5:18-20", "2 Corinthians 9:12-15", "Psalm 9:1-2", "Psalm 34:1-8", "Psalm 92:1-4", "Psalm 95:1-7", "Psalm 116:12-19", "Psalm 118:1-14", "Psalm 118:19-29", "Psalm 138", "Psalm 145:1-10", "Psalm 146", "Psalm 147:1-11", "Psalm 148", "Psalm 150", "Daniel 2:19-23", "Jonah 2:7-9", "Hebrews 13:15-16", "Revelation 7:9-12"),
        // December – Hope & the coming of Christ
        listOf("Isaiah 9:2-7", "Isaiah 11:1-10", "Isaiah 40:1-11", "Isaiah 7:14", "Micah 5:2-5", "Luke 1:26-38", "Luke 1:39-56", "Luke 1:67-79", "Matthew 1:18-25", "Luke 2:1-7", "Luke 2:8-20", "Luke 2:21-38", "Matthew 2:1-12", "John 1:1-14", "Galatians 4:4-7", "Titus 2:11-14", "Hebrews 1:1-4", "Romans 15:4-13", "Romans 5:1-5", "1 Peter 1:3-5", "Hebrews 6:17-20", "Lamentations 3:21-26", "Psalm 130", "Isaiah 35", "Revelation 21:1-7", "Revelation 22:1-5", "Revelation 22:12-21", "1 Thessalonians 4:13-18", "Titus 3:4-7", "Psalm 90:1-2", "Numbers 6:24-26"),
    )

    val refs: List<String> = months.flatten()

    private val reflections = listOf(
        "What does this passage show me about who God is?",
        "What does it show me about myself?",
        "Is there a promise to hold on to, a command to obey or an example to follow?",
        "Which word or phrase stands out, and why?",
        "How would my day look different if I truly believed this?",
        "Where do I see this truth at work in my life already?",
        "What is God inviting me to let go of?",
    )
    private val actions = listOf(
        "Share this verse with someone today.", "Memorise one sentence from the passage.", "Do one hidden act of kindness.",
        "Spend five minutes in silence after reading.", "Write a short prayer based on the passage.", "Call or message someone who needs encouragement.",
        "Take a 10-minute prayer walk.",
    )
    private val focus = listOf(
        "Pray for your family.", "Pray for your church and its leaders.", "Pray for your workplace or studies.", "Pray for your town and nation.",
        "Pray for someone who doesn't yet know Jesus.", "Pray for the sick and those who care for them.", "Pray for your own growth in this month's theme.",
    )
    private val gratitude = listOf(
        "Thank God for one person in your life.", "Thank God for something in creation.", "Thank God for an answered prayer.",
        "Thank God for your health and body.", "Thank God for provision this week.", "Thank God for His Word.", "Thank God for a hard thing He is using for good.",
    )

    fun day(n: Int): JourneyDay {
        val d = ((n - 1) % refs.size + refs.size) % refs.size
        var acc = 0; var month = 0
        for ((i, m) in months.withIndex()) { if (d < acc + m.size) { month = i; break }; acc += m.size }
        return JourneyDay(
            n, MeditationLib.monthlyThemes[month], refs[d],
            reflections[d % reflections.size], focus[(d + 3) % focus.size], gratitude[(d + 5) % gratitude.size], actions[(d + 1) % actions.size]
        )
    }

    val length get() = refs.size

    /** Whole-Bible reading plan: all 1,189 chapters spread over 365 days. */
    fun readingPlanDay(day: Int, chapterList: List<Pair<Int, Int>>): List<Pair<Int, Int>> {
        if (chapterList.isEmpty()) return emptyList()
        val per = chapterList.size / 365.0
        val from = ((day - 1) * per).toInt()
        val to = (day * per).toInt().coerceAtMost(chapterList.size)
        return chapterList.subList(from.coerceAtMost(to), to)
    }
}
