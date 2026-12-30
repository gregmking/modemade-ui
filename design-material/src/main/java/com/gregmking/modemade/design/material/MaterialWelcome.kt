package com.gregmking.modemade.design.material

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.UiSlot
import com.gregmking.modemade.design.api.UiSymbol

/** The first page of every app: a picture, what the app does, and one thing to do at the bottom. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MaterialWelcomePage(symbol: UiSymbol, title: String, detail: String, actions: List<LabeledAction>) = MaterialPage(title, "", null, Modifier,
    foot = {
        actions.forEachIndexed { index, action ->
            if (index == 0) MaterialActionPair(action, null, Modifier)
            else TextButton(action.onClick, ButtonDefaults.shapes(), Modifier.fillMaxWidth().heightIn(min = 48.dp), action.enabled) { Text(action.label) }
        }
    }, above = { MaterialWelcomeArt { MaterialSymbol(symbol, modifier = Modifier.size(88.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer) } }, aside = null,
    titleStyle = Modemade.tokens.typography.hero) {
    Text(detail, Modifier.padding(horizontal = Modemade.tokens.spacing.textInset), color = Modemade.tokens.colors.secondaryText, style = MaterialTheme.typography.bodyLarge)
}

/** Shapes around a slowly turning cookie with [mark] in it. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MaterialWelcomeArt(modifier: Modifier = Modifier, mark: UiSlot) {
    // Read while drawing, so the turning redraws the shapes without recomposing.
    val transition = rememberInfiniteTransition(label = "welcome-shapes")
    val spin = transition.animateFloat(0f, 360f, infiniteRepeatable(tween(40_000, easing = LinearEasing), RepeatMode.Restart), label = "spin")
    val back = transition.animateFloat(0f, -360f, infiniteRepeatable(tween(60_000, easing = LinearEasing), RepeatMode.Restart), label = "counter-spin")
    val c = MaterialTheme.colorScheme
    val height = (LocalConfiguration.current.screenHeightDp * 0.42f).coerceIn(160f, 360f).dp
    Box(modifier.fillMaxWidth().height(height).clearAndSetSemantics {}, Alignment.Center) {
        Box(Modifier.size(height)) {
            Box(Modifier.align(Alignment.Center).size(height * 0.72f), Alignment.Center) {
                Box(Modifier.fillMaxSize().graphicsLayer { rotationZ = spin.value }.background(c.primaryContainer, MaterialShapes.Cookie12Sided.toShape()))
                mark()
            }
            Box(Modifier.align(Alignment.TopEnd).offset(y = height * 0.04f).size(height * 0.26f).graphicsLayer { rotationZ = back.value }.background(c.tertiaryContainer, MaterialShapes.Flower.toShape()))
            Box(Modifier.align(Alignment.BottomStart).offset(y = -height * 0.06f).rotate(-24f).size(height * 0.29f, height * 0.145f).background(c.secondaryContainer, CircleShape))
            Box(Modifier.align(Alignment.TopStart).offset(height * 0.06f, height * 0.12f).rotate(18f).size(height * 0.11f).background(c.primary, RoundedCornerShape(12.dp)))
        }
    }
}
