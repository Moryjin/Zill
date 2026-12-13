<div dir="rtl" align="right">

# دليل نظام التصميم — **ظل / Zill** (`UI_DESIGN_GUIDE.md`)

> **الهوية البصرية:** *البساطة الخفيّة المطفية (`Matte Stealth Minimalism`)* — أسطح سوداء مطفية متقنة، تباين حاد ومريح للقراءة العربية الطويلة، حدود شعرية دقيقة، وصفر ضوضاء بصرية.
> **الشعار اللفظي:** **`خصوصية بالتصميم. جاهز دون إنترنت.`** (`Private by design. Offline-Ready.`)

---

## 1. مبادئ الهوية والتصميم

- **وضوح مطفى بلا ضوضاء:** إلغاء تأثيرات الزجاج السائل الثقيلة والظلال المتداخلة والبطاقات المتكدسة، والاعتماد على تدرّج سطحي متزن وحدود `1dp` دقيقة.
- **العربية أولاً (`Arabic RTL` + `English LTR`):** انطلاق كامل من `LayoutDirection.Rtl` مع ارتفاع سطر سخي للنصوص العربية (`15.5sp / 25sp` ≈ `1.6×`)، وصفر `letterSpacing` لحماية وصلات الحروف العربية، وإبقاء أشرطة الصوت (`Audio Timelines`) وحقول `@handle` و`PIN/OTP` بـ `LTR` ثابت.
- **عزل بصري صادق للخزينة:** لون **`Night Amethyst`** (`#8B5CF6` داكن / `#7C3AED` فاتح) محجوز حصراً لغلاف `SirajVaultAtmosphere` داخل الخزينة الخاصة ولا يُعرض أبداً ضمن ألوان التخصيص العامة.

---

## 2. رموز نظام التصميم المركزي (`:core:ui`)

### 2.1 السمات الثلاث والألوان الدلالية
- **الداكن المطفى (`Zill Dark` — الافتراضي):**
  - `background`: `#080A0E` | `surface`: `#10141C` | `elevated`: `#171D28`
  - `border` (البطاقات): `#FFFFFF` بنسبة `7%` (`0x12FFFFFF`)
  - `inputBorder` (المدخلات — `WCAG`): `#FFFFFF` بنسبة `14%` (`0x24FFFFFF`)، وعند التركيز `#2DD4BF` (`75%`)
  - `text`: `#F3F4F6` | `muted`: `#94A3B8`
  - `primary / primaryInk`: بلاتين ناصع `#E2E8F0` / `#080A0E`
  - `mint` (`E2EE` & `LAN`): تيل طيفي `#2DD4BF`
  - `myBubble / theirBubble`: `#202C3D` (مع حدّ `#2DD4BF` بنسبة `26%`) مقابل `#10141C`
- **`AMOLED` نقي:** `background = #000000`، `surface = #0B0E14`، `elevated = #131822`.
- **الفاتح (`Daylight Mist`):** `background = #F6F7F9`، `surface = #FFFFFF`، `elevated = #ECEFF4`، `text = #0F172A`، `muted = #475569`، `inputBorder = 18%`، `mint = #0D9488`.
- **ترحيل السمات القديمة:** أي قيمة مخزّنة لـ `LIQUID_GLASS_DARK` أو `LIQUID_GLASS_LIGHT` تُرحَّل صراحةً عند القراءة عبر `AppThemeMode.normalizedForZill()` إلى `DARK` و`LIGHT`.
- **خيارات التمييز الصادقة (`SirajAccentPreset`):** `EMERALD` (تيل `#2DD4BF`)، `AMBER` (عنبر `#F59E0B`)، `COBALT` (أزرق `#3B82F6`)، `ROSE` (قرمزي `#F43F5E`).

### 2.2 الخطوط المحلية المضمّنة (صفر `GMS` / صفر اتصال خارجي)
- **العناوين:** `Readex Pro` (`SemiBold`, `Bold`) مضمّن محلياً في `core/ui/src/main/res/font/`.
- **المحتوى والرسائل:** `IBM Plex Sans Arabic` (`Regular`, `Medium`, `SemiBold`, `Bold`) مضمّن محلياً.

### 2.3 الحركة والإيقاع (`SirajMotion` + `SirajNavTransitions`)
- منحنيات `EaseOut` (`150ms–220ms`) ونوابض حرجة غير مرتدة (`Spring.DampingRatioNoBouncy`, `stiffness = 460f`).
- تجميع فقاعات الرسائل: عرض أقصى `75%` (بحد أقصى `420dp` للتابلت)، تباعد `3dp` للرسائل المتتالية من نفس المرسل مقابل `14dp` عند تبدّل المتحدث، حشوة `13dp × 9dp`.

---

## 3. فهرس المكوّنات الموحدة (`:core:ui`)

تعتمد جميع المكوّنات الداخلية بادئة `Siraj*` موحّدة لمنع دين التسمية المختلط:
- `SirajTheme` · `SirajVaultAtmosphere` · `LocalSirajPalette` · `LocalSirajStrings`
- `SirajBrandEmblem` · `SirajTopBar` · `SirajFloatingBottomBar` · `SirajTabletNavigationRail`
- `SirajPrimaryButton` · `SirajSecondaryButton` · `SirajIconTile` · `sirajTextFieldColors`
- `SirajSettingsRow` · `SirajBottomSheetContainer` · `SirajStatusBanner` · `SirajQrShareCard`
- `SirajMessageBubble` · `SirajChatComposer` · `SirajDateDivider` · `SirajPinnedBanner`
- `LiveLanSonarRadarCanvas` · `CallVoiceHaloCanvas` · `SpoilerParticleVeil`

---

## 4. مصفوفة التحقق اليدوي والآلي (`QA Matrix`)

1. اختبار `Arabic RTL` على شاشة ضيقة (`360dp`) و`English LTR`.
2. اختبار تكبير خط النظام **`200%`** (`font_scale = 2.0`) للفقاعات والـ `Composer`.
3. فحص **`TalkBack`** للأوصاف الدلالية وترتيب التركيز.
4. فحص وضع **`AMOLED`** ووضوح حدود حقول الإدخال (`14%`) وتمايز فقاعة المرسل (`#202C3D`) عند **سطوع منخفض (`15%–25%`)**.
5. التحقق من تحوّل الخزينة السلس إلى **`Night Amethyst` (`#8B5CF6`)** وعودتها عند الخروج.

</div>
