# Database

Two databases (plan 8). `content.db` is the output of a build tool; the app does not open it yet. `user.db` is a Room database (decision 0015).

## user.db

Version 1, in `core/data` (`userdata/`). Tables and retention classes are declared in `UserSchema` (`core/domain`).

| Table | Class (13.2) | Holds |
| --- | --- | --- |
| `tasbeeh_counter` | B | count and target per dhikr key; one row per key |
| `tasbeeh_selection` | B | the chosen dhikr key, one row |
| `tasbeeh_session` | A1 | a run of taps |
| `completion` | A1 | a target reached |

- Ids are UUIDs; every table has `updated_at` and `deleted_at`.
- The exported schema is written to `core/data/schemas/` by the build and must be committed: migration tests need it.
- No destructive fallback. A version bump needs a tested migration.
- The retention job for A1 rows does not exist yet.

## content.db

Built by `tools/build_content.py` from content files that follow `content/schema/content.schema.json`. It is generated, never edited by hand, and replaced as a whole.

```
python3 tools/build_content.py <files or directories> --out content.db
python3 tools/build_content.py <files or directories> --check
```

A file may hold the whole document or any part of it (for example one text unit with its references and translations). `contentMeta` appears exactly once across the inputs. Any problem stops the build, is printed as `file: field: message`, and leaves an existing output untouched.

### What ships

| Input | Result |
| --- | --- |
| Unit, translation or unit context with `reviewStatus` `reviewed` | Ships |
| Reviewed unit whose English translation is not reviewed yet | Left out, like an unreviewed unit |
| `pending` or `rejected` | Checked like any row, then left out |
| Reference, relation, translation or context of a unit that is left out | Left out |
| Collection item whose unit is left out | Left out, with a warning; positions keep their gaps |
| Collection with no item left | Left out, with a warning |
| Source and licence | Only those that shipped text uses |
| Occasions, facets, tags | All (they have no review status) |

Refused outright: a `reviewed` text, translation or context link without `reviewedBy`, `reviewedOn` and `revision`, and a reviewed `general` link without a `note` (plan 9; none of these enters `content.db`); a cleared licence without `evidenceUrl`, `reviewedOn` and `evidenceSummary` (the summary stays in the content files; `content.db` is unchanged); a reviewed unit with no English translation at all (plan 9); a reviewed text whose licence is not cleared for bundling and offline copies; a reviewed unit with no reference; a `prescribed` link without a reference of the same unit; a hadith without a grade; a reviewed hadith graded anything but `sahih` or `hasan`; two units with the same normalized Arabic text unless one is `variant_of` the other (this holds for pending and rejected units too, and `excerpt_of` does not excuse a copy); a `state` tag outside the five mood codes of decision 0011.

### Tables

`content_meta`, `licence`, `source`, `text_unit`, `translation`, `reference`, `text_relation`, `collection`, `collection_title`, `collection_item`, `occasion`, `collection_occasion`, `context_facet`, `context_facet_name`, `context_tag`, `context_tag_name`, `unit_context`, and the FTS4 tables `search_ar` and `search_en`. The column lists are in the tool (`TABLES`). There are no foreign keys; the tool checks references before writing.

`PRAGMA user_version` is the layout version (1), not the content version.

### Reading it in the app

`core/data` opens the file with Room (`ContentDatabase`, read only, no migrations). Room checks the tables against its entities when it opens the file, so a change to `TABLES` needs the same change in `ContentEntities.kt` and, for a new layout, in both version numbers; `tools/tests/test_content_reader.py` compares them. The copy is named after the install time (decision 0020).

### Search text

Normalization version 1 (`content_meta.search_normalization`). The app must normalize a query the same way.

- Arabic: NFKC; combining marks, tatweel, small waw and yeh, and format characters removed; أ إ آ ٱ to ا; ى ی ئ to ي; ة to ه; ؤ to و; ک to ك; digits to 0-9; punctuation and symbols to a space.
- English: NFKD without accents, case folded, apostrophes and half-rings removed, punctuation and symbols to a space. Only the preferred translation of each unit is indexed.

Stored Arabic text and translations are never changed.

Not handled: Uthmani spelling differs from everyday spelling in more than marks (for example صلوة for صلاة), so a search typed in everyday spelling will miss such words in Uthmani text. This needs an answer when the Quran text source is chosen.

### Version, hash and determinism

- `content_meta.content_version` comes from the input.
- `content_meta.content_hash` is SHA-256 over the table layout and every shipped row. It does not cover itself. A pending row does not change it.
- The tool also prints the SHA-256 of the file, which the manifest of plan 22.12 needs. Signing and the manifest are not built.
- The same input gives byte-identical files, whatever the order of files and rows, **with the same SQLite library**. SQLite writes its own version number into the file header, so two machines with different SQLite versions give different file hashes and the same `content_hash`. The published file hash must therefore be taken from the file that is actually published.
- The tool does not check that `contentVersion` went up since the last release.

## Gaps between the plan and the schema

The tool follows the schema. These plan items cannot be enforced or stored until the schema changes:

1. Review states: the plan has draft, in_review, approved, disputed, withdrawn; the schema has pending, reviewed, rejected. So there is no withdrawn list (22.12).
2. Reviewer name, date and revision (plan 9, step 7): no fields, so a row marked `reviewed` is taken at its word.
3. Topics and unit topics: no section in the schema.
4. Grading and grader on a reference: the grade sits on the unit only.
5. Comparing the Arabic with the source's own checksum (step 7): only the unit's `contentHash` against its own text is checked.
6. Audio catalog: not part of this schema (Phase 3).
