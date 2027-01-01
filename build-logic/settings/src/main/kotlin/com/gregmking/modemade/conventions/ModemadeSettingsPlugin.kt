package com.gregmking.modemade.conventions

import org.gradle.api.Plugin
import org.gradle.api.initialization.Settings

/** Builds the shared modules from the app's pinned submodule. A new design-* module needs no change here. */
class ModemadeSettingsPlugin : Plugin<Settings> {
    override fun apply(settings: Settings) {
        val ui = settings.settingsDir.resolve("modemade-ui")
        val modules = ui.listFiles { file -> (file.name in PLAIN || file.name.startsWith("design-")) && file.resolve("build.gradle.kts").isFile }.orEmpty().map { it.name }.sorted()
        check(modules.isNotEmpty()) { "Initialize the pinned shared UI: git submodule update --init --recursive" }
        settings.includeBuild(ui) {
            dependencySubstitution {
                modules.forEach { substitute(module("com.gregmking.modemade:$it")).using(project(":$it")) }
            }
        }
    }

    private companion object {
        /** The modules without a look. */
        val PLAIN = setOf("common", "web")
    }
}
