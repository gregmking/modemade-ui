plugins {
    `kotlin-dsl` apply false
}

// Two modules: the settings plugin loads first, where the Android plugin that the app plugin needs can't be seen.
subprojects {
    group = "com.gregmking.modemade.conventions"
}
