@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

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
import com.bernportal.dimension.MainActivity
import com.bernportal.dimension.content.Prayer
import com.bernportal.dimension.content.PrayerLib
import com.bernportal.dimension.data.JournalEntry
import com.bernportal.dimension.data.Store
import com.bernportal.dimension.engine.Bell
import com.bernportal.dimension.engine.Bible
import com.bernportal.dimension.engine.Speaker
import kotlinx.coroutines.delay

@Composable
fun PrayerHome() {
    var q by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf("All") }
    val list = PrayerLib.all.filter { p ->
        (cat == "All" || p.category == cat || (cat == "Favourites" && Store.favourites.contains("prayer:${p.id}"))) &&
            (q.isBlank() || (p.title + " " + p.whenHelpful + " " + p.category + " " + p.body).contains(q, ignoreCase = true))
    }
    Screen {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = { Nav.go("journal") }, label = { Text("Requests & testimonies") }, leadingIcon = { Icon(Icons.Filled.EditNote, null) })
                AssistChip(onClick = { Nav.go("praysession", "custom|10|Personal") }, label = { Text("Prayer timer") }, leadingIcon = { Icon(Icons.Filled.Timer, null) })
            }
        }
        item { OutlinedTextField(q, { q = it }, label = { Text("Search prayers") }, leadingIcon = { Icon(Icons.Filled.Search, null) }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
        item { Chips(listOf("All", "Favourites") + PrayerLib.categories, cat, { cat = it }) }
        item { Small(PrayerLib.disclaimer) }
        items(list.size) { i -> PrayerCard(list[i]) }
    }
}

@Composable
private fun PrayerCard(p: Prayer) {
    GlassCard(onClick = { Nav.go("prayerdetail", p.id) }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(Icons.Filled.VolunteerActivism, Violet, 40)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(p.title, style = MaterialTheme.typography.titleMedium)
                Small("${p.category} · ${p.minutes} min")
            }
            if (Store.favourites.contains("prayer:${p.id}")) Icon(Icons.Filled.Favorite, null, tint = Gold)
        }
    }
}

@Composable
fun PrayerDetail(id: String, act: MainActivity) {
    val p = PrayerLib.byId(id) ?: return
    val fav = Store.favourites.contains("prayer:$id")
    var mins by remember { mutableStateOf(p.minutes) }
    var mode by remember { mutableStateOf("Personal") }
    var saved by remember { mutableStateOf(false) }
    Screen {
        item {
            Column {
                Text(p.title, style = MaterialTheme.typography.headlineMedium, color = GoldLight)
                Small(p.category)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = { Store.toggleFav("prayer:$id") }) { Icon(if (fav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, "Favourite", tint = Gold) }
                IconButton(onClick = { if (Speaker.speaking) Speaker.stop() else Speaker.speak(p.title + ". " + p.body.substringBefore("\n\n("), Store.settings.narrationRate) }) {
                    Icon(if (Speaker.speaking) Icons.Filled.StopCircle else Icons.Filled.VolumeUp, "Listen", tint = Gold)
                }
                IconButton(onClick = { act.share("${p.title}\n\n${p.body}\n\n${p.refs.joinToString(" · ")}\n\n— Bernportal Dimension Companion") }) { Icon(Icons.Filled.Share, "Share", tint = Gold) }
                IconButton(onClick = {
                    Store.replaceJournal(JournalEntry(type = "reflection", title = "Prayed: ${p.title}", text = p.points.joinToString("\n• ", "• ")))
                    saved = true
                }) { Icon(if (saved) Icons.Filled.Check else Icons.Filled.BookmarkAdd, "Add to journal", tint = Gold) }
            }
        }
        item { Section("When this may help") { Para(p.whenHelpful) } }
        item { Section("Scripture (${Bible.TRANSLATION})") { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { p.refs.forEach { VerseBlock(it, onOpen = ::openRef, maxChars = 600) } } } }
        item { Section("Prayer") { Para(p.body) } }
        item { Section("Key prayer points") { Bullets(p.points) } }
        item { Section("Declarations from Scripture") { Bullets(p.declarations) } }
        item { Section("Reflection questions") { Bullets(p.questions) } }
        item { Section("Follow-up reading") { TextButton(onClick = { openRef(p.followUp) }) { Text("Read ${p.followUp}", color = Gold) } } }
        item {
            Section("Pray now") {
                Small("Suggested: ${p.minutes} minutes")
                Chips(listOf("1", "5", "10", "15", "30", "60"), mins.toString(), { mins = it.toInt() }) { "$it min" }
                Chips(listOf("Personal", "Family", "Group", "Church"), mode, { mode = it })
                Button(onClick = { Nav.go("praysession", "${p.id}|$mins|$mode") }, modifier = Modifier.fillMaxWidth()) { Text("Begin prayer session") }
            }
        }
        item { Small(PrayerLib.disclaimer) }
    }
}

@Composable
fun PrayerSession(arg: String) {
    val parts = arg.split("|")
    val p = PrayerLib.byId(parts.getOrNull(0) ?: "")
    var minutes by remember { mutableStateOf(parts.getOrNull(1)?.toIntOrNull() ?: 10) }
    val mode = parts.getOrNull(2) ?: "Personal"
    val ctx = LocalContext.current
    var running by remember { mutableStateOf(false) }
    var elapsed by remember { mutableLongStateOf(0L) }
    var bellEvery by remember { mutableStateOf(if (minutes >= 10) 5 else 1) }
    var finished by remember { mutableStateOf(false) }
    var notes by remember { mutableStateOf("") }
    val total = minutes * 60_000L
    val prompts = remember(p) {
        val base = p?.points ?: listOf("Praise God for who He is", "Give thanks", "Confess and receive forgiveness", "Pray for your family", "Pray for your church", "Pray for your nation", "Bring your personal requests", "Listen in silence")
        val group = when (mode) {
            "Family" -> listOf("Each person shares one thing to thank God for", "Pray for each family member by name")
            "Group", "Church" -> listOf("Leader reads the Scripture aloud", "Pray in pairs for 3 minutes", "Open prayer – one voice at a time", "Close with the Lord's Prayer together")
            else -> emptyList()
        }
        base + group + listOf("Quiet period – listen to God")
    }
    val refs = p?.refs ?: listOf("Matthew 6:9-13", "Philippians 4:6-7", "Psalm 145:18")
    LaunchedEffect(running) {
        var lastBell = elapsed / (bellEvery * 60_000L)
        while (running && elapsed < total) {
            delay(1000); elapsed += 1000
            val b = elapsed / (bellEvery * 60_000L)
            if (b != lastBell && elapsed < total) { lastBell = b; Bell.ring(ctx) }
        }
        if (elapsed >= total && !finished) {
            running = false; finished = true; Bell.ring(ctx, long = true)
            Store.log("prayer", p?.title ?: "$mode prayer", minutes = minutes)
        }
    }
    val idx = ((elapsed.toFloat() / total.coerceAtLeast(1)) * prompts.size).toInt().coerceIn(0, prompts.size - 1)
    Screen {
        item { Text(p?.title ?: "$mode prayer", style = MaterialTheme.typography.headlineSmall, color = GoldLight) }
        if (!running && elapsed == 0L) item {
            Section("Session") {
                Chips(listOf("1", "5", "10", "15", "30", "60"), minutes.toString(), { minutes = it.toInt() }) { "$it min" }
                Small("Bell every")
                Chips(listOf("1", "3", "5", "10", "15"), bellEvery.toString(), { bellEvery = it.toInt() }) { "$it min" }
            }
        }
        item {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(progress = { (elapsed.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f) }, modifier = Modifier.size(200.dp), strokeWidth = 10.dp, color = Violet, trackColor = NavyCard)
                    Text(fmtDuration((total - elapsed).coerceAtLeast(0)), style = MaterialTheme.typography.headlineMedium)
                }
                Spacer(Modifier.height(12.dp))
                Text(prompts[idx], style = MaterialTheme.typography.titleLarge, color = WarmWhite, textAlign = TextAlign.Center)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { if (finished) { finished = false; elapsed = 0 }; running = !running }, modifier = Modifier.weight(1f)) { Text(if (running) "Pause" else if (elapsed > 0 && !finished) "Resume" else "Start") }
                OutlinedButton(onClick = {
                    if (elapsed > 30_000 && !finished) Store.log("prayer", p?.title ?: "$mode prayer", minutes = (elapsed / 60000).toInt().coerceAtLeast(1))
                    running = false; finished = true
                }, modifier = Modifier.weight(1f)) { Text("Finish") }
            }
        }
        item { Section("Scripture prompt") { VerseBlock(refs[idx % refs.size], onOpen = ::openRef, maxChars = 500) } }
        if (p != null) item { Section("Prayer") { Para(p.body) } }
        item {
            Section("Notes") {
                OutlinedTextField(notes, { notes = it }, label = { Text("What did God put on your heart?") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                Row {
                    TextButton(onClick = { if (notes.isNotBlank()) { Store.replaceJournal(JournalEntry(type = "reflection", title = p?.title ?: "Prayer notes", text = notes)); notes = "" } }) { Text("Save to journal") }
                    TextButton(onClick = { Nav.go("request", "new") }) { Text("Add prayer request") }
                    TextButton(onClick = { Nav.go("reminders") }) { Text("Reminder") }
                }
            }
        }
    }
}
