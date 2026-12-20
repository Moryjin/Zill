<div align="center">
  <img src="website/assets/icon.svg" alt="Zill App Icon" width="108" height="108" />

  <h1>Zill · ظل (<code>v9.0.0</code>)</h1>

  <p>
    <strong>Private by design. Ready offline.</strong><br />
    Open-source Arabic-first Android messenger built with <code>Kotlin 2.1.20</code> and <code>Jetpack Compose Material 3</code>, featuring <code>Google Tink</code> E2EE, offline <code>Wi-Fi LAN</code> and <code>Bluetooth RFCOMM</code> rooms, an isolated vault, and zero AI or ads.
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
    <a href="https://github.com/Moryjin/Zill/releases/latest"><strong>Download (APK + AAB)</strong></a>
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

## Rebrand & Seamless Upgrade from Siraj

**Zill (ظل)** is the new name and identity of **Siraj Messenger**, built by **Abdulazim Al-Shariqi (Mori / `Moryjin`)**. The Android application ID (`com.app.sirajmessenger`), permanent `RSA-2048` signing key, and database schemas stay unchanged so existing users can upgrade in place without losing conversations.

## What's Inside `Zill v9.0.0` (`Obsidian Eclipse`)

Version `v9.0.0` introduces the `Obsidian Eclipse` visual system in Dark, AMOLED, and Light modes with locally bundled `Readex Pro` and `IBM Plex Sans Arabic` fonts and unit-tested WCAG contrast (`>= 4.5:1` text, `>= 3:1` input borders).

Key capabilities in this release:
- **Core Messaging & Interactive Voice**: Flat conversation rows with swipe-to-mute and move-to-vault (with Undo), a subtle procedural chat wallpaper (`SirajChatWallpaperCanvas`), a floating scroll-to-bottom button with unread count, and interactive LTR voice waveforms supporting tap/drag scrubbing (`seekVoicePlayback`) and `1x / 1.5x / 2x` playback speeds.
- **Offline Nearby Rooms**: `Wi-Fi LAN` rooms with automatic `NsdManager` discovery, encrypted `Bluetooth RFCOMM` messaging (`AEAD`), and a `WorkManager` outbox for queued messages.
- **Private Vault (`Night Amethyst`) & Screen Protection**: An isolated `#8B5CF6` vault screen with a circular numeric keypad and persistent escalating lockout, paired with permanent OS-level `FLAG_SECURE` screenshot and screen-recording protection across the app.
- **Android 15+ & Zero-AI Compliance**: Upgraded `stream-webrtc-android` to `1.3.10` with `jniLibs { useLegacyPackaging = false }`, verified `16 KB` ELF page alignment (`PT_LOAD = 0x4000`), zero GMS/Firebase, and an automated GitHub Actions check enforcing zero AI SDKs and zero ads.

## Security & Scope Transparency

We describe Zill as **Private by design. Ready offline.**, and intentionally avoid overstated promises like "Untraceable":

- **Cloud Metadata**: When cloud sync (`Supabase`) is enabled, transport metadata (IP addresses, timestamps, payload sizes) remains visible to the server despite `E2EE`.
- **1:1 Cryptography (`SirajE2eeProtocol`)**: Built on `Google Tink` (`X25519`, `Ed25519`, `HKDF-SHA256`, `AES-256-GCM`) with immediate `OPK` deletion and fail-closed ciphertext checks. It currently uses a one-shot handshake; `Double Ratchet` and `SQLCipher` local `Room` DB encryption are planned next. See [`SECURITY_PLAN.md`](SECURITY_PLAN.md).
- **Groups & Calls**: Group messages and stories travel over `RLS`-hardened `TLS`; `WebRTC` calls (`DTLS-SRTP` + `Ed25519` signaling) are currently audio-only.
- **Self-Hosting (`deploy/docker-compose.yml`)**: Starter stack (`PostgreSQL 15`, `GoTrue`, `PostgREST`, `Coturn`). `supabase/realtime`, `supabase/storage-api`, and `Kong`/`Nginx` are not bundled yet.

<details>
<summary>Build &amp; test locally (JDK 17 + Android SDK 35)</summary>

```bash
git clone https://github.com/Moryjin/Zill.git
cd Zill
./gradlew :core:model:test :core:common:test :core:security:testDebugUnitTest :core:database:testDebugUnitTest :app:testDebugUnitTest
./gradlew :app:assembleRelease :app:bundleRelease
```

</details>

## License

Built by **Abdulazim Al-Shariqi (Mori / `Moryjin`)** and released under the [MIT License](LICENSE). The legacy Expo v3 codebase is archived on [`archive/expo-v3`](https://github.com/Moryjin/Zill/tree/archive/expo-v3).
