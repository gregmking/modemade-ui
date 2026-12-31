package com.gregmking.modemade.design.api

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.app.Activity
import android.window.SplashScreenView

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
            if (ValueAnimator.areAnimatorsEnabled()) skin.endLaunch(splash) else splash.remove()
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
