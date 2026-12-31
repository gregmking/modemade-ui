package com.gregmking.modemade.design.material

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.view.animation.PathInterpolator
import android.window.SplashScreenView

private val Emphasized = PathInterpolator(0.2f, 0f, 0f, 1f)

/** The launch mark swells a little and is gone. */
internal fun swellLaunchMark(splash: SplashScreenView) {
    val icon = splash.iconView
    val page = splash.background?.mutate()
    ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 220L
        interpolator = null
        addUpdateListener {
            val time = it.animatedFraction
            page?.alpha = (255 * (1f - time * 2f).coerceIn(0f, 1f)).toInt()
            icon?.run {
                scaleX = 1f + 0.12f * Emphasized.getInterpolation(time); scaleY = scaleX
                alpha = 1f - time
            }
        }
        addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) = splash.remove()
        })
        start()
    }
}
