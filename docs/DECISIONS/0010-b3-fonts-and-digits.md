# 0010 - B3 direction: fonts and digit style

Status (2026-12-23): **signed off by the owner, and signed off again on the device.** He answered on the direction first: drop the build gate, and everything Arabic is Amiri. He then installed the debug APK built from `main` at `78f129c` (CI run 51342666812) and approved the specimen on his phone. The label face below is therefore Amiri, not IBM Plex Sans Arabic. Phase 0 is closed with this choice locked.

## Owner's direction (2026-12-22)

- Arabic text uses a Naskh face: **Amiri**.
- English uses **Source Serif 4**. This replaces the plan's provisional IBM Plex Sans for English.
- Digits follow the app language: **Arabic-Indic (١٢٣) in Arabic, Western (123) in English**. This replaces the plan's provisional "Western digits with a switch" (B3 row of plan v0.3.10, and the digit-style line of section 5). There is no digit switch.

The plan file is not edited. Where it differs, this record wins.

## Implementation choices (engineer's, open to the owner)

| Role | Face |
| --- | --- |
| Arabic body, titles and adhkar | Amiri |
| Small Arabic UI labels (`label` style) | Amiri (owner's answer, 2026-12-23) |
| Latin, all roles | Source Serif 4 |

- The label face was IBM Plex Sans Arabic at first, because at label sizes it was easier to read when both were rendered from the bundled files on a desktop. The owner overruled it on 2026-12-23: one Arabic face, Amiri, everywhere. `RafiqFonts.labelArabic` and the `specimen_face_plex` string are removed with that answer; the IBM Plex Sans Arabic files stay in `res/font` unused for now.
- Digits: `localizeDigits(text, languageTag)` in `core:domain`. The caller passes the language of the resources in use. The platform default locale is not read. Only digits change; product names such as "Source Serif 4" are written as they are.

## Still open

- Design, layout and colours. The current theme is a provisional frame and nothing here decides them.
- Faces for Quran text and fallbacks (plan section 5) are not part of this direction.
- The IBM Plex Sans Arabic files (`plex_sans_arabic_regular.ttf`, `plex_sans_arabic_bold.ttf`) and their licence text are now unused. Removing them is a separate decision.

## Closed by the sign-off (2026-12-23)

- There is no build gate on B3. The owner dropped that requirement, so no Gradle property has to be set and no build fails when the decision is absent; the decision lives in this record and in `Fonts.kt`.
- `plex_sans_variable.ttf` (IBM Plex Sans, Latin), its row in `docs/FONT_LICENSES.md` and its bundled licence text `ibm-plex-sans-OFL.txt` were removed; nothing referenced them.
