# 0010 - B3 direction: fonts and digit style

Status (2026-12-23): **direction given by the owner; final sign-off pending** until he has seen the specimen screen on his phone (Honor X7b).

## Owner's direction (2026-12-22)

- Arabic text uses a Naskh face: **Amiri**.
- English uses **Source Serif 4**. This replaces the plan's provisional IBM Plex Sans for English.
- Digits follow the app language: **Arabic-Indic (١٢٣) in Arabic, Western (123) in English**. This replaces the plan's provisional "Western digits with a switch" (B3 row of plan v0.3.10, and the digit-style line of section 5). There is no digit switch.

The plan file is not edited. Where it differs, this record wins.

## Implementation choices (engineer's, open to the owner)

| Role | Face |
| --- | --- |
| Arabic body, titles and adhkar | Amiri |
| Small Arabic UI labels (`label` style) | IBM Plex Sans Arabic |
| Latin, all roles | Source Serif 4 |

- Plex for labels: rendered from the bundled files at label sizes (FreeType with raqm on a desktop, not Android), Plex Sans Arabic was clearly easier to read than Amiri. The specimen shows both so the owner can overrule it.
- Digits: `localizeDigits(text, languageTag)` in `core:domain`. The caller passes the language of the resources in use. The platform default locale is not read. Only digits change; product names such as "Source Serif 4" are written as they are.

## Still open

- The owner's sign-off on the phone.
- Design, layout and colours. The current theme is a provisional frame and nothing here decides them.
- `plex_sans_variable.ttf` (IBM Plex Sans, Latin) is no longer referenced. It and its licence text can be removed once B3 is signed off.
- Faces for Quran text and fallbacks (plan section 5) are not part of this direction.
