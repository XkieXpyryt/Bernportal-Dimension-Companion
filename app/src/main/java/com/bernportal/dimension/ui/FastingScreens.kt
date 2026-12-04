@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.bernportal.dimension.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bernportal.dimension.MainActivity
import com.bernportal.dimension.content.FastProgramme
import com.bernportal.dimension.content.FastingLib
import com.bernportal.dimension.data.FastSession
import com.bernportal.dimension.data.Reminder
import com.bernportal.dimension.data.Store
import com.bernportal.dimension.engine.Bell
import kotlinx.coroutines.delay
import java.util.Calendar

private const val DAY = 86_400_000L
private const val HOUR = 3_600_000L

fun screeningValid() = Store.settings.screeningDate > System.currentTimeMillis() - 90 * DAY

@Composable
fun FastingHome() {
    var cat by remember { mutableStateOf(FastingLib.categories.first()) }
    val angel = Store.settings.angelMode
    val cats = if (angel) FastingLib.categories else FastingLib.categories.dropLast(1)
    Screen {
        Store.activeFast?.let { f ->
            item {
                GlassCard(onClick = { Nav.go("fastrun") }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Filled.Timer, Sunrise); Spacer(Modifier.width(12.dp))
                        Column { Text("In progress: ${f.title}", style = MaterialTheme.typography.titleMedium); Small("Tap to open the live timer") }
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = { Nav.go("fasthistory") }, label = { Text("History") }, leadingIcon = { Icon(Icons.Filled.History, null) })
                AssistChip(onClick = { Nav.go("calendar") }, label = { Text("Calendar") }, leadingIcon = { Icon(Icons.Filled.Event, null) })
                AssistChip(onClick = { Nav.go("safety") }, label = { Text("Safety") }, leadingIcon = { Icon(Icons.Filled.HealthAndSafety, null) })
            }
        }
        item { WarningBox("Fasting is a spiritual discipline between you and God (Matthew 6:16-18) – not a test of endurance. Choose what is safe for your body. Non-food fasts are just as meaningful.") }
        item { Chips(cats, cat, { cat = it }) }
        if (cat == "Angel Mode") item {
            WarningBox("Angel Mode programmes are intense. They keep water, the safety check and the stop button. Stop immediately if you feel unwell.", Violet)
        }
        items(FastingLib.all.filter { it.category == cat }.size) { i ->
            val p = FastingLib.all.filter { it.category == cat }[i]
            FastCard(p)
        }
        item {
            GlassCard(onClick = { Nav.go("breaking") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Filled.Restaurant, Ok); Spacer(Modifier.width(12.dp))
                    Column { Text("Breaking a fast safely", style = MaterialTheme.typography.titleMedium); Small("What to eat first, portions and when to get advice") }
                }
            }
        }
    }
}

@Composable
private fun FastCard(p: FastProgramme) {
    GlassCard(onClick = { Nav.go("fast", p.id) }) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(p.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                LevelTag(p.level)
            }
            Spacer(Modifier.height(4.dp))
            Small(p.summary)
            Small(p.duration, Gold)
        }
    }
}

@Composable
fun LevelTag(level: Int) {
    val (label, color) = when (level) { 0 -> "No food restriction" to Ok; 1 -> "Partial" to Color0; 2 -> "Food-free, water" to Sunrise; else -> "Education only" to Danger }
    Text(label, style = MaterialTheme.typography.labelLarge, color = NavyDeep,
        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(color).padding(horizontal = 8.dp, vertical = 2.dp))
}

@Composable
fun FastDetail(id: String) {
    val p = FastingLib.byId(id) ?: return
    val fav = Store.favourites.contains("fast:$id")
    Screen {
        item {
            Column {
                Text(p.title, style = MaterialTheme.typography.headlineMedium, color = GoldLight)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LevelTag(p.level); Spacer(Modifier.width(8.dp))
                    IconButton(onClick = { Store.toggleFav("fast:$id") }) { Icon(if (fav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, null, tint = Gold) }
                }
            }
        }
        if (p.educationOnly) item { WarningBox("This page is for study only. The app does not run a timer for this fast.", Danger) }
        item { Section("1. Description") { Para(p.summary) } }
        item { Section("2. Spiritual purpose") { Para(p.purpose) } }
        item { Section("3. Biblical references") { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { p.refs.forEach { VerseBlock(it, onOpen = ::openRef, maxChars = 500) } } } }
        item { Section("4. Preparation") { Bullets(p.preparation) } }
        item { Section("5. Suitable for") { Para(p.suitable) } }
        item { Section("6. Who should avoid or get advice first") { WarningBox(p.avoid) } }
        item { Section("7. Duration") { Para(p.duration) } }
        item { Section("8. Food guidance") { Bullets(p.food) } }
        item { Section("9. Hydration") { Para(p.hydration) } }
        item { Section("10. Prayer points") { Bullets(p.prayerPoints) } }
        item { Section("11. Daily Bible readings") { Column { p.readings.forEachIndexed { i, r -> TextButton(onClick = { openRef(r) }) { Text("Day ${i + 1}: $r", color = Gold) } } } } }
        item { Section("12. Daily reflection questions") { Bullets(p.reflections) } }
        item { Section("13. How to end safely") { Bullets(p.ending) } }
        item { Section("14. Progress") { Small("${Store.fasts.count { it.programmeId == id && it.status == "completed" }} completed · ${Store.fasts.count { it.programmeId == id }} started") } }
        if (!p.educationOnly) item {
            val active = Store.activeFast
            Button(
                onClick = {
                    if (p.level >= 1 && !screeningValid()) Nav.go("screening", p.id) else Nav.go("faststart", p.id)
                },
                enabled = active == null, modifier = Modifier.fillMaxWidth()
            ) { Text(if (active != null) "Finish your current fast first" else "Start this programme") }
        }
    }
}

@Composable
fun Section(title: String, content: @Composable () -> Unit) {
    GlassCard { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) { Text(title, style = MaterialTheme.typography.titleMedium, color = GoldLight); content() } }
}

@Composable
fun ScreeningScreen(programmeId: String) {
    val flags = remember { mutableStateListOf<String>() }
    var doctorOk by remember { mutableStateOf(false) }
    var none by remember { mutableStateOf(false) }
    val p = FastingLib.byId(programmeId)
    Screen {
        item { Text("Fasting suitability check", style = MaterialTheme.typography.headlineMedium, color = GoldLight) }
        item { Small("Before a food-restriction fast, tick anything that applies to you. Your answers stay on this phone. The check is valid for 90 days.") }
        items(FastingLib.screeningQuestions.size) { i ->
            val (k, label) = FastingLib.screeningQuestions[i]
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { if (flags.contains(k)) flags.remove(k) else { flags.add(k); none = false } }) {
                Checkbox(flags.contains(k), { if (it) { flags.add(k); none = false } else flags.remove(k) }); Text(label)
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(none, { none = it; if (it) flags.clear() }); Text("None of these apply to me")
            }
        }
        if (flags.isNotEmpty()) {
            item {
                WarningBox("Based on your answers, please speak to your GP, pharmacist or specialist before any food-restriction fast. A non-food fast (social media, TV, digital, habit-breaking) is a meaningful alternative you can start now.", Danger)
            }
            if ("under18" !in flags && "ed" !in flags) item {
                Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(doctorOk, { doctorOk = it }); Text("A doctor has reviewed my situation and agreed this fast is safe for me") }
            }
            item { OutlinedButton(onClick = { Nav.replace("fasting") }, modifier = Modifier.fillMaxWidth()) { Text("Show non-food fasts") } }
        }
        item {
            Button(
                enabled = (none && flags.isEmpty()) || (flags.isNotEmpty() && doctorOk && "under18" !in flags && "ed" !in flags),
                onClick = {
                    Store.updateSettings { it.copy(screeningDate = System.currentTimeMillis(), screeningFlags = flags.toList()) }
                    if (p != null) Nav.replace("faststart", p.id) else Nav.back()
                }, modifier = Modifier.fillMaxWidth()
            ) { Text("Continue") }
        }
    }
}

@Composable
fun FastStart(id: String) {
    val p = FastingLib.byId(id) ?: return
    val ctx = LocalContext.current
    val angel = Store.settings.angelMode
    val flagged = Store.settings.screeningFlags.isNotEmpty()
    if (p.angelOnly && (!angel || flagged)) {
        Screen { item { WarningBox("This programme needs Angel Mode switched on in Settings, and isn't available if your safety check flagged a health concern.", Danger) } }
        return
    }
    val maxH = p.maxHours.coerceAtLeast(1)
    var hours by remember { mutableStateOf(p.defaultHours.coerceIn(1, maxH).toFloat()) }
    var startOffset by remember { mutableStateOf(0) }  // hours from now
    var permitted by remember { mutableStateOf(p.permitted) }
    var endAlarm by remember { mutableStateOf(true) }
    var water by remember { mutableStateOf(p.level >= 1) }
    var watches by remember { mutableStateOf(p.id == "angel-watch" || p.id == "esther") }
    Screen {
        item { Text("Start: ${p.title}", style = MaterialTheme.typography.headlineSmall, color = GoldLight) }
        item {
            Section("Start time") {
                Chips(listOf("0", "1", "3", "6", "12", "24"), startOffset.toString(), { startOffset = it.toInt() }) { if (it == "0") "Now" else "In ${it}h" }
                Small("Begins ${fmtDate(System.currentTimeMillis() + startOffset * HOUR)}")
            }
        }
        item {
            Section("Length") {
                val label = if (hours >= 48) "${(hours / 24).toInt()} days ${(hours % 24).toInt()}h" else "${hours.toInt()} hours"
                Text(label, style = MaterialTheme.typography.headlineSmall, color = GoldLight)
                if (maxH > 1) Slider(value = hours, onValueChange = { hours = it.toInt().toFloat() }, valueRange = 1f..maxH.toFloat())
                Small("The app will not run this programme longer than ${if (maxH >= 48) "${maxH / 24} days" else "$maxH hours"}.")
                if (p.level >= 2 && hours > 24) WarningBox("Food-free fasts longer than 24 hours should only be done by healthy, experienced adults, ideally with medical advice.")
            }
        }
        item { Section("Permitted food & drink") { OutlinedTextField(permitted, { permitted = it }, modifier = Modifier.fillMaxWidth()) } }
        item {
            Section("Reminders") {
                ToggleRow("Alarm when the fast ends", endAlarm) { endAlarm = it }
                ToggleRow("Hydration reminders every 2 hours", water) { water = it }
                ToggleRow("3-hourly prayer watches (00, 03 … 21)", watches) { watches = it }
            }
        }
        item {
            Button(onClick = {
                val start = System.currentTimeMillis() + startOffset * HOUR
                val end = start + (hours * HOUR).toLong()
                val f = FastSession(programmeId = p.id, title = p.title, kind = if (p.level == 0) "nonfood" else "food", start = start, plannedEnd = end, permitted = permitted)
                Store.replaceFast(f)
                if (endAlarm) Store.upsertReminder(Reminder(id = "fastend", title = "Fast complete", message = "${p.title} has reached its planned end. Break your fast gently and give thanks.", oneShotAt = end, category = "fast"))
                if (water) Store.reminders.firstOrNull { it.id == "water" }?.let { Store.upsertReminder(it.copy(enabled = true)) }
                if (watches) Store.reminders.firstOrNull { it.id == "watch3" }?.let { Store.upsertReminder(it.copy(enabled = true)) }
                Bell.ring(ctx)
                Nav.replace("fastrun")
            }, modifier = Modifier.fillMaxWidth()) { Text("Begin fast") }
        }
    }
}

@Composable
fun ToggleRow(label: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(label, modifier = Modifier.weight(1f)); Switch(value, onChange)
    }
}

private val feelingsList = listOf("Peaceful", "Focused", "Hungry", "Tired", "Irritable", "Headache", "Joyful", "Close to God", "Dizzy", "Weak")

@Composable
fun FastRunning(act: MainActivity) {
    val f0 = Store.activeFast
    if (f0 == null) { Screen { item { Small("No fast is running.") }; item { Button(onClick = { Nav.replace("fasting") }) { Text("Choose a programme") } } }; return }
    val ctx = LocalContext.current
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while (true) { delay(1000); now = System.currentTimeMillis() } }
    var note by remember { mutableStateOf("") }
    var showStop by remember { mutableStateOf(false) }
    val f = Store.activeFast ?: return
    val p = FastingLib.byId(f.programmeId)
    val notStarted = now < f.start
    val total = (f.plannedEnd - f.start).coerceAtLeast(1)
    val el = if (notStarted) 0 else f.elapsed(now)
    val reached = el >= total
    val dayIdx = ((el / DAY).toInt()).coerceAtLeast(0)
    val concerning = f.feelings.any { it == "Dizzy" || it == "Weak" }

    Screen {
        item {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(f.title, style = MaterialTheme.typography.titleLarge, color = GoldLight, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(progress = { (el.toFloat() / total).coerceIn(0f, 1f) }, modifier = Modifier.size(220.dp), strokeWidth = 12.dp, color = Gold, trackColor = NavyCard)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (notStarted) "Starts in" else if (f.status == "paused") "Paused" else "Elapsed", color = Muted)
                        Text(fmtDuration(if (notStarted) f.start - now else el), style = MaterialTheme.typography.headlineMedium, color = WarmWhite)
                        Small(if (reached) "Planned time reached" else "Ends ${fmtDate(f.plannedEnd + f.pausedTotal)}")
                    }
                }
            }
        }
        if (reached) item { WarningBox("You've reached your planned time. Well done – end the fast now and break it gently. There's no reward for going longer.", Ok) }
        if (concerning) item { WarningBox("You've recorded dizziness or weakness. Please stop the fast, drink water and eat something light. Seek medical help if symptoms are severe.", Danger) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                if (!notStarted) OutlinedButton(onClick = {
                    if (f.status == "paused") Store.replaceFast(f.copy(status = "active", pausedTotal = f.pausedTotal + (System.currentTimeMillis() - (f.pausedAt ?: System.currentTimeMillis())), pausedAt = null))
                    else Store.replaceFast(f.copy(status = "paused", pausedAt = System.currentTimeMillis()))
                }, modifier = Modifier.weight(1f)) { Text(if (f.status == "paused") "Resume" else "Pause") }
                Button(onClick = {
                    Store.replaceFast(f.copy(status = "completed", end = System.currentTimeMillis(), notes = f.notes))
                    Store.reminders.firstOrNull { it.id == "fastend" }?.let { Store.deleteReminder(it) }
                    Store.log("fast", f.title, minutes = (el / 60000).toInt())
                    Bell.ring(ctx, long = true)
                    Nav.replace("breaking")
                }, modifier = Modifier.weight(1f)) { Text("End fast") }
            }
        }
        item {
            Button(onClick = { showStop = true }, colors = ButtonDefaults.buttonColors(containerColor = Danger), modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Warning, null); Spacer(Modifier.width(8.dp)); Text("I feel unwell – stop now")
            }
        }
        item {
            Section("How do you feel?") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    feelingsList.forEach { fe ->
                        FilterChip(selected = fe in f.feelings, onClick = {
                            Store.replaceFast(f.copy(feelings = if (fe in f.feelings) f.feelings - fe else f.feelings + fe))
                        }, label = { Text(fe) })
                    }
                }
            }
        }
        if (p != null) {
            item { Section("Today's reading") { val r = p.readings[dayIdx % p.readings.size]; VerseBlock(r, onOpen = ::openRef, maxChars = 700) } }
            item { Section("Prayer points") { Bullets(p.prayerPoints) } }
            item { Section("Reflection") { Small(p.reflections[dayIdx % p.reflections.size], WarmWhite) } }
            item { Section("Hydration") { Small(p.hydration, WarmWhite); TextButton(onClick = { Store.log("water", "Glass of water", amount = 1) }) { Text("+1 glass (${Store.todayCount("water")} today)") } } }
        }
        item {
            Section("Notes") {
                if (f.notes.isNotBlank()) Small(f.notes, WarmWhite)
                OutlinedTextField(note, { note = it }, label = { Text("Add a note") }, modifier = Modifier.fillMaxWidth())
                TextButton(onClick = { if (note.isNotBlank()) { Store.replaceFast(f.copy(notes = (f.notes + "\n" + fmtDate(System.currentTimeMillis(), "HH:mm") + " – " + note).trim())); note = "" } }) { Text("Save note") }
            }
        }
        item {
            TextButton(onClick = {
                Store.replaceFast(f.copy(status = "stopped", end = System.currentTimeMillis(), stopReason = "Cancelled"))
                Store.reminders.firstOrNull { it.id == "fastend" }?.let { Store.deleteReminder(it) }
                Nav.replace("fasting")
            }) { Text("Cancel this fast", color = Muted) }
        }
    }
    if (showStop) AlertDialog(
        onDismissRequest = { showStop = false },
        title = { Text("Stop and take care") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Stopping a fast when your body needs it honours God – you have not failed.")
                Text("• Sit or lie down. Sip water.\n• Eat something light (fruit, soup, a few crackers).\n• If you have diabetes, follow your hypo plan.")
                Text("Call 999 for chest pain, fainting, confusion or severe breathlessness. For other concerns call NHS 111.", color = Danger)
            }
        },
        confirmButton = {
            Button(onClick = {
                Store.replaceFast(f.copy(status = "stopped", end = System.currentTimeMillis(), stopReason = "Felt unwell"))
                Store.reminders.firstOrNull { it.id == "fastend" }?.let { Store.deleteReminder(it) }
                showStop = false; Nav.replace("breaking")
            }) { Text("Stop the fast") }
        },
        dismissButton = { TextButton(onClick = { showStop = false }) { Text("Back") } }
    )
}

@Composable
fun FastHistory() {
    val list = Store.fasts.filter { it.status != "active" && it.status != "paused" }
    Screen {
        item { SectionTitle("Fasting history", "${list.count { it.status == "completed" }} completed") }
        if (list.isEmpty()) item { Small("No fasts recorded yet.") }
        items(list.size) { i ->
            val f = list[i]
            GlassCard {
                Column {
                    Text(f.title, style = MaterialTheme.typography.titleMedium)
                    Small("${fmtDate(f.start)} · ${fmtDuration(f.elapsed(f.end ?: f.start))} · ${f.status}${if (f.stopReason.isNotBlank()) " (${f.stopReason})" else ""}")
                    if (f.feelings.isNotEmpty()) Small("Felt: " + f.feelings.joinToString(), WarmWhite)
                    if (f.notes.isNotBlank()) Small(f.notes, WarmWhite)
                }
            }
        }
    }
}

@Composable
fun FastCalendar() {
    var offset by remember { mutableStateOf(0) }
    var view by remember { mutableStateOf("Month") }
    val cal = Calendar.getInstance().apply { add(Calendar.MONTH, offset); set(Calendar.DAY_OF_MONTH, 1) }
    val monthStart = cal.timeInMillis.let { Calendar.getInstance().apply { timeInMillis = it; set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis }
    val days = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDow = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
    fun fastOn(dayStart: Long) = Store.fasts.any { it.start < dayStart + DAY && (it.end ?: it.plannedEnd) > dayStart }
    fun groupOn(dayStart: Long) = Store.groups.flatMap { it.programmes }.any { it.startDate < dayStart + DAY && it.startDate + it.days * DAY > dayStart }
    Screen {
        item { Chips(listOf("Week", "Month", "Year"), view, { view = it }) }
        if (view == "Month") {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { offset-- }) { Icon(Icons.Filled.ChevronLeft, null, tint = Gold) }
                    Text(fmtDate(monthStart, "MMMM yyyy"), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    IconButton(onClick = { offset++ }) { Icon(Icons.Filled.ChevronRight, null, tint = Gold) }
                }
            }
            item {
                GlassCard {
                    Column {
                        Row { listOf("M", "T", "W", "T", "F", "S", "S").forEach { Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, color = Muted) } }
                        val cells = firstDow + days
                        for (row in 0 until (cells + 6) / 7) {
                            Row {
                                for (col in 0 until 7) {
                                    val idx = row * 7 + col - firstDow
                                    Box(Modifier.weight(1f).aspectRatio(1f).padding(2.dp), contentAlignment = Alignment.Center) {
                                        if (idx in 0 until days) {
                                            val ds = monthStart + idx * DAY
                                            val f = fastOn(ds); val g = groupOn(ds)
                                            Box(Modifier.fillMaxSize().clip(CircleShape).background(if (f) Gold.copy(alpha = .8f) else if (g) Violet.copy(alpha = .6f) else Color.Transparent), contentAlignment = Alignment.Center) {
                                                Text("${idx + 1}", color = if (f) NavyDeep else WarmWhite)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row { Small("● Your fasts", Gold); Spacer(Modifier.width(12.dp)); Small("● Church programmes", Violet) }
                    }
                }
            }
        }
        if (view == "Week") {
            val wk = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis
            items(7) { i ->
                val ds = wk + i * DAY
                val fs = Store.fasts.filter { it.start < ds + DAY && (it.end ?: it.plannedEnd) > ds }
                GlassCard { Column { Text(fmtDate(ds, "EEEE d MMM"), style = MaterialTheme.typography.titleMedium); if (fs.isEmpty()) Small("—") else fs.forEach { Small(it.title, Gold) } } }
            }
        }
        if (view == "Year") {
            val y = Calendar.getInstance().get(Calendar.YEAR)
            items(12) { m ->
                val c = Calendar.getInstance().apply { set(y, m, 1, 0, 0, 0); set(Calendar.MILLISECOND, 0) }
                val s = c.timeInMillis; c.add(Calendar.MONTH, 1); val e = c.timeInMillis
                val n = Store.fasts.count { it.start in s until e }
                val g = Store.groups.flatMap { it.programmes }.filter { it.startDate in s until e }
                GlassCard { Column { Text(fmtDate(s, "MMMM"), style = MaterialTheme.typography.titleMedium); Small("$n personal fasts · ${g.size} church programmes · theme: ${com.bernportal.dimension.content.MeditationLib.monthlyThemes[m].substringAfter("– ")}") } }
            }
        }
        item { Small("Plan a custom programme by opening any fast and choosing a later start time, or create church programmes in Community. Use Reminders for 3-hourly watches.") }
        item { OutlinedButton(onClick = { Nav.go("reminders") }, modifier = Modifier.fillMaxWidth()) { Text("Set reminders") } }
    }
}

@Composable
fun SafetyScreen() {
    Screen {
        item { Text("Health & safety", style = MaterialTheme.typography.headlineMedium, color = GoldLight) }
        item { WarningBox(com.bernportal.dimension.content.Guides.disclaimer) }
        item {
            Section("Stop fasting and seek help if you have") { Bullets(FastingLib.warningSymptoms) }
        }
        item { WarningBox("Emergency (UK): call 999 for chest pain, fainting, confusion, severe breathlessness or collapse. NHS 111 for urgent advice. Ghana: 112 / 193 (ambulance).", Danger) }
        item {
            Section("Food-restriction fasting may be unsuitable for") {
                Bullets(listOf("Children and teenagers", "Pregnant or breastfeeding people", "People with diabetes or blood-sugar concerns", "People with an eating disorder or history of disordered eating",
                    "People who are underweight or malnourished", "People with certain chronic conditions", "People taking medicine that needs food or regular dosing", "People recovering from illness or surgery"))
                Small("If any apply, speak to a healthcare professional first – or choose a non-food fast.", WarmWhite)
            }
        }
        item { Section("Nutrition safety") { Bullets(listOf("No crash diets or starvation plans", "No extreme calorie restriction", "No unverified supplements", "No promised weight-loss results")) } }
        item { Section("Fitness safety") { Bullets(com.bernportal.dimension.content.FitnessLib.fastingGuidance) } }
        item { Section("About Angel Mode") { Para("Angel Mode is optional and only for healthy, experienced adults. It unlocks round-the-clock prayer watches and water fasts up to 72 hours. It never allows fasting without water, never removes the stop button, and is disabled if your safety check flags a concern.") } }
        item { Section("Your safety check") {
            Small(if (screeningValid()) "Completed ${fmtDate(Store.settings.screeningDate, "d MMM yyyy")}" else "Not completed in the last 90 days", WarmWhite)
            OutlinedButton(onClick = { Nav.go("screening", "") }) { Text("Retake safety check") }
        } }
    }
}

@Composable
fun BreakingFastScreen() {
    Screen {
        item { Text("Breaking a fast safely", style = MaterialTheme.typography.headlineMedium, color = GoldLight) }
        item { Section("Step by step") { Bullets(FastingLib.breakingFast) } }
        item { Section("Close in prayer") { VerseBlock("Psalm 103:1-5", onOpen = ::openRef) } }
        item { Button(onClick = { Nav.go("journalentry", "new:fasting") }, modifier = Modifier.fillMaxWidth()) { Text("Write a reflection") } }
        item { OutlinedButton(onClick = { Nav.tab("fasting") }, modifier = Modifier.fillMaxWidth()) { Text("Back to Fasting") } }
    }
}
