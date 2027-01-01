package com.gregmking.modemade.design.api

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.PowerManager
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** What is drawn behind floating pieces, and where it starts. */
class Backdrop(val layer: GraphicsLayer) {
    internal var origin: LayoutCoordinates? = null
}

/** Set by a skin around its floating pieces, where there is something to blur. */
val LocalBackdrop = staticCompositionLocalOf<Backdrop?> { null }

/** Battery saver asks for less work; the glass is then solid. */
@Composable
fun rememberFrosted(): Boolean {
    val context = LocalContext.current
    val power = remember(context) { context.getSystemService(PowerManager::class.java) }
    var saving by remember(power) { mutableStateOf(power?.isPowerSaveMode == true) }
    DisposableEffect(context, power) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) { saving = power?.isPowerSaveMode == true }
        }
        context.registerReceiver(receiver, IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED), Context.RECEIVER_NOT_EXPORTED)
        onDispose { context.unregisterReceiver(receiver) }
    }
    return !saving
}

/** Draws the content as usual, and keeps it for the glass to blur. */
fun Modifier.recordBackdrop(backdrop: Backdrop) = onPlaced { backdrop.origin = it }.drawWithContent {
    backdrop.layer.record { this@drawWithContent.drawContent() }
    drawLayer(backdrop.layer)
}

/**
 * One floating piece of glass. What scrolls behind it shows through as a soft [blur] of only this piece's area, over the
 * [page] and under the [tint], which has to be strong enough to keep what is on it readable whatever is behind. Without
 * a [LocalBackdrop] it is [solid].
 */
@Composable
fun Modifier.backdropGlass(shape: Shape, page: Color, tint: Color, solid: Color, edge: Color, blur: Dp = 24.dp): Modifier {
    val backdrop = LocalBackdrop.current
    val radius = with(LocalDensity.current) { blur.toPx() }
    val blurred = rememberGraphicsLayer()
    val effect = remember(radius) { BlurEffect(radius, radius, TileMode.Clamp) }
    var at by remember { mutableStateOf(Offset.Zero) }
    return onPlaced { here -> backdrop?.origin?.takeIf { it.isAttached }?.let { at = it.localPositionOf(here, Offset.Zero) } }
        .clip(shape)
        .drawBehind {
            if (backdrop == null) drawRect(solid)
            else {
                blurred.renderEffect = effect
                blurred.record { translate(-at.x, -at.y) { drawLayer(backdrop.layer) } }
                drawRect(page)
                drawLayer(blurred)
                drawRect(tint)
            }
        }
        .border(1.dp, edge, shape)
        // A tap between two buttons shouldn't reach the row behind.
        .pointerInput(Unit) { detectTapGestures {} }
}
