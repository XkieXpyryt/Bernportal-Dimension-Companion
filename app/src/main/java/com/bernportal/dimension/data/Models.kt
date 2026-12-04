package com.bernportal.dimension.data

import org.json.JSONArray
import org.json.JSONObject

fun newId(): String = java.util.UUID.randomUUID().toString().take(12)

fun JSONArray.strings(): List<String> = (0 until length()).map { getString(it) }
fun List<String>.toJsonArray(): JSONArray = JSONArray().also { a -> forEach { a.put(it) } }
inline fun <T> JSONArray?.objs(f: (JSONObject) -> T): List<T> =
    if (this == null) emptyList() else (0 until length()).map { f(getJSONObject(it)) }

fun JSONObject.optLongOrNull(k: String): Long? = if (has(k) && !isNull(k)) getLong(k) else null

/** One fasting or discipline session. Status: active, paused, completed, stopped. */
data class FastSession(
    val id: String = newId(),
    val programmeId: String,
    val title: String,
    val kind: String,              // food, nonfood
    val start: Long,
    val plannedEnd: Long,
    val end: Long? = null,
    val status: String = "active",
    val pausedAt: Long? = null,
    val pausedTotal: Long = 0,
    val permitted: String = "",
    val notes: String = "",
    val feelings: List<String> = emptyList(),
    val stopReason: String = "",
) {
    fun elapsed(now: Long): Long {
        val until = end ?: pausedAt ?: now
        return (until - start - pausedTotal).coerceAtLeast(0)
    }
    fun json() = JSONObject().apply {
        put("id", id); put("programmeId", programmeId); put("title", title); put("kind", kind)
        put("start", start); put("plannedEnd", plannedEnd); put("end", end ?: JSONObject.NULL)
        put("status", status); put("pausedAt", pausedAt ?: JSONObject.NULL); put("pausedTotal", pausedTotal)
        put("permitted", permitted); put("notes", notes); put("feelings", feelings.toJsonArray()); put("stopReason", stopReason)
    }
    companion object {
        fun from(o: JSONObject) = FastSession(
            o.getString("id"), o.getString("programmeId"), o.getString("title"), o.optString("kind", "food"),
            o.getLong("start"), o.getLong("plannedEnd"), o.optLongOrNull("end"), o.optString("status", "completed"),
            o.optLongOrNull("pausedAt"), o.optLong("pausedTotal", 0), o.optString("permitted"), o.optString("notes"),
            o.optJSONArray("feelings")?.strings() ?: emptyList(), o.optString("stopReason")
        )
    }
}

data class Note(val date: Long, val text: String) {
    fun json() = JSONObject().put("date", date).put("text", text)
    companion object { fun from(o: JSONObject) = Note(o.getLong("date"), o.getString("text")) }
}

/** Status: ongoing, answered, partly answered, closed — always set by the user, never by the app. */
data class PrayerRequest(
    val id: String = newId(),
    val title: String,
    val details: String,
    val created: Long = System.currentTimeMillis(),
    val status: String = "ongoing",
    val shared: Boolean = false,
    val reflections: List<Note> = emptyList(),
    val testimony: String = "",
) {
    fun json() = JSONObject().apply {
        put("id", id); put("title", title); put("details", details); put("created", created); put("status", status)
        put("shared", shared); put("testimony", testimony)
        put("reflections", JSONArray().also { a -> reflections.forEach { a.put(it.json()) } })
    }
    companion object {
        fun from(o: JSONObject) = PrayerRequest(
            o.getString("id"), o.getString("title"), o.optString("details"), o.optLong("created"), o.optString("status", "ongoing"),
            o.optBoolean("shared"), o.optJSONArray("reflections").objs { Note.from(it) }, o.optString("testimony")
        )
    }
}

/** type: reflection, gratitude, dream, testimony, meditation, fasting */
data class JournalEntry(
    val id: String = newId(),
    val date: Long = System.currentTimeMillis(),
    val type: String,
    val title: String,
    val text: String,
    val mood: String = "",
    val hidden: Boolean = false,
) {
    fun json() = JSONObject().put("id", id).put("date", date).put("type", type).put("title", title).put("text", text).put("mood", mood).put("hidden", hidden)
    companion object {
        fun from(o: JSONObject) = JournalEntry(o.getString("id"), o.getLong("date"), o.getString("type"), o.optString("title"), o.optString("text"), o.optString("mood"), o.optBoolean("hidden"))
    }
}

/** type: prayer, meditation, workout, bible, sound, fast, water, walk */
data class Activity(val id: String = newId(), val date: Long = System.currentTimeMillis(), val type: String, val title: String, val minutes: Int = 0, val amount: Int = 0) {
    fun json() = JSONObject().put("id", id).put("date", date).put("type", type).put("title", title).put("minutes", minutes).put("amount", amount)
    companion object {
        fun from(o: JSONObject) = Activity(o.getString("id"), o.getLong("date"), o.getString("type"), o.optString("title"), o.optInt("minutes"), o.optInt("amount"))
    }
}

/**
 * A reminder. If intervalHours > 0 it fires every intervalHours starting at hour:minute
 * (e.g. 3 = the 00,03,06,…,21 prayer watches). days: bitmask Mon=1..Sun=64, 0 = every day.
 * oneShotAt > 0 makes it a single alarm (e.g. fast end).
 */
data class Reminder(
    val id: String = newId(),
    val title: String,
    val message: String,
    val hour: Int = 6,
    val minute: Int = 0,
    val intervalHours: Int = 0,
    val days: Int = 0,
    val enabled: Boolean = true,
    val category: String = "general",
    val oneShotAt: Long = 0,
    val vibrate: Boolean = true,
    val sound: Boolean = true,
) {
    fun json() = JSONObject().put("id", id).put("title", title).put("message", message).put("hour", hour).put("minute", minute)
        .put("intervalHours", intervalHours).put("days", days).put("enabled", enabled).put("category", category)
        .put("oneShotAt", oneShotAt).put("vibrate", vibrate).put("sound", sound)
    companion object {
        fun from(o: JSONObject) = Reminder(
            o.getString("id"), o.getString("title"), o.optString("message"), o.optInt("hour"), o.optInt("minute"), o.optInt("intervalHours"),
            o.optInt("days"), o.optBoolean("enabled", true), o.optString("category", "general"), o.optLong("oneShotAt"),
            o.optBoolean("vibrate", true), o.optBoolean("sound", true)
        )
    }
}

data class VerseMark(val key: String, val color: Int = 0, val note: String = "", val bookmarked: Boolean = false, val date: Long = System.currentTimeMillis()) {
    fun json() = JSONObject().put("key", key).put("color", color).put("note", note).put("bookmarked", bookmarked).put("date", date)
    companion object { fun from(o: JSONObject) = VerseMark(o.getString("key"), o.optInt("color"), o.optString("note"), o.optBoolean("bookmarked"), o.optLong("date")) }
}

data class ShopItem(val id: String = newId(), val text: String, val done: Boolean = false) {
    fun json() = JSONObject().put("id", id).put("text", text).put("done", done)
    companion object { fun from(o: JSONObject) = ShopItem(o.getString("id"), o.getString("text"), o.optBoolean("done")) }
}

data class Measure(val date: Long, val weightKg: Double = 0.0, val waistCm: Double = 0.0) {
    fun json() = JSONObject().put("date", date).put("weightKg", weightKg).put("waistCm", waistCm)
    companion object { fun from(o: JSONObject) = Measure(o.getLong("date"), o.optDouble("weightKg", 0.0), o.optDouble("waistCm", 0.0)) }
}

data class GroupProgramme(val id: String = newId(), val title: String, val startDate: Long, val days: Int, val theme: String, val programmeId: String) {
    fun json() = JSONObject().put("id", id).put("title", title).put("startDate", startDate).put("days", days).put("theme", theme).put("programmeId", programmeId)
    companion object { fun from(o: JSONObject) = GroupProgramme(o.getString("id"), o.getString("title"), o.getLong("startDate"), o.optInt("days", 1), o.optString("theme"), o.optString("programmeId")) }
}

/** Church / prayer group kept on this device; shared with members as a text code. */
data class ChurchGroup(
    val id: String = newId(),
    val name: String,
    val description: String,
    val isAdmin: Boolean = true,
    val programmes: List<GroupProgramme> = emptyList(),
    val announcements: List<Note> = emptyList(),
    val sharedRequests: List<Note> = emptyList(),
) {
    fun json() = JSONObject().apply {
        put("id", id); put("name", name); put("description", description); put("isAdmin", isAdmin)
        put("programmes", JSONArray().also { a -> programmes.forEach { a.put(it.json()) } })
        put("announcements", JSONArray().also { a -> announcements.forEach { a.put(it.json()) } })
        put("sharedRequests", JSONArray().also { a -> sharedRequests.forEach { a.put(it.json()) } })
    }
    companion object {
        fun from(o: JSONObject) = ChurchGroup(
            o.getString("id"), o.getString("name"), o.optString("description"), o.optBoolean("isAdmin", true),
            o.optJSONArray("programmes").objs { GroupProgramme.from(it) }, o.optJSONArray("announcements").objs { Note.from(it) },
            o.optJSONArray("sharedRequests").objs { Note.from(it) }
        )
    }
}

data class Settings(
    val name: String = "",
    val onboarded: Boolean = false,
    val reduceMotion: Boolean = false,
    val textScale: Float = 1f,
    val angelMode: Boolean = false,
    val angelAcknowledged: Long = 0,
    val screeningDate: Long = 0,
    val screeningFlags: List<String> = emptyList(),
    val quietStart: Int = 22,
    val quietEnd: Int = 6,
    val quietEnabled: Boolean = false,
    val notificationsPaused: Boolean = false,
    val hiddenCards: List<String> = emptyList(),
    val appLock: Boolean = false,
    val diet: String = "balanced",
    val fitnessLevel: String = "beginner",
    val waterGoal: Int = 8,
    val journeyStart: Long = 0,
    val narrationRate: Float = 1f,
    val hideSensitive: Boolean = false,
) {
    fun json() = JSONObject().apply {
        put("name", name); put("onboarded", onboarded); put("reduceMotion", reduceMotion); put("textScale", textScale.toDouble())
        put("angelMode", angelMode); put("angelAcknowledged", angelAcknowledged); put("screeningDate", screeningDate)
        put("screeningFlags", screeningFlags.toJsonArray()); put("quietStart", quietStart); put("quietEnd", quietEnd)
        put("quietEnabled", quietEnabled); put("notificationsPaused", notificationsPaused); put("hiddenCards", hiddenCards.toJsonArray())
        put("appLock", appLock); put("diet", diet); put("fitnessLevel", fitnessLevel); put("waterGoal", waterGoal)
        put("journeyStart", journeyStart); put("narrationRate", narrationRate.toDouble()); put("hideSensitive", hideSensitive)
    }
    companion object {
        fun from(o: JSONObject) = Settings(
            o.optString("name"), o.optBoolean("onboarded"), o.optBoolean("reduceMotion"), o.optDouble("textScale", 1.0).toFloat(),
            o.optBoolean("angelMode"), o.optLong("angelAcknowledged"), o.optLong("screeningDate"),
            o.optJSONArray("screeningFlags")?.strings() ?: emptyList(), o.optInt("quietStart", 22), o.optInt("quietEnd", 6),
            o.optBoolean("quietEnabled"), o.optBoolean("notificationsPaused"), o.optJSONArray("hiddenCards")?.strings() ?: emptyList(),
            o.optBoolean("appLock"), o.optString("diet", "balanced"), o.optString("fitnessLevel", "beginner"), o.optInt("waterGoal", 8),
            o.optLong("journeyStart"), o.optDouble("narrationRate", 1.0).toFloat(), o.optBoolean("hideSensitive")
        )
    }
}
