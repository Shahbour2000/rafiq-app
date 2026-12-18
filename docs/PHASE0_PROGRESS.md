# Phase 0 — سجل التقدم والاستمرار (تحديث 2026-12-16)

> الخطة v0.3.10 لم تُعدَّل. التفويض: رسالة المالك 2026-12-15 («ابدأ Phase 0»).
> **حالة:** PASS (نُفِّذ وأُثبت) | FAIL | BLOCKED (يمنعه شرط خارجي) | NOT RUN (لم يُشغَّل) | WRITTEN (كُتب فقط). كُتب ≠ بُني ≠ اختُبر ≠ تُحقِّق.
> **قيود بيئتي:** لا شبكة إلى Gradle/Maven/Google، لا Android SDK، لا كتابة GitHub (403) ← CI هو المترجم والدليل؛ التسليم ZIP.

## حالة CI (نتائج حقيقية، مفصولة لكل تشغيل؛ لا يُعاد كتابة التاريخ)
| التشغيل | النتيجة |
| --- | --- |
| [49647333950](https://github.com/Shahbour2000/rafiq-app/actions/runs/49647333950) (17d7647) | **FAIL**: حلّ مكوّن `kotlin.jvm` فشل؛ لم تُشغَّل مهام المحاكي |
| [49781269153](https://github.com/Shahbour2000/rafiq-app/actions/runs/49781269153) (4045407) | repository checks **PASS** · build and unit tests **PASS** (+ APK) · API 26 **PASS** · API 34 **FAIL** (`:app:connectedDebugAndroidTest`، السبب **غير معروف**، `DECISIONS/0009`) |
| [49786279677](https://github.com/Shahbour2000/rafiq-app/actions/runs/49786279677) (0c085b2) | repository checks **PASS** · build and unit tests **PASS** · API 26 **PASS** · API 34 **FAIL** — الفشل الآن مُشخَّص جزئيًا: `awaitSystemLocale(en)` بقي `ar` بعد 10.5 ث (لا سباق زمني)؛ واجهة الإنجليزية على API 34 **غير معروفة** (التأكيد فشل قبل الوصول إليها). السبب المرجّح: تصميم الاختبار (تبديل بلا Activity حيّة؛ AppCompat يتجاهل الاستدعاء صامتًا على API 33+) — **غير مُتحقَّق**، `DECISIONS/0009` |
| [49790499545](https://github.com/Shahbour2000/rafiq-app/actions/runs/49790499545) (8677d4f، Update C) | repository checks **PASS** · build/unit/APK **PASS** · API 26 **FAIL** · API 34 **FAIL** — **تبديل اللغة نفسه نجح على الهدفين** (ar ثم en، وActivity جديدة بالإنجليزية) ثم فشل الاختبار بـ`NullPointerException: Cannot run onActivity since Activity has been destroyed already` (استخدام `ActivityScenario` الأول بعد إطلاق الثاني وإغلاقه)؛ عيب في الاختبار لا في التطبيق (`DECISIONS/0009` تحديث d) |
هذا التسليم (Update D: وصول للـActivity عبر ActivityLifecycleMonitorRegistry على الخيط الرئيسي، وscenario واحد مع `recreate()`) **لم يُشغَّل بعد** ولم يُترجَم. نتيجته تُسجَّل هنا كصف جديد.

## نطاق Phase 0 (الخطة 28 و30.4)
| # | البند | الحالة | الدليل / الملاحظة |
| --- | --- | --- | --- |
| 0 | التحقق من probe وإزالته | التحقق PASS (run 49520140476، مستوى المهمة/الخطوة)؛ **الإزالة معلّقة: حذف يدوي** | `DELETION_LIST.md`؛ الملفات ما زالت على GitHub |
| 1 | المستودع والمدخلات والقرارات و`README.md` | WRITTEN | 0004–0008 |
| 2 | هيكل Gradle والوحدات وكتالوج الإصدارات | `check_modules` PASS؛ البناء وunit tests **PASS** في run 49781269153 | |
| 3 | CI | يعمل: checks وbuild PASS؛ أُضيفت تشخيصات المحاكي ورفع artifacts دائمًا | |
| 4 | الترجمة وتبديل اللغة | WRITTEN؛ `check_strings` PASS؛ اختبار الجهاز: API 26 **PASS**، API 34 **FAIL** في run 49786279677؛ Update C أثبت نجاح التبديل؛ Update D يصلح فشل دورة حياة الاختبار ولم يُشغَّل | |
| 5 | رموز التصميم والسمة | WRITTEN؛ `check_contrast` PASS | secondary المؤقت #826633 (4.91) |
| 6 | شاشة عيّنة الخطوط (B3) | WRITTEN بخطوط النظام؛ التضمين **BLOCKED** بتأكيد الرخص: أُضيف workflow يدوي `fonts-fetch` (تنزيل من google/fonts عند commit مثبّت + SHA-256 + نص OFL) لم يُشغَّل بعد | المالك يحكم على الهاتف |
| 7 | نماذج Today/Tasbeeh/Library/Settings (RTL/LTR) | **WRITTEN، بانتظار موافقة المالك (A-0.3)** | `docs/mockups/out/*.png` (8 صور) و`generate.py` |
| 8 | العقود: مخطط المحتوى، AiProvider/Mock، digest/answer وحدود الحجم، الحرّاس و`digest_id`، عقد الخلفية وSupabase (وثائق فقط)، MN-11، B22 | WRITTEN + `check_contracts` PASS محليًا (انظر الأسفل) | `content/schema/`، `shared/contracts/`، `backend/`، `DECISIONS/0007` |
| 9 | التوقيع | BLOCKED (المالك) | خارج المستودع |
| 10 | خطوط الأساس على أجهزة | BLOCKED (المالك) | إجراء في الدليل |
| — | بيانات التحقق من الاعتماديات | BLOCKED في بيئتي (لا شبكة)؛ أُضيف workflow يدوي `deps-verification` يولّد الملف من التنزيل الفعلي ويرفعه artifact؛ لم يُشغَّل بعد | لا sha256 مُختلَقة |

## معايير القبول (28)
| المعيار | الحالة |
| --- | --- |
| T-0.1 CI runs | **جزئي**: checks وbuild PASS في run 49781269153؛ يكتمل بتشغيل أخضر كامل (يشمل API 34) |
| T-0.2 string check works | **PASS** في CI (repository checks، run 49781269153) |
| T-0.3 signing backup verified | NOT MET (المالك) |
| A-0.1 baselines | NOT MET (المالك) |
| A-0.2 language switch Android 8 and 13+ | API 26 **PASS** (CI)؛ API 26/34 **FAIL** في run 49790499545 بسبب Activity مدمّرة في الاختبار (التبديل نفسه يعمل)؛ الإصلاح لم يُتحقَّق؛ S5 يدوي على الهاتف NOT RUN |
| A-0.3 mockups approved | NOT MET (الصور جاهزة للمراجعة) |
**Phase 0 غير مكتمل.**

## ما نُفِّذ فعليًا في بيئتي (أوامر حقيقية)
- `python3 -m unittest discover -s tools/tests` = **50 اختبارًا OK**.
- `check_strings`, `check_modules`, `check_manifest`, `check_workflows`, `check_contrast`, `check_contracts` = 0 مشكلة.
- `check_contracts`: المخططات الخمسة صالحة (Draft 2020-12)؛ 5 fixtures صالحة تنجح و20 غير صالحة تفشل كل منها لسببها المقصود؛ مثيل «أسوأ حالة» مولَّد لكل نوع يطابق المخطط ويصل إلى 95–100% من الحد المشتق.
- لم يُنفَّذ أي بناء Gradle/Kotlin ولا اختبار جهاز في بيئتي؛ تعديلات Kotlin في هذا التسليم (رسائل التأكيد وانتظار LocaleManager في الاختبار) **لم تُترجَم بعد**.

## تعديل ترتيب التنفيذ (موثَّق)
أُضيفت **بوابة حلّ المكوّنات** قبل البناء (تشخيص + `gradle help`)، وقُدِّمت العقود والنماذج على تضمين الخطوط/تحقق الاعتماديات لأن الأخيرين يتطلبان شبكة وبناءً أخضر. السبب: فشل CI لا يمنع العمل الذي لا يحتاج Gradle.

## المهمة التالية
1. المالك: يحذف ملفات probe (`DELETION_LIST.md`)، يطبّق ZIP، يدفع؛ أقرأ run الجديد (annotations + artifacts) وأحسم سبب API 34 في `0009`.
2. تشغيل `fonts-fetch` ثم `deps-verification` يدويًا من تبويب Actions؛ مراجعة الرخص ثم تضمين الخطوط وإضافة `verification-metadata.xml`.
3. المالك: النماذج (A-0.3)، التوقيع (T-0.3)، خطوط الأساس (A-0.1)، S5 على Honor X7b.
**Phase 0 غير مكتمل.**
