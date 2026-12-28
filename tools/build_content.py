#!/usr/bin/env python3
"""Builds content.db from reviewed content files (plan 9, "How content gets into the app").

An input is a JSON file, or a directory whose *.json files are all inputs (folders named "schema" are skipped).
Each file is a part of the document described by content/schema/content.schema.json: it may carry any of the
top-level sections, and the parts together must make a whole document. Every problem names a file and a field.

Rules:
- every file is validated against the schema; the merged document must have all required sections;
- only rows with reviewStatus "approved" ship, but every row in the input is checked;
- an approved unit or translation needs a source whose licence is cleared for bundling and offline copies;
- a unit that ships needs a reference; a "prescribed" link needs a reference of the same unit;
- an approved Quran verse, and each approved translation of one, also names a second source, not the first;
- every hadith carries a grade; an approved hadith must be sahih or hasan;
- two units with the same normalized Arabic text are refused unless one is variant_of the other.

The output depends only on the content of the inputs (not on file names, row order or the clock), so the same input
gives byte-identical files with the same SQLite library. content_meta.content_hash covers the database layout and
every shipped row, and stays the same across SQLite versions; the file's own SHA-256 is printed for a manifest.
Stored religious text is never altered; only the search tables hold normalized copies.

Needs `jsonschema` (pinned in CI). Usage: build_content.py <input>... (--out <content.db> [--omit-empty] | --check)
"""
import argparse
import hashlib
import json
import os
import re
import sqlite3
import sys
import tempfile
import unicodedata
from datetime import date
from pathlib import Path

from jsonschema import Draft202012Validator

SCHEMA_PATH = Path(__file__).resolve().parent.parent / "content/schema/content.schema.json"

# PRAGMA user_version and content_meta.schema_version: the database layout, not the content. Room compares
# user_version with @Database(version), so it changes only when the tables below change.
DB_SCHEMA_VERSION = 1
# Bump when normalize_arabic or normalize_english changes: the app must normalize a query the same way.
SEARCH_NORMALIZATION_VERSION = 1
# Decision 0011 (shared/contracts/docs/MOOD_STATES.md): the tags of the "state" facet.
STATE_FACET = "state"
MOOD_STATES = ("content", "grateful", "sad", "anxious", "overwhelmed")
SHIPPABLE_GRADES = ("sahih", "hasan")

# Arabic letter variants, applied after NFKC and after marks are removed (so hamza-above forms composed by NFC are
# folded here): hamza and wasla alefs to alef, alef maqsura / Farsi yeh / yeh-hamza to yeh, teh marbuta to heh,
# waw-hamza to waw, keheh to kaf.
ARABIC_FOLD = str.maketrans({
    "\u0622": "\u0627", "\u0623": "\u0627", "\u0625": "\u0627", "\u0671": "\u0627",
    "\u0649": "\u064a", "\u06cc": "\u064a", "\u0626": "\u064a",
    "\u0629": "\u0647", "\u0624": "\u0648", "\u06a9": "\u0643",
})
# Removed outright: tatweel, and the small waw and yeh of Quranic orthography (letters to Unicode, marks to a reader).
ARABIC_DROP = {"\u0640", "\u06e5", "\u06e6"}

# table: (columns as (name, SQL type and constraint), primary key, indexed column groups)
TABLES = {
    "content_meta": ([("id", "INTEGER NOT NULL"), ("content_version", "INTEGER NOT NULL"),
                      ("schema_version", "INTEGER NOT NULL"), ("build_date", "TEXT NOT NULL"),
                      ("min_app_version", "TEXT NOT NULL"), ("search_normalization", "INTEGER NOT NULL"),
                      ("content_hash", "TEXT NOT NULL")], ("id",), ()),
    "licence": ([("key", "TEXT NOT NULL"), ("name", "TEXT NOT NULL"), ("permission_status", "TEXT NOT NULL"),
                 ("allows_bundling", "INTEGER NOT NULL"), ("allows_offline_copy", "INTEGER NOT NULL"),
                 ("requires_verbatim", "INTEGER NOT NULL"), ("requires_attribution", "INTEGER NOT NULL"),
                 ("attribution_text", "TEXT"), ("evidence_url", "TEXT"), ("evidence_hash", "TEXT"),
                 ("reviewed_on", "TEXT")], ("key",), ()),
    "source": ([("key", "TEXT NOT NULL"), ("name", "TEXT NOT NULL"), ("kind", "TEXT NOT NULL"),
                ("publisher_or_translator", "TEXT"), ("edition", "TEXT"), ("url", "TEXT"),
                ("retrieved_date", "TEXT NOT NULL"), ("checksum", "TEXT"), ("licence_key", "TEXT NOT NULL")],
               ("key",), ()),
    "text_unit": ([("key", "TEXT NOT NULL"), ("kind", "TEXT NOT NULL"), ("arabic_text", "TEXT NOT NULL"),
                   ("arabic_source_key", "TEXT NOT NULL"), ("content_hash", "TEXT NOT NULL"),
                   ("hadith_grade", "TEXT")], ("key",), ()),
    "translation": ([("unit_key", "TEXT NOT NULL"), ("locale", "TEXT NOT NULL"), ("source_key", "TEXT NOT NULL"),
                     ("text", "TEXT NOT NULL"), ("translator", "TEXT"), ("edition", "TEXT"),
                     ("preferred", "INTEGER NOT NULL")], ("unit_key", "locale", "source_key"),
                    (("unit_key", "locale"),)),
    "reference": ([("key", "TEXT NOT NULL"), ("unit_key", "TEXT NOT NULL"), ("scheme", "TEXT NOT NULL"),
                   ("collection", "TEXT"), ("number", "TEXT"), ("book_and_chapter", "TEXT"),
                   ("citation_text", "TEXT NOT NULL"), ("url", "TEXT")], ("key",), (("unit_key",),)),
    "text_relation": ([("from_unit_key", "TEXT NOT NULL"), ("to_unit_key", "TEXT NOT NULL"),
                       ("type", "TEXT NOT NULL")], ("from_unit_key", "to_unit_key", "type"), (("to_unit_key",),)),
    "collection": ([("key", "TEXT NOT NULL"), ("kind", "TEXT NOT NULL"), ("version", "INTEGER NOT NULL")],
                   ("key",), ()),
    "collection_title": ([("collection_key", "TEXT NOT NULL"), ("locale", "TEXT NOT NULL"),
                          ("title", "TEXT NOT NULL")], ("collection_key", "locale"), ()),
    "collection_item": ([("collection_key", "TEXT NOT NULL"), ("position", "INTEGER NOT NULL"),
                         ("unit_key", "TEXT NOT NULL"), ("repeat_count", "INTEGER"), ("repeat_min", "INTEGER"),
                         ("repeat_max", "INTEGER"), ("timing_code", "TEXT"), ("optional", "INTEGER NOT NULL")],
                        ("collection_key", "position"), (("unit_key",),)),
    "occasion": ([("key", "TEXT NOT NULL"), ("parent_key", "TEXT"), ("timing_rule_code", "TEXT NOT NULL"),
                  ("sort", "INTEGER NOT NULL")], ("key",), ()),
    "collection_occasion": ([("collection_key", "TEXT NOT NULL"), ("occasion_key", "TEXT NOT NULL")],
                            ("collection_key", "occasion_key"), (("occasion_key",),)),
    "context_facet": ([("key", "TEXT NOT NULL")], ("key",), ()),
    "context_facet_name": ([("facet_key", "TEXT NOT NULL"), ("locale", "TEXT NOT NULL"), ("name", "TEXT NOT NULL")],
                           ("facet_key", "locale"), ()),
    "context_tag": ([("key", "TEXT NOT NULL"), ("facet_key", "TEXT NOT NULL"), ("parent_key", "TEXT")],
                    ("key",), (("facet_key",),)),
    "context_tag_name": ([("tag_key", "TEXT NOT NULL"), ("locale", "TEXT NOT NULL"), ("name", "TEXT NOT NULL")],
                         ("tag_key", "locale"), ()),
    "unit_context": ([("unit_key", "TEXT NOT NULL"), ("tag_key", "TEXT NOT NULL"), ("relation", "TEXT NOT NULL"),
                      ("reference_key", "TEXT")], ("unit_key", "tag_key"), (("tag_key",),)),
}
# FTS4 is what Room supports (plan 3). unit_key is stored but not searched.
SEARCH_TABLES = ("search_ar", "search_en")
SEARCH_DDL = "CREATE VIRTUAL TABLE `{}` USING FTS4(`unit_key` TEXT NOT NULL, `body` TEXT NOT NULL, " \
             "tokenize=unicode61, notindexed=`unit_key`)"


class Problem:
    def __init__(self, file, field, message):
        self.file, self.field, self.message = str(file), field, message

    def __str__(self):
        return f"{self.file}: {self.field or '(file)'}: {self.message}"


class ContentError(Exception):
    def __init__(self, problems):
        super().__init__("\n".join(str(p) for p in problems))
        self.problems = problems


# ---------------------------------------------------------------- search normalization

def _words(text):
    """Punctuation, symbols, spaces and control characters separate words; runs of them collapse to one space."""
    return " ".join("".join(" " if unicodedata.category(c)[0] in "PSZC" else c for c in text).split())


def normalize_arabic(text):
    """Diacritics removed and letter variants normalized. For search and duplicate detection only."""
    out = []
    for c in unicodedata.normalize("NFKC", text):
        category = unicodedata.category(c)
        if c in ARABIC_DROP or category == "Mn" or (category == "Cf" and c != "\u06dd"):
            continue
        out.append(str(unicodedata.digit(c)) if category == "Nd" else c)
    return _words("".join(out).translate(ARABIC_FOLD))


def normalize_english(text):
    """Case and accents folded; apostrophes and transliteration half-rings join the word they are in."""
    decomposed = unicodedata.normalize("NFKD", text)
    kept = "".join(c for c in decomposed
                   if unicodedata.category(c) not in ("Mn", "Cf") and c not in "'\u2018\u2019\u02bc\u02be\u02bf`")
    return _words(kept.casefold())


# ---------------------------------------------------------------- reading

def input_files(inputs):
    files = []
    for item in map(Path, inputs):
        if item.is_dir():
            found = sorted(p for p in item.rglob("*.json") if "schema" not in p.relative_to(item).parts[:-1])
            if not found:
                raise ContentError([Problem(item, "", "no .json content files in this directory")])
            files += found
        elif item.is_file():
            files.append(item)
        else:
            raise ContentError([Problem(item, "", "no such file or directory")])
    return files


def _no_duplicate_keys(pairs):
    seen = {}
    for key, value in pairs:
        if key in seen:
            raise ValueError(f"field \"{key}\" appears twice in one object")
        seen[key] = value
    return seen


def _no_constants(name):
    raise ValueError(f"{name} is not valid JSON")


def read_json(path):
    try:
        return json.loads(Path(path).read_text(encoding="utf-8"),
                          object_pairs_hook=_no_duplicate_keys, parse_constant=_no_constants)
    except (OSError, ValueError) as e:  # ValueError covers bad UTF-8 and bad JSON
        raise ContentError([Problem(path, "", f"cannot read as JSON: {e}")]) from e


def field_path(parts):
    out = ""
    for part in parts:
        out += f"[{part}]" if isinstance(part, int) else f".{part}" if out else str(part)
    return out


def _schema_field(error):
    """The path of the offending field; for a missing or unknown field, its name is part of the path."""
    parts = list(error.absolute_path)
    if error.validator == "required":
        missing = [f for f in error.validator_value if f not in error.instance]
        if missing:
            parts.append(next((f for f in missing if f"'{f}'" in error.message), missing[0]))
    elif error.validator == "additionalProperties":
        extra = sorted(set(error.instance) - set(error.schema.get("properties", {})))
        if extra:
            parts.append(extra[0])
    return field_path(parts)


def _bad_values(node, parts=()):
    """Values the schema lets through but the database or a lookup by key cannot take."""
    if isinstance(node, int) and not -2**63 <= node < 2**63:
        yield parts, "number is too large to store"
    elif isinstance(node, str):
        name = next((p for p in reversed(parts) if isinstance(p, str)), "")
        if any("\ud800" <= c <= "\udfff" or c == "\x00" for c in node):
            yield parts, "holds a character that is not valid text (lone surrogate or NUL)"
        elif (name in ("key", "fromUnit", "toUnit", "occasionKeys") or name.endswith("Key")) and node != node.strip():
            yield parts, "a key must not start or end with whitespace"
    elif isinstance(node, dict):
        for key, value in node.items():
            yield from _bad_values(value, parts + (key,))
    elif isinstance(node, list):
        for index, value in enumerate(node):
            yield from _bad_values(value, parts + (index,))


def schema_problems(file, part, schema):
    errors = sorted(Draft202012Validator(schema, format_checker=Draft202012Validator.FORMAT_CHECKER).iter_errors(part),
                    key=lambda e: (field_path(e.absolute_path), e.message))
    problems = [Problem(file, _schema_field(e), e.message if len(e.message) < 300 else e.message[:300] + "...")
                for e in errors]
    return problems + [Problem(file, field_path(p), message) for p, message in _bad_values(part)]


class Merged:
    """The whole document plus where each row came from."""

    def __init__(self, doc, origins, files):
        self.doc, self.origins, self.files = doc, origins, files

    def rows(self, section):
        return enumerate(self.doc.get(section, []))

    def problem(self, section, index, field, message):
        file, local = self.origins[section][index]
        return Problem(file, field_path([section, local] + ([field] if field else [])), message)


def merge(parts, schema):
    """parts: [(file name, parsed JSON)]. Validates each part, then the whole. Returns Merged or raises."""
    partial = {k: v for k, v in schema.items() if k != "required"}
    problems = []
    for file, part in parts:
        problems += schema_problems(file, part, partial)
    if problems:
        raise ContentError(problems)
    doc, origins, meta_file = {}, {}, None
    for file, part in parts:
        for section, value in part.items():
            if isinstance(value, list):
                doc.setdefault(section, []).extend(value)
                origins.setdefault(section, []).extend((file, i) for i in range(len(value)))
            elif section == "contentMeta" and meta_file is not None:
                problems.append(Problem(file, section, f"already given in {meta_file}; it must appear exactly once"))
            else:
                doc[section] = value
                meta_file = file if section == "contentMeta" else meta_file
    every_file = ", ".join(str(f) for f, _ in parts)
    problems += [Problem(every_file, name, "required section is missing from the input")
                 for name in schema["required"] if name not in doc]
    if problems:
        raise ContentError(problems)
    return Merged(doc, origins, [f for f, _ in parts])


# ---------------------------------------------------------------- rules

def _unique(merged, problems, section, label, key_of, field):
    """Index of rows by key; a repeated key is a problem on the later row."""
    found = {}
    for i, row in merged.rows(section):
        key = key_of(row)
        if key in found:
            file, local = merged.origins[section][found[key][0]]
            problems.append(merged.problem(section, i, field,
                                           f"duplicate {label} {key}, first given in {file} {section}[{local}]"))
        else:
            found[key] = (i, row)
    return {k: row for k, (_, row) in found.items()}


def _in_cycle(key, rows):
    seen = set()
    while key in rows:
        if key in seen:
            return True
        seen.add(key)
        key = rows[key].get("parentKey")
    return False


def _is_date(value):
    try:
        date.fromisoformat(value or "")
    except ValueError:
        return False
    return True


def rule_problems(merged):
    """Plan 9 rules that JSON Schema cannot express. The document must already be valid against the schema."""
    problems = []

    def bad(section, index, field, message):
        problems.append(merged.problem(section, index, field, message))

    def by_key(section, label):
        return _unique(merged, problems, section, label, lambda r: r["key"], "key")

    licences, sources = by_key("licences", "licence"), by_key("sources", "source")
    units, refs = by_key("textUnits", "text unit"), by_key("references", "reference")
    facets, tags = by_key("contextFacets", "context facet"), by_key("contextTags", "context tag")
    occasions = by_key("occasions", "occasion")
    by_key("collections", "collection")

    def known(section, index, field, value, table, what):
        if value in table:
            return True
        bad(section, index, field, f"unknown {what} {value}")
        return False

    def check_licence(section, index, field, source_key):
        source = sources.get(source_key)
        licence = licences.get(source["licenceKey"]) if source else None
        if licence is None:
            return  # reported where the source or the licence is referred to
        if licence["permissionStatus"] != "cleared":
            bad(section, index, field, f"approved, but licence {licence['key']} of source {source_key} is "
                                       f"{licence['permissionStatus']}, not cleared")
        elif not (licence["allowsBundling"] and licence["allowsOfflineCopy"]):
            bad(section, index, field, f"approved, but licence {licence['key']} of source {source_key} does not "
                                       "allow bundling and offline copies")

    # Plan 9, review workflow step 7: an approval names who, when and which revision. Not shipped in content.db.
    for section in ("textUnits", "translations", "unitContexts"):
        for i, row in merged.rows(section):
            if row["reviewStatus"] != "approved":
                continue
            if not row.get("reviewedBy", "").strip():
                bad(section, i, "reviewedBy", "approved, so name the reviewer")
            if not _is_date(row.get("reviewedOn")):
                bad(section, i, "reviewedOn", "approved, so give the date as YYYY-MM-DD")
            if "revision" not in row:
                bad(section, i, "revision", "approved, so give the revision, starting at 1")
            elif row["revision"] > 1 and not row.get("revisionReason", "").strip():
                bad(section, i, "revisionReason", "a correction says why")
    for i, link in merged.rows("unitContexts"):
        if link["reviewStatus"] == "approved" and link["relation"] == "general" and not link.get("note", "").strip():
            bad("unitContexts", i, "note", "an approved general link says why the text fits")

    for i, licence in merged.rows("licences"):
        if licence["requiresAttribution"] and not licence.get("attributionText", "").strip():
            bad("licences", i, "attributionText", "required because requiresAttribution is true")
        # A licence is never guessed (0014 section 6): cleared means its terms page was read.
        if licence["permissionStatus"] == "cleared":
            for field in ("evidenceUrl", "reviewedOn", "evidenceSummary"):
                if not licence.get(field, "").strip():
                    bad("licences", i, field, "required for a cleared licence: record the terms page that was read")
    for i, source in merged.rows("sources"):
        known("sources", i, "licenceKey", source["licenceKey"], licences, "licence")

    # Decision 0030. The second source is only compared with, so it needs no cleared licence and does not ship.
    def check_second_source(section, index, row, first, required):
        second = row.get("secondSourceKey")
        if second is None:
            if required:
                bad(section, index, "secondSourceKey", "an approved Quran verse names a second source")
        elif second == first:
            bad(section, index, "secondSourceKey", "the same as the first source")
        else:
            known(section, index, "secondSourceKey", second, sources, "source")

    for i, unit in merged.rows("textUnits"):
        required = unit["kind"] == "quran_ayah" and unit["reviewStatus"] == "approved"
        check_second_source("textUnits", i, unit, unit["arabicSourceKey"], required)
    for i, tr in merged.rows("translations"):
        verse = units.get(tr["unitKey"], {}).get("kind") == "quran_ayah"
        check_second_source("translations", i, tr, tr["sourceKey"], verse and tr["reviewStatus"] == "approved")

    referenced = {r["unitKey"] for r in refs.values()}
    for i, unit in merged.rows("textUnits"):
        approved = unit["reviewStatus"] == "approved"
        digest = "sha256:" + hashlib.sha256(unit["arabicText"].encode("utf-8")).hexdigest()
        if unit["contentHash"] != digest:
            bad("textUnits", i, "contentHash", f"does not match arabicText (verbatim UTF-8), expected {digest}")
        if not normalize_arabic(unit["arabicText"]):
            bad("textUnits", i, "arabicText", "has no letters")
        known("textUnits", i, "arabicSourceKey", unit["arabicSourceKey"], sources, "source")
        if approved:
            check_licence("textUnits", i, "arabicSourceKey", unit["arabicSourceKey"])
            if unit["key"] not in referenced:
                bad("textUnits", i, "key", f"{unit['key']} is approved but has no entry in references")
        if unit["kind"] == "hadith":
            if "hadithGrade" not in unit:
                bad("textUnits", i, "hadithGrade", "a hadith carries its grade as its source gives it")
            elif approved and unit["hadithGrade"] not in SHIPPABLE_GRADES:
                bad("textUnits", i, "hadithGrade", f"an approved hadith ships only as sahih or hasan, "
                                                   f"not {unit['hadithGrade']}")

    # Plan 9, sourcing step 7. A translation not yet approved is not an error: the unit waits for it.
    in_english = {tr["unitKey"] for _, tr in merged.rows("translations") if _english(tr)}
    for i, unit in merged.rows("textUnits"):
        if unit["reviewStatus"] == "approved" and unit["key"] not in in_english:
            bad("textUnits", i, "key", f"{unit['key']} is approved but has no English translation")

    for i, ref in merged.rows("references"):
        known("references", i, "unitKey", ref["unitKey"], units, "text unit")

    _unique(merged, problems, "translations", "translation", lambda t: (t["unitKey"], t["locale"], t["sourceKey"]),
            "sourceKey")
    for i, tr in merged.rows("translations"):
        known("translations", i, "unitKey", tr["unitKey"], units, "text unit")
        known("translations", i, "sourceKey", tr["sourceKey"], sources, "source")
        if tr["reviewStatus"] == "approved":
            check_licence("translations", i, "sourceKey", tr["sourceKey"])
    groups = {}
    for i, tr in merged.rows("translations"):
        if tr["reviewStatus"] == "approved":
            groups.setdefault((tr["unitKey"], tr["locale"]), []).append((i, tr))
    for (unit_key, locale), group in groups.items():
        preferred = [i for i, tr in group if tr.get("preferred")]
        if len(preferred) > 1:
            bad("translations", preferred[1], "preferred", f"second preferred {locale} translation of {unit_key}")
        elif not preferred and len(group) > 1:
            bad("translations", group[0][0], "preferred",
                f"{unit_key} has several {locale} translations and none is preferred")

    variants = set()
    for i, rel in merged.rows("textRelations"):
        ok = [known("textRelations", i, f, rel[f], units, "text unit") for f in ("fromUnit", "toUnit")]
        if rel["fromUnit"] == rel["toUnit"]:
            bad("textRelations", i, "toUnit", "a unit cannot be related to itself")
        elif all(ok) and rel["type"] == "variant_of":
            variants.add(frozenset((rel["fromUnit"], rel["toUnit"])))
    _unique(merged, problems, "textRelations", "relation", lambda r: (r["fromUnit"], r["toUnit"], r["type"]), "type")

    same_text = {}
    for i, unit in merged.rows("textUnits"):
        earlier = same_text.setdefault(normalize_arabic(unit["arabicText"]), [])
        for other in earlier:
            if other != unit["key"] and frozenset((other, unit["key"])) not in variants:
                bad("textUnits", i, "arabicText", f"same normalized Arabic text as unit {other}; reuse that unit, or "
                                                  "mark one variant_of the other in textRelations")
        earlier.append(unit["key"])

    for i, tag in merged.rows("contextTags"):
        known("contextTags", i, "facetKey", tag["facetKey"], facets, "context facet")
        if "parentKey" in tag:
            known("contextTags", i, "parentKey", tag["parentKey"], tags, "context tag")
            if _in_cycle(tag["key"], tags):
                bad("contextTags", i, "parentKey", "parent chain forms a loop")
        if tag["facetKey"] == STATE_FACET and tag["key"] not in MOOD_STATES:
            bad("contextTags", i, "key", f"{tag['key']} is not a mood state; the \"{STATE_FACET}\" facet holds only "
                                         f"{', '.join(MOOD_STATES)} (decision 0011)")

    _unique(merged, problems, "unitContexts", "unit context", lambda c: (c["unitKey"], c["tagKey"]), "tagKey")
    for i, link in merged.rows("unitContexts"):
        known("unitContexts", i, "unitKey", link["unitKey"], units, "text unit")
        known("unitContexts", i, "tagKey", link["tagKey"], tags, "context tag")
        if "referenceKey" in link:
            ref = refs.get(link["referenceKey"])
            if ref is None or ref["unitKey"] != link["unitKey"]:
                bad("unitContexts", i, "referenceKey",
                    f"{link['referenceKey']} is not a reference of unit {link['unitKey']}")
        elif link["relation"] == "prescribed":
            bad("unitContexts", i, "referenceKey", "a prescribed link needs a reference")

    for i, occasion in merged.rows("occasions"):
        if "parentKey" in occasion:
            known("occasions", i, "parentKey", occasion["parentKey"], occasions, "occasion")
            if _in_cycle(occasion["key"], occasions):
                bad("occasions", i, "parentKey", "parent chain forms a loop")

    for i, collection in merged.rows("collections"):
        for n, key in enumerate(collection.get("occasionKeys", [])):
            known("collections", i, f"occasionKeys[{n}]", key, occasions, "occasion")
        if len(set(collection.get("occasionKeys", []))) != len(collection.get("occasionKeys", [])):
            bad("collections", i, "occasionKeys", "an occasion is listed twice")
        last = 0
        for n, item in enumerate(collection["items"]):
            at = f"items[{n}]"
            known("collections", i, f"{at}.unitKey", item["unitKey"], units, "text unit")
            if item["position"] <= last:
                bad("collections", i, f"{at}.position", "positions must be unique and ascending")
            last = item["position"]
            low, high = item.get("repeatMin"), item.get("repeatMax")
            if (low is None) != (high is None):
                bad("collections", i, f"{at}.{'repeatMax' if high is None else 'repeatMin'}",
                    "repeatMin and repeatMax go together")
            elif low is not None and low > high:
                bad("collections", i, f"{at}.repeatMin", "repeatMin is greater than repeatMax")
            if "repeat" in item and (low is not None or high is not None):
                bad("collections", i, f"{at}.repeat", "give either repeat or repeatMin and repeatMax")
    return problems


# ---------------------------------------------------------------- building

def _english(translation):
    return translation["locale"].split("-")[0] == "en"


def shipped_rows(doc):
    """(rows per table, warnings). Only approved content, and only what that content uses."""
    translated = {t["unitKey"] for t in doc.get("translations", [])
                  if t["reviewStatus"] == "approved" and _english(t)}
    units = {u["key"]: u for u in doc["textUnits"] if u["reviewStatus"] == "approved" and u["key"] in translated}
    translations = [t for t in doc.get("translations", [])
                    if t["reviewStatus"] == "approved" and t["unitKey"] in units]
    refs = [r for r in doc.get("references", []) if r["unitKey"] in units]
    source_keys = {u["arabicSourceKey"] for u in units.values()} | {t["sourceKey"] for t in translations}
    sources = [s for s in doc["sources"] if s["key"] in source_keys]
    licence_keys = {s["licenceKey"] for s in sources}
    rows = {name: [] for name in TABLES}
    warnings = []

    for lic in doc["licences"]:
        if lic["key"] in licence_keys:
            rows["licence"].append((lic["key"], lic["name"], lic["permissionStatus"], int(lic["allowsBundling"]),
                                    int(lic["allowsOfflineCopy"]), int(lic["requiresVerbatim"]),
                                    int(lic["requiresAttribution"]), lic.get("attributionText"),
                                    lic.get("evidenceUrl"), lic.get("evidenceHash"), lic.get("reviewedOn")))
    rows["source"] = [(s["key"], s["name"], s["kind"], s.get("publisherOrTranslator"), s.get("edition"), s.get("url"),
                       s["retrievedDate"], s.get("checksum"), s["licenceKey"]) for s in sources]
    rows["text_unit"] = [(u["key"], u["kind"], u["arabicText"], u["arabicSourceKey"], u["contentHash"],
                          u.get("hadithGrade")) for u in units.values()]
    per_locale = {}
    for t in translations:
        per_locale[(t["unitKey"], t["locale"])] = per_locale.get((t["unitKey"], t["locale"]), 0) + 1
    for t in translations:
        preferred = bool(t.get("preferred")) or per_locale[(t["unitKey"], t["locale"])] == 1
        rows["translation"].append((t["unitKey"], t["locale"], t["sourceKey"], t["text"], t.get("translator"),
                                    t.get("edition"), int(preferred)))
    rows["reference"] = [(r["key"], r["unitKey"], r["scheme"], r.get("collection"), r.get("number"),
                          r.get("bookAndChapter"), r["citationText"], r.get("url")) for r in refs]
    rows["text_relation"] = [(r["fromUnit"], r["toUnit"], r["type"]) for r in doc.get("textRelations", [])
                             if r["fromUnit"] in units and r["toUnit"] in units]

    for c in doc.get("collections", []):
        items = []
        for item in c["items"]:
            if item["unitKey"] not in units:
                warnings.append(f"collection {c['key']}: position {item['position']} left out, "
                                f"unit {item['unitKey']} is not approved in both languages")
                continue
            items.append((c["key"], item["position"], item["unitKey"], item.get("repeat"), item.get("repeatMin"),
                          item.get("repeatMax"), item.get("timingCode"), int(item.get("optional", False))))
        if not items:
            warnings.append(f"collection {c['key']}: left out, it has no approved unit")
            continue
        rows["collection"].append((c["key"], c["kind"], c["version"]))
        rows["collection_title"] += [(c["key"], locale, title) for locale, title in c["titles"].items()]
        rows["collection_item"] += items
        rows["collection_occasion"] += [(c["key"], o) for o in c.get("occasionKeys", [])]

    rows["occasion"] = [(o["key"], o.get("parentKey"), o["timingRuleCode"], o["sort"])
                        for o in doc.get("occasions", [])]
    for facet in doc.get("contextFacets", []):
        rows["context_facet"].append((facet["key"],))
        rows["context_facet_name"] += [(facet["key"], loc, name) for loc, name in facet["names"].items()]
    for tag in doc.get("contextTags", []):
        rows["context_tag"].append((tag["key"], tag["facetKey"], tag.get("parentKey")))
        rows["context_tag_name"] += [(tag["key"], loc, name) for loc, name in tag["names"].items()]
    rows["unit_context"] = [(c["unitKey"], c["tagKey"], c["relation"], c.get("referenceKey"))
                            for c in doc.get("unitContexts", [])
                            if c["reviewStatus"] == "approved" and c["unitKey"] in units]

    rows["search_ar"] = [(u["key"], normalize_arabic(u["arabicText"])) for u in units.values()]
    rows["search_en"] = [(row[0], normalize_english(row[3])) for row in rows["translation"]
                         if row[6] and row[1].split("-")[0] == "en"]

    for name in rows:
        rows[name].sort(key=lambda row: json.dumps(row, ensure_ascii=False))
    left_out = len(doc["textUnits"]) - len(units)
    if left_out:
        warnings.append(f"{left_out} text unit(s) left out because they are not approved")
    return rows, warnings


def ddl():
    statements = []
    for name, (columns, key, indexes) in TABLES.items():
        body = [f"`{c}` {t}" for c, t in columns]
        body.append("PRIMARY KEY(" + ", ".join(f"`{c}`" for c in key) + ")")
        statements.append(f"CREATE TABLE `{name}` ({', '.join(body)})")
        for group in indexes:
            statements.append(f"CREATE INDEX `index_{name}_{'_'.join(group)}` ON `{name}` "
                              f"({', '.join(f'`{c}`' for c in group)})")
    return statements + [SEARCH_DDL.format(name) for name in SEARCH_TABLES]


def content_hash(meta_row, rows):
    """SHA-256 over the layout and every row, content_meta without the hash itself."""
    payload = [ddl(), meta_row, [[name, rows[name]] for name in sorted(rows) if name != "content_meta"]]
    encoded = json.dumps(payload, ensure_ascii=False, separators=(",", ":")).encode("utf-8")
    return "sha256:" + hashlib.sha256(encoded).hexdigest()


def write_database(rows, out):
    """Writes a new file next to `out` and renames it, so a failed build never leaves a partial database."""
    out = Path(out)
    out.parent.mkdir(parents=True, exist_ok=True)
    handle, temp = tempfile.mkstemp(prefix=".content-", suffix=".tmp", dir=out.parent)
    os.close(handle)
    try:
        db = sqlite3.connect(temp, isolation_level=None)
        try:
            for pragma in ("page_size=4096", "auto_vacuum=NONE", "encoding='UTF-8'", "journal_mode=OFF"):
                db.execute(f"PRAGMA {pragma}")
            db.execute("BEGIN")
            for statement in ddl():
                db.execute(statement)
            for name in list(TABLES) + list(SEARCH_TABLES):
                columns = [c for c, _ in TABLES[name][0]] if name in TABLES else ["unit_key", "body"]
                db.executemany(f"INSERT INTO `{name}` ({', '.join(f'`{c}`' for c in columns)}) "
                               f"VALUES ({', '.join('?' * len(columns))})", rows[name])
            db.execute("COMMIT")
            db.execute(f"PRAGMA user_version={DB_SCHEMA_VERSION}")
            db.execute("VACUUM")
        finally:
            db.close()
        os.chmod(temp, 0o644)
        os.replace(temp, out)
    finally:
        if os.path.exists(temp):
            os.remove(temp)


def load(inputs):
    """Reads, merges and checks the inputs. Raises ContentError with every problem of the first failing stage."""
    parts = [(path, read_json(path)) for path in input_files(inputs)]
    merged = merge(parts, read_json(SCHEMA_PATH))
    problems = rule_problems(merged)
    if problems:
        raise ContentError(problems)
    return merged.doc


def build(inputs, out=None, omit_empty=False):
    """Validates and, when `out` is given, writes the database. Returns a summary dict.

    With `omit_empty`, a build in which no text ships writes nothing and removes an earlier `out`. The summary
    carries `fileSha256` only when a file was written.
    """
    doc = load(inputs)
    rows, warnings = shipped_rows(doc)
    meta = doc["contentMeta"]
    meta_row = [1, meta["contentVersion"], DB_SCHEMA_VERSION, meta["buildDate"], meta["minAppVersion"],
                SEARCH_NORMALIZATION_VERSION]
    digest = content_hash(meta_row, rows)
    rows["content_meta"] = [tuple(meta_row + [digest])]
    summary = {"units": len(rows["text_unit"]), "translations": len(rows["translation"]),
               "contentVersion": meta["contentVersion"], "contentHash": digest, "warnings": warnings}
    if out is not None and omit_empty and not rows["text_unit"]:
        Path(out).unlink(missing_ok=True)
    elif out is not None:
        write_database(rows, out)
        summary["fileSha256"] = hashlib.sha256(Path(out).read_bytes()).hexdigest()
    return summary


def main(argv):
    parser = argparse.ArgumentParser(prog="build_content.py", description="Build content.db from content files.")
    parser.add_argument("inputs", nargs="+", help="content JSON files or directories")
    target = parser.add_mutually_exclusive_group(required=True)
    target.add_argument("--out", help="database file to write")
    target.add_argument("--check", action="store_true", help="validate only, write nothing")
    parser.add_argument("--omit-empty", action="store_true",
                        help="with --out: when no text ships, write no file and remove an earlier one")
    args = parser.parse_args(argv[1:])
    try:
        summary = build(args.inputs, args.out, args.omit_empty)
    except ContentError as e:
        for problem in e.problems:
            print(f"build_content: {problem}")
        print(f"build_content: {len(e.problems)} problem(s), nothing written")
        return 1
    for warning in summary["warnings"]:
        print(f"build_content: warning: {warning}")
    print(f"build_content: {summary['units']} unit(s), {summary['translations']} translation(s), "
          f"content version {summary['contentVersion']}, content hash {summary['contentHash']}")
    if "fileSha256" in summary:
        print(f"build_content: wrote {args.out}, file sha256:{summary['fileSha256']}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
