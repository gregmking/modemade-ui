package com.gregmking.modemade.showcase

import com.gregmking.modemade.design.api.UiSkin

/** The Showcase's entry for a [skin], for tests that run once for each. */
internal fun showcaseSkin(skin: UiSkin) = ShowcaseSkin.entries.single { it.skin == skin }
