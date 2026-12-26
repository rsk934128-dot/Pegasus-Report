package com.example.security

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

class ReportAudioPlayer(
    context: Context,
    private val onReadyChanged: (ready: Boolean, unavailable: Boolean, message: String?) -> Unit,
    private val onSpeakingChanged: (Boolean) -> Unit,
) {
    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var currentSpeechRate = 1.0f

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts ?: return@TextToSpeech
                val bdLocale = Locale.forLanguageTag("bn-BD")
                val inLocale = Locale.forLanguageTag("bn-IN")

                val bdResult = engine.setLanguage(bdLocale)
                val finalMessage = when {
                    bdResult != TextToSpeech.LANG_MISSING_DATA &&
                        bdResult != TextToSpeech.LANG_NOT_SUPPORTED -> null
                    else -> {
                        val inResult = engine.setLanguage(inLocale)
                        if (inResult != TextToSpeech.LANG_MISSING_DATA &&
                            inResult != TextToSpeech.LANG_NOT_SUPPORTED
                        ) {
                            null
                        } else {
                            engine.language = Locale.getDefault()
                            "এই ডিভাইসে বাংলা TTS ভয়েস প্যাক নেই; সিস্টেম ভয়েসে পড়ার চেষ্টা করা হচ্ছে।"
                        }
                    }
                }

                engine.setSpeechRate(currentSpeechRate)
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        onSpeakingChanged(true)
                    }

                    override fun onDone(utteranceId: String?) {
                        onSpeakingChanged(false)
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        onSpeakingChanged(false)
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        onSpeakingChanged(false)
                    }
                })

                isInitialized = true
                onReadyChanged(true, false, finalMessage)
            } else {
                isInitialized = false
                onReadyChanged(false, true, "অডিও প্লেয়ার চালু করা যায়নি।")
            }
        }
    }

    fun speak(text: String) {
        if (!isInitialized) return
        val engine = tts ?: return
        engine.setSpeechRate(currentSpeechRate)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "pegasus_briefing_${System.currentTimeMillis()}")
    }

    fun stop() {
        tts?.stop()
        onSpeakingChanged(false)
    }

    fun setSpeechRate(rate: Float) {
        currentSpeechRate = rate
        tts?.setSpeechRate(rate)
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized = false
    }
}
