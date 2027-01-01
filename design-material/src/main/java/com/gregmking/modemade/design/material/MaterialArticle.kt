package com.gregmking.modemade.design.material

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.PlayerAction
import com.gregmking.modemade.design.api.UiSlot

@Composable
internal fun MaterialFloating(modifier: Modifier, corner: Dp, content: UiSlot) {
    val scheme = MaterialTheme.colorScheme
    Surface(modifier, RoundedCornerShape(corner), scheme.primaryContainer, scheme.onPrimaryContainer, shadowElevation = 6.dp, content = content)
}

/** A vibrant floating toolbar, with the main action beside it. */
@Composable
internal fun MaterialArticleToolbar(listen: PlayerAction?, actions: List<PlayerAction>, modifier: Modifier) = Row(modifier, Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
    val scheme = MaterialTheme.colorScheme
    if (actions.isNotEmpty()) MaterialFloating(Modifier, 32.dp) {
        Row(Modifier.padding(8.dp), Arrangement.spacedBy(2.dp)) {
            for (action in actions) MaterialIconButton(action.symbol, action.label, action.onClick, Modifier, action.enabled, action.checked, false, Modifier)
        }
    }
    if (listen != null) FloatingActionButton(listen.onClick, Modifier.size(64.dp), RoundedCornerShape(22.dp), scheme.primary, scheme.onPrimary) {
        MaterialSymbol(listen.symbol, listen.label, Modifier.size(26.dp))
    }
}
