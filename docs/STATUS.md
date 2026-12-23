# Status

Current state of this repository. Written to be checked, not believed: every "done" line names the file that carries it and the check that proves it. Anything that exists only as a claim in an older document is listed under "Not in the repo".

Last verified: 2026-12-22 against `main` at `44e4dd8`.

## Current phase

Phase 0, written but not closed. The plan, the decisions and the Phase 0 records exist as documents; the three engineering items below are what stands between this and a closed Phase 0. Phase 1 has not started.

## Done, with the artefact that proves it

| Item | Artefact | Check that proves it | Commit |
| --- | --- | --- | --- |
| Multi-module Gradle project that builds | `settings.gradle.kts` (`:app`, `:core:domain`, `:core:data`, `:core:designsystem`, `:shared:contracts`), `build.gradle.kts`, `gradle/libs.versions.toml` | `.github/workflows/ci.yml` build job | `44e4dd8` |
| Repository-shape checks wired into CI | `tools/check_strings.py`, `tools/check_modules.py`, `tools/check_manifest.py`, `tools/check_workflows.py`, `tools/check_contrast.py`, `tools/check_contracts.py` | `ci.yml` runs each one, plus `python3 -m unittest discover -s tools/tests` | `44e4dd8` |
| Language choice and persistence | `core/domain/src/test/kotlin/com/rafiq/app/core/domain/LanguageChoiceTest.kt`, `app/src/androidTest/java/com/rafiq/app/LanguageSwitchInstrumentedTest.kt` | the unit test runs in CI; the instrumented tests need a device | `44e4dd8` |
| Design system with a single font entry point, bundled fonts | `core/designsystem/src/main/kotlin/com/rafiq/app/core/designsystem/Fonts.kt`, `docs/DECISIONS/0010`, `docs/FONT_LICENSES.md` | needs a green CI build and the owner's sign-off on the specimen | patch on `de122fd` |
| Dependency verification enforced by the build | `gradle/verification-metadata.xml`, `gradle.properties` (`strict`), `.github/workflows/deps-verification.yml` | CI green on all five jobs, PR #5 | `757499c` |
| Font-fetch workflow (manual) | `.github/workflows/fonts-fetch.yml`, `docs/FONT_SPECIMEN.md` | downloads candidates and licences as an artifact; bundles nothing | `44e4dd8` |
| Phase 0 documentation set | `docs/PHASE0_PROGRESS.md`, `docs/PHASE0_OWNER_ACTIONS.md`, `docs/EXECUTION_GUIDE.md`, `docs/DECISIONS/` | documents only, no build effect | `44e4dd8` |

## Not in the repo, needs doing

- **B3 is not signed off.** Fonts and digit style are wired per `docs/DECISIONS/0010`; the build does not yet fail when the decision is absent (item 2 below).
- **Hardcoded-literal coverage of the string check** is as described in `tools/check_strings.py`. (An earlier line here reported two missing Arabic keys; both are `translatable="false"` and `check_strings` passes.)

## Next items, in order, each as an acceptance test

1. **Dependency verification enforced by the build.** Done (`757499c`).
   - Acceptance: `gradle/verification-metadata.xml` exists in the repo, and `./gradlew --offline :app:dependencies` or the CI build fails when a dependency checksum is not in it. A test that passes today and must pass after: the CI build job runs with `--dependency-verification=strict` and still succeeds on a clean checkout.
2. **Fonts actually shipped, with the B3 choice as a required input.**
   - Acceptance: with the B3 input unset, the build fails with a message naming it; with it set, the chosen font files and their licence files are in the APK's assets and `Fonts.kt` references them instead of a platform family. Machine-checkable form: a Gradle task that fails when the property is absent, and `tools/check_manifest.py` extended to assert the font assets and licences are present.
3. **Arabic and English strings complete and in step.**
   - Acceptance: `python3 tools/check_strings.py .` fails today on the two missing Arabic keys and passes after they are added; the same check must also flag hardcoded literals in the Compose screens.

## Open decisions

- B3: the owner gave the direction on 2026-12-22 (`docs/DECISIONS/0010`); final sign-off after he sees the specimen on his phone.
- Whether instrumented tests (`app/src/androidTest`) are part of the definition of done, or whether CI-only checks are enough for Phase 0.

## Constraints that must not be broken

- Claude never pushes. Work is delivered as a branch or a patch and is reviewed before it reaches `main`.
- Phase 1 does not start until Phase 0 is closed by the owner.
- Nothing is deployed.
- The model for delivery work is Sonnet 5.6.

## How to run the checks

```
./gradlew build
python3 -m unittest discover -s tools/tests -v
python3 tools/check_strings.py .
python3 tools/check_modules.py .
python3 tools/check_manifest.py .
python3 tools/check_workflows.py .
python3 tools/check_contrast.py .
python3 tools/check_contracts.py .
```
