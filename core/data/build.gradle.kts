// Room, DataStore and clients arrive with the phases that need them (Phase 1 onwards).
plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.rafiq.app.core.data"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":core:domain"))
}
