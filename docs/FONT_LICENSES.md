# Bundled font licences (Phase 0, item 6)

Every file below was downloaded from `google/fonts` at commit `99c71a05dd6b9e1224bd42d3ecef52ad91f72f65`, the same commit the `fonts-fetch` workflow pins, and copied unchanged into `core/designsystem/src/main/res/font/`. Nothing was modified, so the Reserved Font Name clauses do not apply.

| File | Family | Licence (METADATA.pb) | SHA-256 |
| --- | --- | --- | --- |
| `amiri_regular.ttf` | Amiri | OFL | `ab391c4147d054c48976e98322ad0eefe1427aa0e0502a12a4c75d80a70cfcd7` |
| `amiri_bold.ttf` | Amiri | OFL | `cfccb794268e7d573d857e6d6a67f89cf8a053e8ffd85dfa0c8ec1bb36fc4827` |
| `plex_sans_arabic_regular.ttf` | IBM Plex Sans Arabic | OFL | `6f611412270a132bbac838da9259d4c68569b4175f3b3b8fa3fa36a30b56dab9` |
| `plex_sans_arabic_bold.ttf` | IBM Plex Sans Arabic | OFL | `691e0c891a38637ae6bbdb69700f8042cb0724a137bee615068ffdb92244f61f` |
| `source_serif_4.ttf` | Source Serif 4 | OFL | `97b2d4da6e3cb494b5a1e66ae176914d852ccabef49e0c02c0df25f3e39aca0b` |

Licence headers as published:

- Amiri: `Copyright 2010-2022 The Amiri Project Authors (https://github.com/aliftype/amiri).` — SIL Open Font License 1.1.
- IBM Plex Sans Arabic: `Copyright © 2017 IBM Corp. with Reserved Font Name "Plex"` — SIL Open Font License 1.1.
- Source Serif 4: `Copyright 2014 The Source Serif 4 Project Authors (https://github.com/adobe-fonts/source-serif)` — SIL Open Font License 1.1.

The full OFL 1.1 text of every shipped family is also bundled with the app in `core/designsystem/src/main/assets/licenses/` (amiri-OFL.txt, ibm-plex-sans-arabic-OFL.txt, source-serif-4-OFL.txt), taken unchanged from the same commit, so the licence travels with the fonts in the APK.

Decision B3, signed off by the owner on 2026-12-23: Arabic text in a Naskh face — Amiri — for all Arabic including the small labels, Source Serif 4 for the English, and numerals follow the app language, Arabic-Indic (١٢٣) in Arabic and Western (123) in English. `plex_sans_variable.ttf` (IBM Plex Sans, Latin) and its licence row and bundled licence text were removed with this sign-off; nothing referenced them. The IBM Plex Sans Arabic files stay in `res/font` for now, unused and harmless.
