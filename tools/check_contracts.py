#!/usr/bin/env python3
"""Validates the Phase 0 contracts (plan 28 item 8): content schema, digest/answer/event/recommendation schemas,
their valid and invalid fixtures, the semantic content rules JSON Schema cannot express, and that the size limits
in shared/contracts/limits.json are derived from the schemas and reachable by a generated worst-case instance.
Needs `jsonschema` (pinned in CI). Usage: check_contracts.py <repo-root>
"""
import hashlib
import json
import re
import sys
from pathlib import Path

import jsonschema
from jsonschema import Draft202012Validator

sys.path.insert(0, str(Path(__file__).parent))
import derive_limits  # noqa: E402

CHECKER = jsonschema.FormatChecker()
SCHEMAS = {
    "content/schema": {"content": "content.schema.json"},
    "shared/contracts/schemas": {
        "digest": "digest.schema.json", "answer": "answer.schema.json",
        "interaction_event": "interaction_event.schema.json", "recommendation": "recommendation.schema.json",
    },
}


def load(path):
    return json.loads(Path(path).read_text(encoding="utf-8"))


def validator(schema):
    Draft202012Validator.check_schema(schema)
    return Draft202012Validator(schema, format_checker=CHECKER)


def content_semantics(doc):
    """Rules from plan section 9 that need more than structure. Returns a list of problem strings."""
    problems = []
    units = {u["key"]: u for u in doc.get("textUnits", [])}
    refs = {r["key"]: r for r in doc.get("references", [])}
    licences = {l["key"]: l for l in doc.get("licences", [])}
    sources = {s["key"]: s for s in doc.get("sources", [])}
    for s in sources.values():
        if s["licenceKey"] not in licences:
            problems.append(f"source {s['key']}: unknown licence {s['licenceKey']}")
    for u in units.values():
        digest = "sha256:" + hashlib.sha256(u["arabicText"].encode("utf-8")).hexdigest()
        if u["contentHash"] != digest:
            problems.append(f"text unit {u['key']}: contentHash does not match arabicText (verbatim UTF-8)")
        src = sources.get(u["arabicSourceKey"])
        if src is None:
            problems.append(f"text unit {u['key']}: unknown source {u['arabicSourceKey']}")
        elif u["reviewStatus"] == "reviewed" and licences.get(src["licenceKey"], {}).get("permissionStatus") != "cleared":
            problems.append(f"text unit {u['key']}: reviewed but licence of {src['key']} is not cleared")
        if u["kind"] == "hadith" and u["reviewStatus"] == "reviewed" and u.get("hadithGrade") not in ("sahih", "hasan"):
            problems.append(f"text unit {u['key']}: hadith ships only as sahih or hasan")
    for r in refs.values():
        if r["unitKey"] not in units:
            problems.append(f"reference {r['key']}: unknown unit {r['unitKey']}")
    for c in doc.get("unitContexts", []):
        if c["unitKey"] not in units:
            problems.append(f"unit context: unknown unit {c['unitKey']}")
        if c["relation"] == "prescribed":
            ref = refs.get(c.get("referenceKey", ""))
            if ref is None or ref["unitKey"] != c["unitKey"]:
                problems.append(f"unit context {c['unitKey']}/{c['tagKey']}: prescribed needs a reference of the same unit")
    for col in doc.get("collections", []):
        positions = [i["position"] for i in col["items"]]
        if positions != sorted(set(positions)):
            problems.append(f"collection {col['key']}: positions must be unique and ascending")
        for i in col["items"]:
            if i["unitKey"] not in units:
                problems.append(f"collection {col['key']}: unknown unit {i['unitKey']}")
    return problems


def digest_semantics(doc):
    problems = []
    if len(doc["days"]) > derive_limits.KIND_DAYS[doc["kind"]]:
        problems.append(f"digest kind {doc['kind']} allows at most {derive_limits.KIND_DAYS[doc['kind']]} days")
    for d in doc["days"]:
        for iv in d.get("usageIntervals", []) + d.get("chargingIntervals", []):
            if iv["end"] < iv["start"]:
                problems.append("interval ends before it starts")
    return problems


def worst_instance(node, root, days=None):
    node = derive_limits.resolve(node, root)
    if "const" in node:
        return node["const"]
    if "enum" in node:
        return max(node["enum"], key=lambda v: len(json.dumps(v)))
    t = node["type"]
    if t == "boolean":
        return False
    if t == "integer":
        return max((node["minimum"], node["maximum"]), key=lambda v: len(str(v)))
    if t == "number":
        return 0.8500
    if t == "string":
        if node.get("format") == "uuid":
            return "00000000-0000-4000-8000-000000000000"
        if node.get("format") == "date":
            return "2026-12-31"
        pat = node.get("pattern", "")
        if "maxLength" in node and ":" in pat:
            return "a" * node["maxLength"]
        if pat.startswith("^P"):
            return "P99"
        n = derive_limits.pattern_max(pat) if pat else node["maxLength"]
        return "a" * n
    if t == "array":
        n = node["maxItems"]
        if node.get("uniqueItems"):  # only used for small integer sets in these schemas
            item = derive_limits.resolve(node["items"], root)
            return list(range(item["minimum"], item["minimum"] + n))
        return [worst_instance(node["items"], root) for _ in range(n)]
    if t == "object":
        out = {}
        for k, sub in node["properties"].items():
            if k == "days" and days is not None:
                out[k] = [worst_instance(sub["items"], root) for _ in range(days)]
            else:
                out[k] = worst_instance(sub, root)
        return out
    raise ValueError(t)


def main(argv):
    root = Path(argv[1])
    problems = []
    validators = {}
    for rel, files in SCHEMAS.items():
        for name, fname in files.items():
            try:
                validators[name] = validator(load(root / rel / fname))
            except Exception as e:  # noqa: BLE001
                problems.append(f"{rel}/{fname}: not a valid schema: {e}")
    fixture_dirs = {"content": root / "content/schema/fixtures"}
    for name in ("digest", "answer", "interaction_event", "recommendation"):
        fixture_dirs[name] = root / "shared/contracts/fixtures" / name
    for name, base in fixture_dirs.items():
        v = validators.get(name)
        if v is None:
            continue
        for expect, sub in ((True, "valid"), (False, "invalid")):
            files = sorted((base / sub).glob("*.json")) if (base / sub).exists() else []
            if sub == "valid" and not files:
                problems.append(f"{name}: no valid fixture in {base / sub}")
            if sub == "invalid" and not files:
                problems.append(f"{name}: no invalid fixture in {base / sub}")
            for f in files:
                doc = load(f)
                errs = list(v.iter_errors(doc))
                sem = []
                if not errs:
                    sem = content_semantics(doc) if name == "content" else digest_semantics(doc) if name == "digest" else []
                bad = bool(errs or sem)
                if expect and bad:
                    problems.append(f"{f.relative_to(root)}: expected valid, got {[e.message[:100] for e in errs] or sem}")
                if not expect and not bad:
                    problems.append(f"{f.relative_to(root)}: expected invalid but it passed")
    # derived limits
    try:
        if derive_limits.main(["x", str(root), "--check"]) != 0:
            problems.append("shared/contracts/limits.json is not derived from the current schemas")
        limits = derive_limits.compute(root)
        sdir = root / "shared/contracts/schemas"
        for kind, days in derive_limits.KIND_DAYS.items():
            schema = load(sdir / "digest.schema.json")
            inst = worst_instance(schema, schema, days=days)
            inst["kind"] = kind
            if not validators["digest"].is_valid(inst):
                problems.append(f"worst-case digest ({kind}) does not validate against its schema")
            size = len(json.dumps(inst, separators=(",", ":"), ensure_ascii=False).encode("utf-8"))
            bound = limits["digest"][kind]["worstCaseBytes"]
            if not (0.95 * bound <= size <= bound):
                problems.append(f"worst-case digest {kind}: generated {size} bytes vs derived bound {bound}")
        schema = load(sdir / "answer.schema.json")
        inst = worst_instance(schema, schema)
        if not validators["answer"].is_valid(inst):
            problems.append("worst-case answer does not validate against its schema")
        size = len(json.dumps(inst, separators=(",", ":"), ensure_ascii=False).encode("utf-8"))
        bound = limits["answer"]["any"]["worstCaseBytes"]
        if not (0.95 * bound <= size <= bound):
            problems.append(f"worst-case answer: generated {size} bytes vs derived bound {bound}")
    except Exception as e:  # noqa: BLE001
        problems.append(f"limits check failed: {e!r}")
    for p in problems:
        print(f"check_contracts: {p}")
    print(f"check_contracts: {len(problems)} problem(s)")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
