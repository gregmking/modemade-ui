package com.gregmking.modemade.showcase

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import androidx.compose.ui.graphics.Color as Ink
import androidx.core.graphics.createBitmap
import com.gregmking.modemade.design.api.UiSkin
import com.gregmking.modemade.design.api.WidgetCover
import com.gregmking.modemade.design.api.WidgetInk
import com.gregmking.modemade.design.material.MaterialSkin
import com.gregmking.modemade.design.nothing.NothingSkin
import com.gregmking.modemade.design.oneui.OneUiSkin
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.math.sin

/** The pictures each skin makes for home screen widgets. CI compares them with showcase/approved-renders. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class)
class WidgetRenderTest {
    private val density = 2f
    private val cover = createBitmap(176, 176).apply {
        val canvas = Canvas(this)
        canvas.drawColor(Color.rgb(24, 86, 104))
        canvas.drawCircle(120f, 60f, 70f, android.graphics.Paint().apply { color = Color.rgb(236, 170, 96) })
    }
    private val ink = WidgetInk(Ink(0xFF171717), Ink(0xFF8C8C88), Ink(0xFFBC1029))

    @Test fun pixel() {
        assertNull(MaterialSkin.widgetRing(80, density, 0.4f, ink))
        sheet("pixel-widget-pictures", MaterialSkin)
    }

    @Test fun nothing() {
        assertNotNull(NothingSkin.widgetRing(80, density, 0.4f, ink))
        sheet("nothing-widget-pictures", NothingSkin)
    }

    @Test fun oneUi() {
        assertNull(OneUiSkin.widgetRing(80, density, 0.4f, ink))
        sheet("oneui-widget-pictures", OneUiSkin)
    }

    private fun sheet(name: String, skin: UiSkin) {
        val sheet = createBitmap(1100, 480)
        val canvas = Canvas(sheet)
        canvas.drawColor(Color.rgb(246, 246, 244))
        fun put(picture: Bitmap, x: Int, y: Int) = canvas.drawBitmap(picture, x.toFloat(), y.toFloat(), null)
        WidgetCover.entries.forEachIndexed { index, place ->
            val x = 10 + index * 154
            put(skin.widgetCover(cover, 144, place, density), x, 10)
            if (place == WidgetCover.Song || place == WidgetCover.Row) skin.widgetRing(144, density, 0.4f, ink)?.let { put(it, x, 10) }
        }
        val loud = { at: Float -> 0.5f + 0.5f * sin(at * 40f) }
        put(skin.widgetProgress(344, 60, density, 0.4f, ink, loud), 10, 180)
        put(skin.widgetProgress(344, 60, density, 0.4f, ink, marks = listOf(0.12f, 0.31f, 0.58f, 0.8f)), 10, 260)
        put(skin.widgetProgress(344, 16, density, 0.4f, ink), 10, 340)
        put(skin.widgetProgress(344, 60, density, 0f, ink, loud), 400, 180)
        put(skin.widgetProgress(344, 60, density, 1f, ink, loud), 400, 260)
        skin.widgetRing(144, density, -1f, ink)?.let { put(it, 800, 180) }
        val folder = File(requireNotNull(System.getProperty("showcase.renderDir"))).apply { mkdirs() }
        File(folder, "$name.png").outputStream().use { sheet.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
