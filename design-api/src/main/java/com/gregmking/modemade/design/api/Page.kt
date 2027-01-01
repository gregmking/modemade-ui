package com.gregmking.modemade.design.api

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * A page of text, rows and buttons that scrolls when it has to, for settings and setup. [foot] stays at the
 * bottom of the screen, or follows the rest where that would leave too little room. [aside] stands beside Back, at the
 * end, and [above] over the title. [titleStyle] is for a page whose title is an event of its own.
 */
@Composable
fun AppPage(
    title: String,
    backLabel: String,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    foot: (@Composable ColumnScope.() -> Unit)? = null,
    above: UiSlot? = null,
    aside: UiSlot? = null,
    titleStyle: TextStyle = Modemade.tokens.typography.hero,
    content: @Composable ColumnScope.() -> Unit,
) = Modemade.skin.Page(title, backLabel, onBack, modifier, foot, above, aside, titleStyle, content)

/** True where the way around the app stands beside the page, as a list of its pages. A page that centers its name then starts it at the side, as a smaller one. */
val LocalPageBeside = staticCompositionLocalOf { false }

/** What an [AppPage] is for, right under its name. */
@Composable
fun AppPageIntro(text: String, modifier: Modifier = Modifier) =
    AppStyledText(text, Modemade.tokens.typography.body, modifier.fillMaxWidth().padding(horizontal = Modemade.tokens.spacing.textInset),
        Modemade.tokens.colors.secondaryText, align = if (Modemade.decisions.centeredIntro && !LocalPageBeside.current) TextAlign.Center else null)

/**
 * Around what scrolls on a page. Android only keeps the line being typed above the keyboard. This keeps the rest of the
 * field and the note under it there too. For skins with a page of their own.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FieldsInView(content: @Composable () -> Unit) {
    val under = with(LocalDensity.current) { 88.dp.toPx() }
    val spec = remember(under) {
        object : BringIntoViewSpec {
            override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float =
                super.calculateScrollDistance(offset, size + under.coerceAtMost((containerSize - size).coerceAtLeast(0f)), containerSize)
        }
    }
    CompositionLocalProvider(LocalBringIntoViewSpec provides spec, content = content)
}

@Composable
internal fun DefaultPage(
    title: String, backLabel: String, onBack: (() -> Unit)?, modifier: Modifier, foot: (@Composable ColumnScope.() -> Unit)?,
    above: UiSlot?, aside: UiSlot?, titleStyle: TextStyle, content: @Composable ColumnScope.() -> Unit,
) = AppScaffold(title, emptyList(), 0, {}, modifier, showHeader = false) {
    val spacing = Modemade.tokens.spacing
    val tight = LocalDensity.current.fontScale >= 1.5f || LocalConfiguration.current.screenHeightDp < 480
    Box(Modifier.fillMaxSize().imePadding(), Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 600.dp).fillMaxSize()) {
            FieldsInView { Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = spacing.page, vertical = spacing.normal),
                Arrangement.spacedBy(16.dp),
            ) {
                if (onBack != null || aside != null) Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
                    if (onBack != null) AppIconButton(UiSymbol.Back, backLabel, onBack, filled = true)
                    if (aside != null) Box(Modifier.weight(1f), Alignment.CenterEnd) { aside() }
                }
                above?.invoke()
                AppStyledText(title, titleStyle, Modifier.padding(horizontal = spacing.textInset).padding(top = if (onBack == null) 4.dp else 0.dp).semantics { heading() })
                content()
                if (foot != null && tight) Column(verticalArrangement = Arrangement.spacedBy(spacing.compact), content = foot)
            } }
            if (foot != null && !tight) Column(
                Modifier.fillMaxWidth().padding(horizontal = spacing.page).padding(top = spacing.compact, bottom = spacing.normal),
                Arrangement.spacedBy(spacing.compact), content = foot,
            )
        }
    }
}

/** The first page of an app. A skin without a page of its own for it shows [plain]. The first of [actions] is the one to take. */
@Composable
fun AppWelcomePage(symbol: UiSymbol, title: String, detail: String, actions: List<LabeledAction>, plain: UiSlot) =
    Modemade.skin.WelcomePage(symbol, title, detail, actions, plain)
