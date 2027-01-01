package com.gregmking.modemade.design.api

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/** The color of text and icons where this is drawn. */
val Modemade.ink: Color
    @Composable @ReadOnlyComposable get() = skin.ink

/**
 * Text in a [style] of its own, for the few big pieces of type a page is built around. [spill] lets a digit
 * taller than its line show whole, for one short line that's known to fit.
 */
@Composable
fun AppStyledText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    align: TextAlign? = null,
    spill: Boolean = false,
) {
    val ink = Modemade.ink
    BasicText(text, modifier, style.copy(color = color.takeOrElse { ink }, textAlign = align ?: style.textAlign),
        maxLines = maxLines, overflow = if (spill) TextOverflow.Visible else if (maxLines == Int.MAX_VALUE) TextOverflow.Clip else TextOverflow.Ellipsis,
        softWrap = !spill)
}

/** A chapter for a progress bar, by where it starts. */
data class SeekChapter(val start: Float, val title: String)

/**
 * One of the player's supplemental controls. [checked] is null for one that opens something.
 * [value] is what it is set to, in a word ("On", "1.5×"), for a skin that writes it out.
 */
data class PlayerAction(val label: String, val symbol: UiSymbol, val onClick: () -> Unit, val checked: Boolean? = null,
    val value: String? = null, val enabled: Boolean = true, val name: String = label, val showValue: Boolean = false)

/** The row of controls under the player's main buttons. */
@Composable
fun AppPlayerActions(actions: List<PlayerAction>, modifier: Modifier = Modifier) = Modemade.skin.PlayerActions(actions, modifier)

/** Like or follow. [label] says what a tap does. */
@Composable
fun AppLikeButton(liked: Boolean, label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) =
    Modemade.skin.LikeButton(liked, label, onClick, modifier, enabled)

/** Play or pause on its own, away from the player's main row. [modifier] sets its size; [icon] is the sign's. */
@Composable
fun AppPlayButton(playing: Boolean, label: String, onToggle: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, icon: Dp = 24.dp) =
    Modemade.skin.PlayButton(playing, label, onToggle, modifier, enabled, icon)

/**
 * Two or three icon buttons joined into one piece, for the top of a player or page. [tinted] is for a page
 * in a cover's colors, where they take its tint; without it they stand out from a picture behind them.
 */
@Composable
fun AppIconGroup(actions: List<PlayerAction>, modifier: Modifier = Modifier, tinted: Boolean = false) = Modemade.skin.IconGroup(actions, modifier, tinted)

/**
 * A cover for something that has none, drawn from [title] alone: the same title always gets the
 * same cover, on every device.
 */
@Composable
fun AppMadeUpCover(title: String, modifier: Modifier = Modifier) = Modemade.skin.MadeUpCover(title, modifier)

/** The number at the start of a row. The row being played may show a sign of sound instead; say so in the row's own state. */
@Composable
fun AppRowNumber(number: Int, current: Boolean, playing: Boolean, modifier: Modifier = Modifier) = Modemade.skin.RowNumber(number, current, playing, modifier)

/** The outline of a person's picture, [index]th in its row. */
@Composable
fun appPortraitShape(index: Int = 0): Shape = Modemade.skin.portraitShape(index)

/** What will be on a page that is empty now: records, shows, or a list of things in order. */
enum class EmptyScene { Library, Shows, Queue }

/** What a setting is about, told by the color behind its icon. A skin in one color ignores it. */
enum class SettingTone { Accent, Warm, Cool, Green, Neutral }

/** A word under the column [at] of a chart. */
data class ChartLabel(val at: Int, val text: String)

/** An empty page: the skin draws the [scene] its own way. [mark] is the app's own color, the one its icon has. */
@Composable
fun AppEmptyPage(
    title: String,
    detail: String,
    action: LabeledAction?,
    scene: EmptyScene,
    modifier: Modifier = Modifier,
    mark: Color = Color.Unspecified,
) = Modemade.skin.EmptyPage(title, detail, action, modifier, mark, scene)

/** The shape behind an icon at the start of a setting. */
@Composable
fun AppSettingBadge(tone: SettingTone = SettingTone.Accent, modifier: Modifier = Modifier, content: UiSlot) =
    Modemade.skin.SettingBadge(tone, modifier, content)

/** A [symbol] in an [AppSettingBadge]. */
@Composable
fun AppSettingIcon(symbol: UiSymbol, tone: SettingTone = SettingTone.Accent, modifier: Modifier = Modifier) =
    AppSettingBadge(tone, modifier) { AppSymbol(symbol) }

/** The app itself, at the top of its settings. [mark] fills the space it is given: use [AppIconMark]. [tag] is decoration, never read out, and not every skin shows it. */
@Composable
fun AppAboutCard(
    name: String,
    version: String,
    mark: UiSlot,
    modifier: Modifier = Modifier,
    summary: String? = null,
) = Modemade.skin.AboutCard(name, version, summary, mark, modifier)

/** Choosing a theme from small pictures of it. [labels] are in the order of [ThemeMode]. */
@Composable
fun AppThemePreview(
    mode: ThemeMode,
    onMode: (ThemeMode) -> Unit,
    labels: List<String>,
    modifier: Modifier = Modifier,
) = Modemade.skin.ThemePreview(mode, onMode, labels, modifier)

/** A chart with one column per value. [highlight] is the column to point out. [color] is the app's own, for a skin that draws in it. TalkBack hears [description] instead of the picture and its [labels]. */
@Composable
fun AppStatsChart(
    values: List<Long>,
    highlight: Int?,
    labels: List<ChartLabel>,
    description: String,
    modifier: Modifier = Modifier,
    height: Dp = 110.dp,
    color: Color = Color.Unspecified,
) = Modemade.skin.StatsChart(values, highlight, labels, description, modifier, height, color)

/** The app's launcher icon, cut the way a launcher cuts it: [foreground] is drawn half as large again as the space, which shows its middle. */
@Composable
fun AppIconMark(foreground: Painter, background: Color, modifier: Modifier = Modifier) = AppIconMark(foreground, ColorPainter(background), modifier)

/** The same, for an icon whose [background] is a drawing. */
@Composable
fun AppIconMark(foreground: Painter, background: Painter, modifier: Modifier = Modifier) =
    Canvas(modifier.fillMaxSize().clipToBounds()) {
        val whole = Size(size.width * 1.5f, size.height * 1.5f)
        translate((size.width - whole.width) / 2, (size.height - whole.height) / 2) {
            with(background) { draw(whole) }
            with(foreground) { draw(whole) }
        }
    }

/** The words under a chart of [count] columns, each centered on its own column and kept inside the chart. One that would touch the word before it is left out. For skins to draw [AppStatsChart] with. */
@Composable
fun ChartLabels(labels: List<ChartLabel>, count: Int, modifier: Modifier = Modifier, text: @Composable (ChartLabel) -> Unit) =
    Layout({ labels.forEach { text(it) } }, modifier.fillMaxWidth()) { words, constraints ->
        val placed = words.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
        layout(constraints.maxWidth, placed.maxOfOrNull { it.height } ?: 0) {
            var taken = 0
            placed.forEachIndexed { i, word ->
                val middle = constraints.maxWidth * (labels[i].at + 0.5f) / count.coerceAtLeast(1)
                val x = (middle - word.width / 2f).roundToInt().coerceIn(0, (constraints.maxWidth - word.width).coerceAtLeast(0))
                if (i > 0 && x < taken) return@forEachIndexed
                word.placeRelative(x, 0)
                taken = x + word.width + 4.dp.roundToPx()
            }
        }
    }

/** How loud something is, moving. [level] is read while drawing. Decorative: say what is happening in text. */
@Composable
fun AppLevelMeter(level: () -> Float, active: Boolean, modifier: Modifier = Modifier, height: Dp = 48.dp, color: Color = Color.Unspecified) =
    Modemade.skin.LevelMeter(level, active, modifier, height, color)

/** A stable hash of a title; skins pick a made-up cover's shape and color from its bits. */
fun titleHash(title: String): Int {
    var h = 2166136261L.toInt()
    for (c in title) { h = (h xor c.code) * 16777619 }
    h = (h xor (h ushr 15)) * 2246822507L.toInt()
    h = (h xor (h ushr 13)) * 3266489909L.toInt()
    return h xor (h ushr 16)
}

/** Up to two initials, without the small words, quotes or emoji. A title of nothing but small words keeps them. */
fun titleInitials(title: String): String {
    val words = title.split(' ', ',', '\t').mapNotNull { word -> word.dropWhile { !it.isLetterOrDigit() }.ifEmpty { null } }
    return words.filter { it.lowercase() !in SmallWords }.ifEmpty { words }.take(2).joinToString("") { it.first().uppercase() }
}

private val SmallWords = setOf("the", "of", "and", "&", "a", "an")
