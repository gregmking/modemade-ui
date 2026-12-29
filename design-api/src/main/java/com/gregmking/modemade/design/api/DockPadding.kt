package com.gregmking.modemade.design.api

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * How much of the bottom of the content a skin's dock covers, inside an [AppScaffold] whose
 * content runs behind it. Add it to a list's bottom content padding, so its last row can scroll
 * clear, and to anything fixed to the bottom. Zero in a skin that keeps the two apart.
 */
val LocalDockPadding = compositionLocalOf<Dp> { 0.dp }
