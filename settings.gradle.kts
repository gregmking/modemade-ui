pluginManagement {
    // Google's copy of Maven Central, asked first: Central itself turns away builds that start without a cache (429).
    repositories {
        google()
        maven("https://maven-central.storage-download.googleapis.com/maven2")
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        maven("https://maven-central.storage-download.googleapis.com/maven2")
        mavenCentral()
    }
}

rootProject.name = "modemade-ui"
include(":common", ":design-api", ":design-material", ":design-nothing", ":design-oneui", ":showcase", ":web")
