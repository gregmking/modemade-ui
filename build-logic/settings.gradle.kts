pluginManagement {
    // Google's copy of Maven Central, asked first: Central itself turns away builds that start without a cache (429).
    // An app that includes this build doesn't pass on its own list, so it is here too.
    repositories {
        google()
        maven("https://maven-central.storage-download.googleapis.com/maven2")
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        maven("https://maven-central.storage-download.googleapis.com/maven2")
        mavenCentral()
        gradlePluginPortal()
    }
    versionCatalogs {
        create("libs") { from(files("../gradle/libs.versions.toml")) }
    }
}

rootProject.name = "modemade-build-logic"
include(":settings", ":app")
