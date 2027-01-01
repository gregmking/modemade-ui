package com.gregmking.modemade.common

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import android.view.textclassifier.TextClassificationManager
import android.view.textclassifier.TextLanguage
import java.util.Locale

/**
 * Keeps the voice chosen in Android's settings, unless the text is in another [language] or that
 * voice sends the text over the network. Then it's the best one for the language that is on the phone.
 */
fun TextToSpeech.chooseVoice(language: Locale?) {
    val chosen: Voice? = voice
    if (language != null && chosen?.locale?.language != language.language && isLanguageAvailable(language) >= TextToSpeech.LANG_AVAILABLE) this.language = language
    val now: Voice = voice ?: return
    if (now.isNetworkConnectionRequired) onPhone(now, voices.orEmpty())?.let { voice = it }
}

/** The best of [voices] in the language of [voice] that needs no network, in the same country if there is one. */
internal fun onPhone(voice: Voice, voices: Collection<Voice>): Voice? = voices
    .filter { !it.isNetworkConnectionRequired && it.locale.language == voice.locale.language && TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in it.features.orEmpty() }
    .maxWithOrNull(compareBy({ it.locale == voice.locale }, { it.quality }))

/** What language it is in, worked out on the phone. Null if that isn't clear. Slow, so not for the main thread. */
fun Context.languageOf(text: String): Locale? {
    val found = getSystemService(TextClassificationManager::class.java).textClassifier.detectLanguage(TextLanguage.Request.Builder(text).build())
    if (found.localeHypothesisCount == 0) return null
    val best = found.getLocale(0)
    return if (found.getConfidenceScore(best) < 0.7f) null else best.toLocale()
}
