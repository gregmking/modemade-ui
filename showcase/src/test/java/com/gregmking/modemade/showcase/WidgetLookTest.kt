package com.gregmking.modemade.showcase

import android.app.Application
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RemoteViews
import android.widget.TextView
import androidx.compose.ui.graphics.Color as Ink
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.edit
import androidx.core.graphics.createBitmap
import androidx.test.core.app.ApplicationProvider
import com.gregmking.modemade.design.api.WidgetCover
import com.gregmking.modemade.design.api.WidgetInk
import com.gregmking.modemade.design.api.WidgetLooks
import com.gregmking.modemade.design.api.WidgetPaint
import com.gregmking.modemade.design.api.WidgetRole
import com.gregmking.modemade.design.api.setCover
import com.gregmking.modemade.design.api.setRing
import com.gregmking.modemade.design.api.updateWidgetPreview
import com.gregmking.modemade.design.api.widgetCoverFile
import com.gregmking.modemade.design.api.widgetInk
import com.gregmking.modemade.design.api.widgetSiteMark
import com.gregmking.modemade.design.material.MaterialSkin
import com.gregmking.modemade.design.nothing.NothingSkin
import com.gregmking.modemade.design.oneui.OneUiSkin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** What the apps' widgets share: covers read from files, and the colors and progress drawn from them. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class)
class WidgetLookTest {
    @get:Rule val folder = TemporaryFolder()
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val ink = WidgetInk(Ink.Black, Ink.Gray, Ink.Red)

    private fun cover(side: Int, name: String = "$side.png"): File = File(folder.root, name).apply {
        outputStream().use { createBitmap(side, side).apply { eraseColor(Color.rgb(24, 86, 104)) }.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun `a cover is read no smaller than it's shown`() {
        assertEquals(1024, widgetCoverFile(cover(1024))?.width)
        assertEquals(750, widgetCoverFile(cover(1500))?.width)
        assertEquals(256, widgetCoverFile(cover(1024), least = 144)?.width)
        assertEquals(100, widgetCoverFile(cover(100))?.width)
    }

    @Test fun `a cover that can't be read is no cover`() {
        assertNull(widgetCoverFile(File(folder.root, "missing.png")))
        assertNull(widgetCoverFile(folder.newFile("broken.png").apply { writeText("not a picture") }))
        assertNull(WidgetLooks(NothingSkin, WidgetCover.Song).load(context, File(folder.root, "missing.png")))
    }

    @Test fun `a cover is made once, until its file changes`() {
        val looks = WidgetLooks(NothingSkin, WidgetCover.Song)
        val file = cover(300)
        val first = looks.load(context, file)
        assertNotNull(first)
        assertSame(first, looks.load(context, file))
        file.setLastModified(file.lastModified() + 5_000L)
        assertNotSame(first, looks.load(context, file))
    }

    @Test fun `progress is drawn for light and for dark`() {
        assertNotEquals(NothingSkin.widgetInk(context, null, dark = false).played, NothingSkin.widgetInk(context, null, dark = true).played)
    }

    @Test fun `the end of the audio doesn't look like its start`() {
        fun ring(at: Float) = requireNotNull(NothingSkin.widgetRing(160, 2f, at, ink))
        assertFalse(ring(1f).sameAs(ring(0f)))
        assertTrue(ring(2f).sameAs(ring(1f)))
    }

    @Test fun `a chapter never hides a louder sound`() {
        fun bars(marks: List<Float>) = NothingSkin.widgetProgress(344, 60, 2f, 0.9f, ink, { 1f }, marks)
        assertTrue(bars(listOf(0.3f)).sameAs(bars(emptyList())))
    }

    @Test fun `rows are rounded where the list ends`() {
        val shape = MaterialSkin::widgetRowShape
        assertEquals(3, setOf(shape(0, 3), shape(1, 3), shape(2, 3)).size)
        assertEquals(shape(0, 3), shape(0, 2))
        assertEquals(shape(2, 3), shape(1, 2))
        assertFalse(shape(0, 1) in setOf(shape(0, 3), shape(1, 3), shape(2, 3)))
        assertNull(NothingSkin.widgetRowShape(0, 3))
    }

    @Test fun `a widget without a cover goes back to the skin's own colors`() {
        val look = requireNotNull(WidgetLooks(MaterialSkin, WidgetCover.Song).load(context, cover(300)))
        val views = { RemoteViews(context.packageName, android.R.layout.simple_list_item_1) }
        val parent = FrameLayout(context)
        val view = views().apply { WidgetPaint(this, MaterialSkin, look).text(android.R.id.text1, WidgetRole.Title) }.apply(context, parent)
        val text = view.findViewById<TextView>(android.R.id.text1)
        val fromCover = text.currentTextColor
        views().apply { WidgetPaint(this, MaterialSkin, null).text(android.R.id.text1, WidgetRole.Title) }.reapply(context, view)
        assertEquals(context.getColor(MaterialSkin.widgetColors.title), text.currentTextColor)
        assertNotEquals(fromCover, text.currentTextColor)
    }

    @Test fun `One UI's card takes the cover's color and its words can be read`() {
        fun palette(vararg colors: Int) = requireNotNull(OneUiSkin.widgetPalette(createBitmap(100, 100).apply {
            for (x in 0 until 100) for (y in 0 until 100) setPixel(x, y, colors[x * colors.size / 100])
        }, dark = false))
        val blue = palette(Color.WHITE, Color.rgb(40, 90, 200), Color.BLACK).container
        assertTrue("$blue", blue.blue > blue.red && blue.blue > blue.green)
        // Mostly red, around where the circle of hues starts again.
        val red = palette(Color.rgb(200, 30, 40), Color.rgb(200, 40, 30), Color.rgb(40, 90, 200)).container
        assertTrue("$red", red.red > red.blue && red.red > red.green)
        fun apart(a: Ink, b: Ink) = (maxOf(a.luminance(), b.luminance()) + 0.05f) / (minOf(a.luminance(), b.luminance()) + 0.05f)
        for (color in listOf(Color.WHITE, Color.BLACK, Color.YELLOW, Color.CYAN, Color.rgb(200, 0, 45), Color.rgb(24, 86, 104))) palette(color).let {
            for ((words, ground) in listOf(it.title to it.container, it.text to it.container, it.onAccent to it.accent, it.onQuiet to it.quiet))
                assertTrue("$color", apart(words, ground) >= 4.5f)
        }
    }

    /** Shuffle that is on swaps the two colors of its button. */
    @Test fun `in One UI only a button that is on has a circle`() {
        for (look in listOf(null, requireNotNull(WidgetLooks(OneUiSkin, WidgetCover.Song).load(context, cover(300))))) {
            fun shown(on: Boolean) = RemoteViews(context.packageName, android.R.layout.activity_list_item).apply {
                setInt(android.R.id.icon, "setBackgroundResource", com.gregmking.modemade.design.oneui.R.drawable.modemade_widget_quiet)
                WidgetPaint(this, OneUiSkin, look).button(android.R.id.icon, if (on) WidgetRole.OnQuiet else WidgetRole.Quiet, if (on) WidgetRole.Quiet else WidgetRole.OnQuiet)
            }.apply(context, FrameLayout(context)).findViewById<ImageView>(android.R.id.icon).let { view ->
                createBitmap(80, 80).also { view.background.setBounds(0, 0, 80, 80); view.background.draw(android.graphics.Canvas(it)) }.getPixel(40, 40)
            }
            val card = look?.light?.container?.toArgb() ?: context.getColor(OneUiSkin.widgetColors.quiet)
            assertEquals(card, shown(on = false))
            assertNotEquals(card, shown(on = true))
        }
    }

    private fun draw(set: RemoteViews.() -> Unit) = RemoteViews(context.packageName, android.R.layout.activity_list_item).apply(set)
        .apply(context, FrameLayout(context)).findViewById<ImageView>(android.R.id.icon)

    @Test fun `a ring shows only where the skin draws one`() {
        var drawn = false
        assertEquals(View.VISIBLE, draw { drawn = setRing(context, NothingSkin, null, android.R.id.icon, 80, 0.5f) }.visibility)
        assertTrue(drawn)
        assertEquals(View.GONE, draw { drawn = setRing(context, NothingSkin, null, android.R.id.icon, 0, 0.5f) }.visibility)
        assertFalse(drawn)
        assertEquals(View.GONE, draw { drawn = setRing(context, MaterialSkin, null, android.R.id.icon, 80, 0.5f) }.visibility)
        assertFalse(drawn)
    }

    @Test fun `what stands for a cover shows only while there is none`() {
        val icon = android.R.id.icon
        val text = android.R.id.text1
        for (picture in listOf(createBitmap(8, 8), null)) {
            val view = RemoteViews(context.packageName, android.R.layout.activity_list_item).apply { setCover(icon, picture, text) }.apply(context, FrameLayout(context))
            assertEquals(picture != null, view.findViewById<View>(icon).visibility == View.VISIBLE)
            assertEquals(picture == null, view.findViewById<View>(text).visibility == View.VISIBLE)
        }
    }

    @Test fun `the widget picker's preview is drawn again only hours later`() {
        val prefs = context.getSharedPreferences("previews", Context.MODE_PRIVATE)
        var drawn = 0
        fun update(ago: Long) {
            prefs.edit(commit = true) { putLong("preview_at", System.currentTimeMillis() - ago) }
            updateWidgetPreview(context, AppWidgetProvider::class.java, prefs) { drawn++; null }
        }
        update(ago = 60_000L)
        assertEquals(0, drawn)
        update(ago = 7 * 60 * 60 * 1000L)
        assertEquals(1, drawn)
        // The phone's clock was set back.
        update(ago = -60_000L)
        assertEquals(2, drawn)
    }

    @Test fun `a site has its icon in a widget, or its letter on its own color`() {
        val icon = createBitmap(64, 64).apply { eraseColor(Color.GREEN) }
        for (skin in listOf(MaterialSkin, NothingSkin, OneUiSkin)) {
            val drawn = skin.widgetSiteMark("The Verge", icon, 34, 2f)
            assertEquals(68 to 68, drawn.width to drawn.height)
            assertEquals(Color.GREEN, drawn.getPixel(34, 34))
            assertEquals("its corners are cut", 0, Color.alpha(drawn.getPixel(0, 0)))
            val letter = skin.widgetSiteMark("The Verge", null, 34, 2f)
            assertTrue("no letter", (20..48).any { letter.getPixel(it, 34) == Color.WHITE || letter.getPixel(34, it) == Color.WHITE })
        }
    }
}
