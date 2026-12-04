package com.bernportal.dimension.engine

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/** Narration for prayers, Scripture and meditations using the phone's built-in text-to-speech (offline voices). */
object Speaker {
    private var tts: TextToSpeech? = null
    private var ready = false
    var speaking by mutableStateOf(false)

    fun init(ctx: Context) {
        if (tts != null) return
        tts = TextToSpeech(ctx.applicationContext) { status ->
            ready = status == TextToSpeech.SUCCESS
            if (ready) runCatching { tts?.language = Locale.UK }
        }
    }

    fun speak(text: String, rate: Float = 1f) {
        val t = tts ?: return
        if (!ready) return
        t.setSpeechRate(rate)
        val chunks = text.chunked(3500)
        chunks.forEachIndexed { i, c -> t.speak(c, if (i == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD, null, "bdc$i") }
        speaking = true
    }

    fun stop() { tts?.stop(); speaking = false }
}
