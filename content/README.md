# Content

The source of truth for `content.db` (plan section 9). Every `*.json` here, outside `schema/`, is part of one package.

| File | Holds |
| --- | --- |
| `package.json` | The package's version and date |
| `occasions.json` | When something applies |
| `contexts.json` | Context facets and tags |
| `licences.json` | One licence per source (decisions 0014, 0023); `tanzil` is cleared, `sunnah_com` and `quranenc_rowwad` are pending |

No religious text is in the repository yet. The owner reviews it (decision 0014); nobody writes it from memory, and no AI writes, completes or corrects it.

## Adding a text

A file may hold any part of the schema (`schema/content.schema.json`); a complete shape is in `schema/fixtures/valid/`.

1. A licence in `licences.json`. It is `pending` until its licence page has been read; `cleared` needs `evidenceUrl`, `reviewedOn` and `evidenceSummary` (decision 0014 section 6).
2. A source row: name, kind, translator or publisher, edition, URL, the date it was retrieved, and the licence.
3. The unit: `arabicText` exactly as the source publishes it, and `contentHash`. A hadith also needs `hadithGrade`.
4. At least one reference. A `prescribed` context needs the reference that says so.
5. Translations from a published translation, each with its own source. A text ships only with an approved English one.
6. Collection items (order and count) and unit contexts.
7. A Quran verse (`quran_ayah`) and each of its translations also carry `secondSourceKey`: a second source, with its own source row, that you compared the wording with (decision 0030). It is not shipped.

The Android build runs the tool on this folder (decision 0024), so it needs Python 3 with `jsonschema`; a problem in any file fails the build.

A row's `reviewStatus` is one of the five states of plan section 9. Only `approved` rows ship, and only the owner sets `approved`.

| State | Meaning |
| --- | --- |
| `draft` | New, not yet looked at |
| `in_review` | The owner is checking it, or a conflict is unsettled |
| `approved` | Ships |
| `disputed` | Was approved and has been challenged |
| `withdrawn` | Taken back |

An `approved` text, translation or context link also carries `reviewedBy`, `reviewedOn` (`YYYY-MM-DD`) and `revision` (1, then one more for each correction). From revision 2 it also carries `revisionReason`, a short line saying why it was corrected. A `general` link carries a short `note` saying why the text fits. These stay in the content files and are not shipped; `reviewedBy` is a short handle or initials, never a full name: the repository is public. Take texts one by one from the source; sunnah.com does not allow scraping or bulk copies.

The hash of a text saved alone in `text.txt`, without a final newline:

```bash
python3 -c "import hashlib,sys; print('sha256:'+hashlib.sha256(open('text.txt','rb').read()).hexdigest())"
```

Check the package:

```bash
python3 tools/build_content.py content/*.json --check
```
