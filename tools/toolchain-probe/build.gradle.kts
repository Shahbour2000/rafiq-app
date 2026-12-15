// Throwaway toolchain probe. Contains NO Rafiq application code.
// Versions here are the candidates from docs/DECISIONS/0005 R3; the workflow proves or disproves them.
plugins {
    id("com.android.application") version "9.4.1" apply false
    // AGP 9 has built-in Kotlin: org.jetbrains.kotlin.android must NOT be applied.
    // The Compose compiler plugin version pins the Kotlin Gradle plugin version.
    id("org.jetbrains.kotlin.plugin.compose") version "2.5.0" apply false
}
