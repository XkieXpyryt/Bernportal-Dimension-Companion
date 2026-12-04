package com.bernportal.dimension.engine

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.bernportal.dimension.MainActivity
import com.bernportal.dimension.R
import com.bernportal.dimension.data.Reminder
import com.bernportal.dimension.data.Store
import java.util.Calendar

object Reminders {
    const val CH_ALERT = "bdc_alert"
    const val CH_VIBRATE = "bdc_vibrate"
    const val CH_SILENT = "bdc_silent"
    const val CH_PLAYER = "bdc_player"

    fun createChannels(ctx: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CH_ALERT, "Reminders – sound & vibration", NotificationManager.IMPORTANCE_HIGH).apply {
            enableVibration(true); vibrationPattern = longArrayOf(0, 400, 200, 400)
        })
        nm.createNotificationChannel(NotificationChannel(CH_VIBRATE, "Reminders – vibration only", NotificationManager.IMPORTANCE_DEFAULT).apply {
            setSound(null, null); enableVibration(true); vibrationPattern = longArrayOf(0, 300, 150, 300)
        })
        nm.createNotificationChannel(NotificationChannel(CH_SILENT, "Reminders – silent", NotificationManager.IMPORTANCE_LOW).apply {
            setSound(null, null); enableVibration(false)
        })
        nm.createNotificationChannel(NotificationChannel(CH_PLAYER, "Sound player", NotificationManager.IMPORTANCE_LOW).apply {
            setSound(null, null); enableVibration(false)
        })
    }

    private fun pi(ctx: Context, r: Reminder): PendingIntent {
        val i = Intent(ctx, AlarmReceiver::class.java).putExtra("id", r.id)
        return PendingIntent.getBroadcast(ctx, r.id.hashCode(), i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    fun cancel(ctx: Context, r: Reminder) {
        ctx.getSystemService(AlarmManager::class.java).cancel(pi(ctx, r))
    }

    fun canExact(ctx: Context): Boolean =
        Build.VERSION.SDK_INT < 31 || ctx.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

    fun schedule(ctx: Context, r: Reminder) {
        cancel(ctx, r)
        if (!r.enabled) return
        val next = nextTrigger(r, System.currentTimeMillis()) ?: return
        val am = ctx.getSystemService(AlarmManager::class.java)
        try {
            if (canExact(ctx)) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pi(ctx, r))
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pi(ctx, r))
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pi(ctx, r))
        }
    }

    fun rescheduleAll(ctx: Context) { Store.reminders.toList().forEach { schedule(ctx, it) } }

    private fun dayAllowed(mask: Int, cal: Calendar): Boolean {
        if (mask == 0) return true
        // Calendar: SUNDAY=1..SATURDAY=7 -> Mon=bit0 .. Sun=bit6
        val idx = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
        return mask and (1 shl idx) != 0
    }

    /** Times of day (minutes from midnight) at which this reminder fires. */
    fun timesOfDay(r: Reminder): List<Int> {
        val base = r.hour * 60 + r.minute
        if (r.intervalHours <= 0) return listOf(base)
        val step = r.intervalHours * 60
        val out = mutableListOf<Int>()
        var t = base % step
        while (t < 24 * 60) { out.add(t); t += step }
        return out.sorted()
    }

    fun nextTrigger(r: Reminder, now: Long): Long? {
        if (r.oneShotAt > 0) return if (r.oneShotAt > now) r.oneShotAt else null
        val times = timesOfDay(r)
        for (d in 0..8) {
            val cal = Calendar.getInstance().apply {
                timeInMillis = now; add(Calendar.DAY_OF_YEAR, d)
                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }
            if (!dayAllowed(r.days, cal)) continue
            for (m in times) {
                val t = cal.timeInMillis + m * 60_000L
                if (t > now + 1000) return t
            }
        }
        return null
    }

    fun inQuietHours(): Boolean {
        val s = Store.settings
        if (!s.quietEnabled) return false
        val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return if (s.quietStart <= s.quietEnd) h in s.quietStart until s.quietEnd else (h >= s.quietStart || h < s.quietEnd)
    }

    fun notify(ctx: Context, id: Int, title: String, text: String, channel: String) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val open = PendingIntent.getActivity(
            ctx, 0, Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val n = NotificationCompat.Builder(ctx, channel)
            .setSmallIcon(R.drawable.ic_stat)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .setPriority(if (channel == CH_ALERT) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .build()
        try { NotificationManagerCompat.from(ctx).notify(id, n) } catch (_: SecurityException) {}
    }
}

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Store.init(context)
        val id = intent.getStringExtra("id") ?: return
        val r = Store.reminders.firstOrNull { it.id == id } ?: return
        val essential = r.category == "fast" || r.category == "watch"
        val muted = Store.settings.notificationsPaused || (Reminders.inQuietHours() && !essential)
        if (!muted && r.enabled) {
            val ch = when {
                r.sound -> Reminders.CH_ALERT
                r.vibrate -> Reminders.CH_VIBRATE
                else -> Reminders.CH_SILENT
            }
            Reminders.notify(context, r.id.hashCode(), r.title, r.message, ch)
        }
        if (r.oneShotAt > 0) {
            Store.reminders.removeAll { it.id == r.id }; Store.save()
        } else Reminders.schedule(context, r)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Store.init(context)
        Reminders.rescheduleAll(context)
    }
}

/** Bells and haptics used by in-app timers. */
object Bell {
    private var tg: ToneGenerator? = null
    fun ring(ctx: Context, vibrate: Boolean = true, long: Boolean = false) {
        runCatching {
            if (tg == null) tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 90)
            tg?.startTone(if (long) ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD else ToneGenerator.TONE_PROP_BEEP2, if (long) 900 else 350)
        }
        if (vibrate) buzz(ctx, if (long) 700 else 250)
    }

    fun buzz(ctx: Context, ms: Long) {
        runCatching {
            val v: Vibrator = if (Build.VERSION.SDK_INT >= 31)
                ctx.getSystemService(VibratorManager::class.java).defaultVibrator
            else @Suppress("DEPRECATION") (ctx.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator)
            v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }
}
