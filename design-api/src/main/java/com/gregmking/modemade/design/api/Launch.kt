package com.gregmking.modemade.design.api

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.app.Activity
import android.graphics.RectF
import android.window.SplashScreenView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned

private class LandingSpot { var bounds: Rect? = null }

// The spots on screen now, the newest last. The launch mark can come to rest on one.
private val spots = mutableListOf<LandingSpot>()

/** Marks the play button the launch mark may land on. Only one that's on screen as the launch ends is used. */
@Composable
fun Modifier.launchLanding(): Modifier {
    val spot = remember { LandingSpot() }
    DisposableEffect(spot) { spots += spot; onDispose { spots -= spot } }
    return onGloballyPositioned { spot.bounds = it.boundsInWindow() }
}

/**
 * Lets [skin] end the launch once its mark has finished drawing. Call before `setContent`. The page is
 * already there underneath, so this never waits for anything but the mark, which takes under a second.
 */
fun Activity.handOverLaunch(skin: UiSkin) = splashScreen.setOnExitAnimationListener { splash ->
    val started = splash.iconAnimationStart?.toEpochMilli()
    val drawn = splash.iconAnimationDuration?.toMillis() ?: 0L
    val left = if (started == null || !ValueAnimator.areAnimatorsEnabled()) 0L else (started + drawn - System.currentTimeMillis()).coerceIn(0L, 1_000L)
    val end = {
        if (splash.isAttachedToWindow) {
            val landing = spots.lastOrNull { it.bounds?.isEmpty == false }?.bounds?.let { RectF(it.left, it.top, it.right, it.bottom) }
            if (ValueAnimator.areAnimatorsEnabled()) skin.endLaunch(splash, landing) else splash.remove()
        }
    }
    if (left == 0L) end() else splash.postDelayed(end, left)
}

/** A short fade, for a skin with no ending of its own. */
internal fun fadeLaunch(splash: SplashScreenView) {
    splash.animate().alpha(0f).setDuration(160L).setListener(object : AnimatorListenerAdapter() {
        override fun onAnimationEnd(animation: Animator) = splash.remove()
    })
}
