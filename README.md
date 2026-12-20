<div align="center">
  <img src="website/assets/icon.svg" alt="شعار ظل Zill" width="108" height="108" />

  <h1>ظل · Zill (<code>v9.0.0</code>)</h1>

  <p>
    <strong>خصوصية بالتصميم، وجاهز دون إنترنت.</strong><br />
    تطبيق مراسلة عربي مفتوح المصدر لأندرويد، مبني بـ <code>Kotlin 2.1.20</code> و<code>Jetpack Compose Material 3</code>، مع غرف <code>Wi-Fi LAN</code> وبلوتوث وتشفير <code>Google Tink</code> وخزينة معزولة وبلا ذكاء اصطناعي أو إعلانات.
  </p>

  <p>
    <a href="https://github.com/Moryjin/Zill/releases/latest">
      <img src="https://img.shields.io/badge/Download_APK-v9.0.0-2DD4BF?style=for-the-badge&logo=android&logoColor=04201C" alt="Download APK v9.0.0" />
    </a>
    <a href="https://moryjin.github.io/Zill/">
      <img src="https://img.shields.io/badge/Website-Live_Site-07090D?style=for-the-badge&logo=githubpages&logoColor=2DD4BF" alt="Live Website" />
    </a>
    <a href="https://github.com/Moryjin/Zill/actions/workflows/ci.yml">
      <img src="https://img.shields.io/github/actions/workflow/status/Moryjin/Zill/ci.yml?branch=main&style=for-the-badge&label=Kotlin%20CI&color=10B981" alt="Android Kotlin CI" />
    </a>
  </p>

  <p>
    <a href="https://github.com/Moryjin/Zill/releases/latest"><strong>تحميل الإصدار (APK + AAB)</strong></a>
    &nbsp;·&nbsp;
    <a href="https://moryjin.github.io/Zill/"><strong>الموقع الرسمي</strong></a>
    &nbsp;·&nbsp;
    <a href="README_EN.md"><strong>English</strong></a>
    &nbsp;·&nbsp;
    <a href="SECURITY_PLAN.md"><strong>خطة الأمان</strong></a>
    &nbsp;·&nbsp;
    <a href="UI_DESIGN_GUIDE.md"><strong>دليل التصميم</strong></a>
    &nbsp;·&nbsp;
    <a href="docs/SELF_HOSTING_DEPLOYMENT.md"><strong>الاستضافة الذاتية</strong></a>
  </p>

  <br />
  <img src="docs/images/zill-hero-banner.svg" alt="ظل v9.0.0 واجهة Obsidian Eclipse" width="100%" />
</div>

<br />

<div dir="rtl" align="right">

## عن الاسم والترقية من سراج

**ظل (`Zill`)** هو الهوية الجديدة لتطبيق **سراج (`Siraj Messenger`)** من تطوير **عبدالعظيم الشريقي (موري · `Moryjin`)**. أبقينا معرّف الحزمة `com.app.sirajmessenger` ومفتاح التوقيع الدائم `RSA-2048` ومخططات قاعدة البيانات كما هي، حتى يترقّى مستخدمو الإصدارات السابقة (`v8.x` وما قبلها) مباشرة دون فقدان أي محادثة.

## ماذا تغيّر في `v9.0.0` (`Obsidian Eclipse`)

أعدنا تصميم الواجهة بالكامل بهوية `Obsidian Eclipse` بثلاث سمات (داكن، `AMOLED`، وفاتح) وأربعة ألوان تمييز، مع خطوط `Readex Pro` و`IBM Plex Sans Arabic` المضمّنة محلياً وتباين مفحوص في اختبارات الوحدة (`WCAG >= 4.5:1` للنصوص و`>= 3:1` لحدود الإدخال).

أهم ما داخل هذا الإصدار:
- **المحادثات والرسائل الصوتية**: قائمة محادثات مسطّحة مع سحب جانبي للكتم والنقل للخزينة مع خيار التراجع، وخلفية هندسية خفيفة (`SirajChatWallpaperCanvas`)، وزر «انزل للأسفل» مع عدّاد، وموجة صوتية `LTR` تفاعلية تدعم النقر والسحب (`seekVoicePlayback`) وسرعات التشغيل `1x` و`1.5x` و`2x`.
- **المراسلة القريبة دون إنترنت**: غرف `Wi-Fi LAN` باكتشاف تلقائي عبر `NsdManager`، واتصال `Bluetooth RFCOMM` مشفّر عبر `AEAD`، مع طابور `WorkManager` لإرسال الرسائل المعلّقة عند عودة الاتصال.
- **الخزينة الخاصة (`Night Amethyst`) وحماية الشاشة**: مساحة معزولة بمظهر بنفسجي ليلي (`#8B5CF6`) ولوحة أرقام دائرية وقفل محاولات تصاعدي، مع تفعيل دائم لحماية منع لقطات وتسجيل الشاشة (`FLAG_SECURE`) على مستوى النظام.
- **التوافق والأداء**: ترقية `stream-webrtc-android` إلى `1.3.10` وتفعيل `jniLibs { useLegacyPackaging = false }` لتحقيق محاذاة صفحات `16 KB` (`PT_LOAD = 0x4000`) على `Android 15+`، مع فحص آلي في `CI` يضمن خلو التطبيق من مكتبات الذكاء الاصطناعي والإعلانات و`GMS` و`Firebase`.

## الشفافية التقنية وحدود البروتوكول

نلتزم بوصف صادق: **خصوصية بالتصميم، وجاهز دون إنترنت**، ولا نستخدم وعوداً مبالغاً فيها مثل «بلا أثر» (`Untraceable`). ما يعمل اليوم وما زال على خارطة الطريق موثّق هنا بوضوح:

| المحور | ما يعمل فعلياً اليوم | القيود الموثّقة حالياً |
| :--- | :--- | :--- |
| البنية والتخزين | 6 وحدات `Gradle`، و`Room SQLite v4`، و`DataStore`، وطابور `WorkManager`، و`AndroidKeystoreVault` | قاعدة `Room` المحلية غير مشفّرة بـ `SQLCipher` بعد. |
| التشفير الطرفي (`1:1`) | `Google Tink` (`X25519`، `Ed25519`، `HKDF-SHA256`، `AES-256-GCM`) و`SirajMediaCipher` مع حذف فوري لمفاتيح `OPK` ومنع السقوط الصامت لنص خام | يعتمد حالياً مصافحة أحادية الطلقة دون `Double Ratchet` بعد. |
| وضع السحابة (`Supabase`) | تسجيل بالبريد الإلكتروني دون رقم هاتف مع تشفير طرفي للمحتوى | تبقى البيانات الوصفية للنقل (`IP`، التوقيت، الأحجام) مرئية للخادم رغم التشفير. |
| العمل دون إنترنت | غرف `Wi-Fi LAN` (`NsdManager`) و`Bluetooth RFCOMM AEAD` وطابور تخزين وإعادة إرسال | لا قيود إضافية. |
| المجموعات والمكالمات | المجموعات والقصص عبر `TLS` المحمي بسياسات `RLS` (`0011`)، ومكالمات `WebRTC 1.3.10` (`DTLS-SRTP` + `Ed25519`) | المكالمات صوتية فقط حالياً (`VideoTrack` غير منفّذ بعد). |
| الاستضافة الذاتية | حزمة أولية في `deploy/docker-compose.yml` (`PostgreSQL 15`، `GoTrue`، `PostgREST`، `Coturn`) | لا تتضمن بعد `supabase/realtime` أو `supabase/storage-api` أو `Kong`/`Nginx`. |

</div>

<details>
<summary>Build &amp; test locally (JDK 17 + Android SDK 35)</summary>

```bash
git clone https://github.com/Moryjin/Zill.git
cd Zill

# Run unit tests across all modules
./gradlew :core:model:test :core:common:test :core:security:testDebugUnitTest :core:database:testDebugUnitTest :app:testDebugUnitTest

# Build Release APK and Play AAB
./gradlew :app:assembleRelease :app:bundleRelease
```

</details>

<div dir="rtl" align="right">

## الوثائق والترخيص

- [خطة الأمان (`SECURITY_PLAN.md`)](SECURITY_PLAN.md) · [دليل التصميم (`UI_DESIGN_GUIDE.md`)](UI_DESIGN_GUIDE.md) · [حالة المزايا (`FEATURE_STATUS.md`)](FEATURE_STATUS.md) · [البنية المعمارية (`ARCHITECTURE.md`)](ARCHITECTURE.md) · [الاستضافة الذاتية](docs/SELF_HOSTING_DEPLOYMENT.md) · [بوابة موري (`Moryjin Hub`)](https://moryjin.github.io/)
- تطوير: **عبدالعظيم الشريقي (موري · `Moryjin`)**، مرخّص تحت رخصة [MIT](LICENSE). أرشيف نسخة `Expo v3` السابقة محفوظ على الفرع [`archive/expo-v3`](https://github.com/Moryjin/Zill/tree/archive/expo-v3).

</div>
