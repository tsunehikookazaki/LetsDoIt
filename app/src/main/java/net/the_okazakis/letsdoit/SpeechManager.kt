package net.the_okazakis.letsdoit

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import java.util.*

/**
 * 音声合成（TTS）を管理するクラス
 */
class SpeechManager(private val context: Context) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech = TextToSpeech(context, this)
    private var isReady = false

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale.JAPANESE)
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                isReady = true
                applyVoiceGenderSetting()
            }
        }
    }

    fun applyVoiceGenderSetting() {
        if (!isReady) return
        val prefs = context.getSharedPreferences("LetsDoItPrefs", Context.MODE_PRIVATE)
        val gender = prefs.getString("voice_gender", "female") ?: "female"

        try {
            val voices = tts.voices
            if (voices != null) {
                val matchingVoice = voices.firstOrNull { voice ->
                    val nameLower = voice.name.lowercase(Locale.ROOT)
                    val features = voice.features ?: emptySet()
                    val isJa = voice.locale != null && (voice.locale.language == "ja" || voice.locale == Locale.JAPANESE)

                    if (isJa) {
                        if (gender == "male") {
                            nameLower.contains("male") || nameLower.contains("jdm") || nameLower.contains("-m-") || features.contains("male")
                        } else {
                            nameLower.contains("female") || nameLower.contains("jdf") || nameLower.contains("-f-") || features.contains("female")
                        }
                    } else false
                }

                if (matchingVoice != null) {
                    tts.voice = matchingVoice
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (gender == "male") {
            tts.setPitch(0.38f)
            tts.setSpeechRate(0.85f)
        } else {
            tts.setPitch(1.1f)
            tts.setSpeechRate(1.0f)
        }
    }

    fun speak(text: String) {
        if (isReady) {
            applyVoiceGenderSetting()
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "LetsDoItID")
        }
    }

    fun stop() {
        if (isReady) {
            tts.stop()
        }
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}
