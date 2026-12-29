package com.gregmking.modemade.conventions

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.component.ProjectComponentIdentifier

/**
 * What every Modemade app has in common: SDK levels, one flavor per skin, debug builds that install side by side,
 * unsigned shrunk releases, and a check that no skin ships inside another's app.
 *
 * gradle.properties lists the app's skins in modemade.skins, and in modemade.foundationOnlySkins those whose app
 * must not contain Material 3. Each skin is a modemade-ui module, design-<skin>, and a folder, src/<skin>.
 */
class ModemadeAppPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        project.pluginManager.withPlugin("com.android.application") { configure(project) }
    }

    private fun configure(project: Project) {
        val skins = project.list("modemade.skins")
        check(skins.isNotEmpty()) { "Set modemade.skins in gradle.properties, such as material,nothing" }

        project.extensions.configure(ApplicationExtension::class.java) {
            compileSdk { version = release(37) { minorApiLevel = 2 } }
            defaultConfig {
                minSdk = 33
                targetSdk = 37
                testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            }
            flavorDimensions += "skin"
            skins.forEach { skin -> productFlavors.create(skin) { dimension = "skin" } }
            buildTypes {
                getByName("debug") {
                    // English (XA) and Arabic (XB) in Developer options, to catch clipped text and mirroring.
                    isPseudoLocalesEnabled = true
                }
                getByName("release") {
                    // Unsigned until the owner approves a release.
                    isMinifyEnabled = true
                    isShrinkResources = true
                    proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
                }
            }
            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_17
                targetCompatibility = JavaVersion.VERSION_17
            }
            buildFeatures { compose = true }
            // Lists the app's languages in Android's settings. res/resources.properties names the default.
            androidResources { generateLocaleConfig = true }
            testOptions { unitTests.isIncludeAndroidResources = true }
            // A language ships only when it is complete.
            lint { error += listOf("MissingTranslation", "ExtraTranslation") }
        }

        project.extensions.configure(ApplicationAndroidComponentsExtension::class.java) {
            // All skins of a release share one ID. Debug builds install next to each other.
            onVariants(selector().withBuildType("debug")) { variant ->
                val skin = variant.productFlavors.single { it.first == "skin" }.second
                variant.applicationId.set(project.provider { "${project.extensions.getByType(ApplicationExtension::class.java).defaultConfig.applicationId}.$skin.debug" })
            }
        }

        project.dependencies.add("implementation", "$GROUP:design-api")
        skins.forEach { project.dependencies.add("${it}Implementation", "$GROUP:design-$it") }
        registerCheck(project, skins)
    }

    /** Looks at what is actually resolved, not only at what is declared. */
    private fun registerCheck(project: Project, skins: List<String>) {
        val foundationOnly = project.list("modemade.foundationOnlySkins")
        project.tasks.register("checkSkinIsolation") {
            group = "verification"
            description = "Checks that each skin's app contains only that skin."
            notCompatibleWithConfigurationCache("Inspects the resolved runtime dependency graph")
            doLast {
                for (skin in skins) for (buildType in listOf("Debug", "Release")) {
                    val name = "$skin${buildType}RuntimeClasspath"
                    val ids = project.configurations.getByName(name).incoming.resolutionResult.allComponents.map { it.id }
                    val designs = ids.filterIsInstance<ProjectComponentIdentifier>().map { it.projectPath.substringAfterLast(':') }
                        .filter { it.startsWith("design-") }.toSet()
                    check(designs == setOf("design-api", "design-$skin")) { "$name must contain only its own skin: $designs" }
                    if (skin in foundationOnly) check(ids.none { "androidx.compose.material3" in it.displayName }) { "$name must not contain Material 3" }
                    println("$name: design-api + design-$skin only")
                }
            }
        }
    }

    private fun Project.list(name: String) = providers.gradleProperty(name).orNull.orEmpty().split(',').map { it.trim() }.filter { it.isNotEmpty() }

    private companion object {
        const val GROUP = "com.gregmking.modemade"
    }
}
