package com.gregmking.modemade.design.nothing

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.PowerManager
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.gregmking.modemade.design.api.Modemade

/** True for what sits in the dock, which then needs no card of its own. */
internal val LocalNothingDock = staticCompositionLocalOf { false }

private val DockShape = RoundedCornerShape(32.dp)

/** Battery saver asks for less work; the dock is then solid. */
@Composable
internal fun rememberFrosted(): Boolean {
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

/** Draws the content as usual, and keeps it for the dock to blur. */
internal fun Modifier.dockBackdrop(layer: GraphicsLayer) = drawWithContent {
    layer.record { this@drawWithContent.drawContent() }
    drawLayer(layer)
}

/**
 * The mini player and the navigation as one floating piece. With a [backdrop], what scrolls
 * behind it shows through as a soft blur; only the dock's own area is blurred, and a strong tint
 * over it keeps text readable whatever is behind.
 */
@Composable
internal fun NothingDock(backdrop: GraphicsLayer?, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val c = Modemade.tokens.colors
    val radius = with(LocalDensity.current) { 28.dp.toPx() }
    val blurred = rememberGraphicsLayer()
    val blur = remember(radius) { BlurEffect(radius, radius, TileMode.Clamp) }
    var at by remember { mutableStateOf(Offset.Zero) }
    Column(modifier
        // Its margin goes when there is nothing in it.
        .layout { measurable, constraints ->
            val side = 12.dp.roundToPx()
            val gap = 8.dp.roundToPx()
            val dock = measurable.measure(constraints.offset(horizontal = -2 * side))
            if (dock.height == 0) layout(constraints.minWidth, 0) {}
            else layout(constraints.constrainWidth(dock.width + 2 * side), dock.height + 2 * gap) { dock.place(side, gap) }
        }
        .widthIn(max = 540.dp).fillMaxWidth()
        .onPlaced { at = it.positionInParent() }
        .clip(DockShape)
        .drawBehind {
            if (backdrop == null) drawRect(c.surface)
            else {
                blurred.renderEffect = blur
                blurred.record { translate(-at.x, -at.y) { drawLayer(backdrop) } }
                drawRect(c.page)
                drawLayer(blurred)
                drawRect(c.surface.copy(alpha = .84f))
            }
        }
        .border(1.dp, c.outline.copy(alpha = .26f), DockShape)
        // A tap between two buttons shouldn't reach the row behind.
        .pointerInput(Unit) { detectTapGestures {} },
        horizontalAlignment = Alignment.CenterHorizontally) {
        CompositionLocalProvider(LocalNothingDock provides true) { content() }
    }
}
