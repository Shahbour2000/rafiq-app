plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.rafiq.app"
    // Verified by CI run 49520140476 (0005 R18): the current Compose and AndroidX libraries require 37.1.
    // The final compileSdk/targetSdk decision is MN-11 (0005 R4, docs/DECISIONS/0006).
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.rafiq.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.0.0-phase0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        // One fixed debug key, committed on purpose (docs/DECISIONS/0018): every debug build, on this machine or in
        // CI, carries the same signature, so a new APK installs over the previous one instead of being refused.
        // It is a debug key and nothing else. No release build uses it: `release` below sets no signingConfig, so a
        // release stays unsigned until the real signing key exists (plan Phase 4, Phase 0 item 9).
        create("rafiqDebug") {
            storeFile = rootProject.file("ci/debug.keystore")
            storeType = "PKCS12"
            storePassword = "rafiq-debug"
            keyAlias = "rafiq-debug"
            keyPassword = "rafiq-debug"
        }
    }

    buildTypes {
        debug {
            // Pseudo-locales (en-XA, ar-XB) expose truncation and hard-coded text (plan section 5).
            isPseudoLocalesEnabled = true
            signingConfig = signingConfigs.getByName("rafiqDebug")
        }
        release {
            // No workflow builds release yet, so the first real compile of this block is the owner's first
            // release build. Keep rules live next to this file in app/proguard-rules.pro.
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    androidResources {
        // locales_config is generated from the resource folders; no hand-written file (0005 R11).
        generateLocaleConfig = true
    }
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.appcompat)

    testImplementation(libs.junit)

    // The store tests open the Room database directly; production code in app sees only the domain interface.
    androidTestImplementation(libs.androidx.room.runtime)

    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test.junit4)
}
