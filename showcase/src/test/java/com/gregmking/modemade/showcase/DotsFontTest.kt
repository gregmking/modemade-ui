package com.gregmking.modemade.showcase

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.core.content.res.ResourcesCompat
import androidx.test.core.app.ApplicationProvider
import android.app.Application
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Android's running clock always writes 01:48. Nothing's dots leave the first zero out, as the player does. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class)
class DotsFontTest {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = ResourcesCompat.getFont(ApplicationProvider.getApplicationContext(), com.gregmking.modemade.design.nothing.R.font.modemade_dots)
        textSize = 28f
    }

    private fun drawn(text: String): Bitmap = Bitmap.createBitmap(200, 28, Bitmap.Config.ARGB_8888).also { Canvas(it).drawText(text, 0f, 28f, paint) }

    private fun same(text: String, as_: String) {
        assertEquals("$text is as wide as $as_", paint.measureText(as_), paint.measureText(text), 0.01f)
        assertTrue("$text is drawn as $as_", drawn(text).sameAs(drawn(as_)))
    }

    @Test fun `a time loses its first zero`() {
        same("01:48", "1:48")
        same("00:12", "0:12")
    }

    @Test fun `every other zero stays`() {
        // Seven dots high, and a column of space after each: five and one for a figure, one and one for a colon.
        fun dots(columns: Int) = columns * 4f
        assertEquals(dots(26), paint.measureText("12:05"), 0.01f)
        assertEquals(dots(34), paint.measureText("1:00:12"), 0.01f)
        assertEquals(dots(26), paint.measureText("10:00"), 0.01f)
        assertEquals(dots(12), paint.measureText("07"), 0.01f)
    }
}
