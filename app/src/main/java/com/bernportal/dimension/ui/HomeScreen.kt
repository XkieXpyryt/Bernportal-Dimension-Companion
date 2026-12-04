@file:OptIn(ExperimentalMaterial3Api::class)

package com.bernportal.dimension.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bernportal.dimension.MainActivity
import com.bernportal.dimension.content.FitnessLib
import com.bernportal.dimension.content.Guides
import com.bernportal.dimension.content.Journey
import com.bernportal.dimension.content.MeditationLib
import com.bernportal.dimension.content.NutritionLib
import com.bernportal.dimension.content.PrayerLib
import com.bernportal.dimension.data.Store
import com.bernportal.dimension.engine.Bible
import kotlinx.coroutines.delay
import java.util.Calendar

val homeCards = listOf(
    "fast" to "Fasting", "verse" to "Verse of the day", "journey" to "365-day journey", "prayer" to "Today's prayer",
    "meditation" to "Daily meditation", "meals" to "Today's meals", "workout" to "Today's workout", "water" to "Hydration",
    "progress" to "Weekly progress", "requests" to "Prayer requests", "church" to "Church programmes",
)

fun journeyDayNumber(): Int {
    val start = Store.settings.journeyStart.takeIf { it > 0 } ?: return Bible.dayOfYear()
    return (((System.currentTimeMillis() - start) / 86_400_000L).toInt() + 1).coerceAtLeast(1)
}

@Composable
fun HomeScreen(act: MainActivity) {
    val s = Store.settings
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while (true) { delay(1000); now = System.currentTimeMillis() } }
    var customise by remember { mutableStateOf(false) }
    val cal = Calendar.getInstance()
    val hour = cal.get(Calendar.HOUR_OF_DAY)
    val greet = when (hour) { in 0..4 -> "Peace in the night watch"; in 5..11 -> "Good morning"; in 12..16 -> "Good afternoon"; else -> "Good evening" }
    val dow = cal.get(Calendar.DAY_OF_WEEK)
    val doy = Bible.dayOfYear()
    val shown = { id: String -> id !in s.hiddenCards }

    Screen {
        item {
            Column {
                Text("$greet${if (s.name.isNotBlank()) ", ${s.name}" else ""}", style = MaterialTheme.typography.headlineMedium, color = GoldLight)
                Small(Guides.themeOfDay(dow))
                if (s.angelMode) Small("Angel Mode is on", Violet)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = { Nav.go("companion") }, label = { Text("Ask Companion") }, leadingIcon = { Icon(Icons.Filled.AutoAwesome, null, tint = Gold) })
                AssistChip(onClick = { customise = !customise }, label = { Text(if (customise) "Done" else "Customise") }, leadingIcon = { Icon(Icons.Filled.Tune, null, tint = Gold) })
            }
        }
        if (customise) item {
            GlassCard {
                Column {
                    SectionTitle("Show on my dashboard")
                    homeCards.forEach { (id, label) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = shown(id), onCheckedChange = { on ->
                                Store.updateSettings { st -> st.copy(hiddenCards = if (on) st.hiddenCards - id else st.hiddenCards + id) }
                            })
                            Text(label)
                        }
                    }
                }
            }
        }
        if (shown("fast")) item {
            val f = Store.activeFast
            GlassCard(onClick = { if (f != null) Nav.go("fastrun") else Nav.tab("fasting") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Filled.Timer, Sunrise)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        if (f == null) {
                            Text("No fast running", style = MaterialTheme.typography.titleMedium)
                            Small("Tap to choose a fasting programme or non-food discipline.")
                        } else {
                            Text(f.title, style = MaterialTheme.typography.titleMedium)
                            Text(fmtDuration(f.elapsed(now)), style = MaterialTheme.typography.headlineMedium, color = GoldLight)
                            Small("Planned end ${fmtDate(f.plannedEnd)}" + if (f.status == "paused") " · paused" else "")
                            LinearProgressIndicator(progress = { (f.elapsed(now).toFloat() / (f.plannedEnd - f.start).coerceAtLeast(1)).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp), color = Gold)
                        }
                    }
                }
            }
        }
        if (shown("verse")) item {
            GlassCard {
                Column {
                    SectionTitle("Verse of the day")
                    VerseBlock(Guides.verseOfDay(doy), onOpen = { openRef(it) })
                }
            }
        }
        if (shown("journey")) item {
            val n = journeyDayNumber().coerceAtMost(Journey.length)
            val d = Journey.day(n)
            GlassCard(onClick = { Nav.go("journeyday", n.toString()) }) {
                Column {
                    SectionTitle("365-day journey · Day $n", d.theme)
                    Small("Read ${d.ref} · ${d.reflection}")
                    if (Store.journeyDone.contains(n)) Small("✓ Completed", Ok)
                }
            }
        }
        if (shown("prayer")) item {
            val p = when (hour) { in 5..10 -> PrayerLib.byId("morning"); in 19..23 -> PrayerLib.byId("evening"); in 0..4 -> PrayerLib.byId("midnight"); else -> PrayerLib.all[doy % PrayerLib.all.size] }!!
            GlassCard(onClick = { Nav.go("prayerdetail", p.id) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Filled.VolunteerActivism, Violet)
                    Spacer(Modifier.width(12.dp))
                    Column { Text("Today's prayer", style = MaterialTheme.typography.titleMedium); Small(p.title + " · " + p.minutes + " min") }
                }
            }
        }
        if (shown("meditation")) item {
            val m = when (hour) { in 4..11 -> MeditationLib.byId("morning"); in 12..16 -> MeditationLib.byId("midday"); else -> MeditationLib.byId("evening") }!!
            GlassCard(onClick = { Nav.go("med", m.id) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Filled.SelfImprovement, Gold)
                    Spacer(Modifier.width(12.dp))
                    Column { Text("Daily meditation", style = MaterialTheme.typography.titleMedium); Small(m.title + " · " + m.minutes + " min") }
                }
            }
        }
        if (shown("meals")) item {
            val dayIdx = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
            val meals = NutritionLib.mealTypes.mapNotNull { mt -> Store.mealPlan["$dayIdx-$mt"]?.let { NutritionLib.byId(it) }?.let { mt to it } }
            GlassCard(onClick = { Nav.tab("nutrition") }) {
                Column {
                    SectionTitle("Today's meals")
                    if (meals.isEmpty()) Small("No meal plan yet – tap to generate a week of healthy meals.")
                    meals.forEach { (mt, f) -> Small("${mt.replaceFirstChar { it.uppercase() }}: ${f.name}", WarmWhite) }
                    if (Store.activeFast?.kind == "food") Small("You're fasting – follow your programme's food guidance.", Sunrise)
                }
            }
        }
        if (shown("workout")) item {
            val fasting = Store.activeFast?.kind == "food"
            val w = if (fasting) FitnessLib.workout("mobility")!! else FitnessLib.workouts.filter { it.level <= when (s.fitnessLevel) { "advanced" -> 3; "intermediate" -> 2; else -> 1 } }.let { it[doy % it.size] }
            GlassCard(onClick = { Nav.go("workout", w.id) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Filled.FitnessCenter, Ok)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Today's workout", style = MaterialTheme.typography.titleMedium)
                        Small(w.title)
                        if (fasting) Small("Gentle option chosen because you're fasting.", Sunrise)
                    }
                }
            }
        }
        if (shown("water")) item {
            val glasses = Store.todayCount("water")
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Filled.WaterDrop, Color0)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Hydration: $glasses / ${s.waterGoal} glasses", style = MaterialTheme.typography.titleMedium)
                        LinearProgressIndicator(progress = { (glasses.toFloat() / s.waterGoal).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), color = Color0)
                    }
                    FilledTonalButton(onClick = { Store.log("water", "Glass of water", amount = 1) }) { Text("+1") }
                }
            }
        }
        if (shown("progress")) item {
            val weekAgo = System.currentTimeMillis() - 7 * 86_400_000L
            GlassCard(onClick = { Nav.go("myjourney") }) {
                Column {
                    SectionTitle("This week")
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Stat("Prayer", "${Store.minutesSince("prayer", weekAgo)}m")
                        Stat("Meditation", "${Store.minutesSince("meditation", weekAgo)}m")
                        Stat("Workouts", "${Store.countSince("workout", weekAgo)}")
                        Stat("Bible", "${Store.countSince("bible", weekAgo)}")
                    }
                }
            }
        }
        if (shown("requests")) item {
            val open = Store.requests.count { it.status == "ongoing" }
            val answered = Store.requests.count { it.status == "answered" || it.status == "partly answered" }
            GlassCard(onClick = { Nav.go("journal") }) {
                Column {
                    SectionTitle("Prayer requests")
                    Small("$open ongoing · $answered answered or partly answered")
                    if (!s.hideSensitive) Store.requests.firstOrNull { it.status == "ongoing" }?.let { Small("Praying for: ${it.title}", WarmWhite) }
                }
            }
        }
        if (shown("church")) item {
            val upcoming = Store.groups.flatMap { g -> g.programmes.map { g to it } }.filter { it.second.startDate + it.second.days * 86_400_000L > System.currentTimeMillis() }.sortedBy { it.second.startDate }
            GlassCard(onClick = { Nav.tab("community") }) {
                Column {
                    SectionTitle("Church programmes")
                    if (upcoming.isEmpty()) Small("No upcoming group fasts. Create or join a church group in Community.")
                    upcoming.take(3).forEach { (g, p) -> Small("${p.title} · ${g.name} · starts ${fmtDate(p.startDate, "d MMM")}", WarmWhite) }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

val Color0 = androidx.compose.ui.graphics.Color(0xFF5AB8F0)

@Composable
fun Stat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, color = GoldLight)
        Small(label)
    }
}

/** Open a Scripture reference in the Bible reader. */
fun openRef(ref: String) {
    val r = Bible.parse(ref) ?: return
    Nav.go("chapter", "${r.book}:${r.chapter}:${r.from}")
}
