plugins {
    `kotlin-dsl`
}

dependencies {
    // Each app brings the Android plugin itself, at its own version.
    compileOnly("com.android.tools.build:gradle-api:${libs.versions.agp.get()}")
}

gradlePlugin {
    plugins.register("app") {
        id = "modemade.app"
        implementationClass = "com.gregmking.modemade.conventions.ModemadeAppPlugin"
    }
}
