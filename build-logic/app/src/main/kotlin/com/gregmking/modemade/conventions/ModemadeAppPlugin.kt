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
            if (NOTHING in skins) glyphMatrix(project)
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

    /** Only with Nothing's own kit, which every developer gets from Nothing. See docs/glyph-matrix.md. */
    private fun ApplicationExtension.glyphMatrix(project: Project) {
        val kit = project.fileTree("libs") { include("glyph-matrix-sdk*.aar") }
        if (kit.isEmpty || !project.file("src/glyph").exists()) return
        sourceSets.getByName(NOTHING).run {
            kotlin.directories += listOf("src/glyph/java", project.rootProject.file("modemade-ui/glyph/java").path)
            res.directories += "src/glyph/res"
            manifest.srcFile("src/glyph/AndroidManifest.xml")
        }
        project.dependencies.add("${NOTHING}Implementation", kit)
    }

    /** What shared code may not do: ask which skin it is in. A skin answers through its decisions, or brings a part of its own. */
    private fun checkSharedCode(project: Project, skins: List<String>) {
        val names = skins.joinToString("|")
        val question = Regex("""BuildConfig\.FLAVOR|design\.($names)\b|\b(SelectedSkin|Modemade\.skin)\s*(==|!=|is\b|as\b)|\bis ($names)Skin\b""", RegexOption.IGNORE_CASE)
        val found = project.fileTree("src/main") { include("**/*.kt", "**/*.java") }.files.sorted().flatMap { file ->
            file.readLines().mapIndexedNotNull { i, line -> "${file.relativeTo(project.projectDir)}:${i + 1}: ${line.trim()}".takeIf { question.containsMatchIn(line) } }
        }
        check(found.isEmpty()) { "Shared code asks which skin it is in:\n" + found.joinToString("\n") }
        println("src/main: no skin's name in it")
    }

    /** Looks at what is actually resolved, not only at what is declared. */
    private fun registerCheck(project: Project, skins: List<String>) {
        val foundationOnly = project.list("modemade.foundationOnlySkins")
        project.tasks.register("checkSkinIsolation") {
            group = "verification"
            description = "Checks that each skin's app contains only that skin, and that shared code never asks which it is."
            notCompatibleWithConfigurationCache("Inspects the resolved runtime dependency graph")
            doLast {
                checkSharedCode(project, skins)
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
        const val NOTHING = "nothing"
    }
}
