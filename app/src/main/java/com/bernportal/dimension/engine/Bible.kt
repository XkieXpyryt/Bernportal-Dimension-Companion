package com.bernportal.dimension.engine

import android.content.Context
import java.util.Calendar

data class Verse(val book: Int, val chapter: Int, val verse: Int, val text: String) {
    val key get() = "$book:$chapter:$verse"
    val ref get() = "${Bible.books[book]} $chapter:$verse"
}

/** King James Version (public domain), bundled in full for offline use. */
object Bible {
    const val TRANSLATION = "KJV"
    val books = listOf(
        "Genesis", "Exodus", "Leviticus", "Numbers", "Deuteronomy", "Joshua", "Judges", "Ruth", "1 Samuel", "2 Samuel",
        "1 Kings", "2 Kings", "1 Chronicles", "2 Chronicles", "Ezra", "Nehemiah", "Esther", "Job", "Psalms", "Proverbs",
        "Ecclesiastes", "Song of Solomon", "Isaiah", "Jeremiah", "Lamentations", "Ezekiel", "Daniel", "Hosea", "Joel", "Amos",
        "Obadiah", "Jonah", "Micah", "Nahum", "Habakkuk", "Zephaniah", "Haggai", "Zechariah", "Malachi", "Matthew",
        "Mark", "Luke", "John", "Acts", "Romans", "1 Corinthians", "2 Corinthians", "Galatians", "Ephesians", "Philippians",
        "Colossians", "1 Thessalonians", "2 Thessalonians", "1 Timothy", "2 Timothy", "Titus", "Philemon", "Hebrews", "James", "1 Peter",
        "2 Peter", "1 John", "2 John", "3 John", "Jude", "Revelation"
    )

    @Volatile private var verses: List<Verse> = emptyList()
    private var chapterIndex: Map<Long, IntRange> = emptyMap()
    private var chapterCounts: IntArray = IntArray(66)

    val loaded get() = verses.isNotEmpty()

    @Synchronized
    fun load(ctx: Context) {
        if (verses.isNotEmpty()) return
        val list = ArrayList<Verse>(31200)
        ctx.assets.open("kjv.tsv").bufferedReader().useLines { lines ->
            lines.forEach { line ->
                val p = line.split('\t', limit = 4)
                if (p.size == 4) list.add(Verse(p[0].toInt(), p[1].toInt(), p[2].toInt(), p[3]))
            }
        }
        val idx = HashMap<Long, IntRange>()
        var i = 0
        while (i < list.size) {
            val b = list[i].book; val c = list[i].chapter
            var j = i
            while (j < list.size && list[j].book == b && list[j].chapter == c) j++
            idx[b * 1000L + c] = i until j
            if (c > chapterCounts[b]) chapterCounts[b] = c
            i = j
        }
        chapterIndex = idx
        verses = list
    }

    fun chapters(book: Int) = chapterCounts[book]
    fun chapter(book: Int, ch: Int): List<Verse> = chapterIndex[book * 1000L + ch]?.let { verses.subList(it.first, it.last + 1) } ?: emptyList()
    val totalChapters get() = chapterCounts.sum()

    fun search(q: String, limit: Int = 300): List<Verse> {
        val t = q.trim()
        if (t.length < 2) return emptyList()
        parse(t)?.let { r -> val v = passage(r); if (v.isNotEmpty()) return v }
        val words = t.lowercase().split(Regex("\\s+")).filter { it.isNotBlank() }
        return verses.asSequence().filter { v -> val l = v.text.lowercase(); words.all { l.contains(it) } }.take(limit).toList()
    }

    data class Ref(val book: Int, val chapter: Int, val from: Int = 0, val to: Int = 0)

    private val aliases: Map<String, Int> by lazy {
        val m = HashMap<String, Int>()
        books.forEachIndexed { i, n -> m[n.lowercase()] = i; m[n.lowercase().replace(" ", "")] = i }
        m["psalm"] = 18; m["song of songs"] = 21; m["songs"] = 21; m["revelations"] = 65
        m
    }

    /** Parses e.g. "Psalm 23", "Isaiah 58:6", "Matthew 6:16-18", "1 John 4:7-8". */
    fun parse(s: String): Ref? {
        val m = Regex("^\\s*([1-3]?\\s?[A-Za-z][A-Za-z ]*?)\\s+(\\d+)(?::(\\d+)(?:\\s*[-–]\\s*(\\d+))?)?\\s*$").find(s) ?: return null
        val name = m.groupValues[1].trim().lowercase()
        val b = aliases[name] ?: aliases[name.replace(" ", "")] ?: books.indexOfFirst { it.lowercase().startsWith(name) }.takeIf { it >= 0 } ?: return null
        val ch = m.groupValues[2].toInt()
        val from = m.groupValues[3].toIntOrNull() ?: 0
        val to = m.groupValues[4].toIntOrNull() ?: from
        return Ref(b, ch, from, to)
    }

    fun passage(r: Ref): List<Verse> {
        val c = chapter(r.book, r.chapter)
        return if (r.from == 0) c else c.filter { it.verse in r.from..maxOf(r.from, r.to) }
    }

    /** Exact KJV text for a reference; empty if not found (never invented). */
    fun text(ref: String): String = parse(ref)?.let { r -> passage(r).joinToString(" ") { if (r.from != 0 && r.from == r.to) it.text else "${it.verse} ${it.text}" } } ?: ""

    fun dayOfYear(): Int = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
}
