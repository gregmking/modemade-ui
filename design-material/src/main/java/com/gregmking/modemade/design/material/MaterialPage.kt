package com.gregmking.modemade.design.material

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.FieldsInView
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.UiSlot
import com.gregmking.modemade.design.api.UiSymbol

/** A page's large name shrinks into its bar as the page scrolls. A step of setup has its progress in the bar instead. The app's first page has no bar, and any button beside its name. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MaterialPage(title: String, backLabel: String, onBack: (() -> Unit)?, modifier: Modifier, foot: (@Composable ColumnScope.() -> Unit)?,
    above: UiSlot?, aside: UiSlot?, titleStyle: TextStyle, content: @Composable ColumnScope.() -> Unit) {
    val page = Modemade.tokens.colors.page
    val tight = LocalDensity.current.fontScale >= 1.5f || LocalConfiguration.current.screenHeightDp < 480
    val top = WindowInsets.safeDrawing.only(WindowInsetsSides.Top)
    val back: UiSlot = { onBack?.let { MaterialIconButton(UiSymbol.Back, backLabel, it, Modifier, true, null, false, Modifier) } }
    val scroll = if (onBack != null && aside == null) TopAppBarDefaults.exitUntilCollapsedScrollBehavior() else null
    val step = onBack != null && aside != null
    Box(modifier.fillMaxSize().background(page).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)).imePadding(), Alignment.TopCenter) {
        CompositionLocalProvider(LocalContentColor provides Modemade.tokens.colors.onPage) {
            Column(Modifier.widthIn(max = 640.dp).fillMaxSize().then(if (scroll == null) Modifier else Modifier.nestedScroll(scroll.nestedScrollConnection))) {
                if (scroll != null) LargeFlexibleTopAppBar(title = { Text(title, Modifier.semantics { heading() }) }, navigationIcon = back, windowInsets = top,
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = page, scrolledContainerColor = page), scrollBehavior = scroll)
                else if (step) Row(Modifier.windowInsetsPadding(top).fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    back()
                    Box(Modifier.weight(1f).padding(horizontal = 12.dp)) { aside?.invoke() }
                }
                FieldsInView { Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).then(if (scroll == null && !step) Modifier.windowInsetsPadding(top) else Modifier)
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp).then(if (foot == null || tight) Modifier.navigationBarsPadding() else Modifier),
                    Arrangement.spacedBy(16.dp)) {
                    above?.invoke()
                    val inset = Modemade.tokens.spacing.textInset
                    if (scroll == null) Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        val first = !step && above == null
                        Text(title, Modifier.weight(1f).padding(horizontal = if (first) 8.dp else inset, vertical = 4.dp).semantics { heading() }, style = if (first) tabTitle else titleStyle)
                        if (!step) aside?.invoke()
                    }
                    content()
                    if (foot != null && tight) Column(verticalArrangement = Arrangement.spacedBy(8.dp), content = foot)
                } }
                if (foot != null && !tight) Column(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 16.dp).navigationBarsPadding(),
                    Arrangement.spacedBy(8.dp), content = foot)
            }
        }
    }
}
