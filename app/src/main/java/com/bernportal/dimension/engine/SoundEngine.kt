package com.bernportal.dimension.engine

import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.IBinder
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.bernportal.dimension.MainActivity
import com.bernportal.dimension.R
import com.bernportal.dimension.content.SoundSpec
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * Generates every sound in real time on the device (no audio files, works offline,
 * nothing licensed from third parties). Up to three layers can be mixed.
 */
object SoundEngine {
    const val RATE = 44100
    val layers = mutableStateListOf<SoundSpec>()
    var playing by mutableStateOf(false)
    var volume by mutableStateOf(0.6f)
    var endAt by mutableLongStateOf(0L)        // 0 = play until stopped
    private var thread: Thread? = null
    @Volatile private var stopFlag = false
    @Volatile private var fadeOutStart = 0L

    fun toggleLayer(ctx: Context, s: SoundSpec) {
        if (layers.any { it.id == s.id }) layers.removeAll { it.id == s.id }
        else { if (layers.size >= 3) layers.removeAt(0); layers.add(s) }
        if (layers.isEmpty()) stop(ctx) else if (!playing) start(ctx)
    }

    fun playOnly(ctx: Context, s: SoundSpec) { layers.clear(); layers.add(s); if (!playing) start(ctx) }

    fun setTimer(minutes: Int) { endAt = if (minutes <= 0) 0 else System.currentTimeMillis() + minutes * 60_000L }

    fun start(ctx: Context) {
        if (playing) return
        stopFlag = false; fadeOutStart = 0; playing = true
        ContextCompat.startForegroundService(ctx, Intent(ctx, SoundService::class.java))
        thread = Thread { runLoop() }.apply { priority = Thread.MAX_PRIORITY; start() }
    }

    fun stop(ctx: Context) {
        stopFlag = true; playing = false
        ctx.stopService(Intent(ctx, SoundService::class.java))
    }

    private class Gen(val s: SoundSpec) {
        var p1 = 0.0; var p2 = 0.0; var p3 = 0.0; var lfo = 0.0
        var b0 = 0.0; var b1 = 0.0; var b2 = 0.0; var b3 = 0.0; var b4 = 0.0; var b5 = 0.0; var b6 = 0.0
        var brown = 0.0; var drop = 0.0
        val rnd = Random(s.id.hashCode())

        private fun white() = rnd.nextDouble() * 2 - 1
        private fun pink(): Double {
            val w = white()
            b0 = 0.99886 * b0 + w * 0.0555179; b1 = 0.99332 * b1 + w * 0.0750759; b2 = 0.96900 * b2 + w * 0.1538520
            b3 = 0.86650 * b3 + w * 0.3104856; b4 = 0.55000 * b4 + w * 0.5329522; b5 = -0.7616 * b5 - w * 0.0168980
            val out = b0 + b1 + b2 + b3 + b4 + b5 + b6 + w * 0.5362; b6 = w * 0.115926
            return out * 0.11
        }
        private fun brownN(): Double { brown = (brown + 0.02 * white()) / 1.02; return brown * 3.5 }

        /** returns left,right in [-1,1] */
        fun next(out: DoubleArray) {
            val dt = 1.0 / RATE
            var l: Double; var r: Double
            when (s.kind) {
                "tone" -> { p1 += 2 * PI * s.freq * dt; l = sin(p1) * 0.5; r = l }
                "binaural" -> {
                    p1 += 2 * PI * s.freq * dt; p2 += 2 * PI * (s.freq + s.beat) * dt
                    l = sin(p1) * 0.5; r = sin(p2) * 0.5
                }
                "isochronic" -> {
                    p1 += 2 * PI * s.freq * dt; lfo += 2 * PI * s.beat * dt
                    val gate = ((sin(lfo) + 1) / 2).let { it * it }
                    l = sin(p1) * 0.5 * gate; r = l
                }
                "white" -> { l = white() * 0.3; r = white() * 0.3 }
                "pink" -> { l = pink(); r = l }
                "brown" -> { l = brownN(); r = l }
                "rain" -> {
                    if (rnd.nextDouble() < 0.0009) drop = 0.6 + rnd.nextDouble() * 0.4
                    drop *= 0.992
                    val n = pink()
                    l = n * 0.9 + white() * drop * 0.25; r = n * 0.9 + white() * drop * 0.25
                }
                "ocean" -> {
                    lfo += 2 * PI * 0.08 * dt
                    val swell = 0.25 + 0.75 * ((sin(lfo) + 1) / 2).let { it * it }
                    l = brownN() * swell; r = l * 0.95 + pink() * 0.1 * swell
                }
                "wind" -> {
                    lfo += 2 * PI * 0.13 * dt; p3 += 2 * PI * 0.037 * dt
                    val g = 0.35 + 0.4 * (sin(lfo) + 1) / 2 + 0.25 * (sin(p3) + 1) / 2
                    l = (brownN() * 0.7 + pink() * 0.3) * g; r = l
                }
                "stream" -> {
                    lfo += 2 * PI * 3.0 * dt
                    val n = pink() * (0.7 + 0.3 * sin(lfo + white() * 0.3))
                    l = n; r = pink() * 0.9
                }
                "pad" -> {
                    // sustained worship pad: root, fifth, octave, third, with slow movement
                    lfo += 2 * PI * 0.07 * dt
                    p1 += 2 * PI * s.freq * dt; p2 += 2 * PI * s.freq * 1.5 * dt; p3 += 2 * PI * s.freq * 2.0 * dt
                    val third = sin(p1 * 1.25)
                    val v = sin(p1) * 0.35 + sin(p2) * 0.22 + sin(p3) * 0.16 + third * 0.12
                    val mov = 0.8 + 0.2 * sin(lfo)
                    l = v * mov * 0.7; r = v * (1.8 - mov) * 0.7 * 0.5 + l * 0.5
                }
                "heartbeat" -> {
                    lfo += s.beat * dt
                    val ph = lfo % 1.0
                    fun thump(c: Double) = if (abs(ph - c) < 0.06) sin((ph - c + 0.06) / 0.12 * PI) else 0.0
                    p1 += 2 * PI * 50 * dt
                    val v = (thump(0.1) + 0.7 * thump(0.32)) * sin(p1)
                    l = v * 0.9; r = l
                }
                else -> { l = 0.0; r = 0.0 }
            }
            if (p1 > 2 * PI * 1000) p1 -= 2 * PI * 1000
            if (p2 > 2 * PI * 1000) p2 -= 2 * PI * 1000
            if (p3 > 2 * PI * 1000) p3 -= 2 * PI * 1000
            out[0] = l * s.gain; out[1] = r * s.gain
        }
    }

    private fun runLoop() {
        val minBuf = AudioTrack.getMinBufferSize(RATE, AudioFormat.CHANNEL_OUT_STEREO, AudioFormat.ENCODING_PCM_16BIT)
        val track = AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
            .setAudioFormat(AudioFormat.Builder().setSampleRate(RATE).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_STEREO).build())
            .setBufferSizeInBytes(maxOf(minBuf, 8192) * 2)
            .build()
        track.play()
        val frames = 2048
        val buf = ShortArray(frames * 2)
        val tmp = DoubleArray(2)
        val gens = HashMap<String, Gen>()
        var fadeIn = 0.0
        var current = 0.0
        while (!stopFlag) {
            val specs = layers.toList()
            gens.keys.retainAll(specs.map { it.id }.toSet())
            specs.forEach { if (!gens.containsKey(it.id)) gens[it.id] = Gen(it) }
            val now = System.currentTimeMillis()
            if (endAt in 1..now && fadeOutStart == 0L) fadeOutStart = now
            val fadeOut = if (fadeOutStart > 0) 1.0 - min(1.0, (now - fadeOutStart) / 8000.0) else 1.0
            if (fadeOutStart > 0 && fadeOut <= 0.0) break
            for (i in 0 until frames) {
                var l = 0.0; var r = 0.0
                for (g in gens.values) { g.next(tmp); l += tmp[0]; r += tmp[1] }
                if (fadeIn < 1.0) fadeIn += 1.0 / (RATE * 3)
                val target = volume * fadeIn * fadeOut
                current += (target - current) * 0.001
                val n = if (gens.size > 1) 1.0 / kotlin.math.sqrt(gens.size.toDouble()) else 1.0
                buf[2 * i] = (l * n * current).coerceIn(-1.0, 1.0).times(32000).toInt().toShort()
                buf[2 * i + 1] = (r * n * current).coerceIn(-1.0, 1.0).times(32000).toInt().toShort()
            }
            track.write(buf, 0, buf.size)
        }
        runCatching { track.stop() }
        track.release()
        playing = false
        endAt = 0
        appCtx?.let { c -> c.stopService(Intent(c, SoundService::class.java)) }
    }

    var appCtx: Context? = null
}

class SoundService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "stop") { SoundEngine.stop(this); return START_NOT_STICKY }
        val open = PendingIntent.getActivity(this, 1, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val stop = PendingIntent.getService(this, 2, Intent(this, SoundService::class.java).setAction("stop"), PendingIntent.FLAG_IMMUTABLE)
        val names = SoundEngine.layers.joinToString(" + ") { it.name }.ifBlank { "Sound session" }
        val n = NotificationCompat.Builder(this, Reminders.CH_PLAYER)
            .setSmallIcon(R.drawable.ic_stat)
            .setContentTitle("Bernportal Sounds")
            .setContentText(names)
            .setContentIntent(open)
            .addAction(0, "Stop", stop)
            .setOngoing(true)
            .build()
        val type = if (Build.VERSION.SDK_INT >= 29) ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK else 0
        ServiceCompat.startForeground(this, 77, n, type)
        return START_NOT_STICKY
    }
}
