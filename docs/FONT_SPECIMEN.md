# Font specimen (decision B3)

**Where:** debug app, Shell → "Font specimen". The decision is `docs/DECISIONS/0010`, **signed off by the owner on 2026-12-23**: first on the direction (one Arabic face, Amiri, everywhere; Source Serif 4 for Latin), then on the device, from the debug APK built from `main` at `78f129c` (CI run 51342666812). Layout and colours are provisional.

**Faces:** Amiri for all Arabic, body, adhkar and the small labels; Source Serif 4 for English. Files, licences and hashes: `docs/FONT_LICENSES.md`.

**The screen shows:** Arabic without and with diacritics; the small Arabic label style in Amiri; Latin; mixed Arabic and Latin in each face; digits in both styles and in the current app language; five sizes (14, 18, 22, 28, 36 sp) in Arabic and English; right-to-left and left-to-right layout.

**Sample text** is a neutral sentence, never religious text (plan 9: religious text is not typed by hand).

**Digits:** they follow the app language, Arabic-Indic in Arabic and Western in English. There is no switch.

**Screenshots:** the CI emulator jobs upload `specimen-png-api-26`, `-34` and `-35` (`SpecimenScreenshotTest`), pages `specimen-<ar|en>-<n>.png` at 1080x2412, 480 dpi. They are Android rendering on an emulator; the sign-off that counts is the owner's on his own phone, given on 2026-12-23.

**What was checked on the phone:** readability indoors and in sunlight; diacritics not clipped or colliding; labels in Amiri (the owner's answer, 2026-12-23); Arabic inside an English line, where Source Serif falls back to the phone's own Arabic font.
