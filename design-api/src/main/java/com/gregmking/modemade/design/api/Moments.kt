package com.gregmking.modemade.design.api

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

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

/** The kind of empty page, so each skin can draw a matching picture. */
enum class EmptyScene { Default, Library, Shows, Queue, Search }

/** Semantic color category for a setting's icon badge; skins that stay monochrome ignore the hue. */
enum class SettingTone { Accent, Warm, Cool, Green, Neutral }

/** The way a skin plays an empty page: a drawing about its own material, never a stock picture. [mark] is the app's own color, the one its icon has. */
@Composable
fun AppEmptyPage(
    title: String,
    detail: String,
    action: LabeledAction?,
    modifier: Modifier = Modifier,
    mark: Color = Color.Unspecified,
    scene: EmptyScene = EmptyScene.Default,
) = Modemade.skin.EmptyPage(title, detail, action, modifier, mark, scene)

/** A skin-styled badge framing an icon in Settings (tonal circle on Pixel, hairline ring on Nothing). */
@Composable
fun AppSettingBadge(tone: SettingTone = SettingTone.Accent, modifier: Modifier = Modifier, content: UiSlot) =
    Modemade.skin.SettingBadge(tone, modifier, content)

/** A [UiSymbol] inside a skin-styled [AppSettingBadge]. */
@Composable
fun AppSettingIcon(symbol: UiSymbol, tone: SettingTone = SettingTone.Accent, modifier: Modifier = Modifier) =
    AppSettingBadge(tone, modifier) { AppSymbol(symbol) }

/** Branded About header at the top of Settings: app mark, name, summary, version and optional hardware tag. */
@Composable
fun AppAboutCard(
    name: String,
    version: String,
    mark: UiSlot,
    modifier: Modifier = Modifier,
    summary: String? = null,
    tag: String = "",
) = Modemade.skin.AboutCard(name, version, summary, tag, mark, modifier)

/** Visual theme mode picker (System / Light / Dark) with live skin-native preview tiles. [labels] must match [ThemeMode.entries] order. */
@Composable
fun AppThemePreview(
    mode: ThemeMode,
    onMode: (ThemeMode) -> Unit,
    labels: List<String>,
    modifier: Modifier = Modifier,
) = Modemade.skin.ThemePreview(mode, onMode, labels, modifier)

/** A skin-native bar or dot-column chart for listening statistics. */
@Composable
fun AppStatsChart(
    values: List<Long>,
    highlight: Int?,
    labels: List<String>,
    description: String,
    modifier: Modifier = Modifier,
    height: Dp = 110.dp,
) = Modemade.skin.StatsChart(values, highlight, labels, description, modifier, height)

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
