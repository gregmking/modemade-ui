package com.gregmking.modemade.showcase

import android.graphics.Bitmap
import android.graphics.Color
import com.gregmking.modemade.design.material.MaterialArtPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class ArtPaletteTest {
    @Test fun softwareAndHardwareSamplesDoNotRecycleCallerBitmap() {
        for (size in listOf(112, 180)) {
            val source = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            source.eraseColor(Color.RED)
            val seed = MaterialArtPalette.seed(source)
            assertNotNull(seed)
            assertFalse(source.isRecycled)
            // Native Robolectric can model hardware copies; physical GPU readback still needs a device.
            val hardware = source.copy(Bitmap.Config.HARDWARE, false)
            if (hardware != null) {
                assertEquals(seed, MaterialArtPalette.seed(hardware))
                assertFalse(hardware.isRecycled)
                hardware.recycle()
            }
            source.recycle()
        }
    }
}
