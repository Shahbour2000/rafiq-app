"""Tests of tools/build_content.py. Inputs are the schema fixtures; extra rows are obvious placeholders, never
religious text."""
import contextlib
import copy
import hashlib
import io
import json
import os
import sqlite3
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path
from unittest import mock

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
import build_content as bc  # noqa: E402

FIXTURES = HERE.parent.parent / "content/schema/fixtures"
VALID = FIXTURES / "valid/minimal.json"
BASE = json.loads(VALID.read_text(encoding="utf-8"))
ARABIC = BASE["textUnits"][0]["arabicText"]  # the fixture's placeholder sentence
SECOND = "نص تجريبي ثان"  # "second placeholder text"


REVIEW = {"reviewedBy": "Fixture reviewer", "reviewedOn": "2026-12-28", "revision": 1}


def unit(key, text, **extra):
    row = {"key": key, "kind": "dhikr_text", "arabicText": text, "arabicSourceKey": "fixture_source",
           "contentHash": "sha256:" + hashlib.sha256(text.encode("utf-8")).hexdigest(), "reviewStatus": "approved",
           **REVIEW}
    row.update(extra)
    return row


def reference(unit_key, key="fixture_ref_2"):
    return {"key": key, "unitKey": unit_key, "scheme": "book", "citationText": "Synthetic citation for tests"}


def translation(unit_key="fixture_unit_1", text="Placeholder translation", **extra):
    row = {"unitKey": unit_key, "locale": "en", "text": text, "sourceKey": "fixture_source",
           "reviewStatus": "approved", **REVIEW}
    row.update(extra)
    return row


def document(**changes):
    doc = copy.deepcopy(BASE)
    doc.update(changes)
    return doc


def with_second_unit(text=SECOND, relation=None, **extra):
    doc = document()
    doc["textUnits"].append(unit("fixture_unit_2", text, **extra))
    doc["references"].append(reference("fixture_unit_2"))
    doc["translations"].append(translation("fixture_unit_2", text="Second placeholder translation"))
    if relation:
        doc["textRelations"] = [{"fromUnit": "fixture_unit_2", "toUnit": "fixture_unit_1", "type": relation}]
    return doc


class Case(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.dir = Path(temp.name)

    def write(self, doc, name="content.json"):
        path = self.dir / name
        path.write_text(doc if isinstance(doc, str) else json.dumps(doc, ensure_ascii=False), encoding="utf-8")
        return path

    def problems(self, *docs):
        paths = [self.write(d, f"part{i}.json") for i, d in enumerate(docs)]
        with self.assertRaises(bc.ContentError) as caught:
            bc.build(paths)
        return caught.exception.problems

    def assert_problem(self, doc, field, fragment=""):
        found = self.problems(doc)
        self.assertTrue(any(p.field == field and fragment in p.message and p.file.endswith("part0.json")
                            for p in found), f"no problem at {field} ({fragment}) in {[str(p) for p in found]}")

    def database(self, doc, name="content.db"):
        out = self.dir / name
        bc.build([self.write(doc, name + ".json")], out)
        db = sqlite3.connect(out)
        self.addCleanup(db.close)
        return db


class QuranSecondSource(Case):
    """Decision 0030: a verse, and each of its translations, names a second source it was checked against."""

    def verse(self, unit_second="second_source", translation_second="second_source"):
        doc = document()
        doc["sources"].append(dict(doc["sources"][0], key="second_source", name="Second synthetic source"))
        doc["textUnits"][0]["kind"] = "quran_ayah"
        for row, second in ((doc["textUnits"][0], unit_second), (doc["translations"][0], translation_second)):
            if second:
                row["secondSourceKey"] = second
        return doc

    def test_a_verse_with_both_second_sources_builds(self):
        self.assertEqual(bc.build([self.write(self.verse())])["units"], 1)

    def test_an_approved_verse_needs_a_second_source(self):
        self.assert_problem(self.verse(unit_second=None), "textUnits[0].secondSourceKey", "second source")

    def test_an_approved_translation_of_a_verse_needs_a_second_source(self):
        self.assert_problem(self.verse(translation_second=None), "translations[0].secondSourceKey", "second source")

    def test_the_second_source_is_not_the_first(self):
        self.assert_problem(self.verse(unit_second="fixture_source"), "textUnits[0].secondSourceKey", "same")
        self.assert_problem(self.verse(translation_second="fixture_source"), "translations[0].secondSourceKey",
                            "same")

    def test_the_second_source_is_a_known_source_even_on_a_draft(self):
        doc = self.verse(unit_second="nowhere")
        doc["textUnits"][0]["reviewStatus"] = "draft"
        self.assert_problem(doc, "textUnits[0].secondSourceKey", "unknown source")

    def test_a_draft_verse_needs_none_yet(self):
        doc = self.verse(unit_second=None, translation_second=None)
        doc["textUnits"][0]["reviewStatus"] = "draft"
        doc["translations"][0]["reviewStatus"] = "draft"
        self.assertEqual(bc.build([self.write(doc)])["units"], 0)

    def test_the_second_source_is_a_review_record_and_does_not_ship(self):
        db = self.database(self.verse())
        self.assertEqual([("fixture_source",)], db.execute("SELECT key FROM source").fetchall())


class Fixtures(Case):
    def test_valid_fixture_builds(self):
        summary = bc.build([VALID], self.dir / "content.db")
        self.assertEqual((summary["units"], summary["warnings"]), (1, []))

    def test_each_invalid_fixture_is_refused_with_file_and_field(self):
        expected = {
            "free_text_virtue_field": "textUnits[0].virtue",
            "hadith_daif_reviewed": "textUnits[0].hadithGrade",
            "hash_mismatch": "textUnits[0].contentHash",
            "position_not_gap_of_10": "collections[0].items[0].position",
            "prescribed_without_reference": "unitContexts[0].referenceKey",
            "reviewed_without_cleared_licence": "textUnits[0].arabicSourceKey",
        }
        files = sorted((FIXTURES / "invalid").glob("*.json"))
        self.assertEqual([f.stem for f in files], sorted(expected))
        for path in files:
            with self.subTest(path.stem):
                output = io.StringIO()
                with contextlib.redirect_stdout(output):
                    code = bc.main(["x", str(path), "--out", str(self.dir / "content.db")])
                self.assertEqual(code, 1)
                self.assertIn(f"{path}: {expected[path.stem]}: ", output.getvalue())
                self.assertEqual(list(self.dir.iterdir()), [])


class Reading(Case):
    def test_missing_field_is_named(self):
        doc = document()
        del doc["textUnits"][0]["reviewStatus"]
        self.assert_problem(doc, "textUnits[0].reviewStatus", "required")

    def test_every_reviewable_row_needs_a_status(self):
        for section, row in (("translations", translation()), ("unitContexts", BASE["unitContexts"][0])):
            with self.subTest(section):
                row = dict(row)
                del row["reviewStatus"]
                self.assert_problem(document(**{section: [row]}), f"{section}[0].reviewStatus")

    def test_bad_json_and_repeated_field(self):
        self.assert_problem("{", "", "cannot read as JSON")
        self.assert_problem('{"schemaVersion": 1, "schemaVersion": 1}', "", "appears twice")

    def test_text_that_cannot_be_stored(self):
        doc = document()
        doc["references"][0]["citationText"] = "bad \ud800"
        path = self.write(json.dumps(doc), "part0.json")
        with self.assertRaises(bc.ContentError) as caught:
            bc.build([path])
        self.assertEqual(caught.exception.problems[0].field, "references[0].citationText")

    def test_number_too_large_to_store(self):
        doc = document()
        doc["contentMeta"]["contentVersion"] = 2**63
        self.assert_problem(doc, "contentMeta.contentVersion", "too large")

    def test_top_level_must_be_an_object(self):
        self.assert_problem([1], "", "is not of type")

    def test_key_with_trailing_newline(self):
        doc = document()
        doc["licences"][0]["key"] = "fixture_licence\n"
        self.assert_problem(doc, "licences[0].key", "whitespace")

    def test_parts_merge_and_problems_name_the_right_file(self):
        head = {k: BASE[k] for k in ("schemaVersion", "contentMeta", "sources", "licences")}
        rest = {k: v for k, v in BASE.items() if k not in head}
        rest["textUnits"] = BASE["textUnits"]
        self.assertEqual(bc.build([self.write(head, "a.json"), self.write(rest, "b.json")])["units"], 1)
        second = {"textUnits": [unit("fixture_unit_2", SECOND, contentHash="sha256:" + "0" * 64)]}
        found = self.problems(dict(head, **rest), second)
        self.assertEqual({(Path(p.file).name, p.field.split(".")[0]) for p in found}, {("part1.json", "textUnits[0]")})

    def test_content_meta_only_once_and_sections_required(self):
        found = self.problems(BASE, {"contentMeta": BASE["contentMeta"]})
        self.assertEqual((found[0].field, Path(found[0].file).name), ("contentMeta", "part1.json"))
        found = self.problems({"schemaVersion": 1})
        self.assertIn("contentMeta", [p.field for p in found])

    def test_directory_input_skips_schema_folders(self):
        (self.dir / "content/schema").mkdir(parents=True)
        self.write("not json", "content/schema/fixture.json")
        self.write(BASE, "content/unit.json")
        self.assertEqual(bc.build([self.dir / "content"])["units"], 1)

    def test_empty_directory_and_missing_path(self):
        for path in (self.dir, self.dir / "nope"):
            with self.assertRaises(bc.ContentError):
                bc.build([path])


class Bundling(Case):
    """The Android build runs the tool with --omit-empty: an APK carries content.db only when it has text."""

    def run_tool(self, doc, out):
        with contextlib.redirect_stdout(io.StringIO()):
            return bc.main(["build_content.py", str(self.write(doc)), "--out", str(out), "--omit-empty"])

    def test_writes_the_database_when_a_text_ships(self):
        out = self.dir / "content.db"
        self.assertEqual(0, self.run_tool(document(), out))
        self.assertTrue(out.is_file())

    def test_writes_nothing_and_removes_the_old_file_when_no_text_ships(self):
        out = self.dir / "content.db"
        out.write_text("left from an earlier build")
        doc = document()
        doc["textUnits"][0]["reviewStatus"] = "draft"
        self.assertEqual(0, self.run_tool(doc, out))
        self.assertFalse(out.exists())

    def test_one_pass_over_the_content_decides_and_writes(self):
        for status in ("approved", "draft"):
            doc = document()
            doc["textUnits"][0]["reviewStatus"] = status
            with mock.patch.object(bc, "shipped_rows", wraps=bc.shipped_rows) as rows:
                self.assertEqual(0, self.run_tool(doc, self.dir / "content.db"))
            self.assertEqual(1, rows.call_count, status)

    def test_invalid_content_still_fails(self):
        doc = document()
        doc["textUnits"][0]["contentHash"] = "sha256:" + "0" * 64
        self.assertEqual(1, self.run_tool(doc, self.dir / "content.db"))


class Review(Case):
    """Plan 9, review workflow step 7: an approval names who, when and which revision."""

    SECTIONS = ("textUnits", "translations", "unitContexts")

    def test_a_reviewed_row_without_its_review_record_is_refused(self):
        for section in self.SECTIONS:
            for field in ("reviewedBy", "reviewedOn", "revision"):
                doc = document()
                del doc[section][0][field]
                self.assert_problem(doc, f"{section}[0].{field}")

    def test_a_blank_name_and_a_date_that_does_not_exist_are_refused(self):
        for field, value in (("reviewedBy", "  "), ("reviewedOn", "2026-02-30")):
            doc = document()
            doc["textUnits"][0][field] = value
            self.assert_problem(doc, f"textUnits[0].{field}")

    def test_the_review_states_are_the_five_of_plan_9(self):
        schema = json.loads(bc.SCHEMA_PATH.read_text(encoding="utf-8"))
        self.assertEqual(["draft", "in_review", "approved", "disputed", "withdrawn"],
                         schema["$defs"]["reviewStatus"]["enum"])

    def test_only_an_approved_row_ships(self):
        for status in ("draft", "in_review", "disputed", "withdrawn"):
            self.assertEqual(1, bc.build([self.write(with_second_unit(reviewStatus=status))])["units"], status)
        self.assertEqual(2, bc.build([self.write(with_second_unit(reviewStatus="approved"))])["units"])

    def test_a_row_not_approved_needs_no_record(self):
        doc = with_second_unit(reviewStatus="draft")
        for field in ("reviewedBy", "reviewedOn", "revision"):
            del doc["textUnits"][1][field]
        self.assertEqual(1, bc.build([self.write(doc)])["units"])

    def test_a_correction_says_why(self):
        for section in self.SECTIONS:
            doc = document()
            doc[section][0]["revision"] = 2
            self.assert_problem(doc, f"{section}[0].revisionReason")
            doc[section][0]["revisionReason"] = "Fixture reason"
            self.assertEqual(1, bc.build([self.write(doc)])["units"], section)

    def test_a_reviewed_general_link_carries_its_note(self):
        doc = document()
        doc["unitContexts"][0].update(relation="general")
        doc["unitContexts"][0].pop("referenceKey", None)
        doc["unitContexts"][0].pop("note", None)
        self.assert_problem(doc, "unitContexts[0].note")


class Rules(Case):
    def test_only_reviewed_rows_ship(self):
        doc = with_second_unit(reviewStatus="draft")
        doc["translations"] = [translation(), translation(locale="fr", reviewStatus="draft"),
                               translation("fixture_unit_2")]
        doc["unitContexts"][0]["reviewStatus"] = "withdrawn"
        doc["collections"][0]["items"].append({"unitKey": "fixture_unit_2", "position": 20})
        db = self.database(doc)
        self.assertEqual(db.execute("SELECT key FROM text_unit").fetchall(), [("fixture_unit_1",)])
        self.assertEqual(db.execute("SELECT key FROM reference").fetchall(), [("fixture_ref_1",)])
        self.assertEqual(db.execute("SELECT unit_key, locale FROM translation").fetchall(),
                         [("fixture_unit_1", "en")])
        for table in ("unit_context",):
            self.assertEqual(db.execute(f"SELECT count(*) FROM {table}").fetchone(), (0,), table)
        self.assertEqual(db.execute("SELECT position FROM collection_item").fetchall(), [(10,)])
        warnings = bc.build([self.write(doc)])["warnings"]
        self.assertTrue(any("position 20 left out" in w for w in warnings))

    def test_collection_without_reviewed_units_is_left_out(self):
        doc = document()
        doc["textUnits"][0]["reviewStatus"] = "draft"
        db = self.database(doc)
        for table in ("collection", "collection_title", "collection_item", "text_unit", "source", "licence"):
            self.assertEqual(db.execute(f"SELECT count(*) FROM {table}").fetchone(), (0,), table)

    def test_shipped_unit_needs_a_reference(self):
        self.assert_problem(document(references=[], unitContexts=[]), "textUnits[0].key", "no entry in references")

    def test_general_link_may_omit_but_not_borrow_a_reference(self):
        doc = document()
        doc["unitContexts"][0]["relation"] = "general"
        doc["unitContexts"][0]["note"] = "Fixture note"
        del doc["unitContexts"][0]["referenceKey"]
        self.database(doc)
        doc = with_second_unit()
        doc["unitContexts"][0]["referenceKey"] = "fixture_ref_2"
        self.assert_problem(doc, "unitContexts[0].referenceKey", "not a reference of unit")

    def test_a_shipped_unit_needs_an_english_translation(self):
        # Plan 9, sourcing step 7: every shipped item has an English translation.
        doc = document()
        doc["translations"] = []
        with self.assertRaises(bc.ContentError) as caught:
            bc.build([self.write(doc)])
        self.assertIn("textUnits[0].key", str(caught.exception))
        self.assertIn("no English translation", str(caught.exception))

    def test_a_unit_waits_for_its_translation_review(self):
        # 0014: what is not reviewed yet stays out of the output without failing the build.
        doc = with_second_unit()
        for row in doc["translations"]:
            if row["unitKey"] == "fixture_unit_2":
                row["reviewStatus"] = "draft"
        summary = bc.build([self.write(doc)])
        self.assertEqual(1, summary["units"])

    def test_hadith_grade(self):
        doc = document()
        doc["textUnits"][0]["kind"] = "hadith"
        self.assert_problem(doc, "textUnits[0].hadithGrade", "carries its grade")
        doc["textUnits"][0]["reviewStatus"] = "draft"
        self.assert_problem(doc, "textUnits[0].hadithGrade", "carries its grade")
        doc["textUnits"][0].update(reviewStatus="approved", hadithGrade="unknown")
        self.assert_problem(doc, "textUnits[0].hadithGrade", "sahih or hasan")
        doc["textUnits"][0]["hadithGrade"] = "hasan"
        self.assertEqual(self.database(doc).execute("SELECT hadith_grade FROM text_unit").fetchone(), ("hasan",))

    def test_translation_needs_its_own_cleared_source(self):
        row = translation()
        del row["sourceKey"]
        self.assert_problem(document(translations=[row]), "translations[0].sourceKey")
        self.assert_problem(document(translations=[translation(sourceKey="nope")]),
                            "translations[0].sourceKey", "unknown source")
        doc = document(translations=[translation(sourceKey="fixture_translation")])
        doc["licences"].append(dict(doc["licences"][0], key="other_licence", permissionStatus="denied"))
        doc["sources"].append(dict(doc["sources"][0], key="fixture_translation", licenceKey="other_licence"))
        self.assert_problem(doc, "translations[0].sourceKey", "not cleared")

    def test_a_cleared_licence_records_the_terms_page_that_was_read(self):
        # Owner's rule, 2026-12-27: a licence is never guessed (0014 section 6).
        for field in ("evidenceUrl", "reviewedOn", "evidenceSummary"):
            for value in (None, "  "):
                doc = document()
                if value is None:
                    del doc["licences"][0][field]
                else:
                    doc["licences"][0][field] = value
                self.assert_problem(doc, f"licences[0].{field}")

    def test_a_pending_licence_needs_no_evidence(self):
        doc = document()
        doc["licences"].append({"key": "unread", "name": "Not read", "permissionStatus": "pending",
                                "allowsBundling": False, "allowsOfflineCopy": False,
                                "requiresVerbatim": True, "requiresAttribution": False})
        self.assertEqual(1, bc.build([self.write(doc)])["units"])

    def test_licence_must_allow_bundling_and_carry_its_attribution(self):
        for flag in ("allowsBundling", "allowsOfflineCopy"):
            doc = document()
            doc["licences"][0][flag] = False
            self.assert_problem(doc, "textUnits[0].arabicSourceKey", "does not allow")
        doc = document()
        doc["licences"][0]["requiresAttribution"] = True
        self.assert_problem(doc, "licences[0].attributionText")

    def test_preferred_translation(self):
        db = self.database(document(translations=[translation()]))
        self.assertEqual(db.execute("SELECT preferred FROM translation").fetchone(), (1,))
        doc = document(translations=[translation(), translation(sourceKey="fixture_other")])
        doc["sources"].append(dict(doc["sources"][0], key="fixture_other"))
        self.assert_problem(doc, "translations[0].preferred", "none is preferred")
        doc["translations"][0]["preferred"] = doc["translations"][1]["preferred"] = True
        self.assert_problem(doc, "translations[1].preferred", "second preferred")

    def test_duplicate_keys_and_unknown_keys(self):
        doc = document()
        doc["textUnits"].append(unit("fixture_unit_1", SECOND))
        self.assert_problem(doc, "textUnits[1].key", "duplicate text unit")
        doc = document()
        doc["collections"][0]["occasionKeys"] = ["nope"]
        doc["collections"][0]["items"][0]["unitKey"] = "nope"
        self.assert_problem(doc, "collections[0].occasionKeys[0]", "unknown occasion")
        self.assert_problem(doc, "collections[0].items[0].unitKey", "unknown text unit")

    def test_parent_loop(self):
        occasions = [{"key": "a", "parentKey": "b", "timingRuleCode": "any", "sort": 1},
                     {"key": "b", "parentKey": "a", "timingRuleCode": "any", "sort": 2}]
        self.assert_problem(document(occasions=occasions), "occasions[0].parentKey", "loop")

    def test_collection_positions_and_repeats(self):
        item = BASE["collections"][0]["items"][0]
        cases = [
            ([item, dict(item)], "collections[0].items[1].position"),
            ([dict(item, repeatMin=1, repeatMax=3)], "collections[0].items[0].repeat"),
            ([{"unitKey": "fixture_unit_1", "position": 10, "repeatMin": 1}], "collections[0].items[0].repeatMax"),
            ([{"unitKey": "fixture_unit_1", "position": 10, "repeatMin": 3, "repeatMax": 1}],
             "collections[0].items[0].repeatMin"),
        ]
        for items, field in cases:
            with self.subTest(field):
                doc = document()
                doc["collections"][0]["items"] = items
                self.assert_problem(doc, field)

    def test_state_facet_holds_only_the_mood_states(self):
        self.assertEqual(len(bc.MOOD_STATES), 5)
        facets = [{"key": "state", "names": {"en": "Fixture", "ar": "تجريبي"}}]
        for code in bc.MOOD_STATES + ("other",):
            tags = [{"key": code, "facetKey": "state", "names": {"en": "Fixture", "ar": "تجريبي"}}]
            doc = document(contextFacets=BASE["contextFacets"] + facets, contextTags=BASE["contextTags"] + tags)
            if code == "other":
                self.assert_problem(doc, "contextTags[1].key", "not a mood state")
            else:
                self.database(doc, code + ".db")

    def test_mood_states_match_the_contract(self):
        text = (HERE.parent.parent / "shared/contracts/docs/MOOD_STATES.md").read_text(encoding="utf-8")
        codes = [line.split("`")[1] for line in text.splitlines() if line.startswith("| `")]
        self.assertEqual(tuple(codes), bc.MOOD_STATES)


class Duplicates(Case):
    VOWELLED = "نَصٌّ تَجْرِيبِيٌّ لَا عِلَاقَةَ لَهُ بِالْمُحْتَوَى الدِّينِيِّ."  # ARABIC with vowel marks

    def test_same_normalized_text_is_refused(self):
        self.assert_problem(with_second_unit(self.VOWELLED), "textUnits[1].arabicText", "same normalized")

    def test_excerpt_of_does_not_allow_a_copy(self):
        self.assert_problem(with_second_unit(ARABIC, "excerpt_of"), "textUnits[1].arabicText")

    def test_pending_copy_is_refused_too(self):
        self.assert_problem(with_second_unit(ARABIC, reviewStatus="draft"), "textUnits[1].arabicText")

    def test_variant_of_allows_it_in_either_direction(self):
        doc = with_second_unit(self.VOWELLED, "variant_of")
        self.assertEqual(self.database(doc).execute("SELECT count(*) FROM text_unit").fetchone(), (2,))
        doc["textRelations"][0].update(fromUnit="fixture_unit_1", toUnit="fixture_unit_2")
        self.database(doc, "reverse.db")

    def test_excerpt_is_its_own_unit(self):
        db = self.database(with_second_unit(SECOND, "excerpt_of"))
        self.assertEqual(db.execute("SELECT type FROM text_relation").fetchall(), [("excerpt_of",)])


class Search(Case):
    def test_arabic_normalization(self):
        for raw, expected in (("أإآٱ", "اااا"), ("ىئی", "ييي"), ("ةؤک", "هوك"), ("تَـجْرِيبِيٌّ", "تجريبي"),
                              ("ا\u0655 ا\u0654", "ا ا"), ("نص،  تجريبي؟\u200f", "نص تجريبي"), ("٣ نص", "3 نص"),
                              ("\ufefb", "لا")):
            self.assertEqual(bc.normalize_arabic(raw), expected, repr(raw))

    def test_english_normalization(self):
        self.assertEqual(bc.normalize_english("  Placeholder’s  TÉXT, (Test-only) "), "placeholders text test only")
        self.assertEqual(bc.normalize_english("Place\u00adholder"), "placeholder")

    def test_displayed_text_is_stored_verbatim_and_both_languages_are_searchable(self):
        doc = document(translations=[translation(text="The Placeholder’s Text.")])
        vowelled = Duplicates.VOWELLED + "  "
        doc["textUnits"] = [unit("fixture_unit_1", vowelled)]
        db = self.database(doc)
        self.assertEqual(db.execute("SELECT arabic_text, content_hash FROM text_unit").fetchone(),
                         (vowelled, doc["textUnits"][0]["contentHash"]))
        self.assertEqual(db.execute("SELECT text FROM translation").fetchone(), ("The Placeholder’s Text.",))
        for table, query in (("search_ar", bc.normalize_arabic("تَجْرِيبِيّ")),
                             ("search_en", bc.normalize_english("placeholder's"))):
            self.assertEqual(db.execute(f"SELECT unit_key FROM {table} WHERE {table} MATCH ?", (query,)).fetchall(),
                             [("fixture_unit_1",)], table)
        self.assertEqual(db.execute("SELECT * FROM search_ar WHERE search_ar MATCH 'fixture_unit_1'").fetchall(), [])


class Output(Case):
    def rich(self):
        doc = with_second_unit()
        doc["translations"] = [translation(), translation("fixture_unit_2", "Second placeholder")]
        doc["occasions"] = [{"key": "fixture_occasion", "timingRuleCode": "any", "sort": 1}]
        doc["collections"][0]["occasionKeys"] = ["fixture_occasion"]
        return doc

    def test_meta_version_and_hash(self):
        db = self.database(document())
        summary = bc.build([self.write(document())])
        self.assertEqual(db.execute("SELECT content_version, schema_version, build_date, min_app_version, "
                                    "content_hash FROM content_meta").fetchall(),
                         [(1, 1, "2026-12-16", "0.1.0", summary["contentHash"])])
        self.assertRegex(summary["contentHash"], r"^sha256:[0-9a-f]{64}$")
        self.assertEqual(db.execute("PRAGMA user_version").fetchone(), (bc.DB_SCHEMA_VERSION,))
        self.assertEqual(db.execute("PRAGMA integrity_check").fetchone(), ("ok",))

    def test_hash_follows_the_content(self):
        base = bc.build([self.write(self.rich())])["contentHash"]
        for change in (lambda d: d["contentMeta"].update(contentVersion=2),
                       lambda d: d["translations"][0].update(text="Changed placeholder"),
                       lambda d: d["collections"][0]["items"][0].update(repeat=2)):
            doc = self.rich()
            change(doc)
            self.assertNotEqual(bc.build([self.write(doc)])["contentHash"], base)
        doc = self.rich()
        doc["textUnits"].append(unit("fixture_unit_3", "نص تجريبي ثالث", reviewStatus="draft"))
        self.assertEqual(bc.build([self.write(doc)])["contentHash"], base)

    def test_byte_identical_across_runs_processes_and_input_order(self):
        doc = self.rich()
        shuffled = {k: (v[::-1] if isinstance(v, list) else v) for k, v in reversed(list(doc.items()))}
        outputs = []
        for n, (content, seed) in enumerate(((doc, "1"), (doc, "2"), (shuffled, "3"))):
            out = self.dir / f"{n}.db"
            subprocess.run([sys.executable, str(HERE.parent / "build_content.py"),
                            str(self.write(content, f"{n}.json")), "--out", str(out)],
                           check=True, capture_output=True, env={**os.environ, "PYTHONHASHSEED": seed})
            outputs.append(out.read_bytes())
        self.assertEqual(outputs[0], outputs[1])
        self.assertEqual(outputs[0], outputs[2])
        bc.build([self.write(doc)], self.dir / "0.db")  # over an existing file
        self.assertEqual((self.dir / "0.db").read_bytes(), outputs[0])

    def test_failed_build_keeps_the_previous_database(self):
        out = self.dir / "content.db"
        bc.build([VALID], out)
        before = out.read_bytes()
        with self.assertRaises(bc.ContentError):
            bc.build([FIXTURES / "invalid/hash_mismatch.json"], out)
        self.assertEqual(out.read_bytes(), before)


if __name__ == "__main__":
    unittest.main()
