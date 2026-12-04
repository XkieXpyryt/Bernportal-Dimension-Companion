@file:OptIn(ExperimentalMaterial3Api::class)

package com.bernportal.dimension.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bernportal.dimension.MainActivity
import com.bernportal.dimension.content.FastingLib
import com.bernportal.dimension.content.FitnessLib
import com.bernportal.dimension.content.Guides
import com.bernportal.dimension.content.MeditationLib
import com.bernportal.dimension.content.PrayerLib
import com.bernportal.dimension.data.ChurchGroup
import com.bernportal.dimension.data.GroupProgramme
import com.bernportal.dimension.data.Note
import com.bernportal.dimension.data.Reminder
import com.bernportal.dimension.data.Store
import com.bernportal.dimension.engine.CLink
import com.bernportal.dimension.engine.CompanionBrain
import com.bernportal.dimension.engine.Reminders
import kotlinx.coroutines.launch
import org.json.JSONObject

private const val DAYMS = 86_400_000L

// ---------------- My Journey ----------------
@Composable
fun MyJourney() {
    var period by remember { mutableStateOf("Week") }
    val since = System.currentTimeMillis() - when (period) { "Today" -> System.currentTimeMillis() - Store.todayStart(); "Week" -> 7 * DAYMS; "Month" -> 30 * DAYMS; else -> 365 * DAYMS }
    val acts = Store.activity.filter { it.date >= since }
    Screen {
        item { Chips(listOf("Today", "Week", "Month", "Year"), period, { period = it }) }
        item {
            GlassCard {
                Column {
                    SectionTitle("$period at a glance")
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Stat("Prayer", "${acts.filter { it.type == "prayer" }.sumOf { it.minutes }}m")
                        Stat("Meditate", "${acts.filter { it.type == "meditation" }.sumOf { it.minutes }}m")
                        Stat("Bible", "${acts.count { it.type == "bible" }}")
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Stat("Fasts", "${Store.fasts.count { it.start >= since && it.status == "completed" }}")
                        Stat("Workouts", "${acts.count { it.type == "workout" }}")
                        Stat("Water", "${acts.filter { it.type == "water" }.sumOf { it.amount }}")
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Stat("Gratitude", "${Store.journal.count { it.type == "gratitude" && it.date >= since }}")
                        Stat("Reflections", "${Store.journal.count { it.date >= since }}")
                        Stat("Answered", "${Store.requests.count { it.status != "ongoing" && it.created >= since }}")
                    }
                }
            }
        }
        item { Small("This is your own record – there is no comparison with others and no penalty for missed days. Grace, not guilt.") }
        item {
            Section("Monthly spiritual milestone") {
                val m = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH)
                Small("Theme: ${MeditationLib.monthlyThemes[m]}", WarmWhite)
                Small("Memory verse: ${MeditationLib.monthlyMemory[m]}", WarmWhite)
                Small("365-day journey: ${Store.journeyDone.size} days completed · Bible: ${Store.chaptersRead.size} chapters read", WarmWhite)
            }
        }
        item { SectionTitle("Timeline") }
        if (acts.isEmpty()) item { Small("No activity in this period yet.") }
        items(acts.size.coerceAtMost(200)) { i ->
            val a = acts[i]
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(when (a.type) { "prayer" -> Icons.Filled.VolunteerActivism; "meditation" -> Icons.Filled.SelfImprovement; "workout", "walk" -> Icons.Filled.FitnessCenter; "bible" -> Icons.Filled.MenuBook; "water" -> Icons.Filled.WaterDrop; "fast" -> Icons.Filled.Timer; else -> Icons.Filled.GraphicEq }, null, tint = Gold)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) { Text(a.title.substringAfter(":").ifBlank { a.title }); Small(fmtDate(a.date) + if (a.minutes > 0) " · ${a.minutes} min" else "") }
            }
        }
    }
}

// ---------------- Achievements ----------------
data class Achievement(val title: String, val desc: String, val got: Boolean)

@Composable
fun Achievements() {
    val a = Store.activity
    val list = listOf(
        Achievement("First prayer session", "Complete a timed prayer session", a.any { it.type == "prayer" }),
        Achievement("Seven prayer times", "Pray with the timer on 7 occasions", a.count { it.type == "prayer" } >= 7),
        Achievement("Word in the heart", "Read 10 Bible chapters", Store.chaptersRead.size >= 10),
        Achievement("Gospel reader", "Read 50 Bible chapters", Store.chaptersRead.size >= 50),
        Achievement("Still before God", "Complete 5 meditations", a.count { it.type == "meditation" } >= 5),
        Achievement("Journey begun", "Complete 7 days of the 365-day journey", Store.journeyDone.size >= 7),
        Achievement("A month in the Word", "Complete 30 journey days", Store.journeyDone.size >= 30),
        Achievement("Grateful heart", "Write 10 gratitude entries", Store.journal.count { it.type == "gratitude" } >= 10),
        Achievement("Faithful in prayer", "Keep a prayer request journal with 5 requests", Store.requests.size >= 5),
        Achievement("Testimony", "Record a testimony", Store.journal.any { it.type == "testimony" }),
        Achievement("Consecrated", "Complete a fasting programme of any kind, safely", Store.fasts.any { it.status == "completed" }),
        Achievement("Wise to stop", "Stop a fast when your body needed it – that honours God too", Store.fasts.any { it.stopReason == "Felt unwell" }),
        Achievement("Temple care", "Complete 5 workouts or walks", a.count { it.type == "workout" || it.type == "walk" } >= 5),
        Achievement("Well watered", "Reach your water goal on any day", a.filter { it.type == "water" }.groupBy { it.date / DAYMS }.any { g -> g.value.sumOf { it.amount } >= Store.settings.waterGoal }),
        Achievement("Rest in Him", "Use a sound session 5 times", a.count { it.type == "sound" } >= 5),
    )
    Screen {
        item { Small("Achievements celebrate consistency and healthy habits – never fasting length, never comparison with others.") }
        items(list.size) { i ->
            val x = list[i]
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(if (x.got) Icons.Filled.EmojiEvents else Icons.Filled.Lock, if (x.got) Gold else Muted, 40); Spacer(Modifier.width(12.dp))
                    Column { Text(x.title, style = MaterialTheme.typography.titleMedium, color = if (x.got) GoldLight else Muted); Small(x.desc) }
                }
            }
        }
    }
}

// ---------------- Learning & Workflow ----------------
@Composable
fun LearningCentre() {
    var area by remember { mutableStateOf("All") }
    val areas = listOf("All") + Guides.learning.map { it.area }.distinct()
    Screen {
        item { Chips(areas, area, { area = it }) }
        val list = Guides.learning.filter { area == "All" || it.area == area }
        items(list.size) { i -> Section(list[i].title) { Small(list[i].area, Violet); Para(list[i].body) } }
        item { SectionTitle("Frequently asked questions") }
        items(Guides.faqs.size) { i -> Section(Guides.faqs[i].first) { Para(Guides.faqs[i].second) } }
    }
}

@Composable
fun WorkflowCentre() {
    var open by remember { mutableStateOf(Guides.workflows.first().id) }
    var q by remember { mutableStateOf("") }
    Screen {
        item { OutlinedTextField(q, { q = it }, label = { Text("Search guides") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
        val list = Guides.workflows.filter { q.isBlank() || (it.title + it.steps.joinToString()).contains(q, true) }
        items(list.size) { i ->
            val g = list[i]
            GlassCard(onClick = { open = g.id }) {
                Column {
                    Row { Text(g.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f)); Small(g.area, Violet) }
                    if (open == g.id) {
                        Spacer(Modifier.height(8.dp))
                        g.steps.forEachIndexed { si, s ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(28.dp).clip(RoundedCornerShape(14.dp)).background(Gold), contentAlignment = Alignment.Center) { Text("${si + 1}", color = NavyDeep) }
                                Spacer(Modifier.width(10.dp))
                                Text(s, modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(NavyCard).padding(10.dp).weight(1f))
                            }
                            if (si < g.steps.size - 1) Text("│", color = Gold, modifier = Modifier.padding(start = 10.dp))
                        }
                        Spacer(Modifier.height(8.dp))
                        val dest = mapOf("Fasting" to "fasting", "Prayer" to "prayer", "Meditation" to "meditation", "Nutrition" to "nutrition", "Fitness" to "fitness", "Sounds" to "sounds", "Reminders" to "reminders", "Community" to "community", "Settings" to "settings")[g.area]
                        if (dest != null) Button(onClick = { Nav.tab(dest) }) { Text("Try it now") }
                    }
                }
            }
        }
    }
}

// ---------------- Profile & Settings ----------------
@Composable
fun ProfileScreen() {
    val s = Store.settings
    var name by remember { mutableStateOf(s.name) }
    Screen {
        item { OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
        item { Button(onClick = { Store.updateSettings { it.copy(name = name.trim()) } }) { Text("Save") } }
        item { Section("Fitness level") { Chips(listOf("beginner", "intermediate", "advanced"), s.fitnessLevel, { v -> Store.updateSettings { it.copy(fitnessLevel = v) } }) } }
        item { Section("Eating style") { Chips(com.bernportal.dimension.content.NutritionLib.diets.map { it.id }, s.diet, { v -> Store.updateSettings { it.copy(diet = v) } }) { id -> com.bernportal.dimension.content.NutritionLib.diets.first { it.id == id }.name } } }
        item { Section("Safety check") { Small(if (screeningValid()) ("Completed ${fmtDate(s.screeningDate, "d MMM yyyy")}" + (if (s.screeningFlags.isNotEmpty()) " · health considerations noted" else "")) else "Not done in last 90 days", WarmWhite); TextButton(onClick = { Nav.go("screening", "") }) { Text("Take the check") } } }
        item { Section("Favourites") {
            val favs = Store.favourites.toList()
            if (favs.isEmpty()) Small("Tap ♡ on prayers, fasts and meals to save them here.")
            favs.forEach { f ->
                val (k, id) = f.split(":", limit = 2).let { it[0] to it.getOrElse(1) { "" } }
                val label = when (k) { "prayer" -> PrayerLib.byId(id)?.title; "fast" -> FastingLib.byId(id)?.title; "food" -> com.bernportal.dimension.content.NutritionLib.byId(id)?.name; else -> null } ?: f
                TextButton(onClick = { Nav.go(when (k) { "prayer" -> "prayerdetail"; "fast" -> "fast"; else -> "food" }, id) }) { Text(label, color = Gold) }
            }
        } }
    }
}

@Composable
fun SettingsScreen(act: MainActivity) {
    val s = Store.settings
    val ctx = LocalContext.current
    var angelDialog by remember { mutableStateOf(false) }
    var deleteDialog by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf("") }
    Screen {
        item { Section("Display & accessibility") {
            ToggleRow("Reduce motion / skip animations", s.reduceMotion) { v -> Store.updateSettings { it.copy(reduceMotion = v) } }
            Small("Text size: ${(s.textScale * 100).toInt()}%")
            Slider(s.textScale, { v -> Store.updateSettings { it.copy(textScale = (Math.round(v * 20) / 20f)) } }, valueRange = 0.85f..1.5f)
            Small("Narration speed: ${"%.1f".format(s.narrationRate)}×")
            Slider(s.narrationRate, { v -> Store.updateSettings { it.copy(narrationRate = (Math.round(v * 10) / 10f)) } }, valueRange = 0.5f..1.5f)
        } }
        item { Section("Privacy") {
            ToggleRow("App lock (fingerprint / face / PIN)", s.appLock) { v -> Store.updateSettings { it.copy(appLock = v) } }
            ToggleRow("Hide sensitive text on dashboard & lists", s.hideSensitive) { v -> Store.updateSettings { it.copy(hideSensitive = v) } }
            Small("All data is stored privately on this phone. Nothing is sent to any server, advertiser or church without you choosing to share.")
        } }
        item { Section("Notifications") {
            ToggleRow("Pause all reminders", s.notificationsPaused) { v -> Store.updateSettings { it.copy(notificationsPaused = v) } }
            ToggleRow("Quiet hours", s.quietEnabled) { v -> Store.updateSettings { it.copy(quietEnabled = v) } }
            if (s.quietEnabled) {
                Small("From ${"%02d".format(s.quietStart)}:00 to ${"%02d".format(s.quietEnd)}:00 (fasting & watch alerts still ring)")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { Store.updateSettings { it.copy(quietStart = (it.quietStart + 1) % 24) } }) { Text("Start +1h") }
                    OutlinedButton(onClick = { Store.updateSettings { it.copy(quietEnd = (it.quietEnd + 1) % 24) } }) { Text("End +1h") }
                }
            }
            if (!Reminders.canExact(ctx)) {
                WarningBox("For on-time reminders, allow 'Alarms & reminders' for this app.")
                TextButton(onClick = { act.openExactAlarmSettings() }) { Text("Open setting") }
            }
            TextButton(onClick = { Nav.go("reminders") }) { Text("Manage reminders") }
        } }
        item { Section("Angel Mode") {
            Para("An opt-in intense consecration mode for healthy, experienced adults: round-the-clock prayer watches and water fasts up to 72 hours. Water, the safety check and the stop button always stay.")
            if (s.screeningFlags.isNotEmpty()) WarningBox("Unavailable because your safety check noted a health consideration.", Danger)
            ToggleRow("Angel Mode", s.angelMode) { v -> if (v) angelDialog = true else Store.updateSettings { it.copy(angelMode = false) } }
        } }
        item { Section("Backup & restore") {
            Small("Save a backup file to Google Drive or your phone using the system picker. No third-party servers.")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    act.onExportUri = { uri -> msg = if (uri != null && Store.exportTo(uri)) "Backup saved." else "Backup cancelled." }
                    act.exportLauncher.launch("bernportal-backup-${fmtDate(System.currentTimeMillis(), "yyyy-MM-dd")}.json")
                }) { Text("Export backup") }
                OutlinedButton(onClick = {
                    act.onImportUri = { uri -> msg = if (uri != null && Store.importFrom(uri)) "Backup restored." else "Restore cancelled or file not valid." }
                    act.importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                }) { Text("Import backup") }
            }
            if (msg.isNotBlank()) Small(msg, Ok)
        } }
        item { Section("Your data") {
            OutlinedButton(onClick = { act.share(Store.toJson().toString(2)) }) { Text("Export as text (share)") }
            OutlinedButton(onClick = { deleteDialog = true }, colors = ButtonDefaults.outlinedButtonColors(contentColor = Danger)) { Text("Delete all my data") }
        } }
        item { Section("About") {
            Small("Bernportal Dimension Companion · Bernportal Faith & Wellness 360 · v1.0.0", WarmWhite)
            Small("Bernportal System Innovation")
            Small("Scripture: King James Version (public domain). Sounds are generated on-device.")
            Small(Guides.disclaimer)
        } }
    }
    if (angelDialog) AlertDialog(
        onDismissRequest = { angelDialog = false },
        title = { Text("Turn on Angel Mode?") },
        text = { Text("I confirm I am an adult in good health, I have completed shorter fasts without problems, I will keep drinking water, and I will stop immediately if I feel unwell. If I have any medical condition I will speak to my doctor first.") },
        confirmButton = { TextButton(enabled = s.screeningFlags.isEmpty(), onClick = {
            Store.updateSettings { it.copy(angelMode = true, angelAcknowledged = System.currentTimeMillis()) }; angelDialog = false
            if (!screeningValid()) Nav.go("screening", "")
        }) { Text("I confirm") } },
        dismissButton = { TextButton(onClick = { angelDialog = false }) { Text("Cancel") } }
    )
    if (deleteDialog) AlertDialog(
        onDismissRequest = { deleteDialog = false },
        title = { Text("Delete everything?") },
        text = { Text("This permanently deletes your journal, prayer requests, fasting history, plans and settings from this phone. Export a backup first if you want to keep them. This cannot be undone.") },
        confirmButton = { TextButton(onClick = { Store.deleteEverything(); deleteDialog = false; Nav.tab("home") }) { Text("Delete permanently", color = Danger) } },
        dismissButton = { TextButton(onClick = { deleteDialog = false }) { Text("Cancel") } }
    )
}

// ---------------- Reminders ----------------
@Composable
fun RemindersScreen(act: MainActivity) {
    val ctx = LocalContext.current
    var editing by remember { mutableStateOf<Reminder?>(null) }
    Screen {
        if (!Reminders.canExact(ctx)) item {
            WarningBox("Android may delay reminders. Allow 'Alarms & reminders' for exact timing.")
            TextButton(onClick = { act.openExactAlarmSettings() }) { Text("Allow exact alarms") }
        }
        item { Button(onClick = { editing = Reminder(title = "", message = "", hour = 7, category = "custom") }) { Icon(Icons.Filled.Add, null); Text("New reminder") } }
        items(Store.reminders.size) { i ->
            val r = Store.reminders[i]
            GlassCard(onClick = { editing = r }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(r.title, style = MaterialTheme.typography.titleMedium)
                        Small(when {
                            r.oneShotAt > 0 -> "Once · ${fmtDate(r.oneShotAt)}"
                            r.intervalHours > 0 -> "Every ${r.intervalHours}h: " + Reminders.timesOfDay(r).joinToString(", ") { "%02d".format(it / 60) }
                            else -> "Daily at %02d:%02d".format(r.hour, r.minute)
                        } + " · " + (if (r.sound) "sound+vibrate" else if (r.vibrate) "vibrate" else "silent"))
                    }
                    Switch(r.enabled, { v -> Store.upsertReminder(r.copy(enabled = v)) })
                }
            }
        }
        item { TextButton(onClick = { Store.reminders.firstOrNull()?.let { Reminders.notify(ctx, 999, "Test reminder", "Notifications are working.", Reminders.CH_ALERT) } }) { Text("Send a test notification") } }
    }
    editing?.let { r0 ->
        var r by remember(r0) { mutableStateOf(r0) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(if (r0.title.isBlank()) "New reminder" else "Edit reminder") },
            text = {
                LazyColumn(Modifier.heightIn(max = 460.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    item { OutlinedTextField(r.title, { r = r.copy(title = it) }, label = { Text("Title") }, singleLine = true) }
                    item { OutlinedTextField(r.message, { r = r.copy(message = it) }, label = { Text("Message") }) }
                    if (r.oneShotAt == 0L) {
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { r = r.copy(hour = (r.hour + 23) % 24) }) { Icon(Icons.Filled.Remove, null) }
                                Text("%02d".format(r.hour), style = MaterialTheme.typography.headlineSmall)
                                IconButton(onClick = { r = r.copy(hour = (r.hour + 1) % 24) }) { Icon(Icons.Filled.Add, null) }
                                Text(":")
                                IconButton(onClick = { r = r.copy(minute = (r.minute + 55) % 60) }) { Icon(Icons.Filled.Remove, null) }
                                Text("%02d".format(r.minute), style = MaterialTheme.typography.headlineSmall)
                                IconButton(onClick = { r = r.copy(minute = (r.minute + 5) % 60) }) { Icon(Icons.Filled.Add, null) }
                            }
                        }
                        item { Small("Repeat") }
                        item { Chips(listOf("0", "1", "2", "3", "4", "6", "8", "12"), r.intervalHours.toString(), { r = r.copy(intervalHours = it.toInt()) }) { if (it == "0") "Once a day" else "Every ${it}h" } }
                        item {
                            Row {
                                listOf("M", "T", "W", "T", "F", "S", "S").forEachIndexed { i, d ->
                                    val on = r.days == 0 || r.days and (1 shl i) != 0
                                    FilterChip(selected = on, onClick = {
                                        val cur = if (r.days == 0) 0x7F else r.days
                                        val nv = cur xor (1 shl i)
                                        r = r.copy(days = if (nv == 0x7F || nv == 0) 0 else nv)
                                    }, label = { Text(d) }, modifier = Modifier.padding(end = 2.dp))
                                }
                            }
                        }
                    }
                    item { ToggleRow("Sound", r.sound) { r = r.copy(sound = it) } }
                    item { ToggleRow("Vibration", r.vibrate) { r = r.copy(vibrate = it) } }
                }
            },
            confirmButton = { TextButton(enabled = r.title.isNotBlank(), onClick = { Store.upsertReminder(r.copy(message = r.message.ifBlank { r.title })); editing = null }) { Text("Save") } },
            dismissButton = {
                Row {
                    if (Store.reminders.any { it.id == r0.id }) TextButton(onClick = { Store.deleteReminder(r0); editing = null }) { Text("Delete", color = Danger) }
                    TextButton(onClick = { editing = null }) { Text("Cancel") }
                }
            }
        )
    }
}

// ---------------- Community ----------------
@Composable
fun CommunityHome(act: MainActivity) {
    var creating by remember { mutableStateOf(false) }
    var joining by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var err by remember { mutableStateOf("") }
    Screen {
        item { Small("Groups live on each member's phone. Leaders share programmes and announcements as a code by WhatsApp, SMS or email – no servers, and nothing private is shared unless you choose.") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { creating = !creating; joining = false }) { Text("Create group") }
                OutlinedButton(onClick = { joining = !joining; creating = false }) { Text("Join with code") }
            }
        }
        if (creating) item {
            Section("New church / prayer group") {
                OutlinedTextField(name, { name = it }, label = { Text("Group name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(desc, { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                Button(enabled = name.isNotBlank(), onClick = { val g = ChurchGroup(name = name.trim(), description = desc.trim()); Store.replaceGroup(g); creating = false; name = ""; desc = ""; Nav.go("group", g.id) }) { Text("Create") }
            }
        }
        if (joining) item {
            Section("Join a group") {
                OutlinedTextField(code, { code = it }, label = { Text("Paste the group code") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    err = ""
                    runCatching {
                        val json = String(android.util.Base64.decode(code.trim().removePrefix("BDC-GROUP:"), android.util.Base64.DEFAULT))
                        val g = ChurchGroup.from(JSONObject(json)).copy(isAdmin = false, sharedRequests = emptyList())
                        Store.replaceGroup(g); joining = false; code = ""
                    }.onFailure { err = "That code isn't valid. Ask your leader to share it again." }
                }) { Text("Join") }
                if (err.isNotBlank()) Small(err, Danger)
            }
        }
        if (Store.groups.isEmpty()) item { Small("You haven't joined any groups yet.") }
        items(Store.groups.size) { i ->
            val g = Store.groups[i]
            GlassCard(onClick = { Nav.go("group", g.id) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Filled.Groups, Violet, 40); Spacer(Modifier.width(12.dp))
                    Column { Text(g.name, style = MaterialTheme.typography.titleMedium); Small("${if (g.isAdmin) "Administrator" else "Member"} · ${g.programmes.size} programmes") }
                }
            }
        }
    }
}

@Composable
fun GroupDetail(id: String, act: MainActivity) {
    val g = Store.groups.firstOrNull { it.id == id } ?: return
    var title by remember { mutableStateOf("") }
    var theme by remember { mutableStateOf("") }
    var days by remember { mutableStateOf(7) }
    var startIn by remember { mutableStateOf(1) }
    var fastType by remember { mutableStateOf("corporate") }
    var ann by remember { mutableStateOf("") }
    var req by remember { mutableStateOf("") }
    Screen {
        item { Text(g.name, style = MaterialTheme.typography.headlineMedium, color = GoldLight) }
        item { Para(g.description) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    val share = g.copy(sharedRequests = emptyList())
                    val c = "BDC-GROUP:" + android.util.Base64.encodeToString(share.json().toString().toByteArray(), android.util.Base64.NO_WRAP)
                    act.share("Join \"${g.name}\" on Bernportal Dimension Companion.\nOpen Community → Join with code and paste:\n\n$c")
                }) { Icon(Icons.Filled.Share, null); Text(" Share group code") }
            }
        }
        item { Section("Programmes") {
            if (g.programmes.isEmpty()) Small("No programmes yet.")
            g.programmes.sortedBy { it.startDate }.forEach { p ->
                Column(Modifier.padding(vertical = 4.dp)) {
                    Text(p.title, style = MaterialTheme.typography.titleMedium)
                    Small("${fmtDate(p.startDate, "d MMM yyyy")} · ${p.days} days · theme: ${p.theme}")
                    TextButton(onClick = { Nav.go("fast", p.programmeId) }) { Text("Choose my fast for this programme", color = Gold) }
                }
            }
        } }
        if (g.isAdmin) item {
            Section("Create a corporate programme") {
                OutlinedTextField(title, { title = it }, label = { Text("Title, e.g. 21 Days of Prayer & Fasting") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(theme, { theme = it }, label = { Text("Theme / prayer focus") }, modifier = Modifier.fillMaxWidth())
                Small("Length"); Chips(listOf("1", "3", "7", "10", "14", "21", "40"), days.toString(), { days = it.toInt() }) { "$it days" }
                Small("Starts in"); Chips(listOf("0", "1", "3", "7", "14", "30"), startIn.toString(), { startIn = it.toInt() }) { if (it == "0") "Today" else "$it days" }
                Small("Suggested fast"); Chips(listOf("corporate", "daniel", "partial", "normal", "social", "digital"), fastType, { fastType = it }) { FastingLib.byId(it)?.title ?: it }
                Button(enabled = title.isNotBlank(), onClick = {
                    Store.replaceGroup(g.copy(programmes = g.programmes + GroupProgramme(title = title, startDate = Store.todayStart() + startIn * DAYMS, days = days, theme = theme, programmeId = fastType)))
                    title = ""; theme = ""
                }) { Text("Add programme") }
            }
        }
        item { Section("Announcements") {
            g.announcements.reversed().forEach { Small("${fmtDate(it.date, "d MMM")}: ${it.text}", WarmWhite) }
            if (g.isAdmin) {
                OutlinedTextField(ann, { ann = it }, label = { Text("New announcement") }, modifier = Modifier.fillMaxWidth())
                TextButton(onClick = { if (ann.isNotBlank()) { Store.replaceGroup(g.copy(announcements = g.announcements + Note(System.currentTimeMillis(), ann))); ann = "" } }) { Text("Post (then share the group code)") }
            }
        } }
        item { Section("Share a prayer request with this group") {
            Small("Only what you type here is shared, and only when you tap Share.")
            OutlinedTextField(req, { req = it }, label = { Text("Request") }, modifier = Modifier.fillMaxWidth())
            TextButton(onClick = { if (req.isNotBlank()) { act.share("Prayer request for ${g.name}:\n$req"); req = "" } }) { Text("Share with group") }
        } }
        item { Section("Group meeting reminder") {
            TextButton(onClick = { Store.upsertReminder(Reminder(id = "grp-${g.id}", title = "${g.name} prayer meeting", message = "Join your group in prayer.", hour = 19, days = 1 shl 2, category = "prayer")); Nav.go("reminders") }) { Text("Add weekly reminder (edit time in Reminders)") }
        } }
        item { TextButton(onClick = { Store.groups.removeAll { it.id == g.id }; Store.save(); Nav.back() }) { Text("Leave / delete group", color = Danger) } }
        item { Small("Moderation: only administrators can post programmes and announcements. Members receive updates when the leader re-shares the code. Report misuse to your church leadership.") }
    }
}

// ---------------- Companion ----------------
private data class Msg(val mine: Boolean, val text: String, val links: List<CLink> = emptyList())

@Composable
fun CompanionScreen() {
    val msgs = remember { mutableStateListOf(Msg(false, "Hello${if (Store.settings.name.isNotBlank()) " " + Store.settings.name else ""}, I'm your Bernportal Dimension Companion. I can find prayers and Scripture, explain fasts, suggest meals and workouts, plan your week or summarise your journal. I work offline and only quote the King James Bible exactly.")) }
    var input by remember { mutableStateOf("") }
    val state = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val suggestions = listOf("Prayer for favour", "Plan my week", "What is a Daniel fast?", "Verses about peace", "Vegan lunch ideas", "Beginner home workout", "Summarise my journal", "Dream meditation")
    fun send(t: String) {
        if (t.isBlank()) return
        msgs.add(Msg(true, t)); val r = CompanionBrain.reply(t); msgs.add(Msg(false, r.text, r.links)); input = ""
        scope.launch { state.animateScrollToItem(msgs.size) }
    }
    Column(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.weight(1f), state = state, contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(msgs.size) { i ->
                val m = msgs[i]
                Column(Modifier.fillMaxWidth(), horizontalAlignment = if (m.mine) Alignment.End else Alignment.Start) {
                    Text(m.text, modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(if (m.mine) Gold.copy(alpha = .25f) else NavyCard).padding(12.dp).widthIn(max = 320.dp))
                    m.links.forEach { l ->
                        TextButton(onClick = {
                            when (l.kind) {
                                "prayer" -> Nav.go("prayerdetail", l.id); "fast" -> Nav.go("fast", l.id); "meditation" -> Nav.go("med", l.id)
                                "food" -> Nav.go("food", l.id); "workout" -> Nav.go("workout", l.id); "verse" -> openRef(l.id)
                                else -> if (l.id == "safety") Nav.go("safety") else Nav.go(l.id)
                            }
                        }) { Text("→ ${l.label}", color = Gold) }
                    }
                }
            }
            item {
                Column {
                    Small("Try:")
                    suggestions.chunked(2).forEach { row -> Row { row.forEach { s -> AssistChip(onClick = { send(s) }, label = { Text(s) }, modifier = Modifier.padding(end = 6.dp)) } } }
                }
            }
        }
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(input, { input = it }, placeholder = { Text("Ask the Companion…") }, modifier = Modifier.weight(1f), singleLine = true)
            IconButton(onClick = { send(input) }) { Icon(Icons.Filled.Send, "Send", tint = Gold) }
        }
        Text("Not a substitute for medical, dietetic or pastoral advice.", style = MaterialTheme.typography.bodyMedium, color = Muted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp))
    }
}
