<div align="center">
  <img src="website/assets/icon.svg" alt="شعار ظل — Zill" width="108" height="108" />

  <h1>ظل · Zill</h1>

  <p>
    <strong>خصوصية بالتصميم. جاهز دون إنترنت.</strong><br />
    إصدار <code>v9.0.0 · Obsidian Eclipse</code> — تطبيق مراسلة عربي مفتوح المصدر بـ <code>Kotlin 2.1.20</code> و<code>Jetpack Compose Material 3</code><br />
    تشفير <code>Google Tink</code> · غرف <code>Wi-Fi LAN</code> و<code>Bluetooth RFCOMM</code> · خزينة خاصة <code>Night Amethyst</code> · حماية <code>FLAG_SECURE</code> دائمة · <code>100% Zero-AI</code>
  </p>

  <p>
    <a href="https://github.com/Moryjin/Zill/releases/latest">
      <img src="https://img.shields.io/badge/Download_APK-v9.0.0-2DD4BF?style=for-the-badge&logo=android&logoColor=04201C" alt="Download APK v9.0.0" />
    </a>
    <a href="https://moryjin.github.io/Zill/">
      <img src="https://img.shields.io/badge/Website-Obsidian_Eclipse-07090D?style=for-the-badge&logo=githubpages&logoColor=2DD4BF" alt="Live Website" />
    </a>
    <a href="https://github.com/Moryjin/Zill/actions/workflows/ci.yml">
      <img src="https://img.shields.io/github/actions/workflow/status/Moryjin/Zill/ci.yml?branch=main&style=for-the-badge&label=Kotlin%20CI&color=10B981" alt="Android Kotlin CI" />
    </a>
    <img src="https://img.shields.io/badge/16KB_Pages-Android_15%2B-0F766E?style=for-the-badge" alt="16KB Page Aligned" />
    <img src="https://img.shields.io/badge/Zero_AI-100%25_Private-141A24?style=for-the-badge" alt="Zero AI" />
    <a href="LICENSE">
      <img src="https://img.shields.io/badge/License-MIT-1E293B?style=for-the-badge" alt="MIT License" />
    </a>
  </p>

  <p>
    <a href="https://github.com/Moryjin/Zill/releases/latest"><strong>تحميل الإصدار الأخير (APK + AAB موقّع)</strong></a>
    &nbsp;·&nbsp;
    <a href="https://moryjin.github.io/Zill/"><strong>الموقع الرسمي</strong></a>
    &nbsp;·&nbsp;
    <a href="README_EN.md"><strong>English README</strong></a>
    &nbsp;·&nbsp;
    <a href="SECURITY_PLAN.md"><strong>خطة الأمان</strong></a>
    &nbsp;·&nbsp;
    <a href="UI_DESIGN_GUIDE.md"><strong>دليل التصميم</strong></a>
    &nbsp;·&nbsp;
    <a href="docs/SELF_HOSTING_DEPLOYMENT.md"><strong>الاستضافة الذاتية</strong></a>
  </p>

  <br />
  <img src="docs/images/zill-hero-banner.svg" alt="ظل v9.0.0 — Obsidian Eclipse" width="100%" />
</div>

<br />

<div dir="rtl" align="right">

> **الهوية والترقية السلسة:**
> **ظل (`Zill`)** هو الامتداد والهوية الرسمية الجديدة لتطبيق **سراج (`Siraj Messenger`)** من تطوير **عبدالعظيم الشريقي (موري · `Moryjin`)**. أبقينا معرّف الحزمة `com.app.sirajmessenger` ومفتاح التوقيع الدائم `RSA-2048` ومخططات قاعدة البيانات ثابتة لتمكين مستخدمي الإصدارات السابقة (`v8.x` وما قبلها) من الترقية المباشرة دون فقدان أي محادثة أو بيانات.

> **بيان الشفافية التقنية (`Private by design. Offline-Ready.`):**
> لا نستخدم وعوداً مبالغاً فيها مثل «بلا أثر / `Untraceable`» — ففي وضع السحابة (`Supabase`) تبقى البيانات الوصفية للنقل (`IP`، التوقيت، الأحجام) مرئية للخادم رغم التشفير الطرفي، كما أن الحدود التالية موثّقة بشفافية كاملة:
> 1. **التشفير الطرفي (`SirajE2eeProtocol`):** يستخدم `Google Tink` (`X25519` + `Ed25519` + `HKDF-SHA256` + `AES-256-GCM`) مع حذف فوري لمفاتيح `OPK` ومنع السقوط الصامت لنص خام، لكنه يعتمد حالياً مصافحة أحادية الطلقة دون `Double Ratchet` بعد، وقاعدة `Room` المحلية غير مشفّرة بـ `SQLCipher` بعد. راجع [`SECURITY_PLAN.md`](SECURITY_PLAN.md).
> 2. **المجموعات والمكالمات:** رسائل المجموعات والقصص تُنقل عبر `TLS` المحمي بسياسات `RLS` (`0011`)، والمكالمات حالياً **صوتية** عبر `WebRTC DTLS-SRTP` موقّع بـ `Ed25519` (`VideoTrack` غير منفّذ بعد).
> 3. **الاستضافة الذاتية (`deploy/docker-compose.yml`):** حزمة أولية (`PostgreSQL 15` + `GoTrue` + `PostgREST` + `Coturn`) ولا تتضمن بعد `supabase/realtime` أو `supabase/storage-api` أو بوابة `Kong`/`Nginx`.

---

## الجديد في `ظل v9.0.0` (`Obsidian Eclipse`)

- **لغة التصميم الجديدة `Obsidian Eclipse` (داكن · `AMOLED` · فاتح)**: عمق أوبسيديان بطبقات إضاءة علوية خافتة، شعار الكسوف الدائري، صور رمزية دائرية متدرجة، شريط سفلي نحيف شفاف بفاصل `0.5dp` دون صناديق ثقيلة، وتباين موثّق رياضياً في اختبارات الوحدة (`WCAG >= 4.5:1` للنصوص و`>= 3:1` لحدود الإدخال).
- **تجربة مراسلة بمستوى التطبيقات الرائدة**:
  - قائمة محادثات بصفوف مسطّحة (`52dp Avatar` + فواصل متداخلة `0.5dp` + سحب جانبي للكتم والنقل للخزينة مع «تراجع» واهتزاز لمسي).
  - شاشة محادثة بخلفية هندسية ناعمة `SirajChatWallpaperCanvas`، فقاعات مرسلة بتدرّج أوبسيديان-تيل `#0F3D3E`، زر «انزل للأسفل» عائم مع عدّاد، وشريط كتابة واحد يتحوّل بنعومة بين **الميكروفون ↔ الإرسال (`Mic ↔ Send`)**.
  - **موجة صوتية `LTR` تفاعلية**: نقر وسحب للتقديم/التأخير (`seekVoicePlayback`) مع سرعة تشغيل حقيقية **`1x / 1.5x / 2x`**.
- **الخزينة الخاصة (`Night Amethyst`)**: تحوّل جوي حصري للبنفسجي الليلي `#8B5CF6` مع **لوحة أرقام دائرية لمسية (`Keypad`)** ونقاط رمز مضيئة وقفل محاولات تصاعدي دائم.
- **حماية الشاشة الدائمة (`FLAG_SECURE`)**: منع التقاط وتسجيل الشاشة مفعّل بشكل دائم على مستوى النظام في جميع الشاشات دون خيار تعطيل.
- **توافق كامل مع صفحات `16 KB` على `Android 15+`**: ترقية `stream-webrtc-android` إلى `1.3.10` وتفعيل `jniLibs { useLegacyPackaging = false }` والتحقق الفعلي من محاذاة `PT_LOAD = 0x4000` لجميع مكتبات `.so`.
- **تنظيف وتوحيد كافة التبويبات**: رادار `LAN` مفتوح على الشاشة، حلقات قصص دائرية وموجز مسطّح في المجتمع، وإعدادات نظيفة بنمط `iOS / Telegram` مع طيّ حقول `STUN / TURN` المتقدمة.

---

## الحالة الفعلية للوحدات والمزايا

| المحور | التنفيذ المثبت في الكود | القيود الموثّقة حالياً |
| :--- | :--- | :--- |
| **البنية والتخزين** | 6 وحدات `Gradle` + `Room SQLite v4` + `DataStore` + `WorkManager Outbox` + `AndroidKeystoreVault` fail-closed | قاعدة `Room` غير مشفّرة بـ `SQLCipher` بعد. |
| **التصميم والخطوط** | `:core:ui` (`Obsidian Eclipse` × `3` سمات + `4` ألوان تمييز)، خطوط `Readex Pro` و`IBM Plex Sans Arabic` مضمّنة محلياً `100%`، ودعم `Reduce Motion` و`RTL` | — |
| **التشفير والوسائط** | `Google Tink` (`X25519` + `Ed25519` + `HKDF-SHA256` + `AES-256-GCM`)، `SirajMediaCipher`، حذف `OPK`، ومانع إعادة تشغيل مستمر | دون `Double Ratchet` بعد. |
| **بدون إنترنت (`Offline`)** | غرف `Wi-Fi LAN` باكتشاف `NsdManager` + `Bluetooth RFCOMM AEAD` + طابور تخزين وإعادة إرسال | — |
| **الصوتيات والمكالمات** | تسجيل `M4A/AAC`، موجة تفاعلية وسرعة `1x/1.5x/2x`، مكالمات صوتية `WebRTC 1.3.10` (`DTLS-SRTP` + `Ed25519`) | صوت فقط حالياً (`VideoTrack` غير منفّذ). |
| **الحماية والخصوصية** | `FLAG_SECURE` دائم، `100% Zero-AI & Zero-Ads` (مفحوص آلياً في `CI`)، صفر `GMS` أو `Firebase` | الخادم السحابي يرى ميتاداتا النقل في وضع السحابة. |

---

## البناء والاختبار للمطورين (`JDK 17` + `Android SDK 35`)

</div>

```bash
git clone https://github.com/Moryjin/Zill.git
cd Zill

# تشغيل اختبارات الوحدة عبر جميع الوحدات
./gradlew :core:model:test :core:common:test :core:security:testDebugUnitTest :core:database:testDebugUnitTest :app:testDebugUnitTest

# بناء حزمة APK وحزمة Play AAB
./gradlew :app:assembleRelease :app:bundleRelease
```

<div dir="rtl" align="right">

## الوثائق والترخيص

- [خطة الأمان (`SECURITY_PLAN.md`)](SECURITY_PLAN.md) · [دليل التصميم (`UI_DESIGN_GUIDE.md`)](UI_DESIGN_GUIDE.md) · [حالة المزايا (`FEATURE_STATUS.md`)](FEATURE_STATUS.md) · [البنية المعمارية (`ARCHITECTURE.md`)](ARCHITECTURE.md) · [الاستضافة الذاتية](docs/SELF_HOSTING_DEPLOYMENT.md) · [بوابة موري (`Moryjin Hub`)](https://moryjin.github.io/)
- تطوير: **عبدالعظيم الشريقي (موري · `Moryjin`)** — مرخّص بموجب رخصة [MIT](LICENSE).

</div>
