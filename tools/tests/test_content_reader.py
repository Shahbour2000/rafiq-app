"""The app reads content.db through Room (core/data). Room refuses a prepackaged database whose tables do not
match its entities, and that shows only on a device. These tests compare the two here: each entity with the table
tools/build_content.py creates, and each DAO query against a database built from the library fixture."""
import re
import sqlite3
import sys
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
sys.path.insert(0, str(ROOT / "tools"))
import build_content as bc  # noqa: E402

CONTENT = ROOT / "core/data/src/main/kotlin/com/rafiq/app/core/data/content"
FIXTURE = ROOT / "content/schema/fixtures/valid/library.json"
TYPES = {"String": "TEXT NOT NULL", "String?": "TEXT", "Int": "INTEGER NOT NULL", "Int?": "INTEGER"}


def names(block: str):
    return re.findall(r'"(\w+)"', block or "")


def entities():
    """table -> (columns, primary key, indexes) as ContentEntities.kt declares them."""
    text = (CONTENT / "ContentEntities.kt").read_text(encoding="utf-8")
    found = {}
    for header, body in re.findall(r"@Entity\((.*?)\)\s*data class \w+\((.*?)\n\)", text, re.S):
        table = re.search(r'tableName = "(\w+)"', header).group(1)
        key = names(re.search(r"primaryKeys = \[(.*?)\]", header, re.S)[1])
        indexes = {tuple(names(m)) for m in re.findall(r"Index\(\s*(.*?)\)", header, re.S)}
        columns = []
        for info, name, kind in re.findall(r'(?:@ColumnInfo\(name = "(\w+)"\) )?val (\w+): (\w+\??)', body):
            columns.append((info or name, TYPES[kind]))
        found[table] = (columns, tuple(key), indexes)
    return found


def queries():
    text = (CONTENT / "ContentDao.kt").read_text(encoding="utf-8")
    return ["".join(re.findall(r'"((?:[^"\\]|\\.)*)"', q))
            for q in re.findall(r"@Query\((.*?)\)\s*fun ", text, re.S)]


class Reader(unittest.TestCase):
    def test_each_entity_matches_its_table(self):
        declared = entities()
        self.assertGreater(len(declared), 10)
        for table, (columns, key, indexes) in declared.items():
            with self.subTest(table=table):
                expected_columns, expected_key, expected_indexes = bc.TABLES[table]
                self.assertEqual(columns, list(expected_columns))
                self.assertEqual(key, tuple(expected_key))
                self.assertEqual(indexes, {tuple(i) for i in expected_indexes})

    def test_the_database_version_is_the_layout_version(self):
        text = (CONTENT / "ContentDatabase.kt").read_text(encoding="utf-8")
        self.assertEqual(int(re.search(r"version = (\d+)", text)[1]), bc.DB_SCHEMA_VERSION)

    def test_each_query_runs_on_a_built_database(self):
        with tempfile.TemporaryDirectory() as d:
            out = Path(d) / "content.db"
            bc.build([str(FIXTURE)], out)
            db = sqlite3.connect(out)
            found = queries()
            self.assertGreater(len(found), 8)
            for query in found:
                with self.subTest(query=query):
                    # A Room list parameter is written (:name); give every parameter one value.
                    db.execute(query, {p: "x" for p in re.findall(r":(\w+)", query)}).fetchall()
            db.close()

    def test_the_app_reads_the_attribution_of_what_shipped(self):
        query = [q for q in queries() if "`licence`" in q]
        self.assertEqual(1, len(query), "ContentDao has no licence query")
        with tempfile.TemporaryDirectory() as d:
            out = Path(d) / "content.db"
            bc.build([str(FIXTURE)], out)
            db = sqlite3.connect(out)
            names_at = [c[0] for c in db.execute(query[0]).description].index("attribution_text")
            found = [row[names_at] for row in db.execute(query[0])]
            db.close()
        self.assertEqual(["Fixture attribution (https://example.invalid)"], found)

    def test_the_fixture_never_ships_its_unreviewed_text(self):
        with tempfile.TemporaryDirectory() as d:
            out = Path(d) / "content.db"
            bc.build([str(FIXTURE)], out)
            db = sqlite3.connect(out)
            for table, column in (("text_unit", "key"), ("unit_context", "unit_key"),
                                  ("collection_item", "unit_key"), ("translation", "unit_key")):
                rows = db.execute(f"SELECT `{column}` FROM `{table}`").fetchall()
                self.assertNotIn(("fixture_unit_pending",), rows, table)
            db.close()


if __name__ == "__main__":
    unittest.main()
