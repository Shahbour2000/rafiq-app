# Delivery manifest 2026-12-16

ملفات هذا الـZIP فقط (مسارات نسبية لجذر المستودع). لا حذف داخل الـZIP.

## NEW
- `backend/BACKEND_CONTRACT.md` — عقد الخلفية (وثيقة فقط)
- `backend/supabase/schema.sql` — مخطط Postgres مرجعي (غير مطبَّق)
- `content/schema/content.schema.json` — مخطط حزمة المحتوى
- `content/schema/fixtures/invalid/free_text_virtue_field.json` — fixture غير صالح (يجب أن يُرفض)
- `content/schema/fixtures/invalid/hadith_daif_reviewed.json` — fixture غير صالح (يجب أن يُرفض)
- `content/schema/fixtures/invalid/hash_mismatch.json` — fixture غير صالح (يجب أن يُرفض)
- `content/schema/fixtures/invalid/position_not_gap_of_10.json` — fixture غير صالح (يجب أن يُرفض)
- `content/schema/fixtures/invalid/prescribed_without_reference.json` — fixture غير صالح (يجب أن يُرفض)
- `content/schema/fixtures/invalid/reviewed_without_cleared_licence.json` — fixture غير صالح (يجب أن يُرفض)
- `content/schema/fixtures/valid/minimal.json` — fixture صالح
- `docs/DECISIONS/0007-sdk-targets-and-exact-alarm.md` — قرارا MN-11 وB22
- `docs/DECISIONS/0008-ci-plugin-resolution-failure.md` — تحليل فشل CI: وقائع وفرضيات والتعديل
- `docs/DELIVERY_MANIFEST_2026-12-16.md` — قائمة تسليم هذا الـZIP
- `docs/mockups/generate.py` — مولّد النماذج من قالب ورموز التصميم
- `docs/mockups/out/library-ar.png` — نموذج شاشة (صورة) للمراجعة A-0.3
- `docs/mockups/out/library-en.png` — نموذج شاشة (صورة) للمراجعة A-0.3
- `docs/mockups/out/settings-ar.png` — نموذج شاشة (صورة) للمراجعة A-0.3
- `docs/mockups/out/settings-en.png` — نموذج شاشة (صورة) للمراجعة A-0.3
- `docs/mockups/out/tasbeeh-ar.png` — نموذج شاشة (صورة) للمراجعة A-0.3
- `docs/mockups/out/tasbeeh-en.png` — نموذج شاشة (صورة) للمراجعة A-0.3
- `docs/mockups/out/today-ar.png` — نموذج شاشة (صورة) للمراجعة A-0.3
- `docs/mockups/out/today-en.png` — نموذج شاشة (صورة) للمراجعة A-0.3
- `shared/contracts/docs/AI_PROVIDER.md` — تصميم AiProvider وMock
- `shared/contracts/docs/GUARD_PREDICATES.md` — حرّاس الأدلة و digest_id
- `shared/contracts/docs/SIZE_LIMITS.md` — اشتقاق حدود الحجم
- `shared/contracts/fixtures/answer/invalid/bad_digest_id.json` — 
- `shared/contracts/fixtures/answer/invalid/confidence_over_1.json` — 
- `shared/contracts/fixtures/answer/invalid/free_text_field.json` — 
- `shared/contracts/fixtures/answer/invalid/missing_evidence.json` — 
- `shared/contracts/fixtures/answer/valid/daily.json` — 
- `shared/contracts/fixtures/digest/invalid/app_name_field.json` — 
- `shared/contracts/fixtures/digest/invalid/bad_time_bucket.json` — 
- `shared/contracts/fixtures/digest/invalid/coordinates.json` — 
- `shared/contracts/fixtures/digest/invalid/daily_with_two_days.json` — 
- `shared/contracts/fixtures/digest/invalid/not_rounded_to_15_minutes.json` — 
- `shared/contracts/fixtures/digest/valid/daily.json` — 
- `shared/contracts/fixtures/interaction_event/invalid/location.json` — 
- `shared/contracts/fixtures/interaction_event/invalid/mood.json` — 
- `shared/contracts/fixtures/interaction_event/invalid/unknown_action.json` — 
- `shared/contracts/fixtures/interaction_event/valid/done.json` — 
- `shared/contracts/fixtures/recommendation/invalid/ai_without_digest.json` — 
- `shared/contracts/fixtures/recommendation/invalid/free_text_reason.json` — 
- `shared/contracts/fixtures/recommendation/valid/ai.json` — 
- `shared/contracts/limits.json` — حدود الحجم المولَّدة من المخططات
- `shared/contracts/schemas/answer.schema.json` — مخطط JSON للعقد
- `shared/contracts/schemas/digest.schema.json` — مخطط JSON للعقد
- `shared/contracts/schemas/interaction_event.schema.json` — مخطط JSON للعقد
- `shared/contracts/schemas/recommendation.schema.json` — مخطط JSON للعقد
- `tools/check_contracts.py` — فحص العقود وfixtures والحدود
- `tools/derive_limits.py` — اشتقاق أسوأ حجم من المخطط
- `tools/tests/test_contracts.py` — اختبارات العقود

## UPDATED
- `.github/workflows/ci.yml` — بوابة حلّ المكوّنات قبل البناء + خطوة العقود + jsonschema
- `docs/CHANGES.md` — سجل التسليمات (قسم هذا التسليم + تصحيح حالة probe)
- `docs/DECISIONS/0005-pre-phase0-closure-resolutions.md` — تصحيح صف Kotlin في R18
- `docs/PHASE0_PROGRESS.md` — حالة Phase 0 بـPASS/FAIL/BLOCKED/NOT RUN
- `docs/PRE_IMPLEMENTATION_FINAL_CLOSURE.md` — تصحيح: حذف probe معلّق لا منفّذ
- `gradle.properties` — مهلات وإعادة محاولة لتنزيل الاعتماديات
- `tools/ci_annotate.py` — التقاط كتلة «What went wrong» كاملة
- `tools/tests/test_ci_helpers.py` — اختبارات الملتقط الجديد
