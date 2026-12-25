"""The guard of docs/DECISIONS/0016: it passes on the real sources and fails on each way of going around the
theme. A guard nobody has seen fail proves nothing, so every rule has a case here."""
import sys
import tempfile
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(REPO / "tools"))

import check_design_tokens as cdt  # noqa: E402

TOKENS = "core/designsystem/src/main/kotlin/x/Tokens.kt"
SCREEN = "app/src/main/java/x/Screen.kt"


class DesignTokens(unittest.TestCase):
    def run_check(self, files: dict) -> list:
        with tempfile.TemporaryDirectory() as d:
            files = {TOKENS: "internal val A = Color(0xFF2F5D50)\n", SCREEN: "fun a() = Unit\n", **files}
            for name, text in files.items():
                path = Path(d) / name
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_text(text, encoding="utf-8")
            return cdt.check(Path(d))

    def test_real_sources_pass(self):
        self.assertEqual(cdt.check(REPO), [])

    def test_each_way_around_the_theme_fails(self):
        for code in [
            "val c = Color(0xFF112233)",
            "val c = Color.Red",
            "val c = android.graphics.Color.WHITE",
            'val c = parseColor("#112233")',
            "view.setBackgroundColor(0xFF112233.toInt())",
            "Modifier.padding(16.dp)",
            "Modifier.padding(16\n    .dp)",
            "val s = 14.sp",
            "val s = (size * 1.8f).sp",
            "val s = size.sp",
            "val d = Dp(4f)",
            "view.setTextSize(20f)",
            "val t = TextStyle()",
            "Text(x, fontWeight = FontWeight.Bold)",
            "Text(x, fontSize = big)",
            "val f = R.font.amiri_regular",
            "val s = RoundedCornerShape(corner)",
            "val c = lightColorScheme()",
            "val c = colorResource(R.color.x)",
            "val c = MaterialTheme.colorScheme.primary",
            "val c = RafiqTheme.colors.primary.copy(alpha = 0.5f)",
            "setContent {\n    Root()\n}",
        ]:
            with self.subTest(code=code):
                self.assertNotEqual(self.run_check({SCREEN: code + "\n"}), [])

    def test_theme_use_and_prose_pass(self):
        code = (
            "// never Color(0xFF000000) or 4.dp\n/* 12.sp */\n"
            'val note = "16.dp and Color.Red"\n'
            "val c = RafiqTheme.colors.primary\n"
            "val t = Color.Transparent\n"
            "fun f(style: TextStyle, color: Color) = Modifier.weight(1f).padding(RafiqTheme.spacing.gutter)\n"
            "setContent {\n    RafiqTheme {\n        Root()\n    }\n}\n"
        )
        self.assertEqual(self.run_check({SCREEN: code}), [])

    def test_new_module_is_covered(self):
        problems = self.run_check({"feature/overlay/src/main/kotlin/Bubble.kt": "val s = 56.dp\n"})
        self.assertTrue(any("feature/overlay" in p for p in problems))

    def test_design_system_literal_outside_tokens_fails(self):
        problems = self.run_check({"core/designsystem/src/main/kotlin/x/Theme.kt": "val s = 4.dp\n"})
        self.assertTrue(any("Theme.kt:1" in p for p in problems))

    def test_xml_colour_must_be_a_token(self):
        res = "app/src/main/res/values/colors.xml"
        self.assertEqual(self.run_check({res: "<color>#2F5D50</color><!-- #000000 -->"}), [])
        self.assertEqual(self.run_check({res: "<color>#FF2F5D50</color>"}), [])
        self.assertTrue(self.run_check({res: "<color>#123456</color>"}))


if __name__ == "__main__":
    unittest.main()
