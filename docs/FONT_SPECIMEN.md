# Font specimen (decision B3)

**Where:** debug app, Shell → "Font specimen". The direction is in `docs/DECISIONS/0010`; **final sign-off is the owner's, on his phone.** Layout and colours are provisional.

**Faces:** Amiri (Arabic body and adhkar), IBM Plex Sans Arabic (small Arabic labels, shown beside Amiri for comparison), Source Serif 4 (English). Files, licences and hashes: `docs/FONT_LICENSES.md`.

**The screen shows:** Arabic without and with diacritics; the two label faces; Latin; mixed Arabic and Latin in each face; digits in both styles and in the current app language; five sizes (14, 18, 22, 28, 36 sp) in Arabic and English; right-to-left and left-to-right layout.

**Sample text** is a neutral sentence, never religious text (plan 9: religious text is not typed by hand).

**Digits:** they follow the app language, Arabic-Indic in Arabic and Western in English. There is no switch.

**Screenshots:** the CI emulator jobs upload `specimen-png-api-26`, `-34` and `-35` (`SpecimenScreenshotTest`), pages `specimen-<ar|en>-<n>.png` at 1080x2412, 480 dpi. They are Android rendering on an emulator, not the phone.

**What to check on the phone:** readability indoors and in sunlight; diacritics not clipped or colliding; whether labels look right in Plex or should be Amiri; Arabic inside an English line (in Source Serif it falls back to the phone's own Arabic font).
