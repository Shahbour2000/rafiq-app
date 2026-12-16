# Delivery manifest 2026-12-16 (b)

الملفات داخل هذا الـZIP فقط؛ لا حذف داخله.

## NEW
- `.github/workflows/deps-verification.yml` — workflow يدوي: توليد verification-metadata.xml من التنزيل الفعلي
- `.github/workflows/fonts-fetch.yml` — workflow يدوي: تنزيل الخطوط المرشحة ونصوص OFL مع SHA-256 (لا يضمّن شيئًا)
- `docs/DECISIONS/0009-api34-language-switch-test-failure.md` — سجل فشل API 34: وقائع، فرضية، تغييرات
- `docs/DELIVERY_MANIFEST_2026-12-16_b.md` — قائمة تسليم هذا الـZIP
- `tools/ci_junit_summary.py` — ملخص الاختبارات المنفَّذة والفاشلة مع نص التأكيد

## UPDATED
- `.github/workflows/ci.yml` — يرفع تشخيصات المحاكي دائمًا + ملخص JUnit
- `app/src/androidTest/java/com/rafiq/app/LanguageSwitchInstrumentedTest.kt` — رسائل تأكيد بالحالة الفعلية + انتظار شرطي لـLocaleManager (API 33+)؛ التأكيدات نفسها
- `docs/CHANGES.md` — قسم هذا التسليم
- `docs/DECISIONS/0008-ci-plugin-resolution-failure.md` — تحديث: التشغيل اللاحق نجح؛ السبب غير مُثبَت
- `docs/PHASE0_PROGRESS.md` — نتائج التشغيل 49781269153 مفصولة + حالة محدّثة
- `tools/ci_emulator_test.sh` — يحفظ السجلات وlogcat وحالة adb وتقارير JUnit
- `tools/tests/test_ci_helpers.py` — اختباران لملخص JUnit
