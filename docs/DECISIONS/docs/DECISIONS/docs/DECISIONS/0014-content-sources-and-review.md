# 0014 - Content sources and who reviews

Status: decided by the owner on 2026-12-24, relayed in two messages the same day (10:18 and 21:01). Closes B1, B2, B18 and B24 for Phase 1. Applies to plan section 9 (religious content), section 14 and `docs/DATABASE.md`.

## 1. Who reviews (B1, B18)

- **The reviewer is the owner himself.** His words: "انا اللي هراجع في الاخر" and "انا المرجع ان شاءالله". No other reviewer is named, and none is to be looked for.
- **Rigor (B18): one reviewer, plus the automated checks.** One reviewer means the owner.
- Consequence for the schema: "reviewed" means reviewed by the owner. An item he has not reviewed is unreviewed, and per his decision of the same day an unreviewed text inside an occasion set is simply not part of the reviewed output - no warning, no badge, and the build tool does not refuse it.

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
