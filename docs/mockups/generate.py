#!/usr/bin/env python3
"""Generates the Phase 0 mockups (A-0.3): Today, Tasbeeh, Library, Settings, each in Arabic RTL and English LTR.
One template + the design tokens of core/designsystem/.../Tokens.kt; no religious text (placeholders only).
Usage: generate.py <out-dir>   (needs Playwright with Chromium; writes <screen>-<lang>.html and .png)
Mockups are proposals to approve, not the implementation.
"""
import sys
from pathlib import Path

TOK = dict(bg="#F7F4EE", surface="#FFFFFF", primary="#2F5D50", secondary="#826633", text="#1F2A27", muted="#5B6862", line="#E3DED3", onprimary="#FFFFFF")

T = {
  "ar": {
    "dir": "rtl", "lang": "ar", "today": "اليوم", "tasbeeh": "التسبيح", "library": "المكتبة", "settings": "الإعدادات",
    "next": "التالي", "morning": "مجموعة الصباح", "ph_title": "عنوان الذكر (نص تجريبي)", "ph_text": "هنا يظهر نص الذكر كما هو في المصدر المراجع",
    "done": "تم", "snooze": "تأجيل", "count": "العدد", "of": "من", "reset": "إعادة", "tap": "المس للعدّ",
    "search": "ابحث في المكتبة", "c1": "أذكار الصباح", "c2": "أذكار المساء", "c3": "بعد الصلاة", "c4": "قبل النوم", "items": "ذكر",
    "language": "اللغة", "l_sys": "لغة الجهاز", "l_ar": "العربية", "l_en": "English", "reminders": "التذكيرات",
    "reminders_d": "أوقات التذكير والصمت", "sound": "الصوت", "sound_d": "ملفات صوتية على جهازك", "privacy": "الخصوصية والبيانات",
    "privacy_d": "كل شيء محلي افتراضياً", "backup": "نسخة احتياطية", "backup_d": "تصدير واستعادة", "ai": "التحليل الذكي (اختياري)", "ai_d": "معطّل افتراضياً",
    "nextat": "التذكير القادم 07:00", "streakless": "بلا عدّاد أيام متتالية",
  },
  "en": {
    "dir": "ltr", "lang": "en", "today": "Today", "tasbeeh": "Tasbeeh", "library": "Library", "settings": "Settings",
    "next": "Next", "morning": "Morning set", "ph_title": "Dhikr title (sample text)", "ph_text": "The dhikr text appears here exactly as in the reviewed source",
    "done": "Done", "snooze": "Snooze", "count": "Count", "of": "of", "reset": "Reset", "tap": "Tap to count",
    "search": "Search the library", "c1": "Morning", "c2": "Evening", "c3": "After prayer", "c4": "Before sleep", "items": "items",
    "language": "Language", "l_sys": "System language", "l_ar": "العربية", "l_en": "English", "reminders": "Reminders",
    "reminders_d": "Reminder times and quiet hours", "sound": "Sound", "sound_d": "Audio files on your device", "privacy": "Privacy and data",
    "privacy_d": "Everything is local by default", "backup": "Backup", "backup_d": "Export and restore", "ai": "Smart analysis (optional)", "ai_d": "Off by default",
    "nextat": "Next reminder 07:00", "streakless": "No streak counter",
  },
}

CSS = """
:root{--bg:%(bg)s;--surface:%(surface)s;--primary:%(primary)s;--secondary:%(secondary)s;--text:%(text)s;--muted:%(muted)s;--line:%(line)s;--onp:%(onprimary)s}
*{box-sizing:border-box;margin:0}
body{background:#d9d6cf;display:flex;justify-content:center;padding:24px;font-family:'Noto Naskh Arabic','Noto Sans',system-ui,sans-serif}
.phone{width:360px;height:760px;background:var(--bg);color:var(--text);border-radius:28px;overflow:hidden;display:flex;flex-direction:column;position:relative}
.top{padding:24px 20px 8px;font-size:22px;font-weight:600}
.sub{padding:0 20px;color:var(--muted);font-size:14px}
.body{flex:1;padding:16px 20px;display:flex;flex-direction:column;gap:12px;overflow:hidden}
.panel{background:var(--surface);border:1px solid var(--line);border-radius:16px;padding:16px}
.row{display:flex;align-items:center;justify-content:space-between;gap:12px;min-height:56px;padding:8px 0;border-bottom:1px solid var(--line)}
.row:last-child{border-bottom:0}.row b{display:block;font-size:16px;font-weight:500}.row small{color:var(--muted);font-size:13px}
.btn{background:var(--primary);color:var(--onp);border-radius:24px;min-height:48px;display:flex;align-items:center;justify-content:center;font-size:16px;flex:1}
.btn.ghost{background:transparent;color:var(--primary);border:1.5px solid var(--primary)}
.btns{display:flex;gap:12px}
.dhikr{font-size:24px;line-height:1.9;text-align:center;padding:12px 0}
.meta{color:var(--muted);font-size:14px;text-align:center}
.nav{display:flex;border-top:1px solid var(--line);background:var(--surface);height:64px}
.nav div{flex:1;display:flex;align-items:center;justify-content:center;font-size:14px;color:var(--muted);flex-direction:column;gap:4px}
.nav div.on{color:var(--primary);font-weight:600}.nav div.on::before{content:"";width:48px;height:3px;background:var(--primary);border-radius:2px;margin-bottom:2px}
.nav div::before{content:"";height:3px;margin-bottom:2px}
.ring{width:220px;height:220px;border-radius:50%%;border:10px solid var(--line);border-top-color:var(--primary);border-inline-end-color:var(--primary);margin:8px auto;display:flex;flex-direction:column;align-items:center;justify-content:center}
.ring .n{font-size:56px;font-weight:600;color:var(--primary);font-variant-numeric:tabular-nums}
.search{background:var(--surface);border:1px solid var(--line);border-radius:24px;min-height:48px;padding:0 16px;display:flex;align-items:center;color:var(--muted)}
.radio{width:20px;height:20px;border-radius:50%%;border:2px solid var(--muted)}.radio.on{border-color:var(--primary);background:radial-gradient(var(--primary) 45%%,transparent 50%%)}
.chev{color:var(--muted);font-size:18px}
"""

def nav(t, active):
    items = [("today", t["today"]), ("tasbeeh", t["tasbeeh"]), ("library", t["library"]), ("settings", t["settings"])]
    return '<div class="nav">' + "".join(f'<div class="{"on" if k == active else ""}">{v}</div>' for k, v in items) + "</div>"

def screen(name, t):
    if name == "today":
        body = f'''<div class="panel"><div class="meta" style="text-align:start">{t["nextat"]}</div>
        <div style="font-size:18px;margin:8px 0">{t["morning"]}</div><div class="dhikr" style="font-size:22px">{t["ph_title"]}</div>
        <div class="btns"><div class="btn">{t["done"]}</div><div class="btn ghost">{t["snooze"]}</div></div></div>
        <div class="panel"><div class="row"><div><b>{t["c1"]}</b><small>12 {t["items"]}</small></div><span class="chev">›</span></div>
        <div class="row"><div><b>{t["c2"]}</b><small>10 {t["items"]}</small></div><span class="chev">›</span></div></div>
        <div class="meta">{t["streakless"]}</div>'''
        title, sub = t["today"], ""
    elif name == "tasbeeh":
        body = f'''<div class="dhikr">{t["ph_text"]}</div><div class="ring"><div class="n">17</div><div class="meta">{t["of"]} 33</div></div>
        <div class="meta">{t["tap"]}</div><div class="btns" style="margin-top:auto"><div class="btn ghost">{t["reset"]}</div><div class="btn">{t["next"]}</div></div>'''
        title, sub = t["tasbeeh"], t["ph_title"]
    elif name == "library":
        body = f'''<div class="search">{t["search"]}</div><div class="panel">''' + "".join(
            f'<div class="row"><div><b>{t[c]}</b><small>{n} {t["items"]}</small></div><span class="chev">›</span></div>' for c, n in (("c1", 12), ("c2", 10), ("c3", 8), ("c4", 9))) + "</div>"
        title, sub = t["library"], ""
    else:
        langs = "".join(f'<div class="row"><b>{t[k]}</b><span class="radio {"on" if k == "l_sys" else ""}"></span></div>' for k in ("l_sys", "l_ar", "l_en"))
        rows = "".join(f'<div class="row"><div><b>{t[a]}</b><small>{t[a + "_d"]}</small></div><span class="chev">›</span></div>' for a in ("reminders", "sound", "privacy", "backup", "ai"))
        body = f'<div class="panel"><b style="font-size:14px;color:var(--muted)">{t["language"]}</b>{langs}</div><div class="panel">{rows}</div>'
        title, sub = t["settings"], ""
    return f'''<!doctype html><html lang="{t["lang"]}" dir="{t["dir"]}"><meta charset="utf-8"><meta name="viewport" content="width=device-width">
<style>{CSS % TOK}</style><body><div class="phone"><div class="top">{title}</div><div class="sub">{sub}</div><div class="body">{body}</div>{nav(t, name)}</div></body></html>'''

def main(out):
    from playwright.sync_api import sync_playwright
    out = Path(out); out.mkdir(parents=True, exist_ok=True)
    with sync_playwright() as p:
        b = p.chromium.launch()
        for name in ("today", "tasbeeh", "library", "settings"):
            for lang in ("ar", "en"):
                f = out / f"{name}-{lang}.html"
                f.write_text(screen(name, T[lang]), encoding="utf-8")
                pg = b.new_page(viewport={"width": 408, "height": 808}, device_scale_factor=2)
                pg.goto(f.resolve().as_uri()); pg.screenshot(path=str(out / f"{name}-{lang}.png")); pg.close()
        b.close()

if __name__ == "__main__":
    main(sys.argv[1])
