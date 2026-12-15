plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "probe.toolchain"
    // Compose BOM 2026.12.00 (Compose UI 1.13.1, Material3 1.5.0) and AndroidX Core 1.19.0 require
    // compileSdk 37 / 37.1 (AAR metadata check, run 49517688711). AGP 9.4/9.5 max API level = 37;
    // 37.1 is a minor level of API 37 (syntax: developer.android.com/about/versions/16/qpr2/setup-sdk).
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "probe.toolchain"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.0.0"
    }

    buildFeatures {
        compose = true
    }

    androidResources {
        generateLocaleConfig = true
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.appcompat:appcompat:1.7.1")

    testImplementation("junit:junit:4.13.2")
}
