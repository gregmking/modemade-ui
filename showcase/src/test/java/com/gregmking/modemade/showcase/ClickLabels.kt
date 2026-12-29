package com.gregmking.modemade.showcase

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.ComposeTestRule

/** Finds something by what its tap is announced to do, for controls whose name is their content. */
internal fun ComposeTestRule.onNodeWithClickLabel(label: String): SemanticsNodeInteraction =
    onNode(SemanticsMatcher("click label is '$label'") { it.config.getOrNull(SemanticsActions.OnClick)?.label == label })
