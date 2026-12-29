package com.gregmking.modemade.conventions

import com.android.build.api.dsl.ManagedVirtualDevice
import com.android.build.api.dsl.TestExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * An app's :baselineprofile module: the same SDK levels and skins as the app, and the emulator that records which
 * code its common paths run. Each skin runs different code, so each gets its own profile.
 *
 * modemade.profileApiLevel in gradle.properties raises the emulator's Android version for an app that needs a newer one.
 */
class ModemadeProfilesPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        project.pluginManager.withPlugin("com.android.test") {
            val level = project.providers.gradleProperty("modemade.profileApiLevel").orNull?.trim()?.toInt()
            project.extensions.configure(TestExtension::class.java) {
                compileSdk { version = release(37) { minorApiLevel = 2 } }
                defaultConfig {
                    minSdk = level ?: 33
                    targetSdk = 37
                    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                }
                flavorDimensions += "skin"
                project.providers.gradleProperty("modemade.skins").get().split(',').map { it.trim() }.filter { it.isNotEmpty() }
                    .forEach { skin -> productFlavors.create(skin) { dimension = "skin" } }
                compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_17
                    targetCompatibility = JavaVersion.VERSION_17
                }
                targetProjectPath = ":app"
                testOptions.managedDevices.allDevices.create(DEVICE, ManagedVirtualDevice::class.java) {
                    device = "Pixel 6"
                    apiLevel = level ?: 34
                    // The Automated Test Device image: an emulator trimmed for tests, quicker to start.
                    systemImageSource = "aosp-atd"
                }
            }
        }
    }

    private companion object {
        /** Named in each module's baselineProfile block. */
        const val DEVICE = "profileDevice"
    }
}
