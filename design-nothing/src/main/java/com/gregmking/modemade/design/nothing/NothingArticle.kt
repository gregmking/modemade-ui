package com.gregmking.modemade.design.nothing

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.PlayerAction
import com.gregmking.modemade.design.api.UiHaptic
import com.gregmking.modemade.design.api.UiSlot

@Composable
internal fun NothingFloating(modifier: Modifier, corner: Dp, content: UiSlot) {
    val c = Modemade.tokens.colors
    val shape = RoundedCornerShape(corner)
    CompositionLocalProvider(LocalNothingInk provides c.onSurface, LocalNothingFill provides c.surface) {
        Box(modifier.shadow(6.dp, shape, ambientColor = Color(0x40000000), spotColor = Color(0x40000000)).nothingGlass(shape)) { content() }
    }
}

/** One piece with everything in it. Listening comes first, in ink. */
@Composable
internal fun NothingArticleToolbar(listen: PlayerAction?, actions: List<PlayerAction>, modifier: Modifier) = NothingFloating(modifier, 28.dp) {
    val c = Modemade.tokens.colors
    Row(Modifier.padding(4.dp), Arrangement.spacedBy(6.dp), Alignment.CenterVertically) {
        if (listen != null) NothingClickable(listen.onClick, Modifier.size(48.dp).background(c.selected, CircleShape), listen.enabled, description = listen.label, event = UiHaptic.Press) {
            NothingSymbol(listen.symbol, modifier = Modifier.size(22.dp), tint = c.onSelected)
        }
        for (action in actions) NothingIconButton(action.symbol, action.label, action.onClick, Modifier, action.enabled, action.checked, Modifier)
    }
}
