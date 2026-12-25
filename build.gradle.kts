// Root build: declares plugins once (versions live in gradle/libs.versions.toml only, 0005 R9).
// AGP 9 has built-in Kotlin: org.jetbrains.kotlin.android must NOT be applied (0005 R18).
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.ksp) apply false
}
