@file:OptIn(ExperimentalMaterial3Api::class)

package com.bernportal.dimension.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bernportal.dimension.data.JournalEntry
import com.bernportal.dimension.data.Note
import com.bernportal.dimension.data.PrayerRequest
import com.bernportal.dimension.data.Reminder
import com.bernportal.dimension.data.Store

private val journalTypes = listOf("reflection", "gratitude", "dream", "testimony", "meditation", "fasting")
private val requestStatuses = listOf("ongoing", "answered", "partly answered", "closed")

@Composable
fun JournalHome() {
    var tab by remember { mutableStateOf("Prayer requests") }
    var filter by remember { mutableStateOf("all") }
    Screen {
        item { Chips(listOf("Prayer requests", "Journal"), tab, { tab = it }) }
        if (tab == "Prayer requests") {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { Nav.go("request", "new") }) { Icon(Icons.Filled.Add, null); Text("New request") }
                }
            }
            item { Chips(listOf("all") + requestStatuses, filter, { filter = it }) { it.replaceFirstChar { c -> c.uppercase() } } }
            val list = Store.requests.filter { filter == "all" || it.status == filter }
            if (list.isEmpty()) item { Small("No prayer requests yet. Your requests are private unless you choose to share one with a group.") }
            items(list.size) { i ->
                val r = list[i]
                GlassCard(onClick = { Nav.go("request", r.id) }) {
                    Column {
                        Row { Text(if (Store.settings.hideSensitive) "Private request" else r.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f)); Small(r.status, if (r.status == "ongoing") Gold else Ok) }
                        Small("Since ${fmtDate(r.created, "d MMM yyyy")}${if (r.shared) " · shared" else " · private"} · ${r.reflections.size} reflections")
                    }
                }
            }
        } else {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { Nav.go("journalentry", "new:reflection") }) { Icon(Icons.Filled.Add, null); Text("New entry") }
                    OutlinedButton(onClick = { Nav.go("journalentry", "new:gratitude") }) { Text("Gratitude") }
                    OutlinedButton(onClick = { Nav.go("journalentry", "new:dream") }) { Text("Dream") }
                }
            }
            item { Chips(listOf("all") + journalTypes, filter.takeIf { it == "all" || it in journalTypes } ?: "all", { filter = it }) { it.replaceFirstChar { c -> c.uppercase() } } }
            val list = Store.journal.filter { filter == "all" || it.type == filter || filter !in journalTypes }
            if (list.isEmpty()) item { Small("Nothing here yet.") }
            items(list.size) { i ->
                val j = list[i]
                GlassCard(onClick = { Nav.go("journalentry", j.id) }) {
                    Column {
                        Row { Text(if (j.hidden) "Hidden entry" else j.title.ifBlank { j.type.replaceFirstChar { it.uppercase() } }, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f)); Small(j.type, Violet) }
                        Small(fmtDate(j.date))
                        if (!j.hidden && !Store.settings.hideSensitive) Small(j.text.take(140), WarmWhite)
                    }
                }
            }
        }
    }
}

@Composable
fun JournalEditor(arg: String) {
    val existing = Store.journal.firstOrNull { it.id == arg }
    val newType = if (arg.startsWith("new:")) arg.removePrefix("new:") else "reflection"
    var type by remember { mutableStateOf(existing?.type ?: newType) }
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var text by remember { mutableStateOf(existing?.text ?: "") }
    var hidden by remember { mutableStateOf(existing?.hidden ?: false) }
    var confirmDelete by remember { mutableStateOf(false) }
    val prompt = when (type) {
        "gratitude" -> "List what you are thankful for today…"
        "dream" -> "Describe the dream: people, places, symbols, feelings. Then: does it agree with Scripture? Who wise can you share it with?"
        "testimony" -> "What has God done? When, how, and what did you learn?"
        "fasting" -> "How was the fast? What did God show you? How is your body?"
        else -> "Write freely…"
    }
    Screen {
        item { Chips(journalTypes, type, { type = it }) { it.replaceFirstChar { c -> c.uppercase() } } }
        item { OutlinedTextField(title, { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(text, { text = it }, label = { Text(prompt) }, minLines = 8, modifier = Modifier.fillMaxWidth()) }
        if (type == "dream") item { Small("Test every dream by Scripture (1 Thessalonians 5:21). Don't make major decisions on a dream alone.") }
        item { ToggleRow("Hide this entry's text in lists", hidden) { hidden = it } }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    Store.replaceJournal((existing ?: JournalEntry(type = type, title = "", text = "")).copy(type = type, title = title, text = text, hidden = hidden))
                    Nav.back()
                }, enabled = text.isNotBlank() || title.isNotBlank()) { Text("Save") }
                if (existing != null) OutlinedButton(onClick = { confirmDelete = true }) { Text("Delete") }
            }
        }
    }
    if (confirmDelete && existing != null) AlertDialog(
        onDismissRequest = { confirmDelete = false },
        title = { Text("Delete this entry?") }, text = { Text("This can't be undone.") },
        confirmButton = { TextButton(onClick = { Store.journal.removeAll { it.id == existing.id }; Store.save(); confirmDelete = false; Nav.back() }) { Text("Delete") } },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
    )
}

@Composable
fun RequestEditor(arg: String) {
    val existing = Store.requests.firstOrNull { it.id == arg }
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var details by remember { mutableStateOf(existing?.details ?: "") }
    var status by remember { mutableStateOf(existing?.status ?: "ongoing") }
    var shared by remember { mutableStateOf(existing?.shared ?: false) }
    var testimony by remember { mutableStateOf(existing?.testimony ?: "") }
    var reflection by remember { mutableStateOf("") }
    var remindHour by remember { mutableStateOf(-1) }
    Screen {
        item { OutlinedTextField(title, { title = it }, label = { Text("What are you praying for?") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(details, { details = it }, label = { Text("Details (private)") }, minLines = 3, modifier = Modifier.fillMaxWidth()) }
        item { Small("Status – only you decide this:") }
        item { Chips(requestStatuses, status, { status = it }) { it.replaceFirstChar { c -> c.uppercase() } } }
        item { ToggleRow("Allow sharing with my church group", shared) { shared = it } }
        if (shared) item { Small("Shared requests only go to groups when you tap Share in a group. Nothing is posted automatically.") }
        item {
            Section("Daily reminder to pray for this") {
                Chips(listOf("-1", "6", "12", "18", "21"), remindHour.toString(), { remindHour = it.toInt() }) { if (it == "-1") "None" else "%02d:00".format(it.toInt()) }
            }
        }
        if (existing != null) item {
            Section("Reflections") {
                existing.reflections.forEach { Small("${fmtDate(it.date, "d MMM")}: ${it.text}", WarmWhite) }
                OutlinedTextField(reflection, { reflection = it }, label = { Text("Add a reflection") }, modifier = Modifier.fillMaxWidth())
            }
        }
        if (status == "answered" || status == "partly answered") item {
            OutlinedTextField(testimony, { testimony = it }, label = { Text("Testimony – what has God done?") }, minLines = 3, modifier = Modifier.fillMaxWidth())
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(enabled = title.isNotBlank(), onClick = {
                    val base = existing ?: PrayerRequest(title = title, details = details)
                    val refl = if (reflection.isNotBlank()) base.reflections + Note(System.currentTimeMillis(), reflection) else base.reflections
                    val r = base.copy(title = title, details = details, status = status, shared = shared, testimony = testimony, reflections = refl)
                    Store.replaceRequest(r)
                    if (remindHour >= 0) Store.upsertReminder(Reminder(id = "req-${r.id}", title = "Prayer request", message = "Pray for: ${r.title}", hour = remindHour, category = "prayer"))
                    if (testimony.isNotBlank() && existing?.testimony != testimony) Store.replaceJournal(JournalEntry(type = "testimony", title = r.title, text = testimony))
                    Nav.back()
                }) { Text("Save") }
                if (existing != null) OutlinedButton(onClick = {
                    Store.requests.removeAll { it.id == existing.id }; Store.reminders.firstOrNull { it.id == "req-${existing.id}" }?.let { Store.deleteReminder(it) }; Store.save(); Nav.back()
                }) { Text("Delete") }
            }
        }
    }
}
