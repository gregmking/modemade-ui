plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.gregmking.modemade.web"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        minSdk = 33
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    api(libs.kotlinx.coroutines.core)
    api(libs.okhttp)
    testImplementation(libs.junit)
    testImplementation(libs.kxml2)
    testImplementation(libs.robolectric)
    testImplementation(libs.kotlinx.coroutines.test)
}
