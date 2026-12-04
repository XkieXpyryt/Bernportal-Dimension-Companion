@file:OptIn(ExperimentalMaterial3Api::class)

package com.bernportal.dimension.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bernportal.dimension.content.Exercise
import com.bernportal.dimension.content.FitnessLib
import com.bernportal.dimension.data.Measure
import com.bernportal.dimension.data.Store
import com.bernportal.dimension.engine.Bell
import kotlinx.coroutines.delay

private fun lvlNum(s: String) = when (s) { "advanced" -> 3; "intermediate" -> 2; else -> 1 }
private fun lvlName(n: Int) = when (n) { 3 -> "Advanced"; 2 -> "Intermediate"; else -> "Beginner" }

@Composable
fun FitnessHome() {
    var tab by remember { mutableStateOf("Workouts") }
    var place by remember { mutableStateOf("home") }
    val level = Store.settings.fitnessLevel
    val fasting = Store.activeFast?.kind == "food"
    Screen {
        item { Chips(listOf("Workouts", "Programmes", "Exercises", "Progress"), tab, { tab = it }) }
        if (fasting) item { WarningBox("You're on a food fast. Choose gentle movement – walking, stretching or mobility – and stop if you feel dizzy or weak.") }
        when (tab) {
            "Workouts" -> {
                item { Chips(listOf("home", "gym"), place, { place = it }) { it.replaceFirstChar { c -> c.uppercase() } } }
                item { Chips(listOf("beginner", "intermediate", "advanced"), level, { v -> Store.updateSettings { it.copy(fitnessLevel = v) } }) { it.replaceFirstChar { c -> c.uppercase() } } }
                val list = FitnessLib.workouts.filter { (it.place == place || it.place == "both") && it.level <= lvlNum(level) }
                items(list.size) { i ->
                    val w = list[i]
                    val tooHard = fasting && w.level >= 2
                    GlassCard(onClick = { Nav.go("workout", w.id) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(Icons.Filled.FitnessCenter, if (tooHard) Sunrise else Ok, 40); Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(w.title, style = MaterialTheme.typography.titleMedium)
                                Small("${lvlName(w.level)} · ${w.exercises.size} exercises${if (w.rounds > 1) " × ${w.rounds} rounds" else ""}")
                                if (tooHard) Small("Not recommended while fasting", Sunrise)
                            }
                        }
                    }
                }
                item { Small(FitnessLib.disclaimer) }
            }
            "Programmes" -> {
                items(FitnessLib.programmes.size) { i ->
                    val p = FitnessLib.programmes[i]
                    val done = Store.activity.count { it.type == "workout" && it.title.startsWith("${p.id}:") }
                    GlassCard(onClick = { Nav.go("programme", p.id) }) {
                        Column {
                            Text(p.title, style = MaterialTheme.typography.titleMedium); Small(p.description)
                            LinearProgressIndicator(progress = { done.toFloat() / p.days }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), color = Ok)
                            Small("$done of ${p.days} days")
                        }
                    }
                }
                item { Small("No programme promises specific weight-loss results. Progress depends on many factors including sleep, food, health and genetics.") }
            }
            "Exercises" -> {
                val list = FitnessLib.exercises
                items(list.size) { i ->
                    val e = list[i]
                    GlassCard(onClick = { Nav.go("exercise", e.id) }) {
                        Column { Text(e.name, style = MaterialTheme.typography.titleMedium); Small("${e.muscles} · ${lvlName(e.level)} · ${e.equipment}${if (e.lowImpact) " · low impact" else ""}") }
                    }
                }
            }
            else -> item { ProgressSection() }
        }
        item { Section("Fasting & exercise") { Bullets(FitnessLib.fastingGuidance) } }
    }
}

@Composable
private fun ProgressSection() {
    var w by remember { mutableStateOf("") }
    var waist by remember { mutableStateOf("") }
    var walk by remember { mutableStateOf("") }
    val weekAgo = System.currentTimeMillis() - 7 * 86_400_000L
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Section("Last 7 days") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Stat("Workouts", "${Store.countSince("workout", weekAgo)}")
                Stat("Minutes", "${Store.minutesSince("workout", weekAgo) + Store.minutesSince("walk", weekAgo)}")
                Stat("Walks", "${Store.countSince("walk", weekAgo)}")
            }
        }
        Section("Log a walk") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(walk, { walk = it.filter { c -> c.isDigit() }.take(3) }, label = { Text("Minutes") }, singleLine = true, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                Button(onClick = { walk.toIntOrNull()?.let { Store.log("walk", "Walk", minutes = it); walk = "" } }) { Text("Save") }
            }
        }
        Section("Weight & measurements (optional, private)") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(w, { w = it }, label = { Text("Weight kg") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(waist, { waist = it }, label = { Text("Waist cm") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            Button(onClick = {
                val kg = w.toDoubleOrNull() ?: 0.0; val cm = waist.toDoubleOrNull() ?: 0.0
                if (kg > 0 || cm > 0) { Store.measures.add(Measure(System.currentTimeMillis(), kg, cm)); Store.save(); w = ""; waist = "" }
            }) { Text("Save entry") }
            val pts = Store.measures.filter { it.weightKg > 0 }.takeLast(30)
            if (pts.size >= 2) {
                val mn = pts.minOf { it.weightKg }; val mx = pts.maxOf { it.weightKg }.let { if (it == mn) mn + 1 else it }
                Canvas(Modifier.fillMaxWidth().height(140.dp)) {
                    val stepX = size.width / (pts.size - 1)
                    for (i in 1 until pts.size) {
                        val y0 = size.height - ((pts[i - 1].weightKg - mn) / (mx - mn) * size.height).toFloat()
                        val y1 = size.height - ((pts[i].weightKg - mn) / (mx - mn) * size.height).toFloat()
                        drawLine(Gold, Offset((i - 1) * stepX, y0), Offset(i * stepX, y1), strokeWidth = 5f)
                    }
                }
                Small("Weight trend: ${"%.1f".format(pts.first().weightKg)} → ${"%.1f".format(pts.last().weightKg)} kg")
            }
            Store.measures.takeLast(5).reversed().forEach { Small("${fmtDate(it.date, "d MMM")}: ${if (it.weightKg > 0) "${it.weightKg} kg" else ""} ${if (it.waistCm > 0) "· waist ${it.waistCm} cm" else ""}", WarmWhite) }
        }
        Section("Health platforms") { Small("Connection to Google Health Connect is planned for a later version and will only happen with your permission.") }
    }
}

@Composable
fun WorkoutDetail(id: String) {
    val w = FitnessLib.workout(id) ?: return
    Screen {
        item { Text(w.title, style = MaterialTheme.typography.headlineMedium, color = GoldLight) }
        item { Para(w.description) }
        if (Store.activeFast?.kind == "food" && w.level >= 2) item { WarningBox("This workout is too intense for a fasting day. Try Mobility & stretching instead, or postpone.", Danger) }
        items(w.exercises.size) { i ->
            val e = FitnessLib.ex(w.exercises[i]) ?: return@items
            GlassCard(onClick = { Nav.go("exercise", e.id) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${i + 1}", style = MaterialTheme.typography.titleLarge, color = Gold, modifier = Modifier.width(32.dp))
                    Column(Modifier.weight(1f)) { Text(e.name, style = MaterialTheme.typography.titleMedium); Small("${e.dose} · rest ${e.rest}s") }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { Nav.go("workoutrun", w.id) }, modifier = Modifier.weight(1f)) { Text("Start workout") }
                OutlinedButton(onClick = { Nav.go("reminders") }, modifier = Modifier.weight(1f)) { Text("Postpone") }
            }
        }
        item { Small(FitnessLib.disclaimer) }
    }
}

@Composable
fun WorkoutPlayer(arg: String) {
    val parts = arg.split("|")
    val w = FitnessLib.workout(parts[0]) ?: return
    val progTag = parts.getOrNull(1)
    val ctx = LocalContext.current
    val seq = remember(w) { (1..w.rounds).flatMap { w.exercises.mapNotNull { FitnessLib.ex(it) } } }
    var idx by remember { mutableStateOf(0) }
    var resting by remember { mutableStateOf(false) }
    var left by remember { mutableStateOf(seq.firstOrNull()?.seconds ?: 0) }
    var running by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }
    var spent by remember { mutableStateOf(0) }
    var unwell by remember { mutableStateOf(false) }
    fun next() {
        if (!resting && seq[idx].rest > 0 && idx < seq.size - 1) { resting = true; left = seq[idx].rest }
        else if (idx < seq.size - 1) { resting = false; idx++; left = seq[idx].seconds }
        else { done = true; running = false }
        Bell.ring(ctx)
    }
    LaunchedEffect(running, idx, resting) {
        while (running && !done) {
            delay(1000); spent++
            if (left > 1) left-- else next()
        }
    }
    LaunchedEffect(done) {
        if (done && !unwell) { Bell.ring(ctx, long = true); Store.log("workout", if (progTag != null) "$progTag:${w.title}" else w.title, minutes = (spent / 60).coerceAtLeast(1)) }
    }
    val e: Exercise = seq[idx]
    Screen {
        item { Small("${w.title} · ${idx + 1} of ${seq.size}") }
        item {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (done) "Workout complete!" else if (resting) "Rest" else e.name, style = MaterialTheme.typography.headlineMedium, color = GoldLight, textAlign = TextAlign.Center)
                if (!done) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                        val tot = if (resting) e.rest else e.seconds
                        CircularProgressIndicator(progress = { left.toFloat() / tot.coerceAtLeast(1) }, modifier = Modifier.size(180.dp), strokeWidth = 10.dp, color = if (resting) Color0 else Ok, trackColor = NavyCard)
                        Text(fmtDuration(left * 1000L), style = MaterialTheme.typography.headlineMedium)
                    }
                    Small(if (resting) "Next: ${seq.getOrNull(idx + 1)?.name ?: ""}" else e.dose, WarmWhite)
                }
            }
        }
        if (!done && !resting) item { Section("How to") { e.steps.forEachIndexed { i, s -> Small("${i + 1}. $s", WarmWhite) }; Small("Easier: ${e.modification}", Gold) } }
        if (!done) item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { running = !running }, modifier = Modifier.weight(1f)) { Text(if (running) "Pause" else if (spent == 0) "Start" else "Resume") }
                OutlinedButton(onClick = { next() }, modifier = Modifier.weight(1f)) { Text("Skip") }
            }
        }
        if (!done) item {
            TextButton(onClick = { unwell = true; running = false; done = true }) { Text("I feel dizzy, faint or unwell – stop", color = Danger) }
        }
        if (done && unwell) item { WarningBox("Stop exercising for today. Sit down, drink water and eat something if you're fasting. Call 999 for chest pain or fainting.", Danger) }
        if (done && !unwell) item {
            Section("Well done") {
                Small("Logged ${(spent / 60).coerceAtLeast(1)} minutes to My Journey. Remember to cool down and drink water.", WarmWhite)
                VerseBlock("1 Corinthians 6:19-20", onOpen = ::openRef)
                Button(onClick = { Nav.back() }) { Text("Finish") }
            }
        }
    }
}

@Composable
fun ExerciseDetail(id: String) {
    val e = FitnessLib.ex(id) ?: return
    Screen {
        item { Text(e.name, style = MaterialTheme.typography.headlineMedium, color = GoldLight) }
        item { Small("${lvlName(e.level)} · ${e.kind} · ${if (e.place == "both") "home or gym" else e.place}${if (e.lowImpact) " · low impact" else ""}") }
        item {
            Section("Demonstration") {
                e.steps.forEachIndexed { i, s ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                        Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) { IconBadge(Icons.Filled.DirectionsRun, Gold, 32) }
                        Spacer(Modifier.width(10.dp)); Text("${i + 1}. $s")
                    }
                }
            }
        }
        item { Section("Muscles targeted") { Para(e.muscles) } }
        item { Section("Reps / duration") { Para(e.dose); Small("Rest ${e.rest} seconds between sets") } }
        item { Section("Equipment") { Para(e.equipment) } }
        item { Section("Safety") { Para(e.safety) } }
        item { Section("Easier modification / limited mobility") { Para(e.modification) } }
    }
}

@Composable
fun ProgrammeDetail(id: String) {
    val p = FitnessLib.programmes.firstOrNull { it.id == id } ?: return
    val level = Store.settings.fitnessLevel
    Screen {
        item { Text(p.title, style = MaterialTheme.typography.headlineMedium, color = GoldLight) }
        item { Para(p.description) }
        item { Small("Every 7th day is rest; every 4th day is mobility. Warm up and cool down every session.") }
        items(p.days) { i ->
            val day = i + 1
            val wid = FitnessLib.programmeDay(p, day, level)
            val done = Store.activity.any { it.type == "workout" && it.title.startsWith("${p.id}:") && it.title.contains("#$day ") }
            val w = FitnessLib.workout(wid)
            GlassCard(onClick = { if (w != null) Nav.go("workoutrun", "${w.id}|${p.id}:#$day ") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Day $day", style = MaterialTheme.typography.titleMedium, color = if (done) Ok else Gold, modifier = Modifier.width(72.dp))
                    Text(w?.title ?: "Rest day – a gentle walk is optional", modifier = Modifier.weight(1f))
                    if (done) Icon(Icons.Filled.CheckCircle, null, tint = Ok)
                }
            }
        }
    }
}
