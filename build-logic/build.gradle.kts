plugins {
    `kotlin-dsl`
}

group = "com.gregmking.modemade.build"

dependencies {
    // Each app brings the Android plugin itself, at its own version.
    compileOnly("com.android.tools.build:gradle-api:${libs.versions.agp.get()}")
}

gradlePlugin {
    plugins {
        register("settings") {
            id = "modemade.settings"
            implementationClass = "com.gregmking.modemade.build.ModemadeSettingsPlugin"
        }
        register("app") {
            id = "modemade.app"
            implementationClass = "com.gregmking.modemade.build.ModemadeAppPlugin"
        }
    }
}
