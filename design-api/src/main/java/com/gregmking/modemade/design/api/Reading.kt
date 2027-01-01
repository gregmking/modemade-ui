package com.gregmking.modemade.design.api

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

enum class ReadingFont { Sans, Serif, Mono }
enum class ReadingSpacing(internal val line: Float) { Tight(1.42f), Normal(1.62f), Wide(1.86f) }
enum class ReadingPage { Automatic, Light, Sepia, Dark }

/** How someone likes to read. [size] is a step up to [LARGEST], on top of the phone's own text size. */
data class ReadingLook(val font: ReadingFont = ReadingFont.Sans, val size: Int = 2, val spacing: ReadingSpacing = ReadingSpacing.Normal, val page: ReadingPage = ReadingPage.Automatic) {
    internal val scale get() = SCALES[size.coerceIn(0, LARGEST)]

    companion object {
        private val SCALES = floatArrayOf(0.85f, 0.92f, 1f, 1.12f, 1.25f, 1.42f, 1.6f)
        val LARGEST = SCALES.size - 1
    }
}

class ReadingFonts(val serif: FontFamily, val mono: FontFamily)

/** The colors of an article. Everything around it keeps those of the skin. */
internal class ReadingColors(val page: Color, val ink: Color, val quiet: Color, val accent: Color, val raised: Color, val line: Color, val mark: Color)

internal val Sepia = ReadingColors(page = Color(0xFFF4E8D2), ink = Color(0xFF4A3A22), quiet = Color(0xFF6B5A3E), accent = Color(0xFF7A4508), raised = Color(0xFFE9DABD), line = Color(0xFFD8C6A3), mark = Color(0xFFECCB8F))

private val LocalReadingColors = staticCompositionLocalOf<ReadingColors?> { null }

internal val readingColors: ReadingColors
    @Composable get() = LocalReadingColors.current ?: Modemade.tokens.colors.let {
        ReadingColors(it.page, it.onPage, it.secondaryText, it.accent, it.surface, it.line, it.accent.copy(alpha = 0.24f))
    }

/**
 * A page to read on, in the colors chosen for it. Put the article and all that floats over it inside.
 * [isCard] sets it off from the page it lies on, beside a list on a wide screen.
 */
@Composable
fun AppReadingPage(page: ReadingPage, modifier: Modifier = Modifier, isCard: Boolean = false, content: UiSlot) {
    val mode = when (page) { ReadingPage.Automatic -> LocalThemeMode.current; ReadingPage.Dark -> ThemeMode.Dark; else -> ThemeMode.Light }
    val sepia = Sepia.takeIf { page == ReadingPage.Sepia }
    // Always the same tree, so that an article keeps its place when its colors change.
    ModemadeTheme(Modemade.skin, mode, LocalDynamicColor.current) {
        val own = sepia ?: if (isCard) Modemade.tokens.colors.let { ReadingColors(it.row, it.onSurface, it.secondaryText, it.accent, it.raised, it.line, it.accent.copy(alpha = 0.24f)) } else null
        CompositionLocalProvider(LocalReadingColors provides own) {
            AppSurface(modifier, SurfaceTone.Page) { Box(Modifier.fillMaxSize().background(own?.page ?: Color.Transparent)) { content() } }
        }
    }
}

/** The app's words for [AppReadingLook]. [fonts], [spacings] and [pages] follow the order of their choices. */
class ReadingLookWords(val fonts: List<String>, val size: String, val spacing: String, val spacings: List<String>, val page: String, val pages: List<String>)

/** Everything about how articles look, each applied at once. Goes in an [AppPanel]. */
@Composable
fun AppReadingLook(look: ReadingLook, onLook: (ReadingLook) -> Unit, words: ReadingLookWords, modifier: Modifier = Modifier) {
    val fonts: UiSlot = {
        Row(Modifier.fillMaxWidth().selectableGroup(), Arrangement.spacedBy(8.dp)) {
            for (font in ReadingFont.entries) FontTile(font, words.fonts[font.ordinal], look.font == font) { onLook(look.copy(font = font)) }
        }
    }
    val size: UiSlot = {
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
            val letter = Modemade.tokens.typography.label
            // They only show what the ends of the line do.
            AppStyledText("A", letter.copy(fontSize = 15.sp), Modifier.clearAndSetSemantics {})
            AppSlider(look.size / ReadingLook.LARGEST.toFloat(), words.size, { at ->
                val step = (at * ReadingLook.LARGEST).roundToInt()
                if (step != look.size) onLook(look.copy(size = step))
            }, Modifier.weight(1f))
            AppStyledText("A", letter.copy(fontSize = 25.sp, lineHeight = 30.sp), Modifier.clearAndSetSemantics {})
        }
    }
    val spacing: UiSlot = { Named(words.spacing) { AppSegmented(words.spacings, look.spacing.ordinal, { onLook(look.copy(spacing = ReadingSpacing.entries[it])) }, Modifier.fillMaxWidth()) } }
    val pages: UiSlot = {
        Named(words.page) {
            // Large names need more room than a quarter of a phone.
            val across = if (LocalDensity.current.fontScale < 1.5f) ReadingPage.entries.size else 2
            Column(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp)) {
                for (row in ReadingPage.entries.chunked(across)) Row(Modifier.fillMaxWidth()) {
                    for (page in row) PageSwatch(page, words.pages[page.ordinal], look.page == page) { onLook(look.copy(page = page)) }
                }
            }
        }
    }
    val all = listOf(fonts, size, spacing, pages)
    if (Modemade.decisions.articles.groupedSettings) AppRowGroup(*all.map<UiSlot, GroupRow> { part -> { AppContentRow(it) { Box(Modifier.weight(1f)) { part() } } } }.toTypedArray(), modifier = modifier)
    else Column(modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp)) { for (part in all) part() }
}

@Composable
private fun Named(name: String, content: UiSlot) = Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
    AppStyledText(name, Modemade.tokens.typography.supporting.copy(fontWeight = FontWeight.Medium), color = Modemade.tokens.colors.secondaryText)
    content()
}

@Composable
internal fun fontOf(font: ReadingFont): FontFamily? = when (font) {
    ReadingFont.Sans -> Modemade.tokens.typography.body.fontFamily
    ReadingFont.Serif -> Modemade.skin.readingFonts.serif
    ReadingFont.Mono -> Modemade.skin.readingFonts.mono
}

@Composable
private fun RowScope.FontTile(font: ReadingFont, name: String, selected: Boolean, onSelect: () -> Unit) {
    val c = Modemade.tokens.colors
    val outlined = Modemade.decisions.articles.outlinedChoice
    val shape = RoundedCornerShape(16.dp)
    val ink = if (selected && !outlined) c.onAccent else c.onRaised
    Column(
        Modifier.weight(1f).clip(shape).background(if (selected && !outlined) c.accent else c.raised).then(if (selected && outlined) Modifier.border(2.dp, c.accent, shape) else Modifier)
            .selectable(selected, role = Role.RadioButton, onClick = onSelect).heightIn(min = 72.dp).padding(horizontal = 4.dp, vertical = 10.dp),
        Arrangement.spacedBy(2.dp, Alignment.CenterVertically), Alignment.CenterHorizontally,
    ) {
        AppStyledText("Aa", Modemade.tokens.typography.title.copy(fontFamily = fontOf(font), fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.Medium), Modifier.clearAndSetSemantics {}, ink, 1)
        AppStyledText(name, Modemade.tokens.typography.label.copy(fontSize = 13.sp, lineHeight = 18.sp), color = ink, maxLines = 1)
    }
}

@Composable
private fun RowScope.PageSwatch(page: ReadingPage, name: String, selected: Boolean, onSelect: () -> Unit) {
    val c = Modemade.tokens.colors
    val fill = when (page) {
        ReadingPage.Automatic -> Brush.linearGradient(0f to Color.White, 0.5f to Color.White, 0.5f to Night, 1f to Night)
        ReadingPage.Light -> Brush.linearGradient(listOf(Color.White, Color.White))
        ReadingPage.Sepia -> Brush.linearGradient(listOf(Sepia.page, Sepia.page))
        ReadingPage.Dark -> Brush.linearGradient(listOf(Night, Night))
    }
    Column(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).selectable(selected, role = Role.RadioButton, onClick = onSelect).padding(vertical = 4.dp),
        Arrangement.spacedBy(6.dp), Alignment.CenterHorizontally) {
        Box(Modifier.size(52.dp).border(2.dp, if (selected) c.accent else Color.Transparent, CircleShape).padding(4.dp).clip(CircleShape).background(fill).border(1.dp, c.outline, CircleShape))
        AppStyledText(name, Modemade.tokens.typography.label.copy(fontSize = 13.sp, lineHeight = 18.sp), color = if (selected) Modemade.ink else c.secondaryText, align = TextAlign.Center)
    }
}

private val Night = Color(0xFF1B1B1E)

/** What can be done with the article on the page. [listen] is the main one. It floats, so leave room for it under the text. */
@Composable
fun AppArticleToolbar(actions: List<PlayerAction>, modifier: Modifier = Modifier, listen: PlayerAction? = null) = Modemade.skin.ArticleToolbar(listen, actions, modifier)

/**
 * Takes the place of [AppArticleToolbar] while an article is read aloud. [elapsed] and [total] are about how long, since
 * only the voice knows. [speedValue] is what it is set to, and [previous] and [next] go by paragraphs.
 */
@Composable
fun AppReadingPlayer(
    playing: Boolean, toggleLabel: String, onToggle: () -> Unit,
    progress: () -> Float, progressLabel: String, elapsed: String, total: String,
    previous: LabeledAction, next: LabeledAction, speed: LabeledAction, speedValue: String, close: LabeledAction,
    modifier: Modifier = Modifier,
) = Modemade.skin.Floating(modifier.widthIn(max = 480.dp).fillMaxWidth(), 30.dp) {
    Column(Modifier.padding(horizontal = 10.dp).padding(top = 16.dp, bottom = 10.dp)) {
        val time = Modemade.tokens.typography.numeric.copy(fontSize = 13.sp, lineHeight = 18.sp)
        Row(Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, bottom = 8.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            AppStyledText(elapsed, time)
            AppReadingProgress(progress, Modifier.weight(1f), label = progressLabel)
            AppStyledText(total, time)
        }
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            SpeedButton(speed, speedValue)
            AppIconButton(UiSymbol.Previous, previous.label, previous.onClick, enabled = previous.enabled)
            AppPlayButton(playing, toggleLabel, onToggle, Modifier.size(64.dp), icon = 28.dp)
            AppIconButton(UiSymbol.Next, next.label, next.onClick, enabled = next.enabled)
            AppIconButton(UiSymbol.Close, close.label, close.onClick)
        }
    }
}

@Composable
private fun SpeedButton(speed: LabeledAction, value: String) = Box(
    Modifier.clip(CircleShape).clickable(speed.enabled, role = Role.Button, onClick = speed.onClick).semantics { contentDescription = speed.label; stateDescription = value }.sizeIn(minWidth = 52.dp, minHeight = 48.dp).padding(horizontal = 6.dp), Alignment.Center,
) { AppStyledText(value, Modemade.tokens.typography.numeric.copy(fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold), Modifier.clearAndSetSemantics {}, maxLines = 1) }
