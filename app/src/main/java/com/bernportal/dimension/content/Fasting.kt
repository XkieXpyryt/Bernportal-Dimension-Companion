package com.bernportal.dimension.content

/**
 * level: 0 = non-food discipline, 1 = partial/selected foods, 2 = food-free with water, 3 = absolute (education only).
 * maxHours: longest timer the app will run for this programme (Angel Mode may extend water fasts, never absolute fasts).
 */
data class FastProgramme(
    val id: String,
    val category: String,
    val title: String,
    val level: Int,
    val summary: String,
    val purpose: String,
    val refs: List<String>,
    val preparation: List<String>,
    val suitable: String,
    val avoid: String,
    val duration: String,
    val defaultHours: Int,
    val maxHours: Int,
    val food: List<String>,
    val hydration: String,
    val prayerPoints: List<String>,
    val readings: List<String>,
    val reflections: List<String>,
    val ending: List<String>,
    val educationOnly: Boolean = false,
    val angelOnly: Boolean = false,
    val permitted: String = "",
)

object FastingLib {
    val categories = listOf("Biblical", "Intermittent", "Lifestyle & non-food", "Angel Mode")

    private val foodAvoid = "Children and teenagers; pregnant or breastfeeding people; anyone with diabetes or blood-sugar problems, an eating disorder or a history of one, who is underweight, has a chronic illness (heart, kidney, liver), takes medicine that must be taken with food, or is recovering from illness or surgery. These groups should speak to a doctor first, or choose a non-food fast instead."
    private val waterNote = "Drink water steadily through the day – roughly 2 litres for most adults, more in hot weather or if active. Pale-yellow urine is a good sign. Unsweetened herbal tea is fine for most people."
    private val standardEnd = listOf(
        "Break the fast with something gentle: water, a little fruit, a light soup or porridge.",
        "Eat slowly and stop before you feel full; return to normal meals over the next few hours.",
        "Give thanks – close with a short prayer and write a reflection in your journal."
    )
    private val commonReflect = listOf(
        "What did God show me through hunger or self-denial today?",
        "Where did I feel weak, and how did I bring that to God?",
        "Who can I bless with the time or money this fast has freed up? (Isaiah 58:7)"
    )

    val all: List<FastProgramme> = listOf(
        // ---------------- BIBLICAL ----------------
        FastProgramme(
            "absolute", "Biblical", "Absolute fast (no food, no water)", 3,
            "Going completely without food and water, as recorded briefly in a few extraordinary moments in Scripture.",
            "In the Bible this was rare, short and tied to a crisis or encounter – never a routine discipline.",
            listOf("Esther 4:16", "Acts 9:9", "Exodus 34:28", "Jonah 3:7"),
            listOf("Read the passages and their context.", "Understand why these accounts were exceptional.", "Choose a safe alternative from this library instead."),
            "This page is for Bible study only. The app does not run a timer for absolute fasting.",
            "Everyone. Going without water quickly causes dehydration, which can damage the kidneys, cause fainting and become life-threatening.",
            "Education only – no schedule is offered.", 0, 0,
            listOf("Not applicable."),
            "Water deprivation is not a wellness practice. Even during a spiritual fast, keep drinking water.",
            listOf("Lord, teach me the heart behind these fasts, not just their outward form.", "Give me wisdom to honour You with my body as Your temple (1 Corinthians 6:19-20)."),
            listOf("Esther 4", "Acts 9:1-19", "Exodus 34:27-35"),
            listOf("What was the crisis or calling in each account?", "How can I seek God with the same urgency in a safe way?"),
            listOf("Choose the Normal fast, an Esther-inspired watch or a Daniel fast instead."),
            educationOnly = true
        ),
        FastProgramme(
            "normal", "Biblical", "Normal fast (water only)", 2,
            "Abstaining from food while drinking water – the most common fast in Scripture.",
            "To humble yourself before God, seek His direction and give focused time to prayer.",
            listOf("Matthew 4:1-2", "Matthew 6:16-18", "Luke 4:1-2", "Isaiah 58:6-9"),
            listOf("For 2–3 days before, reduce caffeine, sugar and heavy meals.", "Decide your purpose and write it down.", "Plan prayer times to replace meal times.", "Tell a family member you are fasting if you live together.", "Complete the safety check first."),
            "Healthy adults who have checked with a doctor if they have any medical condition.",
            foodAvoid,
            "Begin with a sunrise-to-sunset fast (about 12 hours). Extend to 24 hours only once shorter fasts go well. Longer fasts should be supervised by a doctor.",
            12, 24,
            listOf("No food during the fast.", "Water throughout.", "Break with fruit, light soup or porridge."),
            waterNote,
            listOf("Father, I set aside this day to seek Your face.", "Search my heart and show me anything that grieves You (Psalm 139:23-24).", "Give me clear direction for the decisions before me.", "Strengthen my body and keep me safe."),
            listOf("Matthew 6:1-18", "Isaiah 58", "Psalm 63", "Joel 2:12-17"),
            commonReflect, standardEnd, permitted = "Water, unsweetened herbal tea"
        ),
        FastProgramme(
            "partial", "Biblical", "Partial fast", 1,
            "Giving up selected foods or meals for a set time, while still eating enough to stay well.",
            "Self-denial and focus on God without the full physical demand of a food-free fast.",
            listOf("Daniel 10:2-3", "1 Corinthians 10:31"),
            listOf("Choose what to give up: e.g. meat, sweets, fizzy drinks, fried foods, or one meal a day.", "Plan simple replacement meals.", "Set your prayer times."),
            "Most adults. Many people with medical conditions can do a partial fast with their doctor's agreement.",
            "Anyone with an eating disorder or a history of one should not restrict food without their care team's support.",
            "1 to 21 days.", 24 * 7, 24 * 21,
            listOf("Eat balanced meals without the foods you have chosen to give up.", "Include protein, vegetables and whole grains each day."),
            waterNote,
            listOf("Lord, as I give up these foods, let my hunger turn into prayer.", "Break every habit that controls me (1 Corinthians 6:12).", "Teach me contentment."),
            listOf("Daniel 10", "Philippians 4:10-13", "Psalm 27"),
            commonReflect,
            listOf("Reintroduce the foods you gave up one at a time.", "Notice which ones you no longer want to return to."),
            permitted = "Normal meals without the chosen foods"
        ),
        FastProgramme(
            "daniel", "Biblical", "Daniel fast", 1,
            "A plant-based fast of vegetables, fruits, legumes, whole grains, nuts and seeds, with water as the only drink.",
            "Consecration and seeking understanding. Daniel and his friends chose simple food, and God gave them knowledge and understanding (Daniel 1:17).",
            listOf("Daniel 1:8-17", "Daniel 10:2-3"),
            listOf("Clear the kitchen of excluded foods.", "Make a shopping list from the Daniel Fast Academy meal plans.", "Prepare a few batch-cooked meals (beans, stews, soups).", "Choose your daily Bible readings."),
            "Most healthy adults. Usually suitable alongside many medical conditions with a doctor's agreement – check protein and calorie needs.",
            "People who need high protein or calorie intake, are pregnant, or have an eating disorder history should get professional advice.",
            "Commonly 10 or 21 days.", 24 * 10, 24 * 21,
            listOf("Eat: all fruits and vegetables, beans, lentils, peas, brown rice, oats, millet, whole-wheat, unrefined maize, nuts, seeds, olive and plant oils, herbs and spices.",
                "Commonly excluded: meat, fish, eggs, dairy, sugar and sweeteners, white flour and refined grains, fried and processed foods, yeast bread, caffeine, alcohol, fizzy drinks.",
                "Ghanaian ideas: kontomire stew with palm oil (no fish), red-red with plantain, light vegetable soup, brown-rice waakye, tom brown porridge."),
            "Water is the main drink. Fresh fruit-infused water is fine.",
            listOf("Lord, as Daniel purposed in his heart, I purpose to honour You (Daniel 1:8).", "Give me knowledge, skill and understanding (Daniel 1:17).", "Open the eyes of my understanding to Your Word (Ephesians 1:18).", "Let my body, soul and spirit be consecrated to You."),
            listOf("Daniel 1", "Daniel 2:17-23", "Daniel 6", "Daniel 9:1-19", "Daniel 10", "Proverbs 2:1-6", "James 1:5"),
            commonReflect + listOf("What new understanding has God given me this week?"),
            listOf("Reintroduce animal products and refined foods gradually over 3–5 days.", "Keep the habits that served you well."),
            permitted = "Plant foods, water"
        ),
        FastProgramme(
            "esther", "Biblical", "Esther-inspired 3-day watch", 2,
            "A modern, safe devotional programme drawn from Esther's three-day fast before she went to the king.",
            "Courage, intercession for others and seeking God's favour before a major step.",
            listOf("Esther 4:12-17", "Esther 5:1-2", "Esther 8:3-8"),
            listOf("Esther's fast involved no food or water. This programme does NOT copy that.", "Choose one: three daytime water fasts (sunrise to sunset with an evening meal), or a 3-day Daniel fast.", "Set prayer watches with the 3-hour watch reminder."),
            "Healthy adults choosing the daytime version.",
            foodAvoid,
            "3 days – fasting from sunrise to sunset, with a light evening meal and water at all times.", 12, 14,
            listOf("Daytime: no food, water throughout.", "Evening: a light, balanced meal."),
            "Never go without water. " + waterNote,
            listOf("Lord, I come before You for my family, church and nation.", "Grant me favour and courage for the step ahead (Esther 5:2).", "Turn situations around for good (Esther 9:1).", "Use me 'for such a time as this' (Esther 4:14)."),
            listOf("Esther 1-2", "Esther 3-4", "Esther 5-7", "Esther 8-10"),
            commonReflect + listOf("What 'such a time as this' is God placing in front of me?"),
            standardEnd, permitted = "Water throughout; light evening meal"
        ),
        FastProgramme(
            "corporate", "Biblical", "Corporate church fast", 1,
            "A church-wide fast with a shared theme, schedule and prayer points. Each member chooses the fast type that is safe for them.",
            "Unity in seeking God together for the church, community and nation.",
            listOf("Joel 2:15-17", "Acts 13:2-3", "Ezra 8:21-23", "2 Chronicles 20:3-4"),
            listOf("Leaders publish the theme, dates and prayer points (see Community).", "Each member completes their own safety check.", "Members choose a normal, partial, Daniel or non-food fast."),
            "Every member – with the type of fast matched to their health.",
            "Members in the groups listed under food-restriction safety should choose a non-food fast.",
            "As set by the church – often 3, 7 or 21 days.", 24 * 7, 24 * 21,
            listOf("Depends on the fast each member chooses."), waterNote,
            listOf("Lord, unite our church in one heart and one mind (Acts 4:32).", "Send revival to our congregation and community.", "Strengthen our pastors and leaders.", "Heal our land (2 Chronicles 7:14)."),
            listOf("Joel 2", "Acts 2", "Acts 4:23-31", "Nehemiah 1", "2 Chronicles 7:11-16"),
            commonReflect, standardEnd
        ),
        FastProgramme(
            "personal", "Biblical", "Personal consecration fast", 1,
            "An individual season of setting yourself apart to God – you choose a safe fast type, a goal and daily Scripture.",
            "Renewal, holiness, breakthrough in a specific area and a closer walk with God.",
            listOf("Psalm 51:10-12", "Romans 12:1-2", "Joshua 3:5"),
            listOf("Write down your spiritual goal.", "Choose the fast type and length that suits your health.", "Plan morning, midday and evening prayer."),
            "Everyone, with the fast type matched to health.", foodAvoid,
            "3, 7, 14 or 21 days.", 24 * 3, 24 * 21,
            listOf("Depends on the fast type chosen."), waterNote,
            listOf("Create in me a clean heart, O God (Psalm 51:10).", "I present my body as a living sacrifice (Romans 12:1).", "Sanctify me for what You are about to do (Joshua 3:5).", "Open my spiritual eyes and ears to Your voice."),
            listOf("Psalm 51", "Romans 12", "Joshua 3", "John 15", "Ephesians 1:15-23"),
            commonReflect, standardEnd
        ),
        FastProgramme(
            "spiritual-eye", "Biblical", "Fast for spiritual sight & understanding", 1,
            "A 7-day Daniel-style partial fast focused on asking God to open the eyes of your understanding.",
            "Spiritual insight, discernment and understanding of God's Word – the 'opening of the spiritual eye' as Scripture describes it.",
            listOf("Ephesians 1:17-18", "2 Kings 6:17", "Psalm 119:18", "Daniel 1:17", "Luke 24:45"),
            listOf("Plan Daniel-fast meals.", "Prepare a notebook for insights and dreams.", "Reduce screen time, especially at night."),
            "Healthy adults.", foodAvoid, "7 days.", 24 * 7, 24 * 14,
            listOf("Daniel-fast foods (plant-based, unprocessed)."), waterNote,
            listOf("Father of glory, give me the spirit of wisdom and revelation in the knowledge of Christ (Ephesians 1:17).", "Open my eyes, that I may behold wondrous things out of Your law (Psalm 119:18).", "Lord, open my eyes as You opened the eyes of Elisha's servant (2 Kings 6:17).", "Open my understanding to the Scriptures (Luke 24:45).", "Give me discernment to test every spirit (1 John 4:1)."),
            listOf("Ephesians 1", "2 Kings 6:8-23", "Psalm 119:17-40", "Luke 24:13-45", "1 Corinthians 2", "Daniel 2:17-23", "John 16:12-15"),
            listOf("What has God made clearer to me today?", "Did any insight, dream or impression come? Write it down and test it against Scripture.", "How will I act on what I've understood?"),
            standardEnd + listOf("Keep journalling insights for a week after the fast."),
            permitted = "Plant foods, water"
        ),
        // ---------------- INTERMITTENT ----------------
        intermittent("if-12", "12:12", 12, "A gentle start: 12 hours overnight without food, 12-hour eating window (e.g. 7pm–7am)."),
        intermittent("if-14", "14:10", 14, "14 hours fasting, 10-hour eating window (e.g. eat 9am–7pm)."),
        intermittent("if-16", "16:8", 16, "16 hours fasting, 8-hour eating window (e.g. eat 11am–7pm)."),
        intermittent("if-18", "18:6", 18, "18 hours fasting, 6-hour eating window. Only after 16:8 is comfortable."),
        intermittent("if-20", "20:4", 20, "20 hours fasting, 4-hour eating window. Demanding; hard to eat enough nutrition in 4 hours."),
        FastProgramme(
            "if-adf", "Intermittent", "Alternate-day fasting (education)", 2,
            "Alternating normal eating days with very-low-intake days.", "A weight-management approach studied in research; not a spiritual requirement.",
            listOf("1 Corinthians 6:19-20"), listOf("Discuss with your GP or a dietitian before trying."),
            "Healthy adults under professional guidance.", foodAvoid,
            "Education only in this app – speak to a professional for a supervised plan.", 0, 0,
            listOf("Research versions allow ~500 kcal on fasting days."), waterNote,
            listOf("Lord, give me wisdom and self-control in caring for my body."), listOf("Proverbs 25:16", "Galatians 5:22-23"),
            listOf("Am I doing this for health, or out of pressure?"), listOf("Return to regular balanced meals."), educationOnly = true
        ),
        // ---------------- LIFESTYLE & NON-FOOD ----------------
        nonFood("social", "Social media fast", "Step away from social media apps to make space for God, people and rest.", 24 * 7, listOf("Psalm 46:10", "Ephesians 5:15-16")),
        nonFood("tv", "Television & entertainment fast", "Replace TV, films, streaming and gaming with Scripture, worship and conversation.", 24 * 7, listOf("Philippians 4:8", "Psalm 101:3")),
        nonFood("digital", "Digital fast", "Limit phone and internet to essentials only – calls, work, Bible app.", 24, listOf("Mark 1:35", "Luke 5:16")),
        nonFood("habit", "Habit-breaking challenge", "Give up one habit that controls you (e.g. complaining, gossip, a specific substance, overspending) and replace it with prayer.", 24 * 21, listOf("1 Corinthians 6:12", "Galatians 5:16", "Romans 6:12-14")),
        nonFood("discipline", "Personal discipline programme", "Rise early for prayer, keep a daily Bible reading, and serve someone each day.", 24 * 30, listOf("1 Corinthians 9:24-27", "1 Timothy 4:7-8")),
        FastProgramme(
            "fruit-veg", "Lifestyle & non-food", "Fruit & vegetable fast", 1,
            "Eating only fruits and vegetables (raw or cooked) for a short period.", "Simplicity and consecration through a lighter diet.",
            listOf("Genesis 1:29", "Daniel 1:12"), listOf("Plan varied fruits and vegetables, including starchy ones (plantain, yam, sweet potato) for energy."),
            "Healthy adults for short periods.", foodAvoid + " People with diabetes should avoid fruit-only eating because of its sugar load.",
            "1–3 days. Fruit-only diets are not nutritionally complete for long periods.", 24, 72,
            listOf("All fruits and vegetables; include leafy greens, beans if allowed, and avocado or nuts for fat."), waterNote,
            listOf("Thank You, Lord, for every seed-bearing plant You have given us (Genesis 1:29)."), listOf("Genesis 1-2", "Psalm 104"),
            commonReflect, listOf("Return to balanced meals including protein."), permitted = "Fruits, vegetables, water"
        ),
        FastProgramme(
            "sugar-free", "Lifestyle & non-food", "Sugar-free fast", 1,
            "No added sugar, sweets, fizzy drinks, pastries or sweetened drinks.", "Breaking cravings and practising self-control.",
            listOf("Proverbs 25:27", "Galatians 5:22-23"), listOf("Clear sweets from the house.", "Stock fruit and nuts for cravings."),
            "Most people.", "People with diabetes should follow their care plan for blood-sugar management.",
            "7–30 days.", 24 * 7, 24 * 30, listOf("Whole foods; fruit is allowed."), waterNote,
            listOf("Lord, let Your Word be sweeter to me than honey (Psalm 119:103)."), listOf("Psalm 119:97-104", "Galatians 5"),
            commonReflect, listOf("Notice how your taste has changed; reintroduce sweet foods sparingly."), permitted = "Whole foods, fruit, water"
        ),
        FastProgramme(
            "processed", "Lifestyle & non-food", "Processed-food elimination", 1,
            "Cut out ultra-processed foods – packaged snacks, instant noodles, processed meats, fast food.", "Honouring the body as God's temple with real food.",
            listOf("1 Corinthians 6:19-20", "1 Corinthians 10:31"), listOf("Plan home-cooked meals for the week.", "Use the meal planner to build a shopping list."),
            "Everyone.", "No specific restrictions – this is a healthy eating change.",
            "14–30 days.", 24 * 14, 24 * 30, listOf("Fresh foods, home cooking, whole grains, beans, fish, eggs, vegetables, fruit."), waterNote,
            listOf("Lord, give me discipline and wisdom in what I eat."), listOf("Proverbs 23:1-3", "Daniel 1"),
            commonReflect, listOf("Keep the habits that served you well."), permitted = "Whole, home-cooked foods"
        ),
        // ---------------- ANGEL MODE ----------------
        FastProgramme(
            "angel-watch", "Angel Mode", "Angel Mode: 7-day consecration watch", 2,
            "An intense, opt-in programme: daytime water fasts, Daniel-fast evening meals, and prayer at every 3-hour watch around the clock for seven days.",
            "Deep consecration, intercession and spiritual focus. Intensity comes from prayer, not from pushing the body further.",
            listOf("Luke 2:36-37", "Psalm 119:62", "Psalm 119:164", "Mark 13:35-37"),
            listOf("Turn on the 3-hourly prayer watch reminders.", "Arrange lighter work or a quiet week if possible.", "Complete the safety check – Angel Mode still respects it.", "Sleep in blocks between watches; skipping sleep is not required."),
            "Healthy adults who have already completed shorter fasts without problems.", foodAvoid,
            "7 days: water fast from waking until 6pm, then a Daniel-fast meal.", 24 * 7, 24 * 7,
            listOf("Daytime: water only.", "Evening: one Daniel-fast meal and a small snack if needed."),
            "Water every hour you are awake. Never go without water in Angel Mode.",
            listOf("00:00 – Lord, I watch with You in the night (Psalm 119:62).", "03:00 – Let Your will be done in my life and family.", "06:00 – Morning dedication: I present myself to You.", "09:00 – Pour out Your Spirit (Acts 2:15-17).", "12:00 – Protection and provision for the day.", "15:00 – Hour of prayer (Acts 3:1): healing and mercy.", "18:00 – Evening thanksgiving and repentance.", "21:00 – Peace, rest and guarding of my dreams."),
            listOf("Luke 2:25-38", "Acts 10:1-33", "Psalm 119:145-176", "Matthew 26:36-46", "Isaiah 62", "Habakkuk 2:1-3", "Revelation 8:1-5"),
            commonReflect + listOf("What did God say to me in the night watches?"),
            standardEnd + listOf("Rest for at least two normal nights before resuming full activity."),
            angelOnly = true, permitted = "Water; evening Daniel meal"
        ),
        FastProgramme(
            "angel-extended", "Angel Mode", "Angel Mode: extended water fast (up to 72 hours)", 2,
            "A water-only fast of 36–72 hours, available only in Angel Mode, with mandatory symptom check-ins.",
            "An extended season of prayer for a serious need, following biblical patterns of extended fasting.",
            listOf("Matthew 17:21", "Nehemiah 1:4", "Ezra 10:6"),
            listOf("Only attempt after successful 24-hour fasts.", "Tell someone you are doing this and ask them to check on you.", "Speak to your GP first if you take any medicine.", "Plan a rest day; avoid driving or hard physical work."),
            "Healthy adults with previous fasting experience and no medical conditions.",
            "Everyone listed under food-restriction safety, plus anyone with a heart rhythm problem, gout, kidney disease or low blood pressure. Stop immediately if any warning symptom appears.",
            "36, 48 or 72 hours. The app will not run a water fast beyond 72 hours – longer fasts need medical supervision.", 36, 72,
            listOf("Water only. Unsweetened herbal tea is fine.", "A pinch of salt in water can help some people – ask your pharmacist if you have blood pressure concerns."),
            "Drink water steadily – about 2–3 litres a day.",
            listOf("Lord, I seek You with my whole heart.", "Here is the specific need I bring before You – I trust Your timing and Your answer.", "Keep me safe and give me wisdom to stop if my body tells me to."),
            listOf("Nehemiah 1", "Daniel 9", "Matthew 17:14-21", "Psalm 42", "Psalm 91"),
            commonReflect,
            listOf("Break the fast with small portions of soup, fruit or yoghurt.", "After 48 hours or more, keep meals small and simple for 1–2 days.", "Seek medical advice if you feel unwell when eating again."),
            angelOnly = true, permitted = "Water, herbal tea"
        ),
    )

    private fun intermittent(id: String, name: String, hours: Int, what: String) = FastProgramme(
        id, "Intermittent", "Intermittent fasting $name", 2,
        what,
        "An optional nutrition practice that some people find helpful for routine and weight management. It is not a measure of spiritual maturity.",
        listOf("1 Corinthians 6:19-20", "1 Corinthians 10:31", "Ecclesiastes 3:1"),
        listOf("Choose an eating window that fits your work and family meals.", "Start with 12:12 and progress only if you feel well.", "Plan nourishing meals for your eating window."),
        "Healthy adults.", foodAvoid,
        "Daily or a few days a week. The app never increases the length automatically.", hours, hours,
        listOf("Eat balanced meals in the window: protein (beans, fish, eggs, chicken), vegetables, whole grains, healthy fats.", "Don't try to 'make up' with very large meals.", "Possible benefits: routine, fewer late-night snacks, may support weight management.", "Limitations: hunger, irritability, poor sleep, and it may not suit shift workers or very active people."),
        waterNote + " Water, black coffee and plain tea are fine in the fasting window.",
        listOf("Lord, help me care for my body with wisdom.", "Give me self-control (Galatians 5:23)."),
        listOf("Ecclesiastes 3:1-8", "Proverbs 25:28", "1 Timothy 4:7-8"),
        listOf("Do I feel better or worse on this schedule?", "Am I eating enough good food in my window?"),
        listOf("Break the fast with a balanced meal rather than snacks."),
        permitted = "Water, black coffee, plain tea"
    )

    private fun nonFood(id: String, title: String, what: String, hours: Int, refs: List<String>) = FastProgramme(
        id, "Lifestyle & non-food", title, 0, what,
        "A meaningful fast for everyone – including those who should not restrict food for health reasons.",
        refs,
        listOf("Decide exactly what you are fasting from and for how long.", "Plan what you will do with the time instead (prayer, Bible, family, serving).", "Tell people who might need to reach you differently."),
        "Everyone, including children (with parents), pregnant people and those with medical conditions.",
        "No health restrictions.", "1 day to 4 weeks.", hours, 24 * 40,
        listOf("Eat normally and healthily."), "Normal hydration.",
        listOf("Lord, fill the space I am creating with Your presence.", "Free me from anything that has too much hold on my attention.", "Help me redeem the time (Ephesians 5:16)."),
        refs + listOf("Psalm 27:4", "Luke 10:38-42"),
        listOf("What did I do with the time I gained?", "Which habits do I want to keep after this fast?"),
        listOf("Return gradually and set new healthy boundaries."),
        permitted = "Normal meals"
    )

    fun byId(id: String) = all.firstOrNull { it.id == id }

    val warningSymptoms = listOf(
        "Fainting or nearly fainting", "Confusion or difficulty concentrating", "Severe dizziness", "Significant weakness",
        "Chest pain or a racing / irregular heartbeat", "Signs of severe dehydration (very dark urine, no urine, dry mouth, sunken eyes)",
        "Persistent vomiting", "Shaking, sweating or feeling faint (possible low blood sugar)"
    )

    val screeningQuestions = listOf(
        "under18" to "I am under 18",
        "pregnant" to "I am pregnant or breastfeeding",
        "diabetes" to "I have diabetes or blood-sugar problems",
        "ed" to "I have, or have had, an eating disorder",
        "underweight" to "I am underweight or have been told I am malnourished",
        "chronic" to "I have a heart, kidney, liver or other chronic condition",
        "meds" to "I take medicine that must be taken with food or at regular times",
        "recovering" to "I am recovering from illness or surgery",
    )

    val breakingFast = listOf(
        "Start small: a glass of water, then a little fruit (e.g. watermelon, pawpaw, banana), light soup, or porridge such as oats, tom brown or hausa koko.",
        "Eat slowly and chew well. Wait 20–30 minutes before eating more.",
        "Next meal: something balanced and soft – rice with light stew, boiled yam with kontomire, beans, fish, eggs, vegetables.",
        "Foods that can be hard after longer fasts: very fatty or fried foods, large amounts of meat, very spicy dishes, fizzy drinks, alcohol, large amounts of sugar.",
        "Keep drinking water.",
        "After a fast of more than 48 hours, keep portions small for a day or two.",
        "Seek medical advice before or after a long fast if you have a medical condition, are underweight, or feel unwell when eating again – this can include a rare but serious problem called refeeding syndrome."
    )
}
