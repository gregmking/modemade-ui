package com.gregmking.modemade.common

import android.app.Application
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class ReadAloudTest {
    private fun voice(name: String, locale: Locale, quality: Int = Voice.QUALITY_NORMAL, network: Boolean = false, features: Set<String> = emptySet()) =
        Voice(name, locale, quality, Voice.LATENCY_NORMAL, network, features)

    private val online = voice("online", Locale.US, Voice.QUALITY_VERY_HIGH, network = true)

    @Test fun `the same country comes before a better voice from another`() {
        val british = voice("british", Locale.UK, Voice.QUALITY_VERY_HIGH)
        val plain = voice("plain", Locale.US, Voice.QUALITY_LOW)
        val good = voice("good", Locale.US, Voice.QUALITY_HIGH)
        assertEquals(good, onPhone(online, listOf(online, british, plain, good)))
        assertEquals(british, onPhone(online, listOf(online, british)))
    }

    @Test fun `another language, or a voice still to be downloaded, is never used`() {
        val french = voice("french", Locale.FRANCE)
        val missing = voice("missing", Locale.US, features = setOf(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED))
        assertNull(onPhone(online, listOf(online, french, missing)))
    }
}
