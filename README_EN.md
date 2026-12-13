<div align="center">
  <img src="website/assets/icon.svg" alt="Zill App Icon" width="108" height="108" />

  <h1>Zill · ظل</h1>

  <p>
    <strong>Private by design. Offline-Ready.</strong><br />
    <code>v9.0.0 · Obsidian Eclipse</code> — Native Arabic-first (RTL + English LTR) Android messenger built with <code>Kotlin 2.1.20</code> &amp; <code>Jetpack Compose Material 3</code><br />
    <code>Google Tink</code> E2EE · Offline <code>Wi-Fi LAN</code> &amp; <code>Bluetooth RFCOMM</code> rooms · <code>Night Amethyst</code> Private Vault · Permanent <code>FLAG_SECURE</code> · <code>100% Zero-AI</code>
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
    <a href="https://github.com/Moryjin/Zill/releases/latest"><strong>Releases (APK + AAB)</strong></a>
    &nbsp;·&nbsp;
    <a href="https://moryjin.github.io/Zill/"><strong>Official Website</strong></a>
    &nbsp;·&nbsp;
    <a href="README.md"><strong>العربية</strong></a>
    &nbsp;·&nbsp;
    <a href="SECURITY_PLAN.md"><strong>Security Plan</strong></a>
    &nbsp;·&nbsp;
    <a href="UI_DESIGN_GUIDE.md"><strong>Design Guide</strong></a>
    &nbsp;·&nbsp;
    <a href="docs/SELF_HOSTING_DEPLOYMENT.md"><strong>Self-Hosting</strong></a>
  </p>

  <br />
  <img src="docs/images/zill-hero-banner.svg" alt="Zill v9.0.0 Obsidian Eclipse Banner" width="100%" />
</div>

---

> **Rebrand & Seamless Upgrade Note:**
> **Zill (ظل)** is the official new identity of **Siraj Messenger**, crafted by **Abdulazim Al-Shariqi (Mori / `Moryjin`)**. The Android application ID (`com.app.sirajmessenger`), permanent `RSA-2048` signing key, and database schemas are intentionally preserved so existing users upgrade cleanly without losing data.

## What's New in `Zill v9.0.0` (`Obsidian Eclipse`)

- **Obsidian Eclipse Design Language (Dark · AMOLED · Light)**: Layered obsidian atmospheric canvas, circular Eclipse emblem, circular gradient avatars, slim translucent bottom navigation bar with a `0.5dp` top hairline, and mathematically verified WCAG contrast (`>= 4.5:1` text, `>= 3:1` input borders).
- **Flagship Core Messaging**:
  - Edge-to-edge flat conversation rows (`52dp` avatars, `0.5dp` inset dividers, haptic swipe-to-mute & move-to-vault with Undo).
  - Subtle procedural `SirajChatWallpaperCanvas`, Obsidian-Teal sent bubbles (`#0F3D3E`), floating scroll-to-bottom FAB with unread counter, and a single-row composer with smooth `Mic ↔ Send` morphing.
  - **Interactive LTR Voice Notes**: Tap/drag scrubbing (`seekVoicePlayback`) and real `1x / 1.5x / 2x` playback speed (`cyclePlaybackSpeed`).
- **Private Vault (`Night Amethyst`)**: Exclusive `#8B5CF6` atmospheric shift with a tactile circular numeric keypad, glowing PIN dots, and persistent escalating lockout.
- **Permanent `FLAG_SECURE`**: OS-level screenshot & screen-recording protection is permanently enforced across the app.
- **16 KB ELF Page Alignment (`Android 15+`)**: Upgraded `stream-webrtc-android` to `1.3.10` with `jniLibs { useLegacyPackaging = false }`; all bundled `.so` binaries verified at `PT_LOAD = 0x4000`.
- **100% Zero-AI & Zero-Ads**: Enforced automatically via GitHub Actions CI, with 100% locally bundled `Readex Pro` & `IBM Plex Sans Arabic` fonts and zero GMS/Firebase.

---

## Security & Scope Transparency

We commit to **Private by design. Offline-Ready.** — never overstated claims like "Untraceable":

- **Cloud Metadata**: When using cloud sync (`Supabase`), transport metadata (IP, timestamps, payload sizes) remains visible to the server despite `E2EE`.
- **1:1 Cryptography (`SirajE2eeProtocol`)**: Built on `Google Tink` (`X25519`, `Ed25519`, `HKDF-SHA256`, `AES-256-GCM`) with immediate `OPK` deletion and fail-closed ciphertext checks. `Double Ratchet` (Post-Compromise Security) and `SQLCipher` local DB encryption remain on the roadmap.
- **Groups & Calls**: Group messages and stories travel over `RLS`-hardened `TLS`; `WebRTC` calls (`DTLS-SRTP` + `Ed25519` signaling) are currently audio-only.
- **Self-Hosting (`deploy/docker-compose.yml`)**: Starter stack (`PostgreSQL 15`, `GoTrue`, `PostgREST`, `Coturn`); `supabase/realtime`, `supabase/storage-api`, and `Kong`/`Nginx` are not bundled yet.

## Build & Test (`JDK 17` + `Android SDK 35`)

```bash
git clone https://github.com/Moryjin/Zill.git
cd Zill
./gradlew :core:model:test :core:common:test :core:security:testDebugUnitTest :core:database:testDebugUnitTest :app:testDebugUnitTest
./gradlew :app:assembleRelease :app:bundleRelease
```

## License

Crafted by **Abdulazim Al-Shariqi (Mori / `Moryjin`)**. Released under the [MIT License](LICENSE). Legacy Expo v3 code is archived on [`archive/expo-v3`](https://github.com/Moryjin/Zill/tree/archive/expo-v3).
