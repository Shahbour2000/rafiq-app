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
| Design system with a single font entry point | `core/designsystem/src/main/kotlin/com/rafiq/app/core/designsystem/Fonts.kt` | compiles; currently platform families only | `44e4dd8` |
| Dependency-verification workflow (manual) | `.github/workflows/deps-verification.yml` | it generates `gradle/verification-metadata.xml` as an artifact; nothing consumes it yet | `44e4dd8` |
| Font-fetch workflow (manual) | `.github/workflows/fonts-fetch.yml`, `docs/FONT_SPECIMEN.md` | downloads candidates and licences as an artifact; bundles nothing | `44e4dd8` |
| Phase 0 documentation set | `docs/PHASE0_PROGRESS.md`, `docs/PHASE0_OWNER_ACTIONS.md`, `docs/EXECUTION_GUIDE.md`, `docs/DECISIONS/` | documents only, no build effect | `44e4dd8` |

## Not in the repo, needs doing

- **`gradle/verification-metadata.xml` does not exist.** The workflow that would generate it is manual and its output was never committed, so dependency verification is not actually enforced by any build.
- **No font is bundled.** `Fonts.kt` still names `FontFamily.SansSerif` and `FontFamily.Serif`; `fonts-fetch.yml` bundles nothing; the B3 decision (font pair and numeral style) has no build-time representation, so the app silently falls back to platform fonts.
- **Translations are incomplete.** `app/src/main/res/values/strings.xml` has 17 keys, `values-ar/strings.xml` has 15: `language_arabic_name` and `language_english_name` are missing from Arabic. Hardcoded literals in Compose screens are not covered by `tools/check_strings.py` today.

## Next items, in order, each as an acceptance test

1. **Dependency verification enforced by the build.**
   - Acceptance: `gradle/verification-metadata.xml` exists in the repo, and `./gradlew --offline :app:dependencies` or the CI build fails when a dependency checksum is not in it. A test that passes today and must pass after: the CI build job runs with `--dependency-verification=strict` and still succeeds on a clean checkout.
2. **Fonts actually shipped, with the B3 choice as a required input.**
   - Acceptance: with the B3 input unset, the build fails with a message naming it; with it set, the chosen font files and their licence files are in the APK's assets and `Fonts.kt` references them instead of a platform family. Machine-checkable form: a Gradle task that fails when the property is absent, and `tools/check_manifest.py` extended to assert the font assets and licences are present.
3. **Arabic and English strings complete and in step.**
   - Acceptance: `python3 tools/check_strings.py .` fails today on the two missing Arabic keys and passes after they are added; the same check must also flag hardcoded literals in the Compose screens.

## Open decisions

- The B3 font pair and numeral style are decided on the owner's phone from the specimen screen, not by the engineer. Until it is recorded, item 2 cannot be finished, only wired.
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
