# 0008 - CI failure: Kotlin JVM plugin could not be resolved (Stage 2 run 49647333950)

Status: **cause not confirmed.** This record separates facts from hypotheses and states the change made. Priority: below 0005 and 0006.

## Facts (verified)
- Run 49647333950 (commit 17d7647, run_number 1): repository checks passed; the Gradle build failed after about 50 seconds in total; emulator jobs were skipped. The only readable text (check-run annotation) says: `Plugin Repositories (could not resolve plugin artifact 'org.jetbrains.kotlin.jvm:org.jetbrains.kotlin.jvm.gradle.plugin:2.5.0')` near `build.gradle.kts` line 3.
- The marker `org.jetbrains.kotlin.jvm:2.5.0` exists on Maven Central; its POM depends on `kotlin-gradle-plugin:2.5.0`. That POM lists 8 dependencies; the two checked (`fus-statistics-gradle-plugin`, `kotlin-compiler-runner`) exist on Maven Central at 2.5.0. So a plainly missing artifact is **not** the explanation.
- The probe that succeeded (run 49520140476) did not declare `org.jetbrains.kotlin.jvm`. It declared the Compose compiler plugin 2.5.0, whose marker depends only on `compose-compiler-gradle-plugin`. The Kotlin Gradle plugin on that probe's classpath may therefore have come from AGP, not 2.5.0. The earlier statement "Kotlin 2.5.0 verified" is correct for the compiler/Compose plugin, and is **not** evidence that `kotlin-gradle-plugin:2.5.0` resolves with AGP 9.4.1 on Gradle 9.6.0.
- Stage 2 introduced exactly one new plugin resolution: `org.jetbrains.kotlin.jvm` for `:core:domain`.
- The annotation text was incomplete because `tools/ci_annotate.py` kept the first 10 matching lines; Gradle's nested cause (the lines after "What went wrong") was lost.

## Hypotheses (none proven)
1. Transient network failure on the runner (timeout, HTTP 429/5xx) while downloading the new, large KGP dependency tree.
2. A real resolution conflict between AGP 9.4.1's own Kotlin Gradle plugin dependency and an explicit `kotlin-gradle-plugin:2.5.0` on the same plugin classpath.
3. Variant/attribute mismatch while resolving KGP 2.5.0 for Gradle 9.6.0.

## Change made (diagnostics plus resilience; no version or architecture change)
1. `tools/ci_annotate.py` now captures the whole "What went wrong" block, including nested causes (tested).
2. `ci.yml` has a **plugin resolution gate** before the build: it prints the HTTP status of the three relevant POMs on Maven Central, the Gradle plugin portal and Google Maven, then runs `gradle help` (configuration only) and annotates any failure with the full cause.
3. `gradle.properties` sets HTTP timeouts to 60 s and up to 5 attempts with backoff for repository requests (addresses hypothesis 1 only).
4. Nothing else was changed. In particular no version was raised or lowered, because without the nested cause that would be guessing.

## Next step (by evidence)
After the next push read the run's check-run annotations (public API). Then:
- cause 1 (timeouts/429): the retries should make the run pass; if it still fails, rerun once and compare;
- cause 2/3: the smallest fix is to stop using the explicit Kotlin JVM plugin for `:core:domain` (for example make it an Android library, or use the built-in Kotlin support that AGP 9 provides) and record the result here.
This record is updated with the verified cause. Phase 0 criterion T-0.1 (CI runs) stays **NOT MET** until a run is green.

## Update 2026-12-16: later run (49781269153, commit 4045407)
With the diagnostic gate and retry settings in place, check runs "build and unit tests" and "repository checks" concluded **success** (read via the public API). The previous failure did not recur with an unchanged plugin set (`kotlin.jvm` 2.5.0 is still used). This is consistent with a transient network failure (hypothesis 1) and with the retries having helped, but **it does not prove which**; the original nested cause was never observed. No further action on the plugin is required unless the failure recurs; the gate stays as a permanent diagnostic.
