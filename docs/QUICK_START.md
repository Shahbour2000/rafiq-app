# QUICK_START — استلام تسليم Claude وفتح Rafiq وبناؤه وتثبيته

> ملخص للاستخدام بعد إنجاز `docs/EXECUTION_GUIDE.md` (هو المرجع، وفيه التفاصيل والتحذيرات). **[معلّق]** = يُملأ من `docs/PROJECT_FACTS.md` عند التسليم. **لم يُنفَّذ أي أمر PowerShell/Gradle/ADB هنا بعد.**
> المشروع: `rafiq-app` (**عام Public**، ويبقى عامًا، قرار 0004) على الحساب `Shahbour2000` · المعرّف `com.rafiq.app` · هاتف الاختبار Honor X7b (CLK-LX2، Android 14، MagicOS 8.0) · **التسليم: كتابة مباشرة إلى GitHub إن أمكن، وإلا ZIP** (قرار 0004).

## 0. أول مرة فقط (قبل وجود مستودع محلي)
المستودع **موجود فعلًا** على GitHub وفيه حزمة التوثيق (راجع `git log` للحالة الحالية)، فلا تُنشئه من جديد ولا `git init`. انسخه إلى جهازك (الدليل 4-ب و9-أ) **[لم يُجرَّب على Windows]**:
```powershell
git clone https://github.com/Shahbour2000/rafiq-app.git C:\Dev\rafiq-app
```
⚠ المستودع **عام**: كل ما يُدفع إليه وتاريخه كله يراه الجميع. نفّذ فحص الأسرار (الدليل 9-هـ) قبل أي `git add`، وأول commit للكود يحوي `.gitignore` قبل أي ملف آخر.

## أ. تطبيق تسليم ZIP (الدليل 5-أ)
```powershell
cd C:\Dev\rafiq-app                       # [مثال] جذر المشروع: فيه settings.gradle.kts و gradlew.bat
git status                                # يجب أن يظهر: working tree clean، وأنت على main
git fetch; git status -sb                 # هل أنت behind؟ (إن كان المستودع مرتبطًا) ثم: git pull --ff-only
git switch -c apply/<تاريخ-موضوع>          # فرع التطبيق (ASCII فقط)
```
1. فُكّ الـZIP في مجلد **جديد فارغ خارج المشروع** (`C:\Dev\_incoming\<اسم>`)، وقارن قائمة ملفاته بـ`docs/CHANGES.md`.
2. تحقق من `MANIFEST.sha256` (الدليل 5-أ خطوة 5) ثم انسخ فوق الجذر: `Get-ChildItem -LiteralPath $src -Force | Copy-Item -Destination "C:\Dev\rafiq-app" -Recurse -Force`
3. **احذف الملفات المذكورة في قسم «محذوفة» في `CHANGES.md`** بـ`git rm "<المسار الكامل>"` (ZIP لا يحذف شيئًا). لا تحذف غير المذكور.
4. تحقق: `git status --short` ← `??` جديد، ` M` معدّل، `D` محذوف؛ الأعداد = `CHANGES.md` ولا مسار غريب.
5. **فحص الأسرار (الدليل 9-هـ) قبل `git add -A`**، ثم `git diff --cached --name-only` ثم `git commit`.
6. افحص محليًا (`git status` نظيف، مطابقة `CHANGES.md`، خطّاف الأسرار) ثم `git push -u origin apply/<...>` وجرّب. (لا CI قبل Phase 0؛ لا تنتظره.) إن نجح فحصك وتجربتك: `git switch main` ← `git merge --ff-only apply/<...>` ← `git branch -d apply/<...>` ← `git push`.
7. إن فشل: لا تدمج؛ `git switch main` يعيدك لحالة سليمة، وأرسل لي الخطأ.

## ب. وصّل الهاتف
وصّله بكابل بيانات، وضع «File transfer»، ووافق على «Allow USB debugging»:
```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"   # [مثال] تحقق من SDK Location؛ يزول بإغلاق PowerShell
& $adb devices -l            # يجب أن يظهر الهاتف بحالة device
```

## ج. افتح المشروع وابنِ وثبّت
1. Android Studio ← **Open** ← الجذر، وانتظر `BUILD SUCCESSFUL` في Gradle sync.
2. اختر الهاتف ثم ▶ **Run 'app'**، أو:
```powershell
.\gradlew.bat :app:installDebug      # [معلّق] اسم المهمة يؤكَّد عند التسليم
```
✅ تنتهي بـ`BUILD SUCCESSFUL` ويفتح التطبيق.
3. تثبيت يدوي لـAPK (مسار الملف **[معلّق]** حتى أول بناء). `-r` يحدّث فوق النسخة الحالية ويُبقي بياناتها:
```powershell
& $adb install -r "C:\Dev\rafiq-app\app\build\outputs\apk\debug\app-debug.apk"
```
4. **عند خطأ:** أرسل أول سطر `What went wrong` + لقطة الشاشة + ناتج `& $adb devices -l`. لا تُلغِ تثبيت التطبيق لحل مشكلة: يحذف بياناته (الدليل 8 و14).
5. **في النهاية:** `.\gradlew.bat --stop` لتحرير الذاكرة.

## د. تحذيرات قصيرة
- ⚠ لا تضف إلى Git أو ZIP أبدًا: `.jks` / `.keystore` / `.p12`، كلمات المرور، مفاتيح API، `local.properties`، `.env`. **لا تُدخل مفتاح التوقيع في GitHub Actions إطلاقًا.** الـCI للبناء والاختبار فقط، والتوقيع على جهازك.
- ⚠ ابدأ بـ`git status` و`git fetch` **قبل** أي `git pull`. لا `reset --hard` ولا `clean -fd` ولا `restore .` قبل نسخ المجلد احتياطيًا وقراءة ما سيضيع (الدليل 9-د).
- لا ترسل لي ZIP لمجلد المشروع كله (قد يحوي ملفات محلية مستثناة).
- كل ما سبق من أوامر PowerShell لم يُجرَّب بعد على جهازك.

## إجراء مالك واحد لإنتاج دليل السلسلة (اختياري قبل Phase 0، ويحسم E2 جزئيًا)
بعد تطبيق حزمة 2026-12-15 ودمجها: `git push origin HEAD:refs/heads/probe/toolchain`، ثم افتح Actions ← `toolchain-probe` وأرسل لي حالة المهمتين `build` و`emulator-api26` (✅/❌) ونص الخطأ إن وُجد. لا أسرار ولا مفاتيح. بعدها: `git push origin --delete probe/toolchain`. هذا لا يبدأ Phase 0 ولا يكتب كود تطبيق (0005 R17).
