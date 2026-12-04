@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.bernportal.dimension.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.bernportal.dimension.MainActivity
import com.bernportal.dimension.content.FastingLib
import com.bernportal.dimension.content.FitnessLib
import com.bernportal.dimension.content.MeditationLib
import com.bernportal.dimension.content.NutritionLib
import com.bernportal.dimension.content.PrayerLib
import com.bernportal.dimension.data.Store
import com.bernportal.dimension.data.VerseMark
import com.bernportal.dimension.engine.Bible
import com.bernportal.dimension.engine.Speaker
import com.bernportal.dimension.engine.Verse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

val highlightColors = listOf(Color.Transparent, Color(0x66E7B84A), Color(0x665AB8F0), Color(0x667B5CD6), Color(0x665BC489), Color(0x66E5675C))

@Composable
fun BibleHome() {
    var testament by remember { mutableStateOf("New") }
    var book by remember { mutableStateOf(-1) }
    var tab by remember { mutableStateOf("Books") }
    var loaded by remember { mutableStateOf(Bible.loaded) }
    LaunchedEffect(Unit) { while (!Bible.loaded) delay(150); loaded = true }
    if (!loaded) { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }; return }
    Screen {
        item {
            val parts = Store.lastBibleRef.split(":")
            val b = parts.getOrNull(0)?.toIntOrNull() ?: 42; val c = parts.getOrNull(1)?.toIntOrNull() ?: 1
            GlassCard(onClick = { Nav.go("chapter", "$b:$c:0") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Filled.MenuBook, Gold); Spacer(Modifier.width(12.dp))
                    Column { Text("Continue reading", style = MaterialTheme.typography.titleMedium); Small("${Bible.books[b]} $c · ${Store.chaptersRead.size} of ${Bible.totalChapters} chapters read") }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = { Nav.go("search") }, label = { Text("Search") }, leadingIcon = { Icon(Icons.Filled.Search, null) })
                AssistChip(onClick = { Nav.go("journey365") }, label = { Text("Reading plan") }, leadingIcon = { Icon(Icons.Filled.CalendarMonth, null) })
            }
        }
        item { Chips(listOf("Books", "Bookmarks", "Notes", "Memorise", "Study topics"), tab, { tab = it }) }
        when (tab) {
            "Books" -> {
                item { Chips(listOf("Old", "New"), testament, { testament = it; book = -1 }) { "$it Testament" } }
                val range = if (testament == "Old") 0..38 else 39..65
                if (book >= 0) item {
                    Section(Bible.books[book]) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            (1..Bible.chapters(book)).forEach { c ->
                                val read = Store.chaptersRead.contains("$book:$c")
                                Box(Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(if (read) Gold.copy(alpha = .7f) else NavyCard).clickable { Nav.go("chapter", "$book:$c:0") }, contentAlignment = Alignment.Center) {
                                    Text("$c", color = if (read) NavyDeep else WarmWhite)
                                }
                            }
                        }
                    }
                }
                item {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        range.forEach { b ->
                            FilterChip(selected = b == book, onClick = { book = if (book == b) -1 else b }, label = { Text(Bible.books[b]) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = NavyDeep))
                        }
                    }
                }
            }
            "Bookmarks", "Notes" -> {
                val marks = Store.marks.values.filter { if (tab == "Bookmarks") it.bookmarked || it.color > 0 else it.note.isNotBlank() }.sortedByDescending { it.date }
                if (marks.isEmpty()) item { Small("Tap any verse while reading to bookmark, highlight or add a note.") }
                items(marks.size) { i ->
                    val m = marks[i]
                    val p = m.key.split(":").map { it.toInt() }
                    val ref = "${Bible.books[p[0]]} ${p[1]}:${p[2]}"
                    GlassCard(onClick = { Nav.go("chapter", m.key) }) {
                        Column {
                            Text(ref, style = MaterialTheme.typography.titleMedium, color = Gold)
                            Small(Bible.text(ref), WarmWhite)
                            if (m.note.isNotBlank()) Small("Note: ${m.note}", GoldLight)
                        }
                    }
                }
            }
            "Memorise" -> {
                val month = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH)
                item { MemoriseCard(MeditationLib.monthlyMemory[month]) }
                item { Small("Other memory verses this year:") }
                items(12) { i -> TextButton(onClick = { openRef(MeditationLib.monthlyMemory[i]) }) { Text("${MeditationLib.monthlyThemes[i].substringBefore(" –")}: ${MeditationLib.monthlyMemory[i]}", color = Gold) } }
            }
            else -> {
                val topics = listOf("Faith" to "Hebrews 11", "Prayer" to "Matthew 6:5-15", "Fasting" to "Isaiah 58", "Love" to "1 Corinthians 13", "Holy Spirit" to "John 14:15-27",
                    "Spiritual armour" to "Ephesians 6:10-20", "Wisdom" to "Proverbs 2", "Healing" to "James 5:13-16", "Forgiveness" to "Matthew 18:21-35", "Provision" to "Matthew 6:25-34",
                    "Peace" to "Philippians 4:4-9", "Spiritual sight" to "Ephesians 1:15-23", "Dreams & visions" to "Daniel 2:17-23", "Stewardship" to "Luke 16:1-13", "Body as temple" to "1 Corinthians 6:12-20")
                items(topics.size) { i ->
                    val (t, r) = topics[i]
                    GlassCard(onClick = { openRef(r) }) { Row { Text(t, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f)); Small(r, Gold) } }
                }
            }
        }
    }
}

@Composable
private fun MemoriseCard(ref: String) {
    var level by remember { mutableStateOf(0) }
    val text = Bible.text(ref)
    val words = text.split(" ")
    val shown = words.mapIndexed { i, w -> if (level > 0 && (i + level) % (5 - level.coerceAtMost(4)) == 0) "_".repeat(w.length.coerceAtMost(8)) else w }.joinToString(" ")
    Section("Memory verse: $ref") {
        Text(if (level >= 4) "(Say it from memory)" else shown, style = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Serif))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { level = (level + 1).coerceAtMost(4) }) { Text("Hide more") }
            TextButton(onClick = { level = 0 }) { Text("Show all") }
            TextButton(onClick = { Speaker.speak("$ref. $text", Store.settings.narrationRate) }) { Text("Listen") }
        }
    }
}

@Composable
fun ChapterScreen(arg: String, act: MainActivity) {
    val p = arg.split(":").mapNotNull { it.toIntOrNull() }
    val book = p.getOrNull(0) ?: 42; val ch = p.getOrNull(1) ?: 1; val focus = p.getOrNull(2) ?: 0
    var verses by remember(book, ch) { mutableStateOf<List<Verse>>(emptyList()) }
    LaunchedEffect(book, ch) {
        while (!Bible.loaded) delay(150)
        verses = withContext(Dispatchers.Default) { Bible.chapter(book, ch) }
        Store.lastBibleRef = "$book:$ch"; Store.save()
    }
    var sel by remember { mutableStateOf<Verse?>(null) }
    val listState = rememberLazyListState()
    LaunchedEffect(verses) { if (focus > 1 && verses.isNotEmpty()) listState.scrollToItem((focus).coerceAtMost(verses.size)) }
    val read = Store.chaptersRead.contains("$book:$ch")
    androidx.compose.foundation.lazy.LazyColumn(state = listState, contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${Bible.books[book]} $ch", style = MaterialTheme.typography.headlineMedium, color = GoldLight, modifier = Modifier.weight(1f))
                IconButton(onClick = { if (Speaker.speaking) Speaker.stop() else Speaker.speak("${Bible.books[book]} chapter $ch. " + verses.joinToString(" ") { it.text }, Store.settings.narrationRate) }) {
                    Icon(if (Speaker.speaking) Icons.Filled.StopCircle else Icons.Filled.VolumeUp, "Listen", tint = Gold)
                }
            }
        }
        item { Small("King James Version (public domain) · tap a verse for options") }
        items(verses.size) { i ->
            val v = verses[i]
            val mark = Store.marks[v.key]
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(highlightColors[mark?.color ?: 0].let { if (v.verse == focus && it == Color.Transparent) Color(0x22FFFFFF) else it })
                .clickable { sel = v }.padding(6.dp)) {
                Text("${v.verse}", color = Gold, style = MaterialTheme.typography.labelLarge, modifier = Modifier.width(30.dp))
                Column(Modifier.weight(1f)) {
                    Text(v.text, style = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Serif))
                    if (mark?.note?.isNotBlank() == true) Small("✎ ${mark.note}", GoldLight)
                }
                if (mark?.bookmarked == true) Icon(Icons.Filled.Bookmark, null, tint = Gold, modifier = Modifier.size(18.dp))
            }
        }
        item {
            Column {
                Button(onClick = {
                    if (!read) { Store.chaptersRead.add("$book:$ch"); Store.log("bible", "${Bible.books[book]} $ch", minutes = 5) } else { Store.chaptersRead.remove("$book:$ch"); Store.save() }
                }, modifier = Modifier.fillMaxWidth()) { Text(if (read) "✓ Read – tap to undo" else "Mark chapter as read") }
                Row {
                    val prev = if (ch > 1) book to ch - 1 else if (book > 0) (book - 1) to Bible.chapters(book - 1) else null
                    val next = if (ch < Bible.chapters(book)) book to ch + 1 else if (book < 65) (book + 1) to 1 else null
                    if (prev != null) TextButton(onClick = { Nav.replace("chapter", "${prev.first}:${prev.second}:0") }) { Text("‹ ${Bible.books[prev.first]} ${prev.second}") }
                    Spacer(Modifier.weight(1f))
                    if (next != null) TextButton(onClick = { Nav.replace("chapter", "${next.first}:${next.second}:0") }) { Text("${Bible.books[next.first]} ${next.second} ›") }
                }
            }
        }
    }
    sel?.let { v -> VerseSheet(v, act) { sel = null } }
}

@Composable
private fun VerseSheet(v: Verse, act: MainActivity, close: () -> Unit) {
    val existing = Store.marks[v.key] ?: VerseMark(v.key)
    var note by remember(v) { mutableStateOf(existing.note) }
    var related by remember(v) { mutableStateOf<List<Verse>>(emptyList()) }
    val clip = androidx.compose.ui.platform.LocalClipboardManager.current
    fun put(m: VerseMark) { if (m.color == 0 && !m.bookmarked && m.note.isBlank()) Store.marks.remove(m.key) else Store.marks[m.key] = m; Store.save() }
    AlertDialog(
        onDismissRequest = close,
        title = { Text(v.ref) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(v.text, style = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Serif))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    highlightColors.forEachIndexed { i, c ->
                        Box(Modifier.size(30.dp).clip(RoundedCornerShape(15.dp)).background(if (i == 0) NavyCard else c).clickable { put(existing.copy(color = i, note = note)) }, contentAlignment = Alignment.Center) {
                            if (existing.color == i) Icon(Icons.Filled.Check, null, tint = WarmWhite, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                OutlinedTextField(note, { note = it }, label = { Text("Personal note") }, modifier = Modifier.fillMaxWidth())
                Row {
                    TextButton(onClick = { put(existing.copy(bookmarked = !existing.bookmarked, note = note)) }) { Text(if (existing.bookmarked) "Remove bookmark" else "Bookmark") }
                    TextButton(onClick = { act.share("\"${v.text}\" – ${v.ref} (KJV)") }) { Text("Share") }
                    TextButton(onClick = { clip.setText(androidx.compose.ui.text.AnnotatedString("\"${v.text}\" – ${v.ref} (KJV)")) }) { Text("Copy") }
                }
                TextButton(onClick = {
                    val key = v.text.split(Regex("[^A-Za-z]+")).filter { it.length > 5 }.sortedByDescending { it.length }.take(2)
                    related = key.flatMap { Bible.search(it, 6) }.filter { it.key != v.key }.distinctBy { it.key }.take(6)
                }) { Text("Find verses with similar words") }
                related.forEach { r -> Text("${r.ref}: ${r.text.take(90)}…", style = MaterialTheme.typography.bodyMedium, color = Muted, modifier = Modifier.clickable { close(); Nav.replace("chapter", "${r.book}:${r.chapter}:${r.verse}") }) }
            }
        },
        confirmButton = { TextButton(onClick = { put(existing.copy(note = note)); close() }) { Text("Save") } },
        dismissButton = { TextButton(onClick = close) { Text("Close") } }
    )
}

@Composable
fun SearchScreen() {
    var q by remember { mutableStateOf("") }
    var verses by remember { mutableStateOf<List<Verse>>(emptyList()) }
    LaunchedEffect(q) {
        delay(350)
        verses = if (q.length >= 3) withContext(Dispatchers.Default) { while (!Bible.loaded) delay(100); Bible.search(q, 100) } else emptyList()
    }
    val lq = q.lowercase()
    fun hit(s: String) = lq.length >= 2 && s.lowercase().contains(lq)
    val prayers = PrayerLib.all.filter { hit(it.title + it.whenHelpful + it.category) }
    val fasts = FastingLib.all.filter { hit(it.title + it.summary) }
    val meds = MeditationLib.all.filter { hit(it.title + it.intro) }
    val foods = NutritionLib.foods.filter { hit(it.name + it.ingredients.joinToString() + it.cuisine) }
    val exs = FitnessLib.exercises.filter { hit(it.name + it.muscles) }
    Screen {
        item { OutlinedTextField(q, { q = it }, label = { Text("Search Scripture, prayers, fasts, meals, exercises…") }, leadingIcon = { Icon(Icons.Filled.Search, null) }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
        item { Small("Tip: type a reference such as 'Psalm 23' or 'John 3:16', or words like 'peace' or 'strength'.") }
        fun group(title: String, labels: List<Pair<String, () -> Unit>>) {
            if (labels.isEmpty()) return
            item { SectionTitle(title) }
            items(labels.size.coerceAtMost(15)) { i -> GlassCard(onClick = labels[i].second) { Text(labels[i].first) } }
        }
        group("Prayers", prayers.map { it.title to { Nav.go("prayerdetail", it.id) } })
        group("Fasting", fasts.map { it.title to { Nav.go("fast", it.id) } })
        group("Meditation", meds.map { it.title to { Nav.go("med", it.id) } })
        group("Meals", foods.map { it.name to { Nav.go("food", it.id) } })
        group("Exercises", exs.map { it.name to { Nav.go("exercise", it.id) } })
        if (verses.isNotEmpty()) {
            item { SectionTitle("Scripture (KJV)", "${verses.size}${if (verses.size >= 100) "+" else ""} verses") }
            items(verses.size) { i ->
                val v = verses[i]
                GlassCard(onClick = { Nav.go("chapter", "${v.book}:${v.chapter}:${v.verse}") }) {
                    Column { Text(v.ref, color = Gold, style = MaterialTheme.typography.titleMedium); Small(v.text, WarmWhite) }
                }
            }
        }
    }
}
