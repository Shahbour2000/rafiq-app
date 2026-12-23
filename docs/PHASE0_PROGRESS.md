# Phase 0 — سجل التقدم والاستمرار (تحديث 2026-12-22، الأساس 757499c)

> الخطة v0.3.10 لم تُعدَّل. التفويض: رسالة المالك 2026-12-15 («ابدأ Phase 0»).
> **حالة:** PASS (نُفِّذ وأُثبت) | FAIL | BLOCKED (يمنعه شرط خارجي) | NOT RUN (لم يُشغَّل) | WRITTEN (كُتب فقط). كُتب ≠ بُني ≠ اختُبر ≠ تُحقِّق.
> **قيود بيئتي:** لا شبكة إلى Gradle/Maven/Google، لا Android SDK، لا كتابة GitHub (الدفع مرفوض) ← CI هو المترجم والدليل؛ التسليم ZIP. (جلسة 2026-12-18: قراءة المستودع وسجلات Actions متاحة؛ تنزيل artifacts محظور؛ `google/fonts` خارج نطاق الجلسة.)

## حالة CI (نتائج حقيقية، مفصولة لكل تشغيل؛ لا يُعاد كتابة التاريخ)
| التشغيل | النتيجة |
| --- | --- |
| [49647333950](https://github.com/Shahbour2000/rafiq-app/actions/runs/49647333950) (17d7647) | **FAIL**: حلّ مكوّن `kotlin.jvm` فشل؛ لم تُشغَّل مهام المحاكي |
| [49781269153](https://github.com/Shahbour2000/rafiq-app/actions/runs/49781269153) (4045407) | repository checks **PASS** · build and unit tests **PASS** (+ APK) · API 26 **PASS** · API 34 **FAIL** (`:app:connectedDebugAndroidTest`، السبب **غير معروف**، `DECISIONS/0009`) |
| [49786279677](https://github.com/Shahbour2000/rafiq-app/actions/runs/49786279677) (0c085b2) | repository checks **PASS** · build and unit tests **PASS** · API 26 **PASS** · API 34 **FAIL** — الفشل الآن مُشخَّص جزئيًا: `awaitSystemLocale(en)` بقي `ar` بعد 10.5 ث (لا سباق زمني)؛ واجهة الإنجليزية على API 34 **غير معروفة** (التأكيد فشل قبل الوصول إليها). السبب المرجّح: تصميم الاختبار (تبديل بلا Activity حيّة؛ AppCompat يتجاهل الاستدعاء صامتًا على API 33+) — **غير مُتحقَّق**، `DECISIONS/0009` |
| [49790499545](https://github.com/Shahbour2000/rafiq-app/actions/runs/49790499545) (8677d4f، Update C) | repository checks **PASS** · build/unit/APK **PASS** · API 26 **FAIL** · API 34 **FAIL** — **تبديل اللغة نفسه نجح على الهدفين** (ar ثم en، وActivity جديدة بالإنجليزية) ثم فشل الاختبار بـ`NullPointerException: Cannot run onActivity since Activity has been destroyed already` (استخدام `ActivityScenario` الأول بعد إطلاق الثاني وإغلاقه)؛ عيب في الاختبار لا في التطبيق (`DECISIONS/0009` تحديث d) |
| [50296528089](https://github.com/Shahbour2000/rafiq-app/actions/runs/50296528089) ([b505556](https://github.com/Shahbour2000/rafiq-app/commit/b5055561a8cc1616507e3351559415f1e5bf4331)، Update D) | repository checks **PASS** · build and unit tests **PASS** · language switch on API 26 **PASS** · language switch on API 34 **PASS**. على المهمتين: `1 test(s) executed, 0 failed, 0 skipped` — `LanguageSwitchInstrumentedTest#switchesToArabicWithRightToLeftLayoutAndBackToEnglish` (JUnit: `TEST-test(AVD) - 8.0.0.xml` و`TEST-test(AVD) - 14.xml`، أي Android 8.0.0 وAndroid 14؛ هدف `google_apis` وarch `x86_64`). قُرئ من سجلات المهام عبر `gh run view --log` بتاريخ 2026-12-18. artifacts `emulator-diagnostics-api-26/34` موجودة وغير منتهية **لكنها لم تُنزَّل في هذه الجلسة** (المضيف محظور) فلم تُقرأ سطور logcat `RafiqLangTest` ولا هويات الـActivity. |
| [50327002822](https://github.com/Shahbour2000/rafiq-app/actions/runs/50327002822) (07bde59، دمج PR #1 و#2 من جلسة مراجعة أخرى) | **PASS** على المهام الخمس: repository checks · build and unit tests (يشمل lint الآن) · language switch على API 26 وAPI 34 وAPI 35. Gradle 9.9.4. قُرئت حالات المهام عبر `gh run view` بتاريخ 2026-12-18 مساءً؛ **لم أفحص سجلات الاختبارات التفصيلية لهذا التشغيل** (فحصتها للتشغيل 50296528089 فقط). |
| [50383112683](https://github.com/Shahbour2000/rafiq-app/actions/runs/50383112683) (28dc936، تسليم اختبارات اللغة بعد الدمج اليدوي) | **FAIL — startup failure: صفر وظائف، لا سجلات.** السبب الجذري: `ci.yml` يحوي علامات تعارض دمج (`<<<<<<< HEAD` … `>>>>>>> dcc78bd`) في السطور 204–207، فرفضه GitHub. **لم يُترجَم ولم يُشغَّل أي اختبار جديد.** ليس فشل اختبار ولا اعتماديات. أُصلح في تسليم 2026-12-19 (ز) (لم يُشغَّل CI عليه بعد). |
| [50484078343](https://github.com/Shahbour2000/rafiq-app/actions/runs/50484078343) (4343dbf، main، يحوي إصلاح ci.yml واختبارات اللغة) | **PASS على المهام الخمس** (repository checks، build and unit tests + lint، API 26/34/35). كل مهمة محاكٍ نفّذت **اختبارين، 0 فشل، 0 تخطٍّ**: `LanguageSwitchInstrumentedTest` و`LanguageSelectionUiTest` (أول ترجمة وتشغيل لهذا الأخير). وخطوة الاستمرار (قتل العملية بـ`force-stop`): المرحلة 1 PASS والمرحلة 2 PASS على API 26 وAPI 34 وAPI 35 (علامة logcat و`OK (1 test)` لكل مرحلة). تحذير ترجمة غير مانع: `createAndroidComposeRule` المهجور (v2 متاح). تشغيل واحد فقط |

| [51139198306](https://github.com/Shahbour2000/rafiq-app/actions/runs/51139198306) (e57b08e، الفرع `phase0-deps`) | **PASS على المهام الخمس** مع `strict` فعّالًا: repository checks · build and unit tests (بوابة المكوّنات + assembleDebug + unit tests + lint) · language switch على API 26 و34 و35. هذه هي حالة القبول الموجبة. |
| [51142733799](https://github.com/Shahbour2000/rafiq-app/actions/runs/51142733799) (1ab0bca، فرع مؤقت من e57b08e بمكوّن واحد محذوف: `org.jetbrains.kotlin:kotlin-stdlib:2.5.0`) | **FAIL مقصود** في المحاولة الثانية: `Dependency verification failed for configuration ':core:data:androidApis'` و`:core:designsystem:androidApis` و`:core:domain:detachedConfiguration1`، مع `kotlin-stdlib-2.5.0.jar` و`.module`، وrepository checks **PASS** في التشغيل نفسه. هذه هي حالة القبول السالبة؛ الفرع حُذف بعدها. المحاولة الأولى فشلت بسبب عطل مؤقت في حلّ plugin `kotlin.plugin.compose` لا علاقة له بالتحقق. |
| [51153757552](https://github.com/Shahbour2000/rafiq-app/actions/runs/51153757552) (757499c، `main` بعد دمج PR #5) | repository checks **PASS** · build and unit tests **PASS** · مهام المحاكي الثلاث كانت قيد التشغيل وقت كتابة هذا السطر. |
Update D (وصول للـActivity عبر `ActivityLifecycleMonitorRegistry` على الخيط الرئيسي، وscenario واحد مع `recreate()`) **شُغِّل وأثبت** النتيجة أعلاه. الدليل لا يتعدى ما اختبره الاختبار (انظر الصف 4 والمعايير والقسم «تدقيق Update D» في `DECISIONS/0009`).

## نطاق Phase 0 (الخطة 28 و30.4)
| # | البند | الحالة | الدليل / الملاحظة |
| --- | --- | --- | --- |
| 0 | التحقق من probe وإزالته | التحقق PASS (run 49520140476، مستوى المهمة/الخطوة)؛ **الإزالة نُفِّذت (الصفوف 1–22 من `DELETION_LIST.md`)** في فرع `phase0/closure` فوق 524d41b؛ تُعدّ منجزة على `main` فقط بعد دمجها وخضرة CI | `DELETION_LIST.md`؛ بعد الحذف: `check_workflows` على 3 ملفات 0 مشكلة، و53 اختبارًا OK |
| 1 | المستودع والمدخلات والقرارات و`README.md` | WRITTEN | 0004–0008 |
| 2 | هيكل Gradle والوحدات وكتالوج الإصدارات | `check_modules` PASS؛ البناء وunit tests **PASS** في run 49781269153 | |
| 3 | CI | **PASS** على HEAD b505556 (run 50296528089: أربع مهام خضراء)؛ تشخيصات المحاكي وartifacts دائمة. «التحقق من الاعتماديات» جزء من الخطوة 3 و**أُنجز** (صف `deps-verification` أدناه) | تشغيل واحد أخضر؛ لا تاريخ استقرار بعد |
| 4 | الترجمة وتبديل اللغة | `check_strings` PASS؛ الاختبار الآلي **PASS على API 26 (Android 8.0.0) وAPI 34 (Android 14)** في run 50296528089: لغة النظام ← ar (RTL، «رفيق») ← en (LTR، «Rafiq») ← Activity جديدة بعد `recreate()` بالإنجليزية ← ar. **غير مغطّى آليًا على main الحالي:** النقر على خيارات `ShellScreen`، البقاء بعد قتل العملية (S5/S6)، تغيّر لغة الجهاز (S7). **الأوليان مغطّاتان الآن آليًا:** `LanguageSelectionUiTest` (نقر خيارات `ShellScreen`) و`LanguagePersistenceInstrumentedTest` (البقاء بعد قتل العملية) **PASS على API 26 وAPI 34 وAPI 35** في run [50484078343](https://github.com/Shahbour2000/rafiq-app/actions/runs/50484078343) (4343dbf). تغيّر لغة الجهاز (S7) غير مغطّى آليًا. لا دليل بعد على جهاز فعلي | S5 اليدوي على Honor X7b (Android 14) NOT RUN |
| 5 | رموز التصميم والسمة | WRITTEN؛ `check_contrast` PASS | secondary المؤقت #826633 (4.91) |
| 6 | شاشة عيّنة الخطوط (B3) | **WRITTEN بالخطوط المضمَّنة** (أميري وSource Serif 4، وIBM Plex Sans Arabic للعناوين الصغيرة)، والأرقام تتبع لغة التطبيق، ومعها اختبار يلتقط صور الشاشة في CI. **لم يُبنَ ولم يُشغَّل بعد** | `DECISIONS/0010`، `FONT_SPECIMEN.md`؛ التوقيع النهائي للمالك على هاتفه |
| 7 | نماذج Today/Tasbeeh/Library/Settings (RTL/LTR) | **WRITTEN، بانتظار موافقة المالك (A-0.3)** | `docs/mockups/out/*.png` (8 صور) و`generate.py` |
| 8 | العقود: مخطط المحتوى، AiProvider/Mock، digest/answer وحدود الحجم، الحرّاس و`digest_id`، عقد الخلفية وSupabase (وثائق فقط)، MN-11، B22 | WRITTEN + `check_contracts` PASS محليًا (انظر الأسفل) | `content/schema/`، `shared/contracts/`، `backend/`، `DECISIONS/0007` |
| 9 | التوقيع | BLOCKED (المالك) | خارج المستودع |
| 10 | خطوط الأساس على أجهزة | BLOCKED (المالك) | إجراء في الدليل |
| — | بيانات التحقق من الاعتماديات | **PASS** — وُلِّدت من تشغيل حقيقي ثم دُمجت | workflow `deps-verification` run [51119299093](https://github.com/Shahbour2000/rafiq-app/actions/runs/51119299093) أنتج artifact `gradle-verification-metadata` (17571224741)؛ بصمة الـZIP `cbf692ed…83e1b` تطابق digest GitHub. الملف: 416 مكوّنًا و676 أداة و676 sha256، وصفر `trusted-artifacts`/`trusted-key`/`ignored-keys`، و676/676 مطابقة لـsha256 المنشور في المستودع المصدر. أُضيفت أربع أدوات لاحقًا لأن CI طلبها بالاسم (guava-parent-33.4.0-jre.pom، junit-bom-5.10.2.module، junit-bom-5.11.0-M2.module، kotlinx-coroutines-bom-1.8.0.pom) ثم groovy-bom-4.0.29.pom وkotlinx-coroutines-bom-1.6.4.pom ثم junit-bom-5.13.3.pom، وكل sha256 مأخوذ من repo.maven.apache.org ومطابق لملف `.sha256` المنشور. النتيجة النهائية: 419 مكوّنًا و683 أداة، بلا تكرار. `gradle.properties` يحمل `org.gradle.dependency.verification=strict` |

## معايير القبول (28)
| المعيار | الحالة |
| --- | --- |
| T-0.1 CI runs | **PASS**: تشغيل أخضر كامل (خمس مهام) على 4343dbf (main) — run [50484078343](https://github.com/Shahbour2000/rafiq-app/actions/runs/50484078343)، وسابقًا على b505556 (run 50296528089). ملاحظة: تشغيل واحد لكل SHA؛ لا قياس لاستقرار الاختبارات عبر تشغيلات متكررة |
| T-0.2 string check works | **PASS** في CI (repository checks، run 49781269153) |
| T-0.3 signing backup verified | NOT MET (المالك) |
| A-0.1 baselines | NOT MET (المالك) |
| A-0.2 language switch Android 8 and 13+ | **جزئي — NOT MET**: الجزء الآلي (التبديل ar/en/ar + RTL/LTR + Activity جديدة + النقر عبر واجهة ShellScreen + البقاء بعد قتل العملية) **PASS** على API 26 وAPI 34 وAPI 35 في run [50484078343](https://github.com/Shahbour2000/rafiq-app/actions/runs/50484078343). ينقص: مصفوفة S1–S7 اليدوية على Honor X7b (Android 14) **وعلى** Android 8 (محاكٍ) بما فيها S5 (البقاء بعد قتل العملية) وS6؛ كلها NOT RUN. محاكي CI ليس جهازًا فعليًا |
| A-0.3 mockups approved | NOT MET (الصور جاهزة للمراجعة) |
**Phase 0 غير مكتمل.**

## ما نُفِّذ فعليًا في بيئتي (أوامر حقيقية)
- `python3 -m unittest discover -s tools/tests` = **50 اختبارًا OK**.
- `check_strings`, `check_modules`, `check_manifest`, `check_workflows`, `check_contrast`, `check_contracts` = 0 مشكلة.
- `check_contracts`: المخططات الخمسة صالحة (Draft 2020-12)؛ 5 fixtures صالحة تنجح و20 غير صالحة تفشل كل منها لسببها المقصود؛ مثيل «أسوأ حالة» مولَّد لكل نوع يطابق المخطط ويصل إلى 95–100% من الحد المشتق.
- لم يُنفَّذ أي بناء Gradle/Kotlin ولا اختبار جهاز في بيئتي (لا Android SDK). نتائج Gradle والمحاكي أعلاه مقروءة من سجلات CI لا مُنفَّذة هنا.
- أُعيد تشغيل الفحوص المحلية في جلسة 2026-12-18 على لقطة مطابقة لـb505556: `unittest` = 50 OK؛ `check_strings`, `check_modules`, `check_manifest`, `check_workflows` (4 ملفات), `check_contrast`, `check_contracts .` = 0 مشكلة؛ فحص أسرار بالأنماط على الملفات المتتبَّعة = لا نتائج.

## تعديل ترتيب التنفيذ (موثَّق)
أُضيفت **بوابة حلّ المكوّنات** قبل البناء (تشخيص + `gradle help`)، وقُدِّمت العقود والنماذج على تضمين الخطوط/تحقق الاعتماديات لأن الأخيرين يتطلبان شبكة وبناءً أخضر. السبب: فشل CI لا يمنع العمل الذي لا يحتاج Gradle.

## المهمة التالية (محدَّثة 2026-12-22، الأساس 757499c — التحقق من الاعتماديات مدموج)
1. البند 6 (شاشة عيّنة الخطوط B3): تشغيل `fonts-fetch` عند commit مثبَّت للتحقق من الرخص وsha256، ثم بناء العيّنة بالخطوط المضمَّنة وقياسها على الهاتف. **قرار B3 (اقتران الخطوط ونمط الأرقام العربية) للمالك** ولا يُحسم هنا؛ التوصية في الخطة: IBM Plex Sans Arabic وIBM Plex Sans مع خط نسخ، وأرقام غربية مع مفتاح تبديل.
2. تصحيح مدخل `CLAUDE_CHANGELOG.md` الذي يقول إن ملف التحقق غير موجود وغير مفعّل؛ الملف موجود ومفعّل الآن.
3. البنود التي تنتظر المالك كما هي: التوقيع (9)، خطوط الأساس على أجهزة (10)، A-0.3، ومصفوفة S1–S7.
**Phase 0 غير مكتمل.**

## إغلاق Phase 0 (2026-12-23)

أغلق المالك Phase 0 في 2026-12-23 بجوابه: «أسقط شرط البناء (build gate)، وكل ما هو عربي بأميري»، مع توقيعه على العيّنة من هاتفه.

- **B3 موقَّع.** القرار النهائي: أميري لكل العربية (المتن والعناوين والأذكار والعناوين الصغيرة) وSource Serif 4 للاتينية، والأرقام تتبع لغة التطبيق. السجل: `DECISIONS/0010`.
- **لا بوابة بناء على B3.** لا خاصية Gradle تُشترط ولا بناء يفشل عند غياب القرار؛ القرار يحمله `DECISIONS/0010` و`Fonts.kt`.
- **حُذف ما لم يبقَ له مرجع:** `plex_sans_variable.ttf` (IBM Plex Sans اللاتيني) وصفّه في `FONT_LICENSES.md` وملف ترخيصه `ibm-plex-sans-OFL.txt`؛ و`RafiqFonts.labelArabic`؛ ونصّ `specimen_face_plex` في اللغتين.
- **بقي في مكانه بقرار منفصل:** ملفّا IBM Plex Sans Arabic وترخيصهما، غير مستخدمين الآن.
- **لا يُدَّعى هنا:** بنود المالك (نسخة احتياطية لمفتاح التوقيع، خطوط الأساس على أجهزة، اعتماد النماذج A-0.3، مصفوفة S1-S7 اليدوية) لا دليل لها في المستودع، وهي على المالك.

البنود التي تنتظر المالك قبل Phase 1: B1 وB2 وB18 وB24 (المراجعون ومصدر الترجمة وصرامة المراجعة والتراخيص).
