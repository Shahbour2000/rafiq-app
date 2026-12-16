# الإغلاق النهائي قبل التنفيذ (Pre-Implementation Final Closure)

> **التاريخ:** 2026-12-15 · **الخطة الحاكمة:** v0.3.10 (لم تُعدَّل؛ blob `9067199db44925d0734d28187ddbff6dc78842c4`) · **القرارات:** `DECISIONS/0005` (+R17). هذا الملف يحلّ محل `docs/VERIFICATION_REPORT.md` (حُذف).

## تحديث 2026-12-15 (بعد التشغيل الأول لـprobe): الحالة بإيجاز
| الحالة | البند |
| --- | --- |
| **مُتحقَّق فعليًا** | التشغيل الأول لـ`toolchain-probe` (run [49517688711](https://github.com/Shahbour2000/rafiq-app/actions/runs/49517688711)، نقلًا عن سجل رأيته أنت): وصل Gradle إلى `:app:checkDebugAarMetadata` وفشل هناك بـ11 مخالفة؛ أي أن JDK 17 وGradle 9.6.0 وAGP 9.4.1 وإضافة Kotlin/Compose حُمِّلت وهُيِّئت وتجاوزت مرحلة التكوين. مهمة `emulator-api26` تخطّاها GitHub لفشل `build` |
| **مُتحقَّق (مستوى المهمة والخطوة، القسم 12)** | بعد الإصلاح (compileSdk 37.1): run 2 نجح بمهمتيه `build` و`emulator-api26`. نص السجلات لم يُقرأ |
| **محجوب** | لا شيء متعلق بـprobe |

## الخلاصة التنفيذية (قبل التشغيل الأول؛ حُدِّثت أعلاه)
**سؤال:** هل أصبح المشروع جاهزًا لبدء Phase 0 دون وجود مشكلات سابقة كان من الممكن حلها قبلها؟

**الجواب: ليس بلا قيد.** كل ما يمكن حلّه توثيقيًا وفحصه محليًا أُغلق وفُحص. لكن بقي بند واحد **قابل للحل قبل Phase 0 ولا أستطيع حلّه من بيئتي**: *تجربة بناء فعلية للسلسلة (JDK 17 + Gradle 9.6.0 + AGP 9.4.1 + Kotlin 2.5.0 + BOM 2026.12.00 + minSdk 26)* وتشغيل APK على API 26. السبب: شبكة بيئتي ترفض مضيفات Gradle/Maven/Google (403)، ولا Android SDK، ولا صلاحية كتابة على GitHub. جهّزتُ مشروع فحص ووركفلو (`toolchain-probe`) يُنتج الدليل بإجراء مالك واحد: `git push origin HEAD:refs/heads/probe/toolchain` ثم إرسال ✅/❌ لمهمتي `build` و`emulator-api26` (انظر QUICK_START). لا شيء من ذلك يمنع **البدء** بحسب شرط الدخول (0005 R1)، لكنه يقلّل مخاطر أول Sync في Phase 0، ولذلك لا أقول «نعم» مطلقة. Phase 0 لم يبدأ.

## 1. حالة المستودع
GitHub `Shahbour2000/rafiq-app`، `main` عند `b3d9994a952d05521845e581ec2b89097309e5b3` («Rafiq closure 2026 12 14»، 2026-12-15T09:44:57Z). فُحص: بصمات blob للملفات العشرة تطابق حزمتي السابقة؛ لا `.github` ولا `.gitignore` ولا كود؛ فرع وحيد `main` غير محمي. **كتابة GitHub من بيئتي مرفوضة (403 على `create_branch`)**، لذلك التسليم ZIP.

## 2. المشكلات التي وُجدت وأُصلحت
| المشكلة | الإصلاح | الملف |
| --- | --- | --- |
| تناقض CI: الوثائق تقول إن الدفع يشغّل CI ولا workflow موجود | فُحصت الحالة؛ حُذف شرط انتظار CI لتسليمات الوثائق؛ وُثّق متى يصبح CI فعّالًا (Phase 0 مع `ci.yml`) | `docs/EXECUTION_GUIDE.md` (5-أ خطوة 9/10)، `docs/QUICK_START.md`، `docs/CHANGES.md`، `DECISIONS/0005` (R17) |
| ثغرة الخطّاف: ملف PKCS12 بامتداد مغيّر كان يمرّ | كشف بصمة PKCS12 (OID في أول 512 بايت) و`-----BEGIN` | `docs/EXECUTION_GUIDE.md` (9-هـ: الخطّاف وسكربت PowerShell) |
| Studio↔AGP «لم يُتحقق» | تحقق رسمي: Rabbit 3/2 تدعم AGP حتى 9.5؛ Rabbit 1/Quail 4 حتى 9.4 | `docs/EXECUTION_GUIDE.md` (4-ج خطوة 3)، `DECISIONS/0005` R3 |
| «هل Kotlin مدمج في AGP 9» افتراض | تحقق رسمي: لا يُطبَّق `kotlin-android`؛ يبقى مكوّن Compose | `DECISIONS/0005` R3، `tools/toolchain-probe/build.gradle.kts` |
| تعليمة حذف قديمة في 5-أ عن ملف جذر حُذف بالفعل | استُبدلت بقاعدة عامة تشير إلى قسم DELETED | `docs/EXECUTION_GUIDE.md` |
| `ubuntu-latest` غير ثابت | `ubuntu-24.04` | `DECISIONS/0005` |
| تقرير مكرر `VERIFICATION_REPORT.md` | دُمج هنا وحُذف | `docs/CHANGES.md` |
| خطأ مني: hash مُتذكَّر لـ`upload-artifact` غير صحيح | استُبدل بـ`cf430e03…` (v7.0.2) المأخوذ من وسوم GitHub | `.github/workflows/toolchain-probe.yml` |

## 3. الاختبارات التي نُفِّذت فعلًا (بيئتي: لينكس، Git 2.43، JDK 21، Python 3.13)
| الاختبار | الأمر/الطريقة | النتيجة |
| --- | --- | --- |
| خطّاف pre-commit، 10 حالات | مستودع تجريبي، `git commit` لكل حالة | نظيف و`.env.example` وPNG وZIP: PASSED (4). PKCS12 وJKS بامتدادات `.bin/.dat/.txt`، `storePassword=`، `gsk_…`، اسم `my.jks`: BLOCKED (6 من 6) |
| مفاتيح وهمية | `keytool -genkeypair -storetype PKCS12 … -dname CN=DummyTest`؛ `keytool -list` | يعمل؛ البصمة SHA-256 تظهر بصيغة `AA:BB:…` بدون `-v` |
| فحص أسرار على الملفات المسلَّمة | `grep -rIlE` بأنماط قوية | الإصابة الوحيدة: نص الأنماط نفسه في `EXECUTION_GUIDE.md` (مستثنى بالمسار) |
| فحص توقيع ثنائي | بايثون: `feedfeed`/OID PKCS12/`-----BEGIN` في أول 512 بايت لـ24 ملفًا | 0 إصابة |
| فحص شجرة commit `9bb8701` | `grep -rIlE` | لا إصابات؛ blobs الـcommit `b3d9994` مطابقة لحزمة سبق فحصها |
| تحليل YAML | `yaml.safe_load` على `toolchain-probe.yml` | نجح (مهمتان: `build`، `emulator-api26`) |
| تحليل XML | `xml.dom.minidom` على Manifest وstrings | نجح (3/3) |
| تحقق hash الإجراءات | وسوم GitHub عبر أداة القراءة | checkout v7.0.1، setup-java v6.3.0، setup-gradle v6.5.0، emulator-runner v2.38.0، upload-artifact v7.0.2 |
| سلامة الحزمة | `unzip -t` و`sha256sum -c` | موثَّقة في رسالة التسليم |

## 4. حالة السلسلة
| العنصر | الحالة |
| --- | --- |
| JDK 17 / Gradle 9.6.0 / Build-Tools 36.0.0 (حدّ AGP 9.4) | **مُتحقَّق من الصفحة الرسمية** (2026-12-14)؛ **غير مجرَّب فعليًا** |
| AGP 9.4.1 مع Studio Rabbit 3 | **مُتحقَّق رسميًا** (مصفوفة التوافق) |
| Kotlin 2.5.0 | مدى AGP الموثَّق حتى 9.4.1؛ مختار ومتوافق مع القيد؛ **غير مجرَّب** |
| Compose BOM 2026.12.00 | أحدث معروض؛ التطابق مع مكوّن Compose يُجرَّب في probe |
| minSdk 26 | لم أجد في الصفحات الرسمية التي قرأتها ما يفرض minSdk أعلى؛ مكتبات probe (appcompat 1.7.1، activity-compose 1.10.1، material3 من BOM) **لم أتحقق من minSdk الخاص بها** (تُثبت عند بناء probe) |
| الأدوات في بيئتي | Gradle 8.14.3 وJDK 21 فقط؛ بلا SDK؛ **لا يمكن تجربة السلسلة هنا** |

## 5. بيئة Android 8
الإجراء كامل في `EXECUTION_GUIDE` 11-و (WHPX + VT-x/EPT/Unrestricted Guest، مُحاكي 27.3.8+، صورة API 26، `emulator -accel-check`). **لم يُنفَّذ** لأنه يحتاج جهازك (Windows). بديل مُجهَّز: مهمة `emulator-api26` في probe (KVM على مشغّل GitHub بمعالجين) لم تُشغَّل بعد. لا يمنع البدء (0005 R2؛ الخطة 28 تُلزم A-0.2 عند القبول لا عند الدخول).

## 6. الأمان والأسرار والتوقيع
خطّاف وفحص أسرار وتوقيع ملفات: مُختبَرة (القسم 3). `.gitignore` و`.gitattributes`: محتواهما في الدليل ولم يُنشآ في الجذر لأن ذلك يتم مع المشروع في Phase 0. إعدادات GitHub (Secret scanning وpush protection): **لم تُفحص من بيئتي** (لا وصول لإعدادات المستودع)؛ الوثائق لا تعتمد عليها وحدها. التوقيع: معاملات PKCS12/RSA 2048 وإجراء T-0.3 موثَّقان؛ لم يُنشأ مفتاح إنتاج ولم يُطلب أي سر. لا أسرار في الملفات ولا في التاريخ الذي فحصته (commitان).

## 7. البنود الـ26
| # | المشكلة | الحسم | الحالة النهائية (2026-12-15) |
| --- | --- | --- | --- |
| 1 | فحص أسرار ضعيف (حالة أحرف، JWT، ثنائيات، المستودع عام) | تصحيح: أنماط موسَّعة `-i`، توقيع JKS/PEM داخليًا، خطّاف pre-commit، `.gitignore` كامل، إزالة استثناء `build`، push protection طبقة إضافية (0005 R8) | **مُغلق + اختُبر**: 10 حالات خطّاف (PKCS12/JKS بأسماء مغيّرة، كلمة مرور، `gsk_`) + فحص توقيع ملفات؛ أُصلحت ثغرة PKCS12 التي كشفها الاختبار |
| 2 | `git init`/`remote add` لمستودع موجود | تصحيح: `git clone` (0005 R5) | مُغلق توثيقيًا؛ أوامر Windows غير مجرَّبة (لا Windows عندي) |
| 3 | تناقض JAVA_HOME | تصحيح: ضبط للجلسة فقط على JBR بعد التحقق (قيد موثَّق: Gradle يستعمل JAVA_HOME ثم PATH) | مُغلق توثيقيًا؛ غير مجرَّب على Windows |
| 4 | لا إصدارات أدوات | قرار: جدول R3 (JDK 17، Gradle 9.6.0، AGP 9.4.1، Kotlin 2.5.0، Build-Tools 36.0.0، BOM 2026.12.00) | **جزئي**: توافق Studio↔AGP وقاعدة Kotlin المدمج مُتحقَّق منهما من صفحات رسمية؛ البناء الفعلي ينتظر تشغيل `toolchain-probe` (إجراء مالك واحد) |
| 5 | معاملات المفتاح وإجراء apksigner وصيغ البصمة | تصحيح: PKCS12/RSA2048/10000 يوم/alias/CN، إجراء T-0.3 لكل نسخة، تطبيع الصيغتين | مُغلق توثيقيًا؛ `keytool` مُختبَر (JDK 21، مفتاح وهمي)؛ `apksigner` وT-0.3 لا يمكنهما قبل Phase 0 (يحتاجان المفتاح وAPK) |
| 6 | شروط تبديل اللغة على API 26–32 | قيد مُتحقَّق من صفحة Android الرسمية: appcompat ≥ 1.6.0، AppCompatActivity، autoStoreLocales، generateLocaleConfig؛ مصفوفة S1–S7 (R11) | قيود مُتحقَّقة رسميًا + مضمَّنة في probe (يُترجم الإعداد)؛ سلوك الاستمرار S5/S6 يحتاج تطبيقًا وجهازًا (A-0.2) |
| 7 | Android 8: «and» مقابل «or» | قيد: 28 يحكم؛ بدء ≠ اعتماد؛ مسار محاكي WHPX مع `-accel-check` قبل أي تنزيل، بديل Actions (بموافقتك) أو هاتف مستعار (R2) | إجراء موثَّق؛ `emulator -accel-check` على جهازك فقط؛ بديل: مهمة `emulator-api26` في probe (لم تُشغَّل) |
| 8 | CI لا يرى فرع apply | تصحيح: دفع الفرع قبل الدمج (R5/R6) | **مُغلق**: فُحصت الحالة الفعلية (لا workflow في `main`)، صُحّحت كل التعليمات (0005 R17) |
| 9 | مصدر APK للتجربة غير محدد | قرار: debug محلي بالكابل للتكرار السريع، وCI هو المترجم الرسمي وartifact اختياري (R6) | مُغلق (قرار) |
| 10 | 0004 مقابل «ZIP أساسي» | تصحيح: 0004 يعلو؛ كتابة مباشرة إن أمكن وإلا ZIP | مُغلق (نصي) |
| 11 | MN-11/B22/حدود الحجم/B3 بلا خطوة | مؤجَّل مع إجراء: MN-11 (R4)، B22 قبل Phase 2 (R14)، حدود الحجم وB3 ضمن 11-د | مؤجَّل لـPhase 0 بإجراء محدد (يحتاج قراءة حية وقتها) |
| 12 | شرط الدخول بثلاث صيغ | تصحيح: «ابدأ Phase 0» بعد تقييم الجاهزية؛ المدخلات الخمسة مسجَّلة (R1) | مُغلق (نصي) |
| 13 | أداة فحص النصوص غير محددة | قرار: `tools/check_strings.py` بلا اعتماديات، T-0.2 بنقطتين (R10) | مؤجَّل: الأداة تُكتب في Phase 0 (تحتاج بنية المشروع)؛ T-0.2 يثبتها |
| 14 | قاعدة الوحدات وتبعيتها | قرار: وحدات `app, core:domain, core:data, core:designsystem, shared:contracts` و`tools` مجلد؛ قاعدة التبعية؛ `libs.versions.toml` للإصدارات (R9). غموض الخطة لا مخالفة | مُغلق كقرار؛ البناء يثبته Phase 0 |
| 15 | فجوات منطق الخطة 12 | مؤجَّل: يُحسم عند كتابة العقود كوثائق (Phase 0)، وقبل Phase 2 (R13) | مؤجَّل لكتابة العقود (R13) |
| 16 | تراخيص الخطوط | تصحيح: لا خط بلا ترخيص يُرفق | مُغلق (نصي) |
| 17 | هيكل الأمان | قرار: allowBackup=false + ملفا القواعد، cleartext معطّل، لا أذونات (R12) | مؤجَّل: يحتاج Manifest حقيقي (Phase 0) |
| 18 | عبارات «404/Private» | تصحيح: رؤوس «محدَّث» وصفوف تاريخية | مُغلق (نصي) |
| 19 | صياغات قديمة في الخطة المجمّدة | تصحيح مسجَّل في 0005 R14 دون تعديل الخطة | مُغلق (سجل 0005 R14؛ الخطة مجمّدة) |
| 20 | وسوم «تم التحقق» غير مسنودة | تصحيح: خُفِّضت وسوم MagicOS وadb وغيرها إلى افتراض (R16) في الدليل؛ **وسوم الخطة نفسها لم تُمسّ** | مُغلق في الدليل؛ وسوم الخطة المجمّدة لم تُمسّ |
| 21 | PowerShell: ترميز، بريد noreply، quotepath/longpaths، Copy-Item، `--tags`، `branch -d` | تصحيح: بريد noreply الرقمي، الإعدادات، `-LiteralPath`، `git push origin <tag>`، `branch -D` لاختبار T-0.2؛ ترميز logcat يبقى `Out-File -Encoding utf8` | مُغلق توثيقيًا؛ غير مجرَّب على PowerShell |
| 22 | مخاطر ZIP | تصحيح: MANIFEST.sha256، قائمة حذف، فروع ASCII، حالة الأحرف، Mark-of-the-Web، شجرة غير نظيفة | مُغلق: ZIP والمانيفست فُحصا هنا (`unzip -t` + `sha256sum -c`) |
| 23 | ثغرات قالب workflow | تصحيح: `persist-credentials: false`، `timeout-minutes`، `concurrency`، تحقق wrapper، retention | مُغلق: القالب طُبّق في `toolchain-probe.yml` (تحليل YAML نجح؛ التشغيل لم يحدث) |
| 24 | بنود Phase 6 المبكرة | مؤجَّل: Supabase/Groq بعد Phase 6، فحص مدة استعادة Supabase وثائقي فقط | مؤجَّل لـPhase 6 (قرار المالك) |
| 25 | تناقضات صغيرة (e7bd6a6، F-09/F-14، 0001) | تصحيح | مُغلق (نصي) |
| 26 | النسخ الاحتياطي Phase 4 | مؤجَّل لـPhase 4 | مؤجَّل لـPhase 4 |

## 8. ما لم يمكن التحقق منه
| البند | السبب | يمنع الجاهزية؟ |
| --- | --- | --- |
| Gradle Sync/Build/اختبارات بالسلسلة المختارة | شبكة بيئتي ترفض Gradle/Maven/Google؛ لا SDK | لا يمنع الدخول؛ **يُنصح بتشغيل probe قبل Phase 0** (إجراء مالك واحد) |
| تشغيل APK على API 26 | يحتاج محاكيًا (probe/جهازك) | لا |
| `emulator -accel-check`/WHPX | جهازك فقط | لا (A-0.2 عند القبول) |
| أوامر PowerShell/Windows (`icacls`، `Copy-Item`، `git config`) | لا Windows | لا؛ تُنفَّذ بإرشاد الدليل |
| `apksigner`، T-0.3 | يحتاجان مفتاح Phase 0 وAPK | لا (منطقيًا بعد الكود) |
| T-0.1 CI، T-0.2 فحص النصوص | يحتاجان `ci.yml` وأداة `check_strings.py` ضمن المشروع (Phase 0) | لا |
| S1–S7 وA-0.1/0.2/0.3 | تحتاج تطبيقًا وأجهزة وموافقتك | لا (قبول لا دخول) |
| إعدادات GitHub للمستودع | لا وصول | لا |
| سلوك GitHub Actions الفعلي | لا قراءة سجلات | لا |

## 9. الملفات
**جديدة:** `docs/PRE_IMPLEMENTATION_FINAL_CLOSURE.md`، `.github/workflows/toolchain-probe.yml`، `tools/toolchain-probe/` (11 ملفًا: `README.md`، `settings.gradle.kts`، `build.gradle.kts`، `gradle.properties`، `app/build.gradle.kts`، `app/src/main/AndroidManifest.xml`، `app/src/main/res/resources.properties`، `app/src/main/res/values/strings.xml`، `app/src/main/res/values-ar/strings.xml`، `app/src/main/java/probe/toolchain/ProbeActivity.kt`، `app/src/test/java/probe/toolchain/ProbeTest.kt`).
**معدّلة (6):** `docs/CHANGES.md`، `docs/EXECUTION_GUIDE.md`، `docs/QUICK_START.md`، `docs/DECISIONS/0005-pre-phase0-closure-resolutions.md`، `docs/FINAL_AUDIT_REPORT.md`، `docs/FINAL_CLOSURE_REPORT.md`.
**محذوفة:** `docs/VERIFICATION_REPORT.md`.
مشروع probe مؤقت عمدًا ويُحذف بعد نجاحه؛ ليس كود تطبيق Rafiq.

## 10. تأكيد
**Phase 0 لم يبدأ. لم يُكتب كود تطبيق Rafiq.** (`tools/toolchain-probe` مشروع تجريبي بنص Compose واحد «probe» وليس جزءًا من المنتج.) الخطة وقرارات 0001–0004 لم تُعدَّل؛ أُضيف R17 وصُحّح R3 في 0005.

## 11. فشل التشغيل الأول لـ`toolchain-probe`: التشخيص والإصلاح
**الفشل (نقلًا عن سجل Actions كما أبلغتَ؛ لم أستطع قراءة صفحة التشغيل: خدمة الجلب محدودة المعدل):** `:app:checkDebugAarMetadata` أبلغ 11 مخالفة: `material3-android:1.5.0` و`material3-ripple-android:1.5.0` تتطلبان compileSdk 37 فأحدث؛ وCompose Foundation/Animation/UI 1.13.1 وAndroidX Core 1.19.0 تتطلب 37 أو 37.1 فأحدث؛ والمشروع يُترجم على API 36.

**السبب الجذري:** كان `compileSdk = 36` في `tools/toolchain-probe/app/build.gradle.kts` (اخترته أنا دون أن أتحقق من متطلبات الإصدارات التي يحلّها BOM 2026.12.00). المكتبات الحالية مبنية على API 37/37.1، فالخطأ في إعداد probe لا في السلسلة ولا في المكتبات.

**لماذا ليس «37 فقط» ولا تعطيل الفحص:** السجل ذكر «37.1» لبعض المكتبات؛ `compileSdk = 37` قد لا يكفي. استعملتُ المستوى الفرعي الموثَّق رسميًا (صفحة إعداد SDK لـAndroid 16 QPR2: `compileSdk { version = release(36) { minorApiLevel = 1 } }` بدءًا من AGP 8.13) فصارت `release(37) { minorApiLevel = 1 }` = **37.1**، وهو يحقق شرط «37» وشرط «37.1» معًا. لم أستعمل `tools:overrideLibrary` ولا عطّلت أي فحص ولم أخفض إصدارات المكتبات ولم أرقِّ شيئًا آخر.

**التوافق الرسمي (قُرئ 2026-12-14/15):**
- AGP 9.4 وAGP 9.5: الحد الأقصى لمستوى API هو 37 (لا ذكر لمستويات فرعية في الصفحتين؛ 37.1 مستوى فرعي من API 37 **[استنتاج مني؛ لم تنص الصفحتان عليه]**)، Gradle 9.6.0، Build-Tools 36.0.0، JDK 17.
- مشغّل `ubuntu-24.04` (صفحة runner-images، نسخة مخزَّنة بتاريخ 2026-11-01، نسخة الصورة 20261026.354.1): منصات `android-37.0` و`android-37.1` وBuild-tools `36.0.0` مثبّتة. **لم أتأكد أن الصورة الحالية يوم تشغيلك هي نفسها**، لذلك أضفتُ خطوة تتحقق من وجود المنصة وتثبّتها بـ`sdkmanager` إن غابت وتكتب القائمة في ملخص التشغيل.
- التقرير الرسمي لـAndroidX Core: 1.19.x لا ينص على compileSdk، و1.20.0-rc01 (2026-12-02) ينقل Compose إلى 37.2 (غير مستعمل هنا؛ نبقى على المستقر 1.13.1).
- **لم أستطع تأكيد** جدول BOM 2026.12.00 ← إصدارات المكتبات (الصفحة طويلة ومقطوعة)؛ المعتمَد هو ما أبلغَ به سجل بناءك (UI 1.13.1، Material3 1.5.0، Core 1.19.0).

**التغييرات (ملفان تشغيليان + توثيق):**
1. `tools/toolchain-probe/app/build.gradle.kts`: `compileSdk` ← `release(37) { minorApiLevel = 1 }`؛ `minSdk = 26` و`targetSdk = 36` كما هما.
2. `.github/workflows/toolchain-probe.yml`: خطوة «Ensure Android SDK platform 37.1 and Build-Tools 36.0.0» في المهمتين (تتحقق وتثبّت إن غابت وتسجّل القائمة)؛ رفع تقارير Gradle عند الفشل (`probe-gradle-reports`). لم يتغير أي hash أو إصدار.

**حالة الإصلاح:** **أُصلح ولم يُتحقق.** لم يُدفع شيء من بيئتي (GitHub يرفض الكتابة 403) ولم يُشغَّل Actions بعد التعديل، فلا أعلن نجاح `build` أو الاختبارات أو APK أو API 26. معيار الإكمال الوحيد المقبول: ✅ لمهمتَي `build` و`emulator-api26` في تشغيل جديد على فرع `probe/**`. إن ظهر خطأ جديد فسجله يحدد التعديل التالي.

## 12. دليل نجاح `toolchain-probe` (التشغيل الثاني) وإزالة probe
**المصدر:** واجهة GitHub العامة (`api.github.com/repos/Shahbour2000/rafiq-app/actions/...`)، قُرئت بتاريخ 2026-12-15 قبل البدء بـPhase 0.

| العنصر | القيمة |
| --- | --- |
| التشغيل | [run 2، id `49520140476`](https://github.com/Shahbour2000/rafiq-app/actions/runs/49520140476) |
| الفرع / commit | `main` / `ba53511c9681fd1b523785f513a5e88f5023a1f5` («Rafiq probe fix 2026 12 15») |
| الحدث / الوقت | `workflow_dispatch` / أُنشئ 2026-12-15T10:35:25Z |
| نتيجة التشغيل | `completed` / `success` |
| التشغيل الأول (للمقارنة) | run 1 `49517688711` على `32eb4d7`: `failure` (compileSdk 36، القسم 11) |

**دليل على مستوى المهمة (Job-level):** `build` (id `152457170202`): `success`، من 10:35:29Z إلى 10:36:48Z، `ubuntu-24.04`. `emulator-api26` (id `152458023436`): `success`، من 10:36:52Z إلى 10:39:31Z، `ubuntu-24.04`. كلتاهما على head_sha أعلاه.

**دليل على مستوى الخطوة (Step-level، حالة كل خطوة من الواجهة):**
- `build`: checkout، setup-java، setup-gradle، «Ensure Android SDK platform 37.1 and Build-Tools 36.0.0»، «Record versions»، **«Assemble debug and run unit tests»**، «Resolved Kotlin and AGP versions»، رفع artifact الـAPK: كلها `success`؛ «Upload Gradle reports on failure»: `skipped` (كما ينبغي عند النجاح).
- `emulator-api26`: checkout، setup-java، setup-gradle، Enable KVM، التحقق من SDK، **«Build APK»**، **خطوة `android-emulator-runner`**: كلها `success`.

**ما يثبته هذا فعلًا:** السلسلة (JDK 17، Gradle 9.6.0، AGP 9.4.1، Kotlin 2.5.0 عبر مكوّن Compose، BOM 2026.12.00، compileSdk 37.1، minSdk 26) تُهيَّأ وتُترجم وتنجح اختبارها الوحدوي وتنتج APK debug على Linux؛ وخطوة المحاكي (API 26، `google_apis`، `x86_64`) انتهت بنجاح، وسكربتها (تحقق `ro.build.version.sdk` = 26، تثبيت APK، تشغيل النشاط، `pidof`) لا يمرّ إلا إذا نجح كل سطر فيه.
**ما لم أتحقق منه:** **لم أقرأ نص سجلات الخطوات** (تحتاج تسجيل دخول). لذلك لا أعرف الإصدارات المحلولة حرفيًا (Kotlin/compose/appcompat) ولا نص ناتج `pidof`، ولم أفحص قائمة الـartifacts (انقطع الحد قبلها). الاستنتاج عن «التثبيت والتشغيل نجحا» مبني على نجاح خطوة المحاكي لا على نص سجلها.

**الإزالة (تصحيح 2026-12-16): معلّقة — لم تُنفَّذ بعد.** `tools/toolchain-probe/` و`.github/workflows/toolchain-probe.yml` **ما زالا موجودين على `main`** (تحققتُ من GitHub عند `17d7647`)؛ ZIP لا يحذف ملفات، فالحذف يدوي ومفصّل في `DELETION_LIST.md`. لا يعتمد `ci.yml` ولا أي وثيقة على محتواهما. (كانت هذه الفقرة تقول إنه حُذف؛ كان ذلك غير دقيق.) الإعدادات المُتحقَّقة محفوظة بشكل دائم في `docs/DECISIONS/0005` (R18) وستُنقل إلى الكتالوج `gradle/libs.versions.toml` والمشروع الحقيقي.
