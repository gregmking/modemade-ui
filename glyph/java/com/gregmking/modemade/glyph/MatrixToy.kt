package com.gregmking.modemade.glyph

import android.app.Service
import android.content.ComponentName
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import androidx.media3.session.MediaController
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionToken
import com.gregmking.modemade.design.nothing.GlyphPicture
import com.nothing.ketchum.Common
import com.nothing.ketchum.Glyph
import com.nothing.ketchum.GlyphMatrixFrame
import com.nothing.ketchum.GlyphMatrixManager
import com.nothing.ketchum.GlyphMatrixObject
import com.nothing.ketchum.GlyphToy
import java.util.concurrent.ExecutionException
import kotlin.math.ceil

/**
 * A Glyph Toy for a player: how long is left on its sleep timer, or else in what plays. People choose it in the phone's
 * own Glyph settings, and Android binds it while it is on. It only reads the app's [playback] session.
 *
 * It isn't in any build by itself. See docs/glyph-matrix.md.
 */
abstract class MatrixToy(private val playback: Class<out MediaSessionService>) : Service() {
    private var matrix: GlyphMatrixManager? = null
    private var connected = false
    private var player: MediaController? = null
    private var shown: IntArray? = null
    private val main = Handler(Looper.getMainLooper())
    private val again = object : Runnable {
        override fun run() {
            show()
            main.postDelayed(this, EVERY_MS)
        }
    }

    private val events = Messenger(object : Handler(Looper.getMainLooper()) {
        override fun handleMessage(message: Message) {
            // With the screen off, the phone says once a minute that it's time for a new picture.
            if (message.what == GlyphToy.MSG_GLYPH_TOY && message.data.getString(GlyphToy.MSG_GLYPH_TOY_DATA) == GlyphToy.EVENT_AOD) show()
            else super.handleMessage(message)
        }
    })

    override fun onBind(intent: Intent): IBinder {
        val manager = GlyphMatrixManager.getInstance(applicationContext)
        matrix = manager
        manager.init(object : GlyphMatrixManager.Callback {
            override fun onServiceConnected(name: ComponentName) {
                manager.register(if (Common.getDeviceMatrixLength() < 20) Glyph.DEVICE_25111p else Glyph.DEVICE_23112)
                if (matrix == null) return // let go of before it answered
                connected = true
                shown = null
                main.removeCallbacks(again)
                main.post(again)
            }

            override fun onServiceDisconnected(name: ComponentName) {
                connected = false
                main.removeCallbacks(again)
            }
        })
        val session = MediaController.Builder(this, SessionToken(this, ComponentName(this, playback))).buildAsync()
        session.addListener({
            val found = try { session.get() } catch (_: ExecutionException) { return@addListener }
            if (matrix == null) found.release() else player = found
            show()
        }, mainExecutor)
        return events.binder
    }

    override fun onUnbind(intent: Intent): Boolean {
        main.removeCallbacks(again)
        matrix?.unInit()
        matrix = null
        connected = false
        player?.release()
        player = null
        shown = null
        return false
    }

    private fun show() {
        val manager = matrix?.takeIf { connected } ?: return
        val size = Common.getDeviceMatrixLength()
        val picture = picture(size)
        if (shown.contentEquals(picture)) return
        shown = picture
        val image = Bitmap.createBitmap(IntArray(picture.size) { Color.rgb(picture[it], picture[it], picture[it]) }, size, size, Bitmap.Config.ARGB_8888)
        val whole = GlyphMatrixObject.Builder().setImageSource(image).setPosition(0, 0).setScale(100).build()
        manager.setMatrixFrame(GlyphMatrixFrame.Builder().addTop(whole).build(this).render())
    }

    /** Dark when nothing is loaded. */
    private fun picture(size: Int): IntArray {
        val player = player?.takeIf { it.isConnected && it.mediaItemCount > 0 } ?: return IntArray(size * size)
        val stopsAt = player.sessionExtras.getLong(SLEEP_AT)
        if (stopsAt > 0) return GlyphPicture.sleep(size, minutes(stopsAt - System.currentTimeMillis()))
        val whole = player.contentDuration
        if (whole <= 0) return IntArray(size * size)
        val at = player.contentPosition.coerceIn(0, whole)
        val speed = player.playbackParameters.speed.coerceAtLeast(.1f)
        return GlyphPicture.timeLeft(size, minutes(((whole - at) / speed).toLong()), at / whole.toFloat())
    }

    private fun minutes(milliseconds: Long) = ceil(milliseconds.coerceAtLeast(0) / 60_000f).toInt()

    private companion object {
        /** Both players' sessions say here when the sleep timer ends. */
        const val SLEEP_AT = "sleep_at"
        const val EVERY_MS = 2_000L
    }
}
