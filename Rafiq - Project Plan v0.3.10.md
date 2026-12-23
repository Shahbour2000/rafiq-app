# Rafiq (رفيق) — Project Plan v0.3.10

v0.3.10 is v0.3.9 with the audio system settled (section 10), two corrections (backup of personal audio files, the Phase 10 wording) and a new section 30, the implementation start plan, which ends with an explicit recommendation. No architecture, phase order, Groq role or 90-day rule changed, and no earlier decision was reopened. No code exists, no Android project has been created and no practical test has been executed. Part of the text below still says v0.3.8 or v0.3.9 because it is the unchanged body of those versions; the changes are listed in the last report.

v0.3.8 is the complete plan after the pre-implementation audit of v0.3.7 and your v0.3.8 instructions. It implements the audit's recommended changes RC-1 to RC-11 and your passwordless anonymous-identity decision, completes the investigation of performance, localization, UI/UX and the religious-content base, and records everything that could not be verified as an **unresolved issue**. It does not redesign v0.3.7: the architecture, the phase order, Groq's role as the primary analyst and the 90-day rule are unchanged, and every earlier decision is kept unless the revision report at the end says otherwise. Nothing has been built, no code has been written, no project or repository has been created, nothing has been deployed (including any Supabase project) and Phase 0 has not started. **No practical test has been executed for this plan; none is counted as passed.** This plan is **not finally approved**; that is yours, after your review. Tags: **[Confirmed]** you decided it, **[Verified]** checked against an official source (date given), **[Recommended]** my engineering decision or recommendation, **[Assumption]** something I know or assumed and did not check, **[Open]** unresolved. Figures called estimates are my arithmetic, not measurements, and no estimate is a provider limit. References such as RC-1, MJ-4 or MN-9 are the audit's finding numbers.

## v0.3.10 revision summary

- **Audio system (10, 8, 13.2, 28; S25).** The audio catalog (name, reciter, duration, source, file URL, checksum, management data) lives in `content.db` and ships and updates with signed content packages, so browsing works offline; audio files are hosted outside the app and are never in the database or APK. The user picks what to download; downloaded files live in private storage and play offline; an undownloaded recording is never assumed offline. Four visible states: available to download, downloading, downloaded, missing or needs re-download.
- **Personal audio files (10; S26).** Picked with the Android System File Picker, imported, played and added to playlists, never sent to the server or Groq. **Decision: the first version copies the file into private storage and does not offer linking**; the comparison and the reason are in section 10.
- **Backup (10, 22.13; S27).** Downloaded library files and imported personal files are **not** in the backup, and there is no option to include them in the first version; playlists and the rows describing downloads and imports are. After a restore, imports must be imported again (a one-tap re-import keeps the playlist order); library items can be downloaded again.
- **Corrections.** The ambiguity about personal audio in the backup is removed (22.13); the Phase 10 wording that suggested merging account data now says that for an existing email there is only a confirmed sign-in switch and the local database is never merged, replaced or deleted.
- **New section 30, implementation start plan.** Answers ten practical questions and ends with a recommendation: approve and start Phase 0, on four conditions.

## v0.3.9 revision summary (kept; unchanged in v0.3.10)

- **Backup and restore (22.13, 21.12, 19.2, Phase 4).** The full user experience: manual creation with a passphrase, the user chooses where the file is saved, what is and is not inside, restore after reinstall or on a new phone, and the explicit statement that the anonymous Supabase user restores nothing, so recovery depends on the backup file while there is no cloud sync.
- **B25 decided (S24).** The anonymous identity is created at the first opportunity with internet after first launch; it never blocks offline use.
- **B26 resolved as Phase 10 requirements (21.12, 28).** Linking an anonymous user to an email that already has an account never replaces or merges local data and never happens without the user's explicit confirmation.

## v0.3.8 revision summary (kept; unchanged in v0.3.9)

- **Reminders (RC-1, CR-1; 19, 3, 26, B22).** A Reminder Reliability Policy replaces the single "inexact by default, drop after 60 minutes" rule: the five priority classes map to alarm types, per-class lateness thresholds are measured in Phase 2 instead of being fixed now, App Standby buckets and Android 12+ inexact-alarm delays are stated, and the plan no longer implies any permission choice guarantees delivery. The choice between USE_EXACT_ALARM and SCHEDULE_EXACT_ALARM is a new open decision **B22**, due before Phase 2.
- **Anonymous identity (S18; 21.12, 15, 21.4, Phase 6 and 10).** Supabase Anonymous Authentication is the default identity: created automatically in the background, no account, email or sign-in prompt, no hardware identifier, the session kept securely on the device. Uninstalling or clearing app data can lose it permanently, which costs only queued jobs and counters because the phone holds all learning data. Optional email or Google linking is a later recovery feature (Phase 10).
- **Supabase security rewritten (RC-2, RC-10, MJ-1, MJ-2, MJ-10; 15, 21.4, 21.7, 21.8, 21.12).** Section 15 described a Render-era design; it now matches the Supabase design: JWT of the anonymous user, Postgres counters, private schema with revoked grants and deny-all RLS, secret key in Vault, `verify_jwt` off with `auth: 'secret'` for cron-called functions, an invite code for personal or closed testing (a speed bump, not protection), attempt limits, a global budget with an automatic kill switch, and scheduled cleanup of identities, logs and `cron.job_run_details`.
- **Request size (RC-3, MJ-3; 15, 14.2, 21.11, 11.8).** The fixed 16 KB cap is removed. The limit is derived per analysis kind from the digest schema's worst case plus margin, stored in `ai_config` and checked by a generated worst-case test.
- **Mood (RC-4, RC-6, MJ-4, MJ-6; 9, 12.4, 11.8.6, 28).** The §9 sentence that said mood is never sent to an AI provider is corrected. Collecting and storing mood answers moves to **Phase 5**, so it begins with the consent screen, retention and deletion in place; Phase 3 keeps manual state selection without saving.
- **Steps (RC-5, MJ-5; 12.2, 12.8, 14.2).** "24 hourly values from one daily read" is replaced by a daily total plus a general activity level; no extra battery-consuming polling is added unless a test shows it is needed.
- **Groq content ranking (user decision, OI-6; 9, 11.8.6, 22.12).** Groq may rank approved, eligible candidates that have different numeric scores inside the same tag; Prescribed and General stay separate; every stored ranking is re-validated against `content_ref_status` when displayed.
- **Phase 0 contracts and audio (RC-7, RC-8, MJ-7, MJ-8; 10, 12.9, 28).** Evidence-guard predicates per inference type and a local `digest_id` become Phase 0 contracts; Phase 3 audio is limited to user files or a source needing no background service, with an `onTimeout` acceptance criterion.
- **Travel (RC-9, MJ-9; 18).** A calm question when the time zone changes or a newer location exists; prayer times never change silently.
- **Leftovers (RC-11, MN-1 to MN-14; 2, 3, 17.1.4, 19, 22.4, 22.10, 25).** Render-era statements removed; §22.10 updated; definitions and behaviors added (ignored notification, restore on a new device, consent withdrawal, geofence short stay, outbox on app open, Hijri adjustment, `targetSdk`, oversized digests).
- **Investigation results (4, 5, 9, 16, 24, 29).** Section 16's `secondary` colour fails WCAG AA for small text on the light background (computed 4.42:1) and is restricted; licence findings for Tanzil, Sunnah.com, QuranEnc, AlQuran.cloud and Hisn al-Muslim are recorded (section 9); performance and RTL items that need a device are listed as unresolved. See the revision report at the end.
- **Unchanged:** native Kotlin and Compose, two Room databases, offline-first, Supabase and Cron, Groq as the primary analyst through the backend, the provider abstraction and validators, the religious-content rules, the three control levels, the location privacy principles, the phase order (Phase 6 AI core, Phase 7 background location), the fixed 90-day rule, and closed decisions A1, B12, B16, B19, B20.

Where to find what: the decision tables are section 27 (adopted, my recommendations, still yours, phone tests, account checks); the phases are section 28; the data flow is 14.2; retention is 13; location is 17.1; the daily and weekly analysis is 11.8. **The revision report at the end** has the change log, the consistency audit, the remaining tests and checks, and the open decisions.

## 1. Understanding of Rafiq and product vision

Rafiq is a personal, intelligent, context-aware dhikr companion. It is not a static collection of adhkar, a notification scheduler or a traditional religious-content app. It helps users keep a natural, sustainable relationship with dhikr through their day. It gradually understands the user's routine, daily activities, preferred times, places and voluntarily shared emotional state, and uses that to present appropriate, verified religious content and to organize a personal dhikr routine.

The experience must feel calm and respectful, personal without being intrusive, intelligent without being complicated, helpful without guilt or pressure, lightweight and fast, and visually distinctive rather than resembling a generic template. The product promise is calm and respectful: no guilt, no competition, no punitive streaks.

Technically, Rafiq is a smooth, lightweight, offline-first, bilingual (Arabic and English) Android app. **AI is a core part of its identity [Confirmed]:** with the user's consent, Rafiq asks Groq, through our backend only, to analyze a coarse summary of the user's routine and to propose schedule improvements. The user chooses how much authority AI has, from none to bounded automatic management (section 11). AI never writes, changes or translates religious text and never creates religious classifications.

The first goal is personal use by you. You use a build of each phase, report problems, and fixes land before the next phase starts. If it proves reliable it can grow into a public app without an architectural redesign.

What defines it:

- The routine adapts: modes, quiet hours, learned timing and prayer-time anchors change when and how reminders appear, within limits the user controls.
- Religious content is verified, traceable and context-aware: Arabic is the authoritative text, English is a separately sourced translation, and content reaches the user through reviewed classifications of prescribed and general relevance (section 9).
- Core features work offline, in both languages, with no account: reminders, tasbeeh, content, prayer times and any audio already downloaded or imported. AI and audio downloads need internet.
- It feels fast by design: smooth screens first, then startup, then resource use.
- It is distributed as signed APKs on GitHub Releases, not through app stores, and religious content can be updated independently of the app.
- The engineering promise: user data stays with the user unless they consent otherwise, and reminders never depend on a server or an AI provider.

## 2. Requirements and assumptions

**Confirmed by you:**

- Native Android with Kotlin, Jetpack Compose, Room, Media3 where needed, manual dependency injection, system scheduling and RemoteViews where suitable; offline-first. v0.3.3 reviewed these choices against your criteria (ease of development, reliability, smoothness, low resource use, maintainability, security, tooling) and keeps them (section 3).
- Arabic and English complete from the first release; the app is for everyone, not only adults.
- AI is a core feature. Groq is the primary provider, settled; the API key stays in the backend and never in the app; every request goes through our backend; the provider is replaceable behind one interface; essential non-AI features keep working offline; consent is explicit, plain, minimal and withdrawable.
- Three AI control levels (manual, suggestions with approval, bounded automatic management) with gradual, measured activation of automatic management; AI never changes religious text, religious classifications or fundamental settings.
- Learning from natural questions, usage patterns, places and prayer times; an optional daily emotional-state question that is never inferred from phone usage; phone-usage signals only as uncertain inferences; one unusual day never changes the routine.
- Religious content: Arabic original from verifiable sources, English only as a sourced translation, extensible context classification, prescribed versus general versus personal kept distinct, simple display (Arabic dominant, English smaller below), licences checked, content updatable independently.
- Prayer times are limited to determining, displaying and anchoring; Rafiq is not an adhan app.
- Places are set manually first, with optional automatic recognition later.
- Audio: catalog metadata in the content database (`content.db`), files downloaded on demand and stored locally, local files can be imported, and the interface clearly separates downloaded, downloadable and imported items.
- Smoothness, startup, responsiveness, then resources; APK size is informational only and never a limit or gate; no arbitrary limits before Phase 0 measurement.
- Free backend hosting for now; the home server is a future possibility only and nothing depends on it.
- Personal use first, a usable build after each phase, you approve each phase; GitHub Releases only; signed APKs, one application ID, one signing key, rising versionCode, in-app update with user confirmation, and a key backup plan.
- Zero budget until you decide otherwise; you intend to obtain a suitable paid Groq arrangement before wider public distribution if needed; no weak test phone now, possibly a Huawei Nova 3i later.

**Assumptions (change any of them):**

| Assumption | Why | Cost if wrong |
|---|---|---|
| Single developer, part-time | Drives a modular monolith and few dependencies | Low |
| minSdk 26 (Android 8.0) | Notification channels and java.time are built in; Android's developer verification also covers Android 8 and later | Low |
| Your own phone is a real test device | Needed for baselines and battery; its model and Android version are not known to me | Medium: asked in section 27 |
| You are the only tester at first | Personal-use goal | Low |
| The Groq account holder is 18 or older | Groq's agreement requires it | Low, but blocking if untrue |
| Qualified reviewers will be available for Arabic content and the English translation | No religious content may ship unapproved | Medium to high: asked in section 27 (B1) |
| Content ships only after approval in both languages | Licensing and accuracy | Medium: English mode may have fewer items at first |
| Audio sources are not chosen yet | Terms differ widely (section 10) | Medium: decided in Phase 3 |
| Builds and tests run on your computer and in GitHub Actions | My workspace cannot install packages or build Android apps | Medium: see section 23 |

**Contradictions and gaps found and how they are handled:**

1. v0.3.2 required individual approval for every AI change, but the product vision includes optional automatic management. Resolved: individual approval is Level 2; Level 3 is optional, bounded and gated (section 11).
2. v0.3.2 blocked real AI use behind gates and defaulted to no cloud AI at public release, which conflicts with AI being core. Resolved: consent is the gate; terms and child-data checks are a pre-public checkpoint (section 11).
3. v0.3.2 tied the backend and accounts to a home server in places. Resolved: the home server is future only (sections 20 and 21).
4. Prayer times, places, notification conflicts and content updates were under-specified. Resolved in sections 18, 17, 19 and 22.12.
5. Android's own guidance advises against DownloadManager because of security weaknesses, so the audio downloader is our own code (section 10).
6. Quran Foundation's terms do not allow bundling its content in the APK, Tanzil's require verbatim copies, and Sunnah.com's English translations need permission (section 9).
7. Download-first audio means an undownloaded recording is never playable offline, by design; the catalog itself is in `content.db`, so browsing works offline and only downloading needs internet (section 10, v0.3.10).
8. Without a weak test device, absolute low-end performance cannot be verified yet (section 24).
9. Reliable reminders conflict with aggressive battery management on some phones, Huawei's included (sections 19 and 26).
10. The backend is Supabase's free plan: projects can pause when inactive and limits can change, so the phone stays the source of truth and every backend call tolerates delay and failure (section 21). *(RC-11, MN-1: the v0.3.7 text described the removed Render host.)*

## 3. Technology stack

**v0.3.3 review [Recommended].** I re-reviewed every choice below against your criteria in order: ease and speed of development, reliability, smooth experience, low resource use, maintainability, security and privacy, tooling, and extensibility without unnecessary complexity. Nothing needed replacing. The changes are additions: an offline prayer-time library, a free host for the relay, and a content-signature check. No microservices, no new frameworks.

The retained direction is confirmed: native Android, Kotlin, Compose, Room, Media3, manual dependency injection, system alarms, RemoteViews and a backend relay. A dependency stays only if it saves more engineering time and risk than it costs in runtime resources (smoothness, startup, memory, battery). APK size is not a criterion. Speed claims are expectations, not measurements; Phase 0 measures them (section 4). Android API details come from my own knowledge unless marked Verified, and are re-checked when each feature is built.

| Layer | Choice | Reason and trade-off |
|---|---|---|
| UI | Jetpack Compose, Material 3 foundation with a custom theme, R8 full mode, Baseline Profile | **[Confirmed]** Best right-to-left and left-to-right handling and fast solo development. Baseline Profile is the main tool for startup and smoothness. Kept unless measurements show a meaningful reason to reconsider |
| Activity host | One Activity extending AppCompatActivity | Needed for per-app language switching on Android 12 and older (section 5) |
| Databases | Two Room databases: content.db (read-only, shipped prebuilt) and user.db | Content can be replaced without touching user data (sections 8 and 9). Trade-off: no foreign keys across the two |
| Search | Room FTS4 tables over normalized text built at content-build time | Room's supported full-text option |
| Settings | DataStore | Small, already needed |
| Dependency injection | Manual constructor injection with one small container | **[Confirmed]** No code generation; few components |
| Reminders | AlarmManager and a short BroadcastReceiver | **[Confirmed]** Alarm timing, not a job queue |
| Deferred work | Platform JobScheduler; one network job a day for the AI outbox (11.8.3) | One dependency fewer than WorkManager |
| Audio playback | Media3 with ExoPlayer and session modules | **[Confirmed]** Background playback, playlists, notification controls. Fallback if measurements disappoint: platform MediaPlayer plus MediaSession |
| Audio downloads | Our own downloader on HttpURLConnection with resume, run in a foreground service only while downloading | **[Recommended]** Android's own guidance lists security weaknesses in DownloadManager and recommends app-level downloading **[Verified]**. Trade-off: more code to test (section 10) |
| Local audio import | Storage Access Framework file picker, no storage permission | **[Verified]** in Android's documentation |
| Widgets | RemoteViews with AppWidgetProvider, no timer updates | **[Confirmed]** |
| Networking | Platform HttpURLConnection and kotlinx.serialization | A few small requests: AI, update and content-package checks, and audio downloads |
| Update install | Platform PackageInstaller | No library needed (section 22) |
| Fonts and icons | Bundled fonts in the weights the design needs, no subsetting; vector icons | Size is not a constraint |
| Backend | Supabase free plan: TypeScript Edge Functions on Deno, Postgres, Cron and secrets; portable core logic with a Docker adapter as the exit path (v0.3.4, replaces Go on Render) | **[Recommended]** Section 21 |
| Prayer times | Adhan library for Kotlin (MIT licence), computed on the device | **[Recommended]** Section 18; its maintenance is checked at the start of Phase 2 with a formula-based fallback |
| Content packages | Signed content.db packages (ECDSA P-256 signature, SHA-256 hash) | **[Recommended]** Section 22.12 |
| Build and CI | Gradle Kotlin DSL, version catalog, GitHub Actions; content check, string check, informational APK size report | CI builds and tests; releases are signed on your computer (section 22) |

**Reminder strategy (RC-1):** a Reminder Reliability Policy by priority class (19.1). User-created (P1) and prayer-anchored (P2) reminders use the platform's exact-while-idle alarm type if the exact-alarm access decision (B22) allows it; contextual and suggested reminders (P3 to P5) may be inexact. Alarms are re-armed after reboot, lateness thresholds are measured in Phase 2, and the app guides users on battery settings when reminders are delayed. No permission choice is claimed to guarantee delivery.

**Time APIs:** with minSdk 26, java.time is part of the platform, so no desugaring library is needed.

**Rejected for now:** Flutter and React Native (extra runtime, no iOS requirement), Firebase (vendor lock-in), microservices, on-device AI models, DownloadManager for audio, a server database in the early phases. Every new library still needs a short note on its benefit and runtime cost before it is added.

## 4. Performance and smoothness

**Priorities in order [Confirmed]:** smooth navigation and interactions; fast startup; responsive screens; reasonable RAM and CPU; efficient battery; audio playback and reliability. APK size is informational only: it is recorded in release notes but has no target, budget or gate, and no useful feature is removed to save size. No performance limit is fixed before measurement. Phase 0 builds an empty bilingual app, measures it on the devices available (section 24) and then sets the targets with you. Compose stays the primary UI approach unless those measurements show a meaningful reason to reconsider.

| Metric | Starting hypothesis (not a gate) | How it is measured |
|---|---|---|
| Scrolling and navigation | Few dropped frames; frame time within 16 ms on a recent phone | Macrobenchmark frame timing on the Today, Library and Tasbeeh screens |
| Cold start to first usable frame | Around 1 s on a recent phone; the low-end figure is unknown until a weak phone is available | Macrobenchmark startup metric, median of at least 10 runs |
| Memory in the foreground | Comfortable on a 3 GB phone; number set from the baseline | dumpsys meminfo after a scripted 10-minute session |
| Memory in the background | The process may be killed freely | dumpsys meminfo |
| Battery | A negligible share in a 24-hour test with typical reminders | dumpsys batterystats on a real phone |
| Background work | No service except while audio plays or a download runs; no wake-ups beyond reminder alarms, one network job a day and, only if the optional background location tier is on, geofence events and sparse location samples (17.1) | Code review rule, batterystats and a manifest check |
| Network | None at startup; AI traffic only through the daily job (analyses are deduplicated by day and week; limits are server configuration, 11.8.3); content-package and update checks only on demand or at most daily | Request log in a debug build |
| Database | List and search queries stay fast with 10,000 events and the full content set | Instrumented benchmark |
| Audio | Playback starts quickly from a local file; downloads do not disturb scrolling | Manual and instrumented tests |
| APK size | Recorded in each release report for information | APK Analyzer |

After Phase 0 each metric has a measured number on named devices. A release candidate that regresses against the previous release must explain it before shipping. The metrics a weak phone would decide are listed as unverified in section 24.

**Design rules that support smoothness**

- One process, one Activity, lazy lists with stable keys, no nested scrolling, state hoisted so only changed parts recompose.
- Baseline Profile, prebuilt content database and lazy initialization; nothing heavy in application start-up.
- The tasbeeh counter updates memory on each tap and writes to the database after a short pause or when the screen closes.
- Raw events are summarized and pruned under the retention policy (section 13), which keeps queries fast.
- No blur, large shadows, gradients or looping animations; transitions last at most 200 ms and are disabled under reduced motion.
- Widgets update only on events, never on a timer.
- The audio player is created when playback starts and released when it stops; downloads run one or two at a time.

## 5. Localization and language behavior

Both languages are complete and equally polished from the first release **[Confirmed]**, and a third language can be added later without restructuring **[Confirmed]**.

| Concern | Approach | Status |
|---|---|---|
| Strings | All UI text in Android string resources: English as the default, a values-ar folder for Arabic. No literal UI text in Kotlin; a CI check fails the build on string literals passed to UI text functions | [Recommended]; the exact checker is chosen in Phase 0 |
| Language choice | Follows the system language when it is Arabic or English, otherwise English. A language selector appears on first run and in Settings | [Recommended] |
| Switching language | AppCompatDelegate.setApplicationLocales, the official API: it applies at once, stays in sync with Android 13 and later per-app language settings, and supports Auto Backup of the setting. Older Android versions need the AppCompat Activity | [Verified] in Android's documentation |
| Language list | locales_config generated automatically from the resource folders by the Android Gradle plugin (8.1 or later) | [Verified] |
| Adding a language | Add a values folder, a font fallback entry and translated content; no code changes | [Confirmed] requirement |
| Layout direction | Android derives it from the language and Compose follows. Use start and end, never left and right; directional icons use mirrored versions, non-directional ones (play, counters, checkmarks) never mirror | [Recommended] |
| Plurals | Plural resources for every counted text. Arabic has six plural forms | [Recommended] |
| Numbers and dates | Locale-aware platform formatting. Whether Arabic shows Eastern Arabic or Western digits is a user setting | Default digit style [Open, Phase 0 mockups] |
| Mixed-direction text | Latin names or numbers inside Arabic sentences are wrapped with the platform bidi formatter and tested with mixed strings | [Recommended] |
| Notifications | Text is built when the alarm fires, from the current language, so a language change applies to existing schedules at once | [Recommended] |

**Religious content by language [Confirmed].**

| App language | What religious content shows | Layout |
|---|---|---|
| Arabic | The Arabic original only, with its Arabic source line. No English translation appears anywhere | Right-to-left, Arabic typography |
| English | The Arabic original first, then the English translation below it, then two small source lines (one for the Arabic, one for the translation) | Interface left-to-right; the Arabic block stays right-to-left and correctly shaped |

Notifications and widgets follow the same rule. The Arabic original is never hidden in English mode because it is the authoritative text. English is a reliable published translation, never AI-generated, with its own source (section 9).

**Fonts [Recommended, provisional].** I could not render candidate fonts in my own workspace (it has no network access), so this is a reasoned shortlist to be checked on your phone with a specimen page built in Phase 0. Interface: IBM Plex Sans Arabic for Arabic and IBM Plex Sans for English, a matched family with consistent weights. Adhkar and hadith in Arabic: Amiri, a classical Naskh with generous diacritic spacing. Quran verses: Amiri Quran, which carries the Quranic marks that Uthmani text uses. Fallback if any renders badly on your phone: Noto Sans Arabic for the interface and Noto Naskh Arabic for adhkar and hadith, both designed for broad shaping coverage. All of these are believed to be SIL Open Font Licence fonts, which Google Fonts hosts; each licence file is confirmed when a font is bundled. Fonts are bundled in the weights the design needs, with no subsetting that could break Arabic shaping, and are referenced only through design tokens, so changing them later is a one-line change. The final choice is made in Phase 0 on real screens; it does not need your decision now. Trade-off: three font families add some memory and load time, which Phase 0 measures.

**AI and language.** AI responses contain only codes and numbers, never prose for display. Every suggestion's wording comes from the string resources, so it is automatically localized and cannot introduce religious claims.

**Quality gate for both languages.** Debug builds use pseudo-locales to expose truncation and hard-coded text; screenshot tests run in both directions; TalkBack is checked in both languages; each screen is reviewed in Arabic and English before a phase closes.

## 6. System architecture

A modular monolith in one process. The phone is the source of truth. The backend is a small relay that carries AI requests to the provider (and, later, backup and sync). GitHub hosts the releases.

| Layer | Responsibility | May depend on |
|---|---|---|
| UI (Compose screens, ViewModels) | Rendering, input, state; all text from string resources; language-dependent religious text layout | Domain only |
| Domain (pure Kotlin) | Schedule engine, notification policy, prayer-time rules, context combination, routine and confidence model, AI permission checker, reminder rules, tasbeeh logic, habit-suggestion rules, recommendation validator, learning aggregation, retention rules, consent rules | Nothing |
| Data (Room databases, DataStore, content, download manager, export and import, API and update clients) | Persistence, files and the network clients | Domain |
| Platform (alarms, notifications, audio service, download service, widgets, permissions, package installer) | Android integration; receivers finish in milliseconds | Domain |
| Backend (TypeScript Edge Functions) | AI relay and queue: device authentication, rate limiting, provider call, response validation | Shared contracts |

**Key flows**

1. Reminder: the schedule engine computes the next occurrence from rules, mode and quiet hours; Platform arms an alarm. No network, no AI, no consent involved.
2. Content: screens read religious content from content.db by occasion or collection (section 9).
3. Audio: the user downloads or imports a recording; only local files are ever queued for playback (section 10).
4. Learning: UI actions and consented signals write local observations; a daily maintenance step aggregates, folds them into long-term histograms and prunes routine detail older than 90 days only after the fold is verified, and never touches settings or consent (section 13).
5. Habit suggestions (always available, fallback): simple on-device rules turn the local histograms into proposals, labeled as based on your usage on this device, never as AI.
6. AI analysis (core feature): after the user's consent (section 14) the app builds anonymized, rounded observation digests and sends them to our backend, never to the provider directly. A daily analysis (incremental and light, run when there is something to analyze) and a weekly analysis (deeper, reusing the daily findings) are queued; the backend holds the key, checks the install token and caps, deduplicates and calls Groq, which analyzes the digest and returns structured findings, inferences, content orderings and (weekly) proposals. The backend validates the answer, the app validates it again and checks each inference against its own evidence (section 12.9), then shows proposals as suggestions and applies one only when the user approves it (Level 2); at Level 3 it applies changes only within the user's permissions (section 11). Details are in 11.8; the data flow and what Groq receives are in 14.2.
7. Update: the app checks GitHub's public release data, notifies the user, and installs a verified APK only after the user confirms (section 22). Religious content packages are checked and verified separately and swapped in safely (section 22.12).
8. Prayer times: computed on the device from the user's location, method and time zone, cached for 30 days, and used as display data and schedule anchors (section 18).
9. Places and context: the user's manual places, modes, declared emotional state and the time produce the current context, which selects reviewed content (sections 9 and 17).

**Failure behavior [Confirmed]:** if the internet, our backend or the AI provider is unavailable, or consent is declined or withdrawn, nothing else breaks. Reminders, tasbeeh, content and audio already on the device continue, and on-device habit suggestions remain available and are never described as AI.

**Process model:** no always-running service. The foreground services are audio playback while audio plays, and the downloader while a download runs.

## 7. Project folder structure

One repository for development. Modules are split only where a boundary protects something, because every extra module adds build time and complexity. Where releases are published is decided in section 22.

```
rafiq/
  app/                    UI, navigation, platform integration (alarms, audio, downloads, widgets, installer)
    src/main/res/
      values/             English strings (default) and plurals
      values-ar/          Arabic strings and plurals
      font/               Bundled fonts
    src/main/assets/      content.db (generated, never edited by hand)
  core/
    domain/               Pure Kotlin: models, schedule engine, rules, validators, retention and consent rules
    data/                 Room databases, DataStore, download manager, export/import, API and update clients
    designsystem/         Design tokens, theme, shared components
  shared/
    contracts/            Versioned request/response, event and update-manifest schemas (JSON Schema) and shared test fixtures
  backend/                Edge Functions, SQL migrations, Docker adapter
  benchmark/              Macrobenchmark tests and Baseline Profile generation
  content/
    units/                Reviewed texts: Arabic, references, translations, review status (JSON)
    collections/          Collections, occasions and topics (JSON)
    sources/              Source and licence register with permission evidence
    schema/               Content schema
  audio-catalog/          Catalog source files and schema (metadata only, no audio files); built into content.db by tools/
  tools/                  Content builder and validator, string check, size report, release script
  deploy/                 docker-compose.yml and .env.example (names only)
  docs/                   Documents listed in the Project Instructions; DECISIONS/; INSTALL_TESTERS; test plans per phase
  .github/workflows/      Build, test, reports
```

The keystore and its passwords are never in this repository. Audio files are never in it either.

## 8. Database overview and learning data

All records use client-generated UUIDs, an updatedAt timestamp and soft-delete markers, so sync can be added later without a schema rewrite. Two Room databases keep different concerns apart. content.db holds the religious content: read-only on the device, shipped prebuilt and replaced as a whole. user.db holds everything the user creates or the app records. They share no foreign keys; user data refers to content by stable text keys, so a content update can never damage user data (section 9).

| Table group | Database | Main tables | Notes |
|---|---|---|---|
| Religious content | content.db | text_unit, translation, reference, source, licence, collection, collection_item, occasion, topic, search tables | Section 9 |
| Routine | user.db | schedule, schedule_rule, context_mode, quiet_hours | Rules are data, not code, so proposals can change them safely |
| Activity | user.db | reminder_log, tasbeeh_session, completion, daily aggregates | Routine detail: 90 days, then folded (13.2) |
| Audio catalog | content.db | audio_source, reciter, audio_recording | Section 10; moved from user.db in v0.3.10 |
| Audio user state | user.db | audio_download, audio_import, playlist, playlist_item | Section 10 |
| Personalization | user.db | preference (language, digit style, update settings), limit_policy, interaction_event, observation_digest (last sent copy, for the preview), recommendation, ai_transmission_log | Mixed by purpose: preference and limit_policy are settings and are kept; the rest is routine detail with the 90-day rule (13.2). The AI-independent learning store |
| Private | user.db | mood_entry, place, consent_record | mood_entry is routine detail (90 days, then a date-free histogram, section 13); a place the user saved or confirmed and consent_record are kept (settings and consent, protected from cleanup); a mood answer leaves the phone only inside an anonymized digest under the AI analysis consent (14.2), never coordinates or place names; the consent record keeps the text version, time and choice |

**Learning data is Rafiq's, in a stable versioned format.** Three records are defined in shared/contracts, each with a schemaVersion field:

```
{
  "schemaVersion": 1,
  "type": "interaction_event",
  "id": "uuid",
  "occurredAt": "2026-12-06T08:15:00Z",
  "localTimeBucket": "morning",
  "mode": "work",
  "scheduleId": "uuid",
  "action": "snoozed",
  "latencySeconds": 42
}
```

- **interaction_event:** one user action, with coarse time bucket and mode name only. No coordinates, no mood.
- **observation digest:** an anonymized, rounded record of recent observations built on the device from consented signals (section 14.2). It is sent to the backend and Groq only with AI analysis consent, and the last copy is kept locally so the user can preview it. It replaces v0.3.4's weekly learning summary, which was a conclusion computed on the device. Daily and weekly digests are built from the same records.
- **recommendation:** a structured proposal with a target schedule rule, the proposed change, a rationale code, the provider and model name, and a status (proposed, accepted, rejected, expired).

Because events and summaries are provider-neutral, switching provider changes only the backend adapter and history is never rebuilt. A recommendation has a source field (on-device rules or an AI provider name) so the app labels each suggestion honestly. Suggestions carry reason codes, not text, so their wording always comes from localized resources. user.db has real Room migrations, written and tested from every released version, with a pre-migration copy and a recovery path (section 22). content.db is replaced, never migrated.

**v0.3.3 additions to user.db.** The tables below complete the user-data model for learning, AI levels, places, prayer times and content updates. All use client UUIDs, updatedAt and soft deletion.

| Table | Holds | Notes |
|---|---|---|
| routine_observation | Behavior key, date, time bucket, origin (explicit, observed) | Raw material for patterns; pruned under section 13 |
| routine_pattern | Pattern key, state (insufficient, tentative, stable, possible_change), confidence score, evidence count, first and last seen, origin (explicit, observed, inferred) | Section 12.6; long-term, kept and updated or superseded (13.3.2) |
| exception_window | Start, end, kind, declared by user or detected | Suspends learning for affected rules; routine detail, 90 days after it ends (13.2) |
| notification_log | Schedule id, planned time, shown time, outcome, suppression reason | Section 19 |
| suggestion | Level, proposal (change type, target rule, bounds), reason code, confidence, status (shadow, proposed, accepted, rejected, ignored, expired, reverted), provider and model name | Statuses feed the readiness measures in section 11 |
| change_history | Suggestion id, who applied it (user or automatic), before, after, applied and undone times | Undo and history |
| ai_permission | Change type, enabled, bounds | Level 3 permissions |
| ai_state | Current level, date entered, latest readiness snapshot | |
| place and place_visit | Name, kind, optional position and radius; recognized visits | Local only; section 17. A place the user saved or confirmed is a setting and is kept; place_visit is routine detail (90 days, 13.2) |
| prayer_settings and prayer_day | Method, Asr setting, adjustments, location choice; cached 30 days of times | Section 18 |
| content_state | Active and previous content slot, installed content version, last check | Section 22.12; content.db itself stays separate |
| content_ref_status | For each stable key the user data refers to, whether it is available, replaced or withdrawn | Written after each content update |

**Relationships and migrations.** user.db refers to content only by stable keys, so content updates never run migrations on user.db and never write to it except content_state and content_ref_status. user.db migrations are written and tested from every released version, with a pre-migration copy (section 22). Deleting a pattern or suggestion never deletes the schedule it was about.

### 8.x Additions in v0.3.4 and v0.3.5 [Recommended]
New user.db tables, all local: `consent_record` (category, text version, choice, time); `signal_setting` (tier, enabled, last permission state); `usage_aggregate` (day, active-period buckets, no app names); `histogram_bucket` (day kind or profile, action, 30-minute bucket, recency-weighted value, count, last seen, and a previous-regime slot, 13.3.2); `inference` (kind, value, origin, source, confidence, first seen, last confirmed, supersedes, status, expires; see 12.10); `server_outbox` (unsent summaries and deletion requests, with client ids for idempotency). The existing `place_visit` window becomes 90 days. **v0.3.5 adds:** `observation_digest` (the last sent digest, local, for the preview screen); `place_label` (anonymous label Pn, local name, optional user-chosen kind, centroid and radius kept only here); `place_candidate_cell` (coarse grid counters for unconfirmed candidates, no raw samples, 17.1.3); `place_episode` (label, day, start, end, rounded); `daily_finding` and `weekly_finding` (11.8); `outcome_counter` (suggestion outcomes per change type); `fold_log` (verified folds, 13.3); `mood_histogram` (state counts per day kind and time bucket, no dates, replaces mood entries after 90 days); the `inference` table gains `produced_by` and `guard` fields (12.10). Every user.db table declares its retention class (routine detail, learned summary, settings and consent, or working data; 13.2), the retention job touches only routine and working tables, `mood_entry` is routine detail kept 90 days, and the user has no control over retention periods (13). Migrations keep every existing table; the new tables are added in Phase 5 with tested migrations.

## 9. Religious content architecture

This is the most sensitive part of Rafiq. The design separates five questions that are easy to mix up: what the text is, where it came from, how it is cited, what we may legally do with it, and how the app uses it.

**The design in one paragraph [Recommended].** Every distinct religious text is stored once, as a text unit. A text unit holds its Arabic original (verbatim), its translations and its references (how scholars cite it). Sources and licences are their own records, so attribution is never confused with permission. Content reaches screens through collections (ordered lists such as morning adhkar) and occasions (when something applies, such as morning or entering the home). Repetition counts and order belong to the placement of a text in a collection, not to the text, because the same wording can be recited a different number of times in different places.

| Entity | Purpose | Key fields | Notes |
|---|---|---|---|
| source | Where a text was obtained | name, kind, publisher or translator, edition or version, URL, retrieved date, checksum, licence | One row per upstream source (for example Tanzil, QuranEnc, Sunnah.com) |
| licence | What we may do with it | name, permission status (cleared, pending, denied), allows bundling, allows offline copy, requires verbatim, requires attribution, attribution text, evidence (link and hash of the saved terms page), reviewed on | Separate from source: a trusted source can still be not cleared |
| text_unit | One distinct religious text | stable key (never reused, for example quran:2:255), kind (quran_ayah, hadith, dhikr_text), arabic_text, arabic source, content hash, review status | arabic_text is stored exactly as in its source; display never normalizes it |
| text_relation | Links between units | from unit, to unit, type (excerpt_of, variant_of, virtue_of, context_of) | A dhikr can point to the hadith it is taken from without copying the hadith |
| reference | How the text is cited | unit, scheme (quran, hadith collection, book), collection, number, book and chapter, grading and grader where the source gives one, citation text, URL | A unit can have several references (a hadith found in two collections) |
| translation | One translation of one unit in one language | unit, locale, text, translator, edition, its own source, review status | Own source and licence; several per unit are allowed and one is preferred per locale |
| collection | An ordered set shown to the user | key, kind (occasion set, topic set, plan), localized title, version | Titles are interface text stored per locale |
| collection_item | A unit placed in a collection | collection, unit, position (gaps of 10), repeat count (or minimum and maximum), timing code, optional flag | Order and counts live here |
| occasion | When something applies | key, parent (after prayer contains after fajr), timing rule code (for example anchored to prayer times), sort | Used by schedules and notifications; names come from string resources |
| collection_occasion | Many-to-many link | collection, occasion | One collection can serve several occasions and the other way round |
| topic and unit_topic | What a text is about, for filtering | topic key, localized name; unit, topic | Occasion is when, topic is what |
| search tables | Full-text search | Arabic search text (diacritics removed, letter variants normalized) and English search text, generated when the database is built | The displayed text is never altered to make it searchable |
| content_meta | Package identity | content version, schema version, build date, minimum app version | Used by updates |

**No free-text instructions or virtues.** I deliberately have no table of free-text instructions or virtues. A virtue or a ruling is itself a religious claim, so it exists only as a sourced text unit linked by text_relation. Repeat counts and timings are structured data that the interface shows as localized strings such as a multiplication sign with the number, or after Fajr. This keeps unsourced prose out of the app.

**Context-aware classification [Confirmed requirement, Recommended design].** Rafiq must be able to offer content that fits the user's current situation: an emotional state, a place, a daily activity, a time, a worship context or a specific occasion. The categories below are examples, not a closed list, and new ones must be addable as data without restructuring the database.

| Facet | Examples (not exhaustive) |
|---|---|
| Emotional and psychological state | Sadness, anxiety, fear, distress, gratitude, happiness, seeking reassurance, repentance |
| Place | Home, mosque, travel, entering or leaving a place |
| Daily situation or activity | Waking, sleeping, eating, drinking, dressing, leaving or returning home |
| Time context | Morning, evening, night, before sleep, after prayers |
| Worship context | Prayer, fasting, remembrance, repentance |
| Specific occasion | Any occasion the content team adds later |

How it is modeled:

- **Facets and tags are rows, not columns or enums.** A context_facet table lists the kinds of context; a context_tag table lists the values (key, facet, optional parent, localized name). Adding "exams" or a new language is a new row in the content files, not a schema change. The app builds its filters from these tables, so a new category appears without new code.
- **Many classifications per item.** unit_context links a text unit to any number of tags across facets. The existing topic tables still hold light keywords for search; context tags carry the relation type below.
- **The text is never touched.** arabic_text and its content hash live in text_unit. Classifications, references and translations are separate rows, so re-classifying an item never changes its wording.
- **Prescribed versus general [Confirmed requirement].** Each unit_context row has a relation type. *prescribed*: a cited source explicitly ties this text to this situation, and the row must point to the reference that does so. *general*: a general supplication or remembrance that may suit the situation, with no claim that it is prescribed for it. The interface shows the two under visibly different headings, written in localized strings, and never presents a general item as prescribed.
- **Retrieval by current context.** The app passes the user's current context (the active mode, the time, a place or situation or state the user chose) and receives items whose tags match, prescribed first, then general, with parent tags expanded (for example a travel tag includes its children). Emotional state is only ever selected by the user and is never inferred. It is used on the device to match tags; when the user has turned on AI analysis, the same declared state is also sent to the AI provider as a structured code (day offset, time bucket, state code), never as free text, and never otherwise (12.4, 11.8.6). *(RC-4, MJ-4: v0.3.7 said it was never sent, which contradicted 12.4 and 14.2.)*
- **Grounded recommendations only.** A contextual recommendation can show only items that carry a reviewed unit_context row, and the screen can show its basis from the reference data. Nothing is recommended because a model thinks it fits an emotion. AI may reorder or filter among already-tagged candidates for schedule suggestions (section 11); it cannot add, change or invent a tag, a text, a wording or a ruling. **Ranking rule (user decision, OI-6):** within one tag, candidates can carry different numeric scores from the on-device tag match, and Groq may rank them by personal relevance. Prescribed candidates and General candidates are always ranked separately and a General item is never placed above a Prescribed one for the same context; Groq cannot change a score's meaning, a tag or a classification; and every stored ranking is checked again against `content_ref_status` when it is displayed, so an item withdrawn or disputed after the ranking was cached cannot appear (22.12).
- **Who classifies.** Classification rows are written in the content files and checked by the build tool: every prescribed row needs a reference, every row needs a review status, and only reviewed rows ship. A reviewer for each language is needed (section 27).

Illustrative example (structure only; the units and tags are placeholders, real ones come from reviewed sources in Phase 1): a dhikr unit tagged with the place tag "entering the home" as *prescribed*, with the reference that says so; a Quran-verse unit tagged with the state tag "distress" as *general*; both can also carry a time tag. The screen for "entering the home" lists the first under its prescribed heading; a user who selects "distress" sees the second under the general heading.

**Hadith rule [Confirmed].** Rafiq is not a hadith-studies application. For each hadith it uses the most reliable, established wording and prefers the strongest accepted version. The user-facing screen shows the Arabic wording, the translation in English mode, and one concise source and reference (collection and number). Chains of narration, multiple narrations and grading discussions stay out of the interface; a grading given by the source may be stored for reviewers but is not displayed. If the wording or reliability cannot be established with confidence, the hadith is not included until a qualified reviewer has cleared it.

**Hadith policy clarified [Confirmed, Recommended mechanics].** The v0.3.2 rule stays: the strongest established wording, shown simply. What is now explicit: a hadith is eligible only if the approved source or a recognized scholarly grading recorded internally says it is accepted (sahih or hasan). A narration graded weak is excluded by default and is never shown as authentic; including one would need an explicit written content-policy decision by you and the reviewer, and no such decision exists. The grading, chain and variants are stored for reviewers only and are never shown in the normal interface. If wording or reliability cannot be established confidently, the unit stays pending and is excluded from every production build.

**User-facing display [Confirmed].** The Arabic text is visually dominant. When English is available it appears below the Arabic in a smaller size. One concise source line may appear. No chains, grading discussion, scholarly notes or database metadata appear in the normal experience, and the app is not a research interface.

**Three kinds of recommendation, never mixed [Confirmed].**

| Type | Meaning | Where it comes from | Label shown |
| --- | --- | --- | --- |
| A. Prescribed | An established source connects this text to this situation, occasion or activity | A reviewed unit_context row of relation prescribed, with its evidence | "A remembrance prescribed for ..." |
| B. General | A general dhikr or supplication that may suit the situation, with no claim that it was prescribed for it | A reviewed unit_context row of relation general | "A general supplication that may suit ..." |
| C. Personal | Chosen for the user's habits or routine, not because of a religious ruling | The learning model ordering already-approved items | "Suggested based on your routine" |

Type C only orders or surfaces items that are already approved for display; it never changes labels A or B, and it is always shown under its own label. The explanation lines come from localized strings filled with the context name from reviewed data. Groq cannot create, change or supply a reason; the text of an explanation never comes from a model.

**Evidence required for a classification [Recommended].**

| Relation | Required evidence | Who may approve |
| --- | --- | --- |
| prescribed | The reference of a primary source that explicitly states the situation or occasion for this text (a verse, or a hadith collection and number), recorded as an evidence link on the unit_context row, plus the reviewer's name and date | One named qualified reviewer, plus the automated checks (v0.3.4; the stricter two-person rule is decision B18) |
| general | A reviewer's approval of the fit, recorded as relation general with a short internal note; no claim of being prescribed | One qualified reviewer |
| Any | The text unit itself is already cleared (source, licence, wording) | |

**Who is authorized.** Reviewers are named people with recognized religious training for Arabic content, and a language reviewer for each translation. Their identity is a product decision (section 27). AI is never a reviewer and never creates or approves a classification.

**Conflicts, correction and withdrawal.**
- If two reviewers disagree or two sources conflict, the row stays pending and is not shipped.
- A shipped classification that is challenged becomes disputed, is excluded from the next package, and the decision is recorded in the content decision log.
- A correction creates a new revision of the row (revision number, date, reviewer, reason); old revisions stay in the content repository's history.
- A withdrawal sets the row or unit to withdrawn; the next content package carries a withdrawn list so installed apps stop showing it (section 22.12).

**Combining several contexts at once [Recommended].** A user may be in the morning, at university and anxious at the same time. For one request the app collects the current contexts, each with a certainty (declared by the user 1.0; known from time, schedule or mode 0.9; inferred at medium confidence or above 0.6; inferred below medium is not used), then scores each candidate item as the sum over matching contexts of relation weight times certainty (prescribed 3, general 1), capped so many weak matches cannot beat one strong prescribed match. Results are ordered by score and grouped under their label. Defaults: at most 5 items on a screen, 1 per notification. **Context priority:** a user-declared context outranks one known from time or place; a prescribed match outranks a general one; type C ordering applies only among items with equal score. **Duplicates:** an item that matches several contexts appears once, labeled by its strongest relation; items related by variant_of or excerpt_of are treated as the same item; an item shown in the last 24 hours is suppressed from automatic suggestions unless the user scheduled it. Weights and caps are initial values to calibrate in Phase 1.

**Review and approval workflow [Recommended].** The workflow runs in the content repository, not in the app, and only approved content reaches production.

1. **Add:** an author creates the unit, translation and classification files in content/ with status draft.
2. **Verify the wording:** the Arabic text is taken from a cleared source and compared character by character with a second independent source (section 9 sourcing workflow); differences go to the reviewer.
3. **Verify the source:** the reference (verse or hadith collection and number) is checked against the primary source; for a hadith, the internal grading is recorded and the eligibility rule above is applied.
4. **Select the wording:** the reviewer chooses the approved wording and records the choice and reason.
5. **Review translations:** the language reviewer approves each translation against its published source; no machine translation.
6. **Review classifications:** the evidence rules above are applied per row.
7. **Record approval:** the reviewer's name, date and revision are stored in the review fields; the build tool refuses to include any item whose required approvals are missing.
8. **Publish:** the build tool validates the schema, checksums, licences, evidence and review state, then builds content.db and a signed package (section 22.12).
9. **Correct or withdraw:** an issue found later (also via the in-app "report a mistake") reopens the item; it is disputed, corrected or withdrawn as above, and a new package is published.

**Review states.** draft, in_review, approved, disputed, withdrawn. Only approved is included in production datasets. Whether pending items may appear in your own personal builds is your call and risk, as stated below; I recommend including only approved items.

**Two databases, and why [Recommended].** content.db is read-only on the device. It is built by our tooling, shipped as an asset and replaced when the content version changes. user.db holds user data and has real migrations. Because content.db is replaced rather than migrated, a content update cannot corrupt user data, and a corrected text reaches everyone without a data migration. The trade-offs: there are no foreign keys across the two databases, so user data refers to content by stable key and the app hides an item gracefully if a future content version removes it; and the app opens two small databases. I rejected a single database seeded by importing JSON at first launch because it mixes user data with replaceable content and parses data on startup.

**How content gets into the app [Recommended].** The source of truth is reviewed JSON files in content/: one per unit (Arabic, references, translations, sources, review status) plus collection, occasion and topic files. A build tool validates them and generates content.db, including the search tables. The APK ships it as a prebuilt asset, so first launch parses nothing. Adding or correcting content means editing files and running the tool, not changing application code; a content-only release travels through the normal update path (section 22). Downloadable content packages (the same manifest and hash scheme, with a schema-compatibility check) can come later without changing this model. In Room, entities live in a content package with read-only DAOs and indexes on the unit key, collection_item (collection, position), translation (unit, locale), reference (unit) and both sides of collection_occasion. A Phase 1 spike confirms how Room's prebuilt-database mechanism behaves when the database version increases, since replacement relies on it.

**How the app retrieves content [Recommended].**

- A screen for an occasion: a schedule rule gives an occasion or collection key. The query reads collection_item in position order, joins the text unit and its primary reference, and joins the preferred translation only when the app language is English. Arabic mode never touches translations, which enforces the display rule and saves work.
- A notification or widget: one unit by key, plus its translation in English mode.
- Search: the query is normalized the same way as the search tables, matched against the Arabic or English search table, joined back to the unit, then filtered by topic or occasion. Results show the Arabic and, in English mode, the translation.
- Random or daily dhikr: choose from the collections the user allows, using a stored cursor so repeats are controlled.
- The UI receives small read models (unit, optional translation, reference, placement) from transaction DAOs, not raw entities, so screens do not depend on table layout.

**Worked examples.** These show structure only. The units, wording and numbers are illustrative placeholders; real content and counts come from reviewed sources in Phase 1 and are never invented or generated by AI.

| Collection | Position | Unit key | Repeat | What it shows |
|---|---|---|---|---|
| morning_adhkar (occasion: morning) | 10 | quran:2:255 | 1 | A Quran verse placed first |
| morning_adhkar | 20 | dhikr:subhan-allah-wa-bihamdihi | 100 | The same dhikr unit used here ... |
| evening_adhkar (occasion: evening) | 10 | dhikr:subhan-allah-wa-bihamdihi | 100 | ... and here, as one stored text with two placements |
| general_remembrance (occasions: any time) | 30 | dhikr:subhan-allah-wa-bihamdihi | 1 | A third placement with a different count |

A single dhikr on several occasions is therefore one text unit with several collection_item rows; a schedule rule points at an occasion or a collection, never at text. The morning and evening collections are different rows in collection, so their order and counts can differ without duplicating any text.

| Example | Rows involved |
|---|---|
| A hadith with Arabic and English | text_unit (key hadith:bukhari:1, kind hadith, arabic_text taken verbatim from a cleared Arabic source, content hash); reference (scheme hadith collection, collection bukhari, number 1, grading as given by the source); translation (locale en, the published translation text, translator and edition, its own source, review status). English mode shows the Arabic block, the translation beneath it and two source lines; Arabic mode shows the Arabic block and its citation only |
| A Quran verse with reference and translation | text_unit (key quran:2:255, kind quran_ayah, arabic_text from Tanzil's Uthmani text, unchanged); reference (scheme quran, surah 2, ayah 255, citation Al-Baqarah 2:255); translation (locale en, a published translation with its own source; shipped only when its licence is cleared) |

**Avoiding duplicate texts.** The unit key is unique, and the build tool rejects two units whose normalized Arabic text is identical unless one is explicitly marked as a variant of the other. An excerpt of a longer hadith is its own unit with an excerpt_of relation, not a copy.

**Sourcing and verification workflow [Recommended].**

1. Choose candidate items from a reference index. Hisn al-Muslim's chapters can serve as an index of what to include, not as a text source.
2. For each item identify the primary reference: the verse, or the hadith collection and number.
3. Take the Arabic text from a source whose licence is cleared, and record the source and licence entries.
4. Compare it character by character with a second independent source. Any difference goes to the qualified reviewer, who decides which wording is correct.
5. Take the English translation from a published, licensed translation, and record the translator, edition, source and licence separately from the Arabic. No machine translation, no paraphrase, no AI involvement.
6. A qualified reviewer for each language marks the unit cleared. Who the reviewers are is an open question (section 27).
7. The build tool checks the schema, that every Arabic text matches its source checksum, and that every shipped item has an Arabic source and reference, and an English translation with its own source and a cleared licence.
8. Only cleared units enter public builds. Pending units stay in content/ and are excluded.
9. Corrections follow the same path and raise the content version. The app offers a way to report a mistake.
10. Licences are re-checked at every content release, and the evidence (link, date and a hash of the saved terms page) is kept in the register.

**Licensing status [Verified from official pages or excerpts; this is not legal advice].** A trustworthy source is not automatically a redistributable one, and attribution is not permission.

| Source | What I found | Consequence |
|---|---|---|
| Tanzil Quran text | Creative Commons Attribution 3.0; verbatim copies may be copied and distributed, changing the text is not allowed, the copyright notice must travel with every verbatim copy and derived file containing a substantial portion, and updates are published on tanzil.net/updates. **Verified only from secondary copies** (a book quotation, a dataset card and an attribution page, retrieved 2026-12-09); Tanzil's own terms page could not be opened (it returned "This topic does not exist yet"). The text version on its news page is 1.1 of 2021-02-12 | Usable with attribution; stored unchanged; attribution on the About screen. **[Open]** confirm the terms and the current version on tanzil.net/download before Phase 1 ships anything. Because edits are forbidden, display-only changes (diacritic stripping for search, font substitution) are made at read time, never in the stored text |
| Quran Foundation | Terms updated 2026-11-20: text must not be modified; its offline-storage exception does not authorize distributing a prepackaged database of its content; offline copies need its Content Sync with a refresh at least every 7 days; its content may not be used to train or develop AI models | Do not bundle its text or translations in the APK. Its audio rules are in section 10 |
| QuranEnc.com translations | Its home page says translation contents can be downloaded and re-published subject to its Terms and Policies (the terms page itself was not read; only the first part of the home page was retrieved). It lists English translations from Rowwad Translation Center, Noor International Center (listed as "Saheeh"), Hilali and Khan, and one in progress; downloads exist as XML, CSV, Excel, SQLite and API for several | Candidate source for the English Quran translation; the Terms and Policies page and each translation's own conditions are **[Open, Phase 1]** and must be read before any translation is bundled |
| Saheeh International | One open-source project says it is provided with no rights reserved; another says it uses the Noor International edition via QuranEnc, republished unmodified | **[Open]** confirm the exact edition and terms at the publisher before use |
| Sunnah.com | Its About page (read 2026-12-09) says the Arabic comes from two other sites (one now defunct) and the English from various translators; it states "We do not permit the scraping of our data, nor mass reproduction of entire books or collections on other websites"; it offers snapshots through an API (key requested through a GitHub issue; an offline dump is described as not yet available); and it permits reproducing individual hadith or selections for teaching, didactic or presentation purposes | **Bundling a hadith set with its English in the APK or `content.db` is not cleared.** A small hand-selected set reproduced individually with citation may fall inside the permitted use, but that is my reading, not legal advice **[Open]**. Use it now for numbering, grading checks and citation links; get written permission or API terms before bundling its English. The Arabic hadith text can also be taken from primary collections where rights are clearer, decided in B2 |
| Hisn al-Muslim | No clear licence found (2026-12-09): one GitHub database says the rest of its repository "has yet to be assigned a license"; a mobile app listing shows an open-source licence for the app, not for the text; several datasets copy from Sunnah.com | Index only; take texts from the primary sources it cites; copying its own wording needs permission **[Open]** |
| AlQuran.cloud (text) | Terms last updated 2026-06-14 say its Arabic text comes from Tanzil.net and the Quran Academy; extended terms cover fair use, rate limits and translation licensing (not read in full) | Treat as a delivery channel for Tanzil's text, not as a separate licence; read before any use **[Open]** |
| Quranpedia data licence | A data licence dated 2026-08-11 exists; not analysed | **[Open]**, not used |

Until a licence is cleared its units are excluded from public builds. Whether your personal builds on your own phone may include pending items is your call and your risk; I recommend including only cleared items so that nothing has to be removed later.

## 10. Audio architecture

**Decision [Confirmed, v0.3.10; S25].** Rafiq's audio system has two parts.

**1. Rafiq's built-in audio library.**
- **The catalog lives in the content database.** `content.db` holds one record per recording: title, reciter, duration, source, file URL, size, checksum and the other data needed to manage it. It ships with the app and is updated by signed content packages (22.12), exactly like the religious content, so **browsing the library works offline**.
- **The audio files are not in the database and not in the APK.** They are hosted outside the app, at the source's own server or another host whose licence allows it (section 10 sources and B4). A recording's URL points there. Nothing is rehosted by us unless its licence says so.
- **The user browses and chooses what to download.** Nothing downloads automatically.
- **After the download the file is saved in the app's private storage and plays with no internet.**
- **A recording that has not been downloaded is never assumed to be available offline.** Its download button is disabled with a short line when there is no internet.
- **Recording states the user sees:** *available to download*, *downloading*, *downloaded*, and *missing or needs re-download* (the file was deleted, damaged, or failed its check).

**2. The user's personal files.**
- The user picks an audio file with the Android System File Picker (`ACTION_OPEN_DOCUMENT`); no storage permission is needed.
- The app imports it, plays it and adds it to the audio list and to playlists.
- **The file stays on the phone.** It is never sent to the server or to Groq, and its title and name never enter a digest.
- **Copy or link: the first version copies.** See "Importing local files" below for the reason.

**Two things kept apart [Recommended].** Metadata (title, reciter, category, duration, size, URL, checksum, licence rules) and media files (large, device-local, deletable). Metadata is small and ships with the app; a file exists only after a download or an import. The interface never mixes them: an item is playable if and only if a verified local file exists for it.

| Table | Database | Holds | Notes |
|---|---|---|---|
| audio_source | content.db | Provider, licence class, rules (may keep offline, must credit, must delete if withdrawn), attribution text | Rules are data, so a source's terms are enforced uniformly |
| reciter | content.db | Names in Arabic and English, style notes | Shared across recordings |
| audio_recording | content.db | Stable key, source, reciter, titles per language, category, related text key (such as a surah), duration, size, bitrate, format, file URL, SHA-256, catalog version, review and withdrawal state | Read-only on the device; changes only through a signed content package |
| audio_download | user.db | One row per requested download: recording stable key, state (queued, downloading, paused, verifying, ready, failed, missing), bytes done, local path, ETag or Last-Modified, error code, timestamps | State machine below; maps to the four states the user sees |
| audio_import | user.db | A user-supplied file: title, duration, size, name of the private copy, missing flag | Never uploaded; copy only in the first version |
| playlist and playlist_item | user.db | Ordered list of recordings (by stable key) and imports | An item can show as unavailable without breaking the playlist |

**No foreign keys across the two databases.** user.db refers to a recording only by its stable key, as it does for every content item (section 8), and `content_ref_status` records whether that key is still available, replaced or withdrawn. Inside user.db, downloads, imports and playlists use real foreign keys and transactions.

**Catalog delivery [Recommended].** The audio catalog is built by `tools/` from the files in `audio-catalog/` (sources whose terms allow listing them) into `content.db`, is signed with the rest of the content package, and reaches the app through app releases and, from Phase 4, content package updates (22.12). There is no separate catalog download and no catalog refresh request; the earlier idea of a refreshable JSON cache in user.db is removed. A link that stops working at the source is a content problem: the recording shows a failed download with a plain message, and the next content package corrects or withdraws the entry. A source with its own sync rules (Quran Foundation) is handled per source (see sources below).

**What the user sees [Confirmed].**

| State | Look | Behavior |
|---|---|---|
| Downloaded | Check mark, size | Plays offline |
| Available to download | Download icon, size | Online: tap to download. Offline: shown but disabled, with a short line saying it needs internet; never presented as playable |
| Downloading | Progress, with pause or cancel; failed shows retry | Survives leaving the screen; internally queued, downloading, paused, verifying and failed, all shown as one state with the right action |
| Missing or needs re-download | A calm line and one action | The file was deleted, did not match its size or checksum, or the app's check found it gone; one tap downloads it again; playlists keep the item as unavailable |
| Imported | Device icon | Plays offline; if the private copy is gone, shows "needs re-import" |

**Download engine [Recommended].** It is user-initiated only; nothing downloads automatically.

- One or two downloads at a time, queued. A foreground service with a progress notification runs only while the queue is not empty.
- Our own code on HttpURLConnection writes to a .part file, using range requests to resume. Resume is attempted only when the server supports it and the ETag or Last-Modified still matches; otherwise the download restarts. State lives in audio_download so it survives process death.
- When bytes are complete, the file is verified against the catalog SHA-256, renamed atomically to its final name, and only then marked ready. A failed check deletes the file and offers retry.
- Before starting, the app checks free space against the size plus a margin, and asks before large downloads over mobile data.
- Why not DownloadManager: it resumes and survives reboots **[Verified]**, but Android's own security guidance lists weaknesses in it and recommends downloading in the app with an HTTP client and a scheduler instead **[Verified]**. The cost is more code to test. I considered Media3's download framework, which I have not verified; it stores media in a cache rather than as plain files, which makes integrity checks and storage management less direct.
- **Foreground-service time limit (RC-7, MJ-7).** On Android 15 and later a `dataSync` foreground service has a time limit per 24 hours (the audit reports about six hours) and the system calls `onTimeout` when it is reached; a service that does not call `stopSelf()` there is stopped with an error, and starting a foreground service from the background can throw `ForegroundServiceStartNotAllowedException`. **[Verified by the audit; the exact figures and whether user-initiated transfer jobs fit better are re-checked in the Phase 3 spike.]** The downloader therefore implements `onTimeout` (save the `.part` state, stop the service, offer to continue) and downloads start only from a user action in the foreground. **Acceptance criterion (Phase 3):** a test that forces the timeout callback leaves a resumable download, no crash and no stuck notification. This test has not been run.

**Storage and consistency [Recommended].**

- Files live in the app's private storage, so no storage permission is needed and they are removed on uninstall. They are not offered to other apps.
- The database row and the file must agree. At startup, and again at play time, the app checks that the file exists and its size matches; if not, the row becomes missing and the user is offered a re-download. Deleting removes the file first and then updates the row; a crash in between is repaired by the same check. Playlist items are never deleted by this: they simply show as unavailable.
- A storage screen lists downloads with size and date, shows total use and free space, and deletes one, several or all. Deletion never touches imported linked files in their original location.
- When a recording disappears from the catalog, a downloaded copy stays playable unless its source rules say it must be deleted.

**Importing local files [Recommended; first version copies].** The Android file picker lets the user choose audio files without any storage permission **[Verified]**. There are two ways to keep an imported file, and they differ:

| | Copy into Rafiq's private storage | Link to the original place |
|---|---|---|
| Plays offline | Always | Only while the original is still there and its provider is reachable |
| If the user moves or deletes the original | No effect | The item breaks |
| Needs | Free space (a second copy) | A persisted permission on the file; Android limits how many an app can keep, and I did not verify that number |
| Errors to handle | Few (disk full, unreadable file) | Many (revoked permission, vanished provider, cloud files) |
| Privacy | In app-private storage, removed on uninstall | Rafiq keeps a pointer into another app's storage |

**Decision: the first version copies, and does not offer linking.** The reason is reliability: a reminder-and-dhikr app should play what the user imported without depending on another app's storage, and copying removes the largest group of failure states. The cost is duplicate space, which the import screen shows beforehand together with the free space. Linking can be added later if duplicate storage proves to be a real complaint. Deleting an import in Rafiq deletes only Rafiq's copy, never the original. Title and duration are read at import. Nothing about imports leaves the phone.

**Playback with Media3 [Recommended].** One media session service hosts a single player, created on first play and released after a period of inactivity. It receives only local files or imported items, so a catalog item that is not downloaded can never be queued. Playlists are queues, the last position is saved per item, and a sleep timer is a natural early addition. Audio focus, headset controls and lock-screen controls come from the session.

**Streaming and previews: not in the first version [Recommended].** Download-first is simpler (no buffering or cache logic), predictable offline, lighter on battery, and avoids the caching restrictions some audio sources impose. The cost is that a user waits for a download before the first listen; the interface shows progress and a play-when-ready action. The design leaves room: recordings already carry their URL, and a playback source abstraction (local file or stream) can be added later without schema changes.

**Audio sources and licences [Open, decided in Phase 3].** I read the terms of the main candidates. Reciters keep rights in their recordings, and terms differ.

| Source | What its terms say | Fit |
|---|---|---|
| Quran Foundation (terms updated 2026-11-20) | Allows end users to download recitation audio for offline listening and keep it on their device with no time limit, if the user requests it, files stay in private storage, records are kept current through its Content Sync, files are deleted when removed from Content Sync or when asked, and Quran Foundation and the reciter are credited. Files kept elsewhere for more than a week are not allowed, rehosting is not allowed, and it requires a developer account and a privacy policy | Best explicit permission for our design; needs its API credentials on the backend and the sync duties |
| AlQuran.cloud and Islamic Network (terms updated 2026-06-14) | Recitations are licensed to it by the reciters for free non-commercial redistribution; may be streamed, embedded and downloaded for personal and educational use; reciters keep their copyright and may ask for removal | Reasonable for personal use; needs a closer reading before any public release |
| EveryAyah | A third-party survey (2026-08-25) found no site-wide licence, only a requirement to link back, and one reciter set marked licence unknown | Avoid for anything beyond personal experiments |
| Your own imported files | No licensing issue | Always allowed |

**Phase 3 audio scope (RC-7, MJ-7, B4).** Quran Foundation's audio needs developer credentials held on the backend and Content Sync duties, and the backend and its sync arrive only in Phase 6. Therefore **Phase 3 audio is limited to (a) files the user imports (copied, section 10) and (b) at most one catalog source that needs no credentials and no background synchronization, whose catalog entries ship inside the app's `content.db` until Phase 4 adds content package updates**, which can be AlQuran.cloud only after its full terms are read (the page found on 2026-12-09 mentions fair use, rate limits and translation licensing that I did not read in full **[Open]**). The Quran Foundation catalog is a Phase 6 or later addition. This keeps Phase 3 independent of the backend and keeps the phase order.

Audio for adhkar and duas that are not Quran recitation has no source chosen yet **[Open]**.

**First version scope.** Included: the catalog in content.db with offline browsing, single and queued downloads with resume, verification, the four visible states, import by copy, playlists, offline-honest states, storage screen, Media3 playback with notification controls. Left out: streaming, previews, automatic downloads, parallel downloads beyond two, linking imports in place, including imports in the backup file, playlist sync across devices.

**Backup and restore of audio [Confirmed, v0.3.10; S26].** The backup file contains the playlists and the rows describing downloads and imports (what exists, in what order), and **no audio files**: files downloaded from Rafiq's library are not included because they can be downloaded again, and the user's own imported files are not included in the first version and have to be imported again after a restore. The user's own originals were never deleted. After a restore: a playlist item that is a library recording shows "available to download"; an item that is an import shows "needs re-import" and a one-tap action that opens the file picker and reattaches the chosen file to that same item, so the playlist order is kept; a file that no longer exists anywhere can simply be removed from the playlist. A playlist is never deleted or reordered because a file is missing, and nothing downloads on its own after a restore.

## 11. AI architecture and control levels

**Decision [Confirmed]:** AI is a core part of Rafiq's identity, not a removable extra. Groq is the primary provider and its use is settled. Every request goes through our backend, which alone holds the Groq key; the key is never in the Android app or the repository. The provider sits behind one interface so another provider can be added later without rewriting the app. The app's essential non-AI features (reminders, tasbeeh, content, audio, prayer times) keep working when the internet or backend is unavailable. That is a resilience rule, not a reason to weaken the AI capabilities.

**What AI does in Rafiq [Recommended scope].**

| Job | Input | Output | Applied how |
| --- | --- | --- | --- |
| Routine analysis | The anonymized observation digest (sections 11.8 and 14.2), never raw events or coordinates; daily and weekly analyses, 11.8 | A routine description with confidence levels and which patterns look stable, tentative or exceptional | Stored locally as an inference, never as a fact |
| Schedule suggestions | Same digest plus the user's current rules and limits | Structured proposals: enumerated change types, target rule ids, bounds, reason codes | Depends on the control level below |
| Conflict and overload detection | Same digest plus the notification log summary (section 19) | Proposals to merge, move or drop overlapping reminders | Same as above |
| Ranking approved content | A short list of candidate unit keys that already carry reviewed tags, preselected on the phone for the user's declared state or context (sections 9 and 11.8.6) | An ordering of those keys | Only reorders; cannot add, edit or tag |

**What AI never does [Confirmed].** It never creates, rewrites, summarizes or translates a religious text; never creates or changes a religious classification; never decides authenticity or gives a ruling; never changes language, privacy, consent, permission, backup or AI-level settings; never changes anything outside the change types the user's level allows. These limits hold at every control level and cannot be granted by any permission.

### The three control levels [Confirmed]

| Level | Name | What AI may do | What the user does |
| --- | --- | --- | --- |
| 1 | Manual control | Nothing. AI does not modify the schedule | Creates and edits every schedule and reminder |
| 2 | AI suggestions | Propose changes and explain them | Accepts or rejects each proposal individually; nothing is applied without approval |
| 3 | Automatic management | Apply changes itself, only within permissions the user defined | Defines what may change and by how much, reviews the history, undoes anything, switches it off at any time |

Level 1 is the default. Level 2 needs the AI consent in section 14. Level 3 is never active at first run and is offered only after the maturity process below. **Change in v0.3.3:** v0.3.2 said every change needs individual approval everywhere. That rule now applies to Level 2. Level 3 is the optional, later, explicitly permitted exception the product owner asked for, with history, reasons and undo. There is no "accept all" at Level 2.

**Level 2 approval screen [Confirmed].** Each proposal shows what changes (from, to), the reason written by the app from a reason code in the user's language, and the confidence level. Accept and Reject are separate per proposal. A rejected proposal is remembered, so it is not repeated until the evidence changes materially.

### Maturity process for automatic management [Recommended design, thresholds to be calibrated]

Automatic management is gated by measurements, not by a calendar period alone. The steps:

1. **Collect and learn:** local events and summaries (sections 12 and 13), no AI output shown.
2. **Silent shadow mode:** with Level 2 consent, the AI proposals are generated and stored as status "shadow", never shown. They are compared with what the user actually did afterwards.
3. **Visible suggestions:** Level 2 as above.
4. **Measure** over at least the minimum window and sample sizes below.
5. **Offer Level 3** only when the user's own measurements meet every criterion, and the user chooses to enable it.

| Measure | Initial criterion for offering Level 3 | Purpose |
| --- | --- | --- |
| Shadow prediction accuracy | At least 75 percent of evaluated timing predictions fall within 30 minutes of the user's actual behavior, with at least 60 evaluated predictions over at least 4 weeks | Shows the model understands this user |
| Acceptance of visible suggestions | At least 60 percent of at least 20 decided proposals accepted | Shows proposals are wanted |
| Reversals | At most 10 percent of accepted changes undone by the user within 7 days | Shows accepted changes were right |
| Incorrect-assumption reports | At most 10 percent of proposals marked "this is not my routine" | Catches wrong inferences |
| Ignored proposals | Ignored proposals tracked separately from rejected; more than 40 percent ignored blocks the offer (the user may be disengaged, not satisfied) | Avoids reading silence as consent |
| Routine stability | The patterns behind the proposals are in the "stable" state (section 12) | Avoids acting on tentative patterns |
| Validator health | Provider responses rejected by the validator under 5 percent over the window | Shows the integration is reliable |

These numbers are my initial proposals. Their purpose is explained in the table; they are calibrated with your own data in Phase 8 before Level 3 (readiness measures are recorded from Phase 6) is built, and you approve the final values then (section 27).

### Level 3 boundaries [Confirmed principles, Recommended defaults]

- **Permissions are per change type.** Allowed types are an enumerated list (for example shift a reminder time, shift quiet hours, reduce the frequency of one reminder). Each has an on/off switch and a bound. Defaults: shifts of at most 30 minutes, at most 2 automatic changes per week, at most one change to the same rule per week.
- **Never automatic:** religious texts and classifications, language, privacy and consent settings, permissions, deleting schedules, backup settings, and the AI level itself.
- **History and reasons:** every automatic change is logged with before, after, reason code, confidence and time, visible in a history screen.
- **Undo:** one tap per change and one tap to undo everything changed in the last 7 days.
- **Automatic pause:** if the user undoes two automatic changes within a week, Rafiq drops back to Level 2 and says so.
- **Switch off:** one tap, immediate. Switching off never deletes history.

### Architecture [Recommended]

The backend defines one interface, AiProvider.recommend(request), returning a response. Implementations: Mock (always available, used in tests and development) and Groq. Provider and model names come from backend configuration, never from the app. The interface, schemas, validator and Mock are designed in Phase 0 and built in Phase 6, so AI is part of the foundation rather than an afterthought. Real Groq calls begin inside Phase 6 (work package 6b) on your own data after consent (section 28).

- The request is the observation digest (section 14.2): a schema version, language code, day-level observations rounded to 15 minutes, anonymous place labels with presence episodes, long-term histograms, previous inference records, current rule ids and the user's limits. It has no identifiers, no coordinates, no addresses, no place names, no app names, no free text and no mood other than the user's own declared daily answer (a structured state code with day offset and time bucket), which is included when AI analysis is on and the user answered (14.2).
- The prompt asks the model to choose from enumerated change types. The answer is requested as JSON that follows a schema (using the provider's structured-output option where the chosen model supports it [Assumption, check when building]), and is validated by the backend and again by the app.
- A proposal can refer only to existing rule ids and allowed change types, and carries a reason code, never display text, so no religious claim can enter through AI.
- Groq sees only the backend's address, never the user's device. The backend forwards no device identifier.
- **Paid usage.** You intend to move to a suitable paid Groq arrangement before wider public distribution if needed. The design assumes a quota may be small now and larger later: model, limits and per-device quotas are configuration, and the app needs no change when the plan changes.

### Honest labeling [Confirmed]
On-device suggestions say they are based on your usage on this device, with no AI wording and no sparkle icons. Proposals produced through the provider say they came from an external AI service. Inferences are labeled as inferences.

### Behavior when things fail [Confirmed]

| Situation | Result |
| --- | --- |
| No internet, backend down or sleeping, quota spent, invalid or malformed response, consent withdrawn, level 1 selected | Reminders and every non-AI feature are unchanged; on-device habit suggestions continue; no error dialog, at most a quiet note in settings |
| Backend cold start (an unreachable backend, section 21.8) | The outbox waits for the daily network job and retries; a user-initiated request shows a quiet waiting state and times out gracefully |
| Validator rejects a proposal | It is dropped and counted; the user never sees it |

### Younger users and provider terms [Open, can wait until before public distribution]
Rafiq is for everyone and is not restricted to adults, and nothing in this plan blocks your own use of the AI. Groq's Services Agreement requires the account holder to be 18 or older and leaves compliance for end users to us [Verified earlier, not re-investigated]. So before wider public distribution the plan needs a short terms and child-data check done together with the paid arrangement. Until then the design already minimizes risk: only coarse summaries leave the phone, no identifiers, no free text, explicit consent. My recommended default is to keep AI available to everyone who consents, with that minimal data, and to adjust only if the check requires it. This is a pre-public checkpoint, not a Phase 0 question.


### 11.8 AI architecture: Groq as analyst, daily and weekly analysis [rewritten in v0.3.6]
**Groq is the primary analyst of the user's routine** [Confirmed]: patterns, rest window, day structure, place roles, routine changes, exceptions and proposals. There is no chat interface. The phone collects and prepares data, hides what must be hidden, checks the evidence and limits locally, and applies results under the user's control level. Nothing here reduces Groq's role; the limits below are Groq's real quota and the user's consent.

#### Engineering evaluation of "daily and weekly analysis" [Recommended; the goal is kept, the literal execution is improved]
**The goal [Confirmed]:** an app that learns from changes in the user's life. **My evaluation:** two identical heavy analyses run mechanically every day and every week would be wasteful for a technical reason, not a quota reason: each would re-send and re-process nearly the same data, and the weekly one would rediscover what the daily one already found. A better design with the same goal gives them different jobs, the second building on the first. Quota is not a reason for this split (11.8.5):

| | Daily analysis | Weekly analysis |
| --- | --- | --- |
| Purpose | Track recent change: update the picture of the last day, notice changes worth attention, flag possible exceptions, refresh the content-relevance entries for the day | Review the longer picture: compare days and conditions, confirm, weaken or supersede earlier inferences, separate temporary from stable change, produce schedule proposals |
| Input | The one day record (about 200 tokens), the compact current knowledge (active inferences, last weekly findings), the day's content candidates | The week's day records (7), the daily findings of the week, long-term histograms, all active inferences, the content candidates |
| Size (estimate) | About 2,000 to 3,000 tokens per call | About 5,000 to 7,000 tokens per call |
| May change | Findings; exception candidates; content-relevance entries; confirmation timestamps | Everything the daily may change, plus inference state (tentative to stable, supersede), place roles, proposals |
| May not | Promote a pattern to stable, supersede a stable inference, or produce a schedule proposal on one day's evidence | Contradict the evidence guard |
| Runs | Every day that has meaningful new data (11.8.2) | Weekly, always when there is new data |

**Reuse, not reprocessing.** The daily analysis writes compact **daily findings** (kind, day offset, confidence, the evidence it cited) that the phone stores. The weekly analysis receives the week's findings and does not rediscover what the dailies established. Both receive the same long-term histograms and prior inferences, so conclusions accumulate instead of restarting. Day records are small, so the weekly still sees them for cross-day comparison; the saving is in the reasoning, the tokens and the repeated conclusions.

#### 11.8.1 What Groq returns (structured JSON, no display text)
1. **Inferences**: kind, value, confidence 0 to 1, the evidence it relied on (signals and day offsets), and whether it confirms, weakens or supersedes a previous inference. Kinds: rest window, day structure, activity rhythm, place role (for example "P1: likely home, 0.86"), routine change, exception candidate.
2. **Daily findings** (from the daily analysis) and **weekly findings** (from the weekly).
3. **Content relevance entries**: for a declared state or context, an ordering of approved content keys taken from the candidate list in the request (11.8.6).
4. **Proposals** (weekly only): enumerated change types on existing rule ids, with bounds and reason codes.
5. **Questions for the user** as codes (for example "confirm what P2 is"). The app decides whether and when to ask.
All conclusions are probabilities, never facts. A place role is a hypothesis the user can confirm (which makes it explicit and outranks the inference) or reject.

#### 11.8.2 When the daily analysis runs: the new-data gate [Recommended; replaces v0.3.6's deviation-based change gate]
**Intended behavior [Confirmed].** Every day the app does its daily maintenance and builds the day's observation record from what it collected (always, locally). A daily request goes to Groq **when the record contains meaningful new information**. A day without it produces no request, so no empty or pointless call is made. A skipped day's record stays in local detail (90 days, section 13) and goes to the weekly analysis.

**What "meaningful new information" means: a data test, not a judgment.** At least one observation from an enabled, consented category that was not in a digest already sent: an interaction or reminder outcome, a usage or charging interval, step counts, a presence episode or a new place candidate, a declared mood answer, a newly declared answer or exception, or the user's response to a suggestion. Coverage flags alone are not an observation. The gate checks only presence and novelty. It does not compare the day with the usual one, draws no conclusion and sends nothing, so the interpretation stays entirely with Groq. A manual refresh also makes a request, once a day by default, unless nothing has changed since the last digest, in which case the existing result is shown.

**What changed from v0.3.6 and why.** v0.3.6 ran the daily analysis only on a deviation from the long-term envelope, a new place, an exception, a rejection streak or a new mood state, plus every day for the first 14 days. Deciding what counts as a deviation is itself an analysis: it moved part of Groq's job onto the phone, it could hide the slow changes the daily analysis exists to notice, and it made the personal installation's behavior depend on a gate tolerance. It also presented the owner's own daily analysis as an open decision (B21). Both are corrected: the daily analysis runs every day that has new data, and the first-14-days special case is no longer needed because those days have data.

**The personal installation [Confirmed].** It runs the daily analysis every day it has new data, and the weekly deeper analysis continues as designed. Nothing is capped because of an assumed free-tier quota (11.8.5).

**Server mode.** The `config` function carries `daily_mode`: `daily` (the default, as above) or `off` (the kill switch). A restricted mode for public builds, for example analyzing only days that left their usual envelope, is **not built**. It is a possible outcome of the public-build policy decision (B21), taken before wider distribution on the real provider limits and cost. That decision concerns public distribution only and never changes the personal installation.

#### 11.8.3 Queue, scheduling, duplicates, failure [Recommended]
- **Job kinds and keys.** Kinds are onboarding (the first analysis, up to 14 days), daily and weekly. Each job has a unique key (install, kind, period): the day for a daily, the calendar week for a weekly. Submitting the same key again returns the existing job, so a retry or a double tap creates no duplicate.
- **Duplicates and limits** (server side). The unique key allows one daily and one weekly job per period; a repeated submission with an identical digest returns the existing job; a manual refresh is allowed once a day by default. These values live in configuration (`ai_config` and a per-install `policy`, 21.7), not in the architecture. They prevent duplicate and abusive requests; they are not a quota. A hit is reported to the phone (shown as "already analyzed") and is never silent. They are not lowered for the personal installation because of an assumed free quota.
- **Limits are configuration taken from the real provider.** The model name, tokens and requests per minute and per day, the token estimate per job kind, the retry and backoff parameters and the limits above are server settings that change without an app update. Initial values are placeholders until read from the Groq account's limits page (V1). At run time the worker reads the rate-limit headers Groq returns (`x-ratelimit-remaining-tokens`, `x-ratelimit-reset-tokens`, `x-ratelimit-remaining-requests`, `x-ratelimit-reset-requests`, and `retry-after` on a 429) **[Verified, Groq documentation, retrieved 2026-12-08; the documentation says limits apply per organization]** and lets the gate use the stricter of the headers and the configured budget. Which time window each header describes is read from the documentation in Phase 6 (V2).
- **Coalescing.** If several daily jobs of one install are still queued (the phone was offline), they are merged into one job covering the range, so a week offline costs one call, not seven.
- **Priority and fairness.** Onboarding first, then weekly, then daily; within a kind, installs are served round-robin so one install cannot starve the others.
- **Staggering.** Each install uses its own random offset within a morning window for its daily submission, so submissions do not all arrive at midnight.
- **The minute gate.** A database job every minute releases queued jobs whose estimated tokens fit the minute's budget (a daily is about a third of a weekly, so several dailies fit where one weekly does). The gate is by tokens, not by job count.
- **Merging, not dropping.** Queued dailies of one install older than 3 days are merged into the next daily job, which then covers the range; a queued weekly older than 14 days expires and the phone rebuilds it (both initial values, configurable). Nothing is lost, because every day record stays on the phone until its 90 days end.
- **Failure handling.** An answer that fails the schema or is rejected is retried with a bounded number of attempts and then marked failed; a rate-limit reply from Groq pauses the gate and requeues with backoff; a server error requeues. A failed or late job never affects reminders, and the phone shows at most a quiet note.
- **Offline phone.** Digests wait in the local outbox; the daily network job (below) retries when a connection exists; a stale outbox entry is replaced by a fresh digest instead of sending old data.
- **Network use on the phone.** One platform job per day (not WorkManager, as in section 3), constrained to a network and not low battery, uploads pending digests and fetches finished results in the same short session. It replaces v0.3.5's "at most one network job a week".

#### 11.8.4 Quality of conclusions [Recommended]
- **Missing data.** Every day record carries coverage flags (which signals were available), so Groq can tell "no data" from "none happened". Absent signals lower confidence; they are never filled in.
- **An unusual day.** One day can never create or change a stable pattern (the guard, 12.6); the daily analysis may only flag it, the weekly decides whether it is a temporary exception or the start of a change (the 12.6 "possible change" rule needs repeated days across weeks).
- **Evidence guard.** The phone verifies each inference's evidence against its own data and downgrades inflated claims (12.9). Groq's confidence and the guard's evidence are stored separately; a proposal needs both.
- **Learning from rejection.** A rejected inference or proposal goes back into the prior knowledge, so Groq does not repeat it without new evidence.

#### 11.8.5 Cost, battery, memory, performance [estimates, not measurements]
- **API tokens [estimates built on unverified limits].** The Groq documentation lists the rate-limit headers and says limits are per organization and shown per model on the account's limits page **[Verified, retrieved 2026-12-08]**. It does not give the numbers for the model this plan would use, so the figures below, about 8,000 tokens per minute and 200,000 per day from earlier research, are **placeholders, not provider limits**. They live in `ai_config` and are replaced by the real values in Phase 6 (V1). Illustrative arithmetic: a daily call is about 2,000 to 3,000 tokens and a weekly call about 5,000 to 7,000, so an install that has data every day and runs both is about 7 x 2.5K + 6.5K, roughly 24,000 tokens a week. Against the placeholder 200,000 a day (1.4 million a week) that is about 1.7 percent of the quota for one install, and the placeholder quota would serve roughly 58 such installs. **This is an estimate. It is not a limit of the design and not a reason to reduce Groq's role.** If the real limits turn out smaller, the queue delays work and backs off (11.8.3); if the number of installs grows, the answer is a paid arrangement or a public-build policy (B21), decided on the real limits and cost.
- **Phone.** Building a digest is one small database query during the daily maintenance step; the payload is typically a few KB and never above its schema-derived limit (15); the network job is one short session a day. Battery and memory cost are negligible next to the location tier (17.1).
- **Server.** An Edge Function call per job; invocations per install per month stay in the tens, far inside the free limit.

#### 11.8.6 Content relevance from the daily mood answer [Confirmed intent, Recommended mechanics]
The user's declared daily state (a code, never free text, never inferred) is part of the digest as day offset, time bucket and state code, under the general AI analysis consent (12.4, 14.3). It is routine data (13.1): 90 days of detail, then the date-free mood histogram. Groq uses it, with the rest of the context, to improve how well the **approved content already in the app's database** fits the person. To make that possible without Groq ever seeing religious text:
- The phone includes **candidate content keys with their reviewed context tags** (no text, a short list per state or context, preselected on the device by tag match to keep tokens low). The candidate list is a data filter, not an analysis.
- Groq returns an **ordering of keys from that list** for each state or context. The validator accepts only keys that were in the list and are approved in the current content version.
- The phone caches the ordering, so when the user answers the daily question the ordering is applied at once, with no request per interaction, and the on-device tag match remains the fallback when AI is off.
- **Ranking within a tag (user decision, OI-6).** The phone may preselect candidates that have different numeric scores inside the same tag, and Groq may reorder them by personal relevance. It must keep Prescribed candidates and General candidates in separate lists, never move a General item above a Prescribed one for the same context, never alter a score or tag, and may use only keys from the list it was given. **Display-time re-validation:** the phone checks every key of a cached ordering against `content_ref_status` and the approved content version at the moment it is shown; a withdrawn, disputed or unapproved item is skipped and the next valid key is used, so a stored ranking can never resurrect it (22.12).
- **Never:** Groq creates, edits, summarizes or translates religious text; changes a classification; attributes to the user a state they did not declare (an output that refers to a mood must cite a declared entry present in the digest, otherwise the validator rejects it); or links content to a state the content's own reviewed tags do not allow.

#### 11.8.7 Flow, provider independence and limits
The flow between the phone, Supabase and Groq is in 14.2. The AiProvider interface, the Mock and Groq adapters and the JSON contracts are kept; provider, model and prompt version are stored with each job so results can be compared across models, and the user's data lives in Rafiq's database and on the phone, never in provider memory. Two validators check every answer, server and phone. **What the model never does [unchanged]:** write, edit, translate or classify religious text; invent verses, hadith, wording, virtues or counts; change language, privacy, consent, permission, backup or AI-level settings. Models are backend settings chosen in Phase 6 from the free models in your console.

## 12. Learning and routine model

Rafiq gradually understands the user's routine instead of forcing manual setup. It never makes the user report their activity constantly.

### 12.1 Initial understanding [Confirmed intent, Recommended mechanics]
- At most five short, skippable questions, asked once, phrased around the real day rather than labels. Examples: when does your day usually begin; do you usually leave home on weekdays; are you usually out or at home in the morning; are your leaving and returning times fairly stable; are Fridays and Saturdays different. The app never asks "are you a student" or "what is your job".
- Each answer is stored as explicit information. Skipped questions are not repeated; an unanswered topic may be offered again only when the information is useful, at most once a month.
- Answers seed the first schedule suggestions as explicit information, not as learned patterns.

### 12.2 Sources of information [updated in v0.3.5; see 14.2 for exact detail levels]
| Source | Collected and kept | Sent to Groq (only with AI analysis consent and the category on) |
| --- | --- | --- |
| Answers about the routine | On the device | Coarse codes |
| Optional daily emotional-state question (12.4) | On the device, 90 days then a date-free histogram | As a state code with day offset and time bucket, under the AI analysis consent |
| Interaction with adhkar and reminders | On the device, 90 days of detail | Counts per day and 30-minute slot |
| Phone-usage times and charging (tier 1, 12.8) | On the device, 90 days of detail | Interval times rounded to 15 minutes; no app names |
| Movement (tier 2b) | On the device | The day's step total and a general activity level (for example low, moderate, high, plus a coarse state if available) |
| Places (section 17) | Coordinates and names on the device only | Anonymous labels with presence episodes, no coordinates |
| Work, study and off days, holidays | On the device | The declared structure and occasion codes |
| User-created schedules and manual changes | On the device | Rule identifiers and limits |
| Prayer times (section 18) | On the device | Not sent; used as local time anchors |

### 12.3 Information types [Confirmed]
Every stored fact carries one of four origins, and the interface and the AI request keep them apart. An inference is never treated as a confirmed fact.

| Origin | Meaning | Example |
| --- | --- | --- |
| Explicit | The user said it | "I leave home around 8" |
| Observed | The app saw it happen | Morning adhkar completed at 07:10 on 5 days |
| Inferred | The system concluded it, with a confidence level | "Likely a weekday morning routine" |
| Temporary exception | A time-boxed deviation, declared or detected | "Travelling this week" |

### 12.4 Daily emotional-state question [Confirmed]
- One optional, lightweight question per day with choices such as happy, sad, anxious, distressed, grateful, seeking reassurance, other. It is easy to skip.
- If the user skips it, it is offered again - calmly. Offered once a day at most, **inside the app only, never as a notification**, with the same quiet wording every time: no count of skips, no "you skipped", no dot, no badge, no change in tone, and skipping is a complete answer that is never referenced afterwards. One tap turns it off and that is final until the user turns it back on. Quiet hours and the daily cap apply. Settled in `docs/DECISIONS/0013`.
- It is never inferred from phone usage, notification behavior or any indirect signal.
- **Phase (RC-6, MJ-6).** Choosing a state manually to see matching content works from Phase 3 and stores nothing. **Collecting, storing and keeping the daily answer starts in Phase 5**, together with the first-use consent screen, the privacy screen and the retention and deletion rules (13, 14.3), so that no mood answer is ever stored before the user can see how it is kept and delete it. The daily question is not offered before Phase 5.
- The chosen state is stored locally (from Phase 5) and used on the device to bring up content tagged for that state (section 9); with AI analysis consent it is also analyzed by Groq as described below. The user can also select a state manually at any time.
- **Sent to Groq [Confirmed in v0.3.6]:** the chosen state, as a state code with day offset and time-of-day bucket, goes into the observation digest under the general AI analysis consent, with no separate switch (14.2, 14.3). Never free text. Groq uses it to improve the relevance of approved content (11.8.6) and may not attribute a state the user did not declare. The answer is routine data (13.1): kept 90 days, then only a date-free mood histogram (13.3). Skipping is always allowed. The question can be stopped at any time; no answer means nothing to send.

### 12.5 Phone-usage signals [Recommended, optional, off until the user chooses it; see 12.8 for v0.3.4 details]
What Android can provide, with the limits I verified or am assuming:
- **Usage access (UsageStatsManager):** needs the special permission PACKAGE_USAGE_STATS, which the user grants in system Settings; declaring it is not enough **[Verified, Android reference, retrieved 2026-12-07]**. The system keeps events only for a few days **[Verified]**, so the app would import them daily to keep a longer record. On Android 11 and later, queries return nothing while the device is locked after boot **[Verified]**. Screen-interactive and keyguard event types exist in newer Android versions **[Assumption, check the API level when building]**.
- **Screen on and off broadcasts:** I believe these must be registered while a process is alive and cannot be declared in the manifest **[Assumption, unverified]**. They would not be reliable in the background, so Rafiq does not depend on them.
- **Not a proof of sleep.** A phone unused for several hours overnight is only evidence for a probable rest window, inferred by Groq with a confidence level (12.9), never "sleeping". A locked screen proves nothing.
- **Benefit and alternative.** The benefit is a better guess of quiet hours. If the user declines the permission, Rafiq asks "when do you usually rest?" once and uses user-set quiet hours. Nothing else is lost.
- **Privacy.** Raw usage events and app names never leave the device. With the Usage times category and AI analysis consent on, only the interval times (rounded to 15 minutes) are sent in the digest (14.2), and Groq, not the phone, interprets them. The permission is requested only when the user turns the feature on, with a plain explanation. In v0.3.4 and v0.3.5 this is a tier 1 signal in the Phase 5 learning foundation (section 12.8); it stays optional and off until the user chooses it.

### 12.6 Routine versus temporary exceptions and the evidence guard [Confirmed principle, Recommended rules]
In v0.3.5 these rules are the **evidence guard** that the phone applies to what Groq concludes (12.9): the counts and consistency below are computed locally from the phone's own data, so an AI claim cannot raise a pattern's state by assertion. When AI is off they also drive the on-device fallback. How these states stay current as the user's life changes (reaching Stable versus staying Stable, supersession, expiry) is in 13.3.2.

One unusual day must never change the routine. Rafiq keeps a pattern in one of these states:

| State | Rule (initial values, calibrated in Phases 5 and 6) | Effect |
| --- | --- | --- |
| Insufficient | Fewer than 8 observations or fewer than 2 distinct weeks | Never used for a proposal |
| Tentative | At least 8 observations over 2 or more weeks, at least 60 percent consistent | May appear in analysis, shown as "possible"; no proposal |
| Stable | At least 12 observations over 3 or more weeks, at least 70 percent consistent on eligible days | Eligible for proposals |
| Exception | A deviation from a stable pattern on fewer than 3 of the last 5 eligible days, or a declared time-boxed change | Ignored for the routine; the pattern is not changed |
| Possible change | The deviation repeats on 3 or more of the last 5 eligible days across at least 2 weeks | Treated as a candidate; becomes the new stable pattern only after meeting the Stable rule itself; the old pattern is kept until then |

Eligible days are days of the same kind, for example weekdays or Fridays. A user can declare "this week is different" (travel, exams, illness) with an end date; that creates an exception window that suspends learning and proposals for the affected rules. Ignored notifications are weak evidence only: one ignored notification counts for a quarter of an explicit rejection, and a reduction is proposed only after at least 5 ignores in the same slot across at least 3 weeks (section 19).

### 12.7 Confidence and recommendation quality [Recommended]
- **Representation.** A score from 0 to 1 stored with every inference and proposal, shown to the user only as a level: insufficient (below 0.40), low (0.40 to 0.59), medium (0.60 to 0.79), high (0.80 and above). The score combines the number of observations, the number of distinct weeks, consistency and recency, and its evidence part is computed on the device by one documented function (Groq's own confidence is stored separately, 12.10) so it can be tested.
- **Minimums.** A schedule proposal is shown only when its confidence is at least medium, its pattern is Stable, and it passes the validator and the user's limits. Below that, no proposal is made: the app says nothing rather than guessing.
- **Content.** A prescribed item never depends on confidence; it depends on reviewed evidence (section 9). A context-based suggestion is shown only when the context is declared by the user or known from the schedule or time; a context inferred below medium confidence is not used. Emotion is never inferred.
- **Never a fact.** A low-confidence inference may be kept locally, but it is not displayed as a fact and is not sent as one.
- **Calibration.** All numeric values above are starting values for testing with synthetic data and then your own data. The purpose of each is stated in the table: protecting the user from changes based on too little evidence.

### 12.8 Signal catalog: what Android can give, at what cost [new in v0.3.4]

**Principle [Recommended].** Rafiq's goal is to understand the user's lifestyle, so it uses broad signals, but each signal must earn its place with a clear benefit, a low battery cost and a working alternative when declined. Signals are grouped into tiers by the permission they need. A higher tier is never required by a lower one, and every tier is a separate switch in the Privacy screen. Items marked [Verified] were checked against an official source on the date given; the rest are **[Assumption]**: my knowledge of Android behavior that I did not re-check in this revision, to be confirmed on your phone in the phase that uses them.

| Tier | Signal | What it tells Rafiq | Permission and Android limit | Battery cost | Benefit | Phase |
| --- | --- | --- | --- | --- | --- | --- |
| 0 | App interaction and reminder responses | When the user actually does dhikr, responds, snoozes or ignores | None. Own data | None extra | The core timing signal | 5 |
| 0 | Time, time zone, locale, Hijri date, prayer times | Day kind, season, Ramadan, anchors | None. Hijri calendar from java.time (API 26+) **[Assumption]** | None | Context for every pattern | 5 |
| 0 | Work days versus holidays | Whether today behaves like a work day | None: user-declared work week (default by region, for example Friday and Saturday off), declared holidays, Islamic occasions from the bundled calendar. Inferred day kind comes from usage differences once tier 1 is on. Reading the system calendar (READ_CALENDAR, a runtime permission) is not planned for the MVP | None | Separates weekday and weekend patterns; holiday guesses are labeled inferred | 5 |
| 0 | Charging state | Overnight charging, desk charging, a charger as a "stay home" hint | None. The charging state is a sticky broadcast read when Rafiq already runs; manifest delivery of power-connected broadcasts has not been available since Android 8 **[Assumption]**, so it is polled, not listened to | Negligible | Supports the rest window and a quiet-time suggestion | 5 |
| 0 | Do Not Disturb filter and ringer mode | Whether the user asked for quiet | Reading the interruption filter needs no special access **[Assumption]**. Rafiq reads it, never changes it | None | Suppresses reminders while quiet, respects the user's own choice | 5 |
| 0 | Network type (Wi-Fi, mobile) | Coarse hint only | ACCESS_NETWORK_STATE, a normal permission. The Wi-Fi network name is not used: reading it needs location permission and on newer Android a nearby-devices permission **[Assumption]** | None | Low; skipped unless it proves useful | later |
| 1 | Phone usage times | First and last interactive use of the day, long idle gaps, so a probable rest window and a day-start estimate | Usage access (PACKAGE_USAGE_STATS), a special access the user grants in system Settings; declaring it in the manifest is not enough **[Verified, Android reference, 2026-12-07]**. Usage events are kept by the system only for a few days **[Verified]**, so Rafiq imports them once a day and keeps only coarse aggregates. On Android 11 and later queries return nothing while the device is still locked after boot **[Verified]**. Screen-interactive and keyguard event types exist from Android 9 (API 28) **[Assumption]** | One daily query during the maintenance job, nothing continuous | Better quiet hours and a wake or rest estimate (12.9) | 5 |
| 2a | Location while the app is open | One read when Rafiq is in use, compared with saved places | Approximate or precise location while in use, a normal runtime permission, asked only when the user turns it on or taps "use my current location" **[Assumption]**. Approximate location can be too coarse to tell nearby places apart | One read per use | Place context without tracking (section 17) | 3 and 5 |
| 2b | Movement | **The day's step total plus a general activity level** (for example low, moderate, high), and a coarse state only if the Activity Recognition API is present. No hourly series (RC-5, MJ-5) | The step counter and activity recognition need the ACTIVITY_RECOGNITION runtime permission on Android 10 and later **[Assumption]**. The step-counter sensor is hardware-batched and works without Google Play services; the Activity Recognition API is part of Play services and is not available on every device **[Assumption]**. Recommendation: step counter first | Very low (hardware sensor; one read during the daily job). `TYPE_STEP_COUNTER` is a cumulative count since the last reboot, so a single daily read gives only a delta against the previous stored reading (with a reset check after reboot) and cannot yield steps per hour. Hourly values would need extra reads through the day, which cost battery, so **none are added unless a test on your phone shows the daily total and level are not useful enough [Open, tested in Phase 5]** | Tells "out and about" from "at home", improves commute-time reminders | 5 |
| 3 | Location in the background | Recurring places and arrival or departure without opening Rafiq | Background location is a separate permission requested after the foreground one; on Android 11 and later the user is sent to system settings to grant it **[Assumption]**. Geofencing uses Google Play services **[Assumption]**. Background location also triggers the system's own periodic reminders that an app uses location **[Assumption]**. Foreground services of the location type are needed for any continuous tracking and are restricted to a visible notification **[Assumption]** | Measurable. This is the only signal with a real battery cost | Fully automatic recognition of recurring places | 7, optional |

**Verdict on each request in your list.**
- **Phone-usage times: adopt.** It is the best low-cost signal for sleep and wake, with an honest limit: it shows when the phone was used, not when the person slept.
- **Location and recurring places: adopt in layers.** Manual places first, foreground reads second, background only as an optional later tier. A single reading app-open is cheap; continuous tracking is what drains the battery and what the Android system makes users wary of.
- **Movement: adopt the step counter; defer Play-services activity recognition.** The step counter has the best benefit for the battery cost and needs no Google service.
- **Work days versus holidays: adopt with declared data first.** Reading the user's calendar is possible but sensitive and not worth a permission for the MVP.
- **Charging: adopt.** Free and informative.
- **Other signals I considered and do not recommend now:** Bluetooth devices such as a car (needs a nearby-devices permission and adds little over time and place), the Wi-Fi network name (needs location permission), per-app usage (reveals what apps the user opens; Rafiq stores only aggregate active periods and never package names), notification access to read other apps' notifications (very invasive, no justification), microphone or camera signals (never).

### 12.9 Who analyzes what: Groq primary, phone as guard and fallback [rewritten in v0.3.5]
v0.3.4 had the phone infer the rest window and every pattern and send only conclusions. **That is reversed** (conflict C1): Groq interprets the observations (section 14.2), and the phone keeps four jobs that need the phone or must not be delegated.

1. **Collect and organize.** Signals are collected, rounded, bucketed and organized into day records and long-term histograms (13.1). No judgment is applied.
2. **Anonymize.** Places are clustered on the phone and given labels P1, P2 and so on (17.1); coordinates never leave.
3. **Guard.** For every inference that Groq returns, the phone checks the claim against its own data: the evidence counts and consistency rules of 12.6 are computed locally, deterministically and testably. An inference that claims more than the local data supports is stored at the level the data supports (for example tentative, not stable) and is never used for a proposal beyond that level. Groq's confidence and the guard's evidence are kept separately; a proposal needs both.
**Guard predicates and digest identity (RC-8, MJ-8; Phase 0 contract).** The guard is not a free-form check. For each inference type the contract lists a predicate that can be run locally: (a) what evidence the inference must cite (day offsets and counts present in the digest it came from), (b) the deterministic local verification (for example recount the cited nights or occasions in the 90-day detail or in the long-term counters), and (c) what happens on failure (stored at the level the data supports, marked tentative, never used for a proposal beyond that level, never discarded silently). The phone keeps, for every digest sent, a local `digest_id` and its reference date, so an answer can be matched to the exact data it was computed from even after the detail rows have since been folded; an answer whose `digest_id` is unknown or whose cited evidence cannot be re-derived is rejected. These predicates and the `digest_id` are defined in Phase 0 as documents and test fixtures; the guard code is built in Phase 5 and 6.
4. **Fallback.** When AI is off, unreachable or out of quota, simple deterministic on-device rules (a decayed histogram peak, a user-set quiet window, the plain 12.6 states) still produce labeled habit suggestions. They are a safety net and a sanity check, not the primary analysis, and they are labeled "based on your usage on this device", never as AI.

**Rest window as the worked example.** The phone sends interactive-use intervals and charging intervals per day (rounded to 15 minutes). Groq looks for the recurring long gap, separates work days from off days and Ramadan from regular weeks, notes irregular nights and returns a probable window with a confidence level and its evidence (which nights). It is always "probable", never "asleep". The phone's guard needs at least 10 usable nights over at least 2 weeks before the inference can influence a proposal. An explicit answer from the user outranks the inference. If usage access is declined, the user-set quiet hours are used and nothing else is lost.

### 12.10 Information origins and inference records [updated in v0.3.5]
The four origins (explicit, observed, inferred, temporary exception) stay separate in storage and in the digest. Every inference is a record:

| Field | Meaning |
| --- | --- |
| kind and value | For example rest_window "23:30 to 06:15, work days", or place_role "P1: likely home" |
| origin | Always "inferred" |
| produced_by | The provider and model that produced it, or "on-device fallback" |
| source | Which signals it used (usage intervals, charging, steps, place episodes, the user's declared mood answers) and the tier |
| confidence | Groq's score 0 to 1 and the level (12.7) |
| guard | The evidence the phone verified locally (observation count, distinct weeks, consistency) and the state it allows (insufficient, tentative, stable) |
| first_seen, last_confirmed | When it first appeared and when the latest analysis agreed |
| supersedes | The earlier record it replaces, kept for history |
| status | active, superseded, rejected by the user, confirmed by the user (becomes explicit), expired |
| expires | Not re-confirmed by any analysis for 90 days of eligible time for its profile (time with no eligible day does not count): becomes expired and stops being used (13.3.2, M4) |

An explicit answer always outranks an inference of the same kind. A temporary exception suspends the affected inference without deleting it. The "What Rafiq knows" screen shows origin, source and confidence and lets the user confirm, correct or reject; a rejected inference is not re-proposed without new evidence, and the rejection is sent to Groq as part of the prior knowledge so it does not repeat it.

### 12.11 Consent at first use [updated in v0.3.5]
- At first launch, after language selection and before any learning begins, one plain screen says that Rafiq records how it is used on this device to learn the user's routine, what is recorded, where it stays, that routine detail is kept 90 days and then only patterns (settings and schedules are kept until you change them), and that with a separate AI consent a digest of anonymized observations is analyzed by Groq through our backend (14.2). It offers the category switches in 14.3: AI analysis, usage times and charging, movement and places all start off. The daily mood answer is not a separate category: it is part of what AI analysis covers once the user turns that on and answers the question (14.3).
- This is Rafiq's own consent and is separate from Android's permission dialogs, which appear only when a feature that needs them is first used, with a one-line explanation, and have a working alternative if declined.
- The screen offers the "What would be sent" preview and an example digest. The consent text has a version; the choice and time are stored; it is shown again if what is recorded or sent changes. Everything can be changed in the Privacy screen.

### 12.12 How signals combine [updated in v0.3.5]
Groq sees all consented signals together and is asked to cross-check them: a rest window from usage against charging and steps, a place role from presence against day kind and time of day. A disagreement lowers confidence and is returned as such. The guard prevents the weakest signal from overriding what the user said. Each inference names its sources, so the user can see why Rafiq believes something. **Declared mood.** A declared state is one of the consented signals when AI analysis is on. Groq may relate the declared states to the routine (day kind, time of day, exam periods) and use them to order approved content (11.8.6); it never infers a state from usage, movement or place, and an output that cites a mood must cite a declared entry present in the digest.

## 13. Data retention and learning data

**Policy [Confirmed in v0.3.6, clarified in v0.3.7].** Rafiq stores two categories of data and treats them differently. **The category is decided by the purpose of the data, not by how it was collected** (13.1).

**Category A: routine and changing behavioral data. A fixed 90-day detail rule.** It covers what is collected to understand how the user's routine, behavior and circumstances change.
1. Detail is kept for **90 days**.
2. When detail passes 90 days it is summarized, and what is useful in the long term is merged into the long-term summaries and patterns (A2 below).
3. The original detail is deleted **only after** the summary has been written and verified.
4. The long-term summaries and patterns stay available for future analysis and are updated as new evidence arrives. **They are also allowed to weaken or be replaced when the routine changes** (13.3.2), because the user's life changes and an old routine must not be treated as the current one.
5. **The user has no control over this duration.** It is a fixed system rule. There is no setting to shorten or extend it anywhere in the app, and the plan mentions none. (The user can still delete data, 13.5; deleting is a different act from choosing a retention period.)

**Category B: application settings and personalization. Kept.** The 90-day rule does **not** apply to configuration or to the user's chosen personalization. It stays until the user changes or deletes it, or until another explicit application action requires its removal. Nothing in the retention job can reach it (13.3).

### 13.1 Classification by purpose [clarified in v0.3.7]

Data is classified by what it is for. The same collection channel can produce data of both categories.

| Example | Category | Why |
| --- | --- | --- |
| A daily mood answer | A, routine (90 days) | Describes a changing state |
| A user-chosen preference for how reminders behave (for example a snooze length, quiet reminders in work mode) | B, kept | The user's own personalization |
| A declared temporary workday, travel or exam period, or a one-off holiday | A, routine (90 days after it ends) | A time-boxed deviation in the routine |
| A schedule or reminder the user created | B, kept | Application configuration |
| The declared recurring week structure (work week, study days) and usual quiet hours | B, kept | A lasting setting the app needs to work. If sustained evidence contradicts it, Rafiq asks whether it is still true instead of silently overriding or deleting it (13.3.2) |
| A place the user saved or confirmed (name, kind, position, radius) | B, kept until the user deletes it | The user's own configuration, and a geofence depends on it |
| A place the app discovered and the user has not confirmed | A (learned), 90-day lifecycle | Learned from behavior |
| Consent records and the current consent state | B, kept and protected | Needed to enforce the user's choices; must never disappear under routine cleanup |
| Reminder shown, done, snoozed, dismissed or ignored; usage, charging, step and presence observations; suggestion outcomes used as learning signals | A, routine (90 days) | Behavior used to learn |
| Tasbeeh sessions and completions as history | A, routine (90 days) | Behavior; totals the user sees come from long-term counters (13.2) |
| The current tasbeeh counter state and the user's targets | B, kept | The user's own state and setting |

**Five data classes result.** A1 and A2 belong to Category A, B is Category B, W is technical working data and S is data on the server.

| Class | What it is | Where | Rule |
| --- | --- | --- | --- |
| **A1. Routine detail** | Individual observations and detailed analytical records (see the table in 13.2) | Phone | 90 days, then folded into A2 and deleted (13.3) |
| **A2. Learned summaries and patterns** | Histograms, the mood histogram, counters, inference records, place records learned from behavior | Phone, the only long-term store | Kept and updated continuously; weakened, superseded or expired when evidence says the routine changed (13.3.2); fixed or very slowly growing size |
| **B. Settings, personalization and consent** | Schedules, preferences, user-saved places, consent state, and the other rows marked B in 13.2 | Phone (and the current consent flag on the server) | Kept until the user changes or deletes it; never touched by retention |
| **W. Working data** | Transient technical records: the upload outbox, the fold log, caches | Phone | Removed as soon as the purpose ends (13.2) |
| **S. Server data** | S1 operational (install identity, consent flag, quota counters, jobs and their digest payloads); S2 analysis results | Supabase | S1 short-lived, S2 until delivered (13.4) |

The phone is the only long-term store. The server is a transport and queue, so nothing in S1 or S2 can outlive or contradict the 90-day rule.

### 13.2 Retention table [one table, every user.db table declares its class]

| Data (tables in section 8) | Class | Kept | What remains afterward |
| --- | --- | --- | --- |
| interaction_event, notification_log (reminder outcomes) | A1 | 90 days | Daily folds into histograms and outcome counters |
| tasbeeh_session and completion history | A1 | 90 days | Folded into the totals counters the user sees (per dhikr and lifetime), kept in A2 |
| routine_observation, usage_aggregate, charging, step and activity samples | A1 | 90 days | Histograms |
| place_episode and place_visit (presence) | A1 | 90 days | Per-place visit and stay histograms (the place record is a separate row, below) |
| place_candidate_cell (grid counters for unconfirmed candidates) | A1 | A cell is deleted after 90 days with no hit; a cell promoted to a place is folded into that place record | The place record, or nothing |
| Raw location samples | none | Deleted right after processing; no log exists (17.1) | The result of processing: a presence update, a counter, or nothing |
| mood_entry (state code, day, time bucket) | A1 | 90 days | The mood histogram: counts per state, per day kind and time bucket, no dates |
| Daily aggregates | A1 | 90 days | Histograms |
| suggestion, recommendation status, change_history | A1 | 90 days (so undo is available for 90 days) | Suggestion-outcome counters per change type (proposed, accepted, rejected, ignored, undone), recency-weighted (13.3.2). The readiness measures for Level 3 are computed on the 90 days of detail |
| exception_window (declared or detected, including declared one-off holidays) | A1 | 90 days after the window ends | Exception counters per kind |
| observation_digest (last copy, for the preview), ai_transmission_log (what was sent, when, size and status; no content) | A1 | The digest copy is overwritten by the next one; the log is 90 days. Nothing to fold | Nothing |
| daily_finding and weekly_finding | A1 | 90 days (detailed analytical records) | Folded into inference records and their confirmation history |
| histogram_bucket, mood_histogram, outcome_counter, exception counters, tasbeeh totals | A2 | Continuous; recency-weighted, with a previous-regime slot for histograms (13.3.2) | Same, updated by each fold |
| routine_pattern and inference records | A2 | Continuous while active. A record that is superseded, expired or rejected stays readable for 90 days after it became inactive, then is compacted to one line (kind, value, active period, final confidence), keeping the latest previous regime per kind; a user rejection keeps a suppression entry until the evidence changes | Compact history only |
| place_label, centroid, radius and counters for a place the app promoted and the user has **not** confirmed | A2 | While it has presence in the last 90 days; discarded after 90 days with none (17.1.3) | Nothing |
| ai_state readiness snapshot | A2 | Overwritten by the next one | Nothing |
| schedule, schedule_rule, context_mode, quiet_hours, audio_download and audio_import rows, playlist and playlist_item (the audio catalog is in content.db, read-only) | B | Until the user changes or deletes them | Same |
| preference (language, digit style, update settings, reminder behavior choices), limit_policy, ai_permission, the current AI level, signal_setting, prayer_settings, content_state, content_ref_status | B | Until the user changes or deletes them | Same |
| place (a place the user saved or confirmed) | B | Until the user deletes it. A confirmed place with no recent presence is kept and shown as such | Same |
| The current tasbeeh counter state, targets and the daily-question setting with its skip counter | B | Until the user changes or resets them | Same |
| explicit answers about the lasting routine (declared week structure, usual quiet hours) | B | Until the user changes or deletes them; asked again if sustained evidence contradicts them (13.3.2) | Same |
| consent_record (category, text version, choice, time) and the current consent state | B, protected | The consent history is kept while the app is installed. Withdrawal changes the state and adds a record; it deletes nothing. "Delete all learning data" and "reset learned routines" never touch it | Same |
| server_outbox (unsent digests, receipt confirmations, deletion requests) | W | Until sent and acknowledged; a stale unsent digest is replaced by a fresh one | Nothing |
| fold_log (verified folds, for idempotency) | W | Until the originals it covers are deleted | Nothing |
| prayer_day (cached prayer times) | W | 30 days, regenerable | Nothing |
| Server: install row, consent flag | S1 | While the install exists; removed on a deletion request or when the install is inactive (never reconnected) | Not learning data |
| Server: job rows and digest payloads | S1 | Digest payload removed when the job finishes, at the latest after 7 days; job metadata without payload 30 days | Nothing |
| Server: quota counters | S1 | 90 days | Nothing |
| Server: analysis results | S2 | Until the phone confirms receipt, at most 30 days | Nothing; the phone stores what it keeps |

**Every table declares its class.** The classes above are recorded in one registry in the app's domain layer, next to the table definitions. The retention job works from an **allow-list**: it can act only on tables registered as A1 or W. A new table that has no class fails the build (13.6). This is how settings and consent are protected from accidental cleanup, rather than relying on each query to remember.

### 13.3 Fold-then-delete and keeping patterns current [Confirmed requirement]

#### 13.3.1 The fold-then-delete mechanism
The daily maintenance step runs one transaction per class A1 table:
1. Compute the folds for every record older than 90 days (histogram updates, counters, per-place statistics, totals).
2. Write the folds and verify them (the totals the fold should produce match what was written).
3. Only then delete the original rows. If step 1 or 2 fails, nothing is deleted and the step is retried; a metric records the number of rows waiting past 90 days so a stuck fold is visible, never silent.
4. Folding is idempotent and keyed by the folded rows' ids (recorded in fold_log), so a crash between steps 2 and 3 repeats safely and never double-counts.

**Long-term histograms.** For each day kind (work day, study day, off day, Friday, Ramadan profile) and each signal, the phone keeps a fixed grid of 30-minute buckets with a recency-weighted value, a count and a last-seen date. Ramadan and regular profiles are separate, and Hijri-anchored occasions are stored against their anchors. These histograms are also what Groq sees of history beyond its window (14.2).

**Mood after 90 days.** The dated answers are folded into a histogram without dates, so the long-term record says, for example, that anxiety is more common on exam days, but not on which day the user felt it.

#### 13.3.2 Keeping long-term patterns current [new in v0.3.7]
**Review result.** v0.3.6 already had parts of a mechanism: pattern states with Exception and Possible change (12.6), supersession and expiry of inferences (12.10), a decayed histogram. The review found four gaps. (1) The decay rate was stated as "roughly 0.9 per week" with no reason. (2) A confirmed routine change did not change the histogram, so the old routine kept counting. (3) Counters (suggestion outcomes, mood, exceptions, totals) accumulated for life. (4) Inference expiry used "8 weeks", also with no reason. The mechanisms below close them. They add no new service and no setting.

**Principles.**
1. **Evidence decides; the calendar only assists.** A pattern changes state because newer evidence contradicts it, not because time passed.
2. **Absence is not evidence.** A signal turned off, a coverage gap, a phone left at home, or a stretch outside the pattern's own profile (for example regular weeks for a Ramadan pattern) never weakens a pattern.
3. **Explicit declarations are the user's.** They are never decayed or deleted by the system; they are re-confirmed with a question when sustained evidence contradicts them.
4. **Current detail decides state; long-term summaries are a prior.** Pattern states are computed from the retained 90 days of detail, so nothing older than the detail window can hold a pattern in a state by itself.

| # | Mechanism | What it does | Why it is not arbitrary |
| --- | --- | --- | --- |
| M1 | Evidence-based state changes with hysteresis (12.6, 12.10) | Reaching Stable needs the 12.6 minimums. Staying Stable needs only that there is no sustained contradiction (the Possible change trigger: the deviation on at least 3 of the last 5 eligible days across at least 2 weeks) and that an analysis re-confirmed the pattern within the expiry window (M4). The weekly analysis may confirm, weaken or supersede, and the phone's guard verifies the evidence of every such claim | A stricter entry than exit prevents a pattern from flapping between states on one missed week, and the Possible change numbers already exist and are tested |
| M2 | Regimes for histograms | When a pattern is superseded (a Possible change that has met the Stable rule), the histograms of the affected signal and day kind start a new regime. The previous regime is kept as one compact slot, labeled as such in the digest, and is not merged into the new one. Two regimes at most per histogram, so the size stays bounded | A confirmed change is a known break; averaging across it would produce a routine that never existed. Groq can compare before and after |
| M3 | Recency weighting for all long-term counters | Every long-term weight (histograms, mood histogram, outcome and exception counters, totals used for relevance) is multiplied by a factor each elapsed week in which its day kind occurred. Starting value 0.9 per week, **derived from a stated condition**: an observation that has left the 90-day detail window (13 weeks) must weigh at most about a quarter of a current one, so a routine stable for one detail window dominates the summary. 0.9 raised to the 13th power is about 0.25 (half-life about 6.6 weeks). The "quarter" tolerance is my product-level choice, tested with synthetic change scenarios (T10 and T11) | The factor follows from the 90-day rule and a stated tolerance, not from a guessed period. It is a starting value [Recommended]; the tests decide whether the tolerance is right |
| M4 | Inference expiry tied to the detail window | An inference expires when no analysis has re-confirmed it for 90 days of eligible time for its profile (time with no eligible day does not count, principle 2). This replaces "8 weeks" | After one detail window none of the detail that supported it remains, and the weekly analysis would have re-confirmed it if the evidence still held |
| M5 | Contradicted declarations | When sustained evidence contradicts an explicit declaration (a Possible change on something the user declared), Rafiq shows a short question, "Is this still true?", with the declared and observed values. It changes nothing until the user answers | The user is the authority on their own declarations; silent override would break the explicit-outranks-inferred rule (12.10) |
| M6 | Place lifecycle | An unconfirmed place with no presence for 90 days is discarded. A place the user saved or confirmed is kept (a setting), but the digest reports its presence over the recent window, so a place no longer visited fades in Groq's view and its role inference ages under M4 | Separates the user's configuration from learned data |
| M7 | Compact history | Superseded, expired and rejected records are compacted 90 days after they became inactive, keeping one line and the latest previous regime per kind (13.2) | Bounded size; keeps what M2 and the history view need and drops detailed observations of an outdated routine |

**What the old routine becomes.** After a confirmed change, the old routine is neither deleted at once nor treated as current: it is the previous regime (M2), its inference record is superseded, and 90 days later it shrinks to one line.

### 13.4 Server data [Recommended; replaces the 30-day digest rule of v0.3.5]
- **Operational data (S1)** exists only to run the queue: it is removed as soon as it is no longer needed (digest payload when its job finishes) and always well inside 90 days. Nothing detailed waits on the server.
- **Results (S2)** are held only until delivered. The server does not keep a history of analyses and does not accumulate a profile of the user. Reason: the phone already holds everything long-term, the phone sends its own prior inferences with each request, and a server-side history would be duplication and extra privacy surface without a function. If account sync (Phase 10) later needs a server copy of long-term state, it is a new, separate, consented design, not part of the MVP.
- **Withdrawal or deletion** removes every S1 and S2 row of the install immediately. The server keeps only the current consent flag, which is class B data in the sense that it enforces the user's choice.

### 13.5 What the user can do [Confirmed]
From the Privacy screen: see what is stored and its size; turn a data category off (collection stops at once); turn AI analysis off; export learning data; reset learned routines (deletes A2 inferences, patterns and histograms but keeps schedules, settings, user-saved places and consent records); delete all learning data (all of A1 and A2, same exclusions); forget a place; stop the daily mood question. **There is no setting for the retention period.** Each destructive action asks for one confirmation that says what will be removed. Deleting never touches user-created schedules, personalization, content, audio, settings or consent records.

### 13.6 Tests
- **Folding.** Aggregates match raw data on generated streams; a fold matches its source totals; no row older than 90 days is deleted before its fold is verified (a failed fold leaves the rows and raises the waiting-rows metric); a crash between fold and delete does not double-count; weekly and daily findings older than 90 days are gone and their conclusions survive in inference records.
- **Classes.** A build test fails if any user.db table lacks a declared class; the retention job, "reset learned routines" and "delete all learning data" leave every class B table untouched, including consent records and user-saved places; a settings change survives 90 days and a restart; a user-created schedule and a declared week structure are never folded or deleted.
- **Mood.** Mood answers older than 90 days are gone while the mood histogram holds no dates; no screen exposes a retention duration (a UI test enumerates the Privacy screen).
- **Pattern currency.** A synthetic routine change (a two-hour shift of the wake time sustained for three weeks) supersedes the old pattern, starts a new regime and moves the long-term histogram peak within one detail window; one exceptional week changes nothing; a signal switched off for five weeks weakens nothing; a Ramadan pattern does not decay in regular weeks; an inference with no confirmation for 90 days of eligible time expires and one that is confirmed weekly does not; a contradicted declaration produces the question and changes nothing before the answer; a confirmed place with no presence is kept while an unconfirmed one is discarded after 90 days; histogram size stays fixed after 3 simulated years.
- **Server.** The server removes digest payloads at job completion and results at confirmation or after 30 days; a deletion request is retried after failure.
- **Digest.** No table feeds the digest builder except those listed in 14.2.


## 14. Privacy and data management

Default stance [Confirmed]: data stays on the device. Optional AI consent is separate from using the app. The plan keeps four places data can live apart: local user data, aggregated learning data, data sent to our backend, and data forwarded to Groq.

| Data | Stored | Leaves the device |
| --- | --- | --- |
| Dhikr content, schedules, tasbeeh counts and targets, language, display and personalization settings, consent records | On device, kept until you change or delete them (settings are not routine data, 13.1) | Only in a user-initiated export or backup; the server holds only the current consent flag |
| Interaction events and notification outcomes | On device, 90 days of detail, then folded into long-term patterns (section 13) | Never raw |
| Observation digest (anonymized, rounded, section 14.2) | Built on device; last copy kept for the preview | To our backend and Groq only if AI analysis consent and the category are on |
| Emotional-state entries | On device, 90 days then a date-free histogram | As a state code with day offset and time bucket under the AI analysis consent (14.2, 14.3); never free text |
| Places and precise location | On device: centroid, radius and counters only; raw samples deleted after processing | Coordinates, addresses, place names and counters: never. Anonymous labels P1, P2 with presence episodes: in the digest (14.2) |
| Phone-usage and charging signals | On device, 90 days | Raw events and app names never; rounded intervals in the digest with the Usage times consent |
| User audio files | On device | Never uploaded |
| Account and sync data (later, optional) | Backend, encrypted in transit | Only after the user creates an account |

**Who processes what [Confirmed design, Recommended details]**

| Step | Rafiq's backend | Groq |
| --- | --- | --- |
| Receives | The observation digest and the anonymous user's JWT | Only the prompt the backend built from the digest, without the user id or JWT |
| Does | Authenticates, rate-limits, validates the schema, builds the prompt, validates the answer; stores only what section 14.1 lists and does not log request contents | Runs the model and returns a proposal |
| Never receives | Raw event streams, raw location samples, coordinates, addresses, place names, app names, free text, religious texts | Device or install identifiers, the phone's IP address, and everything the backend never receives |

What Groq retains is governed by its own data terms [Verified earlier: inference data is not retained by default, with temporary logs for reliability and abuse; not re-investigated in v0.3.3]. The consent screen describes this at the level of "a service run by Groq processes it".

**Consent [Confirmed principles, Recommended wording].** AI is a separate opt-in, shown in the user's language, asked before anything is sent for the first time. It says what is sent and shows an example digest and the live preview, why it is sent, who receives it (our backend, then Groq), and what the control levels mean. It can be withdrawn in one tap, in the Privacy screen: sending stops at once and nothing on the phone is deleted. Consent is asked again if what is sent changes. Consent records keep the text version, time and choice. Choosing Level 2 or 3 is a further explicit step.

**Minimization [Confirmed].** The request contains only what its schema needs. Raw activity logs never leave the device. What stays on the device is what must stay there or has no value to the analysis: coordinates and place clustering, prayer times, content selection by context, the evidence guard and applying changes. Interpretation of routine patterns is done by Groq on the digest (11.8).

**User understanding and control.** A "What Rafiq knows" screen lists, in plain language, the explicit answers, observed patterns and inferences (with their confidence labels) and lets the user correct or delete any of them. Optional permissions (notifications, exact alarms, location, usage access, installing updates) are each requested at the moment of use with a short explanation in the current language, and each has a working alternative when declined.

**Sensitivity.** Religious practice and emotional state are sensitive. Under laws such as the GDPR, religious belief or practice is a special category. I treat dhikr history and emotional state as sensitive even in aggregate. This is a design caution, not legal advice [Open, covered by the pre-public check in section 11].

### 14.1 Privacy stance in v0.3.6 [Confirmed direction, Recommended details]
Groq is the analyst, so it receives an **observation digest**: a compact, anonymized, rounded record of what the phone observed, at the detail the analysis needs (section 14.2). The privacy line is "send what the analysis needs and nothing that identifies the person or the place", under the user's consent to AI analysis.

- **Never sent in any mode:** coordinates, addresses, place names, city or neighborhood, names, contact data, device or install identifiers in the prompt, app names, free text, religious text, raw event streams, raw location samples.
- **Sent with the AI analysis consent:** the categories in 14.2, including the user's **daily mood answers** as structured values (14.3). There is no separate switch for mood.
- **The first-use screen** says plainly that Rafiq collects usage data on the device to learn the routine, what is sent to be analyzed, and that Groq's service processes it.
- **Preview before sending.** A "What would be sent" screen shows the next digest, including any mood answer in it, in readable form, before the first send and at any time.
- **The backend** stores an anonymous install identity, the consent flag, quota counters, and the short-lived job and result rows of section 13.4. It never holds more than the phone would send to Groq, does not log request bodies, and has row-level security that denies all direct client access (section 21).
- **Retention** follows the one fixed rule of section 13: 90 days of local detail, then folded into long-term patterns; server operational data lives days, never past the rule. There is no user setting for the period. Settings, schedules, personalization and consent records are not routine data and are kept until the user changes or deletes them.
- **User rights.** The Privacy screen offers seeing what is stored, turning categories and AI analysis off, export, reset of learned routines and deletion of all learning data (13.5). Withdrawal of AI consent or "delete all" removes every server row of the install at once.
- **Legal caution unchanged.** Religious practice and emotional state are sensitive, and religious belief or practice is a special category in some jurisdictions. This is a design caution, not legal advice, covered by the pre-public check (B13).

### 14.2 Data flow between the app, Supabase and Groq [updated in v0.3.6]

```
Phone (Room, source of truth)             Supabase                        Groq
-----------------------------             --------                        ----
collect signals (consented)
process location samples; delete raws
round to 15 min, day offsets
place labels P1, P2 (coords stay)
fold detail > 90 days into histograms
   |
daily: new-data gate (run or skip)
   |-- run --> digest (1 day + knowledge)
weekly: digest (7 days + findings)
   |
outbox -- one daily network job ----> ai-submit: token, consent, quota,
                                      schema, unique key (install, kind,
                                      period), coalesce, queue
                                      minute gate (token budget,
                                      priority, round-robin)
                                      ai-worker builds prompt  ------>    analyze:
                                      (no install id)                     findings, inferences,
                                                                          place roles, content
                                                                          ordering, proposals
                                      validate schema, store   <------    structured JSON
                                      result until delivered
fetch results <---- same daily job -- ai-result
confirm receipt ------------------->  delete result and payload
local guard (evidence, 12.6)
store inferences and findings
apply content ordering, proposals
   (Level 1, 2 or 3)
```

**Division of work [Confirmed: Groq analyzes].**

| Step | Phone | Supabase backend | Groq |
| --- | --- | --- | --- |
| Collect, round, anonymize; process and delete raw location samples | Yes | | |
| Keep detail 90 days, fold into long-term patterns | Yes | | |
| Check whether the day has meaningful new data (new-data gate: run or skip, no conclusions) | Yes | | |
| Preselect candidate content keys by reviewed tags | Yes | | |
| Authenticate, quota, dedupe, queue, schedule within the token budget | | Yes | |
| Interpret: patterns, rest window, day structure, place roles, changes, exceptions, content ordering, proposals | Fallback only (12.9) | | **Yes, the primary analysis** |
| Validate the answer's schema, ranges and allowed identifiers | Yes | Yes | |
| Check evidence behind each claimed pattern against the real local data (the guard) | **Yes (12.6)** | | |
| Store inferences, findings and histograms long-term | Yes | Nothing long-term (13.4) | |
| Apply a result | Yes, per control level | | |

**What goes to Groq, and in how much detail.** The first analysis (onboarding) covers up to 14 days; a daily analysis covers the one new day plus the compact current knowledge; a weekly analysis covers the week's day records, the week's daily findings, the long-term histograms and all active inferences. History older than those windows reaches Groq as the long-term histograms and the prior inference records, so nothing learned is lost.

| Data | Sent to Groq | Granularity | Stays local | Consent category |
| --- | --- | --- | --- | --- |
| Phone usage times | Yes | Intervals of interactive use per day, start and end rounded to 15 minutes, local time of day. No app names, no content | Raw events, app names | Usage times |
| Probable sleep and wake | Not sent as a fact; Groq infers it from usage and charging intervals | | | Usage times |
| Charging | Yes | Plugged-in intervals per day, rounded to 15 minutes. No battery percentage | Battery levels | Usage times |
| Movement and activity | Yes | One daily step total (rounded) and a general activity level for the day; no hourly series | Raw sensor samples | Movement |
| Recurring places | Yes | Anonymous labels P1, P2, ... with presence episodes (label, day offset, start, end, rounded to 15 minutes) and per-label totals: visit count, median stay, weekday distribution. A label the user chose with a kind (home, work, study, mosque, other) is sent as that kind only | **Coordinates, addresses, place names, grid counters, the label-to-position map, raw samples** | Places |
| Work, study and off days | Yes | The declared week structure and declared holidays; Islamic occasion codes from the bundled calendar; no calendar events | Calendar content | Routine |
| Time and date | Yes | Day offset (0 is today), weekday, Hijri month number, UTC offset rounded to 15 minutes | Calendar dates, time-zone city | Routine |
| Reminder interactions | Yes | Per day and 30-minute slot: counts of shown, done, snoozed, dismissed, ignored, plus the mode | Individual events, schedule names | Learning from app use |
| Onboarding answers and declared exceptions | Yes | Coarse codes; exception kind and start and end day offsets | Free wording and notes | Routine |
| **Daily mood answer (declared by the user)** | **Yes** | The chosen state code, day offset and time-of-day bucket. Never free text, never inferred. Only if the user answered | Everything else; the question itself can be stopped at any time | AI analysis |
| Candidate content keys | Yes | Keys with their reviewed context tags, a short preselected list; **no religious text** | The text, the references | AI analysis |
| Coverage flags | Yes | Which signals were available that day | | Always |
| Current rules and limits | Yes | Rule identifiers, bounds, quiet hours as set | Rule names | Always |
| Previous inferences and findings | Yes | Kind, value, confidence, last confirmed, status | Internal ids | Always |
| Long-term histograms | Yes | Fixed 30-minute grid per day kind for use, charging, steps, reminder responses and the mood histogram, values quantized 0 to 9 | Everything below the grid | Same as the source signal |
| Religious content, texts, user audio | **Never** | | Everything | |

**Digest size [estimates].** About 150 to 250 tokens per day of observations. A daily call is roughly 2,000 to 3,000 tokens, a weekly call roughly 5,000 to 7,000 (11.8). The digest builder drops the lowest-value fields first if a digest exceeds its budget.

**Honest limits of anonymization.** A digest with times, steps, place episodes and a declared mood describes one person's rhythm, even without a name or coordinates, and could in principle be re-identified by someone who already knew that rhythm. It carries no direct identifier and Groq receives no install identity, and the consent text says plainly that this is behavioral data about the user's day, that a service run by Groq processes it, and that it can be stopped at any time.

### 14.3 Consent and the privacy interface [rewritten in v0.3.6]
Consent is organized so that **AI analysis is one consent**, and everything the analysis needs follows from it, with no extra per-item permission for the mood.

| Control | Default | Needs Android permission | Effect |
| --- | --- | --- | --- |
| Learning from app use and routine answers (local) | On | No | Local histograms and the on-device fallback |
| Usage times and charging | Off until chosen | Usage access (special setting) | Collected locally; included in digests only if AI analysis is on |
| Movement | Off until chosen | Activity recognition | Same |
| Places | Off until chosen | Location (foreground, then background in Phase 7) | Same |
| **AI analysis** | Off until chosen | No | Allows sending the digest of the categories above, **including the daily mood answers**, to the backend and Groq |
| Daily mood question | On when the user opts in to answering it; can be stopped any time | No | A feature setting (whether the question is asked), **not** a consent about AI. Unanswered means nothing to send |

**Mood and consent.** There is no separate mood switch. AI analysis itself is off until the user turns it on, so no mood answer leaves the phone by default; once it is on, the answers are included, as the consent screens state. The first-use and AI consent screens state plainly that the user's daily mood answers are among the data analyzed and show an example digest containing one. The "What would be sent" preview shows the actual mood values.

A category's data is collected only while its switch is on, and sent only while it and AI analysis are both on. Android's own permission dialogs remain separate and appear only when the user first uses a feature that needs them, with a one-line explanation beforehand and a working alternative if declined. Consent records keep the text version, time and choice; the screen is shown again when what is sent changes. There is no control for the retention period (section 13).

**Rules for mood [Confirmed].** The state comes only from the user's own answer to the daily question; it is never inferred from phone use, movement, location or any indirect signal, by the phone or by Groq. Groq may use it to improve the relevance of approved content (11.8.6) and to relate the user's declared states to the routine; it may not create religious text, change content classification or claim a state the user did not declare. The answer is routine data (13.1), never a setting: after 90 days the dated answers are folded into a date-free mood histogram (13.3).

**Provider data handling.** What Groq retains is governed by its own terms [earlier research, not re-checked in v0.3.6]. The consent text says "a service run by Groq processes it".

## 15. Security implementation

Every control below says how it is built and how it is tested. AI output, backend responses, imported files and downloaded packages are untrusted input.

| Area | Implementation | Test |
| --- | --- | --- |
| Groq key and backend secrets | Held only as Edge Function secrets and, for the database job that calls the functions, in Supabase Vault; never in the repository, the APK, the database tables or logs. Separate keys for development and production. The repository holds only `.env.example`. Rotation procedure written in docs/DEPLOYMENT.md. The app holds only the public project address and the public anonymous key, which are not secrets (21.4). *(RC-2, MJ-1: v0.3.7 said the key lived in a host's environment settings.)* | GitHub secret scanning plus a CI scan of the repository and of the built APK for key-shaped strings; a test that a function fails to start, rather than using a default, when its secret is missing |
| Anonymous identity and authentication | Each install signs in once to Supabase Anonymous Authentication (21.12) and holds a session (access token as a JWT plus a refresh token). Every Edge Function verifies the JWT, reads the user id from it, and treats it as an install, never as a person; the claim `is_anonymous: true` is expected. There is no account, email or password. The anonymous user has the database role `authenticated`, so **no table grants or policies are given to that role**; tables are reached only by Edge Functions (below). Outside an app store I know of no reliable app-attestation service, so this limits abuse but does not prove the caller is the genuine app **[Assumption]** | Tests for expired, forged, wrong-audience and missing JWTs; a test that a valid anonymous JWT cannot read or write any table directly; a replay test |
| Rate limiting and abuse prevention | Layers, none presented as absolute protection: (1) Supabase's own limit on anonymous sign-ins, 30 per hour per IP by default and configurable **[Verified, 2026-12-10]**, which also means several users behind one mobile-carrier address can share it (CGNAT) and a flood of sign-ins can fill the database because Supabase does not delete anonymous users itself **[Verified]**; (2) an **invite code** for personal and closed testing, required only to switch on AI analysis (never at onboarding): it limits who can create analysis jobs, is stored hashed on the server, can be revoked, and is **a speed bump against casual misuse, not a defence against someone who obtains a code or the APK**; (3) attempt limits per identity and per address for the invite code and for job submission, kept as counters in Postgres (not in memory); (4) a **global daily budget** of requests and tokens in `ai_config` with an **automatic kill switch** that stops provider calls when the budget is reached and a manual switch in `config`; (5) a spending or usage cap in the Groq console if the account offers one **[Assumption: check it is offered]**; (6) a CAPTCHA before any public distribution (B23: Supabase supports hCaptcha and Cloudflare Turnstile **[Verified]**, but its use from a native Android client is **not verified**, RT-9); (7) scheduled cleanup (below) | Load tests proving the 429 response with a retry hint; a test that the kill switch, manual and automatic, stops provider calls; a test that a wrong invite code is refused and counted; a test of the anonymous sign-in limit on the real project (not yet run) |
| Request validation | Strict JSON schema, unknown fields rejected, enumerated values only, length and range limits. **The maximum body size is not a fixed number (RC-3, MJ-3).** For each analysis kind (onboarding, daily, weekly) it is derived from the digest schema: the worst-case encoded size with every array at its maximum length, every string at its longest enumerated value and every number at its widest, plus a stated margin (initial 25 percent, a choice, adjustable). The three limits live in `ai_config` and are enforced by `ai-submit`; the phone builds its digest to the same schema. If a digest would exceed its limit the phone first trims the optional, lowest-value parts in a defined order and, if it still does not fit, fails with a clear message and does not retry in a loop (MN-14) | A generated worst-case digest per kind must be accepted and a digest one field over the schema's maximum must be rejected; the derived limits are recomputed by a test whenever the schema changes; malformed, oversized and fuzzed inputs against the deployed functions |
| Network security | HTTPS only; cleartext traffic disabled in the app's network security configuration; the app contacts only our backend and GitHub. Certificate pinning is not used at first because a certificate rotation would lock out installed apps **[Recommended trade-off]** | A test that cleartext requests fail; a check of every URL the app can call |
| AI response handling | Parsed as strict JSON; validated against the schema; proposals may reference only existing rule ids and allowed change types; numeric values are range-checked; at most 5 proposals; anything else is dropped. The app validates again against the user's limits. Display text always comes from local resources, never from the model. Model output is never executed, never selects a screen, a file or a setting outside the enumerated change types | A hostile-response corpus: wrong types, extra fields, huge values, injection-style strings, unknown ids, religious text; all must be rejected or ignored; Level 3 boundary tests |
| Local data protection | App-private storage; android:allowBackup disabled and device-transfer rules excluding the databases, so the platform's own backups cannot leak them; Room encryption (SQLCipher) stays optional and is decided in Phase 4 **[Open]** | A build check that the manifest has backup disabled; a restore test using only Rafiq's own export |
| Encrypted backup and export | One file, AES-GCM, key derived from the passphrase with PBKDF2 and a high iteration count calibrated on the device, random salt and nonce, versioned header. Wrong passphrase fails without partial restore | Round-trip tests across versions; a corrupted-file test; a wrong-passphrase test |
| Logging and errors | The backend logs a request id, status, latency and the pseudonymous user id only; no digest, no result, no invite code. Function and cron logs are cleaned on a schedule (below). The app logs no personal data and uses no crash-reporting SDK; a user can export a diagnostic file that they review before sharing | Log-content tests on the backend; a code search check for forbidden fields |
| Dependencies and build | Few dependencies, each with a recorded reason; versions pinned; Gradle dependency verification with checksums; GitHub dependency alerts; GitHub Actions pinned to commit hashes with minimal permissions and no secrets | A CI step that fails on an unverified dependency or an unpinned action |
| Release signing | The key stays on your computer with two protected backups (section 22) | The certificate fingerprint of every release is compared with the expected one before publishing |
| Update and content verification | APK: certificate fingerprint check before install. Content: a separate signature over the content package (section 22.12) | Wrong-key and tampered-file tests |
| Permissions | Requested at moment of use; none requested without a stated benefit | Manifest review each release: every permission has a documented reason |

**Server-side protection of tables (RC-10, MJ-10).** Three layers, so one mistake does not expose data: (1) all application tables live in a `private` schema that the API does not expose; (2) `select`, `insert`, `update` and `delete` grants on them are revoked from `anon` and `authenticated`; (3) row-level security is enabled with no policy (deny-all). Edge Functions use the server-side secret key. If a later feature needs the phone to read a table directly, it gets a narrow policy, and a restrictive policy that requires a non-anonymous user can use a `security definer` function in the private schema so that a stale token after account linking is not trusted (21.12). **[Verified from Supabase documentation, 2026-12-10; applied in Phase 6a and tested there.]**

**Scheduled cleanup (MJ-2, MJ-10, MN-5).** A daily database job removes: expired payloads, results and counters (13.4); `cron.job_run_details` rows older than a few days (about 1,440 rows a day are added by a per-minute job); function and gateway logs we control; and **anonymous identities** that have never created a job and are older than a short grace period, and identities with no activity for 90 days (the same period as the detail rule), together with their rows. Deleting a user from `auth.users` is part of the job because Supabase does not do it **[Verified]**. The grace period and the 90 days are configuration, the cleanup is idempotent, and its result is logged as counts only. Duration and effect on a real project are **[Unverified until Phase 6a]**.

## 16. UI/UX design and design system

A quiet, text-first interface that stays fast: generous whitespace, one accent color, readable text in both languages and almost no ornament. No blur, large shadows, gradients or looping animation, because they cost frames and battery as well as clarity. The colors below are starting values for the token system, not final brand choices.

| Token | Light | Dark | Use |
|---|---|---|---|
| background | #F7F4EE | #121917 | Screen background |
| surface | #FFFFFF | #1B2421 | Sheets, input areas |
| primary | #2F5D50 | #7FB5A3 | Main actions, selected state |
| secondary | #8A6D3B (**to be darkened**, see below) | #C9A96A | Sparing highlights, counters; large text and non-text marks only until fixed |
| text | #1F2A27 | #E8EEEB | Body text |
| text-muted | #5B6862 | #A3B0AA | Secondary text |
| error | #A23B3B | #E08A8A | Errors only |

Contrast must be measured when tokens are implemented (target WCAG AA, 4.5:1 for body text). Colors, fonts, spacing, shapes and the logo live in core/designsystem only, so changing them is one edit.

**Typography:** as set in section 5, IBM Plex Sans Arabic and IBM Plex Sans for the interface and a Naskh face for Arabic dhikr text. Body text starts at 18sp in Arabic and 16sp in English with script-specific line heights, and the user can scale it further. Tokens are defined per script so both languages look equally considered.

**Spacing, shape and motion:** a 4dp grid, 16dp screen gutters, one corner radius for interactive surfaces, lists separated by space and thin dividers instead of boxed cards. Transitions last at most 200 ms (opacity and small movement only) and are removed when the user turns on reduced motion.

**Navigation:** bottom bar with four destinations.

| Destination | Arabic label | English label | Contents |
|---|---|---|---|
| Today | اليوم | Today | Next reminder, today's adhkar in order, quick mode switch |
| Tasbeeh | المسبحة | Tasbeeh | Large tap target, count, optional target, haptic and sound toggles |
| Library | المكتبة | Library | Categories, search, audio and playlists |
| Settings | الإعدادات | Settings | Language, schedules, quiet hours, modes, privacy, backup, AI toggle |

The bar order mirrors automatically in Arabic.

**v0.3.3 design notes [Recommended].** The dhikr itself is the center of the app: the Arabic text is visually dominant and, when English is available, it sits beneath in a smaller size; recommendation labels (prescribed, general, personal) are short plain lines in small type, not badges or cards. Today also shows the day's prayer times as a quiet single line, with no adhan controls. Settings gains an AI level control (Manual, Suggestions, Automatic once offered), the Privacy screen with "What Rafiq knows", the Places screen, the prayer-time settings and the history screen for suggestions and automatic changes. The font recommendation from section 5 is retained: its Arabic readability, diacritic handling and visual consistency are checked on your phone with the Phase 0 specimen before it is final.

**Wireframe notes:** Today is a single vertical list, the next reminder at the top in plain text, no hero banner. Tasbeeh is one full-screen tap area with the count centered and controls tucked away. Empty, loading, offline, permission-denied and error states each get a short calm sentence and one action.

**Accessibility:** both layout directions tested on every screen, 48dp minimum touch targets, TalkBack labels in both languages, font scaling to 200 percent, reduced motion respected, optional haptics, contrast measured against WCAG AA. High-fidelity mockups are drawn in Phase 0 in Arabic (right-to-left) and English (left-to-right) for your approval before implementation.

**v0.3.8 investigation of this section (what was checked, what was not).**

| Check | Result | Status |
| --- | --- | --- |
| WCAG contrast of every token pair, computed with the WCAG relative-luminance formula on the hex values above | All pairs reach 4.5:1 for normal text except light `secondary` #8A6D3B on light `background` #F7F4EE: **4.42:1 (fails for small text; passes the 3:1 large-text and non-text threshold)**. On `surface` #FFFFFF it is 4.85:1. Other light ratios on background: text 13.48, muted 5.31, primary 6.83, error 5.93. Dark ratios on background: text 15.17, muted 7.94, primary 7.68, secondary 7.96, error 6.94. White on light primary 7.49 | Executed as a calculation on the token values only; not a test of rendered screens |
| Consequence | `secondary` must not carry small text on `background` until darkened (a darker brown, re-measured, chosen at the Phase 0 mockup review); until then it is used only for large counters and non-text marks | Fix recorded; value **[Open]** |
| Layout direction and mixed text | Compose mirrors layouts from the system locale, exposes `LayoutDirection` and `TextDirection` (`Content`, `ContentOrRtl`, `Rtl`, `Ltr`) and resolves direction from the first strong character | Read in documentation only; Arabic shaping, diacritics (tashkeel), mixed Arabic and Latin lines, digits and punctuation placement are **not tested on a device [Open, Phase 0 specimen and Phase 1 display tests]** |
| Rendering of Arabic text with fonts | Font licences and rendering of the proposed faces were not examined | **[Open, B3]** |

**Usage flows and edge cases that every screen must define (RC-11, MR items).** For each screen the design lists: first launch with no network (the identity is created later, nothing is blocked); notification permission denied (reminders listed as "not delivered" with one action to fix it); exact-alarm access missing or revoked (B22 fallback banner); battery restrictions detected; text at 200 percent font scale in both directions; screen reader order in right-to-left; long Arabic text with diacritics that wraps over many lines; a tasbeeh tap during an app kill; storage full during an audio download; backup restored on another device (consent re-asked, exact-alarm access and geofences re-registered, 19.2); time-zone change while a reminder is pending; a prayer-time location that no longer matches where the user is (18); and the AI features switched off, unreachable or over budget, where every non-AI screen looks and works the same. Each of the loading, empty, offline, permission-denied and error states gets one calm sentence and one action, as above.


## 17. Location and place awareness

Location should improve context awareness, never become surveillance. The optional background tier (17.1, Phase 7) uses geofences and sparse, adaptive sampling, not continuous tracking, and is off until the user chooses it.

**Initial setup is manual [Confirmed].** The user defines the places that matter (home, university, work, school, mosque, other) and what each means for Rafiq. A place has a name, a kind and, optionally, a saved position. Without a saved position the place still works as a manually switched mode or a schedule-based context. Saving places by hand is a complementary option, not a requirement: places that recur and last long enough are discovered automatically in Phase 7 (17.1), and a manual save matters most for short stays (17.1.4).

| Capability | How it works | Permission | Phase |
| --- | --- | --- | --- |
| Manual places and modes | The user switches mode by hand, or a schedule rule switches it by time ("weekdays 9 to 15 at university") | None | 3 |
| Save a place's position (optional) | A one-time "use my current location" tap, stored on the device with a radius of 150 to 300 metres | Approximate or precise location while the app is open, asked at that tap | 3 |
| Foreground recognition (optional) | When the user opens Rafiq or interacts with a reminder, the app may read the last known location and compare it with saved places. A position that matches no saved place only increments the coarse grid counters of 17.1.3 and is then discarded; it is never stored. Repeated hits on one area can make it a candidate offered as "is this a place you visit?" | Location while the app is in use, only after the user turns the feature on | 5 (matching saved places), 7 (candidates) |
| Background recognition of recurring places (optional) | Presence episodes while the app is closed, anonymous labels, Groq-inferred roles (17.1) | Background location, a second request | 7 |

**Review and correction.** A Places screen lists every place and every recognized visit of the last 90 days. The user can rename, merge, correct the kind, delete a place, or say "forget this place", and any recognized place needs the user's confirmation before it affects anything. A place the user has not confirmed is not used as context.

**Permissions and battery.** Foreground reads cost a single read when the app is in use. The optional background tier has a measurable battery cost and is described and measured in 17.1. If the user declines either, manual places and modes still work fully. The approach follows the permission rules in section 14.

**Accuracy limits [Assumption].** Approximate location can be coarse enough that two nearby places (for example home and a nearby university) cannot be told apart reliably. Recognition therefore asks for precise location when the user enables it, and treats an ambiguous match as "unknown" rather than guessing. Real accuracy is measured on your phone in Phase 7.

**Privacy.** Coordinates, addresses and place names stay on the device and are never sent to the backend or Groq. A place reaches the digest only as an anonymous label with presence episodes (14.2, 17.1).

### 17.1 Background location and recurring places: engineering design [rewritten in v0.3.6]
**Direction [Confirmed].** Rafiq samples location at spaced, deliberate moments, not continuously. It processes each sample on the device (match a known place, or learn a new recurring one), deletes the raw sample after processing, keeps no running log of the user's movements and sends Groq no coordinates, names or addresses. Background location is not postponed because it is advanced (Phase 7), and it is not reduced to reading location when the app opens. The design below follows Android's actual limits.

#### 17.1.1 What Android really allows [Verified in Android documentation, retrieved 2026-12-08 unless marked]
- **Background updates are throttled by the system.** Since Android 8.0, an app in the background receives location updates only a few times each hour, whatever interval it requests, for the fused provider and for the platform location manager. Batching changes how many locations arrive together, not how often. **So the sampling interval in the background is not a free parameter: the platform sets a ceiling on the rate.**
- **Geofences are the platform's recommended low-power route.** Transition events arrive roughly every couple of minutes at best; the documentation advises a minimum radius of about 100 to 150 m, assumes about 50 m accuracy from Wi-Fi unless indoor location is available, allows up to 100 active geofences per app per device user, offers a dwell transition (with a configurable loitering delay) to avoid reacting to passing by, and says latencies under about five minutes are not guaranteed.
- **Geofences do not survive a reboot** and must be re-registered; turning off network location or Wi-Fi can stop or fail them. They are provided through Google Play services and kept in its process, so they are unavailable on devices without it **[Assumption for the unavailability; the page does not state a formal requirement]**.
- **Permission.** Background access needs a separate permission. On Android 11 and later the system dialog has no "allow all the time" button: the user enables it on a settings page, and the app must show an explanation with a way to decline. If the user grants only approximate location, background access is approximate as well. The system shows a notification reminding the user that background location is granted.
- **Periodic work.** The shortest repeat interval for periodic work is 15 minutes; timing is not exact and depends on constraints and system optimization; work may be delayed or skipped when constraints are unmet.
- **Not re-verified here [Assumption]:** exact throttling behavior of a one-shot current-location request made from a periodic job, the effect of phone-maker battery managers, and the significant-motion and activity-recognition APIs. Phase 7 measures the first two on your phone.

#### 17.1.2 Options considered
| Option | What it gives | Limit or cost | Verdict |
| --- | --- | --- | --- |
| A. Periodic job that requests one location each run | Simple; works for unknown places | Floor of 15 minutes from the job scheduler, and background location is throttled to a few per hour anyway; wakes the phone for each sample | Use only as the discovery sampler, state-dependent (below) |
| B. Fused location updates through a pending intent | System batches and delivers at the throttled rate; fewer wake-ups than A | Same throttle; needs Play services for the fused provider; platform location manager is the fallback | Possible alternative to A for discovery; choose after measuring both in Phase 7 |
| C. Geofences on known places | Entry, exit and dwell events with no polling at all; best accuracy per unit of battery | Needs a known center and radius, at least about 100 to 150 m, so it cannot discover new places; Play services; re-register after reboot; 100 per app | **Primary mechanism for known places** |
| D. Passive location listener | Free: receives fixes other apps already requested | No control over rate or presence | Add as a bonus source feeding the same pipeline |
| E. Foreground service with continuous updates | The only way to get fast updates in the background | A permanent notification, high battery cost, and it is exactly the continuous tracking you do not want | **Rejected** |
| F. Activity-recognition transitions or the significant-motion sensor as triggers | Wakes sampling when the user starts or stops moving, so sampling happens at the moments that carry place information | Activity recognition needs its own permission and Play services; the significant-motion sensor is hardware-based and needs no location permission **[Assumption]** | Use motion triggers to time samples, not to track |

#### 17.1.3 Recommendation [Recommended]

**1. Mechanism: hybrid, geofence-first.** (a) Known places are watched by geofences (C), so arrival, departure and stay at home, work, university or mosque cost almost no battery and need no sampling. (b) New places are discovered by a **low-rate sampler** (A or B, chosen by Phase 7 measurement) that adds samples from the passive listener (D). (c) A motion trigger (F) takes one extra sample shortly after movement ends, because the moment after a trip is when the sample says something about a place. Without Play services the pipeline falls back to the platform location manager and loses geofences, so recognition has coarser arrival and departure times.

**2. Interval: adaptive, bounded by the platform, tuned by experiment.** A fixed interval wastes battery when nothing changes and cannot beat the platform's throttle anyway. Three states: **at a known place and still** (geofence only, no active sampling); **in an unknown area or recently moved** (sample at the platform's practical floor); **pending battery relief** (battery saver on or the battery low, by the system's own flags: sampling pauses and geofences continue). While samples keep matching known places the cadence backs off. The floor is the platform's (about 15 minutes for the job; the delivered rate is lower); the ceiling and the back-off steps are **not guessed here**: they are the output of the Phase 7 experiments in 17.1.7 and are stored as backend-readable settings so they can be tuned without a new APK.

**3. Balancing accuracy and battery.** Accuracy comes from geofences and from setting radii to the real accuracy of the place (a larger radius for a home or university where the user stays long and a precise arrival time is not needed, which the documentation also recommends for battery), not from polling faster. Samples whose reported accuracy is worse than the place radius are discarded instead of guessed. Battery is protected by sampling only where information is likely to arise, and by stopping when the system asks apps to save power.

**4. Discovering a recurring place without a coordinate log.** The phone keeps a **coarse grid of counters, not a trail**. Each processed sample increments the counters of its grid cell: hits per time-of-day bucket, the distinct days it was hit, the last time it was hit and whether the previous hit was recent (dwell evidence). The raw coordinate is then discarded. A cell, or a group of neighboring cells, that accumulates hits on many different days at consistent times of day with dwell evidence becomes a **candidate place**, offered to the user ("is this a place you visit regularly?") or promoted by the confirmed rules, and given the next anonymous label P1, P2, ... Passing through leaves only low counts on scattered cells. The cell size relates to the place-match radius (a starting hypothesis is about half the radius, fixed by the accuracy experiment). **Alternative considered:** keep one pending sample and a running mean per candidate. It is simpler and localizes more finely, but holds a real coordinate in storage; I prefer the grid for privacy and recommend it unless Phase 7 shows its accuracy is insufficient.

**5. The least spatial data kept locally.** (a) For each **confirmed or promoted place**: label, centroid (no finer than the accuracy achieved, which is roughly the cell size), radius, and its counters. This is necessary: matching later samples and registering a geofence both need a center and a radius, and the geofence is stored by Play services as well. (b) For **unconfirmed candidates**: grid-cell counters only, deleted when a cell has no hit in 90 days (the same fixed window as everything else). (c) **Nothing else**: no raw samples after processing, no pending sample, no trajectory, no per-visit coordinates. Presence episodes (label, day, start, end) carry no position. A place the user has not confirmed is not used as context.

**6. Raw samples [Confirmed; closes B16].** A raw sample exists only in memory during processing and is deleted when processing finishes. There is no 72-hour exception.

**7. Anonymous labels and Groq [Confirmed].** The phone assigns labels P1, P2, ... in order of discovery, never reused (a merge keeps the older label). The label-to-position map exists only on the phone. Groq receives presence episodes rounded to 15 minutes, weekday distributions and per-label totals, never coordinates, names or addresses (14.2), and infers probable roles (likely home, work or study place, occasional place) with confidence, as hypotheses that update with new evidence and that the user can confirm or reject.

**8. Places are integrated into the existing analysis [Confirmed; B20].** Presence episodes are a new section of the same digest (schema v2) used by the daily and weekly analyses, not a separate pipeline. When Phase 7 completes, the next analyses re-read earlier inferences with the new evidence: a place role can confirm or revise the rest window, the day structure (work, study, off days) and exception candidates (a day away from P1 on a holiday), and the weekly analysis revises prior conclusions rather than only adding a place list. The daily analysis can flag an arrival at an unknown place.

#### 17.1.4 A limit that is real and cannot be engineered away
A stay shorter than the sampling interval can be missed, and the platform ceiling on background sampling is a few updates per hour. Home, work and university stays last hours and are found reliably. A **short visit of about ten to twenty minutes, such as a mosque, will usually not be discovered by sampling at any rate Android allows**, and its role cannot be learned from episodes that were never recorded. **Rafiq does not promise automatic discovery of every short visit.** The practical fallback is complementary: the user can save an important short-stay place once with the "use my current location" tap (Phase 3, or from the Places screen), after which it is a known place under geofence watch and its entry and exit are recorded cheaply. This is an option for the places where it matters, not an assumption that the user must register every place; automatic discovery is kept for the places where Android's background behavior and the measured sampling strategy make it practical (T12 measures which of your places those are). **Geofence details (MN-9, MN-10).** A geofence needs a radius of at least about 100 to 150 metres to be reliable, entry notification latency of under five minutes is not guaranteed by the platform, and Rafiq uses the ENTER transition rather than DWELL for short stays. A schedule linked to a place asks the user once what to do when that place is entered during quiet hours.

#### 17.1.5 Review, correction and permissions
A Places screen lists every place with its local name (if any), inferred role, confidence level and the last 90 days of presence. The user can rename, merge, split, correct the role, delete a place or "forget this place" (which removes its record, counters and geofence and stops it appearing in digests). Background location is a separate request after the foreground one, with a plain explanation and a way to decline; declining returns Rafiq to manual places and foreground reads without breaking anything.

#### 17.1.6 Tiers
| Tier | Behavior | Permission | Default |
| --- | --- | --- | --- |
| Manual | Places and modes switched by hand or schedule | None | Always available |
| 2a, foreground | One read when Rafiq is opened or a reminder is answered, matched against saved places and fed to the same counters | Location while in use | Off until chosen |
| 3, background | Geofences on known places; low-rate discovery sampler; motion-timed samples | Background location | Off until chosen; built and used first on your own phone |

**B12 [Confirmed in v0.3.6].** The background tier stays in the plan. Its parameters are tuned by the Phase 7 measurements; if the measured cost is too high the sampling is tightened or paused more aggressively, and the tier stays off by default for others until its cost is shown acceptable. It is not removed and not reduced to app-open reads.

#### 17.1.7 How to test battery and accuracy in practice [Phase 7 acceptance]
- **Battery (A/B on your phone).** Same usage and routine, one 24-hour run with the feature off (control) and runs with it on, for each candidate configuration (job-based or fused discovery; two or three back-off settings), several days each. Compare the system's battery statistics for the app and the device (the batterystats dump and the system battery-usage screen), and count location requests, wake-ups and geofence events. The acceptance criterion is a **relative one: the added drain over the control, as a percentage per 24 hours, small enough that Rafiq does not appear among the phone's top consumers**; I set the threshold with you after the first control measurements, not before.
- **Real delivery rate.** Log how many location callbacks actually reach the app per hour in the background on your phone, with the screen off, still and moving, with battery saver on and off. This tells us the real floor.
- **Accuracy by synthetic tracks.** Replay generated tracks through the processing code (using the platform's mock-location facility in instrumented tests or direct unit tests of the processor): long stays, passing through, two places 200 to 300 m apart, GPS jitter and indoor drift, a gap with no samples. Check stay and place detection, no false places from commutes, and that no raw sample survives.
- **Accuracy in the field.** For two weeks keep a local journal of your own arrivals and departures as ground truth; compute place detection recall and precision, the median and worst-case error of arrival and departure times, the number of false places per week and the match between Groq's inferred roles and your own labels.
- **Short stays.** Include at least one short regular visit (for example a mosque) in the field journal. Expected and acceptable result: it is **not** detected automatically unless the measured sampling happens to catch it; after a manual save its entry and exit appear through the geofence. A missed short visit is not a defect; a false place or a stored coordinate is.
- **Hostile conditions.** After reboot (geofences re-registered), force-stop, battery saver on, Wi-Fi off, location accuracy mode reduced, approximate-only permission, airplane mode, and a phone without Play services.
- **Privacy checks.** A test that no coordinate or place name can enter a digest; a database inspection that no raw samples or trajectories exist after processing.

## 18. Prayer times

**Scope [Confirmed].** The feature does three things: determine prayer times, display them in the app, and use them as time anchors for relevant adhkar and the user's routine. Rafiq is not an adhan app. It has no adhan playback or audio, no independent prayer notifications and no prayer-management features. A reminder such as "after-prayer adhkar" is a dhikr reminder whose time is anchored to a prayer time; it never announces the prayer itself.

**Calculation [Recommended].** Prayer times are computed on the device, so the feature works fully offline. I recommend the open-source Adhan library for Kotlin: MIT licence, no external dependencies, and it lists the usual methods (Muslim World League, Egyptian, Karachi, Umm al-Qura, Dubai, Qatar, Kuwait, Moonsighting Committee, Singapore, Turkey, North America and a custom option) **[Verified from its repository page, retrieved 2026-10-27]**. I could not confirm its release history or last update, so Phase 2 starts by checking its maintenance and test results; if it fails that check, the fallback is to implement the standard formulas ourselves, which is small but must pass the same reference tests.

| Topic | Specification |
| --- | --- |
| Location | GPS is optional: a one-time "use my location" tap, stored on the device. Otherwise the user selects a city from a bundled list or enters coordinates. No continuous GPS. The location is used only for this calculation |
| Calculation method | The user selects it. Rafiq suggests a default from the country, and the user can change it any time. The method name is always visible so the user knows what the times are based on |
| Asr and high latitudes | A setting for the Asr convention, and a high-latitude rule where relevant |
| Time zone and daylight saving | Times are computed for a date and a time zone from the platform's time-zone database, so daylight-saving changes are handled by the same code. When the time zone changes, today's and tomorrow's times are recalculated and dependent reminders are re-armed, **and the travel question below is asked; the stored location is never changed silently (RC-9)** |
| Hijri date | The Hijri date shown or used for anchors can be adjusted by plus or minus one day by the user (MN-12) |
| Manual correction | The user can add a correction of up to plus or minus 30 minutes per prayer, shown as an adjustment |
| Data refresh and offline | The next 30 days are calculated and cached in user.db. A refresh runs when the date, location, method, adjustment or time zone changes, and at app start. Nothing needs the internet |
| Display | The Today screen shows the day's times and the next prayer; a small prayer-time strip is allowed in a widget. Nothing else |
| Use as signals | Schedule rules can anchor to a prayer (for example 10 minutes after Fajr). Prayer times are also temporal buckets for learning (before and after each prayer) |

**Travel and the stored location (RC-9, MJ-9).** The times use the stored coordinates and the current time zone, so a user who travels would see the home city's times shifted into the new time zone, which is wrong. Rafiq never changes the location silently. When the time zone changes, or the device offers a location clearly different from the stored one, a calm one-time question appears with the choices "Keep my saved city", "Use my current location" (the one-time tap) and "Choose another city", and it is not asked again for the same change. Until the user answers, the saved city's times stay and the method name and city stay visible. Tests: the question appears on a time-zone change and on a distant location; it never changes the stored location without an answer; reminders re-arm after the answer.

**Acceptance and tests.** (1) Golden tests: computed times for at least three cities, each with at least two methods and dates covering a daylight-saving change and a high-latitude case, must match published reference timetables within 1 minute; the reference timetables are collected in Phase 2, and I have not yet verified which official timetables are available. (2) A cross-check against a second independent implementation on 365 days must agree within 1 minute. (3) Time-zone and date-change tests: reminders anchored to prayers move correctly. (4) Offline test: airplane mode shows correct times. (5) A check that no audio resource or prayer-notification code exists in the build.

## 19. Notifications and scheduling

This section completes the reminder design from section 6. Reminders never depend on the backend or Groq.

**Schedule model.** A schedule is data: an occasion or collection key, a time rule (fixed local time, or anchored to a prayer or a mode), repeat days, mode conditions, a priority class and limits. The schedule engine (pure Kotlin) computes the next occurrence; the platform arms one alarm for the soonest occurrence only and re-arms after each.

**Priority classes [Recommended].**

| Class | Items | Rule |
| --- | --- | --- |
| P1 | Reminders the user created or edited by hand | Always win; AI can never override them |
| P2 | Prayer-anchored adhkar | Win over time-anchored items |
| P3 | Time-anchored occasions (morning, evening, before sleep) | |
| P4 | Contextual items (place, activity, emotional state) | Only when the context is declared or known |
| P5 | Suggested or general items | Lowest; first to be dropped |

**Conflict resolution.** (1) Items due within the same slot (initial 10 minutes) are merged into one notification: the highest class gives the title, the others appear inside as a short list. (2) If merging would exceed the daily limit, the lowest class is dropped first. (3) The same collection is shown at most once per occasion per day, and the same unit at most once in 4 hours. (4) A manual override (edit, skip today, change time) always beats a rule and beats an AI change.

**The essential occasions and the AI allowance are two budgets [Settled, `docs/DECISIONS/0013`; contract in `shared/contracts/docs/NOTIFICATION_POLICY.md`].** Morning, evening and before sleep are the **essential baseline**: three occasions a day, whose times are dynamic per user from his own routine, prayer anchors and the shape of the day rather than three fixed clock times. They are **not charged to the AI's contextual allowance**. The AI has its own budget, **three contextual items a day and one an hour by default**, which the user can raise.

**User-defined limits.** One overall ceiling covers everything - notifications per day and per hour - defaulting to the essential baseline plus the AI allowance, so the user never has to add two budgets in his head; plus quiet hours (per mode) and per-schedule on or off. The user can lower or raise the ceiling at any time; AI proposals must stay inside it.

**Cadence follows consistency [Settled, `docs/DECISIONS/0013`].** A user who keeps up may gradually receive more of the essential occasions, up to adhkar after each prayer; a user who falls away is eased off, not pushed. The rule is explicit and testable: the signal is the completion and dismissal ratios of essential reminders over a window with at least ten shown reminders, and **nothing about the daily question enters it** - skipping an optional question is neutral and can never move a level; the levels are 3, 5 and up to 8 essential occasions a day; a move is one level at most every 14 days, with the raise window doubled to 28 after an easing; and a window with too few reminders, or 21 days with nothing shown, moves nothing. The numbers are proposed implementation defaults, open to tuning; the shape is his. The level is never surfaced - no streak, no score, no level number - a drop never produces a message, and reminder wording never varies with it.

**Quiet hours.** During quiet hours nothing is shown. Items due inside the window are dropped unless the user marked the schedule "catch up after quiet hours", in which case one merged notification is shown when the window ends.

**Snooze.** Choices of 10, 30 or 60 minutes; at most two snoozes for the same notification; after that it is dismissed for that occasion without comment. A snooze never changes the schedule.

**Delay handling and reliability (RC-1, CR-1; replaces the v0.3.7 rule that dropped any reminder more than 60 minutes late).** See 19.1. The fixed 60-minute value is removed because it was not derived from anything and conflicts with the platform's own delays. No guilt wording appears anywhere.

### 19.1 Reminder Reliability Policy [Recommended; thresholds and permission choice open]

**What the platform does [from the audit, to be re-checked in Phase 2 on real phones].** App Standby buckets (Active, Working set, Frequent, Rare, Restricted) limit alarms and jobs for apps the user rarely opens; in Rare the limits are strict, and in Restricted an app gets about one alarm and one ten-minute job window per day. An app can move to Restricted after about 8 days without interaction on Android 13 and later (about 45 on Android 12). Exemptions the audit lists: an active widget, the exact-alarm permission USE_EXACT_ALARM, background-location permission, and the user choosing "unrestricted" battery use. Opening the app or tapping a notification raises the bucket temporarily. On Android 12 and later an inexact alarm can be delayed by up to about an hour. Whether `getAppStandbyBucket()` can be read by Rafiq without special access is **[Unverified]**.

**Policy.**

| Class | Mechanism | If delivered late | If it cannot be delivered |
| --- | --- | --- | --- |
| P1 user-created or edited | Exact-while-idle alarm when the exact-alarm access decision (B22) allows it; otherwise inexact with a visible banner that says so | Shown with its original time; never dropped silently within its own occasion window | Logged as "not delivered" and listed on the Today screen |
| P2 prayer-anchored | Same as P1 | Shown if still inside the occasion window (until the next prayer starts); otherwise dropped and logged | Logged |
| P3 time-anchored occasions | Inexact window is acceptable | Shown if inside the occasion window; otherwise dropped and logged | Logged |
| P4 contextual | Inexact, only while the context is still true | Dropped if the context ended | Logged |
| P5 suggested or general | Inexact | Dropped | Logged |

**Thresholds are measured, not guessed.** The "occasion window" of each schedule is user-visible data (a default per occasion type, editable); the lateness after which a reminder is dropped is set per class from Phase 2 measurements on your phones (test T13) and may differ by class. No number is fixed in this plan.

**Honest limits.** No permission choice guarantees delivery of every alarm: force-stop clears alarms until the next launch, phone-maker task killers can stop apps, Restricted standby limits alarms, and some phones deny exact alarms after a restore. The app says this in its reminder-reliability guide, which also mentions that keeping a Rafiq widget on the home screen can help (per the audit's list of exemptions, to be confirmed).

**Owner diagnostics (Phase 2, owner build only).** A diagnostic screen shows: the current standby bucket if readable, whether exact-alarm access is granted, the number of reminders scheduled, fired on time, fired late (with the lateness) and not delivered over the last 14 days, and the last boot re-arm time. It sends nothing off the device.

**Decision B22 (needed before Phase 2): which exact-alarm permission.** Options and effects:

| Option | How it works | Effect on GitHub distribution | Effect on a future Google Play listing |
| --- | --- | --- | --- |
| A. USE_EXACT_ALARM | Granted automatically at install on Android 13 and later; the user cannot decline it | Simplest; no permission screen; recommended by the audit for the GitHub build | Google Play restricts it to apps whose core function is alarms or calendars; whether a dhikr reminder app qualifies is **[Unverified]** and may force a change |
| B. SCHEDULE_EXACT_ALARM | A special access the user grants and can revoke; not granted by default on new installs targeting Android 13 and later; may be denied after a restore on Android 14 | Needs an explanation screen, a settings link and a fallback path | Allowed in more cases but with the same user step |
| C. Inexact only | No permission | P1 and P2 may be late by up to about an hour on Android 12 and later | No policy issue |

Neither A nor B changes the limits listed under "Honest limits". Recommendation: A for the GitHub build, with the P1 and P2 fallback banner kept for the case it is unavailable, and a fresh decision before any Play listing.

### 19.2 Behavior after restore, consent withdrawal and app open (MN-6, MN-7, MN-8)
- **Restore on a new device** (from Rafiq's own encrypted export, 22.13): consent is asked again, the exact-alarm access is requested again where it applies, geofences are registered again, alarms are re-armed, and a new anonymous identity is created (21.12).
- **Consent withdrawal:** the outbox is emptied, running or queued jobs are cancelled, and the server rows are deleted (13.4).
- **App open:** pending outbox items are also sent when the app is opened in the foreground, not only by the daily job.
- **Ignored notification (definition):** a notification that was delivered to the status bar, was logged, and received no tap, dismissal action or other interaction before its occasion window ended. Days when the app recorded the user as absent (phone off, travel declared, quiet-hours override) are excluded from the count.


**Learning from ignored notifications.** An ignored notification (defined in 19.2) is weak evidence: it counts as a quarter of an explicit rejection, because the user may simply have been busy. A reduction is proposed only after at least 5 ignores in the same slot across at least 3 weeks, and the proposal says so in plain words. An explicit "do not show this again" is acted on at once.

**Time-zone, date and daylight changes.** Schedules store local wall-clock times. On a time-zone or clock change the engine recomputes. A time that does not exist on a daylight-saving day moves to the next valid minute; a repeated hour fires once.

**Reboot recovery.** A boot receiver re-arms the next alarm. A missed occurrence during the time the phone was off follows the delay rule above.

**Android background and battery behavior.** Alarm type follows the Reminder Reliability Policy (19.1) and the exact-alarm decision B22. Phone makers' battery management (Huawei's included) and App Standby buckets can delay or kill alarms, so the app detects missed reminders, offers in-app guidance for the phone's battery settings, and lists the limitation honestly. This cannot be fully solved in software and is verified only on real phones **[Known limitation]**.

**Tests.** Overlapping reminders merge as specified; the daily and hourly limits hold; quiet hours suppress and catch up correctly; snooze limits; duplicate prevention across merged items; reboot re-arming; time-zone and daylight-saving cases; delayed-notification dropping; manual override beating rules and AI changes; Level 3 changes never exceeding limits. Real-phone checks cover delivery after restart and under battery saving.

## 20. Future local server (not used now)

**Status [Confirmed]: the home or local server is a future possibility only. No phase in this plan uses it or depends on it, and the backend is hosted as described in section 21.** The assessment below is kept for when the you decide to move.

**Verdict: usable for a hobby or closed-beta backend after fixes, not yet suitable as the only copy of anyone's data.** The workload is light (a small AI relay service and, if accounts and sync are added later, PostgreSQL need roughly 1 to 2 GB of RAM at beta scale); the risks are reliability, power and network. The hardware notes below come from my own knowledge of these parts and need physical checking.

| Item | Known | Concern | Action |
|---|---|---|---|
| Motherboard GA-MA790XT-UD4P | Socket AM3 board | As far as I know it takes DDR3, not DDR2, so the DDR2 modules cannot be used in it | Check the board's printed model and RAM slots |
| RAM | 2 GB and 1 GB DDR2 | Mismatch with the board; 3 GB total is also thin | Buy or find 4 GB DDR3 (used) |
| CPU | Athlon II, model unknown | Fine for this load; older chips draw more power at idle | Identify the exact model |
| GPUs | Radeon HD 5670, GT 730 | The board has no onboard video, so one card is needed; a second only wastes power | Keep the lower-power card, remove the other |
| Storage | Not stated | A mechanical disk is slow and fails; SQLite and PostgreSQL both benefit from an SSD | Use a small SSD plus a separate backup disk |
| Power supply, case, cooling | Unverified | A 24/7 machine needs a healthy PSU and clean fans | Inspect, clean, replace thermal paste |
| Power cuts | Unknown | Sudden shutdowns can corrupt a database | Add a small UPS if outages are frequent |
| Network | Unknown | Many home ISPs use CGNAT, which blocks inbound connections | Test whether the router has a public IP |

**Remote access without a public IP:** an outbound tunnel (Cloudflare Tunnel is free, but a stable address needs a domain, which costs money; Tailscale is free for personal use but is for private access, not public users). A domain is therefore a possible small expense that needs your decision.

**Operational minimums before real users:** automatic OS updates, a firewall allowing only the tunnel, daily encrypted database dumps copied to a second location, and a written restore procedure tested once. A machine without these should hold only test data.

## 21. Backend: Supabase, data placement, scheduling and migration

**Objective [Confirmed].** A backend with no mandatory recurring cost, no hidden paid requirement, no dependency of core features on it, and an exit path to the home server later. This section replaces v0.3.3's Render and Go section (conflict C1). Section 20 (future local server) is unchanged.

### 21.1 Verdict on Supabase [Recommended]
**Adopt Supabase's free plan for the backend, with the phone as the source of truth.** I evaluated it against the requirement rather than assuming it is better because you suggested it. It is better than Render for this project on two concrete points and worse on one:
- **Better: it removes the hardest free-tier gap.** v0.3.3 avoided a database because free Postgres on Render expires after 30 days and has no backups. Supabase's free plan includes a Postgres database that does not expire, plus Edge Functions, scheduled database jobs and secrets in one place. That gives the AI queue (11.8) a real home and removes the "memory counters reset on restart" limitation.
- **Better: it removes the cold-start sleep of the relay.** Edge Functions start per request; there is no 15-minute sleep and no one-minute spin-up.
- **Inactivity pause:** a free project is paused after a week without activity; you already run a Supabase project with Cron, so this is not treated as an obstacle (21.9). The phone stays the source of truth regardless.
- **Neutral to slightly worse: lock-in and a second language.** Edge Functions run TypeScript on Deno. The logic is small and written as plain TypeScript functions plus SQL migrations, so it ports; see 21.10.

### 21.2 Verified free-plan limits
Retrieved from Supabase's pricing page and Edge Functions limits page on 2026-12-08 **[Verified]**:

| Item | Free plan | Meaning for Rafiq |
| --- | --- | --- |
| Database size | 500 MB per project | Enough for coarse summaries: about 1,500 installs at roughly 330 KB each (estimate, see 21.11) |
| Egress | 5 GB, plus 5 GB cached | Summaries are a few KB; not a constraint |
| File storage | 1 GB | Not used. Content packages and audio stay on GitHub (21.10) |
| Edge Function invocations | 500,000 per month | About 25,000 installs at roughly 20 calls each per month (estimate) |
| Monthly active users | 50,000 | Anonymous installs presumably count; not a constraint at this scale **[Assumption]** |
| Edge Function wall-clock and CPU | 150 seconds and 2 seconds of CPU per worker; waiting on Groq does not count as CPU | Fits a call to Groq plus validation |
| Edge Function memory and size | 256 MB; 20 MB bundled locally | Fits |
| Functions per project | 100 | Fits (this plan needs about 6) |
| Inactivity | Paused after 1 week of inactivity | Noted only; see 21.9 |
| Backups | Not included on the free plan | Rafiq does not rely on server data; see 21.6 |
| Projects | 2 active | Fits |
| Next plan | Pro from $25 per month | Cost after leaving the free tier (section 29) |

Other details I know but did not re-check this revision, so they are **[Assumption]**: pg_cron and pg_net are available on the free plan; Vault exists; Edge Function secrets are set from the command line or dashboard; anonymous sign-ins are a supported Auth feature; a paused project can be restored from the dashboard for a limited period and its data is downloadable afterwards (check the exact period in Phase 0, because it decides how long a paused project is safe).

### 21.3 Alternatives considered
| Option | Free? | Verdict |
| --- | --- | --- |
| **Supabase free** | Yes, verified above | **Chosen** |
| Render free plus Go relay (v0.3.3) | Yes, verified earlier | Fallback. Works, but has no durable database and sleeps; kept as a documented alternative adapter only |
| Cloudflare Workers with D1 | Reported to have a free tier **[Unverified here]** | Plausible, no pause risk reported; would mean a new platform and a different database. Revisit if Supabase's pause risk bites |
| Firebase | Cloud Functions generally need a paid billing plan **[Assumption]** | Excluded by the zero-budget rule unless confirmed otherwise |
| Oracle Cloud Always Free | Reported free, capacity difficult **[Unverified]** | Possible later host for the portable Docker image |
| Home server | Hardware owned | Future only (section 20) |
| No backend, phone calls Groq directly | Cheapest | **Rejected**: the Groq key would live in the APK, which you forbade |

### 21.4 Backend components and the Groq key [Recommended; updated in v0.3.6]
**Edge Functions (TypeScript).** Small, single-purpose functions. Their business logic lives in plain modules with no Supabase-specific code, so the same logic can run on any Deno or Node host.

| Function | Job |
| --- | --- |
| `register` (or the Auth endpoint called directly) | Creates the anonymous identity (21.12); no email, no phone, no device identifier. Rate-limited by Supabase and, once enabled, protected by a CAPTCHA token |
| `redeem-invite` | Checks an invite code against its stored hash, counts attempts, and marks the identity as allowed to submit jobs; never required for any non-AI feature |
| `ai-submit` | Validates the JWT, the invite status, the consent flag, the per-kind size limit (15) and the digest schema (including that no forbidden field is present); applies the unique key (install, kind, period), coalesces queued dailies, stores a queued job |
| `ai-worker` | Called only by the database job (authenticated with the secret key, `verify_jwt` off and `auth: 'secret'` **[from the audit; confirm in 6a]**), which **replies immediately** and does the work after the reply; the result is read from the table, never from the HTTP response, because the pg_net timeout is unverified (RT-6); builds the prompt from the digest, calls the AiProvider, validates the answer schema, writes the result |
| `ai-result` | Returns finished jobs to their owner and records the receipt confirmation, after which the result and the digest payload are deleted |
| `consent-withdraw` and `delete-my-data` | Delete every row of the install; idempotent |
| `config` | Returns settings the app may read (daily mode: `daily` or `off`; prompt and schema versions; kill switch). The limits and budgets that govern the queue are read from `ai_config` on the server (21.7) |

**Key secrecy.** The Groq key exists only as an Edge Function secret, readable only by `ai-worker`; never in the APK, the repository or the database, never logged, never returned. The backend address and the anonymous public key are public values; rotating the secret needs no app update.

**Authentication.** Anonymous Auth gives each install a signed JWT that every user-facing function verifies. The token identifies an install, not a person, and **the user id is not included in the prompt sent to Groq**; the worker maps the job back to the install itself. Section 21.12 holds the full identity decision.

**Abuse limits and provider limits.** Duplicate and abuse guards (one daily and one weekly job per period, one manual refresh a day by default) and the token and request budgets are counters in Postgres whose values come from `ai_config` and an optional per-install `policy`; they are configuration, not a quota, and are replaced by the real provider limits once verified (V1). A kill switch in `config` stops all AI calls.

**Where analysis happens.** Interpretation of the digest happens at Groq, called by `ai-worker`. The server authenticates, schema-checks (the schema forbids coordinates, names and free text), queues, builds the prompt, validates the answer and holds it until delivered. The phone does collection, anonymization, the new-data gate, the evidence guard and application (14.2).

### 21.5 What is stored where [updated in v0.3.6]
| Data | Phone (Room) | Supabase | Groq |
| --- | --- | --- | --- |
| Religious content, audio files | content.db, files | Never | Never (only content keys and reviewed tags, no text) |
| Schedules, settings, tasbeeh, local place names | Yes (source of truth) | No | No |
| Place records: centroid, radius, counters; candidate grid counters | Yes (17.1) | **Never** | **Never** |
| Raw location samples | Deleted after processing | Never | Never |
| Raw events, usage and charging samples, steps | Yes, 90 days then folded | Never | No |
| Mood answers | 90 days, then the date-free histogram | Only inside a digest, under the AI analysis consent | Prompt only |
| Long-term histograms, counters, inference records, findings | Yes (class A2, 13.1) | Only as part of a digest | Prompt only |
| Observation digest (anonymized, rounded) | Built on demand; last copy kept for the preview | Queued; payload removed when the job finishes, at most 7 days | Prompt only; retention per Groq's terms |
| Analysis results | Applied and stored by the phone | Until receipt is confirmed, at most 30 days | Not stored by us |
| Consent records | Yes | Current flag only | No |
| Anonymous identity (UUID), quotas | Session kept in protected storage on the device (21.12) | An `auth.users` row, counters, invite status | No |
| Account and sync data | Optional later (Phase 10) | Optional later | No |

**No unnecessary duplication.** The only data in both places is the digest and its result, in transit. The server holds no history and no profile; the phone holds everything long-term. Learning data is never stored in provider memory.

### 21.6 Offline behavior, sync and conflict avoidance [updated in v0.3.6]
- **Offline-first.** Reminders, tasbeeh, content, prayer times, collection of signals, location processing, local histograms, the new-data gate, cached content ordering and the fallback habit suggestions work with no connection and no server. If the backend is unreachable or over quota, only new Groq analyses wait.
- **One-way flow.** Digests go phone to server to Groq; results come back read-only. The phone never edits server rows and the server never edits phone data, so there is nothing to merge in the MVP.
- **Idempotency.** The unique key (install, kind, period) makes a resubmission return the existing job; deletion requests and receipt confirmations are idempotent.
- **Retries.** Unsent digests, receipt confirmations and deletion requests sit in a small local outbox sent by the daily platform job. A stale queued digest is replaced by a fresh one rather than sent.
- **Optional account sync, later (Phase 10).** Single writer per data type with version numbers; learning data rebuilt per device rather than merged.
- **Backup.** The free plan has no automatic backups, so the server is never the only copy of anything. The user's backup is the encrypted export (section 22).

### 21.7 Tables (server) [updated in v0.3.6]
All tables sit in the `private` schema with grants revoked from `anon` and `authenticated` and row-level security enabled with no client policies, so only Edge Functions using the secret key reach them (15). Names are provisional:

| Table | Columns (summary) | Retention (section 13.4) |
| --- | --- | --- |
| install | id (equal to the anonymous user id), created, consent flags (versions), invite status, last_seen, policy (optional per-install overrides of caps and limits; empty by default) | While the install exists; removed on a deletion request, or with its `auth.users` row by the cleanup job after 90 days without activity (or after the short grace period if it never created a job) |
| invite_code | hash of the code, label, uses allowed, uses so far, expires, revoked | Until expiry or revocation |
| analysis_job | id, install id, kind (onboarding, daily, weekly), period key (unique with install and kind), status, priority, attempts, schema and prompt versions, digest payload, provider, model, result payload, failure reason, token estimate, received-at, timestamps | Payload removed at completion or after 7 days; result removed on confirmed receipt or after 30 days; metadata 30 days |
| usage_counter | scope (install or global), day, tokens, calls | 90 days |
| ai_config | Key and value settings: model name, tokens and requests per minute and per day, **the global daily budget and its automatic kill-switch state**, **the maximum body size per job kind (derived from the schema, 15)**, token estimate per job kind, retry and backoff parameters, caps, prompt and schema versions. Placeholders until the account limits are read (V1) | Kept; holds no user data |

### 21.8 Scheduling: Supabase Cron, cron-job.org and local notifications [updated in v0.3.6]
**Notifications stay local [Confirmed].** Reminders are scheduled on the phone with AlarmManager (alarm type by priority class, section 19.1), rescheduled after reboot and time-zone change. No server, queue, cron or push message is in the notification path.

**Supabase Cron is kept for scheduled backend tasks [Confirmed by your existing use of it].** It runs, inside the database: (1) every minute, the **queue gate**: pick queued jobs by priority (onboarding, weekly, daily) and round-robin across installs, release those whose estimated tokens fit the current minute's budget, and invoke `ai-worker` for each through pg_net; (2) daily, the cleanup of expired payloads, results and counters (13.4) and of old `cron.job_run_details` rows, inactive installs and orphan anonymous identities (15). The database job that calls `ai-worker` through pg_net reads the secret key from Vault, not from a plain table. pg_cron runs at most 8 jobs at once and each for at most about 10 minutes **[from the audit; confirm in 6a]**, which the per-minute gate respects. It adds no external service. Calling Groq directly from `ai-submit` would have no queue and would exceed Groq's per-minute limit when installs submit together.

**cron-job.org is not used,** because Supabase Cron covers every scheduled backend task.

### 21.9 Inactivity and the free plan [simplified in v0.3.5; unchanged]
Supabase pauses idle free projects after a week **[Verified, 2026-12-08]**. You already run a Supabase project with Cron and report that it works, so this is not a planning obstacle and the architecture does not change for it. Two facts remain as design rules: no feature in any phase may require the backend to be awake (the app already satisfies this), and the free plan allows two active projects **[Verified, 2026-12-08]**, so whether Rafiq becomes your second project or a separate schema in an existing one is an administrative choice at the start of Phase 6 (B14).

### 21.10 Portability and migration [Confirmed requirement, Recommended mechanics]
1. **Portable core.** Prompt building, validators, the AiProvider and quota logic are plain TypeScript with no Supabase imports. A thin Supabase adapter exposes them as Edge Functions; a second adapter could expose them as a Docker container with an ordinary HTTP server.
2. **Replaceable identity and data.** Identity (IdentityProvider) and database access sit behind small interfaces; Postgres tables and SQL migrations are standard. Supabase's database is ordinary Postgres, so moving it means a dump and restore.
3. **Address in settings.** The app reads the backend address from a setting, so changing the server needs no new APK (as in v0.3.3).
4. **Versioned API paths (/v1)** keep old builds working during a move.
5. **Static assets stay on GitHub.** Content packages (which carry the audio catalog) and update manifests are static files on GitHub Releases, so they never pause with Supabase and never count against its limits.
6. **Exit rehearsal.** In Phase 6, before relying on it, I will document and rehearse the move to a Docker adapter on a laptop. Moving to the home server later is then a configuration change.
7. **Language.** The backend language is now TypeScript, because Edge Functions run it (replaces Go, conflict C1). The contract is JSON Schemas shared with the app, so a language change stays cheap.

### 21.11 Capacity and cost estimates [estimates, not measurements; updated in v0.3.6]
- **Storage.** A digest's size depends on its kind and is bounded by the schema-derived limit (15), with no fixed figure in this plan; the typical size is a few KB, to be measured (T8). It is removed when its job finishes; results are removed after delivery. An install holds almost nothing at rest, so 500 MB is not the constraint.
- **Invocations.** A daily network session and a few Edge Function calls per job come to tens of calls per install per month, so 500,000 calls covers thousands of installs.
- **The Groq limit is an unverified estimate, not a design limit:** on placeholder limits (11.8.5), one install that has data every day and runs both analyses uses roughly 24,000 tokens a week, about 1.7 percent of the placeholder weekly quota, and the placeholder quota would serve roughly 58 such installs. The real limits are read in V1 and the queue absorbs whatever they are; scale is a later decision (B13, B21).
- **After the free tiers,** see section 29.

### 21.12 Passwordless anonymous identity [Confirmed decision S18; mechanics Recommended]

This section records your additional decision. It is a design clarification of the identity already used by the backend (21.4); it changes no architecture and no phase order.

**Decision.** Supabase Anonymous Authentication is the default user identity.
1. **No account is needed.** The user can use everything immediately, with no email, password, Google sign-in or registration screen, and onboarding is never interrupted by an account prompt. Account creation is never mandatory.
2. **Automatic creation [Confirmed, S24; B25 closed].** From the first launch the app creates the anonymous Supabase user in the background **at the first opportunity when the phone has internet**, and ties every user-specific server record to its UUID. Creation is never a step the user sees, and it **never blocks use of the app offline**: with no connection every feature works, and the attempt is simply repeated (at app start and in the daily network job) until it succeeds.
3. **Persistence.** The session (access token and refresh token) is kept on the device and survives restarts and reboots. The storage mechanism is **[Recommended, not verified]**: protected app-private storage backed by the Android Keystore, excluded from platform backups (the manifest already disables backup, 15). Whether the chosen Supabase Kotlin client persists and refreshes the session as needed is checked in Phase 6a (RT-8).
4. **No hardware identifiers.** No MAC address, IMEI, serial number, advertising ID or any other hardware or advertising identifier is read, used as identity, used for recovery or sent anywhere. A test in the permissions review (15) checks that none is requested.
5. **Loss on uninstall or cleared data, stated plainly.** Uninstalling the app or clearing its data **can permanently lose the anonymous account**, because the session is the only key to it. The user guide and the privacy screen say so in plain words. **What is lost is small by design:** the server keeps no history and no profile (R5), so only queued jobs, counters and the invite status disappear; the schedules, tasbeeh, places, learned patterns and settings live on the phone and are protected by the encrypted export (22), not by the identity. After a reinstall or a restore on a new device the app creates a **new** anonymous user; the old row is removed by the cleanup job after 90 days without activity. **The anonymous user never restores local data**; while there is no cloud sync, recovery depends only on the encrypted backup file (22.13).
6. **Optional account linking, later (Phase 10).** An email or Google identity may be offered as a recovery option; it is never required and never pushed during onboarding. Linking must keep the existing anonymous UUID and its data. **[Verified from Supabase documentation, 2026-12-10]:** linking needs "Manual linking" enabled in the project; an email is added with `updateUser` (the address must be verified before a password can be added) and Google with `linkIdentity`; the user keeps the same id and data; the session must be refreshed afterwards because the old token still says `is_anonymous: true`. **Limit that must be designed for:** if the email already belongs to another account, `updateUser` fails; the app would then have to sign in to that account and the anonymous UUID is **not** preserved automatically. **Phase 10 requirements for this case (B26 resolved):**
    1. Linking starts only from the user's own action ("Link an email"); it is never suggested during onboarding.
    2. **New email:** `updateUser`, verification mail, session refresh; the UUID, the server rows and all local data stay as they were.
    3. **Email already belongs to an account:** the app never signs in silently and never switches identity on its own. It explains in one calm sentence that this address already has a Rafiq account and offers three choices: stay anonymous (nothing changes), use another email, or sign in to the existing account on this phone.
    4. **Signing in to the existing account** requires a confirmation screen that says plainly: this phone will use that account's identity from now on; the current anonymous identity and its queued jobs and counters will be discarded and cannot be recovered; **your data on this phone is not touched**. Before the switch the app offers, but does not force, an encrypted backup as a safety copy.
    5. **Local data guarantee.** `user.db` and the settings are never opened for replacement, merged, reset or deleted by an identity change. The local database holds no foreign key to the account UUID (a stored server id, if any, is a replaceable label), which is a Phase 0 schema rule and is tested in Phase 10. Consent state stays as it is.
    6. **The existing account's other phone.** Data on another phone stays on that phone. Moving data between phones is done only by the backup file (22.13) with its own replace confirmation; Phase 10 does not merge two local data sets automatically.
    7. **Server side.** The abandoned anonymous user is removed by the cleanup job; an in-flight analysis for it is lost and the outbox resubmits under the new identity, so at most one duplicate daily job can result, which the unique key and the queue tolerate.
    8. **Tests (Phase 10; not run):** link a new email; link an existing email and choose each of the three options; interrupt the switch; verify local data is byte-identical before and after; verify refresh after linking; verify Manual linking is enabled in the project.

**Security review of anonymous sign-in (checked against Supabase documentation, 2026-12-10).**

| Topic | Finding | Consequence in this plan |
| --- | --- | --- |
| Database role | An anonymous user uses the Postgres role `authenticated`, with the claim `is_anonymous: true`, so any policy written for signed-in users also applies to anonymous users | No table is granted or exposed to `authenticated`; all access goes through Edge Functions (15). If a policy is ever added, it is paired with a restrictive policy that requires `is_anonymous` to be false where a permanent user is needed, preferably through a `security definer` function in a private schema so that stale tokens after linking are not trusted |
| Abuse and rate limit | Anonymous sign-ins are limited per IP (30 per hour by default, adjustable); abuse can inflate the database; carrier-grade NAT may make many users share one address; Supabase recommends an invisible CAPTCHA | The limit is raised or kept after measurement on the real project; an invite code for closed testing; global budget and kill switch; CAPTCHA before public distribution (B23). Whether the CAPTCHA works from a native Android client is **[Unverified, RT-9]** |
| Cleanup | Supabase does not delete anonymous users automatically | The daily cleanup job (15) removes orphan and inactive identities, tied to the 90-day rule |
| Cost counting | Whether anonymous users count toward the monthly-active-user limit was not found in the pages read | **[Unverified]**, checked in V3 |
| Reinstall | Each reinstall is a new identity | Orphan rows are cleaned up; no per-device quota can rely on the identity alone |
| Privacy | Creating the identity sends the device's IP address to Supabase and nothing else | This is the only network exchange that can happen before the user switches AI analysis on; it carries no user data and no hardware identifier. Creating it at the first online opportunity, not at the first AI opt-in, is your decision (S24) |

## 22. Release and update distribution through GitHub

This is the complete release and update design. Rafiq is distributed as signed APKs on GitHub Releases and updated inside the app, always with the user's confirmation.

**22.1 Identity and signing**

- **Stable applicationId [Confirmed requirement, value [Open, collected when Phase 0 begins, not asked now]].** One permanent application ID, chosen once and never changed. Debug builds use a suffix so they never clash with release builds.
- **One signing key [Confirmed].** Every release is signed with the same key. It is generated on your computer, never stored in the repository or in CI, and protected by a strong passphrase kept in a password manager.
- **Key backup [Recommended].** At least two encrypted copies in different physical places, and the backup is tested once by signing a test APK from it. Losing the key means installed users cannot update without uninstalling, and Android's developer-verification FAQ says a lost key means the app cannot be registered [Verified, section 22.10].
- **Releases are signed on your computer [Recommended].** CI builds and tests; it holds no signing key.

**22.2 Versioning**

- versionName follows major.minor.patch. versionCode is an integer that only increases; I recommend deriving it from the version (for example major times 10,000 plus minor times 100 plus patch) so it cannot go backwards by mistake.
- Android refuses to install an APK with a lower versionCode over a higher one, so a bad release is never withdrawn by downgrading (see 22.8).

**22.3 What a release contains [Recommended]**

- The APK named rafiq-VERSION.apk (one universal APK, to keep the update logic simple).
- release-manifest.json: applicationId, versionName, versionCode, minSdk, file size, the APK's SHA-256, the signing certificate's SHA-256, whether the release is withdrawn, and release notes in Arabic and English.
- A plain-text SHA-256 file for people who check by hand.
- The tag is vVERSION. Pre-releases are marked as GitHub pre-releases and are ignored by the app's default check.

**22.4 How the app checks for updates**

- The check is opt-in, runs at most once a day and on a manual tap, and sends no identifier or user data. GitHub sees only the phone's IP address as with any web request.
- The app reads the repository's latest-release data from GitHub's public API **[Risk from the audit (MN-3, RT-7): GitHub's unauthenticated REST API allows only about 60 requests an hour per IP address, which people sharing one address (a household or a mobile carrier) could exhaust; the check therefore runs at most once a day, sends conditional requests, backs off on a 403 or 429, and a static manifest file published with the release is the fallback. Not yet tested.]**. This needs the repository's releases to be public, so repository visibility is a decision for Phase 4 [Open]. No token is ever placed in the APK.
- It reads the tag, the release notes and the asset list, finds the manifest and the APK by exact name pattern, and compares the manifest's versionCode with the installed one.
- It shows the new version number and the notes in the user's language, then asks whether to download.

**22.5 Not downloading the wrong build**

The app downloads nothing unless all of these hold: a manifest and an APK with the expected names exist; the manifest's applicationId is Rafiq's; its versionCode is higher than the installed one; its minSdk is not above the phone's Android version; the release is not a draft, pre-release or marked withdrawn; and the download address is HTTPS on a GitHub-owned host [Assumption: verify which hosts GitHub's asset downloads redirect to].

**22.6 Verification before installing**

1. Download into the app's private storage with Rafiq's own resumable downloader (section 10), over HTTPS, after a free-space check, with a metered-network warning.
2. Check the file size and SHA-256 against the manifest. A checksum from the same release page proves the file arrived intact, not who made it, so it is never treated as proof of authenticity.
3. Read the APK's package name, versionCode and signing certificate with the platform's package-archive reader. The signing certificate's SHA-256 must equal the fingerprint built into the app. The fingerprint is public, so storing it is safe.
4. Only then hand the file to the installer. Android itself also refuses an update signed with a different key; Rafiq's check fails earlier with a clearer message and also catches an APK of another package.

**22.7 Installing**

- The app uses the platform's PackageInstaller session API. The system shows its own confirmation dialog; the user confirms every install. There are no silent updates [Confirmed].
- The first time, the user must allow Rafiq to install unknown apps (a per-app setting on Android 8 and later). Rafiq explains why in the user's language, opens the system settings screen for that permission and continues when the user returns. The permission is requested only when the user chooses to install an update (section 14).
- The downloaded file is deleted after success or failure.

**22.8 Data, migrations, compatibility, failure and rollback**

- **Data survives [Confirmed].** Same applicationId and same key means an in-place update that keeps the app's data. user.db is migrated by Room migrations that are tested from every released version (section 25). content.db is read-only and is replaced by the version shipped in the new APK. Settings use versioned keys.
- **Pre-migration safety copy [Recommended].** Before running a migration the app copies user.db aside and keeps the copy until the next successful launch.
- **If the update fails to install.** The installed version stays as it was, because Android installs atomically. The app shows a plain reason category (not enough space, rejected, cancelled, conflicting signature), deletes the download, and offers retry or the release page for a manual download. A signature or package mismatch shows a security warning, does not offer retry, and points to the official releases page.
- **If the migration or the new version misbehaves.** The app does not crash-loop: it starts a recovery screen that can restore the safety copy or an exported backup. Prompting an encrypted export before each update is recommended.
- **Rollback [Recommended].** Because Android blocks downgrades, a bad release is fixed by rolling forward: publish a new release with a higher versionCode that carries the old behavior, and mark the bad release as withdrawn in its manifest so the app stops offering it. Uninstalling to downgrade wipes data unless a backup exists.
- **Compatibility.** Devices below minSdk never see the download button, only a note that this version needs a newer Android. A release that raises minSdk says so in its notes before users hit it.

**22.9 Tests required [Recommended]**

| Test | Expected |
|---|---|
| Install the previous release with seeded data, then update to the new one | Data intact, migrations succeed; repeated from every released version |
| APK signed with a different key | Rafiq's verifier rejects it; installing it over Rafiq is refused by Android |
| Invalid APKs: truncated, wrong package, lower versionCode, wrong checksum, wrong asset name | Each rejected before the installer, with the right message |
| Interrupted download, no network, low storage | Resume or clean failure; no corrupt file left behind |
| Unknown-app permission denied | The flow ends politely and nothing is installed |
| Manifest marked withdrawn | The release is not offered |

Verifier logic runs as unit tests in CI; install-over-install runs on an emulator with scripted installs.

**22.10 Android developer verification [Open, must be confirmed before public distribution]**

I read Android's developer-verification FAQ (last updated 2026-12-03, seen 2026-12-06) and the audit (RC-11, MN-2) restates it as follows, **[to be re-confirmed at the Android Developer Console before any public build]**: enforcement began on 2026-09-30 in the stores of Brazil, Indonesia, Singapore and Thailand and a global rollout is planned for 2027; a **limited-distribution registration allows up to 50 devices, needs no government ID and no fee** (the earlier figure of 20 is superseded); a full registration is the route for wider distribution and its fee and ID requirement, and the rule for installing an unregistered app through ADB, are **not verified**; registering needs the package name and signing key; registration is done in the Android Developer Console. It applies to certified devices on Android 8 and later. For the personal build and a closed beta of up to 50 devices the limited registration appears sufficient, which is why B8 is only needed before public distribution.

What I have not verified: how these rules apply to APKs installed from GitHub on a given date, which registration type suits Rafiq, and whether a free limited registration is enough for your testers. Do not rely on any of this. Confirm it before anyone outside your own devices installs a build. The stable applicationId and the single signing key in this plan are what registration would need either way.

**22.11 Tester guide [Recommended; written into docs/DEPLOYMENT.md in Phase 4]**

- Open the GitHub Releases page and download the APK and its SHA-256 file; compare the checksum.
- Allow installing unknown apps for the app that opened the file (or for Rafiq), install, and open Rafiq.
- Optionally verify the signing certificate fingerprint printed in the release notes with Android's apksigner tool.
- Export an encrypted backup before each update.
- Update from inside Rafiq: check for updates, read the notes, confirm, confirm the system dialog.
- Report problems with the app version, Android version and phone model; never attach backups containing personal data.
- Play Protect or the phone maker may show warnings for apps installed outside a store [Assumption].

**22.12 Religious content updates [Recommended, new in v0.3.3]**

Content can be updated without installing a new APK, and a content update can never touch personal data.

- **Package.** A content package is a content.db file plus a manifest: contentVersion, schemaVersion, minimum app version, SHA-256 of the file, a list of withdrawn unit and classification keys with reason codes and optional replacements, and release notes in Arabic and English. Packages are published as GitHub release assets, checked together with the app update check (section 22.4).
- **Baseline.** Each APK carries a baseline package. On first start or after an app update, if the bundled contentVersion is newer than the installed one it is installed; otherwise the newer downloaded package is kept.
- **Authenticity.** The package manifest and file hash are signed with a content-signing key that is separate from the APK signing key and stored offline. The app contains the public key and verifies the signature before using a package. I recommend ECDSA with a P-256 key because it is widely available on the Android versions in scope **[Assumption: confirm availability on Android 8 when building]**. A checksum alone is never treated as proof.
- **Compatibility checks.** The package is offered only if its schemaVersion is one the app supports and the app version is at least the minimum. A package needing a newer app shows "update the app first" and is not installed.
- **Safe replacement.** Download to a staging file (resumable, section 10 downloader). Verify size, SHA-256 and signature. Open it read-only, run an integrity check and read content_meta. Only then place it in the inactive slot, close content.db, switch the active slot pointer as the last step, and reopen. The previous slot is kept for one more version.
- **Interrupted or invalid downloads.** Partial files live only in staging and never touch the active slot. An invalid, unsigned, mismatched or corrupt package is deleted, the current content stays active, and the user sees at most a quiet note.
- **Failure recovery.** If the new package fails to open at startup, the app switches back to the previous slot automatically and records the failure.
- **Withdrawn or corrected content.** After a swap the app compares every stable key in user data with the new package and writes content_ref_status. A withdrawn unit is hidden and skipped by reminders and widgets at once; if a replacement exists the reference moves to it and the user is told quietly in a content-updates log. Corrected text simply replaces the old text because content is read-only reference data. **Cached AI orderings and any other stored list of content keys are re-checked against `content_ref_status` every time they are shown, not only when the package is swapped, so a withdrawn or disputed item cannot reappear from a stored ranking (9, 11.8.6; RC-4, OI-6).** **Update and withdrawal of the religious-content base (v0.3.8 investigation):** every text unit keeps its source, edition, licence and review state; a withdrawn source (for example a licence that is revoked, or a translation whose publisher asks for removal) is removed by a content package that lists the withdrawn keys, and the unit stays hidden in the app until replaced; Tanzil's check-for-updates page and each other source's change notices are reviewed at each content release; none of this has been exercised yet.
- **Separation of data.** An app update replaces the APK only. Content slots live in the app's private files and survive app updates. A content update replaces a slot only. user.db is untouched by both.
- **Tests.** Update from each older content version; interrupted download then resume; truncated, tampered and wrong-key packages rejected; schemaVersion too new rejected; kill the app between each step of the swap and confirm one valid slot is always active; withdrawn unit referenced by a schedule is skipped and logged; user.db byte-identical before and after a content update except the two content tables; app update then content update and the reverse order.

**22.13 Backup, restore and moving to a new phone [Recommended mechanics; clarified in v0.3.9; Phase 4]**

Because there is no cloud sync (Phase 10 is optional and later), **the encrypted backup file is the only way to bring the user's own data to a reinstall or to another phone.** Nothing is restored automatically by any account.

**What is in the file.** The contents of `user.db` and the app's settings: schedules, settings and personalization, tasbeeh state and history, manual places, modes, the learned data of classes A1 and A2 and the user's declared structure. **Not in the file:** the content database (it ships with the app and content packages and is reinstalled, and it includes the audio catalog), **no audio file of any kind** (library downloads are re-downloadable, and the user's own imported files are not included in the first version and are imported again after a restore; there is no option to include them), the Supabase session or any token, and the server-side queue. Playlists and the rows that describe downloads and imports are in the file; what happens to their items after a restore is in section 10. Consent records are included only as history; consent is asked again after a restore (below).

**Creating a backup (manual).** Settings, then Backup, then "Create backup file". The user chooses a passphrase and types it twice, with a plain warning that **a forgotten passphrase cannot be recovered by anyone**. The app builds one encrypted file (AES-GCM with a passphrase-derived key, section 15) and opens the system file picker so the user chooses where to save it. **The user chooses the location**: the phone's storage, a USB drive, or a cloud-drive app that appears in the picker; Rafiq itself uploads nothing and needs no storage permission. The screen then shows the date of the last backup and the file's size.

**Automatic or manual.** Manual. The plan has no automatic upload and no background writing to a folder. To make forgetting less likely, the app shows a calm reminder to export before each app update (22.7) and when it has been a long time since the last backup and meaningful data exists; the reminder can be dismissed and turned off. A scheduled automatic copy to a folder the user picks is possible later but is not part of this plan **[Open, B27, optional]**.

**Restoring after a reinstall or on a new phone.**
1. Install Rafiq. The first screen offers, without forcing it, "Restore from a backup file" next to the normal start; it is also under Settings, then Backup.
2. The user picks the file, types the passphrase, and the app checks the header, version and integrity before touching anything. A wrong passphrase or a damaged file fails with a clear sentence and leaves the app exactly as it was.
3. If the app already holds data, restoring **replaces** it only after an explicit confirmation, and a safety copy of the current data is made first (22.8). There is no merging of two data sets in this plan.
4. The restore is applied in one step or not at all; a failure leaves the previous state.
5. After a successful restore: the language and settings return; **consent is asked again**; permissions (notifications, exact alarms where they apply, location) are requested again when needed; alarms are re-armed; geofences are registered again; the content package is checked.

**The anonymous Supabase user does not restore anything.** The anonymous identity (21.12) is not part of the backup and is not a recovery key. After a reinstall or on a new phone the app creates a **new** anonymous user at the first network opportunity; the old one is never reconnected to the data and is removed by the cleanup job. The server holds no history of the user's data (R5), so nothing is lost by this beyond queued jobs and counters. **While there is no cloud sync, getting data back depends on the backup file alone.** If the user has no backup file, a reinstall or a lost phone means starting over; the guide says so before the user needs it.

**Tests (Phase 4; not run):** round trip across versions; wrong passphrase; truncated and corrupted file; restore over existing data with the safety copy; restore interrupted by process death; restore on a clean install on a second device; no identifier or token inside the file; consent and permissions asked again afterwards.

## 23. Development workflow and personal testing

The first goal is personal use, so every phase ends in a build you can install and use daily. **[Confirmed intent, Recommended mechanics]**

- Each phase produces a signed build. From Phase 4 the in-app updater delivers it; before that you install it by hand from a GitHub pre-release or by cable.
- You use the build for several days and report problems as GitHub issues with the template: what you did, what you expected, device, version.
- **Bug-fix gate:** the next phase does not start until every problem that loses data, breaks a reminder, crashes the app or breaks Arabic or English display is fixed. Smaller issues go on a list and are scheduled.
- Phase acceptance is judged on your real use plus the tests in section 25.
- You approve each phase's build before the next begins.

## 24. Device testing and compatibility

There is no weak test phone available now; a Huawei Nova 3i may be available later. I am not assuming a low-end phone exists. **[Confirmed constraints]**

| Device | Use | Limits |
|---|---|---|
| Android emulators (Android 8 and a recent version, small RAM profiles) | Functional tests, layout in both languages and directions, migrations, installs | Frame timing, battery and vendor background killing are not representative |
| Your own phone | Real startup, frame timing, memory and battery baselines; reminder reliability | Its model, Android version and RAM are not known to me yet |
| Huawei Nova 3i (later, if available) | Weak-hardware performance and Huawei's background restrictions | Its exact Android and EMUI version are not verified; I do not assume them |

Until a weak phone exists, performance numbers are relative: each release is compared with the previous one on the same devices, and anything that a weak phone would decide is listed as unverified, not claimed. Reminder reliability on aggressive battery managers is tested manually on whatever real phones are available and documented as known limitations. I did not verify that free cloud device labs are available for this project, so none is planned.

## 25. Testing and quality assurance

Test effort goes where a failure hurts users or data. Nothing is reported as working until it has been built and tested. Features that cannot be verified here, such as phone-maker battery behavior, are listed as known limitations. For every area the table states what must work, how it is tested, what counts as acceptance, and what blocks the next step. "Blocks" means the phase's bug-fix gate (section 23): the item must be fixed before the next phase starts.

| Area | What must work | How it is tested | Acceptance | Blocks if |
| --- | --- | --- | --- | --- |
| Core app and navigation | All four destinations, back behavior, state after process death | Compose UI tests, manual run on your phone | No crash on a scripted tour; state restored | Any crash or data loss |
| Arabic and English, RTL and LTR | Every screen in both languages and both directions, six Arabic plural forms, mixed-direction text, no hard-coded strings | Pseudo-locales, screenshot tests per language, the string check in CI, manual review | Zero hard-coded strings; no clipped or mirrored-wrongly element | Broken layout in either direction |
| Accessibility | Font scaling to 200 percent, TalkBack labels in both languages, 48 dp targets, contrast | Compose accessibility checks and manual TalkBack runs | No unlabeled control; contrast at WCAG AA | Unlabeled primary control |
| Performance | Startup, screen responsiveness, scrolling smoothness, memory, battery, audio playback, reliability | Macrobenchmark and Baseline Profile; each release compared with the previous one on the same devices; 24-hour battery test on a real phone | No unexplained regression against the Phase 0 baselines. APK size is reported for information and is never a criterion | An unexplained regression |
| Device compatibility | Android 8 and a recent version on emulators; your phone; a weak phone only if available (section 24) | Emulator matrix plus the manual device checklist | Checklist passes on each available device; unverified weak-phone items listed | A failure on an available device |
| Religious content: sources and wording | Every unit has an approved Arabic source, reference and licence; wording matches the second source | Content build tool checks in CI plus human review | The tool refuses any unit missing a source, licence or approval | Any unapproved unit in a production build |
| Religious content: translations | Each translation has its own source and approval | Build checks plus language review | Only approved translations ship | A translation without source or approval |
| Religious content: classification | Valid facets and tags; prescribed rows carry evidence; general rows are reviewed; no row conflicts or is disputed | Build checks; fixture-database tests of retrieval by context | Prescribed and general are never confused in the data or the screen; labels match the relation | A prescribed row without evidence |
| Context combination | Several simultaneous contexts produce ordered, deduplicated, capped results with the right labels | Unit tests with scenario fixtures (for example morning plus university plus anxious) | Results match the specified scoring; no duplicate item | Wrong label or duplicate |
| Religious content updates | Update from older packages, interrupted download, tampered or invalid package, withdrawn content, rollback | Section 22.12 test list on an emulator | One valid slot always active; user.db unchanged; withdrawn content hidden | Any user-data change or a corrupt active slot |
| Scheduling | Overlaps, merging, limits, quiet hours, snooze, reboot, time-zone and daylight changes, delay dropping, duplicates, manual overrides | Pure Kotlin unit tests (many cases); instrumented tests; manual checks on real phones | Matches section 19 | A missed or duplicated reminder in tests |
| Prayer times | Section 18 golden and cross-check tests; offline | Unit tests against reference timetables | Within 1 minute of the references | A time outside tolerance |
| AI: provider and backend | Request and response through the backend with Mock and with Groq; backend failures, project pause, quota error, anonymous sign-in limit, invite-code refusal, kill switch, worst-case digest per kind, cleanup job | Mock provider, fault injection, tests against the deployed Edge Functions in a test project (the Docker adapter in a container for the exit rehearsal); a small number of real Groq calls using synthetic data | Failures leave every non-AI feature unchanged | An AI failure affecting reminders |
| AI: invalid and malicious output | Malformed, oversized, wrong-type, unknown-id and injection-style responses; religious text in a response | Hostile-response corpus run against the validator | All rejected or ignored; nothing displayed or applied | Any hostile response accepted |
| AI: confidence and evidence | Insufficient evidence produces no proposal; low confidence is never shown as fact; conflicting contexts resolved by the stated priority | Unit tests on synthetic event streams | Matches section 12 | A proposal made on insufficient evidence |
| AI: routine versus exception | One unusual day does not change a stable pattern; a repeated deviation becomes a candidate only after the Stable rule | Synthetic streams with planted exceptions | Pattern states match section 12.6 | A pattern changed by one day |
| AI: user approval and boundaries | At Level 2 nothing applies without approval; rejected proposals are not repeated; at Level 3 changes stay within permissions, limits and the never-automatic list, and undo restores the previous state | UI tests of the approval screen; unit tests of the permission checker; history and undo tests | No change outside permissions; undo exact | Any out-of-bounds change |
| AI: maturity gating | Level 3 cannot be offered before the section 11 criteria are met | Tests with synthetic metric snapshots just below and above each threshold | Offer appears only when every criterion passes | Offered early |
| Learning and retention | Aggregates match raw data; folding before pruning; every table has a declared class; settings, user-saved places and consent survive cleanup, reset and delete-all; a changed routine supersedes the old pattern; reset and delete behavior | Generated data tests; schema-registry test | Section 13 tests pass | A lost summary, a deleted user schedule or a deleted consent record |
| Security | Secret exposure, unauthorized requests, malformed input, rate limits, update signature verification | Section 15 test column; CI secret scans of the repository and APK; backend tests | Every row in section 15 has a passing test | A failing security test |
| Database and app updates | Migration from every released version; backup and restore; interrupted and failed updates; recovery screen | Room migration tests, golden files, emulator install-over-install | Data intact after each path | Any data loss |
| Release and update | Section 22.9 | Unit tests and emulator install tests | As listed there | Any failure |

**Continuous checks.** Every pull request runs unit tests, a debug build, the content check and the hard-coded string check. Each release candidate also runs the benchmark suite on the reference devices, the manual device checklist in both languages, the 24-hour battery test, the update and content-update tests and a backup-restore rehearsal. APK size is written into the release notes for information only. It is not a test, a threshold or a CI condition.

## 26. Risks and dependencies

| Risk | Likelihood | Mitigation |
| --- | --- | --- |
| Reminders delayed or killed by phone-maker battery management, App Standby buckets or inexact-alarm delays (CR-1) | High | Reminder Reliability Policy by priority class (19.1), exact-alarm decision B22, measured lateness thresholds (T13), diagnostic screen, in-app guidance, device checklist, honest known-limitations list; no claim that any permission guarantees delivery |
| Anonymous identity lost on uninstall, or abused to inflate the database (S18) | Medium | Server holds no long-term data so loss is small (21.12); invite code, attempt limits, global budget, kill switch, scheduled cleanup; CAPTCHA before public distribution (B23); optional linking in Phase 10 |
| Religious-content licences not cleared (Sunnah.com English, QuranEnc translations, Hisn al-Muslim, Tanzil primary terms) | Medium | Nothing bundled until cleared; sources recorded with status in section 9; B1, B2 |
| Religious content error, wrong wording or wrong context tag | Lower likelihood, high seriousness | Approved sources, evidence on every prescribed row, single-reviewer approval with automated checks (stricter rule optional, B18), disputed and withdrawn states, content updates (sections 9 and 22.12), the in-app mistake report |
| AI proposes a wrong or harmful schedule change | Medium | Validator twice, confidence minimums, individual approval at Level 2, permissions, limits, history and undo at Level 3, automatic fall-back to Level 2 |
| AI learns a wrong routine from an unusual week | Medium | Stable and exception rules, declared exception windows, weak weight for ignored notifications (section 12) |
| Notification overload | Medium | Daily and hourly limits, merging, duplicate prevention, priority classes (section 19) |
| Groq's free quota, terms or model availability change | Medium over time | One-interface adapter; model and limits in configuration; paid arrangement planned before wide distribution; non-AI features unaffected |
| Provider terms or child-data rules constrain public distribution | Medium | Pre-public terms check (section 11); minimal data by design |
| Backend or free-tier terms change or the backend is unreachable | Medium | Offline-first app, retry, graceful waiting state, adapters and a portable Docker exit (section 21) |
| Lost or leaked signing key | Low likelihood, severe | Two tested protected backups; key never in the repository or CI (section 22) |
| Android developer-verification rules affect GitHub distribution | Unknown | Confirm before public distribution (section 22.10); keep applicationId and key stable |
| A bad app or content update loses or corrupts data | Low likelihood, severe | Migration tests from every version, safety copy, two content slots, recovery screen, backup prompt, roll forward |
| Performance regresses as features are added | Medium | Relative comparison each release, benchmarks every phase, Baseline Profile |
| Compose or Media3 cost more than expected on weak phones | Medium | Phase 0 and 3 measurements with named fallbacks; weak-phone claims stay unverified until a device exists |
| Bilingual delivery doubles design, QA and content work | High | Localization scaffolding in Phase 0, pseudo-locales, an equal-polish check every phase |
| Prayer-time library unmaintained or inaccurate | Low to medium | Maintenance check at the start of Phase 2; reference tests; formula fallback (section 18) |
| Location or usage-access permissions refused or removed | Medium | Both optional with working alternatives (sections 12.5 and 17) |
| Font, dataset, translation and audio licences | Medium | Record each licence in the decision log before bundling |
| Qualified reviewers unavailable | Medium to high | Decision needed before Phase 1 (section 27); until then only a small starter set and nothing ships to the public without approval |
| Solo developer overload and plan size | Medium | Small phases, few dependencies, a defined MVP (section 28), optional late phases |

**Unresolved facts:** how Android developer verification applies to GitHub-installed APKs; the maintenance status and release history of the Adhan library; official prayer timetables available as test references; Groq's current free-tier limits, model choice and usage-cap options; the licence status of the Saheeh International edition, Sunnah.com's English text and Hisn al-Muslim; your phone model; real startup, memory and battery baselines (none measured yet); the home server's specs (future only).

## 27. Decisions: adopted, recommended, still open, and needing practical tests or account checks

**A1 is not reopened.** It was corrected in an earlier version and appears here only as a closed item. Final approval of the plan is yours, after you review v0.3.10; this document does not ask for it. The tables separate five things: what you decided (27.1), my engineering recommendations (27.2), what is genuinely still yours to decide (27.3), what needs measurement on your phone (27.4) and what needs a look at your Groq or Supabase account (27.5).

### 27.1 Adopted decisions (yours, or settled earlier and carried forward)
| # | Decision | Where |
| --- | --- | --- |
| S1 | Two categories of data, classified **by purpose**: routine and changing behavioral data (Category A) follows the fixed 90-day detail rule; application settings and personalization (Category B) are kept until the user changes or deletes them | 13, 13.1 |
| S2 | Category A: detail 90 days, then summarized and merged into long-term patterns, originals deleted only after the summary is verified; **no user control over the period** | 13 |
| S3 | Consent records and the current consent state are kept and protected from routine cleanup | 13.1, 13.2 |
| S4 | Mood comes only from the user's daily question, is never inferred, is a structured state code with day and time bucket, is skippable, is routine data (90 days), and is sent to Groq under the **general AI analysis consent**, with no separate switch | 12.4, 14.3 |
| S5 | Groq may use mood only to improve the relevance and ordering of approved content, selecting only from approved identifiers; it may not create religious text, change classification or attribute a state the user did not declare | 11.8.6 |
| S6 | Groq is the primary analyst; the phone collects, prepares, hides, guards and applies | 11.8, 12.9 |
| S7 | A daily and a weekly analysis. The daily runs every day that has meaningful new data (a day without it makes no request); the weekly is deeper and reuses the daily findings; the personal installation runs the daily analysis every day it has data | 11.8, 11.8.2 |
| S8 | Model limits, token budgets and throttling are configuration, taken from the real provider limits once verified; the personal installation is not capped by an assumed free quota; a public-build policy is a separate later decision | 11.8.3, 11.8.5 |
| S9 | Location is sampled at spaced moments, processed on the device, raw samples deleted after processing, no movement log, no coordinates, names or addresses to Groq; places reach Groq as anonymous labels P1, P2; geofences watch known places; adaptive sampling discovers new ones; battery and accuracy are measured on your phone | 17.1, 14.2 |
| S10 | A short stay such as a mosque cannot be discovered reliably by background sampling; saving it manually once so a geofence can watch it is a complementary option, not a requirement to register every place | 17.1.4 |
| S11 | B16 closed (raw location samples deleted right after processing); B12 closed (the background tier stays, tuned by measurement) | 17.1.3, 17.1.6 |
| S12 | B19 closed (daily and weekly analysis exist); B20 closed (Phase 6 AI core, Phase 7 background location; place data joins the existing analysis, not a separate path) | 11.8, 17.1.3, 28 |
| S13 | Supabase with Cron stays; project inactivity is not a planning obstacle; free plan as the backend; notifications purely local; cron-job.org not used | 21 |
| S14 | Consent screen at first use; Android permissions only when a feature is used | 12.11, 14.3 |
| S15 | Religious content: one named reviewer plus automated checks | 9 |
| S16 | Groq, a backend-held key, GitHub Releases, native Kotlin and Compose, two Room databases, offline-first, the three control levels, manual places first | earlier versions, unchanged |
| S17 | The Application ID, signing name and phone details are collected when Phase 0 begins, not asked now | below |
| S18 | **Passwordless anonymous identity:** Supabase Anonymous Authentication is the default; created automatically at first launch; no account, email or Google sign-in required or prompted; session kept securely on the device; no hardware identifiers; uninstalling or clearing data can permanently lose the anonymous account (stated in the guide); optional email or Google linking later that preserves the anonymous UUID | 21.12, 15 |
| S19 | Collecting and storing mood answers starts in **Phase 5**, with the consent, privacy and retention screens already in place; Phase 3 keeps manual state selection without saving | 12.4, 28 |
| S20 | Steps are a daily total plus a general activity level; no hourly series; no added polling unless proven necessary | 12.8, 14.2 |
| S21 | Groq may rank approved, eligible candidates with different scores inside the same tag, keeping Prescribed and General separate; it never generates religious text; rankings are re-validated against `content_ref_status` at display time | 9, 11.8.6 |
| S22 | The USE_EXACT_ALARM versus SCHEDULE_EXACT_ALARM choice is deferred to before Phase 2 (B22); neither is assumed to guarantee delivery | 19.1 |
| S23 | Invite code for personal and closed testing, attempt limits, global budget, kill switch and periodic cleanup; the invite code is not described as absolute protection; the 16 KB fixed cap is replaced by a schema-derived limit | 15 |
| S24 | **B25 closed:** the anonymous identity is created automatically at the first opportunity with internet after first launch, never shown as a step, and never blocks offline use | 21.12 |
| S25 | **Audio system:** the catalog is in `content.db` and updated with signed content packages; files are hosted outside the app and never in the database or APK; the user chooses downloads; downloaded files are private, offline and not assumed available until downloaded; four visible states | 10 |
| S26 | Personal audio is chosen with the System File Picker, **copied** into private storage in the first version (no linking), and never leaves the phone | 10 |
| S27 | Backup excludes all audio files (library downloads and personal imports); playlists and download and import rows are included; imports are imported again after a restore | 10, 22.13 |

### 27.2 Recommendations from me (engineering judgment, open to your review)
| # | Recommendation | Why | Where |
| --- | --- | --- | --- |
| R1 | Daily analysis is incremental and light; weekly is deeper and reuses the daily findings | The two jobs differ, so the weekly does not rediscover what the daily found. The reason is technical, not quota | 11.8 |
| R2 | The new-data gate checks only presence and novelty of data and draws no conclusion; it replaces v0.3.6's deviation test | A deviation test is itself an analysis and would move Groq's job to the phone | 11.8.2 |
| R3 | Queue with unique keys, coalescing, priority, staggering, a token-based minute gate and bounded retries | Prevents duplicate and stale analyses and absorbs provider rate limits | 11.8.3 |
| R4 | One daily platform network job | A daily analysis needs a daily exchange; one short session a day | 11.8.3 |
| R5 | The server keeps no history of results and no profile | The phone is the only long-term store; a server history would be duplication and extra privacy surface | 13.4 |
| R6 | Location: geofence-first hybrid, adaptive platform-bounded sampling, motion-timed samples, a coarse counter grid for discovery | Android throttles background location to a few updates an hour whatever interval is requested | 17.1.3 |
| R7 | Content relevance from mood is cached on the phone as an ordering of approved keys and applied when the user answers | The batch rule, speed, and Groq never seeing text | 11.8.6 |
| R8 | Pattern currency (13.3.2): regimes, recency weighting derived from the 90-day window, expiry tied to the detail window, a question when a declaration is contradicted | Keeps long-term summaries from treating an old routine as current, without arbitrary periods or new settings | 13.3.2 |
| R9 | Every user.db table declares a retention class in one registry and the retention job works from an allow-list | Protects settings and consent from accidental cleanup structurally | 13.2 |
| R10 | Provider limits live in `ai_config` and a per-install `policy`; the worker adjusts to Groq's rate-limit headers | The real limits are not known yet and will change; no app update needed | 11.8.3, 21.7 |
| R11 | Reminder Reliability Policy: P1 and P2 use exact-while-idle alarms where B22 allows; thresholds measured, not fixed; owner diagnostic screen | The platform delays inexact alarms and restricts rarely used apps; a fixed 60-minute rule was unfounded | 19.1 |
| R12 | Request-size limit per analysis kind derived from the digest schema's worst case plus margin, stored in `ai_config`, enforced by a generated worst-case test | A fixed 16 KB cap contradicted the 8 to 20 KB estimates and could reject valid digests | 15 |
| R13 | Server tables in a private schema with revoked grants and deny-all RLS; secret key in Vault; cron-called functions authenticated with the secret key; workers reply immediately | Three independent layers; avoids relying on an unverified pg_net timeout | 15, 21.4, 21.8 |

### 27.3 Decisions still needing your choice
| # | Decision | Needed by | Why it matters | Default |
| --- | --- | --- | --- | --- |
| B1 | Who reviews Arabic content, English translations and context classifications | Start of Phase 1 | No religious content ships without a named reviewer | You name one qualified person for Arabic and one for English |
| B2 | English translation source and the starter hadith set | Phase 1 | Licensing and accuracy | Sources in section 9, cleared one by one |
| B3 | Font pairing and Arabic digit style | Phase 0 mockup review | Readability, judged on your phone | IBM Plex Sans Arabic and IBM Plex Sans plus a Naskh face; Western digits with a switch |
| B4 | Audio sources and licences | Phase 3 | Terms differ widely | Phase 3 uses only your imported files and at most one credential-free source (section 10); the Quran Foundation catalog waits for Phase 6 or later |
| B7 | Repository visibility | Phase 4 | Public releases are needed for the update check | Public, no secrets in it |
| B8 | Developer-verification registration type | Before public distribution | Section 22.10 needs confirmation | Decide after checking the current rules |
| B9 | Room encryption (SQLCipher) | Phase 4 | Costs startup and size | Not at first |
| B11 | Final Level 3 readiness values | Phase 8, after real measurements | How reliable is reliable enough | The initial values in section 11 |
| B13 | Paid arrangements (Supabase Pro, paid Groq) and the pre-public terms and child-data check | Before wider public distribution | Section 29 | Decide together, only when going public |
| B14 | Whether Rafiq is a second Supabase project or a separate schema, and the region | Start of Phase 6 | Free plan allows two active projects | A separate project in a European region if your other project leaves room |
| B18 | Content review rigor: one reviewer (current) or two | Start of Phase 1 | Assurance versus workload | One reviewer plus automated checks |
| B22 | **Exact-alarm permission:** USE_EXACT_ALARM, SCHEDULE_EXACT_ALARM or inexact only | **Before Phase 2** | Delivery of P1 and P2 reminders; Google Play policy if ever listed | USE_EXACT_ALARM for the GitHub build (19.1), with the fallback banner; revisit before any Play listing |
| B23 | CAPTCHA (Turnstile or hCaptcha) for anonymous sign-in before public distribution, and whether it works from native Android | Before public distribution | Abuse of anonymous sign-in; native use unverified | Invite code only for personal and closed testing; decide with a test on the real project |
| B24 | Which religious-content sources are cleared for bundling (Tanzil primary terms, QuranEnc per-translation terms, Sunnah.com English, Hisn al-Muslim wording) | Start of Phase 1 (with B1, B2) | Section 9 records what was and was not verified | Bundle nothing until each is cleared in writing or from its primary terms |
| B26 | Phase 10: whether and how to offer email or Google recovery (the handling of an already-registered email is now specified as requirements in 21.12, not open) | Before Phase 10 | UUID is not preserved automatically in that case | The 21.12 procedure: explicit confirmation, local data never touched |
| B27 | Optional: a scheduled automatic backup copy to a folder the user picks | Phase 4 | Convenience versus the risk of stale copies; manual backup is the plan | Not built; manual with reminders (22.13) |
| B21 | **Public builds only:** the daily-analysis policy for other users (every day with data, or a restricted mode) | Before wider distribution | Cost and provider limits at scale | Every day with data until real limits and costs are known. **Not needed for your own installation or a closed beta, and it cannot restrict them** |

Closed and not reopened: A1, B12, B16, B19, B20, B25. The personal installation's daily analysis is a confirmed decision (S7), not an open one.

### 27.4 What needs practical testing before a value can be fixed
These are not decisions. Each is a number or a fact that must come from measurement on your phone or your data, and none is guessed in this plan.
| # | To measure | Phase | How |
| --- | --- | --- | --- |
| T1 | How often background location callbacks really arrive on your phone, in each state and with battery saver | 7 | Log delivery counts per hour (17.1.7) |
| T2 | Added battery drain of each location configuration, and the acceptance threshold | 7 | A/B runs against a control day; threshold set with you after the first control measurements |
| T3 | Sampling ceiling and back-off steps | 7 | Result of T1 and T2 |
| T4 | Whether the job-based or the fused discovery sampler is better | 7 | Same A/B runs |
| T5 | Grid cell size and the minimum stay for a place candidate | 7 | Synthetic tracks, then the two-week field journal |
| T6 | Geofence radii and their reliability after reboot, force-stop and without Play services | 7 | Hostile-condition tests |
| T7 | Whether the definition of "meaningful new data" (11.8.2) produces any pointless daily request on your data | 5 and 6 | Replay of your own days through the gate; adjust the definition only if an empty or pointless request appears |
| T8 | Real token use per onboarding, daily and weekly call | 6 | Mock-versus-real runs on your own digests |
| T9 | Whether passive location listeners add useful samples on your phone | 7 | Delivery log |
| T10 | Pattern thresholds (12.6) | 5 and 6 | Synthetic data, then your own |
| T11 | Whether the recency factor and its "one quarter after one detail window" tolerance (13.3.2) follow a real change in time without flipping on an exceptional week | 5 and 6 | Synthetic change scenarios, then your own long-run data |
| T12 | Which of your regular places are found automatically and which need a manual save | 7 | The two-week field journal compared with detected places |
| T13 | Real lateness of P1 to P5 reminders per class, per standby bucket, after reboot and in Doze; the per-class drop thresholds | 2 | Delivery log on your phones (19.1) |
| T14 | Whether a daily step total and activity level are useful enough without hourly values | 5 | Your own days compared with what the analysis does with them |

### 27.5 What needs checking in your Groq or Supabase account
These are facts about the accounts, not decisions and not phone tests. Until checked, the values in `ai_config` are placeholders.
| # | To check | Phase | Where |
| --- | --- | --- | --- |
| V1 | The real limits of the chosen Groq model on your plan: requests and tokens per minute and per day, any context or output cap, and whether the model supports structured output | 6, before work package 6b | Groq console limits page |
| V2 | Which window each Groq rate-limit header describes, and the behavior of the 429 reply with `retry-after` | 6 | Groq documentation and a test call |
| V3 | Supabase free-plan limits that touch the worker: Edge Function run time and request size, whether a database job every minute and pg_net calls work as planned | 6, work package 6a | Supabase documentation and your project |
| V4 | Whether your existing Supabase project leaves room for a second project (B14 is the decision; this is the fact) | Start of 6 | Supabase dashboard |
| V5 | Whether anonymous users count toward the monthly-active-user limit; the anonymous sign-in limit in effect on your project; whether the cleanup job runs within pg_cron limits and how long it takes | 6, work package 6a | Supabase documentation and your project |
| V6 | Whether `verify_jwt` off with `auth: 'secret'`, Vault access from the database job and the pg_net timeout behave as planned | 6, work package 6a | A test function on your project |


## 28. Development phases, MVP, complexity and order

**Principle [Confirmed].** Development happens in small, usable stages. Each phase ends in a build you can install and test, with the bug-fix gate in section 23. **Build, then test, phase by phase:** a phase's tests are written as its features are built and gate that phase's own acceptance; they never block starting work inside the phase or in an earlier one. A new major phase does not start until you have reviewed and approved the previous deliverable. **I have not started Phase 0 and will not before you approve this plan.**

**The MVP [Recommended].** Phases 0 to 7: bilingual content, tasbeeh, schedules with prayer-time anchors, manual places and modes, audio, widgets, backup, signed releases with app and content updates, the learning data foundation with its signals, the Supabase and Groq analysis with suggestions at Level 1 and Level 2, and background location with recurring places. Level 3, hardening and accounts follow.

**Why the AI work is one phase [Recommended].** All the core AI functions sit in a single Phase 6: backend, queue, Groq analysis, inference handling, the evidence guard and the suggestion screens. A split would create a phase with nothing visible to test (a backend with no data) or one without the app side (data with nothing to analyze it). It is large, so it has ordered internal work packages, each with its own tests and a working state: 6a Supabase project, anonymous identity and the Mock provider with the digest contract; 6b the queue, the minute gate and the Groq adapter; 6c result handling, the guard and inference records; 6d the "What Rafiq knows" and approval screens with Level 2; 6e shadow mode and readiness measurements. Splitting data collection (Phase 5) from the AI core (Phase 6) is the one place a split is better engineering: the AI needs weeks of data, so collection must exist and start accumulating first.

**Why Groq is not delayed.** Real Groq calls begin inside Phase 6 (work package 6b), on your own data, as soon as the digest builders from Phase 5 exist. Nothing in Phases 0 to 4 needs it. **Why location comes after the AI core (B20 closed):** places are one more section of the digest used by the existing daily and weekly analyses, so the pipeline must exist first, and Phase 7 then plugs places into it instead of building a parallel path.

**Map from v0.3.4 phase numbers (unchanged in v0.3.6).** 0 to 5 unchanged. Old Phase 6 (backend) and old Phase 7 (AI suggestions) merge into new Phase 6. The background-location part of old Phase 9 becomes new Phase 7; its hardening part is new Phase 9. Old Phase 8 (Level 3) is new Phase 8. Old Phase 10 is new Phase 10.

**Dependencies.** 0 before everything; 1 before 2; 2 before 3 and 5; 4 before any public build; 5 before 6; 6 before 7 and 8; 7 and 9 and 10 independent of 8; 10 last.

### Phase table

| Phase | Scope | Depends on | Required tests | Acceptance criteria | Intentionally postponed |
| --- | --- | --- | --- | --- | --- |
| 0. Foundation | Repository and module skeleton; CI (unit tests, content check, string check, informational APK size report); bilingual scaffolding; design tokens; mockups in both languages; content schema with context facets, evidence and review states; AI provider interface, the digest and answer JSON contracts and Mock design; the backend contract and Supabase schema as documents only; application ID and signing key with a tested backup; baseline measurements; font specimen; **the evidence-guard predicates per inference type and the local `digest_id` contract (12.9, RC-8); the derivation of the per-kind request-size limits from the digest schema (15, RC-3); the `targetSdk` and `compileSdk` decision (MN-11); decision B22 recorded before Phase 2** | Your approval of the plan | CI runs; string check works; signing backup verified | Baselines recorded on named devices; language switch works at runtime on Android 8 and 13 or later; you approve the mockups | Feature work; any Supabase project |
| 1. Content, context and tasbeeh | Reviewed starter dataset with sources, Arabic originals, English translations, context tags; content build tool with review states; Library by occasion and context; explanation lines; tasbeeh with batched writes | Phase 0; B1, B18 | Content checks; retrieval and context-combination tests; display tests in both languages | Every item shows a source internally; prescribed and general distinguishable; nothing unapproved; counter survives app kill | Audio, learning, AI |
| 2. Schedules, reminders and prayer times | Schedule engine, priority classes, merging, limits, quiet hours, snooze, reboot and time-zone handling, notification log; prayer-time engine, settings and display | Phase 1; decision B22 | Sections 19 and 18 tests; 24-hour battery test; **lateness measurement per priority class (T13)** | Reminders fire and their measured lateness per class is recorded on the available phones, including after restart and in Doze, and the per-class lateness thresholds are set from it (19.1); no document or screen claims guaranteed delivery; prayer times within 1 minute of references; no adhan code | Learning, AI, places |
| 3. Modes, manual places, manual state selection and audio | Modes with manual switching; manual places and the one-time "use my current location" tap; manual selection of a state to see matching content, **stored nowhere** (the daily question and its storage start in Phase 5, RC-6); Media3 audio limited to user imports (copied) and at most one credential-free source (RC-7) whose catalog is in content.db, resumable downloader, the four recording states, storage screen, playlists | Phase 2 | Mode and place tests; downloader and import tests; foreground-service checks | Mode changes alter reminders as specified; manual state selection stores nothing; audio continues with the screen off; downloads resume and verify; the four recording states and the offline-disabled download button behave as specified; an import is copied and plays after the original is deleted; **the forced `onTimeout` test leaves a resumable download, no crash and no stuck notification** | Place recognition, AI |
| 4. Widgets, backup, releases and updates | RemoteViews widgets; encrypted export and import with the experience of 22.13 (manual, user-chosen location, restore flow); content package updates (22.12); first signed GitHub Release | Phase 3 | Section 22.9 and 22.12 tests; backup restore test | Restore on a fresh install recovers everything in the backup's scope (22.13: user data and settings, not content, audio downloads or the identity); wrong-signature and invalid packages rejected; no secrets in the repository | Any AI feature |
| 5. Learning data foundation and signals | First-use consent screen and category controls (12.11, 14.3, with no mood switch and no retention setting); interaction events, daily aggregates, long-term histograms, the mood histogram, outcome counters and the **fold-then-delete retention job with its verification and waiting-rows metric** (13.3.1), a **retention class declared for every table with a job that touches only routine and working tables** (13.2), and the **pattern-currency mechanisms** (regimes, recency-weighted counters, expiry tied to the detail window, contradicted-declaration question, 13.3.2); the daily emotional-state question and its answer stored as a structured value, **introduced only once the consent, privacy and retention screens exist (RC-6)**; usage access and charging, step counter (**daily total and a general activity level, no hourly series**, RC-5), declared work and study days and holidays, foreground location matched against the user's manual places (12.8); the deterministic **digest builders** (onboarding, daily, weekly) with the anonymization, rounding, coverage-flag and size rules (14.2); the **new-data gate** (11.8.2); candidate content keys preselected by reviewed tags; the "What would be sent" preview; Privacy and "What Rafiq knows" screens (no retention control); the on-device fallback habit suggestions; battery measurement per signal | Phase 4 | Sections 12 and 13 tests on synthetic data; digest tests (no forbidden field can appear, rounding, budget trimming; mood present exactly when AI analysis is on and the user answered, only as a structured value, never inferred, with no separate switch); fold and delete tests; class-registry and settings-and-consent-survive tests; regime, recency and absence tests (13.6); new-data gate tests (a day with no new data produces no request); permission-denied and revoked tests; a UI test that no retention setting exists | Every signal works or declines gracefully; the digest preview matches the table in 14.2 exactly; folding never loses patterns and no detail is deleted before its verified fold; settings, user-saved places and consent records are never touched by the retention job; a simulated routine change is followed by the long-term summary within one detail window; battery cost of each enabled signal recorded and accepted by you | Backend, Groq, background location |
| 6. AI core: Supabase, Groq daily and weekly analysis, suggestions | Work packages 6a to 6e above: Supabase project, anonymous identity (**anonymous sign-in at first launch, session persistence, invite code, cleanup of identities, 21.12**), Edge Functions, Mock then Groq adapters; the **queue** (unique keys, coalescing, priority, round-robin, staggering, token-based minute gate, expiry, bounded retries, configurable duplicate guards) with **configurable limits and budgets (`ai_config`) and handling of Groq's rate-limit headers** (11.8.3) and cleanup of payloads, results, logs, cron history and anonymous identities (11.8.3, 15, 21.8); **per-kind size limits derived from the schema with a generated worst-case test, global budget and automatic kill switch, private schema with revoked grants and deny-all RLS (15)**; prompt and answer schemas for the onboarding, daily and weekly analyses; daily findings and weekly findings; the server and phone validators and the evidence guard; inference records; the daily platform network job and the outbox; consent and withdrawal, deletion, quotas; content-relevance orderings cached on the phone (11.8.6); the "What Rafiq knows" updates; Level 1 and Level 2 suggestion screens with approval and history; shadow mode and readiness measures; the Docker-adapter exit rehearsal (21.10) | Phase 5 | Sections 15 and 11.8 tests; provider swap; fault injection (offline, quota spent, invalid or hostile answers, duplicate submission, stale queue); queue-rate test against the configured limit; a day with data produces exactly one daily job and a day without produces none; an identical resubmission creates none; guard tests (an inflated claim is downgraded; one day cannot change a stable pattern); a validator test that an output citing an undeclared mood is rejected; deletion test | Every failure leaves reminders unchanged; consent withdrawal stops sending and deletes server rows; the key is nowhere in the app or repository; duplicate and stale jobs are not produced; Groq returns daily findings, inferences and a content ordering from your own digests and the phone stores them with sources and confidence; proposals appear only from the weekly analysis and only when both confidence and guard allow, and nothing applies without approval; real token use per call measured (T8) and the real Groq limits for the chosen model entered in `ai_config` (V1); your own installation runs the daily analysis every day it has new data; you review the first results | Level 3; place inference |
| 7. Background location and recurring places | The design of 17.1: geofences for known places, adaptive and platform-bounded discovery sampling (job-based or fused, chosen by measurement), motion-timed samples, the coarse counter grid, processing and immediate deletion of raw samples, anonymous labels, the Places screen with review and correction, **digest schema v2 with presence episodes feeding the existing daily and weekly analyses**, and the measurement and test protocol of 17.1.7 | Phases 5 and 6; manual places from Phase 3 | Section 17 tests on synthetic tracks (stays, passing through, places close together, jitter, gaps); a test that no coordinate, grid counter or place name can enter a digest and that no raw sample or trajectory survives; a short visit shorter than the sampling interval is not required to be detected and, after a manual save, its entry and exit are recorded; permission-revoked, battery-saver, reboot, force-stop and no-Play-services tests; battery A/B runs (T1 to T6) | Recurring places are detected on your own phone and labeled P1, P2...; place episodes appear in the existing analyses and Groq **revises earlier inferences** (rest window, day structure, exceptions) and returns probable place roles with confidence that update over a few weeks; short-stay places such as a mosque are not required to be found automatically (the field journal records which are, T12) and work after a manual save, which is optional and never required for every place; review and correction work; the battery cost is measured and its threshold agreed with you; **MVP complete** | |
| 8. Automatic management (Level 3), optional | Permissions screen, bounds, automatic changes, history and undo, fall-back to Level 2; calibration of thresholds with real data | Phase 6 and B11 | Boundary, undo and gating tests | Offered only when every criterion passes; out-of-bounds change impossible; undo exact | |
| 9. Hardening | Security review, accessibility audit, performance pass | Phase 7 | Section 15 checks; audits | Findings closed or documented; no unexplained regression | |
| 10. Accounts, sync and migration (optional, later) | Optional email or Google linking that keeps the anonymous UUID (21.12; for an email that already has an account the only path is an explicit, confirmed sign-in switch: the local database is never merged, replaced or deleted, and no user data from two accounts is combined), sync, move to another host or the home server | Phase 9 | Migration and restore rehearsal | A second host rehearsed; restore tested | |

**Estimates [rough judgment for one part-time developer, not measured].** S is days to two weeks, M is two to six weeks, L is over six weeks. Phase 0 M, 1 L (content review sets the pace), 2 L (device variation), 3 M, 4 M, 5 L, 6 L (largest phase, with five work packages), 7 M to L (device variation), 8 M, 9 M, 10 L.

**Recommended order:** exactly as numbered. After you have reviewed v0.3.7 and approved the plan, the next step is Phase 0. No application code is written before then.

**Sources (v0.3.7):** Groq rate-limits documentation (console.groq.com/docs/rate-limits, retrieved 2026-12-08, stored copy): the response headers (`retry-after` and the `x-ratelimit-` limit, remaining and reset headers for requests and tokens), the 429 behavior, limits applying per organization, and a per-model limits table on the account's limits page; the numbers for the model this plan would use are not on the documentation page and are read in V1. No other source was fetched this revision; every Android, Supabase and Groq item below keeps the status it had in v0.3.6.

**Sources (v0.3.6, carried over):** Android documentation retrieved 2026-12-08: background location limits (Android 8.0 and later), background location access and permission flow, geofencing, and defining periodic work with WorkManager. Supabase pricing page and Edge Functions limits page (retrieved 2026-12-08) and Groq rate-limits documentation (retrieved 2026-12-07) remain the basis for the limits cited; Android platform behavior marked Assumption was not re-checked and is confirmed on your phone in Phases 5 to 7.

**Sources (v0.3.4 additions, carried over):** Supabase pricing page and Supabase Edge Functions limits page (both retrieved 2026-12-08); Groq rate-limits documentation (retrieved 2026-12-07; it does not list the limits of the models this plan would use, so the per-minute and per-day figures in 11.8 come from the earlier research and must be confirmed in your Groq console); Android items marked Assumption were not re-checked in this revision.

**Sources carried over from v0.3.3:** Render documentation, free tier (retrieved 2026-12-07); Adhan Kotlin repository (retrieved 2026-10-27); Android UsageStatsManager reference (retrieved 2026-12-07); Android developer-verification FAQ (last updated 2026-12-03, seen 2026-12-06); Groq data documentation and Services Agreement (earlier, not re-investigated); Android per-app language preferences; the licence and terms pages named in sections 9 and 10, each with its access date there. Re-check each before any decision depends on it.

## History 1. What changed from v0.3.2 to v0.3.3 (kept for history; describes an earlier version, not current policy)

| Area | Change in v0.3.3 | Where |
| --- | --- | --- |
| AI as a core capability | AI is described as part of the product's identity. The Groq provider, the backend relay and the key rules are unchanged. v0.3.2's activation gates and its "no cloud AI at public release" default are removed, because they artificially restricted normal Groq use; the only gate left is consent. The younger-user and provider-terms question becomes a pre-public checkpoint, not a Phase 0 question | 11, 27 |
| Three control levels | Manual, AI suggestions and Automatic management are defined with boundaries, history and undo. **This replaces v0.3.2's rule that every change always needs individual approval:** that rule now applies to Level 2; Level 3 is the optional, later exception with permissions, history and undo. Level 3 is offered only after a maturity process with measurable criteria | 11 |
| Learning and routine model | New section: natural onboarding questions, four information origins, optional daily emotional-state question, phone-usage signals with verified Android limits, routine versus temporary exception rules, confidence levels and minimum evidence | 12 |
| Context-aware content | Added evidence requirements, authorized reviewers, conflict and withdrawal handling, how several simultaneous contexts are combined and prioritized, duplicate prevention, the three recommendation types (prescribed, general, personal) and grounded explanation lines | 9 |
| Religious content integrity | Hadith eligibility policy clarified (weak narrations excluded by default), simple user-facing display rule, a 9-step scholarly review and approval workflow, review states | 9 |
| Prayer times | New complete specification, limited to calculating, displaying and anchoring; not an adhan app | 18 |
| Places and location | New section: manual setup first, optional later recognition without background location, permissions, accuracy limits, review and correction | 17 |
| Notifications and scheduling | New complete section: priority classes, merging, limits, quiet hours, snooze, duplicate prevention, time-zone and reboot handling, ignored-notification learning | 19 |
| Retention | Made precise: tiers, tables, aggregation process, deletion behavior, tests | 13 |
| Privacy | Separated local, aggregated, backend and Groq data; consent, withdrawal and a "What Rafiq knows" screen | 14 |
| Security | New implementation-level section: each control with how it is built and how it is tested | 15 |
| Content updates | Religious content can be updated without a new APK: signed packages, compatibility checks, safe slot replacement, rollback, withdrawn-content handling and tests | 22.12 |
| Backend hosting | Free hosting evaluated with verified Render limits; the home server is now explicitly future only and no phase depends on it. Go is kept after a fresh review | 20, 21 |
| Database | user.db extended for patterns, exceptions, suggestions, history, AI permissions, places, prayer times and content state | 8 |
| Testing | Rebuilt with what must work, how it is tested, acceptance and what blocks progress for each area; still no APK size criterion | 25 |
| Phases | Revised with dependencies, required tests, postponed items and a defined MVP (Phases 0 to 6); Level 3, place recognition and accounts are optional later phases | 28 |
| Open decisions | Re-split into before Phase 0 (three items) and can wait, each with why it matters and a default; settled items removed | 27 |
| Kept unchanged | Native Kotlin and Compose stack, two Room databases, offline-first, bilingual RTL and LTR approach, content sourcing and licensing workflow, audio architecture, GitHub release and update design, performance approach, security and privacy principles | 3 to 10, 16, 22 to 24 |


## History 2. What changed from v0.3.3 to v0.3.4 (kept for history; describes an earlier version, not current policy)


| Area | Change in v0.3.4 | Where |
| --- | --- | --- |
| Backend platform | **Supabase free plan replaces Render and the Go relay.** Edge Functions (TypeScript on Deno) hold the backend logic, Postgres holds the central data, the Groq key lives in Edge Function secrets. Evaluated honestly with verified limits, the pause-on-inactivity risk and alternatives | 21 |
| Data placement | Room on the phone stays the source of truth; Supabase holds only consented coarse summaries, the job queue and results as a disposable cache. Sync, offline behavior and conflict avoidance defined | 21.5 to 21.7 |
| Scheduling services | cron-job.org is **not needed and not used**. Supabase Cron (pg_cron) is used only inside the database to feed the AI queue, never to keep anything awake. Notifications stay purely local (AlarmManager), with no server wake-up in their path | 21.8, 19 |
| Learning signals | New signal catalog with tiers 0, 1, 2a, 2b and 3: app interaction, usage access, foreground location, movement, background location (optional), charging, work days and holidays, and others. Each has a benefit, battery cost, permission and Android limit | 12.8 |
| Rest-window inference | A documented method that infers a probable rest window with a confidence level, never as certain | 12.9 |
| Four origins and inference records | The four origins are kept distinct and now have a record structure: source, confidence, last confirmation, supersession | 12.10 |
| Consent at first use | An in-app information and consent screen at first use, separate from Android's own permission dialogs, which still appear only when a feature needing them is turned on | 12.11, 14 |
| Retention | 90 days of detail, then folded into long-term decayed histograms before deletion; server copy rules; place visits move from 30 to 90 days; raw location fixes are an explicit short exception | 13 |
| AI architecture | Groq is a core backend component, not a chatbot: asynchronous queue, minute-level gate, provider interface, validators on server and phone. No artificial restriction on Groq beyond real limits and consent | 11.8, 21.4 |
| Religious content review | Simplified: v0.3.3's mandatory two-person approval is replaced by one named qualified reviewer plus automated checks. The planned system is otherwise unchanged. You can ask me to restore the stricter version | 9 |
| Phases | Renumbered and reordered: usage signals and the learning foundation come before the backend; the backend before AI suggestions; the MVP is Phases 0 to 7. Testing happens with each phase and does not block starting | 28 |
| Final section | New section 29, "Architecture Decisions & Open Questions" | 29 |
| Kept unchanged | Native Kotlin and Compose, two Room databases, offline-first, bilingual RTL and LTR, content sourcing, audio architecture, GitHub Releases updates, signed content packages, prayer times, notification rules, performance approach, security and privacy principles | all others |

### Conflicts resolved in v0.3.4

| # | v0.3.3 said | Your new instruction | Resolution in v0.3.4 |
| --- | --- | --- | --- |
| C1 | Render free web service with a Go relay (sections 11, 21, 27) | Study Supabase instead of Render | Supabase adopted for the backend; Go and Render removed. The relay logic becomes Edge Functions; the interface and JSON contracts are unchanged |
| C2 | No background location, ever (section 17) | Study real Android capabilities for location and movement | Background location is now an optional, off-by-default tier (3), decided after measuring battery in Phase 9. Foreground-only location stays the default |
| C3 | Usage signals are "late and skippable" (12.5, Phase 5 optional item) | Phone-usage times are a core input for routine understanding | Usage access moves into the Phase 5 learning foundation. It stays opt-in because Android requires the user to grant it in system settings |
| C4 | The backend stores nothing and logs no request contents (section 14) | Supabase as primary central database | The backend now stores consented coarse summaries, the job queue and results. It still receives no raw events, coordinates, emotional entries or free text, and logs no request bodies |
| C5 | Weekly AI cadence only | Do not restrict Groq without a technical reason | Cadence is a server setting (default weekly per install, on-demand allowed within the real Groq limits in 21.4) |
| C6 | Place visits kept 30 days (section 13) | 90 days of detail | 90 days, with one exception: raw location fixes are kept at most 72 hours (decision B16) |
| C7 | Rate-limit counters reset on restart (section 21) | Supabase | Counters live in Postgres; the limitation disappears |
| C8 | Permissions only at the moment of use (section 14) | Tell the user at first use that data is collected | Both: one in-app information screen at first use; each Android permission still only when its feature is turned on |
| C9 | Two-person approval for prescribed content (section 9) | Keep the religious-content system; no heavy review stages | One qualified reviewer plus automated checks; offer to restore the two-person rule |


## History 3. What changed from v0.3.4 to v0.3.5 (kept for history; describes an earlier version, not current policy)


| Area | Change in v0.3.5 | Where |
| --- | --- | --- |
| Retention | One policy for all data: 90 days of detail, folded into long-term patterns before deletion. **The 12-month exception for mood_entry is removed**; mood follows the 90-day rule and leaves a date-free histogram. Server digests live 30 days | 13.1, 8 |
| Role of Groq | **Reversed from v0.3.4:** Groq no longer receives conclusions the phone already drew. It receives an anonymized, rounded **observation digest** and does the analysis: patterns, rest window, day structure, place roles, routine changes, proposals. The phone collects, anonymizes, guards and applies | 11.8, 12.9, 14.2 |
| What Groq receives | A full per-data-type table with granularity, what stays local and the consent category; never sent: coordinates, addresses, place names, app names, free text, identifiers | 14.2 |
| Anonymous places | Places are labeled P1, P2... on the phone; Groq infers probable roles (home, work, study, occasional) with confidence, updated over time | 17.1 |
| Evidence guard | The phone verifies the evidence behind each Groq inference with deterministic rules and downgrades inflated claims; Groq's confidence and the guard's evidence are separate | 12.6, 12.9, 12.10 |
| Mood in analysis | Allowed through a separate opt-in switch, off by default, with day offset and state code only | 14.3 |
| Consent | Per-category switches including "allow my mood entries in analysis"; a "What would be sent" preview screen | 12.11, 14.3 |
| AI phases | The core AI functions are one phase (Phase 6) with five ordered work packages; data collection is Phase 5 because the AI needs accumulated data. Real Groq calls start inside Phase 6 | 28 |
| Background location | **No longer postponed:** its own Phase 7, placed by dependency, with a researched collection method (sparse sampling, significant-motion trigger, stay-points, geofences) and a battery acceptance criterion. Part of the MVP | 17.1, 28 |
| Supabase and Cron | Kept. The inactivity-pause discussion is reduced to a short note and removed from the risks and decisions; Cron runs the AI queue gate and cleanup; cron-job.org stays unused | 21.8, 21.9 |
| Server data | The `weekly_summary` table is replaced by digest-bearing jobs kept 30 days | 21.5, 21.7 |
| Phase numbers | Consolidated and checked across the whole document, including the AI start phase, background location and the Level 3 calibration phase | 28 |
| Requests not made now | Application ID, signing developer name and your phone's details are no longer in the decision list; they are collected when Phase 0 begins | 27 |
| Kept unchanged | Native Kotlin and Compose, two Room databases, offline-first, bilingual RTL and LTR, content sourcing, audio, GitHub Releases updates, signed content packages, prayer times, notifications, performance, security principles, the three control levels, religious-content rules | all other sections |

### Conflicts resolved in v0.3.5

| # | Earlier text | Your v0.3.5 instruction | Resolution |
| --- | --- | --- | --- |
| C1 | The phone analyzes and sends only a coarse weekly summary; "heavy analysis stays on the phone" (v0.3.4 sections 11.8, 12.9, 14, 21.4) | Groq must analyze the observations itself | Observation digest sent to Groq; phone keeps collection, anonymization, guard and fallback |
| C2 | mood_entry kept 12 months (13) | Unify with the 90-day policy | Exception removed; histogram only after 90 days |
| C3 | Usage times, places, steps "never raw, at most one coarse window" (14, 12.2) | Send observations at a useful detail | Rounded intervals, steps per hour, anonymous place episodes; coordinates and names still never sent |
| C4 | Emotional state never sent by default (project rule) | May be used in analysis if the user agrees | Separate opt-in switch, default off, so the project rule still holds |
| C5 | Background location optional and last, in the same phase as hardening (v0.3.4 Phase 9) | Do not postpone it | Own Phase 7 inside the MVP |
| C6 | Backend and AI in two phases (v0.3.4 Phases 6 and 7); text said real Groq use starts in Phase 5 while the backend was Phase 6 | Study one AI phase; fix inconsistent numbers | One Phase 6; every reference corrected |
| C7 | Pause risk shown as a risk, a decision (B15) and a mitigation table | Do not reopen it | Reduced to a short note; B15 and the risk row removed |
| C8 | Application ID and phone model listed as decisions A2 and A3 | Do not ask now | Moved to "collected when Phase 0 begins" |
| C9 | Server held a 52-week weekly summary (21.7) | Digest flow, no long server history | Digest and result kept 30 days |


## History 4. What changed from v0.3.5 to v0.3.6 (kept for history; describes an earlier version, not current policy)

### Change log: v0.3.5 to v0.3.6

| Area | Change in v0.3.6 | Where |
| --- | --- | --- |
| Retention | One fixed rule: 90 days of detail, folded into long-term patterns, then deleted only after a verified fold. **The user-adjustable window (30 days to 1 year) is removed**; no setting controls retention. Four kinds of data are separated (local detail, long-term summaries, server operational data, server results) and every duration in the document was reconciled with the rule | 13, 8, 14, 21 |
| Durations that changed | Daily aggregates, suggestion and change history, exception windows: 12 or 24 months become 90 days with long-term counters; place visits stay 90 days; mood 90 days then a date-free histogram; server digests and results shortened from 30 days to "until the job ends (at most 7 days)" and "until delivered (at most 30 days)" | 13.2, 13.4 |
| Mood | The separate "allow my mood entries in analysis" switch is removed. The daily answer (a structured state with day and time bucket, from the user's own answer only, never inferred) goes to Groq under the general AI analysis consent. Groq uses it to improve the relevance of approved content, and may not write religious text, reclassify content or attribute an undeclared state | 12.4, 14.3, 11.8.6 |
| Location | Rewritten as an Android-engineering design verified against the documentation: background location is throttled to a few updates per hour, so a geofence-first hybrid with adaptive, platform-bounded sampling, motion-timed samples and a coarse counter grid for discovering places. Raw samples deleted after processing (B16 closed). Minimum spatial data defined. Battery and accuracy test protocol. A real limit stated: short stays such as a mosque cannot be discovered by sampling | 17.1 |
| Daily and weekly analysis | A daily analysis (incremental, light, change-gated) and a weekly analysis (deeper, reusing the daily findings), with a queue design: unique keys, coalescing, priority, staggering, token-based gate, retries, expiry. Evaluated and improved from the literal "two heavy analyses" | 11.8 |
| Network | One daily platform network job replaces v0.3.5's weekly job; AI requests per install are capped at one daily, one weekly and one manual refresh per day | 3, 4, 11, 21 |
| Server | No history or profile kept on the server; the `analysis_job` table gains kind, period key and priority | 13.4, 21.5, 21.7 |
| Phases | Order kept (Phase 6 AI core, Phase 7 background location). Phase scopes updated; place data joins the existing analysis in Phase 7. Decision B12, B16, B19 and B20 closed; A1 not reopened | 27, 28 |
| Decision tables | Four tables: adopted, my recommendations, still yours, needs practical testing | 27 |
| Kept unchanged | Native Kotlin and Compose, two Room databases, offline-first, bilingual RTL and LTR, content sourcing, audio, GitHub Releases updates, signed content packages, prayer times, notifications, performance, security principles, the three control levels, religious-content rules, Groq as the primary analyst, Supabase and Cron, phase order | all other sections |

### Conflicts resolved in v0.3.6

| # | Earlier text (v0.3.5) | Your v0.3.6 instruction | Resolution |
| --- | --- | --- | --- |
| C1 | The user can shorten or extend the 90-day window (13.1, 14, B10 in history) | No setting for retention | Setting removed everywhere; the rule is fixed |
| C2 | Several durations other than 90 days: daily aggregates 12 months, suggestions and history 24 months, expired exceptions 12 months, inference history 24 months, server digests and results 30 days | No conflicting durations or accidental exceptions | Reconciled to one rule plus long-term kinds that are kept as summaries; server data shortened (13.1 to 13.4) |
| C3 | Mood sent only with a separate opt-in switch; sections said it is never sent by default | Mood goes to Groq under the general AI consent, no extra switch | Switch and the contradicting sentences removed; mood stated plainly in the consent text and preview |
| C4 | Raw location fixes kept up to 72 hours (B16) | Delete the raw sample after processing | Deleted after processing; no pending sample or trajectory |
| C5 | Place visits recognized by clustering "stays" on the phone with fixes kept for clustering | No continuous log; minimal spatial data only | Grid counters for candidates and a centroid and radius for promoted places only (17.1.3) |
| C6 | Weekly analysis cadence with one on-demand run (B19) | Daily and weekly analysis, evaluated by engineering | Daily (change-gated) plus weekly; B19 closed |
| C7 | One network job a week | A daily analysis needs a daily exchange | One daily platform job |
| C8 | "Server keeps results 30 days" as a store | Distinguish operational data from results | Results kept only until delivery; no server history |
| C9 | B20 open (swap phases 6 and 7) and A1 listed for approval | Keep the order; do not reopen A1 | Both closed |

## 29. Architecture Decisions & Open Questions

The four decision tables (adopted, my recommendations, still yours, needing practical tests) are in section 27; this section summarizes the architecture, its risks and its costs.

### 29.1 Architecture in one view
- **Phone (native Kotlin, Compose, two Room databases):** the only long-term store and the source of truth for schedules, content, tasbeeh, places and all learning data. It collects consented signals, processes location samples and deletes the raw ones, keeps 90 days of detail and folds it into long-term patterns, builds the anonymized digests, checks whether each day has meaningful new data, checks every AI inference against its own evidence, and applies results under the user's control level. Reminders are local alarms and never depend on a server.
- **Supabase free plan:** an anonymous identity, a small job queue, quotas and the Groq key as a secret. Edge Functions authenticate, validate the digest against a schema that forbids identifying fields, dedupe by a unique key, and relay. Supabase Cron releases jobs within Groq's token budget and deletes expired rows. It holds nothing long-term: payloads end with their job and results with their delivery.
- **Groq:** the analyst, in two analyses: a light, incremental daily one and a deeper weekly one that reuses the daily findings. It returns structured inferences with confidence and evidence, probable place roles, content orderings from the approved keys it was given, and (weekly) proposals. It never writes religious content and has no chat interface.
- **GitHub:** releases, signed content packages, the audio catalog and update manifests, as static files.

### 29.2 Real technical risks
| Risk | Why it is real | Mitigation |
| --- | --- | --- |
| Groq's real limits are not yet known | The free-plan numbers for the chosen model are read from your account in Phase 6 (V1); the figures in 11.8.5 are placeholders and an estimate, not limits | Limits and budgets are configuration; a token-based queue with backoff and Groq's rate-limit headers; Mock provider; kill switch; no assumed cap on your installation; a public-build policy later (B21) |
| Android throttles background location | A few updates per hour whatever interval is requested **[Verified]**; geofences need Play services and re-registration after reboot **[Verified]** | Geofence-first design, adaptive sampling bounded by the platform, measured on your phone (T1 to T6) |
| Short-stay places cannot be discovered by sampling | A stay shorter than the achievable sampling interval is missed | Manual save once, then geofence (17.1.4); no promise of automatic discovery |
| Behavioral digests are sensitive even when anonymous, and now include the daily mood answer | Times, steps, place episodes and a declared mood describe a person's day | No identifiers or coordinates, rounding, consent text that says so, preview screen, payloads ending with the job, deletion on withdrawal |
| A fixed 90-day rule cannot be tuned by the user | A deliberate decision | Long-term histograms and counters keep what was learned; fold verified before delete; waiting-rows metric makes a stuck fold visible |
| An old routine outliving a changed one | Long-term summaries could keep treating last year's routine as current | Pattern-currency mechanisms: evidence decides state, regimes, recency weighting derived from the 90-day window, expiry tied to the detail window, a question when a declaration is contradicted (13.3.2); tested with synthetic change scenarios (T11) |
| AI infers wrongly from little or unusual data | Short windows, unusual days | Evidence guard, one day never changes a stable pattern, confidence minimums, user approval at Level 2, rejections remembered |
| Battery cost of background location | The only signal with a measurable cost | Measured A/B on your phone; off by default for others until shown acceptable |
| Android restrictions on reminders and signals | Doze, App Standby buckets, force-stop, phone-maker killers, special access for usage data **[Assumption, partly from the audit]** | Reminder Reliability Policy (19.1), boot rescheduling, a settings guide, real-phone tests (T13), every optional signal declinable with a working alternative |
| Usage data is limited and not proof of sleep | The system keeps usage events only a few days **[Verified, partly]** | Daily import, "probable" labeling, user-set fallback |
| Free-tier terms can change | Supabase and Groq can change limits or terms | Portable core logic, adapters, rehearsed exit (21.10) |
| Phase 6 is large | Five work packages | Internal packages with tests and a working state each; estimate L |

### 29.3 Expected costs after leaving the free tiers
| Item | Cost | When needed |
| --- | --- | --- |
| Supabase Pro | $25 per month **[Verified, 2026-12-08]** | If the free limits or the lack of backups become unacceptable for real users |
| Groq paid usage | Usage-based; not priced here | When the free daily quota is not enough or before wider public use (B13, B21) |
| Domain name | A small yearly amount | Only for a home-server tunnel or a branded API address |
| Home server electricity and a UPS | Small, owner-borne | Only if you move there |

For personal use and a closed beta the expected recurring cost is **zero**.

### 29.4 Effect of Android permissions and restrictions
- Notifications need the runtime permission on Android 13 and later. Exact alarms are granted automatically only with USE_EXACT_ALARM, and SCHEDULE_EXACT_ALARM is user-granted and not on by default on newer versions; which one Rafiq uses is decision B22, and neither guarantees delivery (19.1).
- Usage access is a special setting granted manually; the user-set quiet hours are the alternative.
- Movement needs the activity-recognition permission; the step counter works without Play services **[Assumption]**.
- Location works in layers. Background location is a separate request, which on Android 11 and later is granted on a system settings page, approximate-only permission stays approximate, the system shows a reminder notification, background updates are throttled, and geofences depend on Play services **[Verified]**.
- Reboot, Doze and force-stop can clear or delay alarms and geofences; a boot receiver reschedules them **[Verified for geofences, Assumption for alarms]**.
- Revoking any permission returns Rafiq to the matching lighter tier without breaking anything.

### 29.5 Final architecture recommendation
Keep Rafiq a native, offline-first Android app that owns every schedule, reminder and piece of learned state, and make Groq the real analyst of the user's routine: the phone gathers consented signals, processes location samples and deletes them, rounds and anonymizes, and sends a compact digest through a small Supabase backend that holds the key; Groq returns probabilistic conclusions, a content ordering and proposals; the phone checks them against its own evidence, shows what it believes and why, and applies only what the user's control level allows. Analyze each day that has new data, lightly and incrementally, and more deeply each week, reusing the daily findings. Keep one fixed 90-day rule with long-term histograms and counters carrying what was learned, keep nothing long-term on the server, keep notifications local, scheduled backend work in Supabase Cron, content and updates on GitHub, and every provider and the backend behind adapters, so the home server remains an exit rather than a redesign.

## 30. Implementation start plan: from this document to a working app [new in v0.3.10]

This section answers ten practical questions. It starts no work: no Android project, no code and no repository has been created, and Phase 0 has not begun. Tags as elsewhere: **[Verified]** checked (date given), **[Recommended]**, **[Assumption]**, **[Open]**.

### 30.1 Is the plan ready for programming?
**Ready to start Phase 0; not "finished".** Nothing I can find blocks Phase 0. Phase 0 builds a skeleton, contracts and documents; it needs no Supabase project, no Groq account, no religious content and no licence decision. What the plan does not yet contain is real facts, and these are deliberately placed in the phase that measures them:

| Not yet known | Where it is settled | Blocks Phase 0? |
| --- | --- | --- |
| Real reminder lateness on your phone (T13), the exact-alarm choice (B22) | Phase 2, B22 before it | No |
| Content licences (Tanzil primary terms, QuranEnc, Sunnah.com English, Hisn al-Muslim) and reviewers | B1, B2, B18, B24 before Phase 1 | No |
| Groq's real limits (V1, V2), Supabase details (V3 to V6), anonymous sign-in on the real project | Phase 6, work package 6a | No |
| Battery and sampling of location (T1 to T6, T9, T12) | Phase 7 | No |
| Arabic rendering and fonts on a real screen (B3) | Phase 0 specimen, judged on your phone | It is Phase 0 work |
| Developer verification for public distribution (B8), CAPTCHA (B23) | Before public distribution | No |

The document is large and has been revised many times. **My recommendation is to freeze it now:** from here a change to the plan is made only when building reveals a real contradiction or a measured fact, and each change is written in the decision log (docs/DECISIONS/).

### 30.2 Decisions: before the first line of code, and those that can wait
**Before the first line of code (all small, none architectural):**
1. Your approval of the final plan (section 28 principle; this document does not ask for it).
2. The application ID and the app's English name (S17), for example a reverse-domain style identifier you own or control; it is permanent once users install it.
3. The GitHub account or organization and the repository name. A private repository is enough for Phase 0; visibility (B7) is decided in Phase 4.
4. The phone you will test on: model and Android version (S17), and whether you can use USB debugging.
5. Who holds the signing key: it is generated on your computer and never enters the repository (22.1); you confirm that you will keep two protected backups.

**Decided inside Phase 0:** B3 (fonts and digit style, from the specimen on your phone), the `targetSdk` and `compileSdk` values (MN-11), the darker `secondary` colour (16), B22 recorded before Phase 2.

**Can wait:** B1, B2, B18, B24 (before Phase 1); B22 (before Phase 2); B4 (Phase 3); B7, B9, B27 (Phase 4); B14 (Phase 6); B11 (Phase 8); B26 (before Phase 10); B8, B13, B21, B23 (before public distribution). Closed and not reopened: A1, B12, B16, B19, B20, B25.

### 30.3 When does code start?
Phase 0 starts as soon as you approve the plan and give the five inputs above. Nothing else is waited for. The first code is the Gradle project skeleton, not a feature. Phase 1 does not start until Phase 0's deliverable is approved by you and B1, B2, B18 and B24 are answered.

### 30.4 Phase 0, step by step
| Step | What is created | Files and folders (section 7) | Who |
| --- | --- | --- | --- |
| 1 | Repository and the five inputs recorded | `docs/DECISIONS/`, `README.md` | You create the empty repository (or authorize me to), I write the files |
| 2 | Gradle skeleton: modules `app`, `core/domain`, `core/data`, `core/designsystem`, `shared/contracts`, `tools`; a version catalog with the dependencies and a recorded reason for each; minSdk 26 | `build.gradle.kts`, `settings.gradle.kts`, `gradle/libs.versions.toml` | I write; the build runs on CI or on your computer |
| 3 | CI: build, unit tests, content check, hard-coded string check, informational APK size report; actions pinned by hash, dependency verification | `.github/workflows/` | I write; GitHub runs it for free on a public repository, and on private ones within its free allowance **[Assumption, check]** |
| 4 | Localization scaffold: `values` and `values-ar`, pseudo-locales, runtime language switch with `AppCompatDelegate` | `app/src/main/res/` | I write; you check on the phone |
| 5 | Design tokens and theme (light and dark, replaceable), with the corrected `secondary` | `core/designsystem/` | I write; you judge colours |
| 6 | Font specimen screen with the candidate fonts, Arabic with and without diacritics, mixed text | `app` | I write; **you judge it on your phone (B3)** |
| 7 | Mockups of Today, Tasbeeh, Library and Settings in Arabic (RTL) and English, for your approval | `docs/mockups/` | I produce them as images or pages; you approve |
| 8 | Contracts as documents and test fixtures: content schema with context tags, evidence and review states; AiProvider interface and Mock design; digest and answer JSON schemas including the schema-derived size limits (15); evidence-guard predicates and `digest_id` (12.9); backend contract and Supabase schema (documents only, nothing deployed) | `shared/contracts/`, `content/schema/`, `backend/` (documents) | I write |
| 9 | Signing: you generate the key on your computer; two protected backups; a test APK signed from the backup | outside the repository | **You**, with my written steps |
| 10 | Baselines: start time, memory and frame timing of the empty shell on named devices | `docs/` | **You run it on the phone;** I give the procedure and read the numbers |

**Tools you need for Phase 0:** Android Studio (free), which brings its own JDK and Android SDK; Git; a GitHub account; your phone with a USB cable (or install APKs from GitHub); `keytool` (part of the JDK) for the key. If CI builds the APK, you can install it from GitHub without building locally **[Recommended, not yet verified]**, but Android Studio is still needed for the emulator and debugging.

### 30.5 What you hold at the end of Phase 0, and how you test it
**You get:** a repository that builds on CI; an installable APK of a themed empty shell with working Arabic and English and a language switch; the font specimen screen; mockups in both directions; the contract documents and fixtures; a verified signing-key backup; recorded baselines on your phone.
**Your tests:** install the APK on your phone; switch language at runtime on Android 8 or 13 and later if you have such a device or emulator; look at the specimen in sunlight and indoors and choose the fonts; read the mockups on the phone; open the CI page and see it green; restore the key from its backup and sign a test APK; read the contract documents for anything you disagree with. Nothing here tests a feature, because Phase 0 has none.

### 30.6 How every later phase runs
For each phase: (1) I write a short plan of its work packages and tests, you glance at it; (2) I implement in small steps, each with its tests, and CI is the compiler and test runner; (3) a signed build is produced; (4) you install it and use it for several days; (5) you report problems as GitHub issues; (6) the bug-fix gate (23) closes everything that loses data, breaks a reminder, crashes or breaks Arabic or English; (7) you approve and the next phase begins. The documents listed in the Project Instructions are updated in the same step as the change.

| Phase | I implement | You test | Moves on when |
| --- | --- | --- | --- |
| 1 Content and tasbeeh | Content build tool, reviewed starter set, library by occasion, tasbeeh | Read every item with its source; count with the app killed in between | Reviewers' approval recorded; nothing unapproved shown; counter survives kills |
| 2 Reminders and prayer times | Schedule engine, priority classes, notification log, prayer times | Live with the reminders for days; compare prayer times with a trusted timetable; reboot, battery saver | T13 lateness recorded per class; times within one minute of references; no data loss |
| 3 Modes, places, audio | Modes, manual places, Media3, downloader, imports, playlists | Download and import a file, turn the screen off, delete the original, fill the storage | Audio and reminders coexist; the forced `onTimeout` test passes |
| 4 Widgets, backup, releases | Widgets, encrypted backup and restore, updater, first signed release | Back up, uninstall, reinstall, restore; update from the app | Restore matches 22.13; wrong files rejected |
| 5 Learning data | Consent screens, signals, retention and fold jobs, digest builders | Switch signals on and off; read "What Rafiq knows"; preview a digest | Digests contain no forbidden field; fold verified; days of real data collected |
| 6 AI core | Supabase, queue, Groq, guard, suggestions | Review the first analyses on your own data; approve or reject proposals | Failures leave reminders unchanged; limits read from your accounts |
| 7 Background location | Geofences, discovery sampling, Places screen | Carry the phone for two weeks; measure battery and found places | Battery and accuracy acceptable to you |
| 8 Level 3 (optional) | Automatic changes within limits, history, undo | Use it with tight limits | Offered only when every criterion passes |
| 9 Hardening | Security review, accessibility, performance | Walk through with TalkBack and large text | Findings closed |
| 10 Accounts (optional) | Email or Google linking, sync design | Link, sign in on a second phone | Section 21.12 procedure passes |

### 30.7 Can every phase produce an installable APK?
**Yes, technically: every phase ends in a build you can install** (principle in section 28). Until Phase 4 you install it by hand; from Phase 4 the app updates itself. What differs is how much you can judge at once: Phase 0 shows no features; Phases 5, 6 and 7 need days or weeks of real use before their results mean anything (Phase 6 can only analyze data that Phase 5 has accumulated, and Phase 7 needs field days); Phase 6 shows server behavior only through the app's results; Phase 9 adds no feature. If a phase's APK would not be judgeable, it is still produced and is compared against the previous one.

### 30.8 What you prepare: now, and later
| When | Item |
| --- | --- |
| **Now (Phase 0)** | Android Studio and its SDK; Git; a GitHub account; your Android phone with USB debugging enabled; a computer with enough disk space (Android Studio and an emulator need several gigabytes **[Assumption]**); two safe places for the keystore backup; the five inputs of 30.2 |
| Before Phase 1 | A named Arabic reviewer and an English reviewer (B1, B18); decisions B2 and B24 |
| Before Phase 2 | B22 decision; ideally a second phone or a note of which phones you will test on |
| Phase 4 | Your choice of repository visibility (B7) |
| Phase 6 | A Supabase account and project (B14); a Groq account and API key, kept as a secret in the project and never in chat or the repository; Docker only for the optional exit rehearsal |
| Before public distribution | Android developer registration (B8), a CAPTCHA account (B23), the terms and child-data check (B13) |

### 30.9 What I can and cannot do in my working environment
**Checked on 2026-12-11 [Verified]:** my workspace has a JDK and Gradle, Node, Python, Docker and a Chromium browser; I found no Android SDK at the usual locations, and package downloads from the shell are refused, so the Android SDK, Gradle plugins and Kotlin compiler cannot be fetched.
- **I can:** write every source file, build script, JSON schema, SQL migration, backend function, workflow file and document; build and test tools written in Python or Node here (content builder, string check, size derivation, contract validators); render mockups in a browser and check them; compute contrast; review code and plans; read GitHub results through a connected GitHub tool where you authorize it **[Assumption, not tried]**.
- **I cannot (here):** compile Kotlin or build an APK, run an emulator or a phone, test reminders, audio, location or battery, deploy to Supabase, call Groq, or sign a release. **Code I write is therefore untested until CI or your build runs it, and I will say so every time; I will never report an Android feature as working before it has run.** The way to close this gap is CI on GitHub as the compiler and test runner, and you running builds on your phone.
- **Needs you:** installing and using builds, generating and guarding the signing key, creating accounts, entering secrets into their secret stores (never in chat), granting repository access, and every phone-based test (T1 to T14, RT list).

### 30.10 Size, complexity and risk per phase
Sizes are the plan's own rough judgment for one part-time developer, **not measurements and not dates**: S days to two weeks, M two to six weeks, L over six weeks.

| Phase | Size | Risk | Why |
| --- | --- | --- | --- |
| 0 Foundation | M | Low | Mostly documents and a skeleton; a mistake here is cheap to correct |
| 1 Content and tasbeeh | L | **High (non-technical)** | Pace set by review and licences, not code; religious accuracy |
| 2 Reminders and prayer times | L | **High** | Reminder delivery depends on phone makers and standby; this is the core promise of the app |
| 3 Modes, places, audio | M | Medium | Foreground-service limits, downloads, storage |
| 4 Widgets, backup, releases | M | Medium to high | Restore and updates must never lose data |
| 5 Learning data | L | Medium | Many tables and retention rules; correctness of the fold |
| 6 AI core | L, the largest | **High** | Five work packages, two external services, limits unknown until read from your accounts |
| 7 Background location | M to L | **High (battery and device variance)** | Android throttles it; results can only be measured |
| 8 Level 3 | M | Medium | Optional; only after real data |
| 9 Hardening | M | Low to medium | Audit work |
| 10 Accounts | L | Medium | Optional and later |

**The biggest and riskiest:** Phase 6 (size), Phase 2 (importance), Phase 1 (non-technical dependency) and Phase 7 (device-dependent). The MVP is Phases 0 to 7.

### 30.11 Explicit recommendation
**Approve the plan and start Phase 0, on four conditions:** (1) you review this version's audio, backup and Phase 10 text; (2) you give the five inputs of 30.2; (3) you accept that Phase 0 delivers a skeleton and documents, no feature; (4) the plan is frozen as described in 30.1.

**Why:** there is no known blocker for Phase 0; every open item is attached to the phase that can settle it and none of them changes the architecture; further planning cannot produce the missing facts (device timings, real limits, licence answers), only building and measuring can; and Phase 0's outputs (CI, contracts, mockups, signing, baselines) reduce risk for every later phase. If you would rather settle licences or reviewers first, that does not delay Phase 0 because they are needed only before Phase 1.

## History 5. Revision report for v0.3.7 (kept for history; describes the previous version, not current policy)

This was the v0.3.7 report. The current report follows it.

### A. Change Log (v0.3.6 to v0.3.7)

Type: **C** contradiction fixed, **E** error or gap found by the audit and fixed, **K** clarification, **N** new mechanism.

| # | Change | Sections | Type | Reason |
| --- | --- | --- | --- | --- |
| 1 | Retention restated as Category A (routine data, fixed 90-day detail, fold then delete) and Category B (settings, personalization, consent, kept), classified by purpose, with a classification table | 13, 13.1, S1 to S3 | K | Your clarification; v0.3.6 applied the rule to "every kind of data" |
| 2 | Five data classes (A1, A2, B, W, S) replace the four "kinds" A to D, which clashed with the Category A and B names; references updated | 13.1, 21.5, 27 | K | Naming collision |
| 3 | Retention table rebuilt per table with a class for each; added rows for tasbeeh history, ai_transmission_log, fold_log, server_outbox, prayer_day cache, declared structure, daily-question setting | 13.2, 8 | E | Several tables had no rule |
| 4 | weekly_finding moved from "kept without time limit" to 90 days, folded into inference records | 13.2 | E | A detailed analytical record was retained indefinitely |
| 5 | A place the user saved or confirmed is class B and kept; only unconfirmed promoted places follow the 90-day lifecycle | 13.2, 13.3.2 (M6), 17 | E | v0.3.6 would have dropped a user-saved place after 90 days without presence |
| 6 | Consent records and current consent state protected: retention job works from an allow-list of A1 and W tables, a build test requires a declared class for every table, reset and delete-all exclude consent | 13.2, 13.5, 13.6, 8 | N, E | Consent must never disappear under routine cleanup |
| 7 | Long-term pattern currency: regimes, recency weighting derived from the 90-day window, hysteresis, expiry tied to the detail window, question on a contradicted declaration, compact history | 13.3.2, 12.6, 12.10, 8 | N | Your requirement that an old routine not stay current; v0.3.6's 0.9 and "8 weeks" were unexplained |
| 8 | Inference expiry "8 weeks" replaced by "no re-confirmation for 90 days of eligible time" | 12.10, 13.3.2 | E | Unjustified number |
| 9 | Mood: "no mood data by default" removed from the AI request description; 12.11 "sensitive categories start off" rewritten so mood is not excluded; mood sentence added to 12.12; mood classified as routine data; the default-safe statement (AI analysis off until chosen) made explicit | 11, 12.4, 12.11, 12.12, 14.3, 11.8.6 | C | Contradicted the confirmed mood decision |
| 10 | Daily analysis: v0.3.6's deviation-based change gate replaced by a new-data gate (presence and novelty only); first-14-days special case removed; sends nothing on a day without data | 11.8, 11.8.2, 14.2, 21, 27, 28 | C | The deviation test was an analysis on the phone and made the owner's daily analysis conditional |
| 11 | B21 narrowed to public builds only; the personal installation's daily analysis is confirmed (S7); no restricted mode is built | 11.8.2, 27.2, 27.3 | C | Your instruction; the personal behavior is not open |
| 12 | Quota text rewritten: the 58 and 120 install figures and "2.5 times the quota" removed as design arguments; one labeled estimate on placeholder limits remains; limits, budgets, caps and throttling are configuration (`ai_config`, per-install `policy`); the worker reads Groq's rate-limit headers [Verified]; backoff and queueing handle limits | 11.8, 11.8.3, 11.8.5, 21.4, 21.7, 21.11, 29.2 | C, N | An unverified estimate had become an architectural restriction |
| 13 | Per-install caps reworded as deduplication and abuse guards that are configuration, never silent, and not a quota; merging instead of dropping stale dailies | 3, 11.8.3, 21.4 | K | "Do not silently cap the personal installation" |
| 14 | Short-stay fallback worded as complementary, with the limit kept explicit and a test added; section 17's foreground-recognition row no longer implies unmatched positions are stored | 17, 17.1.4, 17.1.7, 27 | C, K | Consistency with the grid-counter design and with your wording |
| 15 | Signal catalog phase for background location corrected from 9 to 7 | 12.8 | E | Contradicted the phase table |
| 16 | Phases 5, 6 and 7 rows updated: class registry, pattern currency, new-data gate, configurable limits, daily-run behavior, short-stay acceptance; tests and acceptance criteria adjusted | 28 | K | Keep phases consistent with the architecture |
| 17 | Decision tables rebuilt: adopted S1 to S17, recommendations R1 to R10, open B-items, phone tests T1 to T12, account checks V1 to V4 | 27 | K | Separate confirmed, recommended, tested and account-dependent items |
| 18 | Old appendices renamed History 1 to 4 (the v0.3.6 change log is History 4) so they do not clash with parts A to D | after 28 | K | Naming |

### B. Consistency Audit

Each row states what was checked and the result. The checks were text searches over the whole document plus a read of every table named; historical sections (History 1 to 4) are excluded because they describe earlier versions and are labeled as such.

| Area | What was checked | Result |
| --- | --- | --- |
| Retention | Sections 3, 6, 8, 12.2, 12.4, 12.6, 12.10, 13, 14, 14.1, 14.2, 17, 21.5, 21.7, 25, 27, 28, 29 for every duration and every statement about deletion | Every duration agrees with 13.2: A1 90 days, A2 kept with currency rules, B kept, W until purpose ends, S1 and S2 short-lived. No text says all detail or all settings are deleted after 90 days |
| Category B | Settings, schedules, personalization, user-saved places, tasbeeh state, consent, quiet hours, declared structure | Listed in 13.2 as class B; none is subject to folding; the retention job cannot reach them (allow-list, registry test) |
| Routine detail kept forever | weekly_finding, daily_finding, inference history, transmission log, exception windows, place episodes, candidate cells, suggestion history | All have a 90-day rule or a compaction rule in 13.2; the previous-regime slot and one-line history are bounded |
| Mood and consent | 11, 11.8.6, 12.2, 12.4, 12.10, 12.11, 12.12, 13, 14, 14.1, 14.2, 14.3, 27, 28, history excluded | Mood is in the digest when AI analysis consent is on; there is no mood switch; nothing excludes it as a "sensitive category"; AI analysis is off by default so nothing is sent by default |
| Daily and weekly | 11.8, 14.2 diagram and tables, 21.4, 21.6, 21.8, 27.2, 28, 29 | One definition: daily runs every day with meaningful new data and sends nothing on an empty day; weekly deeper and reuses findings; "change gate" renamed everywhere to "new-data gate" |
| Groq quota | 11.8.3, 11.8.5, 21.4, 21.7, 21.11, 27, 28, 29.2, 29.3 | The only figures are the placeholder arithmetic in 11.8.5 and its restatements, each labeled an estimate; limits are configuration; no section uses them to restrict the personal installation. The rate-limit headers are the only newly verified provider fact |
| B21 | 11.8.2, 27.2, 27.3, 29.3 | Limited to public builds everywhere |
| Location | 12.8, 17, 17.1.1 to 17.1.7, 14.2, 21.5, 27, 28 | No section implies continuous tracking; raw samples are deleted after processing; section 17 no longer says unmatched positions are clustered from stored fixes; short-stay wording agrees across 17.1.4, 17.1.7, 27, 28 |
| Phase dependencies | Phase table, 12.8 phase column, 17 phase column, section 28 dependency line | Phases 5, 6, 7 agree; background location is Phase 7 everywhere; place data joins the existing digest after Phase 7 |
| Decision tables and cross-references | 27, 29 and every "(see N)" reference touched by renumbering | Numbering unchanged for sections 1 to 28 (13.3.1 and 13.3.2 are subsections of 13.3); references to old kinds A to D replaced; B21 and the 14-day rule appear only in history |

**Result of the audit: passed**, with the audit's own findings listed as changes 3 to 8, 14 and 15 in part A. Limits of the audit: it checks the text for consistency; it does not verify any Android or provider behavior not marked [Verified].

### C. Remaining Practical Tests

**Decisions already confirmed by you (not to be reopened):** S1 to S17 in 27.1, including the mood decision, the daily analysis for your installation, the fixed 90-day rule, closed items A1, B12, B16, B19, B20, and Groq's role.

**Engineering recommendations (open to your review, not tests):** R1 to R10 in 27.2.

**Needs practical testing on your phone or your data:** T1 to T12 in 27.4, in Phases 5 to 7. Notably the location tests T1 to T6, T9 and T12 (delivery rate, battery, sampling ceiling, geofence reliability, which places are found automatically), the definition of meaningful new data (T7), and the recency factor and pattern thresholds (T10, T11).

**Needs checking in your Groq or Supabase account:** V1 to V4 in 27.5: the real limits of the chosen Groq model on your plan, the window each rate-limit header describes, the Supabase free-plan limits that touch the worker, and project room for B14. Until V1 is done the figures in 11.8.5 stay placeholders.

### D. Remaining Open Decisions

Only decisions that are genuinely yours to make, each needed later in the plan, none blocking approval of v0.3.7: **B1** and **B18** (content reviewers and rigor, start of Phase 1), **B2** (translation source and starter hadith set, Phase 1), **B3** (fonts and digit style, Phase 0 mockups), **B4** (audio sources, Phase 3), **B7** (repository visibility, Phase 4), **B9** (database encryption, Phase 4), **B14** (Supabase project or schema, start of Phase 6), **B11** (Level 3 readiness values, Phase 8), **B8**, **B13** and **B21** (before public distribution; B21 concerns public builds only).

**Not reopened:** A1, B12, B16, B19, B20. Your installation's daily analysis is decided, not open.

## History 6. Revision report for v0.3.8 (kept for history; its open-decision list is superseded by the v0.3.9 report)

Section 29 stays the last numbered section. Parts: A change log against v0.3.7, B investigation findings, C consistency audit, D tests and checks not executed, E open decisions. Type: **C** contradiction fixed, **E** error or gap fixed, **N** new mechanism or decision, **K** clarification, **U** unresolved and recorded.

### A. Change Log (v0.3.7 to v0.3.8)

| # | Change | Sections | Link | Type |
| --- | --- | --- | --- | --- |
| 1 | Reminder Reliability Policy: classes P1 to P5 mapped to alarm types, App Standby buckets and Android 12+ delays stated, per-class lateness thresholds measured (T13) instead of the fixed 60 minutes, owner diagnostics, no guarantee claimed | 3, 19, 19.1, 26, 29.2, 29.4, 28 Phase 2 | RC-1, CR-1, RT-1, RT-2, RT-10 | C, N |
| 2 | USE_EXACT_ALARM versus SCHEDULE_EXACT_ALARM deferred to before Phase 2 as B22, options and Play/GitHub effects documented | 19.1, 27.3 | RC-1, S22 | N |
| 3 | Section 15 rewritten for Supabase: anonymous JWT, Postgres counters, invite code, attempt limits, global budget, automatic kill switch, CAPTCHA before public use, private schema, revoked grants, deny-all RLS, Vault, scheduled cleanup; Render-era wording removed | 15, 21.4, 21.7, 21.8 | RC-2, RC-10, MJ-1, MJ-2, MJ-10 | C, N |
| 4 | Fixed 16 KB cap removed; limit per analysis kind derived from the schema's worst case plus margin, kept in `ai_config`, tested with a generated worst-case digest; the "8 to 20 KB" and "about 20 KB" figures reworded; oversize handling defined | 15, 21.7, 21.11, 11.8.5 | RC-3, MJ-3, MN-14 | C |
| 5 | Mood sentence in 9 corrected (declared state is sent to the provider as a code under the AI consent) | 9 | RC-4, MJ-4 | C |
| 6 | Mood collection and storage moved to Phase 5; Phase 3 keeps manual selection that stores nothing | 12.4, 28, 27.1 | RC-6, MJ-6, S19 | C |
| 7 | Steps: daily total plus activity level; "24 numbers" and hourly series removed; no added polling | 12.2, 12.8, 14.2, 28 | RC-5, MJ-5, S20 | C |
| 8 | Groq content ranking extended to candidates with different scores inside one tag; Prescribed and General separate; display-time re-validation against `content_ref_status` | 9, 11.8.6, 22.12 | OI-6, RC-4, S21 | N |
| 9 | Phase 3 audio limited to user files and at most one credential-free source; `onTimeout` acceptance criterion | 10, 27.3 (B4), 28 | RC-7, MJ-7 | C, N |
| 10 | Evidence-guard predicates per inference type and local `digest_id` made Phase 0 contracts | 12.9, 28 | RC-8, MJ-8 | N |
| 11 | Travel and time-zone question for the prayer-time location; Hijri plus or minus one day | 18 | RC-9, MJ-9, MN-12 | N |
| 12 | Worker replies immediately, result read from the table; pg_cron limits; `cron.job_run_details` cleanup | 21.4, 21.8, 15 | RC-10, MJ-10, RT-6 | N |
| 13 | Render-era leftovers removed (assumption 10, test wording, install token wording, hosting text) | 2, 3, 14.2, 25 | RC-11, MN-1 | C |
| 14 | Developer verification updated (limited distribution up to 50 devices, no ID, no fee; unverified parts marked); B8 narrowed | 22.10, 27.3 | RC-11, MN-2 | E |
| 15 | GitHub unauthenticated API limit (about 60 an hour per IP) recorded with daily check, conditional requests and manifest fallback | 22.4 | MN-3, RT-7 | E |
| 16 | "Ignored notification" defined; restore on a new device, consent withdrawal and outbox on app open specified | 19.2 | MN-4 to MN-8 | K |
| 17 | Geofence short-stay wording (radius 100 to 150 m or more, latency not guaranteed, ENTER) and a place-linked-schedule question | 17.1.4 | MN-9, MN-10 | K |
| 18 | `targetSdk` and `compileSdk` decision placed in Phase 0 | 28 | MN-11 | K |
| 19 | Passwordless anonymous identity added as a decision with security review, loss-on-uninstall statement, optional linking in Phase 10 and a merge limit | 21.12, 15, 21.5, 21.7, 28 Phase 10, 27 | S18, user instruction | N |
| 20 | Licence findings for Tanzil, Sunnah.com, QuranEnc, AlQuran.cloud, Hisn al-Muslim, Quranpedia recorded; withdrawal mechanism stated | 9, 22.12 | Investigation 4 | U, K |
| 21 | `secondary` colour contrast failure recorded and restricted; edge-case list and RTL checks added | 16 | Investigation 3 | E, U |
| 22 | Decision tables extended: S18 to S23, R11 to R13, B22 to B26, T13, T14, V5, V6 | 27 | all above | K |
| 23 | Previous report kept as History 5; summary and header replaced | top, end | - | K |

### B. Investigation findings (what was and was not verified)

| Area | Verified (source, date) | Not verified, left open |
| --- | --- | --- |
| Supabase anonymous auth | Role `authenticated` with `is_anonymous`; no automatic deletion; 30 sign-ins per hour per IP; CAPTCHA support; linking needs Manual linking, keeps the data, needs a session refresh, fails if the email exists; restrictive-policy pattern (Supabase documentation, retrieved 2026-12-08 to 2026-12-10) | Native Android CAPTCHA; MAU counting of anonymous users; pg_net timeout; `verify_jwt` off with `auth: 'secret'`; Kotlin client session persistence |
| Performance (4) | Design rules reviewed against the Standby, Doze and foreground-service facts above | Every number: no device was available, nothing was measured; weak-phone claims stay unverified |
| Localization and RTL (5) | Compose layout mirroring and `TextDirection` APIs exist (documentation) | Arabic shaping, diacritics, mixed text, digits and fonts on a real screen |
| UI/UX (16) | Contrast computed for every token pair: one failure (`secondary` on `background`, 4.42:1) | Rendered screens, TalkBack, 200 percent scaling |
| Religious content (9) | Tanzil terms from secondary copies; Sunnah.com restrictions quoted from its About page; QuranEnc home page statement; AlQuran.cloud text sourced from Tanzil | Tanzil primary terms; QuranEnc Terms and Policies and per-translation conditions; Saheeh and Noor editions; Sunnah.com English rights; Hisn al-Muslim wording; Quran Foundation terms not re-read; fonts |

This is documentation and calculation only; it is not legal advice and no practical test is claimed.

### C. Consistency audit

The audit was semantic: for each topic every statement was read in sections 2, 3, 4, 9 to 15, 17 to 19, 21, 22, 25 to 29, not only searched by word. History sections are excluded.

| Topic | Result |
| --- | --- |
| Reminders | 3, 19, 19.1, 26, 28, 29.2, 29.4 now agree: classes, exact versus inexact by B22, measured thresholds; the 60-minute rule and "inexact by default, opt-in exact" remain only in History |
| Identity and security | 14.2, 15, 21.4, 21.5, 21.7, 21.8, 21.12, 28, 29.1 agree: anonymous JWT, no table access for the role, private schema, Vault, cleanup; no section mentions a Render host or an in-memory limiter. Invite code is required only to switch on AI, so it does not contradict "no registration prompt" |
| Request size | 15, 21.7, 21.11, 11.8.5 give no fixed figure; the 16 KB and 20 KB statements remain only in History and in the change log |
| Mood | 9, 11.8.6, 12.4, 13, 14.2, 28 agree: manual selection stores nothing in Phase 3; storage and the daily question begin in Phase 5 with the privacy screen |
| Steps | 12.2, 12.8, 14.2, 28 agree: daily total and level |
| Ranking | 9, 11.8.6, 22.12 agree on re-validation; Groq never writes text |
| Groq role and 90-day rule | Unchanged in 11.8, 12.9, 13; the guard stays a check of Groq's claims, not a replacement for analysis |
| Phase order | Unchanged (0 to 10); Phase 3 audio and mood scope reduced, B22 added as a Phase 2 prerequisite |
| Identity versus restore and backup | 15 (backup disabled), 19.2 and 21.12 agree: a restore creates a new anonymous user and the encrypted export carries the data |

**Result: passed after the fixes listed in A.** Contradictions found by this audit and fixed: the install-token wording in the 14.2 table, the Phase 3 title that still named the mood question, and the Render-era assumption 10. Limit: the audit checks the text, not Android or provider behavior.

### D. Tests and checks not executed (none counted as passed)

**Needs a phone:** RT-1 and RT-2 (alarm lateness by bucket, after reboot and in Doze; T13), RT-10 (restricted bucket), the forced `onTimeout` test, geofence and location tests T1 to T6, T9, T12, Arabic rendering and layout tests, battery tests, T14.
**Needs your Supabase or Groq account:** anonymous sign-in limit and cleanup (RT-5, V5), CAPTCHA from native Android (RT-9, B23), pg_net timeout and `auth: 'secret'` (RT-6, V6), session persistence (RT-8), Groq limits (V1, V2), V3, V4.
**Needs a network check I could not make:** GitHub API limit behavior (RT-7), Tanzil primary terms, QuranEnc terms, Sunnah.com permission.

### E. Remaining open decisions

**B22** (before Phase 2), **B1**, **B18**, **B2**, **B24** (start of Phase 1), **B3** (Phase 0), **B4** (Phase 3), **B7**, **B9** (Phase 4), **B14**, **B25** (Phase 6), **B11** (Phase 8), **B26** (Phase 10), **B8**, **B13**, **B21**, **B23** (before public distribution). Open values: the darker `secondary` colour, the per-class lateness thresholds, the request-size margin.

**Not reopened:** A1, B12, B16, B19, B20, S1 to S17, the phase order, Groq's role, the 90-day rule.

This plan is not finally approved. I will wait for your review.

## History 7. Revision report for v0.3.9 (kept for history)

### Change log (v0.3.8 to v0.3.9)

| # | Change | Sections | Request |
| --- | --- | --- | --- |
| 1 | New 22.13: manual encrypted backup, user-chosen save location, contents and exclusions, restore after reinstall or on a new phone, replace-with-confirmation and safety copy, consent and permissions asked again, explicit statement that the anonymous user restores nothing and recovery depends on the file | 22.13, 21.12, 19.2, 28 Phase 4 | Point 1 |
| 2 | B25 removed from open decisions and recorded as S24; creation at the first opportunity with internet; never blocks offline use | 21.12, 27.1, 27.3 | Point 2 |
| 3 | B26 turned into eight Phase 10 requirements for linking to an email that already has an account: explicit consent, no silent switch, no merge or replacement of local data, no foreign key from `user.db` to the account id, safety backup offered, server-side cleanup, tests | 21.12, 27.3 | Point 3 |
| 4 | New optional open item B27 (scheduled automatic backup), not built | 22.13, 27.3 | Point 1 |
| 5 | Phase 4 acceptance "recovers everything" narrowed to the backup's scope | 28 | Point 1 |

### Consistency check (semantic)
Backup is now described the same way in 15 (backup disabled, own export), 19.2, 21.6, 21.12, 22.13 and Phase 4: manual, user-chosen location, no account involved. B25 no longer appears as open in 27.3; it remains only inside History 6. The Phase 10 row, 21.12 and B26 agree. No architecture, phase order or Groq role changed.

### Remaining open decisions
**B22** (before Phase 2), **B1**, **B18**, **B2**, **B24** (Phase 1), **B3** (Phase 0), **B4** (Phase 3), **B7**, **B9**, **B27** (Phase 4), **B14** (Phase 6), **B11** (Phase 8), **B26** (before Phase 10, whether to offer recovery at all), **B8**, **B13**, **B21**, **B23** (before public distribution). No practical test has been executed; the tests in 22.13 and 21.12 are written, not run.

## Revision report for v0.3.10

### Change log (v0.3.9 to v0.3.10)

| # | Change | Sections | Request |
| --- | --- | --- | --- |
| 1 | Audio catalog moved from `user.db` to `content.db`; `audio_download`, `audio_import`, playlists stay in `user.db`; no foreign keys across databases, stable keys and `content_ref_status` instead; separate JSON catalog refresh removed | 8, 10, 13.2, 7 | Audio 1 |
| 2 | Files hosted outside the app, never in the database or APK; four recording states; offline-disabled download | 10 | Audio 1 |
| 3 | Personal files: File Picker, copy versus link compared, first version copies and offers no linking, with the reason | 10 | Audio 2 |
| 4 | Backup: no audio files of either kind, no option to include imports; behavior of playlist items after restore; re-import keeps order | 10, 22.13 | Audio 3, Correction 1 |
| 5 | Phase 10 wording: no account-data merge; confirmed sign-in switch only | 28 | Correction 2 |
| 6 | Catalog references in sections 2, 3, 6 and 21 aligned (offline browsing, content-package updates) | 2, 3, 14, 21 | consistency |
| 7 | Phase 3 and Phase 4 rows adjusted (catalog in content.db for the one credential-free source, copy-only import, the four states) without changing order | 28 | consistency |
| 8 | New section 30, implementation start plan (ten questions and a recommendation) | 30 | Request 3 |
| 9 | Decisions S25 to S27 added | 27.1 | all |

### Consistency check (semantic)
The audio design was re-read in sections 2, 3, 7, 8, 10, 13.2, 21, 22.13, 27 and 28: the catalog is in content.db everywhere; user.db holds only downloads, imports and playlists; no section still says that catalog browsing needs internet or that imports can be linked or backed up. Phase 10, 21.12 and B26 agree: no merge, no replacement of the local database. Phase order, Groq's role and the 90-day rule are unchanged. One consequence to note: a recording link that breaks at its source can be corrected only by a new content package or app release, which is accepted because audio is not time-critical.

### Open decisions after this version
**B22** (before Phase 2), **B1, B18, B2, B24** (before Phase 1), **B3** (Phase 0), **B4** (Phase 3, including which host serves the audio files), **B7, B9, B27** (Phase 4), **B14** (Phase 6), **B11** (Phase 8), **B26** (before Phase 10), **B8, B13, B21, B23** (before public distribution). The five Phase 0 inputs are listed in 30.2. No practical test has been executed; every test in this plan is written, not run.

This plan is not finally approved. I will wait for your review.
