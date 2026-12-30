package com.gregmking.modemade.showcase

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.widget.FrameLayout
import android.widget.RemoteViews
import android.widget.TextView
import androidx.compose.ui.graphics.Color as Ink
import androidx.core.graphics.createBitmap
import androidx.test.core.app.ApplicationProvider
import com.gregmking.modemade.design.api.WidgetCover
import com.gregmking.modemade.design.api.WidgetInk
import com.gregmking.modemade.design.api.WidgetLooks
import com.gregmking.modemade.design.api.WidgetPaint
import com.gregmking.modemade.design.api.WidgetRole
import com.gregmking.modemade.design.api.widgetCoverFile
import com.gregmking.modemade.design.api.widgetInk
import com.gregmking.modemade.design.material.MaterialSkin
import com.gregmking.modemade.design.nothing.NothingSkin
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
}
