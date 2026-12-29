package com.gregmking.modemade.design.material

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.graphics.RectF
import android.view.animation.PathInterpolator
import android.window.SplashScreenView

private val Emphasized = PathInterpolator(0.2f, 0f, 0f, 1f)
/** How much of the icon's view the mark itself fills. */
private const val MARK = 0.42f

/** The launch mark flies to the play button that's waiting for it. With none, it swells a little and is gone. */
internal fun landLaunchMark(splash: SplashScreenView, landing: RectF?) {
    val icon = splash.iconView
    val page = splash.background?.mutate()
    val start = IntArray(2).also { icon?.getLocationInWindow(it) }
    val dx = if (icon == null || landing == null) 0f else landing.centerX() - (start[0] + icon.width / 2f)
    val dy = if (icon == null || landing == null) 0f else landing.centerY() - (start[1] + icon.height / 2f)
    val size = if (icon == null || landing == null || icon.width == 0) 1.12f else landing.width() / (icon.width * MARK)
    ValueAnimator.ofFloat(0f, 1f).apply {
        duration = if (landing == null) 220L else 420L
        interpolator = null
        addUpdateListener {
            val time = it.animatedFraction
            val moved = Emphasized.getInterpolation(time)
            page?.alpha = (255 * (1f - time * 2f).coerceIn(0f, 1f)).toInt()
            icon?.run {
                translationX = dx * moved; translationY = dy * moved
                scaleX = 1f + (size - 1f) * moved; scaleY = scaleX
                // The button is there to take over as the mark reaches it.
                alpha = if (landing == null) 1f - time else ((1f - time) / 0.3f).coerceIn(0f, 1f)
            }
        }
        addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) = splash.remove()
        })
        start()
    }
}
