package com.gregmking.modemade.design.oneui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.AppStyledText
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.PlayerAction
import com.gregmking.modemade.design.api.UiSlot

@Composable
internal fun OneUiFloating(modifier: Modifier, corner: Dp, content: UiSlot) {
    val c = Modemade.tokens.colors
    val shape = RoundedCornerShape(corner)
    CompositionLocalProvider(LocalOneUiInk provides c.onSurface, LocalOneUiFill provides c.surface) {
        Box(modifier.shadow(8.dp, shape, ambientColor = Color(0x59141428), spotColor = Color(0x59141428)).oneUiGlass(shape)) { content() }
    }
}

/** A capsule of signs with their names. In large text the names would be cut, and are only spoken. */
@Composable
internal fun OneUiArticleToolbar(listen: PlayerAction?, actions: List<PlayerAction>, modifier: Modifier) = OneUiFloating(modifier.padding(horizontal = 32.dp).widthIn(max = 380.dp).fillMaxWidth(), 33.dp) {
    val named = LocalDensity.current.fontScale < 1.3f
    Row(Modifier.fillMaxWidth().padding(5.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        for (action in listOfNotNull(listen) + actions) OneUiClickable(action.onClick, Modifier.weight(1f).heightIn(min = 56.dp)
            .then(action.checked?.let { on -> Modifier.semantics { toggleableState = ToggleableState(on) } } ?: Modifier), action.enabled, RoundedCornerShape(28.dp), description = action.label) {
            Column(Modifier.clearAndSetSemantics {}, Arrangement.spacedBy(3.dp), Alignment.CenterHorizontally) {
                OneUiSymbol(action.symbol, modifier = Modifier.size(23.dp))
                if (named) AppStyledText(action.name, Modemade.tokens.typography.caption.copy(fontSize = 12.sp, lineHeight = 15.sp, fontWeight = FontWeight.SemiBold), color = LocalOneUiInk.current, maxLines = 1)
            }
        }
    }
}
