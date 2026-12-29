# 0030 - Two sources for every Quran verse

Status: the rule decided by the owner, 2026-12-28; how it is applied below is **proposed**. Applies to plan section 9, sourcing step 4, and `tools/build_content.py`.

The owner approved the Rowwad translation from QuranEnc (0023) and asked for a second source for every verse.

- An approved `quran_ayah` unit carries `secondSourceKey`, and so does each approved translation of it. Both the Arabic and every approved translation: confirmed on 2026-12-29 (leave the rule as built, do not narrow it).
- The second source is a source row other than the first. Whether it is independent of the first is the reviewer's judgment.
- The build checks that it is named, not that the wordings match: the second text is not stored. The comparison is the reviewer's.
- It is a review record: it does not ship, so it needs no cleared licence.
