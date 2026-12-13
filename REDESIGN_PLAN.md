<div dir="rtl" align="right">

# مخطط التحول الشامل وإعادة التصميم — **ظل / Zill** (`REDESIGN_PLAN.md` · الإصدار `2.0`)

> **حالة المرحلة:** `PHASE 0 — Audit & Blueprint (v2.0)` — لا تعديلات برمجية قبل اعتمادك الصريح على هذه النسخة.
> **الهوية الجديدة:** **`ظل`** (`Zill`)
> **الشعار اللفظي الصادق (بلا مبالغة):**
> - بالعربية: **`خصوصية بالتصميم. جاهز دون إنترنت.`**
> - بالإنجليزية: **`Private by design. Offline-Ready.`**
> *(أُزيل وعد `Untraceable / بلا أثر` لأن وجود خادم `Supabase` في وضع السحابة يعني بقاء بيانات وصفية مثل `IP` والتوقيت والحجم على طبقة النقل رغم التشفير الطرفي `E2EE`.)*

---

## 0. الحدود الهندسية الدقيقة (`Frozen Wire/Crypto/DB` مقابل `Audited Display Strings`)

لإزالة التعارض بين حماية البنية التحتية وخلو التطبيق من الاسم القديم ظاهرياً، نعتمد فصلاً صريحاً ومُتحقَّقاً منه بـ `git grep`:

### أ) ما يبقى مُجمَّداً حرفياً (لا يُمسّ نهائياً):
- **الحزمة وقاعدة البيانات والسحابة:** `com.app.sirajmessenger`، وجميع ملفات `core/database/` (`SirajDatabase.kt`, `SirajDaos.kt`, `SirajRoomEntities.kt`, `SirajStorage.kt`)، و`core/model/` (`SirajModels.kt`, `SirajFlagshipHelpers.kt`)، و`supabase/migrations/`.
- **ثوابت التشفير وبروتوكولات الشبكة (توافق الإصدارات):**
  - ثوابت `HKDF` و`AAD` في `SirajE2eeProtocol.kt` (`"Siraj-X3DH-v1-RootKey"`, `"Siraj-ChainRatchet-v1-NextChain"`, `"Siraj-ChainRatchet-v1-MsgKey"`, `"Siraj-SPK-v1:"`, `"Siraj-OfflineRoom-v1-Salt"`, `"Siraj-OfflineRoom-v1-AES256GCM"`).
  - بادئة التشفير `"ks5:"` ومفاتيح `Keystore` في `SirajCrypto.kt`.
  - اسم خدمة اكتشاف `LAN` في `LanRoomEngine.kt:434` (`serviceName = "Siraj|$roomCode|$safeName"`) لضمان استمرار التوافق مع الأجهزة المثبّتة.
  - أسماء حقول `Supabase` (`"peer_siraj_id"`) وصيغة استيراد النسخ الاحتياطية القديمة في `LocalBackupEngine.kt`.

### ب) النصوص الظاهرة للمستخدم داخل ملفات المنطق (تُحدَّث في `commit` معزول للنصوص فقط بعد مراجعة `git grep` دون مساس بالمنطق):
تم جردها فعلياً في المستودع:
- `SirajViewModel.kt`: `"مستخدم سراج"`، `"محادثة سراج"`، `"متصل عبر سحابة سراج"` ← **`ظل`**.
- `SirajCallForegroundService.kt` و`SirajCallEngine.kt`: اسم قناة الإشعارات `"مكالمات سراج الصوتية"` و`"مكالمة سراج"` ← **`ظل`**.
- `SirajCloudClient.kt`: رسائل الخطأ العربية للمستخدم والأسماء الافتراضية (`"معرّف ظل..."`، `"مجموعة ظل"`، `"مستخدم ظل"`).
- `LanRoomEngine.kt` (الأسماء العربية الافتراضية فقط: `"مستخدم ظل"`، `"غرفة ظل"`، `"مضيف ظل"`، `"ضيف ظل"` — مع إبقاء `serviceName = "Siraj|..."` دون تغيير).
- `SirajScreenshotRoastEngine.kt`: استبدال `"سراج"` بـ `"ظل"` في رسائل التحذير الساخرة مع الحفاظ على شرط `100` رسالة فريدة لاجتياز `SirajCallsAiUnitTest`.
- `LocalBackupEngine.kt`: رسالتا الخطأ العربيتان فقط (`L146`, `L150`) مع إبقاء محلل الـ `JSON` متوافقاً مع النسخ القديمة.

---

## 1. نظام التصميم النهائي لـ **ظل / Zill** (`Color · Typography · Accessibility · Naming`)

### 1.1 رموز الألوان الدلالية ومعالجة التباين (`WCAG`)

| الرمز الدلالي | الوضع الداكن (`Zill Dark`) | الوضع الفاتح (`Daylight Mist`) | وضع الخزينة (`Vault Atmosphere` — حصري للخزينة) |
| :--- | :--- | :--- | :--- |
| `background` | `#080A0E` | `#F6F7F9` | `#07060F` (داكن) / `#F6F5FC` (فاتح) |
| `surface` (بطاقات) | `#10141C` | `#FFFFFF` | `#110E1F` (داكن) / `#FFFFFF` (فاتح) |
| `elevated` (مدخلات) | `#171D28` | `#ECEFF4` | `#1B1530` (داكن) / `#EFEBFD` (فاتح) |
| `border` (البطاقات فقط) | `#FFFFFF` بنسبة `7%` (`0x12FFFFFF`) | `#0F172A` بنسبة `8%` (`0x140F172A`) | `#8B5CF6` بنسبة `22%` |
| **`inputBorder` (حقول الإدخال — `WCAG`)** | **`#FFFFFF` بنسبة `14%` (`0x24FFFFFF`)** في السكون، و**`#2DD4BF` بنسبة `75%`** عند التركيز | **`#0F172A` بنسبة `18%` (`0x2E0F172A`)** في السكون، و**`#0D9488`** عند التركيز | `#8B5CF6` بنسبة `38%` (سكون) / `85%` (تركيز) |
| `text` / `muted` | `#F3F4F6` / `#94A3B8` | `#0F172A` / `#475569` | `#F5F3FF` / `#A79AC8` (داكن) |
| `primary` / `primaryInk` | `#E2E8F0` بلاتين ناصع / `#080A0E` | `#0F172A` جرافيت داكن / `#F8FAFC` | `#8B5CF6` / `#FFFFFF` (داكن) · `#7C3AED` / `#FFFFFF` (فاتح) |
| `mint` (`E2EE` & `LAN`) | `#2DD4BF` (`Spectral Teal`) | `#0D9488` | `#2DD4BF` / `#0D9488` |
| `vaultAccent` | `#8B5CF6` (محجوز حصراً للخزينة!) | `#7C3AED` (محجوز حصراً للخزينة!) | `#A78BFA` / `#7C3AED` |
| `danger` | `#F43F5E` | `#E11D48` | `#F43F5E` |
| `myBubble` / `theirBubble` | مرشّح مبدئي: **`#202C3D`** (أوضح فصلاً من `#1E293B` مقابل `#10141C`) مع نص `#F3F4F6` وحدّ `#2DD4BF` (`26%`) — **يُختبر على جهاز حقيقي بسطوع منخفض (`15%–25%`) ويُضبط إن لزم** | `#0F172A` (بنص `#F8FAFC`) مقابل `#FFFFFF` | `#251B47` مع حدّ `#8B5CF6` (`38%`) |

### 1.2 سياسة صريحة وصادقة لـ `AppThemeMode` و`SirajAccentPreset`
- **ترحيل صريح لـ `LIQUID_GLASS_*` عند القراءة:** في `SirajStorage` / `SirajViewModel` (عند استرجاع الحالة المخزّنة)، تُحوَّل `AppThemeMode.LIQUID_GLASS_DARK` صراحةً إلى `AppThemeMode.DARK` و`AppThemeMode.LIQUID_GLASS_LIGHT` إلى `AppThemeMode.LIGHT` (مع إبقاء خيارات شاشة الإعدادات `3` واضحة فقط: **الداكن المطفى**، **AMOLED**، **الفاتح**). لا توجد تحويلات صامتة خفية!
- **ألوان `SirajAccentPreset` صادقة مع أسمائها، والبنفسجي حصري للخزينة:**
  - لا نغيّر لون `COBALT` إلى بنفسجي ولا نخدع المستخدم بـ `AMBER` كبلاتين؛ بدلاً من ذلك:
    - **`AMBER`** يبقى عنبر دافئ هادئ (`#D97706` / `#F59E0B`) لمَن اختاره سابقاً.
    - **`EMERALD`** = تيل طيفي (`#2DD4BF` / `#0D9488` — خيار **ظل** القياسي الجديد).
    - **`COBALT`** = أزرق كوبالت حقيقي (`#3B82F6` / `#2563EB`) — لا يتحول إلى بنفسجي!
    - **`ROSE`** = قرمزي هادئ (`#F43F5E` / `#E11D48`).
  - **لون الخزينة `Night Amethyst` (`#8B5CF6` / `#7C3AED`) لا يُعرض أبداً ضمن ألوان التخصيص العامة** كي يظل الدخول إلى الخزينة مميزاً بصرياً بنسبة كاملة دون أي التباس.
  - الأزرار الرئيسية والأشرطة في الوضع القياسي تعتمد التباين البلاتيني المحايد (`#E2E8F0` على الداكن / `#0F172A` على الفاتح)، بينما يؤثر `SirajAccentPreset` بوقار على لمسة التمييز فقط.

### 1.3 الخطوط المحلية المضمّنة (صفر اتصال خارجي / صفر `GMS`)
- تم التحقق عبر `git grep`: **صفر استخدام لـ `GoogleFont` أو `fontProvider` في التطبيق.**
- جميع الخطوط مضمّنة محلياً داخل `core/ui/src/main/res/font/`:
  - `readex_pro_semibold.ttf` (`98 KB`) و`readex_pro_bold.ttf` (`98 KB`) للعناوين وأشرطة الرأس وأسماء جهات الاتصال.
  - `ibm_plex_sans_arabic_regular/medium/semibold/bold.ttf` (`~947 KB` إجمالاً) للرسائل والنصوص والإعدادات.
- **قاعدة الطباعة العربية:** ارتفاع سطر سخي للنصوص العربية (`15.5sp / 25sp` ≈ `1.6×`) مع **`letterSpacing = 0.sp`** لسلامة وصلات الخط العربي، وإبقاء أشرطة الصوت (`Audio Timelines`) والـ `PIN/OTP` والـ `@handle` بـ `LTR` ثابت.

### 1.4 قاعدة التسمية الموحدة (صفر دين تسمية مختلط)
- نعتمد **قاعدة واحدة صارمة** في `:core:ui` و`app`:
  - **الواجهات والرموز العامة القائمة** (`SirajTheme`, `SirajPalette`, `SirajTopBar`, `SirajPrimaryButton`...) تبقى ببادئة `Siraj*` لتجنب إعادة تسمية عشوائية أو خلط غير متسق مع `core/model` و`SirajViewModel`.
  - **أي مكوّن جديد داخل `:core:ui`** يُسمّى بنفس البادئة **`Siraj*`** (`SirajSettingsRow`, `SirajBottomSheetContainer`, `SirajVaultAtmosphere`, `SirajBrandEmblem`) — مع استبدال `LanternBrandEmblem` بـ `SirajBrandEmblem` (مع إبقاء `@Deprecated` غلاف مؤقت لحين تحديث كل المستدعين ثم حذفه).
  - كلمة **`Zill` / `ظل`** مخصصة حصراً لـ **هوية المستخدم، النصوص، الأيقونة، الموقع، والوثائق** — ولا تُخلط عشوائياً داخل أسماء الكلاسات.

### 1.5 معايير التصميم المختبرة (اختيارات تصميمية للتحقق الميداني)
نعتمد هذه القيم كنقاط انطلاق هندسية معقولة **تُختبر وتُعدَّل فعلياً على الجهاز/المحاكي** (لا كادعاءات نظرية):
- عرض أقصى لفقاعة الرسالة `75%`، تباعد `3dp` بين الرسائل المتتالية من نفس المرسل مقابل `14dp` عند تبدّل المتحدث، حشوة داخلية `13dp × 9dp`.
- منحنى `EaseOut` بمدة `150ms–220ms` للتنقل والتبديل، ونوابض حادة غير مرتدة (`DampingRatioNoBouncy`) للسحب المباشر.
- اهتزاز لمسي متدرّج (`Haptics`) وتثبيت الأدوات المتكررة في الثلث السفلي (`Thumb Zone`).

---

## 2. خطة التنفيذ المرحلية (فصل تام بين «النقل الهيكلي» و«إعادة التصميم»)

> **القاعدة الذهبية للتفكيك:** أي ملف كبير يُفكّك أولاً في **`commit` نقل صرف (Move-Only — نفس الكود بلا أي تعديل بصري)** ويُتحقق من نجاح تجميعه واختباراته، ثم يأتي **`commit` إعادة التصميم** مستقلاً تماماً ليبقى الـ `diff` نظيفاً وسهل التتبع.

1. **`PHASE 1` — إعادة التسمية وبناء نظام التصميم (`:core:ui` + `res/` + نصوص العرض):**
   - `Commit 1A`: تحديث `strings.xml`، `values-en/strings.xml`، `SirajStrings.kt`، والنصوص العربية الظاهرة للمستخدم في الملفات المجردة بالقسم `0.ب` (مع ترك ثوابت التشفير و`LAN` و`DB` مُجمّدة تماماً).
   - `Commit 1B`: بناء لوحات **ظل** (`SirajTheme.kt` بما فيه `inputBorder` و`SirajVaultAtmosphere` وترحيل `LIQUID_GLASS_*` الصريح عند القراءة) + إعادة بناء `SirajComponents.kt` و`SirajDesignSystem.kt` و`SirajMotion.kt` و`SirajNavTransitions.kt` بتسمية موحّدة `Siraj*`.
   - **بوابة تحقق `Phase 1`:** `.\gradlew.bat :core:ui:compileDebugKotlin :core:security:test :app:testDebugUnitTest`.

2. **`PHASE 2` — الغلاف وشاشة الإقلاع والترحيب:**
   - تحديث `MainActivity.kt` و`values/themes.xml` (`#080A0E`) وإعادة تصميم `WelcomeAndAccountScreens.kt` بهوية **ظل / Zill**.
   - **بوابة تحقق `Phase 2`:** `.\gradlew.bat :app:compileDebugKotlin :app:testDebugUnitTest`.

3. **`PHASE 3` — تجربة المراسلة الأساسية (مفصولة إلى مرحلتين A/B):**
   - **`Commit 3A (نقل صرف — Move-Only)`:** تفكيك `ChatsAndDetailScreens.kt` (`1,356` سطراً) إلى `ChatsListScreen.kt` + `ChatDetailScreen.kt` + `ChatDetailSheets.kt` بنفس الكود تماماً ← تحقق `compileDebugKotlin` + `testDebugUnitTest`.
   - **`Commit 3B (إعادة التصميم البصري)`:** تطبيق تصميم **ظل** على قائمة المحادثات، شاشة المحادثة، الفقاعات المجمّعة، `GlobalSearchScreen.kt`، `GroupManagementSheets.kt`، و`MediaAttachmentComponents.kt`.

4. **`PHASE 4` — الشاشات المميزة (مفصولة إلى مرحلتين A/B):**
   - **`Commit 4A (نقل صرف — Move-Only)`:** تفكيك `CommunityAndSettingsScreens.kt` إلى `CommunityScreen.kt` + `SettingsScreen.kt`، وتفكيك `ProfileVaultPrivacyBackupScreens.kt` إلى `ProfileScreen.kt` + `VaultScreen.kt` + `PrivacyAndBackupScreens.kt` ← تحقق `compileDebugKotlin` + `testDebugUnitTest`.
   - **`Commit 4B (إعادة التصميم البصري)`:** إعادة تصميم `AddFriendAndLanScreens.kt` (بطاقة `QR` + رادار `Spectral Teal`)، `VaultScreen.kt` (تفعيل `SirajVaultAtmosphere` الحصري بـ `#8B5CF6`)، `CallScreen.kt` (مع بطاقة تحذير لقطة الشاشة العائمة)، و`CommunityScreen.kt` + `SettingsScreen.kt` + `PrivacyAndBackupScreens.kt`.

5. **`PHASE 5` — الأيقونة، الموقع، واختبارات الجودة البصرية والوظيفية الشاملة:**
   - تحديث `scripts/generate_siraj_icons.py` وتوليد أيقونة **ظل** المطفية + `ic_launcher_monochrome` وأيقونة الإقلاع.
   - تحديث `website/index.html` و`website/styles.css` و`UI_DESIGN_GUIDE.md` بهوية **ظل / Zill** وشعار **`Private by design. Offline-Ready.`**.
   - **بوابة التحقق الكاملة (برمجية + يدوية + بصرية):**
     1. `.\gradlew.bat testDebugUnitTest` و`.\gradlew.bat assembleDebug` و`.\gradlew.bat :app:lintDebug`.
     2. تدقيق `git grep` على `strings.xml` و`SirajStrings.kt` و`website/` وجميع ملفات `ui/screens/` للتأكد من صفر بقايا ظاهرة للاسم القديم.
     3. **تقييم اختبارات لقطات (`Paparazzi` / `Roborazzi` أو اختبارات `Compose UI`)** لمكوّنَي `SirajMessageBubble` و`SirajChatComposer` (بعد التحقق من توافقها مع `AGP/Kotlin` في `libs.versions.toml`).
     4. **قائمة فحص يدوية إلزامية على المحاكي / الجهاز الحقيقي (`QA Checklist`):**
        - [ ] `Arabic RTL` على شاشة ضيقة (`360dp`) بلا قصّ أو تداخل.
        - [ ] تكبير خط النظام **`200%`** (`font_scale = 2.0`) — التحقق من عدم اختفاء الأزرار أو تكسّر الـ `Composer` والفقاعات.
        - [ ] فحص **`TalkBack`** (وصف المحتوى لكل أيقونة وترتيب التركيز).
        - [ ] وضع **`AMOLED`** وفحص وضوح حدود حقول الإدخال (`14%`) والفرق بين فقاعتي المرسل والمستقبل عند **سطوع شاشة منخفض (`15%–25%`)**.
        - [ ] التحقق من تحوّل جو الخزينة إلى `Night Amethyst` (`#8B5CF6`) وعودته السلسة عند الخروج.

</div>
