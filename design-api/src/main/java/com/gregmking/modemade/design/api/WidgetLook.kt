package com.gregmking.modemade.design.api

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.Icon
import android.os.Build
import android.util.LruCache
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup
import android.widget.RemoteViews
import androidx.annotation.ColorRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.edit
import androidx.core.graphics.applyCanvas
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import java.io.File
import kotlin.math.roundToInt

/** A cover as a player's widget shows it, with the colors the skin takes from it, if it takes any. */
class WidgetLook(val whole: Bitmap, val row: Bitmap, val large: Bitmap, val light: WidgetPalette?, val dark: WidgetPalette?)

private const val WHOLE_DP = 176
private const val ROW_DP = 80

/** Android refuses a widget whose pictures take more than one and a half screens, over all its sizes together. */
private const val LARGE_PX = 720

/** The covers last shown in one app's widget, ready to draw again. Not for the main thread. */
class WidgetLooks(private val skin: UiSkin, private val place: WidgetCover) {
    private val recent = LruCache<String, WidgetLook>(2)

    fun load(context: Context, file: File): WidgetLook? {
        val density = context.resources.displayMetrics.density
        val key = "${file.path}|${file.lastModified()}|$density"
        recent.get(key)?.let { return it }
        return skin.widgetLook(widgetCoverFile(file) ?: return null, place, density).also { recent.put(key, it) }
    }
}

/** The picture in [file], no smaller than [least] pixels where it was that large, and not much larger. Null when it can't be read. */
fun widgetCoverFile(file: File, least: Int = LARGE_PX): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.path, bounds)
    val shortest = minOf(bounds.outWidth, bounds.outHeight)
    if (shortest <= 0) return null
    var sample = 1
    while (shortest / (sample * 2) >= least) sample *= 2
    return BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = sample })
}

/** [cover] for every size of a widget. [place] is what it is as the whole of one. */
fun UiSkin.widgetLook(cover: Bitmap, place: WidgetCover, density: Float): WidgetLook = WidgetLook(
    whole = widgetCover(cover, (WHOLE_DP * density).roundToInt(), place, density),
    row = widgetCover(cover, (ROW_DP * density).roundToInt(), WidgetCover.Row, density),
    large = cover.squared(),
    light = widgetPalette(cover, dark = false),
    dark = widgetPalette(cover, dark = true),
)

private fun Bitmap.squared(): Bitmap {
    val side = minOf(width, height)
    val square = if (width == height) this else Bitmap.createBitmap(this, (width - side) / 2, (height - side) / 2, side, side)
    return if (side <= LARGE_PX) square else square.scale(LARGE_PX, LARGE_PX)
}

/** The mark of a site as [AppSiteMark] has it, [dp] wide, for a widget: its [icon], or its letter in [type]. */
fun UiSkin.widgetSiteMark(name: String, icon: Bitmap?, dp: Int, density: Float, type: Typeface = Typeface.DEFAULT_BOLD): Bitmap {
    val size = dp * density
    val mark = createBitmap(size.roundToInt(), size.roundToInt())
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    val corner = size * decisions.articles.markCorner / 100
    mark.applyCanvas {
        clipPath(Path().apply { addRoundRect(0f, 0f, size, size, corner, corner, Path.Direction.CW) })
        drawColor(if (icon == null) siteColor(name).toArgb() else android.graphics.Color.WHITE)
        if (icon != null) drawBitmap(icon, null, RectF(0f, 0f, size, size), paint) else {
            paint.apply { color = android.graphics.Color.WHITE; textSize = size * 0.56f; typeface = type; textAlign = Paint.Align.CENTER }
            drawText(siteLetter(name), size / 2, size / 2 - (paint.ascent() + paint.descent()) / 2, paint)
        }
    }
    return mark
}

/**
 * Makes the button [id] as tall as the row it's in, for a widget that is one low cell, with [icon] dp around its icon.
 * It becomes as wide as it is tall, for which its layout needs adjustViewBounds, unless it's [narrow] and keeps its width.
 */
fun RemoteViews.fitButton(id: Int, density: Float, icon: Int = 15, narrow: Boolean = false) {
    // Neither is a length, which Android wants told apart by the unit.
    setViewLayoutHeight(id, ViewGroup.LayoutParams.MATCH_PARENT.toFloat(), TypedValue.COMPLEX_UNIT_PX)
    if (!narrow) setViewLayoutWidth(id, ViewGroup.LayoutParams.WRAP_CONTENT.toFloat(), TypedValue.COMPLEX_UNIT_PX)
    val around = (icon * density).roundToInt()
    setViewPadding(id, if (narrow) 0 else around, around, if (narrow) 0 else around, around)
}

/** A skin's own colors for widgets, as resources, which Android reads again when the theme or the wallpaper changes. */
class WidgetColors(
    @param:ColorRes val title: Int, @param:ColorRes val text: Int,
    @param:ColorRes val accent: Int, @param:ColorRes val onAccent: Int,
    @param:ColorRes val quiet: Int, @param:ColorRes val onQuiet: Int,
    @param:ColorRes val rest: Int, @param:ColorRes val now: Int,
)

/** What a color in a widget is for. */
enum class WidgetRole(internal val own: (WidgetColors) -> Int, internal val cover: (WidgetPalette) -> Color) {
    Title({ it.title }, { it.title }),
    Text({ it.text }, { it.text }),
    Accent({ it.accent }, { it.accent }),
    OnAccent({ it.onAccent }, { it.onAccent }),
    Quiet({ it.quiet }, { it.quiet }),
    OnQuiet({ it.onQuiet }, { it.onQuiet }),
}

/**
 * The colors to draw progress in, in the light or the [dark], whichever the phone is in now: a widget is given
 * both, and Android shows the one that fits. They're the cover's, or the skin's own where it takes none.
 */
fun UiSkin.widgetInk(context: Context, look: WidgetLook?, dark: Boolean): WidgetInk {
    (if (dark) look?.dark else look?.light)?.let { return it.ink }
    val night = if (dark) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
    val themed = context.createConfigurationContext(Configuration(context.resources.configuration).apply {
        uiMode = uiMode and Configuration.UI_MODE_NIGHT_MASK.inv() or night
    })
    fun color(id: Int) = Color(themed.getColor(id))
    return WidgetInk(played = color(widgetColors.accent), rest = color(widgetColors.rest), now = color(widgetColors.now))
}

/** Shows [light] or [dark] in an image view, whichever the phone is in. */
fun RemoteViews.setPictures(id: Int, light: Bitmap, dark: Bitmap) =
    setIcon(id, "setImageIcon", Icon.createWithBitmap(light), Icon.createWithBitmap(dark))

/** Shows [picture] in [art], or the views [instead] of it while there is none. */
fun RemoteViews.setCover(art: Int, picture: Bitmap?, vararg instead: Int) {
    show(art, picture != null)
    for (id in instead) show(id, picture == null)
    if (picture != null) setImageViewBitmap(art, picture)
}

/**
 * Draws in [id] how far along it is, as a ring [dp] wide around the cover. Hides it, and returns false, where the
 * skin draws none or [dp] is 0. [fraction] is from 0 to 1, or below 0 when there's no telling.
 */
fun RemoteViews.setRing(context: Context, skin: UiSkin, look: WidgetLook?, id: Int, dp: Int, fraction: Float): Boolean {
    val density = context.resources.displayMetrics.density
    fun ring(dark: Boolean) = if (dp == 0) null else skin.widgetRing((dp * density).roundToInt(), density, fraction, skin.widgetInk(context, look, dark))
    val light = ring(dark = false)
    val dark = ring(dark = true)
    val drawn = light != null && dark != null
    show(id, drawn)
    if (light != null && dark != null) setPictures(id, light, dark)
    return drawn
}

/** Draws in [id] how far along it is, [width] by [height] dp. [marks] and [level] are as in [UiSkin.widgetProgress]. */
fun RemoteViews.setProgress(
    context: Context, skin: UiSkin, look: WidgetLook?, id: Int, width: Int, height: Int, fraction: Float,
    level: ((Float) -> Float?)? = null, marks: List<Float> = emptyList(),
) {
    val density = context.resources.displayMetrics.density
    fun picture(dark: Boolean) = skin.widgetProgress((width * density).roundToInt(), (height * density).roundToInt(), density, fraction, skin.widgetInk(context, look, dark), level, marks)
    setPictures(id, picture(dark = false), picture(dark = true))
}

private fun RemoteViews.show(id: Int, visible: Boolean) = setViewVisibility(id, if (visible) View.VISIBLE else View.GONE)

/**
 * From Android 15 the widget picker shows the widget itself, as [views] draws it. Android allows a new one only a few
 * times an hour, so this does nothing until some hours after the last, whose time is kept in [prefs]. It does nothing
 * either when [views] has nothing to show.
 */
inline fun updateWidgetPreview(context: Context, provider: Class<out AppWidgetProvider>, prefs: SharedPreferences, views: () -> RemoteViews?) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return
    val now = System.currentTimeMillis()
    if (now - prefs.getLong(WIDGET_PREVIEW_AT, 0L) in 0 until WIDGET_PREVIEW_EVERY_MS) return
    val drawn = views() ?: return
    if (AppWidgetManager.getInstance(context).setWidgetPreview(ComponentName(context, provider), AppWidgetProviderInfo.WIDGET_CATEGORY_HOME_SCREEN, drawn))
        prefs.edit { putLong(WIDGET_PREVIEW_AT, now) }
}

@PublishedApi internal const val WIDGET_PREVIEW_AT = "preview_at"
@PublishedApi internal const val WIDGET_PREVIEW_EVERY_MS = 6 * 60 * 60 * 1000L

/**
 * Colors the views of a widget from its cover, or from the skin's own where the skin takes none from covers.
 * Every view is always given one: a launcher may reuse the views it drew last.
 */
class WidgetPaint(private val views: RemoteViews, private val skin: UiSkin, look: WidgetLook?) {
    private val light = look?.light
    private val dark = look?.dark

    fun card(id: Int) {
        if (light != null && dark != null) views.setColorStateList(id, GROUND, light.container.list(), dark.container.list())
        else views.setColorStateList(id, GROUND, null)
    }

    fun text(id: Int, role: WidgetRole) {
        if (light != null && dark != null) views.setColorInt(id, "setTextColor", role.cover(light).toArgb(), role.cover(dark).toArgb())
        else views.setColor(id, "setTextColor", role.own(skin.widgetColors))
    }

    fun button(id: Int, ground: WidgetRole, icon: WidgetRole) {
        ground(id, ground)
        icon(id, icon)
    }

    fun ground(id: Int, role: WidgetRole) = tint(id, GROUND, role)

    fun icon(id: Int, role: WidgetRole) = tint(id, "setImageTintList", role)

    private fun tint(id: Int, method: String, role: WidgetRole) {
        if (light != null && dark != null) views.setColorStateList(id, method, role.cover(light).list(), role.cover(dark).list())
        else views.setColorStateList(id, method, role.own(skin.widgetColors))
    }

    private fun Color.list() = ColorStateList.valueOf(toArgb())

    private companion object {
        const val GROUND = "setBackgroundTintList"
    }
}
