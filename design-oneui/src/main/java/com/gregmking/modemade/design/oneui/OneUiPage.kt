package com.gregmking.modemade.design.oneui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.*

/** The name of a page stands large in the middle, or smaller at the side where the way around the app is beside it. Once it has scrolled away it is beside the back button, which stays. */
@Composable
internal fun OneUiPage(title: String, backLabel: String, onBack: (() -> Unit)?, modifier: Modifier, foot: (@Composable ColumnScope.() -> Unit)?,
    above: UiSlot?, aside: UiSlot?, titleStyle: TextStyle, content: @Composable ColumnScope.() -> Unit) {
    val spacing = Modemade.tokens.spacing
    val tight = LocalDensity.current.fontScale >= 1.5f || LocalConfiguration.current.screenHeightDp < 480
    val beside = LocalPageBeside.current
    val scroll = rememberScrollState()
    var end by remember { mutableIntStateOf(Int.MAX_VALUE) }
    val away by remember { derivedStateOf { scroll.value >= end } }
    val shown by animateFloatAsState(if (away) 1f else 0f, eased(150), label = "title")
    // Where the buttons scroll along, so would the page's quieter words, over the light.
    val light = LocalOneUiLight.current.takeUnless { tight }
    Box(modifier.fillMaxSize().background(Modemade.tokens.colors.page).then(if (light == null) Modifier else Modifier.lit(light)).windowInsetsPadding(WindowInsets.safeDrawing), Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxSize()) {
            Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = spacing.page), verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) OneUiIconButton(UiSymbol.Back, backLabel, onBack, Modifier, true, null, Modifier)
                // Only a picture: the page's own title is the one that is read out.
                OneUiText(title, Modifier.weight(1f).padding(horizontal = 8.dp).graphicsLayer { alpha = shown }.clearAndSetSemantics {}, TextRole.Headline, maxLines = 1)
                aside?.invoke()
            }
            FieldsInView {
                Column(Modifier.weight(1f).verticalScroll(scroll).padding(horizontal = spacing.page).padding(bottom = 16.dp), Arrangement.spacedBy(16.dp)) {
                    above?.invoke()
                    AppStyledText(title, if (beside) Modemade.tokens.typography.headline.copy(fontSize = 24.sp, lineHeight = 30.sp) else titleStyle, Modifier.fillMaxWidth().onPlaced { end = (it.positionInParent().y + it.size.height).toInt() }
                        .padding(horizontal = spacing.textInset).padding(top = 12.dp, bottom = if (beside) 0.dp else 8.dp).semantics { heading() }, align = if (beside) TextAlign.Start else TextAlign.Center)
                    content()
                    if (foot != null && tight) Column(verticalArrangement = Arrangement.spacedBy(8.dp), content = foot)
                }
            }
            if (foot != null && !tight) Column(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 16.dp), Arrangement.spacedBy(8.dp), content = foot)
        }
    }
}
