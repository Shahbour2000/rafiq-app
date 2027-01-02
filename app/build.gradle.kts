import javax.inject.Inject
import org.gradle.process.ExecOperations

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

/**
 * Plan 9: content/ is validated and built into the content.db asset the APK ships (docs/DECISIONS/0024).
 * Invalid content fails the build. While no text is reviewed, no file is written and the app shows no Library.
 * Needs Python 3 with jsonschema; `-Prafiq.python=<path>` names another interpreter.
 */
abstract class BuildContentDb : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val content: ConfigurableFileCollection

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val tool: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val schema: RegularFileProperty

    @get:Input
    abstract val python: Property<String>

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @get:Inject
    abstract val exec: ExecOperations

    @TaskAction
    fun build() {
        exec.exec {
            commandLine(python.get(), "-B", tool.get().asFile.path)
            args(content.files.map { it.path }.sorted())
            args("--out", outputDir.file("content.db").get().asFile.path, "--omit-empty")
        }
    }
}

androidComponents {
    onVariants { variant ->
        val assets = variant.sources.assets ?: return@onVariants
        val task = tasks.register<BuildContentDb>("build${variant.name.replaceFirstChar { it.uppercase() }}ContentDb") {
            content.from(rootProject.fileTree("content") { include("**/*.json"); exclude("schema/**") })
            tool.set(rootProject.layout.projectDirectory.file("tools/build_content.py"))
            schema.set(rootProject.layout.projectDirectory.file("content/schema/content.schema.json"))
            val windows = System.getProperty("os.name").startsWith("Windows")
            python.set(providers.gradleProperty("rafiq.python").orElse(if (windows) "python" else "python3"))
        }
        assets.addGeneratedSourceDirectory(task, BuildContentDb::outputDir)
    }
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
        versionName = "0.2.0-phase2"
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

        // Release signing (docs/DECISIONS/0059). The key is never in this repository: the release workflow decodes
        // it from a repository secret into a file and names that file in RAFIQ_RELEASE_STORE_FILE, with the
        // passwords and the alias in the three variables below. A checkout without them (a developer's machine)
        // builds an unsigned release APK, which is what it should build.
        providers.environmentVariable("RAFIQ_RELEASE_STORE_FILE").orNull?.let { store ->
            create("rafiqRelease") {
                storeFile = file(store)
                storeType = "PKCS12"
                storePassword = providers.environmentVariable("RAFIQ_RELEASE_STORE_PASSWORD").orNull
                keyAlias = providers.environmentVariable("RAFIQ_RELEASE_KEY_ALIAS").orNull
                keyPassword = providers.environmentVariable("RAFIQ_RELEASE_KEY_PASSWORD").orNull
            }
        }
    }

    buildTypes {
        debug {
            // Pseudo-locales (en-XA, ar-XB) expose truncation and hard-coded text (plan section 5).
            isPseudoLocalesEnabled = true
            signingConfig = signingConfigs.getByName("rafiqDebug")
        }
        release {
            // The release key is the owner's own (docs/DECISIONS/0059): signed where the workflow provides it,
            // unsigned everywhere else. Keep rules live next to this file in app/proguard-rules.pro.
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("rafiqRelease")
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
