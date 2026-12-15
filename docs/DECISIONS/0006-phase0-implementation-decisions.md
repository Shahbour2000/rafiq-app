# 0006 — Phase 0 implementation decisions (2026-12-15)

Status: engineering decisions inside the approved plan. Precedence: below 0005. Nothing here changes the plan.

| # | Decision | Reason / evidence |
| --- | --- | --- |
| D1 | Modules exactly as 0005 R9: `:app`, `:core:domain` (kotlin-jvm), `:core:data` and `:core:designsystem` (android library), `:shared:contracts` (no plugin). `tools/` is a Python folder | R9; enforced by `tools/check_modules.py` (tests included) |
| D2 | `LanguageChoice` (System/Arabic/English) lives in `core:domain` so the one piece of real Phase 0 logic has a JVM unit test | plan 5; R11 |
| D3 | Language switch = `AppCompatDelegate.setApplicationLocales` from an `AppCompatActivity`; persistence on API 26-32 via `AppLocalesMetadataHolderService` | 0005 R11 (official docs) |
| D4 | Provisional darker light-theme `secondary` = **#826633** (4.91:1 on background, 5.39:1 on surface; the plan's #8A6D3B measures 4.42:1) | `tools/check_contrast.py` reproduces the plan's 4.42 and 13.48 figures first; final value at the mockup review (A-0.3) |
| D5 | `allowBackup=false` with both rule files excluding databases (R12). Consequence: the language setting is not restored by Auto Backup until Phase 4 defines backup | plan 5 mentions Auto Backup of the setting; R12 wins in Phase 0 |
| D6 | New test-only dependencies: `androidx.test:runner` and `androidx.test.ext:junit`, for the instrumented language-switch test on API 26 and 34 (A-0.2). No other dependency was added | there is no other way to exercise the runtime switch on a device |
| D7 | CI jobs: `checks` (Python tools), `build` (assembleDebug + unit tests + size report), `emulator` (API 26 and 34 instrumented test). Failure annotations come from `tools/ci_annotate.py` | 0005 R6; plan 30.4-3 |
| D8 | Gradle wrapper files generated with Gradle 8.14.3 pointing at 9.6.0 (no `distributionSha256Sum` yet: it could not be fetched offline). CI uses `gradle/actions/setup-gradle` with 9.6.0, the version proven by the probe | R18 |
| D9 | Not done in this stage and tracked in `PHASE0_PROGRESS.md`: Gradle dependency verification metadata, bundled fonts, mockups, contract documents, MN-11 final values, B22 record | need network or owner input |
