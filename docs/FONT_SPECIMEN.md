# Font specimen (decision B3)

**What exists now:** a screen in the debug app (Shell → "Font specimen") showing Arabic without and with diacritics, mixed Arabic/Latin text, digits and five sizes. It uses the platform serif/sans families because the candidate font files cannot be fetched from the build environment used so far.
**Sample text** is a neutral sentence, never religious text (plan 9: religious text is not typed by hand).

**Candidates (plan 5, provisional):** interface: IBM Plex Sans Arabic + IBM Plex Sans; adhkar/hadith: Amiri; Quran: Amiri Quran; fallback: Noto Sans Arabic + Noto Naskh Arabic. All believed to be SIL OFL; **each licence file must be confirmed before bundling** (not yet done).

**Not done / blocked:** bundling the font files in `app/src/main/res/font/` and switching `RafiqFonts` (core/designsystem) to them; judging on the Honor X7b (owner). Next step is a manual CI job that downloads the files from their official repositories and records the licence text and SHA-256 (see `docs/PHASE0_PROGRESS.md`).
