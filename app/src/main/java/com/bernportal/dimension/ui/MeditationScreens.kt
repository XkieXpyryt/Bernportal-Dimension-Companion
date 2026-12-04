@file:OptIn(ExperimentalMaterial3Api::class)

package com.bernportal.dimension.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bernportal.dimension.content.Journey
import com.bernportal.dimension.content.MeditationLib
import com.bernportal.dimension.content.SoundLib
import com.bernportal.dimension.data.JournalEntry
import com.bernportal.dimension.data.Store
import com.bernportal.dimension.engine.Bell
import com.bernportal.dimension.engine.Bible
import com.bernportal.dimension.engine.SoundEngine
import com.bernportal.dimension.engine.Speaker
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun MeditationHome() {
    var tab by remember { mutableStateOf("Practices") }
    var cat by remember { mutableStateOf(MeditationLib.categories.first()) }
    var minutes by remember { mutableStateOf(10) }
    Screen {
        item { Chips(listOf("Practices", "By time", "Programmes"), tab, { tab = it }) }
        when (tab) {
            "Practices" -> {
                item { Chips(MeditationLib.categories, cat, { cat = it }) }
                val list = MeditationLib.all.filter { it.category == cat }
                items(list.size) { i ->
                    val m = list[i]
                    GlassCard(onClick = { Nav.go("med", m.id) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(Icons.Filled.SelfImprovement, Gold, 40); Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) { Text(m.title, style = MaterialTheme.typography.titleMedium); Small(m.intro, Muted) }
                            Small("${m.minutes}m", Gold)
                        }
                    }
                }
            }
            "By time" -> {
                item { Small("Choose a length; every practice can be stretched or shortened to fit.") }
                item { Chips(listOf("3", "5", "10", "15", "20", "30", "45", "60"), minutes.toString(), { minutes = it.toInt() }) { "$it min" } }
                val best = MeditationLib.all.sortedBy { kotlin.math.abs(it.minutes - minutes) }.take(6)
                items(best.size) { i ->
                    val m = best[i]
                    GlassCard(onClick = { Nav.go("medrun", "${m.id}|$minutes|0") }) {
                        Column { Text(m.title, style = MaterialTheme.typography.titleMedium); Small("$minutes-minute session · ${m.category}") }
                    }
                }
            }
            else -> {
                val cal = Calendar.getInstance()
                val dow = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
                val month = cal.get(Calendar.MONTH)
                item {
                    Section("Daily") {
                        listOf("morning" to "Morning Scripture", "midday" to "Midday reflection", "evening" to "Evening meditation", "gratitude" to "Daily gratitude").forEach { (id, label) ->
                            TextButton(onClick = { Nav.go("med", id) }) { Text(label, color = Gold) }
                        }
                    }
                }
                item {
                    Section("This week: ${MeditationLib.weeklyThemes[dow].first}") {
                        VerseBlock(MeditationLib.weeklyThemes[dow].second, onOpen = ::openRef, maxChars = 400)
                        MeditationLib.weeklyThemes.forEach { (t, r) -> Small("$t · $r") }
                    }
                }
                item {
                    Section("This month: ${MeditationLib.monthlyThemes[month]}") {
                        Small("Memory verse:")
                        VerseBlock(MeditationLib.monthlyMemory[month], onOpen = ::openRef)
                        Small("Monthly goal: pray daily about this theme and write one reflection each week.")
                    }
                }
                item {
                    GlassCard(onClick = { Nav.go("journey365") }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(Icons.Filled.CalendarMonth, Violet); Spacer(Modifier.width(12.dp))
                            Column { Text("365-day Bible meditation journey", style = MaterialTheme.typography.titleMedium); Small("Daily Scripture, reflection, prayer, gratitude and action · whole-Bible reading plan") }
                        }
                    }
                }
                item {
                    Section("Year-end reflection") {
                        Bullets(listOf("What has God taught me this year?", "Which prayers did He answer, and how?", "Where have I grown?", "What am I thankful for?", "What do I sense for the year ahead?"))
                        TextButton(onClick = { Nav.go("journalentry", "new:reflection") }) { Text("Write my reflection") }
                    }
                }
            }
        }
    }
}

@Composable
fun MeditationDetail(id: String) {
    val m = MeditationLib.byId(id) ?: return
    var minutes by remember { mutableStateOf(m.minutes) }
    var narrate by remember { mutableStateOf(false) }
    var ambience by remember { mutableStateOf(false) }
    var custom by remember { mutableStateOf("") }
    Screen {
        item { Text(m.title, style = MaterialTheme.typography.headlineMedium, color = GoldLight) }
        if (m.level > 0) item { Small("Level ${m.level}", Violet) }
        item { Para(m.intro) }
        if (m.note.isNotBlank()) item { WarningBox(m.note) }
        item { Section("Scripture") { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { m.refs.forEach { VerseBlock(it, onOpen = ::openRef, maxChars = 700) } } } }
        item { Section("Steps") { m.steps.forEachIndexed { i, s -> Text("${i + 1}. ${s.title}", style = MaterialTheme.typography.titleMedium, color = Gold); Small(s.text, WarmWhite) } } }
        item { Section("Reflection") { Bullets(m.questions) } }
        item {
            Section("Session") {
                Chips(listOf("3", "5", "10", "15", "20", "30", "45", "60"), minutes.toString(), { minutes = it.toInt() }) { "$it min" }
                OutlinedTextField(custom, { custom = it.filter { c -> c.isDigit() }.take(3); custom.toIntOrNull()?.let { v -> if (v in 1..180) minutes = v } }, label = { Text("Custom minutes") }, singleLine = true)
                ToggleRow("Narration (spoken guidance)", narrate) { narrate = it }
                ToggleRow("Worship ambience in background", ambience) { ambience = it }
                Button(onClick = { Nav.go("medrun", "${m.id}|$minutes|${if (narrate) 1 else 0}${if (ambience) "|amb" else ""}") }, modifier = Modifier.fillMaxWidth()) { Text("Start meditation") }
            }
        }
    }
}

@Composable
fun MeditationPlayer(arg: String) {
    val parts = arg.split("|")
    val m = MeditationLib.byId(parts[0]) ?: return
    val minutes = parts.getOrNull(1)?.toIntOrNull() ?: m.minutes
    val narrate = parts.getOrNull(2) == "1"
    val amb = parts.getOrNull(3) == "amb"
    val ctx = LocalContext.current
    val total = minutes * 60_000L
    val weights = m.steps.sumOf { it.weight }.coerceAtLeast(1)
    val bounds = remember(m, minutes) { var acc = 0L; m.steps.map { s -> acc += total * s.weight / weights; acc } }
    var elapsed by remember { mutableLongStateOf(0L) }
    var running by remember { mutableStateOf(true) }
    var done by remember { mutableStateOf(false) }
    var notes by remember { mutableStateOf("") }
    val step = bounds.indexOfFirst { elapsed < it }.let { if (it < 0) m.steps.size - 1 else it }

    DisposableEffect(Unit) {
        if (amb) SoundLib.byId("pad-d")?.let { SoundEngine.playOnly(ctx, it) }
        onDispose { Speaker.stop(); if (amb) SoundEngine.stop(ctx) }
    }
    LaunchedEffect(step, running) {
        if (running && narrate) Speaker.speak(m.steps[step].title + ". " + m.steps[step].text, Store.settings.narrationRate)
    }
    LaunchedEffect(running) {
        var last = step
        while (running && elapsed < total) {
            delay(1000); elapsed += 1000
            val s = bounds.indexOfFirst { elapsed < it }
            if (s != last && s >= 0) { last = s; Bell.ring(ctx, vibrate = false) }
        }
        if (elapsed >= total && !done) {
            done = true; running = false; Bell.ring(ctx, long = true)
            Store.log("meditation", m.title, minutes = minutes)
        }
    }
    Screen {
        item {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(m.title, style = MaterialTheme.typography.titleLarge, color = GoldLight)
                Spacer(Modifier.height(8.dp))
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(progress = { (elapsed.toFloat() / total).coerceIn(0f, 1f) }, modifier = Modifier.size(180.dp), strokeWidth = 8.dp, color = Gold, trackColor = NavyCard)
                    Text(fmtDuration((total - elapsed).coerceAtLeast(0)), style = MaterialTheme.typography.headlineMedium)
                }
            }
        }
        item {
            GlassCard {
                Column {
                    Small("Step ${step + 1} of ${m.steps.size}")
                    Text(m.steps[step].title, style = MaterialTheme.typography.headlineSmall, color = GoldLight)
                    Spacer(Modifier.height(6.dp))
                    Para(m.steps[step].text)
                }
            }
        }
        item { VerseBlock(m.refs[step % m.refs.size], onOpen = ::openRef, maxChars = 800) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { running = !running; if (!running) Speaker.stop() }, enabled = !done, modifier = Modifier.weight(1f)) { Text(if (running) "Pause" else "Resume") }
                OutlinedButton(onClick = {
                    if (!done && elapsed > 30_000) Store.log("meditation", m.title, minutes = (elapsed / 60000).toInt().coerceAtLeast(1))
                    done = true; running = false; Speaker.stop()
                }, modifier = Modifier.weight(1f)) { Text("Finish") }
            }
        }
        if (done) {
            item { Section("Reflection") { Bullets(m.questions) } }
            item {
                Section("Save this meditation") {
                    OutlinedTextField(notes, { notes = it }, label = { Text("Notes") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    Button(onClick = { Store.replaceJournal(JournalEntry(type = "meditation", title = m.title, text = notes.ifBlank { "Completed ${m.title}" })); Nav.back() }) { Text("Save to journal") }
                }
            }
        }
    }
}

@Composable
fun JourneyHome() {
    val today = journeyDayNumber().coerceAtMost(Journey.length)
    Screen {
        item {
            Section("Your 365-day journey") {
                Small("Day $today · ${Store.journeyDone.size} days completed · started ${if (Store.settings.journeyStart > 0) fmtDate(Store.settings.journeyStart, "d MMM yyyy") else "on day 1 of the year"}", WarmWhite)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { Nav.go("journeyday", today.toString()) }) { Text("Open today") }
                    OutlinedButton(onClick = { Store.updateSettings { it.copy(journeyStart = Store.todayStart()) } }) { Text("Restart from today") }
                }
            }
        }
        items(Journey.length) { i ->
            val d = Journey.day(i + 1)
            val done = Store.journeyDone.contains(i + 1)
            GlassCard(onClick = { Nav.go("journeyday", (i + 1).toString()) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${i + 1}", style = MaterialTheme.typography.titleLarge, color = if (done) Ok else Gold, modifier = Modifier.width(48.dp))
                    Column(Modifier.weight(1f)) { Text(d.ref, style = MaterialTheme.typography.titleMedium); Small(d.theme) }
                    if (done) Icon(Icons.Filled.CheckCircle, null, tint = Ok)
                }
            }
        }
    }
}

@Composable
fun JourneyDayScreen(n: Int) {
    val d = Journey.day(n)
    var note by remember { mutableStateOf("") }
    val chapters = remember(Bible.loaded) { if (Bible.loaded) (0 until 66).flatMap { b -> (1..Bible.chapters(b)).map { b to it } } else emptyList() }
    val reading = Journey.readingPlanDay(((n - 1) % 365) + 1, chapters)
    Screen {
        item { Text("Day $n", style = MaterialTheme.typography.headlineMedium, color = GoldLight); }
        item { Small(d.theme, Violet) }
        item { VerseBlock(d.ref, onOpen = ::openRef, maxChars = 2000) }
        item { Section("Reflect") { Para(d.reflection) } }
        item { Section("Pray") { Para(d.prayerFocus) } }
        item { Section("Give thanks") { Para(d.gratitude) } }
        item { Section("Act") { Para(d.action) } }
        if (reading.isNotEmpty()) item {
            Section("Whole-Bible reading plan") {
                reading.forEach { (b, c) -> TextButton(onClick = { Nav.go("chapter", "$b:$c:0") }) { Text("${Bible.books[b]} $c", color = Gold) } }
            }
        }
        item {
            Section("Journal") {
                OutlinedTextField(note, { note = it }, label = { Text("What did God show you?") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            }
        }
        item {
            val done = Store.journeyDone.contains(n)
            Button(onClick = {
                if (!done) { Store.journeyDone.add(n); Store.log("bible", "Journey day $n", minutes = 10) }
                if (note.isNotBlank()) Store.replaceJournal(JournalEntry(type = "reflection", title = "Journey day $n – ${d.ref}", text = note))
                Store.save(); Nav.back()
            }, modifier = Modifier.fillMaxWidth()) { Text(if (done) "Save" else "Mark day complete") }
        }
        item {
            Row {
                if (n > 1) TextButton(onClick = { Nav.replace("journeyday", (n - 1).toString()) }) { Text("‹ Day ${n - 1}") }
                Spacer(Modifier.weight(1f))
                if (n < Journey.length) TextButton(onClick = { Nav.replace("journeyday", (n + 1).toString()) }) { Text("Day ${n + 1} ›") }
            }
        }
    }
}
