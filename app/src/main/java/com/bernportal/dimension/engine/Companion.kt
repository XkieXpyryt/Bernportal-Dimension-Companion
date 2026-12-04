package com.bernportal.dimension.engine

import com.bernportal.dimension.content.FastingLib
import com.bernportal.dimension.content.FitnessLib
import com.bernportal.dimension.content.Guides
import com.bernportal.dimension.content.MeditationLib
import com.bernportal.dimension.content.NutritionLib
import com.bernportal.dimension.content.PrayerLib
import com.bernportal.dimension.data.Store

/** A link the Companion can offer: kind = prayer, fast, meditation, food, workout, verse, screen */
data class CLink(val kind: String, val id: String, val label: String)
data class CReply(val text: String, val links: List<CLink> = emptyList())

/**
 * Bernportal Dimension Companion – an offline guide. It only recommends content that exists
 * in the app and quotes Scripture solely from the bundled KJV, so it cannot invent verses.
 */
object CompanionBrain {
    private val emergency = listOf("chest pain", "faint", "fainted", "passed out", "can't breathe", "cannot breathe", "confused", "vomiting", "collapsed", "unconscious")
    private val crisis = listOf("suicide", "kill myself", "end my life", "self harm", "self-harm", "hurt myself", "don't want to live", "want to die")
    private val medical = listOf("diabetes", "diabetic", "insulin", "pregnant", "breastfeeding", "medication", "medicine", "tablets", "eating disorder", "anorexia", "bulimia", "kidney", "heart condition", "blood pressure", "surgery")
    private val diagnose = listOf("diagnose", "what illness", "do i have", "prescribe", "what dose", "stop taking")

    fun reply(input: String): CReply {
        val q = input.lowercase().trim()
        if (q.isBlank()) return CReply("Ask me about prayers, Scripture, fasting, meals, workouts or your weekly schedule.")

        if (crisis.any { q.contains(it) }) return CReply(
            "I'm really sorry you're feeling this way. You matter to God and to the people around you, and you don't have to carry this alone. " +
                "Please reach out now: in the UK call Samaritans on 116 123 (free, 24/7), text SHOUT to 85258, or call 999 if you are in immediate danger. " +
                "In Ghana, call the Mental Health Authority helpline or go to the nearest hospital. If you can, tell someone you trust – a friend, family member or pastor – what you're going through.",
            listOf(CLink("prayer", "emotional", "Prayer for emotional strength"), CLink("verse", "Psalm 34:18", "Psalm 34:18"))
        )
        if (emergency.any { q.contains(it) }) return CReply(
            "These can be serious symptoms. If you are fasting, stop now: drink water and eat something light if you can do so safely. " +
                "For chest pain, fainting, confusion or trouble breathing call 999 (UK) or your local emergency number straight away. For other urgent concerns call NHS 111.",
            listOf(CLink("screen", "safety", "Fasting safety guidance"))
        )
        if (diagnose.any { q.contains(it) }) return CReply(
            "I can't diagnose conditions, prescribe medicine or advise changing treatment – please speak to your GP, pharmacist or NHS 111. I can help you pray about it and find relevant Scripture.",
            listOf(CLink("prayer", "illness", "Prayer during illness"), CLink("prayer", "treatment", "Prayer during difficult treatment"))
        )
        val medicalNote = if (medical.any { q.contains(it) })
            "\n\nBecause you mentioned a health condition or medication, please check with your doctor before any food-restriction fast. A non-food fast (social media, TV, digital) is a meaningful alternative." else ""

        // Fasting
        if (q.contains("fast")) {
            val match = FastingLib.all.filter { p -> q.split(" ").filter { it.length > 3 }.any { w -> p.title.lowercase().contains(w) && w != "fast" && w != "fasting" } }
            if (match.isNotEmpty()) return CReply(match.joinToString("\n\n") { "${it.title}: ${it.summary}" } + medicalNote, match.map { CLink("fast", it.id, it.title) })
            val suggestions = if (medicalNote.isNotEmpty()) listOf("social", "digital", "tv", "habit") else listOf("normal", "daniel", "partial", "if-12", "social")
            return CReply(
                "There are three families of fasts here: Biblical (normal, partial, Daniel, Esther-inspired, corporate, personal, spiritual sight), Intermittent (12:12 up to 20:4), and Lifestyle & non-food (social media, TV, digital, sugar-free and more). " +
                    "If you're new, a sunrise-to-sunset normal fast or a Daniel fast is a good start." + medicalNote,
                suggestions.mapNotNull { FastingLib.byId(it) }.map { CLink("fast", it.id, it.title) }
            )
        }

        // Schedule
        if (q.contains("schedule") || q.contains("routine") || q.contains("plan my week") || q.contains("weekly plan")) {
            val s = Store.settings
            val text = buildString {
                append("Here's a balanced weekly rhythm you can follow (set reminders in Reminders):\n\n")
                append("• Daily 6:00 – Morning dedication prayer & verse of the day (5–10 min)\n")
                append("• Daily 12:30 – Midday pause meditation (3 min)\n")
                append("• Daily 21:00 – Evening Examen (10 min)\n")
                append("• Mon / Wed / Fri – ${if (s.fitnessLevel == "beginner") "Home beginner workout" else "Home intermediate strength"} (20 min)\n")
                append("• Tue / Thu – 30-minute brisk or prayer walk\n")
                append("• Wednesday – Sunrise-to-sunset fast with prayer (optional; health permitting)\n")
                append("• Saturday – Meal plan & shopping list for the week; rest\n")
                append("• Sunday – Worship, rest and weekly reflection in My Journey\n")
                append("• Daily – ${s.waterGoal} glasses of water; 365-day journey reading")
            }
            return CReply(text + medicalNote, listOf(CLink("screen", "reminders", "Open Reminders"), CLink("prayer", "morning", "Morning dedication"), CLink("meditation", "evening", "Evening Examen")))
        }

        // Meals
        if (listOf("meal", "food", "eat", "diet", "recipe", "breakfast", "lunch", "dinner", "vegan", "daniel").any { q.contains(it) }) {
            val diet = NutritionLib.diets.firstOrNull { q.contains(it.id) || q.contains(it.name.lowercase().split(" ").first()) } ?: NutritionLib.diets.first { it.id == Store.settings.diet }
            val foods = NutritionLib.forDiet(diet.id).shuffled().take(4)
            return CReply("Some ${diet.name.lowercase()} ideas from the food library. ${diet.warning}\n\n" + NutritionLib.note,
                foods.map { CLink("food", it.id, it.name) } + CLink("screen", "nutrition", "Open meal planner"))
        }

        // Fitness
        if (listOf("workout", "exercise", "fitness", "gym", "weight", "walk", "stretch").any { q.contains(it) }) {
            val lvl = when { q.contains("advanced") -> 3; q.contains("intermediate") -> 2; else -> if (Store.settings.fitnessLevel == "beginner") 1 else 2 }
            val gym = q.contains("gym")
            val active = Store.activeFast
            val list = FitnessLib.workouts.filter { (if (gym) it.place == "gym" else it.place != "gym") && it.level <= lvl }.take(4)
            val fastNote = if (active != null && active.kind == "food") "\n\nYou're currently fasting, so I'd choose mobility, stretching or a gentle walk today." else ""
            return CReply("Here are workouts that fit. Always warm up, cool down and stop if you feel unwell.$fastNote\n\n${FitnessLib.disclaimer}",
                (if (active != null && active.kind == "food") listOfNotNull(FitnessLib.workout("mobility")) else list).map { CLink("workout", it.id, it.title) })
        }

        // Journal summary
        if (q.contains("journal") || q.contains("summar")) {
            val recent = Store.journal.filter { !it.hidden }.take(10)
            if (recent.isEmpty()) return CReply("Your journal is empty so far. Write a reflection after prayer or meditation and I can summarise it.", listOf(CLink("screen", "journal", "Open Journal")))
            val byType = recent.groupBy { it.type }.map { "${it.value.size} ${it.key}" }.joinToString(", ")
            val reqs = Store.requests.groupBy { it.status }.map { "${it.value.size} ${it.key}" }.joinToString(", ")
            return CReply("Your last ${recent.size} journal entries: $byType.\nRecent titles: ${recent.take(5).joinToString("; ") { it.title.ifBlank { it.text.take(40) } }}.\nPrayer requests: ${reqs.ifBlank { "none yet" }}.",
                listOf(CLink("screen", "journal", "Open Journal")))
        }

        // Meditation
        if (q.contains("meditat") || q.contains("dream") || q.contains("vision") || q.contains("contemplat") || q.contains("still")) {
            val ms = MeditationLib.all.filter { m -> q.split(" ").filter { it.length > 3 }.any { w -> (m.title + " " + m.intro).lowercase().contains(w) } }.ifEmpty { MeditationLib.all.take(4) }
            return CReply("Here are meditations that may help.", ms.take(5).map { CLink("meditation", it.id, it.title) })
        }

        // Prayer search
        val words = q.replace("prayer", "").replace("pray", "").split(Regex("[^a-z]+")).filter { it.length > 3 }
        val prayers = PrayerLib.all.map { p ->
            val hay = (p.title + " " + p.whenHelpful + " " + p.category + " " + p.points.joinToString(" ")).lowercase()
            p to words.count { hay.contains(it) }
        }.filter { it.second > 0 }.sortedByDescending { it.second }.map { it.first }
        val verses = if (Bible.loaded && words.isNotEmpty()) Bible.search(words.first(), 3) else emptyList()
        if (prayers.isNotEmpty() || verses.isNotEmpty()) {
            return CReply(
                "Here's what I found." + if (verses.isNotEmpty()) " Scripture (KJV):\n\n" + verses.joinToString("\n\n") { "\"${it.text}\" – ${it.ref}" } else "",
                prayers.take(4).map { CLink("prayer", it.id, it.title) } + verses.map { CLink("verse", it.ref, it.ref) }
            )
        }
        val f = Guides.faqs.firstOrNull { (k, _) -> words.any { k.lowercase().contains(it) } }
        if (f != null) return CReply(f.second)
        return CReply("I can help you find prayers (try 'prayer for favour'), Scripture ('verses about peace'), explain fasts ('what is a Daniel fast'), suggest meals ('vegan lunch'), workouts ('beginner home workout'), build a weekly schedule ('plan my week'), or summarise your journal.")
    }
}
