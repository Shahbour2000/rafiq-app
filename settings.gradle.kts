pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "rafiq"

// Module list and dependency rules: docs/DECISIONS/0005 R9. Checked by tools/check_modules.py.
include(":app")
include(":core:domain")
include(":core:data")
include(":core:designsystem")
include(":shared:contracts")
