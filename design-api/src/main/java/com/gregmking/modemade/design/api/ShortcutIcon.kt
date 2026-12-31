package com.gregmking.modemade.design.api

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Icon
import androidx.annotation.DrawableRes

private const val SIZE_PX = 108

/** [icon] for a shortcut on the app's icon, in the skin's colors for widgets, as the launcher has no theme to give it. */
fun UiSkin.shortcutIcon(context: Context, @DrawableRes icon: Int): Icon {
    val bitmap = Bitmap.createBitmap(SIZE_PX, SIZE_PX, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(context.getColor(widgetColors.accent))
    context.getDrawable(icon)?.mutate()?.let { drawable ->
        drawable.setTint(context.getColor(widgetColors.onAccent))
        val pad = (SIZE_PX * 0.30f).toInt()
        drawable.setBounds(pad, pad, SIZE_PX - pad, SIZE_PX - pad)
        drawable.draw(canvas)
    }
    return Icon.createWithAdaptiveBitmap(bitmap)
}
