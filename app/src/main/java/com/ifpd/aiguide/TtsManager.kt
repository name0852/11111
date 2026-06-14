package com.ifpd.aiguide

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

class TtsManager(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady = false
    private var pendingText: String? = null

    var onSpeakStart: (() -> Unit)? = null
    var onSpeakDone: (() -> Unit)? = null

    init {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.KOREAN
                tts?.setSpeechRate(0.95f)
                tts?.setPitch(1.0f)
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) { onSpeakStart?.invoke() }
                    override fun onDone(utteranceId: String?) { onSpeakDone?.invoke() }
                    override fun onError(utteranceId: String?) { onSpeakDone?.invoke() }
                })
                isReady = true
                pendingText?.let { speak(it) }
                pendingText = null
            }
        }
    }

    fun speak(text: String) {
        if (!isReady) { pendingText = text; return }
        tts?.stop()
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "IFPD_${System.currentTimeMillis()}")
    }

    fun stop() { tts?.stop() }

    fun destroy() { tts?.stop(); tts?.shutdown(); tts = null }
}
