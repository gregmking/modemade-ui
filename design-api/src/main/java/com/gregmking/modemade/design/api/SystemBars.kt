package com.gregmking.modemade.design.api

import android.view.WindowInsetsController
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView

private val ICON_MASK = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
    WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS

private class IconOwner(var dark: Boolean)

/** Main-thread owners ordered by mounting, so a nested theme overrides its parent. */
private class IconOwners(val baseline: Int) {
    val owners = mutableListOf<IconOwner>()
    fun apply(controller: WindowInsetsController) {
        val bits = owners.lastOrNull()?.let { if (it.dark) 0 else ICON_MASK } ?: baseline
        controller.setSystemBarsAppearance(bits, ICON_MASK)
    }
}

// A controller can outlive an individual composition. Remove the entry when its last owner leaves.
private val iconOwners = mutableMapOf<WindowInsetsController, IconOwners>()

/** Only the light-status/navigation icon bits are owned; never change any unrelated flags. */
@Composable
fun ThemeSystemBarIcons(dark: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    val owner = remember(view) { IconOwner(dark) }
    val controller = view.windowInsetsController ?: return
    DisposableEffect(controller, owner) {
        val group = iconOwners.getOrPut(controller) { IconOwners(controller.systemBarsAppearance and ICON_MASK) }
        group.owners.add(owner)
        group.apply(controller)
        onDispose {
            group.owners.remove(owner)
            group.apply(controller)
            if (group.owners.isEmpty()) iconOwners.remove(controller)
        }
    }
    // An activity that isn't recreated when it rotates has Android's edge-to-edge setup run again, which sets the icons
    // for the phone's theme. Put the app's back.
    val configuration = LocalConfiguration.current
    DisposableEffect(controller, configuration) {
        iconOwners[controller]?.apply(controller)
        onDispose {}
    }
    SideEffect {
        if (owner.dark != dark) {
            owner.dark = dark
            iconOwners[controller]?.apply(controller)
        }
    }
}
