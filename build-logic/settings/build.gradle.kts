plugins {
    `kotlin-dsl`
}

gradlePlugin {
    plugins.register("settings") {
        id = "modemade.settings"
        implementationClass = "com.gregmking.modemade.conventions.ModemadeSettingsPlugin"
    }
}
