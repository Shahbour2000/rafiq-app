#!/usr/bin/env python3
"""Derives the worst-case serialized size (UTF-8 bytes, compact JSON) of a schema, plan 15 / R12.
Every array and string in the contract schemas is bounded, so the maximum is computable; the request limit stored
in `ai_config` is that maximum plus a margin. Usage:
  derive_limits.py <repo-root> [--write]     prints limits; with --write also updates shared/contracts/limits.json
  derive_limits.py <repo-root> --check       fails if limits.json is not what the schemas currently derive
"""
import json
import math
import re
import sys
from pathlib import Path

MARGIN = 0.25
KIND_DAYS = {"onboarding": 14, "daily": 1, "weekly": 7}


def resolve(node, root):
    while "$ref" in node:
        ref = node["$ref"]
        assert ref.startswith("#/"), ref
        cur = root
        for part in ref[2:].split("/"):
            cur = cur[part]
        node = cur
    return node


def int_len(lo, hi):
    return max(len(str(lo)), len(str(hi)))


def pattern_max(pattern):
    m = re.search(r"\{\d*,(\d+)\}\$?$", pattern)
    if m:
        # prefix before the quantifier (e.g. ^P[0-9]{1,2}$ has a literal 'P')
        return int(m.group(1)) + (1 if pattern.startswith("^P") else 0)
    raise ValueError(f"unbounded pattern {pattern}")


def worst(node, root, days=None):
    node = resolve(node, root)
    if "const" in node:
        return len(json.dumps(node["const"], separators=(",", ":")))
    if "enum" in node:
        return max(len(json.dumps(v, separators=(",", ":"))) for v in node["enum"])
    t = node.get("type")
    if t == "boolean":
        return 5
    if t == "integer":
        return int_len(node["minimum"], node["maximum"])
    if t == "number":
        return 6
    if t == "string":
        if node.get("format") == "uuid":
            return 38
        if node.get("format") == "date":
            return 12
        if "maxLength" in node:
            return node["maxLength"] + 2
        if "pattern" in node:
            return pattern_max(node["pattern"]) + 2
        raise ValueError(f"unbounded string {node}")
    if t == "array":
        n = node["maxItems"]
        item = worst(node["items"], root)
        return 2 + n * item + max(n - 1, 0)
    if t == "object":
        total, count = 2, 0
        for key, sub in node.get("properties", {}).items():
            sub_size = worst(sub, root)
            if key == "days" and days is not None:
                sub_size = 2 + days * worst(sub["items"], root) + max(days - 1, 0)
            total += len(key) + 3 + sub_size
            count += 1
        return total + max(count - 1, 0)
    raise ValueError(f"unsupported node {node}")


def compute(root_dir):
    sdir = Path(root_dir) / "shared/contracts/schemas"
    digest = json.loads((sdir / "digest.schema.json").read_text())
    answer = json.loads((sdir / "answer.schema.json").read_text())
    out = {"margin": MARGIN, "digest": {}, "answer": {}}
    for kind, days in KIND_DAYS.items():
        raw = worst(digest, digest, days=days)
        out["digest"][kind] = {"worstCaseBytes": raw, "limitBytes": math.ceil(raw * (1 + MARGIN) / 1024) * 1024}
    raw = worst(answer, answer)
    out["answer"]["any"] = {"worstCaseBytes": raw, "limitBytes": math.ceil(raw * (1 + MARGIN) / 1024) * 1024}
    return out


def main(argv):
    root = argv[1]
    limits = compute(root)
    target = Path(root) / "shared/contracts/limits.json"
    text = json.dumps(limits, indent=2) + "\n"
    if "--write" in argv:
        target.write_text(text)
    if "--check" in argv:
        if not target.exists() or target.read_text() != text:
            print("derive_limits: limits.json is out of date; run derive_limits.py <root> --write")
            return 1
    if "--check" not in argv:
        print(text, end="")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
