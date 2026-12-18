# CLAUDE_CHANGELOG

What changed in this repository and why, written for the Claude session that develops Rafiq. Read the newest
entry first, then the open decisions at the end of it, before you touch anything.

How to use this file:

- Newest entry at the top, dated `YYYY-MM-DD`, one entry per branch or delivery.
- Each entry says what changed, why, which files, what it replaced, and what is still open.
- "Verified" means these were actually run on the branch: `python3 -m unittest discover -s tools/tests` and the
  six `tools/check_*.py` scripts. No entry claims a Gradle build, a lint run or a device test unless it names the
  CI run it came from.
- An open decision is a decision nobody has made yet. Do not close one by guessing: ask the owner, or leave it.
- `docs/CHANGES.md` stays the delivery log in Arabic. This file is the code log in English. Do not merge them.

---

## 2026-12-18: review fixes, branch `review/2026-12-18-fixes`

Base: `main` at `29be072`. The findings came from a code review of that commit. Each one was re-checked against
the code before it was changed; several line numbers in the review had moved.

Verified on this branch: `python3 -m unittest discover -s tools/tests` ran 50 tests, OK. `check_strings`,
`check_modules`, `check_manifest`, `check_workflows`, `check_contrast` and `check_contracts` each report 0
problems. **Nothing was compiled.** This session had no Android SDK and no Gradle, so every Kotlin and Gradle
change below is unverified until CI runs on the pull request. Read the Kotlin diff as needing a compile check,
not as tested code.

### 1. Content sat under the status and navigation bars (real bug, highest priority)

`targetSdk = 36`. From API 35, Android draws every app edge to edge whether it opts in or not, and the app had no
insets handling at all: `MainActivity` never called `enableEdgeToEdge()`, and both screens padded only with
`RafiqSpacing.gutter`. On any phone on Android 15 or later the app name, the back button and the last row of the
specimen list sat under the clock and the gesture bar. CI could not see it because the emulator matrix was 26
and 34 only.

- `app/src/main/java/com/rafiq/app/MainActivity.kt`: `enableEdgeToEdge()` before `super.onCreate`.
- `app/src/main/java/com/rafiq/app/ShellScreen.kt` and `SpecimenScreen.kt`: `Modifier.safeDrawingPadding()` as the
  first modifier on the scrolling `Column`, ahead of `.verticalScroll()` and `.padding(gutter)`. The `Surface`
  still fills the window, so the background colour still reaches the screen edges.
- `.github/workflows/ci.yml`: the emulator matrix is `[26, 34, 35]`. API 35 is the only level where this class
  of bug is visible. `system-images;android-35;google_apis;x86_64` was confirmed present in Google's SDK
  repository before adding it.
- `app/src/androidTest/.../LanguageSwitchInstrumentedTest.kt` and `gradle/libs.versions.toml`: comment only, the
  two places that said "API 26 and 34" now say "26, 34 and 35".

Replaced: nothing. No automated test covers insets, and the 26 and 34 emulator runs could never have caught it.
If you add a screen, give its root the same `safeDrawingPadding()`.

### 2. The type hierarchy was flat

`RafiqTypography.materialTypography` handed the same `TextStyle` to `bodyLarge` and `bodyMedium`, and again to
`titleLarge` and `titleMedium`. Material maps those pairs to different roles, so the app name and the "Language"
heading rendered at exactly the same size, and the status line was as large as the tagline.

- `core/designsystem/src/main/kotlin/com/rafiq/app/core/designsystem/Type.kt`: `ScriptTypography` gains
  `bodySecondary` and `titleSecondary`. Arabic 16sp/26sp and 20sp/30sp; Latin 14sp/21sp and 18sp/26sp.
  `materialTypography` now maps four roles to four distinct styles.
- `ScriptTypography` is a data class, so adding fields breaks positional construction. Both call sites use named
  arguments and still compile. Keep using named arguments there.

### 3. Language selection and navigation state

- `ShellScreen` read the global `LanguageSwitcher.current()` inside `remember { }`, so the value was captured on
  the first frame and never re-read, which is how the radio kept a stale selection. It now takes
  `selected: LanguageChoice` and `onSelectLanguage: (LanguageChoice) -> Unit` as parameters and reads no global
  at all. `MainActivity` passes `LanguageSwitcher.current()` on every composition, deliberately without
  `remember`, so the radios follow the locale the platform actually applied.
- `MainActivity`: `showSpecimen: Boolean` is replaced by a private `sealed interface Destination` with `Shell`
  and `Specimen`, persisted through a `Saver` so it survives the activity recreation that the language switch
  causes. A new screen adds a case instead of a second boolean.
- `core/designsystem/.../Theme.kt`: `LocalConfiguration.current.locales[0]` was indexed without an empty check
  and rebuilt the whole `Typography` on every configuration change. The language string is now read with an
  `isEmpty` guard and the script is `remember(language)`. It is keyed on the language string rather than on the
  `LocaleList` object on purpose: rotation and dark mode recreate the object, the language does not change.
- `ShellScreen`: the three radio rows sit in a `Column(Modifier.selectableGroup())`, so TalkBack announces "1 of
  3". Before, each radio was read as a standalone control. The inner column repeats `spacedBy(medium)`, so the
  visual spacing is unchanged.
- `app/src/main/AndroidManifest.xml`: `android:enableOnBackInvokedCallback="true"`, the predictive back opt-in
  for API 33 and above. Back navigation still goes through `BackHandler`, which uses the
  `OnBackPressedDispatcher` and is compatible with it.

Replaced: the `remember { LanguageSwitcher.current() }` read and the `showSpecimen` boolean.

### 4. There was no release build type

`app/build.gradle.kts` had a `debug` block only: no R8, no shrinking, and nowhere to put keep rules, so a release
build would have been an unminified debug-shaped APK.

- `app/build.gradle.kts`: `release { isMinifyEnabled = true; proguardFiles(getDefaultProguardFile(
  "proguard-android-optimize.txt"), "proguard-rules.pro") }`.
- `app/proguard-rules.pro` (new): comments only. Phase 0 has no reflection, serialization or JNI, so the Compose,
  AndroidX and Kotlin consumer rules are enough. Add a rule only with a comment saying what breaks without it.
- No `signingConfig` was added. Signing needs a keystore that is not in the repository, and it is the owner's
  decision.

Nothing builds `release` in CI yet, so the first real compile of this block is the owner's first release build.

### 5. CI could not see lint, and one step's condition never worked

- `.github/workflows/ci.yml`: `:app:lintDebug` now runs in the `build` job, right after
  `assembleDebug testDebugUnitTest`, reusing the SDK and the Gradle cache that job already set up. It fails the
  job, which is what catches MissingTranslation, RtlHardcoded, NewApi and SetTextI18n. AGP writes its reports to
  `app/build/reports/lint-results-debug.html` and `.sarif`; on a failure the existing "Annotate failure" step
  already turns the messages in `build.log` into annotations, so there is no separate summary step.
- Lint resolves the unit-test classpath a second time, so a Maven Central rate limit (HTTP 429) can fail this
  step on an otherwise clean branch. It happened once on 2026-12-18 and a re-run cleared it: re-run the job
  before looking for a code problem.
- `lint { textReport = true }` in the app module does **not** make AGP 9.4 write `lint-results-debug.txt`; only
  the HTML and SARIF reports appear. Do not re-add it expecting a text report, and do not add a step that reads
  that path: it will find nothing and pass silently.
- `.github/workflows/ci.yml`: the last emulator step used `${{ job.status }}` inside `run:`, where that context
  is not populated, so the condition was always true and the annotation step always ran. Split into a
  `Test summary` step (`if: always()`) and an `Annotate instrumented test failure` step (`if: failure()`).

### 6. Gradle ran modules one at a time

- `gradle.properties`: `org.gradle.parallel=true`. The three modules are independent.

### 7. Reference schema: the row-level-security columns had no index

`backend/supabase/schema.sql`. Every policy filters by `install_id`, and only `consents` had an index on it (as
the leading column of its primary key).

- Added `analysis_audit_install_id_idx`, `inferences_install_id_idx` and `recommendations_install_id_idx`.
- Added a comment block at the end of the file recording three things that are decisions, not oversights: there
  is no foreign key from `digest_id` because no digests table exists to point at, `inferences.evidence` has no
  size cap or retention while `analysis_audit` is capped at 90 days, and a service-role key bypasses row-level
  security entirely.

## Open decisions from the 2026-12-18 review

These were found, confirmed and left alone on purpose. Each needs the owner, not a guess.

1. **Debug `applicationIdSuffix`.** Plan 22.1 wants a suffix so debug and release can be installed side by side.
   It was not added, because the owner's own records conflict: `docs/EXECUTION_GUIDE.md` lists the exact value as
   pending ("[معلّق]") and its S5 line states the debug id is plain `com.rafiq.app`, while
   `docs/PHASE0_OWNER_ACTIONS.md` runs `adb ... com.rafiq.app` against a debug APK from CI in the pending manual
   acceptance steps. Picking `.debug` silently would change the installed id and invalidate those instructions.
   If he says yes: add `applicationIdSuffix = ".debug"` to the `debug` block, change the
   `get-app-locales com.rafiq.app` line in `tools/ci_emulator_test.sh` to `com.rafiq.app.debug`, and fix
   `docs/EXECUTION_GUIDE.md` lines 46, 315, 472 and 962 plus `docs/PHASE0_OWNER_ACTIONS.md` lines 44, 47, 48 and
   49.
2. **ViewModel, state holder and DI.** Nothing exists yet, and Phase 1 is the first phase that takes data. Decide
   it before the first repository lands. `ShellScreen` now takes its state as parameters, which is already the
   shape a ViewModel would feed; keep it that way rather than letting a screen read a repository directly.
3. **`:app` is allowed to depend on `:shared:contracts`.** `tools/check_modules.py` permits it, but that module
   applies no plugin by design (the same checker forbids one), so such a dependency would fail at configuration
   time. Left as it is because the module rules are owner-approved policy. Either drop `:shared:contracts` from
   `:app`'s set in that file, or give the module the `java-library` plugin and relax the "no plugin" rule for it.
4. **Empty `:core:data` module.** `app/build.gradle.kts` depends on it and it holds an empty manifest and an
   almost empty build file. Keep it as the seam for Phase 1, but do not call a repository from a composable once
   it fills up.
5. **`compileSdk` and `compileOptions` repeated in three build files.** A convention plugin or `buildSrc` would
   remove the duplication. Not done here: the module layout and the version catalog are owner-approved.
6. **Two locale stores.** AppCompat `autoStoreLocales` on API 26 to 32, the framework `LocaleManager` on 33 and
   above. That is correct, but every new locale code path must go through `LanguageSwitcher`, never through
   `AppCompatDelegate` directly.
7. **`LanguageChoice.fromTags` returns `SYSTEM` for an unsupported language.** A future Urdu build would show
   "System language" selected while the app runs in Urdu. Needs a fourth state or a different mapping, plus tests
   in `core/domain`.
8. **The script decision lives in the UI layer.** `if (language == "ar") arabic else latin` sits in `Theme.kt`.
   It belongs in `core:domain` as `ScriptChoice.forTag(tag)` with its own unit tests, so the rule is testable
   without a device.
9. **Dead weight, already listed for deletion.** `tools/toolchain-probe/` (a whole Gradle project),
   `.github/workflows/toolchain-probe.yml` and the duplicate files in `docs/` are all in
   `docs/DELETION_LIST.md`, with the exact `git rm` commands. They were not touched here: that list says the
   deletion is manual, so deleting or archiving them is the owner's call.

## Not verified, and how to verify it

- The Kotlin, Gradle and manifest changes have not been compiled. CI on the pull request is the first compile.
- `:app:lintDebug` has never run. If it fails, check whether the failure is pre-existing or caused by this
  branch. Fix a pre-existing one, or disable that single check with a comment inside a `lint { }` block. Do not
  add a blanket lint baseline.
- Nothing here tests back navigation or the system-bar insets on a device. The API 35 emulator job runs the same
  language-switch test as 26 and 34, so it proves the app still starts and switches language on 35, not that the
  insets look right. That still needs the owner's eyes on his phone.
- `docs/CHANGES.md` was not updated: it is the Arabic delivery log and this branch is not a ZIP delivery.
