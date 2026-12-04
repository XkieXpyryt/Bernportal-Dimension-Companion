package com.bernportal.dimension.data

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.bernportal.dimension.engine.Reminders
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Calendar

/**
 * Offline-first store. Everything lives in one private JSON file on the device
 * (app-private storage, not readable by other apps). Backups are exported by the user
 * to a location they choose (device storage or Google Drive via the system file picker).
 */
object Store {
    private lateinit var app: Context
    private val file get() = File(app.filesDir, "bdc_data.json")

    var settings by mutableStateOf(Settings())
    val fasts = mutableStateListOf<FastSession>()
    val requests = mutableStateListOf<PrayerRequest>()
    val journal = mutableStateListOf<JournalEntry>()
    val activity = mutableStateListOf<Activity>()
    val reminders = mutableStateListOf<Reminder>()
    val marks = mutableStateMapOf<String, VerseMark>()
    val favourites = mutableStateListOf<String>()
    val chaptersRead = mutableStateListOf<String>()
    val mealPlan = mutableStateMapOf<String, String>()
    val shopping = mutableStateListOf<ShopItem>()
    val measures = mutableStateListOf<Measure>()
    val groups = mutableStateListOf<ChurchGroup>()
    val journeyDone = mutableStateListOf<Int>()
    var lastBibleRef by mutableStateOf("42:1")

    fun init(ctx: Context) {
        app = ctx.applicationContext
        if (file.exists()) runCatching { load(JSONObject(file.readText())) }
        if (reminders.isEmpty()) seedReminders()
    }

    private fun load(o: JSONObject) {
        settings = o.optJSONObject("settings")?.let { Settings.from(it) } ?: Settings()
        fasts.clear(); fasts.addAll(o.optJSONArray("fasts").objs { FastSession.from(it) })
        requests.clear(); requests.addAll(o.optJSONArray("requests").objs { PrayerRequest.from(it) })
        journal.clear(); journal.addAll(o.optJSONArray("journal").objs { JournalEntry.from(it) })
        activity.clear(); activity.addAll(o.optJSONArray("activity").objs { Activity.from(it) })
        reminders.clear(); reminders.addAll(o.optJSONArray("reminders").objs { Reminder.from(it) })
        marks.clear(); o.optJSONArray("marks").objs { VerseMark.from(it) }.forEach { marks[it.key] = it }
        favourites.clear(); favourites.addAll(o.optJSONArray("favourites")?.strings() ?: emptyList())
        chaptersRead.clear(); chaptersRead.addAll(o.optJSONArray("chaptersRead")?.strings() ?: emptyList())
        mealPlan.clear(); o.optJSONObject("mealPlan")?.let { mp -> mp.keys().forEach { k -> mealPlan[k] = mp.getString(k) } }
        shopping.clear(); shopping.addAll(o.optJSONArray("shopping").objs { ShopItem.from(it) })
        measures.clear(); measures.addAll(o.optJSONArray("measures").objs { Measure.from(it) })
        groups.clear(); groups.addAll(o.optJSONArray("groups").objs { ChurchGroup.from(it) })
        journeyDone.clear(); o.optJSONArray("journeyDone")?.let { a -> (0 until a.length()).forEach { journeyDone.add(a.getInt(it)) } }
        lastBibleRef = o.optString("lastBibleRef", "42:1")
    }

    fun toJson(): JSONObject = JSONObject().apply {
        put("version", 1)
        put("settings", settings.json())
        put("fasts", JSONArray().also { a -> fasts.forEach { a.put(it.json()) } })
        put("requests", JSONArray().also { a -> requests.forEach { a.put(it.json()) } })
        put("journal", JSONArray().also { a -> journal.forEach { a.put(it.json()) } })
        put("activity", JSONArray().also { a -> activity.forEach { a.put(it.json()) } })
        put("reminders", JSONArray().also { a -> reminders.forEach { a.put(it.json()) } })
        put("marks", JSONArray().also { a -> marks.values.forEach { a.put(it.json()) } })
        put("favourites", favourites.toList().toJsonArray())
        put("chaptersRead", chaptersRead.toList().toJsonArray())
        put("mealPlan", JSONObject().also { m -> mealPlan.forEach { (k, v) -> m.put(k, v) } })
        put("shopping", JSONArray().also { a -> shopping.forEach { a.put(it.json()) } })
        put("measures", JSONArray().also { a -> measures.forEach { a.put(it.json()) } })
        put("groups", JSONArray().also { a -> groups.forEach { a.put(it.json()) } })
        put("journeyDone", JSONArray().also { a -> journeyDone.forEach { a.put(it) } })
        put("lastBibleRef", lastBibleRef)
    }

    @Synchronized
    fun save() {
        val tmp = File(app.filesDir, "bdc_data.tmp")
        tmp.writeText(toJson().toString())
        tmp.renameTo(file)
    }

    // ---------- backup ----------
    fun exportTo(uri: Uri): Boolean = runCatching {
        app.contentResolver.openOutputStream(uri)?.use { it.write(toJson().toString(2).toByteArray()) }
        true
    }.getOrDefault(false)

    fun importFrom(uri: Uri): Boolean = runCatching {
        val txt = app.contentResolver.openInputStream(uri)?.use { it.readBytes().decodeToString() } ?: return false
        load(JSONObject(txt)); save(); Reminders.rescheduleAll(app); true
    }.getOrDefault(false)

    fun deleteEverything() {
        reminders.forEach { Reminders.cancel(app, it) }
        settings = Settings(); fasts.clear(); requests.clear(); journal.clear(); activity.clear(); reminders.clear()
        marks.clear(); favourites.clear(); chaptersRead.clear(); mealPlan.clear(); shopping.clear(); measures.clear()
        groups.clear(); journeyDone.clear()
        seedReminders(); save()
    }

    // ---------- helpers ----------
    fun updateSettings(f: (Settings) -> Settings) { settings = f(settings); save() }

    fun log(type: String, title: String, minutes: Int = 0, amount: Int = 0) {
        activity.add(0, Activity(type = type, title = title, minutes = minutes, amount = amount)); save()
    }

    fun toggleFav(id: String) { if (favourites.contains(id)) favourites.remove(id) else favourites.add(id); save() }

    val activeFast: FastSession? get() = fasts.firstOrNull { it.status == "active" || it.status == "paused" }

    fun replaceFast(f: FastSession) { val i = fasts.indexOfFirst { it.id == f.id }; if (i >= 0) fasts[i] = f else fasts.add(0, f); save() }
    fun replaceRequest(r: PrayerRequest) { val i = requests.indexOfFirst { it.id == r.id }; if (i >= 0) requests[i] = r else requests.add(0, r); save() }
    fun replaceJournal(j: JournalEntry) { val i = journal.indexOfFirst { it.id == j.id }; if (i >= 0) journal[i] = j else journal.add(0, j); save() }
    fun replaceGroup(g: ChurchGroup) { val i = groups.indexOfFirst { it.id == g.id }; if (i >= 0) groups[i] = g else groups.add(0, g); save() }

    fun upsertReminder(r: Reminder) {
        val i = reminders.indexOfFirst { it.id == r.id }
        if (i >= 0) reminders[i] = r else reminders.add(r)
        save(); Reminders.schedule(app, r)
    }
    fun deleteReminder(r: Reminder) { Reminders.cancel(app, r); reminders.removeAll { it.id == r.id }; save() }

    fun todayStart(): Long = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun todayCount(type: String): Int { val t = todayStart(); return activity.filter { it.type == type && it.date >= t }.sumOf { if (it.amount > 0) it.amount else 1 } }
    fun minutesSince(type: String, since: Long) = activity.filter { it.type == type && it.date >= since }.sumOf { it.minutes }
    fun countSince(type: String, since: Long) = activity.count { it.type == type && it.date >= since }

    private fun seedReminders() {
        reminders.addAll(
            listOf(
                Reminder(id = "morning", title = "Morning prayer", message = "Begin the day with God. Open today's verse and prayer.", hour = 6, minute = 0, category = "prayer"),
                Reminder(id = "evening", title = "Evening prayer", message = "Give thanks and review the day with God.", hour = 21, minute = 0, category = "prayer"),
                Reminder(id = "verse", title = "Verse of the day", message = "Today's Scripture is ready.", hour = 7, minute = 0, category = "bible"),
                Reminder(id = "water", title = "Hydration", message = "Time for a glass of water.", hour = 8, minute = 0, intervalHours = 2, category = "water", enabled = false),
                Reminder(id = "watch3", title = "Prayer watch", message = "A new prayer watch has begun. Pause and pray.", hour = 0, minute = 0, intervalHours = 3, category = "watch", enabled = false),
                Reminder(id = "workout", title = "Movement", message = "A short, gentle workout is waiting for you.", hour = 17, minute = 30, category = "fitness", enabled = false),
                Reminder(id = "meditation", title = "Bible meditation", message = "Take a few quiet minutes with Scripture.", hour = 12, minute = 30, category = "meditation", enabled = false),
            )
        )
    }
}
