# CHANGES.md — سجل تسليمات Claude (تراكمي، الأحدث أولًا)

> يُرفق هذا الملف **بكل تسليم ZIP** (الطريقة الأساسية، القرار `0002`). يوضح بالمسار الكامل ما أُضيف وما عُدّل وما **يجب أن تحذفه أنت**، وكيف تطبّقه وتتحقق منه. القسم أ تعليمات ثابتة، والقسم ب سجل التسليمات. ⚠ **لم يُنفَّذ أي أمر PowerShell هنا بعد.**

## أ. تعليمات التطبيق والتحقق (ZIP)

التفاصيل الكاملة والتحذيرات في `docs/EXECUTION_GUIDE.md` القسم 5-أ. الخلاصة بالترتيب:

1. **افحص الحالة:** `git status` ثم `git branch --show-current` (يجب أن تكون نظيفة وعلى `main`). إن كان المستودع مرتبطًا: `git fetch` ثم `git status -sb` ثم `git pull --ff-only`.
2. **فرع التطبيق:** `git switch -c apply/<تاريخ-موضوع>`. إن كانت عندك تعديلات خاصة: فحص الأسرار (دليل 9-هـ) ثم `git add -A` و`git commit -m "snapshot before delivery"`.
3. **فُكّ الـZIP** في مجلد جديد فارغ خارج المشروع، وقارن قائمة ملفاته بقسمَي «جديدة» و«معدّلة» أدناه.
4. **تحقق من `*.MANIFEST.sha256` (يُسلَّم بجانب الـZIP) ثم انسخ** فوق جذر المشروع: `Get-ChildItem -LiteralPath $src -Force | Copy-Item -Destination "C:\Dev\rafiq-app" -Recurse -Force` (التفاصيل: دليل 5-أ خطوة 5).
5. **احذف الملفات المذكورة في «محذوفة»** بنفسك (ZIP لا يحذف):
```powershell
git rm "المسار\الكامل\من\الجذر\الملف"
```
   ⚠ لا تحذف أي ملف غير مذكور. إن قال `did not match any files` فهو غير متتبَّع: `Remove-Item -LiteralPath "المسار"`.
6. **تحقق:** `git status --short` ← `??` جديد، ` M` معدّل، `D` محذوف؛ **الأعداد = الأعداد في القسم ب ولا مسار غريب.** وإلا فتوقف وأرسل الناتج.
7. **فحص الأسرار (9-هـ)** ثم `git add -A` ثم `git diff --cached --name-only` ثم `git commit -m "Apply delivery <تاريخ> <موضوع>"`.
8. **ادفع الفرع:** `git push -u origin apply/<...>` (لا CI بعد؛ لا workflow في `main` قبل Phase 0، فالشرط فحصك المحلي)، **ثم جرّب.** إن نجح: `git switch main` ثم `git merge --ff-only apply/<...>` ثم `git branch -d apply/<...>` ثم `git push`.
9. إن فشل: لا تدمج. `git switch main` يعيدك لحالة سليمة.

> **المستودع موجود (استنسخه بـ`git clone`، دليل 9-أ).** لا تُنشئ مجلدًا يدويًا ولا `git init`.

---

## ب. سجل التسليمات

### التسليم 2027-01-02: المنبّه الدقيق (patch فوق رقعة الشخصيات على `a329fdc`)
- صلاحية `SCHEDULE_EXACT_ALARM` يمنحها المستخدم. بدونها يبقى التذكير غير دقيق، ويقول ذلك سطر في شاشة التذكيرات. القرار: `docs/DECISIONS/0069-exact-alarms.md`.
- نص واجهة جديد واحد: `reminders_may_be_late`. لا migration.
- **جديدة:** `ReminderNotice.kt`، `ReminderNoticeTest.kt`، `docs/DECISIONS/0069-exact-alarms.md`.
- **معدّلة:** `AndroidManifest.xml`، `ReminderScheduler.kt`، `RemindersScreen.kt`، `MainActivity.kt`، ملفا `strings.xml`، `ReminderSchedulerTest.kt`، `check_manifest.py`، `test_checks.py`، `check_strings_allowlist.txt`، `docs/DECISIONS/0007-sdk-targets-and-exact-alarm.md`، `docs/STATUS.md`، `docs/CHANGES.md`، `CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.

### التسليم 2027-01-02: workflow الشخصيات (patch على `a329fdc`)

- ثلاث شخصيات على emulator بعرض 320dp وAPI 34، يشغَّل بزرار في نهاية كل فيس، ولا يوقف أي دمج. القرار: `docs/DECISIONS/0068-design-personas.md`.
- **جديدة:** `.github/workflows/personas.yml`، `tools/personas.py`، `tools/tests/test_personas.py`، `docs/DECISIONS/0068-design-personas.md`.
- **معدّلة:** `docs/STATUS.md`، `docs/CHANGES.md`، `CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.

### التسليم 2027-01-02: تقليم البيانات بعد 90 يومًا (patch على `58ac2e7`)
- بعد 90 يومًا تُطوى سطور `notification_log` والجلسات المنتهية من `tasbeeh_session` في جدولي ملخصات، ثم تُحذف في العملية نفسها. يعمل مع كل استيقاظ للتذكيرات.
- `user.db` من الإصدار 6 إلى 7 (جدولان جديدان فقط). لا صلاحية ولا نص واجهة جديد.
- القرار: `docs/DECISIONS/0067-retention-folds-then-deletes.md`.
- **جديدة:** `Retention.kt`، `RetentionTest.kt`، `RetentionDao.kt`، `RoomRetention.kt`، `docs/DECISIONS/0067-retention-folds-then-deletes.md`.
- **معدّلة:** `UserSchema.kt`، `UserDatabase.kt`، `UserEntities.kt`، `UserMigrations.kt`، `ReminderStores.kt`، `RoomReminderLog.kt`، `ReminderScheduler.kt`، `ReminderSchedulerTest.kt`، `UserDatabaseMigrationInstrumentedTest.kt`، `docs/DATABASE.md`، `docs/STATUS.md`، `docs/CHANGES.md`، `CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.

### التسليم 2027-01-02: التذكيرات الأساسية تبقى P1 (patch على `16409a9`)
- قرار المالك: الأساسية P1، والذكية التي سيقترحها الذكاء الاصطناعي P2 وP3، وقاعدة التدرّج تقيس الذكية فقط. لا تغيير في السلوك ولا migration ولا صلاحية ولا نص.
- لا يوجد بعد مسار يسجّل تذكيرًا ذكيًا، فالمستوى لا يتحرك حتى يُبنى.
- **جديدة:** `docs/DECISIONS/0066-essential-reminders-stay-p1.md`.
- **معدّلة:** `Cadence.kt`، `Schedule.kt`، `CadenceTest.kt`، `CadenceRunTest.kt`، `docs/DECISIONS/0027-cadence-rule.md`، `docs/STATUS.md`، `docs/CHANGES.md`، `CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.

### التسليم 2027-01-02: رقم طلب أزرار الإشعار (patch على `0e0904e`)
- المراجعة: لا يوجد تلخبط بين `PendingIntent`؛ Android يميّزها بالـaction والـdata أيضًا. أضيف تعليق فقط، ولا تغيير في السلوك.
- **جديدة:** `docs/DECISIONS/0064-notification-actions-need-no-request-code.md`.
- **معدّلة:** `ReminderNotifications.kt`، `docs/STATUS.md`، `docs/CHANGES.md`، `CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.

### التسليم 2027-01-02: اختبارات الطبقة الموصولة بأندرويد (patch على `351d7da`)
- اختبارات على الـemulator لجدولة التذكيرات (بألارم وهمي)، وتوجيه `MainActivity`، وخدمة العداد العائم، ومربع الإعدادات السريعة، والسحب.
- التغيير الوحيد خارج الاختبارات: `ReminderScheduler` يأخذ المخازن والألارم ووقت التثبيت كمعاملات بقيمها السابقة. لا تغيير في السلوك، ولا migration ولا صلاحية ولا نص.
- القرار: `docs/DECISIONS/0063-tests-for-the-android-glue.md`.
- **جديدة:** `GlueTestSupport.kt`، `ReminderSchedulerTest.kt`، `MainActivityRoutingTest.kt`، `FloatingCounterServiceTest.kt`، `CounterTileServiceTest.kt`، `DragToMoveLayoutTest.kt`، `docs/DECISIONS/0063-tests-for-the-android-glue.md`.
- **معدّلة:** `ReminderScheduler.kt`، `docs/STATUS.md`، `docs/CHANGES.md`، `CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.

### التسليم 2027-01-02: تخزين مواقيت 30 يومًا (patch على `aabb459`)
- تُحسب المواقيت مرة وتُحفظ في `user.db` (ومعها الأيام الأربعة السابقة)، وتُعاد كتابتها في أول سؤال في يوم جديد أو عند تغيّر المكان أو الطريقة أو العصر أو المنطقة الزمنية، وتُمسح عند حفظ المكان أو إزالته. الحساب نفسه لم يتغير.
- **migration:** قاعدة `user.db` من 5 إلى 6 (جدول `prayer_times` فقط، بلا مساس بالبيانات)، ولها اختبار ترحيل. بلا صلاحية ولا نص واجهة جديد.
- القرار: `docs/DECISIONS/0062-prayer-times-kept-ahead.md`.
- **جديدة:** `PrayerCache.kt`، `PrayerTimesDao.kt`، `RoomPrayerTimesStore.kt`، `PrayerCacheTest.kt`، `docs/DECISIONS/0062-prayer-times-kept-ahead.md`.
- **معدّلة:** `PrayerTimetable.kt`، `PrayerSetup.kt`، `UserSchema.kt`، `UserEntities.kt`، `UserDatabase.kt`، `UserMigrations.kt`، `ReminderStores.kt`، `ReminderScheduler.kt`، `PrayerSetupTest.kt`، `UserDatabaseMigrationInstrumentedTest.kt`، `docs/DATABASE.md`، `docs/STATUS.md`، `docs/CHANGES.md`، `CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.

### التسليم 2027-01-02: شاشة مواقيت الصلاة، الجزء الأول (patch على `1817793`)
- إدخال المكان بالإحداثيات (بالأرقام العربية أو الإنجليزية)، واختيار طريقة الحساب والعصر، وحفظها، وعرض مواقيت اليوم، وإزالة المكان.
- لا يوجد بعد تذكير مرتبط بصلاة: التذكيرات الثلاثة بوقت ثابت.
- القرار: `docs/DECISIONS/0061-prayer-time-screen.md`. بلا migration ولا صلاحية.
- **جديدة:** `PrayerSetup.kt`، `PrayerSetupTest.kt`، `PrayerScreen.kt`، `PrayerScreenTest.kt`، `docs/DECISIONS/0061-prayer-time-screen.md`.
- **معدّلة:** `ReminderScheduler.kt`، `MainActivity.kt`، `ShellScreen.kt`، `RemindersScreen.kt`، `strings.xml` (اللغتان)، `AccessibleControlsTest.kt`، `check_strings_allowlist.txt`، `docs/STATUS.md`، `docs/CHANGES.md`، `CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.

### التسليم 2027-01-02: لا يضيع تذكير في صمت (patch على `f668d9d`)
- تذكير المستخدم (P1) لا يُلغى لتأخره: يظهر بوقته الأصلي، وعدة متأخرة تأتي في تنبيه واحد، ولا يحل محله إلا التالي من نفس الجدول. وإن وصل متأخرًا داخل ساعات الهدوء ينتظر انتهاءها.
- شاشة التذكيرات تعرض ما لم يصل اليوم وأمس، بلا عدّاد ولا شارة ولا تنبيه.
- القرار: `docs/DECISIONS/0060-no-reminder-lost-in-silence.md`. بلا migration ولا صلاحية، والنافذة ساعة كما هي.
- **جديدة:** `docs/DECISIONS/0060-no-reminder-lost-in-silence.md`.
- **معدّلة:** `ReminderWake.kt`، `Snooze.kt`، `EssentialReminders.kt`، `ReminderScheduler.kt`، `RemindersScreen.kt`، `strings.xml` (اللغتان)، `ReminderWakeTest.kt`، `EssentialRemindersTest.kt`، `docs/STATUS.md`، `docs/CHANGES.md`، `CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.

### التسليم 2027-01-02: مستوى وتيرة خارج المدى لا يوقف التذكيرات (patch على `ae8121d`)
- مستوى محفوظ أقل من 0 أو أكبر من 2 يُعامل كأقرب مستوى، بدل خطأ كان يوقف كل التذكيرات (بند 2 من `docs/CLAUDE_FIX_LIST_2027-01-01.md`).
- بلا قرار جديد ولا شاشة ولا migration ولا نص واجهة ولا صلاحية.
- **جديدة:** لا شيء. **معدّلة:** `Cadence.kt`، `CadenceTest.kt`، `docs/STATUS.md`، `docs/CHANGES.md`، `CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.

### التسليم 2027-01-01: تشغيل قاعدة الوتيرة (patch على `b5783c5`)
- قاعدة الوتيرة (0013) تعمل بعد كل استيقاظ للتذكيرات: تقرأ سجل الإشعارات وتحفظ المستوى إن تحرك.
- لا يظهر أي تغيير على الهاتف الآن: المستوى يحدد سقف اليوم فقط، والمتاح تشغيله ثلاثة تذكيرات.
- القرار: `docs/DECISIONS/0059-running-the-cadence-rule.md`. بلا شاشة ولا migration ولا نص واجهة ولا صلاحية.
- **جديدة:** `CadenceRunTest.kt`، `docs/DECISIONS/0059-running-the-cadence-rule.md`.
- **معدّلة:** `Cadence.kt`، `ReminderScheduler.kt`، `docs/STATUS.md`، `docs/CHANGES.md`، `CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.

### التسليم 2027-01-01: إعداد أمان الشبكة (patch على `5012ff6`)
- `network_security_config.xml` يمنع أي اتصال غير مشفَّر لأي مضيف، ويثق بشهادات النظام فقط. هذه افتراضيات أندرويد أصلًا، فلا يتغير سلوك التطبيق.
- CI يفشل إن غاب الإعداد، أو سمح بغير المشفَّر، أو وثق بشهادات أضافها المستخدم، أو فيه `debug-overrides`. واختبار على الجهاز يتأكد أن أندرويد يرفض غير المشفَّر.
- القرار: `docs/DECISIONS/0058-network-security-configuration.md`. بلا شاشة ولا migration ولا نص واجهة ولا صلاحية.
- **جديدة:** `network_security_config.xml`، `CleartextRefusedInstrumentedTest.kt`، `tools/tests/test_check_network_config.py`، `docs/DECISIONS/0058-network-security-configuration.md`.
- **معدّلة:** `AndroidManifest.xml`، `tools/check_manifest.py`، `docs/STATUS.md`، `docs/CHANGES.md`، `CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.

### التسليم 2027-01-01: المكتبة في اختبار سهولة الوصول (patch على `9871110`)
- اختبار العناصر يمرّ الآن على المكتبة أيضًا (بالمحتوى التجريبي) باللغتين وبالحجمين: صفوف القوائم لها اسم ومقاس 48dp، ولا نص مقصوص.
- القرار: `docs/DECISIONS/0057-library-accessibility.md`. بلا شاشة ولا migration ولا نص واجهة، ولا تغيير في كود التطبيق.
- **جديدة:** `app/src/androidTest/java/com/rafiq/app/LibraryTestSupport.kt`، `docs/DECISIONS/0057-library-accessibility.md`.
- **معدّلة:** `AccessibleControlsTest.kt`، `LibraryScreenTest.kt`، `docs/STATUS.md`، `docs/CHANGES.md`، `CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.

### التسليم 2027-01-01: الشاشات بخط مضاعف (patch على `caf9413`)
- اختبار العناصر يعمل الآن أيضًا بحجم خط النظام 200% باللغتين، ويفشل إن قُصّ نص من أسفله، أو اختفى عدد المسبحة أو زرها، أو فقد عنصر اسمه أو مقاسه.
- القرار: `docs/DECISIONS/0056-twice-the-font-size.md`. بلا شاشة ولا migration ولا نص واجهة.
- **جديدة:** `docs/DECISIONS/0056-twice-the-font-size.md`.
- **معدّلة:** `AccessibleControlsTest.kt`، `docs/STATUS.md`، `docs/CHANGES.md`، `CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.

### التسليم 2027-01-01: حفظ نسخة من user.db التالف (patch على `0c7f11a`)
- أندرويد يمسح قاعدة البيانات التالفة من نفسه، فكان تلف `user.db` يضيّع كل ما سجّله المستخدم. التطبيق الآن يفحص الملف عند كل فتح، وإن كان تالفًا ينسخه مع سجلّاته إلى `user.db.damaged` قبل أن يلمسه شيء. النسخة الأولى لا تُكتب فوقها أبدًا، وأي تلف لاحق يذهب إلى `user.db.damaged-latest`.
- لا استعادة ولا رسالة للمستخدم بعد: شاشة الاسترداد تحتاج تصميمًا.
- القرار: `docs/DECISIONS/0055-damaged-user-database.md`. بلا شاشة ولا migration ولا نص واجهة.
- **جديدة:** `DamagedDatabase.kt`، `DamagedDatabaseTest.kt`، `DatabaseCheck.kt`، `DamagedUserDatabaseInstrumentedTest.kt`، `docs/DECISIONS/0055-damaged-user-database.md`.
- **معدّلة:** `UserDatabase.kt`، `docs/DATABASE.md`، `docs/STATUS.md`، `docs/CHANGES.md`، `CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.

### التسليم 2027-01-01: أسماء عناصر التحكم ومقاسها (patch على `1eddcc6`)
- اختبار instrumented باللغتين: كل عنصر قابل للضغط له نص يقرأه TalkBack، ومقاسه 48dp على الأقل في الاتجاهين. يغطي الشاشة الرئيسية، وشرح العداد العائم، والمسبحة، والتذكيرات، وعيّنة الخطوط. المكتبة غير مغطاة.
- أزرار أوقات التذكير، وزر إعدادات الإشعارات، وزرا حوار العداد العائم صار ارتفاعها 48dp. المساحة كانت محجوزة أصلًا فلا يتحرك شيء.
- القرار: `docs/DECISIONS/0054-accessible-controls.md`. بلا شاشة جديدة ولا migration ولا نص واجهة.
- **جديدة:** `app/src/androidTest/java/com/rafiq/app/AccessibleControlsTest.kt`، `docs/DECISIONS/0054-accessible-controls.md`.
- **معدّلة:** `RemindersScreen.kt`، `FloatingExplanation.kt`، `docs/STATUS.md`، `docs/CHANGES.md`، `CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.

### التسليم 2027-01-01: فحص الشبكة وصلاحيات الـAPK (patch على `1fb2f67`)
- CI يفشل إن كان في كود التطبيق أو موارده عنوان ويب (لا مضيف مسموح حاليًا، والعنوان غير المشفَّر مرفوض دائمًا)، أو مكتبة تقارير أعطال أو تتبّع أو إعلانات.
- CI يقرأ صلاحيات الـAPK المبني نفسه بعد دمج manifests المكتبات، ويطبّق عليها قائمة الصلاحيات المسموحة. لا صلاحية جديدة.
- القرار: `docs/DECISIONS/0053-network-and-permission-checks.md`. بلا شاشة ولا migration ولا نص واجهة.
- **جديدة:** `tools/check_network.py`، `tools/tests/test_check_network.py`، `tools/tests/test_check_apk_permissions.py`، `docs/DECISIONS/0053-network-and-permission-checks.md`.
- **معدّلة:** `tools/check_manifest.py`، `.github/workflows/ci.yml`، `README.md`، `docs/STATUS.md`، `docs/CHANGES.md`، `CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.

### التسليم 2027-01-01: مخطط Room من CI (patch على `b8476cd`)
- CI يصدّر مخطط `user.db` ويرفعه artifact باسم `room-schema`، ويفشل إن تغيّر مخطط إصدار مسجَّل في المستودع (التغيير يحتاج إصدارًا جديدًا وترحيلًا). الإصدار غير المسجَّل بعد تحذير فقط.
- **المطلوب من صاحب المشروع:** من run أخضر، نزّل `room-schema` وفكّه في `core/data/schemas/` دون تعديل، ثم commit. ويتكرر مع كل إصدار جديد.
- القرار: `docs/DECISIONS/0052-room-schema.md`. بلا migration ولا نص واجهة.
- **جديدة:** `tools/check_room_schema.py`، `tools/tests/test_check_room_schema.py`، `docs/DECISIONS/0052-room-schema.md`.
- **معدّلة:** `.github/workflows/ci.yml`، `docs/STATUS.md`، `docs/DATABASE.md`، `docs/CHANGES.md`، `CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.

### التسليم 2027-01-01: استكمال فحص النصوص (patch على `027f5d9`)
- `tools/check_strings.py` يفحص الآن XML والـmanifest (نص مقروء بدل مرجع)، وصيغ الجمع (الستة كلها في العربية، و`one` و`other` في الإنجليزية)، وأن الترجمة تأخذ نفس متغيرات التنسيق (`%1$s` وأمثالها) بأي ترتيب.
- المستودع يمر. لا صيغ جمع فيه بعد. بلا شاشة ولا migration ولا نص واجهة.
- القرار: `docs/DECISIONS/0051-string-check-completed.md`.
- **جديدة:** `docs/DECISIONS/0051-string-check-completed.md`.
- **معدّلة:** `tools/check_strings.py`، `tools/tests/test_check_strings.py`، `docs/STATUS.md`، `docs/CHANGES.md`، `CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.

### التسليم 2027-01-01: فحص الأسرار في المستودع والـAPK (patch على `1ed7df4`)
- `tools/check_secrets.py` يرفض أشكال المفاتيح المعروفة (مفاتيح خاصة، AWS، Google، GitHub، Groq، مفتاح Supabase السري، مفاتيح `sk-`) ومخازن المفاتيح وملفات `.env`، ويستثني `ci/debug.keystore` و`.env.example`. لا يطبع ما وجده، بل الملف والسطر والنوع.
- يعمل في CI على ملفات المستودع، وعلى محتويات APK الـdebug قبل رفعه.
- القرار: `docs/DECISIONS/0050-secret-scan.md`.
- **جديدة:** `tools/check_secrets.py`، `tools/tests/test_check_secrets.py`، `docs/DECISIONS/0050-secret-scan.md`.
- **معدّلة:** `.github/workflows/ci.yml`، `docs/STATUS.md`، `docs/CHANGES.md`، `CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.

### التسليم 2027-01-01: قراءة تأخير التذكيرات من الهاتف (patch على `148c4d0`)
- نسخة الـdebug تكتب في logcat أرقام آخر 14 يومًا لكل فئة أولوية (عُرض، تأخر أكثر من اللازم، لم يُسلَّم، وسيط التأخير وأقصاه) وفئة الاستعداد (standby bucket). للقراءة: `adb logcat -d -s RafiqDelivery` بعد تذكير بقليل. فتح التطبيق يكتب الأرقام أيضًا، لكن فئة الاستعداد حينها تكون دائمًا 10 (نشط).
- أعداد ومدد فقط، ولا يخرج شيء من الهاتف، ونسخة الإصدار لا تكتب شيئًا. بلا شاشة ولا migration ولا نص واجهة.
- القرار: `docs/DECISIONS/0049-delivery-figures-in-logcat.md`.
- **جديدة:** `docs/DECISIONS/0049-delivery-figures-in-logcat.md`.
- **معدّلة:** `DeliveryReport.kt`، `DeliveryReportTest.kt`، `ReminderScheduler.kt`، `docs/STATUS.md`، `docs/CHANGES.md`، `CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.

### التسليم 2027-01-01: إعادة التشغيل ليست تجاهلًا للتذكير (patch على `96b52c8`)
- التذكير الذي ظهر قبل إعادة تشغيل الهاتف ولم يُرد عليه يُسجَّل `CLEARED` لا «متجاهَل»، ولا يُحسب دليلًا لقاعدة الإيقاع، ولا يُعرض مرة أخرى.
- بلا migration وبلا نص جديد. القرار: `docs/DECISIONS/0048-cleared-by-restart.md`.
- **جديدة:** `docs/DECISIONS/0048-cleared-by-restart.md`.
- **معدّلة:** `ReminderLog.kt`، `ReminderRunner.kt`، `ReminderScheduler.kt`، `ReminderLogTest.kt`، `ReminderRunnerTest.kt`، `docs/STATUS.md`، `docs/CHANGES.md`، `CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.

### التسليم 2026-12-31: أيام تغيير التوقيت الصيفي (patch على `a0afff7`)
- الوقت الذي تقفزه الساعة يأتي عند أول دقيقة بعد القفزة، لا بعدها بساعة.
- إصلاح: في الساعة المكررة كانت نهاية ساعات الهدوء قد تُحسب في الماضي.
- لا migration ولا نص جديد ولا صلاحية، وكله في `core/domain`. القرار في `docs/DECISIONS/0047`.

### التسليم 2026-12-31: التنبيه يعرض وقته الأصلي (patch على `b1bd952`)
- التذكير المتأخر يعرض الوقت الذي كان مقررًا له، لا وقت وصوله.
- لا migration ولا نص جديد ولا صلاحية. كود Android لم يُبنَ هنا. القرار في `docs/DECISIONS/0046`.

### التسليم 2026-12-31: لمس التنبيه لا يُعدّ تجاهلًا (patch على `81c1cda`)
- من يلمس التنبيه فيفتح التطبيق يُسجَّل «فُتح»، لا «متجاهَل». لا يظهر شيء جديد للمستخدم، والتنبيه يبقى ليُجاب.
- لا migration ولا نص جديد ولا صلاحية. كود Android لم يُبنَ هنا. القرار في `docs/DECISIONS/0045`.

### التسليم 2026-12-31: اسم المناسبة على التنبيه (patch على `221649d`)
- عنوان التنبيه اسم المناسبة الأعلى أولوية، وباقي المدموجة تحته سطرًا لكل واحدة.
- إصلاح: أرقام أزرار الغفوة صارت تتبع لغة التطبيق.
- لا migration ولا نص جديد ولا صلاحية. كود Android لم يُبنَ هنا. القرار في `docs/DECISIONS/0044`.

### التسليم 2026-12-31: الغفوة على تنبيه التذكير (patch على `8a4b603`)
- زر «لاحقًا» ثم 10 أو 30 أو 60 دقيقة، مرتين على الأكثر. لا يظهر تنبيه إضافي إلا بطلب المستخدم.
- `user.db` من الإصدار 4 إلى 5: عمود واحد `snoozed_until` في `notification_log`؛ لا شيء قديم يتغير، وتؤخذ نسخة قبل الترحيل.
- يبقى بعد إعادة تشغيل الهاتف. المنبه غير دقيق فقد يتأخر دقائق.
- لا صلاحية جديدة. كود Android واختبار الترحيل لم يُشغَّلا هنا. النصوص في `docs/DECISIONS/0043`.

### التسليم 2026-12-31: ساعات الهدوء في شاشة التذكيرات (patch على `3aa0c06`)
- مفتاح «ساعات الهدوء» ووقتا البداية والنهاية. متوقفة في البداية، وإيقافها يحتفظ بالوقتين.
- التذكير الذي يقع داخلها يظهر تحته سطر أنه لن يظهر.
- لا migration ولا صلاحية جديدة. كود Android لم يُبنَ هنا. النصوص في `docs/DECISIONS/0042`.

### التسليم 2026-12-31: تخزين المكان وساعات الهدوء ومستوى التكرار (patch على `2246c94`)
- `user.db` من الإصدار 3 إلى 4: ثلاثة جداول جديدة فقط؛ لا شيء قديم يتغير، وتؤخذ نسخة قبل الترحيل.

- المجدول يقرأ المكان (فتعمل أوقات الصلاة) وساعات الهدوء والمستوى. لا توجد شاشة تكتبها بعد.
- قاعدة المستوى لا تعمل بعد. اختبار الترحيل instrumented ولم يُشغَّل هنا.

### التسليم 2026-12-31: شاشة التذكيرات وإذن التنبيه (patch على `f411dde`)

- شاشة «التذكيرات»: أذكار الصباح والمساء والنوم، لكلٍّ تشغيل ووقت يختاره المستخدم. الثلاثة متوقفة في البداية.
- إذن التنبيه (Android 13+) يُطلب عند تشغيل تذكير فقط. إن كانت التنبيهات متوقفة يظهر سطر واحد وزر الإعدادات.
- التذكير الذي شُغّل أو عُدّل اليوم لا يستدعي ما فات قبل ذلك (من عمود `updated_at` الموجود؛ لا migration).
- كود Android لم يُبنَ هنا. النصوص الجديدة في `docs/DECISIONS/0040`.

### التسليم 2026-12-31: المنبّه والمستقبِلات والتنبيه (patch على `327b3cf`)

- **جديدة:** `ReminderScheduler.kt` و`ReminderReceiver.kt` و`ReminderNotifications.kt` و`ReminderStores.kt` و`ReminderNotificationTest.kt` و`docs/DECISIONS/0039`. **معدّلة:** `AndroidManifest.xml` و`MainActivity.kt` و`RafiqApplication.kt` و`UserDatabase.kt` و`RoomTasbeehStore.kt` و`ReminderWake.kt` و`ReminderRunnerTest.kt` وملفا `strings.xml` والتوثيق. **محذوفة:** لا شيء.

- لا migration ولا أذونات ولا تبعيات.
- **نصوص جديدة:** «التذكيرات» / "Reminders"، «وقت الذكر» / "Time for dhikr"، «تم» / "Done".
- **التحقق:** محليًا فقط. كود أندرويد لم يُترجم بعد؛ لم يُجرَّب Gradle ولا CI.

### التسليم 2026-12-31: اختبارات تحرك التذكيرات المربوطة بالصلاة (patch على `67b0666`)

- **جديدة:** `PrayerAnchoredReminderTest.kt`. **معدّلة:** `STATUS.md` و`CLAUDE_CHANGELOG.md` و`CHANGES.md`. **محذوفة:** لا شيء.
- الطبقة: `domain` (اختبارات فقط). لا كود تطبيق ولا migration ولا أذونات ولا نصوص.
- **التحقق:** محليًا فقط. لم يُجرَّب بناء Gradle ولا CI.

### التسليم 2026-12-31: فحص عدم وجود أذان في البناء (patch على `34fa1b8`)

- **جديدة:** `tools/check_no_adhan.py` و`tools/tests/test_check_no_adhan.py` و`docs/DECISIONS/0038`. **معدّلة:** `.github/workflows/ci.yml` و`STATUS.md` و`CLAUDE_CHANGELOG.md` و`CHANGES.md`. **محذوفة:** لا شيء.
- الطبقة: `infra`. لا كود تطبيق ولا migration ولا أذونات ولا نصوص.
- **التحقق:** محليًا فقط. لم يُجرَّب CI.

### التسليم 2026-12-30: نافذة المناسبة للتذكير المربوط بصلاة (patch على `b22ed65`)

- **جديدة:** `OccasionWindow.kt` و`OccasionWindowTest.kt` و`docs/DECISIONS/0037`. **معدّلة:** `STATUS.md` و`CLAUDE_CHANGELOG.md` و`CHANGES.md`. **محذوفة:** لا شيء.
- الطبقة: `domain`. لا migration ولا أذونات ولا نصوص.
- **التحقق:** محليًا فقط. لم يُجرَّب بناء Gradle ولا CI.

### التسليم 2026-12-30: أرقام التأخير من السجل (patch على `9c12334`)

- **جديدة:** `DeliveryReport.kt` و`DeliveryReportTest.kt` و`docs/DECISIONS/0036`. **معدّلة:** `STATUS.md` و`CLAUDE_CHANGELOG.md` و`CHANGES.md`. **محذوفة:** لا شيء.
- الطبقة: `domain`. لا migration ولا أذونات ولا نصوص.
- **التحقق:** محليًا فقط. لم يُجرَّب بناء Gradle ولا CI.

### التسليم 2026-12-30: دورة حياة التذكير في السجل (`5d1169e`)

- `ReminderRunner.kt` واختباراته و`DropReason.NOT_DELIVERED` و`docs/DECISIONS/0035`.

### التسليم 2026-12-30: عنوان المصادر (`ff96019`)

- `library_sources_heading` صار «المصادر» / "Sources" (`docs/DECISIONS/0020`).

### التسليم 2026-12-30: تخزين الجداول وأذونات التذكير (`0c5a159`، patch على `862baa1`)

- **جديدة:** `ScheduleStore.kt` و`ScheduleDao.kt` و`RoomScheduleStore.kt` و`docs/DECISIONS/0034` و`docs/reviews/PHASE1_TEXTS.md`.
- **معدّلة:** منطق الجدولة وساعات الهدوء، و`UserSchema.kt` وملفات Room، و`AndroidManifest.xml` و`check_manifest.py` واختباراتهما، وملفا `strings.xml`، والتوثيق. **محذوفة:** لا شيء.
- **migration:** `user.db` من 2 إلى 3 (كود فقط). **أذونات:** `POST_NOTIFICATIONS` و`RECEIVE_BOOT_COMPLETED`.
- **نص جديد:** `reminder_moved_for_quiet`: «نُقل هذا التذكير بسبب وقت الهدوء» / "Moved because of quiet hours".
- **التحقق:** محليًا فقط. لم يُجرَّب بناء Gradle ولا lint ولا اختبارات الجهاز ولا CI.

### التسليم 2026-12-30: منطق صحيان التذكيرات (patch على `5d8c7ba`)

- **جديدة:** `core/domain/src/main/kotlin/com/rafiq/app/core/domain/schedule/ReminderWake.kt`، `core/domain/src/test/kotlin/com/rafiq/app/core/domain/schedule/ReminderWakeTest.kt`، `docs/DECISIONS/0033-reminder-wake.md`.
- **معدّلة:** `core/domain/src/main/kotlin/com/rafiq/app/core/domain/schedule/NotificationPlan.kt`، `docs/STATUS.md`، `docs/DECISIONS/0031-prayer-time-engine.md`، `docs/CHANGES.md`، `CLAUDE_CHANGELOG.md`.
- **محذوفة:** لا شيء. **نصوص جديدة للمستخدم (عربي/إنجليزي):** لا شيء.
- **التحقق:** اختبارات `core/domain` بمترجم Kotlin وحده، واختبارات Python، وسكربتات `tools/check_*.py`. لم يُجرَّب بناء Gradle ولا CI.

### التسليم 2026-12-29: تعديلات المستخدم على تذكيرات اليوم (patch على `647375a`)

- **جديدة:** `OverrideTest.kt` و`docs/DECISIONS/0032`. **معدّلة:** `Schedule.kt` و`ScheduleEngine.kt` و`STATUS.md` و`CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.
- «تخطّى النهارده» و«غيّر الميعاد» في منطق الجدولة فقط، من غير تخزين ولا شاشة.
- **نصوص جديدة يراها المستخدم (عربي وإنجليزي):** لا شيء (none).
- لا dependency ولا migration ولا نشر. لم يعمل CI بعد.

### التسليم 2026-12-29: سورس Adhan 0.0.7 جوّه المشروع (patch على `45cd4ca`)

- **جديدة:** `core/domain/src/main/kotlin/com/batoulapps/adhan2/` (20 ملف Kotlin و`LICENSE` و`UPSTREAM.md`) و`tools/tests/test_vendored_adhan.py`. **معدّلة:** `libs.versions.toml` و`core/domain/build.gradle.kts` و`AdhanPrayerCalculator.kt` واختباراته و`0031` و`STATUS.md` و`CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.
- **اتشال:** اعتماد `adhan2`. النسختان 0.0.7 و0.0.6 لم تعملا على Java 17.
- **نصوص جديدة يراها المستخدم (عربي وإنجليزي):** لا شيء (none).
- لا تغيير في JDK ولا toolchain ولا migration ولا نشر. لم يعمل CI بعد.

### التسليم 2026-12-29: Adhan 0.0.6 بدل 0.0.7 (patch على `45cd4ca`)

- **معدّلة:** `libs.versions.toml` و`AdhanPrayerCalculatorTest.kt` و`0031` و`STATUS.md` و`CLAUDE_CHANGELOG.md`. **جديدة ومحذوفة:** لا شيء.
- **نصوص جديدة يراها المستخدم (عربي وإنجليزي):** لا شيء (none).
- لا تغيير في JDK ولا toolchain ولا migration ولا نشر. لم ينجح CI بعد.

### التسليم 2026-12-29: حساب مواقيت الصلاة بمكتبة Adhan (patch على `08af2c7`)

- **جديدة:** `AdhanPrayerCalculator.kt` و`AdhanPrayerCalculatorTest.kt` و`core/domain/src/test/resources/prayer-reference/` (سبعة جداول وREADME وترخيص MIT). **معدّلة:** `libs.versions.toml` و`core/domain/build.gradle.kts` و`0023` و`0030` و`0031` و`STATUS.md` و`CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.
- **نصوص جديدة يراها المستخدم (عربي وإنجليزي):** لا شيء (none).
- **مكتبة جديدة:** `com.batoulapps.adhan:adhan2:0.0.7` (MIT) ومعها `kotlinx-datetime:0.8.0`. **CI لن ينجح** قبل تشغيل `deps-verification` على الفرع وإضافة `gradle/verification-metadata.xml` الناتج.
- لا migration ولا نشر ولا UI. لم يعمل CI بعد.

### التسليم 2026-12-29: محرك مواقيت الصلاة، الجزء الأول (patch على `bfe4cd5`)

- **جديدة:** `PrayerTimetable.kt` و`PrayerTimetableTest.kt` و`docs/DECISIONS/0031` (مقترح). **معدّلة:** `STATUS.md` و`CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.
- **نصوص جديدة يراها المستخدم (عربي وإنجليزي):** لا شيء (none).
- لا مكتبات ولا migration ولا نشر. لم يعمل CI بعد.

### التسليم 2026-12-29: مصدر ثانٍ لآيات القرآن (patch على `bfe4cd5`)

- **جديدة:** `docs/DECISIONS/0030` (التطبيق مقترح). **معدّلة:** `content.schema.json` و`build_content.py` واختباراته و`licences.json` (صف `quranenc_rowwad` معلّق) و`0023` و`0021` و`STATUS.md` و`content/README.md`. **محذوفة:** لا شيء.
- **نصوص جديدة يراها المستخدم (عربي وإنجليزي):** لا شيء (none). سطر نسبة ترجمة Rowwad مسجَّل في `licences.json` ولا يظهر ما دام الترخيص معلّقًا.
- لا مكتبات ولا migration ولا نشر. لم يعمل CI بعد.

### التسليم 2026-12-28: سجل الإشعارات وقرارات المالك (patch على `cfedd28`)

- **جديدة:** `ReminderLog.kt` و`ReminderLogTest.kt` و`ReminderLogDao.kt` و`RoomReminderLog.kt` و`UserMigrations.kt` و`UserDatabaseMigrationInstrumentedTest.kt`، و`docs/DECISIONS/0028` و`0029` (الأخير مقترح).
- **معدّلة:** `UserSchema` و`UserDatabase` و`UserEntities` و`RoomTasbeehStore`، و`0014` و`0023` و`0024`، و`STATUS.md` و`DATABASE.md` و`content/README.md` و`CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.
- **نصوص جديدة يراها المستخدم (عربي وإنجليزي):** لا شيء (none).
- **migration:** `user.db` من 1 إلى 2 (موافقة المالك). لا مكتبات ولا نشر. لم يعمل CI بعد.

### التسليم 2026-12-28: قاعدة الإيقاع (patch على `ea862ed`)

- **جديدة:** `Cadence.kt` و`CadenceTest.kt`، و`docs/DECISIONS/0027` (مقترح). **معدّلة:** `STATUS.md` و`CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.
- **نصوص جديدة يراها المستخدم (عربي وإنجليزي):** لا شيء (none).
- لا مكتبات ولا migration ولا نشر. لم يعمل CI بعد.

### التسليم 2026-12-28: الدمج والحدود وساعات الهدوء والغفوة (patch على `c907e27`)

- **جديدة:** `NotificationPlan.kt` و`Snooze.kt` واختباراهما، و`docs/DECISIONS/0026` (مقترح). **معدّلة:** `Schedule.kt` و`ScheduleEngine.kt` واختباره، و`0025` و`STATUS.md` و`CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.
- **نصوص جديدة يراها المستخدم (عربي وإنجليزي):** لا شيء (none).
- لا مكتبات ولا migration ولا نشر. لم يعمل CI بعد.

### التسليم 2026-12-28: بداية المرحلة 2، محرك الجداول (patch على `63d9e47`)

- **جديدة:** `core/domain/.../schedule/` (`Schedule.kt`، `ScheduleEngine.kt`، `ScheduleEngineTest.kt`)، و`docs/DECISIONS/0025` (مقترح). **معدّلة:** `.gitignore`، و`STATUS.md` و`CLAUDE_CHANGELOG.md`. **محذوفة:** 20 ملف `.pyc`.
- **نصوص جديدة يراها المستخدم (عربي وإنجليزي):** لا شيء (none).
- لا مكتبات ولا migration ولا نشر. لم يعمل CI بعد.

### التسليم 2026-12-28: حالات المراجعة كما في الخطة (patch على `a796952`)

- **معدّلة:** `tools/build_content.py` واختباره، والـschema وfixtures (قيم `reviewStatus` فقط)، و`content/README.md`، و`docs/DATABASE.md`، و`0014` و`0021`، و`STATUS.md` و`CLAUDE_CHANGELOG.md`. **جديدة/محذوفة:** لا شيء.
- **الحالات:** `draft`، `in_review`، `approved`، `disputed`، `withdrawn`. لا ينشر إلا `approved`.
- **التصحيح:** الصف المعتمد من المراجعة الثانية فصاعداً يحتاج `revisionReason` (القسم 9)، ولا يدخل `content.db`.
- **نصوص جديدة يراها المستخدم (عربي وإنجليزي):** لا شيء (none).
- لا مكتبات ولا migration (`content.db` مطابقة قبل وبعد). لم يعمل CI بعد.

### التسليم 2026-12-28: سجل المراجعة في أداة المحتوى (patch على `d86f677`)

- **معدّلة:** `tools/build_content.py` واختباره (ومنها: `build()` يقرر بنفسه عدم كتابة قاعدة فارغة، بملاحظة المراجعة)، والـschema وfixtures، و`content/README.md`، و`docs/DATABASE.md`، و`STATUS.md` و`CLAUDE_CHANGELOG.md`. **جديدة/محذوفة:** لا شيء.
- لا مكتبات ولا نصوص تظهر للمستخدم ولا migration (`content.db` لا تتغير). لم يعمل CI بعد.

### التسليم 2026-12-28: بناء content.db ضمن بناء التطبيق (patch على `5e3fa08`)

- **جديدة:** `docs/DECISIONS/0024` (مقترح). **معدّلة:** `app/build.gradle.kts`، و`tools/build_content.py` واختباره، و`ci.yml` و`deps-verification.yml`، و`LibraryScreenTest.kt`، و`RafiqApplication.kt` (تعليق)، و`content/README.md`، و`STATUS.md` و`CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.
- **متطلب بناء جديد:** Python 3 ومعه `jsonschema==4.26.0` على الجهاز الذي يبني التطبيق؛ السبب في 0024. لا يدخل التطبيق. لا migration ولا نصوص جديدة.
- **التحقق:** منطق المهمة جُرّب محليًا بـ Gradle 8.14.9 بلا Android plugin. ربطها بـ AGP لم يعمل بعد؛ أول تشغيل له في CI.

### التسليم 2026-12-28: إسناد المصادر في المكتبة (patch على `939bb86`)

- **جديدة:** `docs/DECISIONS/0023` (مقترح). **معدّلة:** طبقة المحتوى في `core/domain` و`core/data`، و`LibraryScreen.kt` واختباره، و`strings.xml` بالعربي والإنجليزي، وfixture المكتبة، و`test_content_reader.py`، و`STATUS.md` و`CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.
- لا مكتبات جديدة ولا migration (`content.db` لا تتغير، وRoom صار يقرأ جدول `licence` الموجود فيها). نص موارد جديد واحد ينتظر الموافقة.
- **التحقق:** محليًا فقط. لم يعمل Gradle ولا CI.

### التسليم 2026-12-27: الترخيص لا يُخمَّن (patch على `3353375`)

- **معدّلة:** `content/licences.json`، و`tools/build_content.py` واختباراه، والـschema وfixtures، و`content/README.md`، و`docs/DATABASE.md`، والقرار 0014، و`STATUS.md` و`CLAUDE_CHANGELOG.md`. **جديدة/محذوفة:** لا شيء.
- لا مكتبات ولا migration (`content.db` لم تتغير أعمدتها). نص الإسناد الخاص بـ Tanzil تغيّر وينتظر الموافقة.
- `3353375`: أبلغ صاحب المشروع أن الفحوصات السبعة صفر و131 اختبارًا ناجحًا.

### التسليم 2026-12-27: فحص الترجمة الإنجليزية في أداة المحتوى (نفس الرقعة على `4a5d898`)

- **جديدة:** `docs/DECISIONS/0022-english-translation-check.md` (مقترح). **معدّلة:** `tools/build_content.py` واختباره، وfixtures الـschema، و`docs/DATABASE.md`، و`content/README.md`، و`STATUS.md`. **محذوفة:** لا شيء.
- لا مكتبات ولا نصوص تظهر للمستخدم ولا migration. لم يعمل CI بعد.

### التسليم 2026-12-27: قرارات صاحب المشروع على 0014 و0019 و0020 (patch على `4a5d898`)

- **جديدة:** `content/licences.json`. **معدّلة:** `ContextRetrieval.kt` و`Library.kt` واختباراهما، و`test_content_dataset.py`، و`content/README.md`، والقرارات 0014 و0019 و0020 و0021، و`STATUS.md` و`CLAUDE_CHANGELOG.md`. **محذوفة:** لا شيء.
- لا مكتبات ولا نصوص موارد جديدة ولا migration. سطر الإسناد في `licences.json` نص جديد ينتظر الموافقة.
- **التحقق:** محليًا فقط. لم يعمل Gradle ولا CI.

### التسليم 2026-12-27: المناسبات ووسوم السياق (patch على `26f770e`)

- **جديدة:** `content/package.json` و`occasions.json` و`contexts.json` و`README.md`، و`tools/tests/test_content_dataset.py`، و`docs/DECISIONS/0021-context-vocabulary.md` (مقترح). **معدّلة:** `docs/STATUS.md` و`CLAUDE_CHANGELOG.md` و`docs/CHANGES.md`. **محذوفة:** لا شيء.
- لا نص ديني، ولا مكتبات جديدة، ولا migration. أسماء الوسوم تنتظر موافقة صاحب المشروع.
- **التحقق:** اختبارات بايثون وكل `check_*.py` محليًا. لم يعمل CI بعد.

### التسليم 2026-12-27: شاشة المكتبة وقراءة content.db (patch على `5f55d40`)

- **جديدة:** `core/domain/.../content/ContentStore.kt` و`Library.kt` و`LibraryTest.kt`، و`core/data/.../content/` (أربعة ملفات Room)، و`app/.../LibraryScreen.kt` و`LibraryScreenTest.kt`، و`content/schema/fixtures/valid/library.json` (نصوص صناعية)، و`tools/tests/test_content_reader.py`، و`docs/DECISIONS/0020-library-screen.md` (مقترح). **معدّلة:** `MainActivity.kt` و`ShellScreen.kt` و`RafiqApplication.kt` و`Theme.kt` وملفا `strings.xml` و`ci.yml` و`.gitignore` و`check_strings_allowlist.txt` والتوثيق. **محذوفة:** لا شيء.
- لا مكتبات Gradle جديدة. نصوص جديدة تنتظر موافقة صاحب المشروع على صياغتها.
- **التحقق:** اختبارات `core/domain` واختبارات بايثون وكل `check_*.py` محليًا. لم يعمل Gradle ولا أي اختبار على جهاز؛ أول بناء لكود أندرويد في الـCI.

### التسليم 2026-12-27: قواعد استرجاع المحتوى حسب السياق (patch على `2a7d954`)

- **جديدة:** `core/domain/src/main/kotlin/com/rafiq/app/core/domain/content/ContextRetrieval.kt`، واختباره `ContextRetrievalTest.kt`، و`docs/DECISIONS/0019-context-retrieval.md` (مقترح). **معدّلة:** `docs/STATUS.md`، `CLAUDE_CHANGELOG.md`، `docs/CHANGES.md`. **محذوفة:** لا شيء.
- لا مكتبات جديدة ولا نص جديد يظهر للمستخدم.
- **التحقق:** اختبارات `core/domain` بـKotlin 2.0.21 محليًا. لم يعمل Gradle ولا CI على هذه الرقعة بعد.

### التسليم 2026-12-27: فحص النصوص المكتوبة داخل الشاشات (patch على `c6bd08e`)

- **معدّلة:** `tools/check_strings.py`، `tools/check_strings_allowlist.txt`، `tools/tests/test_check_strings.py`، `docs/STATUS.md`، `CLAUDE_CHANGELOG.md`، `docs/CHANGES.md`. **جديدة:** لا شيء. **محذوفة:** لا شيء.
- لم يكن هناك مفتاح عربي ناقص: المفتاحان الغائبان `translatable="false"`. لا نص جديد يظهر للمستخدم.
- **التحقق:** `python3 -m unittest discover -s tools/tests` (120 اختبارًا) و`python3 tools/check_strings.py .`. لم يعمل CI على هذه الرقعة بعد.

### التسليم 2026-12-26: العداد العائم وبلاطة الإعدادات السريعة (patch على `a20b8f1`)

- **الطريقة:** `git format-patch`، تُطبَّق بـ`git am`.
- **القرار:** `docs/DECISIONS/0017`. ثلاثة أذونات في قائمة صريحة، وبلا `POST_NOTIFICATIONS`.
- **محذوفة (0):** لا شيء.
- **التحقق:** اختبارات Python والفحوص السبعة و42 اختبارًا لطبقة المجال. **لم يُنفَّذ:** بناء Gradle ولا lint ولا أي اختبار على جهاز.

### التسليم 2026-12-25: user.db على Room وعدّاد بزر واحد (patch على `bbab480`)

- **الطريقة:** `git format-patch`، تُطبَّق بـ`git am`.
- **قبل أن يمر CI:** شغّل `deps-verification` على الفرع وأضف الملف الناتج، وأضف `core/data/schemas/` الذي يولّده البناء.
- **محذوفة (0):** لا شيء.
- **التحقق:** 95 اختبار Python والفحوص الستة و22 اختبارًا لطبقة المجال. **لم يُنفَّذ:** بناء Gradle ولا Room ولا أي اختبار على جهاز.

### التسليم 2026-12-24: Phase 1 البند 1، أداة بناء المحتوى (patch على `0e05940`)

- **الطريقة:** `git format-patch`، تُطبَّق بـ`git am`.
- **جديدة (4):** `tools/build_content.py`، `tools/tests/test_build_content.py`، `docs/DATABASE.md`، `docs/SPIKE_ROOM_PREBUILT_DB.md`.
- **معدّلة (6):** `tools/check_contracts.py`، `content/schema/content.schema.json` (اسم الأداة في وصفين فقط)، `.github/workflows/ci.yml`، `docs/STATUS.md`، `CLAUDE_CHANGELOG.md`، `docs/CHANGES.md`.
- **محذوفة (0):** لا شيء.
- **التحقق:** 95 اختبار Python والفحوص الستة على لينكس. **لم يُنفَّذ:** CI، ولا أي شيء على Room أو على جهاز.

### التسليم 2026-12-23: البند 6، عيّنة الخطوط وقرار B3 المبدئي (patch على `de122fd`)

**جديدة:** `core/domain/src/main/kotlin/com/rafiq/app/core/domain/Digits.kt`، `core/domain/src/test/kotlin/com/rafiq/app/core/domain/DigitsTest.kt`، `app/src/androidTest/java/com/rafiq/app/SpecimenScreenshotTest.kt`، `docs/DECISIONS/0010-b3-fonts-and-digits.md`.
**معدّلة:** `Fonts.kt`، `Type.kt`، `SpecimenScreen.kt`، ملفات النصوص الثلاثة، `ci.yml`، `tools/ci_emulator_test.sh`، `CLAUDE_CHANGELOG.md`، ووثائق `docs/`.
**محذوفة:** لا شيء.
**التطبيق:** `git switch -c apply/item6` ثم `git am <ملف الـpatch>` (بدل خطوات ZIP).
**لم يُتحقق منه:** البناء، وlint، واختبارات المحاكي، وشكل الخطوط على أي جهاز.

### التسليم 2026-12-19 (ز): إصلاح فشل بدء CI (علامات تعارض دمج في ci.yml)

- **الأساس:** `main` عند `28dc936` (لم يتغير على GitHub منذ الفحص؛ الدفع إلى GitHub مرفوض في هذه الجلسة؛ التسليم ZIP).
- **ما حدث:** run [50383112683](https://github.com/Shahbour2000/rafiq-app/actions/runs/50383112683) فشل خلال ثوانٍ بلا وظائف ولا سجلات. السبب: بقاء `<<<<<<< HEAD` / `=======` / `>>>>>>> dcc78bd` في `.github/workflows/ci.yml` (السطور 204–207) بعد الدمج اليدوي. لذلك **لم تُترجَم اختبارات اللغة الجديدة ولم تُشغَّل بعد**.
- **الإصلاح:** حذف العلامات مع إبقاء سطر ملخص الاستمرارية (جانب HEAD كان فارغًا). تقوية `tools/check_workflows.py` لتُبلغ عن العلامات وعن YAML غير القابل للقراءة برسالة واضحة بدل traceback + 3 اختبارات وحدة.
- **تنبيه:** الملفان `docs/DO-NOT-COMMIT-*` دُفعا إلى المستودع رغم اسمهما؛ أُضيفا إلى `DELETION_LIST.md` §C (27 و28). هذا الـZIP لا يحوي أي patch أو checksum.
- **إن كان دمجك المحلي ما زال قيد التنفيذ:** أكمله أولًا ثم طبّق الـZIP. الإصلاح الأدنى بيدك: احذف أسطر العلامات الثلاثة فقط من `ci.yml` وأبقِ السطر بينها.
- **لم يتغير:** كود الإنتاج، الخطة v0.3.10، اختبارات اللغة. لم يبدأ Phase 1.

#### معدّلة (UPDATED)
- `.github/workflows/ci.yml`، `tools/check_workflows.py`، `tools/tests/test_checks.py`
- `CLAUDE_CHANGELOG.md`، `docs/CHANGES.md`، `docs/COMPLETION_REPORT.md`، `docs/DELETION_LIST.md`، `docs/PHASE0_PROGRESS.md`، `docs/DECISIONS/0009-api34-language-switch-test-failure.md`
#### جديدة (NEW)
- `docs/DELIVERY_MANIFEST_2026-12-19.md`

---

### التسليم 2026-12-18 (و): اختبارات تبديل اللغة عبر الواجهة والبقاء بعد قتل العملية + دليل التحقق اليدوي

- **الأساس:** `main` عند `07bde5970508a0354757a2723beb07651d332fc4` (دمج PR #1 و#2 من جلسة أخرى بعد التسليم هـ). CI على هذا الأساس أخضر: run [50327002822](https://github.com/Shahbour2000/rafiq-app/actions/runs/50327002822) (خمس مهام بينها API 35 وlint). الدفع إلى GitHub مرفوض في هذه الجلسة؛ التسليم ZIP.
- **ملاحظة تطبيق:** في تسليم (هـ) وُضع ملف `.patch` وملف `SHA256SUMS (1).txt` داخل `docs/` وصارا في المستودع. **لا تضع هذين في المستودع هذه المرة**؛ هما للتحقق من الـZIP فقط. أُضيفا إلى `DELETION_LIST.md` §C (25 و26).
- **كود جديد (لم يُترجَم ولم يُشغَّل؛ CI هو أول مترجم):** `LanguageSelectionUiTest` (ينقر خيارات الواجهة الفعلية ويتحقق من اللغة والاتجاه واتجاه النافذة والتحديد)، `LanguagePersistenceInstrumentedTest` (طوران مع `force-stop` بينهما)، `LanguageTestSupport`، تعديل `tools/ci_emulator_test.sh` (يستثني الصنف من Gradle ويشغّل الطورين بـadb، ويفشل إن غاب المؤشر) وخطوة في `ci.yml` تضيف الملخص. تبعية جديدة واحدة بإصدار تحدده الـBOM: `ui-test-junit4` (androidTest فقط).
- **لماذا بلا سؤال لك:** الفجوتان G1 وG2 في `DECISIONS/0009` فجوتان في الدليل على متطلب موجود (A-0.2)، والتبعية أصغر خيار موثوق (جدول البدائل في 0009 تحديث f).
- **لم يتغير:** كود الإنتاج، الخطة v0.3.10. لم يبدأ Phase 1.
- **تنبيه ترتيب:** شغّل `deps-verification` **بعد** دمج هذا التسليم (وبعد أن يكون CI أخضر)، كي يشمل `ui-test-junit4`.
- **دليل يدوي جديد:** `docs/MANUAL_LANGUAGE_VERIFICATION.md` + `tools/manual/language_evidence.sh` (لم يُشغَّل على جهاز).

#### جديدة (NEW)
- `app/src/androidTest/java/com/rafiq/app/LanguageSelectionUiTest.kt`
- `app/src/androidTest/java/com/rafiq/app/LanguagePersistenceInstrumentedTest.kt`
- `app/src/androidTest/java/com/rafiq/app/LanguageTestSupport.kt`
- `docs/MANUAL_LANGUAGE_VERIFICATION.md`
- `tools/manual/language_evidence.sh`
- `docs/DELIVERY_MANIFEST_2026-12-18_f.md`

#### معدّلة (UPDATED)
- `app/build.gradle.kts`، `gradle/libs.versions.toml` (تبعية الاختبار)
- `tools/ci_emulator_test.sh`، `.github/workflows/ci.yml` (سطر ملخص)
- `docs/DECISIONS/0009-api34-language-switch-test-failure.md` (تحديث f)، `docs/PHASE0_PROGRESS.md`، `docs/COMPLETION_REPORT.md`، `docs/DELETION_LIST.md` (§C)، `docs/PHASE0_OWNER_ACTIONS.md`، `docs/CHANGES.md`، `CLAUDE_CHANGELOG.md`

---

### التسليم 2026-12-18 (هـ): التحقق المستقل من Update D وتحديث سجلات Phase 0 (توثيق فقط)

- **الأساس:** `main` عند `b5055561a8cc1616507e3351559415f1e5bf4331` (تحقّقت من المستودع الحي ومن مطابقة اللقطة المرفوعة له بايتًا ببايت). الدفع إلى GitHub مرفوض في هذه الجلسة؛ التسليم ZIP + patch.
- **الدليل:** run [50296528089](https://github.com/Shahbour2000/rafiq-app/actions/runs/50296528089): الوظائف الأربع ناجحة؛ على API 26 وAPI 34 نُفِّذ اختبار واحد (0 فشل، 0 تخطٍّ) على Android 8.0.0 وAndroid 14. لم أستطع تنزيل artifacts (حظر شبكة) فلم أقرأ logcat.
- **التدقيق:** لا عيب مُتحقَّق في الاختبار ولا في `LanguageSwitcher`؛ فجوات G1–G6 موثَّقة في `DECISIONS/0009` (أهمها: النقر على واجهة `ShellScreen` غير مختبر آليًا، والبقاء بعد قتل العملية غير مختبر، ومسار حفظ API 26–32 لا يغطيه إلا محاكي Android 8 يدويًا). **لا تعديل كود.**
- **تصحيح وثائق:** سطر S5 في `EXECUTION_GUIDE.md` قال إن debug يضيف لاحقة للمعرّف؛ `app/build.gradle.kts` لا يضيفها (`com.rafiq.app`).
- **الحالة:** T-0.1 مُحقَّق؛ A-0.2 جزئي (الآلي ناجح، اليدوي لم يُنفَّذ)؛ A-0.3 وT-0.3 وA-0.1 معلّقة بالمالك. **Phase 0 غير مكتمل. لم يبدأ Phase 1.**
- **حذف يدوي معلّق:** 22 مسارًا في `docs/DELETION_LIST.md` + اثنان مقترحان (القسم C: checksums التسليم d). لم يُحذف شيء.

#### جديدة (NEW) — 2
- `docs/PHASE0_OWNER_ACTIONS.md` — ما تبقّى بيدك بخطوات دقيقة وما يُعاد دليلًا (يشمل إجراء A-0.1 الذي كان معلّقًا)
- `docs/DELIVERY_MANIFEST_2026-12-18.md` — قائمة تسليم هذا الـZIP

#### معدّلة (UPDATED) — 6
- `docs/PHASE0_PROGRESS.md` — صف run 50296528089 (التاريخ القديم محفوظ)، حالات البنود والمعايير، المهمة التالية
- `docs/COMPLETION_REPORT.md` — سجل التسليمات والحالة الحالية
- `docs/DECISIONS/0009-api34-language-switch-test-failure.md` — الحالة + تحديث (هـ): الدليل والتدقيق والفجوات
- `docs/DELETION_LIST.md` — إعادة التحقق عند b505556 + القسم C
- `docs/EXECUTION_GUIDE.md` — تصحيح سطر واحد (معرّف debug)
- `docs/CHANGES.md` — هذا القسم

---

### التسليم 2026-12-16 (د): إصلاح دورة حياة اختبار تبديل اللغة (run 49790499545)

- **الأساس:** `main` عند `8677d4fcbbd20347aed05804018cea3b2e696b13` (تحقّقت). لم أكتب على GitHub (403)؛ ZIP.
- **ما أثبته run 49790499545:** تبديل اللغة نفسه يعمل على API 26 و34 (ar ثم en، وActivity جديدة بالإنجليزية، وAppCompat والنظام متطابقان على 34). الفشل الحالي في الاختبار: `Cannot run onActivity since Activity has been destroyed already` بعد استخدام `ActivityScenario` الأول بعد إطلاق الثاني وإغلاقه. لا تغيير في كود الإنتاج؛ لا مشكلة `en`/`en-US`.
- **الإصلاح:** اختبار يعتمد `ActivityLifecycleMonitorRegistry` (RESUMED، خيط رئيسي)، لقطات ثابتة، scenario واحد مع `recreate()`، إثبات اختلاف هوية الـActivity الجديدة، والرجوع إلى العربية، وتنظيف لا يمس scenario.
- **الحالة:** كُتب ولم يُترجَم ولم يُشغَّل في CI. A-0.2 غير مُحقَّق. Phase 0 غير مكتمل.
- **حذف يدوي معلّق:** probe (12) + مستندات مكررة داخل `docs/` — 22 مسارًا في `docs/DELETION_LIST.md` وفي ملف الحذف المسلَّم.

#### جديدة (NEW) — 1
- `docs/DELIVERY_MANIFEST_2026-12-16_d.md` — قائمة تسليم هذا الـZIP

#### معدّلة (UPDATED) — 6
- `app/src/androidTest/java/com/rafiq/app/LanguageSwitchInstrumentedTest.kt` — إعادة كتابة لدورة حياة آمنة: سجل دورة الحياة على الخيط الرئيسي، لقطات ثابتة، scenario واحد + recreate، إثبات هوية الـActivity الجديدة، رجوع للعربية
- `docs/CHANGES.md` — قسم هذا التسليم
- `docs/COMPLETION_REPORT.md` — التقرير القانوني (تاريخ Updates a–d)
- `docs/DECISIONS/0009-api34-language-switch-test-failure.md` — تحديث d: ما أثبته Update C، سبب Activity المدمّرة، الإصلاح
- `docs/DELETION_LIST.md` — قائمة الحذف القانونية (22 مسارًا)
- `docs/PHASE0_PROGRESS.md` — صف run 49790499545 وتحديث الحالة

---

### التسليم 2026-12-16 (ج): إعادة كتابة اختبار تبديل اللغة بعد فشل API 34 (run 49786279677)

- **الأساس:** `main` عند `0c085b22fb18f85d9fe5004b0521bb2f4a6d56f2` (تحقّقت). لم أكتب على GitHub (403)؛ ZIP.
- **ما أثبتته نتائج run 49786279677:** API 26 PASS؛ API 34 FAIL: بعد طلب `en` بقي نظام `LocaleManager` على `ar` 10.5 ث (`polls=200`) ⇒ فرضية السباق الزمني **مرفوضة**. واجهة الإنجليزية على API 34 لم تُفحص.
- **السبب المرجّح (غير مُتحقَّق):** الاختبار القديم بدّل اللغة دون Activity حيّة؛ AppCompat على API 33+ يتجاهل الاستدعاء صامتًا حينها. فرضية `en`/`en-US` غير مدعومة بالأدلة؛ لم يُغيَّر `resources.properties`. التفاصيل في `DECISIONS/0009`.
- **الحالة:** كُتب ولم يُترجَم ولم يُشغَّل في CI. A-0.2 غير مُحقَّق. Phase 0 غير مكتمل.
- **مستندات مكررة:** `docs/COMPLETION_REPORT (1).md` و`docs/DELETION_LIST (1).md` وأربعة ملفات `*.sha256` داخل `docs/` زائدة؛ حذفها يدوي (`docs/DELETION_LIST.md` §B). التقرير وقائمة الحذف القانونيان في `docs/`.

#### جديدة (NEW) — 1
- `docs/DELIVERY_MANIFEST_2026-12-16_c.md` — قائمة تسليم هذا الـZIP

#### معدّلة (UPDATED) — 7
- `.github/workflows/ci.yml` — يطبع LocaleConfig المُولَّد وإعدادات موارد الـAPK في ملخص المهمة
- `app/src/androidTest/java/com/rafiq/app/LanguageSwitchInstrumentedTest.kt` — إعادة كتابة: تبديل من Activity حيّة، تأكيدات ar/en/جديدة/ذهاب وعودة، تشخيص كامل لكل خطوة، تنظيف مستقل
- `docs/CHANGES.md` — قسم هذا التسليم
- `docs/COMPLETION_REPORT.md` — التقرير القانوني المحدَّث (يحل محل النسخ القديمة)
- `docs/DECISIONS/0009-api34-language-switch-test-failure.md` — الأدلة من run 49786279677، الفرضيات (المرفوضة/المرجّحة)، التغييرات
- `docs/DELETION_LIST.md` — قائمة الحذف القانونية (probe + مستندات مكررة)
- `docs/PHASE0_PROGRESS.md` — صف run 49786279677 وحالة A-0.2

---

### التسليم 2026-12-16 (ب): تشخيص فشل API 34 + أدوات التحقق اليدوية

- **الأساس:** `main` عند `4045407005ec28f12e54feb8e8c0072b57a08c70` (تحقّقت). **لم أكتب على GitHub مباشرة** (403)؛ التسليم ZIP.
- **نتائج التشغيل السابق** (49781269153، من واجهة GitHub العامة): checks PASS، build+unit PASS، API 26 PASS، **API 34 FAIL** (السبب غير معروف: الـannotations العامة لا تحوي التأكيد). لا يُعاد كتابة هذه النتائج كأنها نجحت.
- **هذا التسليم لم يُشغَّل بعد في CI.** تعديلات Kotlin لم تُترجَم. الحالة: كُتب وفُحصت الأدوات محليًا (50 اختبارًا OK).
- **حذف probe ما زال معلّقًا يدويًا** (`DELETION_LIST.md`).

#### جديدة (NEW) — 5
- `.github/workflows/deps-verification.yml` — workflow يدوي: توليد verification-metadata.xml من التنزيل الفعلي
- `.github/workflows/fonts-fetch.yml` — workflow يدوي: تنزيل الخطوط المرشحة ونصوص OFL مع SHA-256 (لا يضمّن شيئًا)
- `docs/DECISIONS/0009-api34-language-switch-test-failure.md` — سجل فشل API 34: وقائع، فرضية، تغييرات
- `docs/DELIVERY_MANIFEST_2026-12-16_b.md` — قائمة تسليم هذا الـZIP
- `tools/ci_junit_summary.py` — ملخص الاختبارات المنفَّذة والفاشلة مع نص التأكيد

#### معدّلة (UPDATED) — 7
- `.github/workflows/ci.yml` — يرفع تشخيصات المحاكي دائمًا + ملخص JUnit
- `app/src/androidTest/java/com/rafiq/app/LanguageSwitchInstrumentedTest.kt` — رسائل تأكيد بالحالة الفعلية + انتظار شرطي لـLocaleManager (API 33+)؛ التأكيدات نفسها
- `docs/CHANGES.md` — قسم هذا التسليم
- `docs/DECISIONS/0008-ci-plugin-resolution-failure.md` — تحديث: التشغيل اللاحق نجح؛ السبب غير مُثبَت
- `docs/PHASE0_PROGRESS.md` — نتائج التشغيل 49781269153 مفصولة + حالة محدّثة
- `tools/ci_emulator_test.sh` — يحفظ السجلات وlogcat وحالة adb وتقارير JUnit
- `tools/tests/test_ci_helpers.py` — اختباران لملخص JUnit

---

### التسليم 2026-12-16: إصلاح تشخيص CI + إكمال عقود Phase 0 والنماذج

- **النوع:** ZIP يحوي الملفات الجديدة والمعدّلة فقط (لا حذف داخله). الأساس: `main` عند `17d764730d3b053e570426925b6660b3ec4474a2`.
- **الحالة:** كُتب وفُحص محليًا (48 اختبار أدوات + `check_*` = 0 مشكلة). **لم يُبنَ ولم يُشغَّل على Gradle أو جهاز.** run 49647333950 فشل؛ سببه الجذري غير مُثبَت (`DECISIONS/0008`).
- **حذف معلّق يدويًا (لم يُنفَّذ):** `.github/workflows/toolchain-probe.yml` و`tools/toolchain-probe/` (11 ملفًا) — القائمة الكاملة في `DELETION_LIST.md` المسلَّم بجانب الـZIP. هذا يصحّح الادعاء السابق بأنها حُذفت.

#### جديدة (NEW) — 51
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

#### معدّلة (UPDATED) — 8
- `.github/workflows/ci.yml` — بوابة حلّ المكوّنات قبل البناء + خطوة العقود + jsonschema
- `docs/CHANGES.md` — سجل التسليمات (قسم هذا التسليم + تصحيح حالة probe)
- `docs/DECISIONS/0005-pre-phase0-closure-resolutions.md` — تصحيح صف Kotlin في R18
- `docs/PHASE0_PROGRESS.md` — حالة Phase 0 بـPASS/FAIL/BLOCKED/NOT RUN
- `docs/PRE_IMPLEMENTATION_FINAL_CLOSURE.md` — تصحيح: حذف probe معلّق لا منفّذ
- `gradle.properties` — مهلات وإعادة محاولة لتنزيل الاعتماديات
- `tools/ci_annotate.py` — التقاط كتلة «What went wrong» كاملة
- `tools/tests/test_ci_helpers.py` — اختبارات الملتقط الجديد

---

### التسليم Phase 0 — المرحلتان 1 و2 (2026-12-15): بيئة التحقق، إزالة probe، الهيكل والأدوات

- **النوع:** بدء تنفيذ Phase 0 بتفويض المالك. الخطة v0.3.10 لم تُعدَّل. لا Phase 1.
- **الأساس:** `main` عند `ba53511c9681fd1b523785f513a5e88f5023a1f5`.
- **الطريقة:** ZIP (كتابة GitHub مرفوضة 403). **لم يُبنَ شيء بعد على GitHub**: كل ما هو Kotlin/Gradle 🟡 «كُتب ولم يُتحقق» حتى أول تشغيل CI؛ أدوات Python مُختبرة محليًا (41 اختبارًا).
- **السجل:** `docs/PHASE0_PROGRESS.md` (يُحدَّث كل مرحلة؛ فيه المهمة التالية).
- **ملاحظة تنفيذ:** بعد تطبيق الحزمة يعمل `ci.yml` على كل دفع؛ شرط الدمج «✅ في Actions».

#### الملفات الجديدة (NEW) — 57
- `.gitattributes`
- `.github/workflows/ci.yml`
- `.gitignore`
- `README.md`
- `app/build.gradle.kts`
- `app/src/androidTest/java/com/rafiq/app/LanguageSwitchInstrumentedTest.kt`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/com/rafiq/app/LanguageSwitcher.kt`
- `app/src/main/java/com/rafiq/app/MainActivity.kt`
- `app/src/main/java/com/rafiq/app/ShellScreen.kt`
- `app/src/main/java/com/rafiq/app/SpecimenScreen.kt`
- `app/src/main/res/drawable/ic_launcher_foreground.xml`
- `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`
- `app/src/main/res/resources.properties`
- `app/src/main/res/values-ar/strings.xml`
- `app/src/main/res/values/colors.xml`
- `app/src/main/res/values/specimen_samples.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/res/values/themes.xml`
- `app/src/main/res/xml/data_extraction_rules.xml`
- `app/src/main/res/xml/full_backup_content.xml`
- `build.gradle.kts`
- `core/data/build.gradle.kts`
- `core/data/src/main/AndroidManifest.xml`
- `core/designsystem/build.gradle.kts`
- `core/designsystem/src/main/AndroidManifest.xml`
- `core/designsystem/src/main/kotlin/com/rafiq/app/core/designsystem/Colors.kt`
- `core/designsystem/src/main/kotlin/com/rafiq/app/core/designsystem/Fonts.kt`
- `core/designsystem/src/main/kotlin/com/rafiq/app/core/designsystem/Spacing.kt`
- `core/designsystem/src/main/kotlin/com/rafiq/app/core/designsystem/Theme.kt`
- `core/designsystem/src/main/kotlin/com/rafiq/app/core/designsystem/Type.kt`
- `core/domain/build.gradle.kts`
- `core/domain/src/main/kotlin/com/rafiq/app/core/domain/LanguageChoice.kt`
- `core/domain/src/test/kotlin/com/rafiq/app/core/domain/LanguageChoiceTest.kt`
- `docs/DECISIONS/0006-phase0-implementation-decisions.md`
- `docs/FONT_SPECIMEN.md`
- `docs/PHASE0_PROGRESS.md`
- `gradle.properties`
- `gradle/libs.versions.toml`
- `gradle/wrapper/gradle-wrapper.jar`
- `gradle/wrapper/gradle-wrapper.properties`
- `gradlew`
- `gradlew.bat`
- `settings.gradle.kts`
- `shared/contracts/build.gradle.kts`
- `tools/apk_size_report.py`
- `tools/check_contrast.py`
- `tools/check_manifest.py`
- `tools/check_modules.py`
- `tools/check_strings.py`
- `tools/check_strings_allowlist.txt`
- `tools/check_workflows.py`
- `tools/ci_annotate.py`
- `tools/ci_emulator_test.sh`
- `tools/tests/test_check_strings.py`
- `tools/tests/test_checks.py`
- `tools/tests/test_ci_helpers.py`

#### الملفات المعدّلة (MODIFIED) — 5
- `docs/CHANGES.md`، `docs/EXECUTION_GUIDE.md`، `docs/QUICK_START.md`، `docs/PRE_IMPLEMENTATION_FINAL_CLOSURE.md` (القسم 12: دليل نجاح probe)، `docs/DECISIONS/0005-pre-phase0-closure-resolutions.md` (R18)

#### ⚠ حذف مطلوب يدويًا — لم يُنفَّذ بعد (12 ملفًا؛ probe المؤقت بعد حفظ دليله)
> **تصحيح (2026-12-16):** هذا التسليم كان يقصد حذفها لكن الـZIP لا يحذف شيئًا، وقد تأكدتُ من GitHub أنها **ما زالت موجودة** عند `17d7647`. الحذف **معلّق ويُنفَّذ يدويًا** (القائمة الكاملة في `DELETION_LIST.md` المسلَّم بجانب التسليم التالي).
- `.github/workflows/toolchain-probe.yml`
- `tools/toolchain-probe/README.md`
- `tools/toolchain-probe/app/build.gradle.kts`
- `tools/toolchain-probe/app/src/main/AndroidManifest.xml`
- `tools/toolchain-probe/app/src/main/java/probe/toolchain/ProbeActivity.kt`
- `tools/toolchain-probe/app/src/main/res/resources.properties`
- `tools/toolchain-probe/app/src/main/res/values-ar/strings.xml`
- `tools/toolchain-probe/app/src/main/res/values/strings.xml`
- `tools/toolchain-probe/app/src/test/java/probe/toolchain/ProbeTest.kt`
- `tools/toolchain-probe/build.gradle.kts`
- `tools/toolchain-probe/gradle.properties`
- `tools/toolchain-probe/settings.gradle.kts`
  ```powershell
  git rm -r tools/toolchain-probe
  git rm .github/workflows/toolchain-probe.yml
  ```

---

### التسليم 2026-12-15 (ب): إصلاح فشل `toolchain-probe` (run 49517688711)

- **النوع:** إصلاح مشروع الفحص المؤقت فقط. لا كود تطبيق. الخطة لم تُعدَّل. Phase 0 لم يبدأ.
- **الأساس:** `main` عند `32eb4d76e03d8244e34749a6688a58e55a3d730f`.
- **الطريقة:** ZIP (كتابة GitHub مرفوضة 403). **الحالة: أُصلح ولم يُتحقق**؛ يحتاج تشغيلًا جديدًا (انظر `QUICK_START`).

#### الملفات المعدّلة (MODIFIED) — 5
- `tools/toolchain-probe/app/build.gradle.kts` (compileSdk 37.1)
- `.github/workflows/toolchain-probe.yml` (خطوة تحقق/تثبيت منصة SDK، رفع تقارير الفشل)
- `docs/PRE_IMPLEMENTATION_FINAL_CLOSURE.md` (القسم 11 والتحديث في الأعلى)
- `docs/DECISIONS/0005-pre-phase0-closure-resolutions.md` (تصحيح compileSdk)
- `docs/CHANGES.md`

لا ملفات جديدة ولا محذوفة.

---

### التسليم 2026-12-15: الإغلاق النهائي قبل التنفيذ (`DECISIONS/0005` R17)

- **النوع:** توثيق + مشروع فحص سلسلة مؤقت (`tools/toolchain-probe/`، ليس كود تطبيق) + workflow لفحص السلسلة. **الخطة لم تُعدَّل. Phase 0 لم يبدأ.**
- **الأساس:** `main` عند `b3d9994a952d05521845e581ec2b89097309e5b3`.
- **الطريقة:** ZIP (كتابة GitHub مرفوضة 403 من بيئتي). **لا CI** على الدفع قبل Phase 0؛ شرط الدمج فحصك المحلي.
- **الملخص:** `docs/PRE_IMPLEMENTATION_FINAL_CLOSURE.md`.

#### الملفات الجديدة (NEW) — 13
- `docs/PRE_IMPLEMENTATION_FINAL_CLOSURE.md`
- `.github/workflows/toolchain-probe.yml`
- `tools/toolchain-probe/` (11 ملفًا، مذكورة في الملخص القسم 9)

#### الملفات المعدّلة (MODIFIED) — 6
- `docs/CHANGES.md`، `docs/EXECUTION_GUIDE.md`، `docs/QUICK_START.md`، `docs/DECISIONS/0005-pre-phase0-closure-resolutions.md`، `docs/FINAL_AUDIT_REPORT.md`، `docs/FINAL_CLOSURE_REPORT.md` (استبدال مرجع التقرير المحذوف فقط)

#### الملفات المحذوفة (DELETED) — 1
- `docs/VERIFICATION_REPORT.md` (دُمج في الملخص)
  ```powershell
  git rm docs/VERIFICATION_REPORT.md
  ```

---

### التسليم 2026-12-14: الإغلاق الهندسي قبل Phase 0 (`DECISIONS/0005`)

- **النوع:** توثيق فقط. لا كود Android ولا مشروع Gradle ولا APK. **خطة v0.3.10 لم تُعدَّل.** لا مفاتيح ولا أسرار.
- **الأساس:** `main` عند commit `9bb87014fff7bf68adf62e38c7ed267d8baccf5e` (فُحص على GitHub في 2026-12-14؛ لا commit أحدث).
- **الطريقة:** ZIP (كتابة GitHub المباشرة لم تُختبر ولم تُنشأ commits تجريبية، 0004).
- **السبب:** حسم نتائج تقرير التحقق السابق (26 بندًا) وإصلاح الوثائق: سير Git، بيئة Android 8، إصدارات الأدوات، التوقيع، الأسرار، CI، الوحدات، تصحيح A-0.3.

#### الملفات الجديدة (NEW) — 2
- `docs/DECISIONS/0005-pre-phase0-closure-resolutions.md`
- `docs/VERIFICATION_REPORT.md`

#### الملفات المعدّلة (MODIFIED) — 8
- `docs/EXECUTION_GUIDE.md` (سجل التحديثات، 1-ب، 2، 4-أ/ب/ج/د/هـ، 5-أ/ج، 7 وسوم، 9-أ، 9-هـ، 9-و، 9-ز، 11-ج T-0.2/T-0.3، 11-د، 11-و، تذييل)
- `docs/QUICK_START.md` (سياسة التسليم، الاستنساخ، فرع apply وCI)
- `docs/PRE_PHASE0_CHECKLIST.md` (شرط الدخول، Android 8، A-0.3)
- `docs/CHANGES.md` (هذا السجل وخطوات التطبيق)
- `docs/DECISIONS/0001-delivery-and-ci-workflow.md`، `docs/DECISIONS/0003-closure-decisions.md` (رأسا «محدَّث»)
- `docs/FINAL_CLOSURE_REPORT.md`، `docs/FINAL_AUDIT_REPORT.md` (رأسا «محدَّث» وتصحيح الأعداد)

#### الملفات المحذوفة (DELETED) — 1
- `FINAL_CLOSURE_REPORT.md` (في **جذر** المستودع؛ نسخة مكررة طابقت `docs/FINAL_CLOSURE_REPORT.md` بالبصمة وقت الفحص. تحذفه أنت.)
  ```powershell
  git rm "FINAL_CLOSURE_REPORT.md"
  ```

#### ما تُرك دون تغيير عمدًا
`Rafiq - Project Plan v0.3.10.md` (مجمّدة، تصحيحاتها النصية مسجّلة في 0005 R14)، `0002` و`0004`، وكل الخطط القديمة.

#### الاختبارات
نُفِّذ في بيئتي (لينكس): فحوص نصية وروابط المسارات، فحص أسرار بأنماط الدليل على الملفات، واختبار خطّاف pre-commit على مستودع تجريبي (6 حالات)، وسلامة الـZIP. **لم يُنفَّذ:** كل شيء على Windows/PowerShell/Android Studio/Gradle/ADB/المحاكي/CI/keytool/apksigner. التفصيل في `docs/VERIFICATION_REPORT.md`.

---

### التسليم 2026-12-13 (ب): المستودع عام، وتنظيف التكرار، وتجهيز تسليم محادثة البرمجة

- **النوع:** توثيق فقط. لا كود ولا APK. **خطة v0.3.10 لم تُعدَّل** ولا قرارات 0001 إلى 0003 (تصحيح وصف المستودع فقط في 0001).
- **الأساس:** `main` عند commit `e7bd6a694f13caccf039296648e7d86c2946ba6d`.
- **الطريقة:** ZIP (تعذّرت الكتابة المباشرة من Claude: 403 مرتين قبل أن يصبح المستودع عامًا، ولم يُعَد اختبارها، وتعديل ملفات كبيرة عبر الأداة غير عملي). ملفات ZIP الجديدة والمعدّلة فقط، بمساراتها من جذر المستودع.

#### الملفات الجديدة (NEW) — 1
- `docs/DECISIONS/0004-public-repository-and-handoff.md`

#### الملفات المعدّلة (MODIFIED) — 5
- `docs/EXECUTION_GUIDE.md` (القسم 1-ب صف المستودع، 4-أ، 4-ب، 9-هـ فقرة الماسح، 9-ح البندان 4 و5)
- `docs/QUICK_START.md` (السطر الافتتاحي، القسم 0 صار `git clone`)
- `docs/PRE_PHASE0_CHECKLIST.md` (أُعيد تنظيمه: قرارات مؤكدة، موانع، ما ينفّذه Claude، ما تنفّذه أنت، معايير القبول)
- `docs/DECISIONS/0001-delivery-and-ci-workflow.md` (سطرا «الحقائق» و«ما كان معلّقًا»: عام بدل Private)
- `docs/CHANGES.md` (هذا السجل)

#### الملفات المحذوفة (DELETED) — 1
- `FINAL_CLOSURE_REPORT.md` (في **جذر** المستودع، نسخة مكررة. النسخة المعتمدة `docs/FINAL_CLOSURE_REPORT.md` تبقى دون تغيير.)
  ```powershell
  git rm "FINAL_CLOSURE_REPORT.md"
  ```

#### ما تُرك دون تغيير عمدًا
- `docs/DECISIONS/0003-closure-decisions.md` و`docs/FINAL_CLOSURE_REPORT.md` و`docs/FINAL_AUDIT_REPORT.md`: سجلات تاريخية تصف حالة 2026-12-13 قبل أن يصبح المستودع عامًا (ق-4 يعدّله 0004 دون تغيير نصه).
- الدليل 9 (حدود دقائق Actions للمستودعات الخاصة): نصيحة عامة لا وصف لهذا المستودع.
- الدليل 9-هـ (فحص الأسرار) والعبارات العامة عن المستودعات الخاصة.

#### الاختبارات
فحوص نصية فقط (بحث عن «Private/خاص»، مقارنة قبل/بعد، سلامة الـZIP). لم يُنفَّذ أي أمر Git أو PowerShell على Windows. أمر `git clone` وأمر `git rm` أعلاه لم يُجرَّبا هنا.

---

### التسليم 2026-12-13: إغلاق التوثيق (حزمة التوثيق v1.0، مرتبطة بخطة v0.3.10)

- **النوع:** توثيق فقط. لا كود Android ولا APK. **خطة v0.3.10 لم تُعدَّل.**
- **الطريقة:** ZIP **كامل** (`Rafiq-Documentation-Final.zip`) يحوي كل المستندات المعتمدة، لا الملفات المتغيرة فقط؛ لذلك يستبدل المحتوى بأكمله. طبّقه بنفس خطوات القسم أ (الفرق: لا محذوفات).
- **السبب:** تسجيل اعتماد الخطة وحساب GitHub، وحسم التعارضات C-1 إلى C-5 وF-09/F-14/F-24/F-26، وإزالة ما بقي معلّقًا أو متناقضًا.

#### الملفات الجديدة (NEW) — 2
- `docs/FINAL_CLOSURE_REPORT.md`
- `docs/DECISIONS/0003-closure-decisions.md`

#### الملفات المعدّلة (MODIFIED) — 6
- `docs/EXECUTION_GUIDE.md` (القسم 2، 1-ب، 4 عنوانه، 9-أ، 11-و، 15، سجل التحديثات، ملاحظة PowerShell 5.1)
- `docs/QUICK_START.md` (قسم 0 للمرة الأولى، الحساب)
- `docs/PRE_PHASE0_CHECKLIST.md` (الجزء 1 صار «أمر البدء فقط»)
- `docs/FINAL_AUDIT_REPORT.md` (حالات F-09/F-14/F-24/F-26، وسم §5 تاريخيًا)
- `docs/DECISIONS/0001-delivery-and-ci-workflow.md` (قسم «ما كان معلّقًا وحُسم»)
- `docs/CHANGES.md`

#### الملفات المحذوفة (DELETED) — 0

#### الاختبارات
فحوص نصية واتساق فقط، وفحص سلامة الـZIP. لم يُنفَّذ أي أمر PowerShell/keytool/adb/Gradle ولا CI ولا شيء على الهاتف أو Android 8. التفاصيل في `docs/FINAL_CLOSURE_REPORT.md`.

---

### التسليم 2026-12-12 (ب): مراجعة تكميلية محدودة

- **النوع:** توثيق فقط. لا كود Android ولا APK. **خطة v0.3.10 لم تُعدَّل، ومعيار Android 8 لم يُخفَّف.**
- **السبب:** استكمال أقسام الخطة التي لم تُقرأ بتفصيل (21.12، 22.13، Phase 10، 15، 24، 25، 28، 30)، وفصل ما يمنع البدء عمّا يُنجَز أثناء Phase 0 وعن معايير القبول، وحذف طلب إعادة تأكيد ZIP.
- **الطريقة:** ZIP يحوي الملفات المعدّلة فقط.

#### الملفات الجديدة (NEW) — 0
لا شيء.

#### الملفات المعدّلة (MODIFIED) — 5
- `docs/PRE_PHASE0_CHECKLIST.md` — أُعيدت كتابته في ثلاثة أجزاء (يمنع البدء / أثناء Phase 0 / القبول)، وحُذف بند تأكيد ZIP، ونُقل قرار Android 8 إلى «قبل A-0.2».
- `docs/EXECUTION_GUIDE.md` — تعديلات موضعية فقط: سجل التحديثات، القسم 2 (تحديد ما يمنع البدء)، القسم 8 (تنبيه النسخ والهوية)، 11-د (قواعد المخطط والأمان ومهمة Supabase الوثائقية)، 11-و (التوقيت)، القسم 13 (بندا Phase 4 وPhase 10).
- `docs/FINAL_AUDIT_REPORT.md` — حُذف طلب تأكيد ZIP من §5، وأُضيف الملحق م-1 إلى م-4.
- `docs/DECISIONS/0002-zip-primary-delivery.md` — سطر حالة: محسوم ولا يُطلب تأكيده. القرار نفسه دون تغيير.
- `docs/CHANGES.md` — هذا السجل، وحذف عبارة قديمة في القسم أ.

#### الملفات المحذوفة (DELETED) — 0
لا توجد ملفات محذوفة.

#### الاختبارات
| | الحالة |
| --- | --- |
| فحوص نصية واتساق بين الملفات السبعة | نُفّذت (قراءة وبحث نصي) |
| أي أمر PowerShell أو keytool أو ADB أو Gradle، وCI، وAPK، وHonor X7b، وAndroid 8 | **لم يُنفَّذ** |

---

### التسليم 2026-12-12 (أ): المراجعة الهندسية النهائية للدليل

- **النوع:** توثيق فقط. لا كود Android ولا ملفات تنفيذية. **خطة v0.3.10 لم تُعدَّل.**
- **السبب:** تدقيق شامل للدليل وتحصينه: ZIP أساسي، Git آمن، فحص أسرار، مفتاح التوقيع، حدود Actions، الاختبارات.
- **الطريقة:** ZIP (لا يوجد مستودع بعد).

#### الملفات الجديدة (NEW) — 3
- `docs/FINAL_AUDIT_REPORT.md` — تقرير التدقيق: النطاق، جدول المطابقة مع v0.3.10، 26 مشكلة وإصلاحها، التعارضات، الاختبارات، المصادر.
- `docs/PRE_PHASE0_CHECKLIST.md` — القائمة القصيرة لما قبل Phase 0.
- `docs/DECISIONS/0002-zip-primary-delivery.md` — ZIP هو الأساسي وPR خيار مستقبلي.

#### الملفات المعدّلة (MODIFIED) — 4
- `docs/EXECUTION_GUIDE.md` — الرأس والقواعد، 1-ب، 2، 4، 5 (ZIP)، 7 و8 (عناصر)، 9 كاملًا (Git الآمن، فحص الأسرار، التوقيع، Actions)، 10، 11 (بطاقات الاختبارات)، 12، 14، 15.
- `docs/QUICK_START.md` — إعادة كتابة لتتسق مع ZIP والـgit الآمن.
- `docs/CHANGES.md` — صار تراكميًا؛ أُضيف هذا التسليم، وبقي سجل 2026-12-11 أدناه.
- `docs/DECISIONS/0001-delivery-and-ci-workflow.md` — البندان 1 و2 موسومان بأن `0002` حلّ محلهما، وتصحيح مرجع «B9».

#### الملفات المحذوفة (DELETED) — 0
لا توجد ملفات محذوفة في هذا التسليم.

#### ملخص ما أُصلح
26 مشكلة (22 أُصلحت، 2 جزئيًا، 2 موسومة لتعذر التحقق). أهمها: فحص الأسرار الشامل قبل `git add` (Critical)، ترتيب `git pull` الآمن، فصل الأوامر المدمِّرة عن الافتراضية، عدم اعتبار إلغاء التثبيت حلًّا افتراضيًا، تصحيح أرقام GitHub Actions من الصفحات الرسمية، عدم الاعتماد على ماسح أسرار GitHub لمستودع خاص، وبطاقة لكل اختبار من اختبارات Phase 0.

#### الاختبارات
| | الحالة |
| --- | --- |
| أوامر Git (فحص الأسرار، `status --short`، `--ff-only`، `branch -d`، `update-index --chmod`) | **نُفّذت على مستودع تجريبي في بيئتي** (Git لينكس 2.43). لا تثبت عملها على Windows |
| فحوص نصية للاتساق على الدليل | نُفّذت في بيئتي |
| أي أمر PowerShell أو keytool أو ADB أو Gradle، وCI، وبناء APK، والتثبيت على Honor X7b | **لم يُنفَّذ** |

---

### التسليم 2026-12-11: تطبيق قرارات مراجعة الـBackend وسير العمل

- **النوع:** توثيق فقط. خطة v0.3.10 لم تُعدَّل.
- **الطريقة:** ZIP/ملفات منفصلة.
- **جديدة (2):** `docs/CHANGES.md`، `docs/DECISIONS/0001-delivery-and-ci-workflow.md`.
- **معدّلة (2):** `docs/EXECUTION_GUIDE.md`، `docs/QUICK_START.md`.
- **محذوفة (0):** لا شيء.
- ملاحظة: جعل هذا التسليم Pull Request أساسيًا؛ حلّ محله ZIP بقرار `0002`.
