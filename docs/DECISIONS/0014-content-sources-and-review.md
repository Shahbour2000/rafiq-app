# 0014 - Content sources and who reviews

Status: decided by the owner on 2026-12-24, relayed in two messages the same day (10:18 and 21:01). Closes B1, B2, B18 and B24 for Phase 1. Applies to plan section 9 (religious content), section 14 and `docs/DATABASE.md`.

## 1. Who reviews (B1, B18)

- **The reviewer is the owner himself.** His words: "انا اللي هراجع في الاخر" and "انا المرجع ان شاءالله". No other reviewer is named, and none is to be looked for.
- **Rigor (B18): one reviewer, plus the automated checks.** One reviewer means the owner.
- Consequence for the schema: "reviewed" (the state `approved`, plan section 9) means reviewed by the owner. An item he has not reviewed is unreviewed, and per his decision of the same day an unreviewed text inside an occasion set is simply not part of the reviewed output - no warning, no badge, and the build tool does not refuse it.

## 2. Sources (B2, B24)

- **Quran, Arabic:** an accredited Quran site. **Tanzil** is the named one. The text is stored exactly as published.
- **Hadith, Arabic and English:** **sunnah.com**.
- **English translation:** **sunnah.com**.
- **Adhkar:** from the Quran and the Sunnah.
- The owner's position, quoted in the relay: "المواقع دي لوجه الله وكلام الله مش ملك حد". He was told once that a modern English translation is a translator's work and carries rights, and that the source is recorded with every text so that swapping a source is a change in one place. He decided to proceed on that basis. **The decision is his and is not reopened.**

## 3. The engineering condition that stays

- Every text is stored with its own source row and its version: source name, kind, publisher or translator, edition or version, URL, retrieved date, checksum, and the licence field as recorded.
- Replacing a source or a translation is therefore a data change, not a code change.
- No text is ever edited in place; display-only transforms (search folding, font substitution) happen at read time.

## 4. What this does not change

- No religious content reaches a public release without the owner's review.
- Withdrawal: if a source is withdrawn, a content package hides those keys (plan 22.12).

## 5. Licence values (2026-12-27)

They are in `content/licences.json`, set by the rule of section 6.

| Licence | Status | Terms page read | What it says |
| --- | --- | --- | --- |
| `tanzil` (Quran, Arabic) | cleared | <https://tanzil.net/docs/Text_License>, 2026-12-27 | Creative Commons Attribution 3.0: verbatim copies only; name Tanzil Project and link to tanzil.net; the copyright notice travels with the text |
| `sunnah_com` (hadith, Arabic and English) | pending | <https://sunnah.com/about>, 2026-12-27 | No scraping or mass reproduction of whole books or collections; individual hadith or selections allowed for teaching or presentation |

- **Tanzil, before any release:** the app must show the source with a working link to tanzil.net, and the copyright notice of the downloaded file must travel with `content.db`. Neither exists yet.
- **sunnah.com, why pending:** the page does not mention bundling a selection in an app. Until written permission, or API terms that allow it, no hadith or translation from it ships.
- **No source is named for an English translation of the Quran.** Section 2 gives sunnah.com for "English translation", which is a hadith source.
- **QuranEnc, the candidate of plan 9, terms read on 2026-12-27** (<https://quranenc.com/ur/browse/afar_hamza>, not chosen, so no row): no change to the content; name the publisher and QuranEnc.com; state the translation's version; report any note on the translation to them; keep it at their latest version; no inappropriate advertising. Apps and offline copies are not mentioned. The terms of the particular English translation still have to be read on its own page.
- **QuranEnc is the source** (owner, 2026-12-28). The translation is not chosen yet. One candidate's page was read on 2026-12-28 through the same web-reading tool: the Rowwad Translation Center's English translation, <https://quranenc.com/en/browse/english_rwwad/14>, version V1.0.22: the same six terms. Apps and offline copies are not mentioned there either. No row until one is chosen.

## 6. A licence is never guessed (2026-12-27)

The owner's rule: no source is recorded `cleared` unless someone has actually read its licence page, and the record carries the link to the page, the date it was read and a one-line summary. When in doubt it stays `pending`. `tools/build_content.py` refuses a cleared licence without the three.

- The pages above were read by Claude through a web-reading tool that returns a processed version of the page, not the raw file.
- Plan section 9 also asks for a hash of the saved terms page. That hash is **not** recorded, because the raw page was not saved. Saving each page and recording `evidenceHash` is left to do.
